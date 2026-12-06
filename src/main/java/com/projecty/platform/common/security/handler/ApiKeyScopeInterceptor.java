package com.projecty.platform.common.security.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.projecty.platform.common.constants.AppConstants;
import com.projecty.platform.common.exception.AppException;
import com.projecty.platform.common.security.annotation.PublicApi;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * An API key may only call endpoints marked {@link PublicApi}. Login tokens are not affected.
 */
@Component
public class ApiKeyScopeInterceptor implements HandlerInterceptor {

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (!(authentication != null && authentication.getPrincipal() instanceof Jwt jwt
				&& jwt.getClaimAsString(AppConstants.CLAIM_API_KEY_ID) != null)
				|| !(handler instanceof HandlerMethod method)) {
			return true;
		}
		if (method.getMethodAnnotation(PublicApi.class) == null) {
			throw new AppException(HttpStatus.FORBIDDEN, AppConstants.ERROR_API_KEY_ENDPOINT_NOT_ALLOWED,
					AppConstants.MESSAGE_API_KEY_ENDPOINT_NOT_ALLOWED);
		}
		return true;
	}

}
