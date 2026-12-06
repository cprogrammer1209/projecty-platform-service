package com.projecty.platform.common.security.handler;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.projecty.platform.common.constants.AppConstants;
import com.projecty.platform.common.exception.AppException;
import com.projecty.platform.common.security.annotation.RequirePermission;
import com.projecty.platform.common.service.PortalAccessService;
import com.projecty.platform.common.service.RequestPortalContext;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Enforces {@link RequirePermission} before the controller runs (USR-US-06). Errors become AppResponse errors
 * through the global exception handler.
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

	private final RequestPortalContext portalContext;

	private final PortalAccessService portalAccessService;

	public PermissionInterceptor(RequestPortalContext portalContext, PortalAccessService portalAccessService) {
		this.portalContext = portalContext;
		this.portalAccessService = portalAccessService;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		if (!(handler instanceof HandlerMethod method)) {
			return true;
		}
		RequirePermission required = method.getMethodAnnotation(RequirePermission.class);
		if (required == null) {
			return true;
		}
		UUID portalId = this.portalContext.requirePortalId();
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		UUID userId = UUID.fromString(authentication.getName());
		Set<String> permissions = this.portalAccessService.permissions(portalId, userId);
		// An API key has only the permissions it was given, and never more than its creator has now (API-BR-01).
		if (authentication.getPrincipal() instanceof Jwt jwt && jwt.getClaimAsString(AppConstants.CLAIM_API_KEY_ID) != null) {
			List<String> scopes = jwt.getClaimAsStringList(AppConstants.CLAIM_API_KEY_SCOPES);
			if (scopes == null || !scopes.contains(required.value())) {
				throw new AppException(HttpStatus.FORBIDDEN, AppConstants.ERROR_FORBIDDEN, AppConstants.MESSAGE_FORBIDDEN);
			}
		}
		if (!permissions.contains(required.value())) {
			throw new AppException(HttpStatus.FORBIDDEN, AppConstants.ERROR_FORBIDDEN, AppConstants.MESSAGE_FORBIDDEN);
		}
		return true;
	}

}
