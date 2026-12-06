package com.projecty.platform.common.security.filter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.projecty.platform.common.constants.AppConstants;
import com.projecty.platform.common.dto.ApiKeyAccessDTO;
import com.projecty.platform.common.security.handler.SecurityErrorWriter;
import com.projecty.platform.common.service.ApiKeyAccessService;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Signs in a request that carries {@code Authorization: Bearer pyk_...}. The key becomes a token like a login token, so
 * the rest of the chain (portal check, permission check, controllers reading the {@code Jwt}) works unchanged: it acts
 * as the member who created the key, in the key's portal, and carries the key's permissions as {@code scp}.
 *
 * Created by {@code SecurityConfig} and placed before bearer-token authentication, not registered as a bean.
 */
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

	private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(5);

	private static final String NAME_PREFIX = "API key: ";

	private final ApiKeyAccessService apiKeyAccessService;

	private final SecurityErrorWriter errorWriter;

	public ApiKeyAuthenticationFilter(ApiKeyAccessService apiKeyAccessService, SecurityErrorWriter errorWriter) {
		this.apiKeyAccessService = apiKeyAccessService;
		this.errorWriter = errorWriter;
	}

	/** The secret in the request's bearer header if it is an API key, otherwise null (a login token or nothing). */
	public static String secretOf(HttpServletRequest request) {
		String header = request.getHeader("Authorization");
		if (header == null || !header.startsWith(AppConstants.BEARER_PREFIX)) {
			return null;
		}
		String token = header.substring(AppConstants.BEARER_PREFIX.length()).strip();
		return token.startsWith(AppConstants.API_KEY_PREFIX) ? token : null;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String secret = secretOf(request);
		if (secret == null) {
			chain.doFilter(request, response);
			return;
		}
		Optional<ApiKeyAccessDTO> key = this.apiKeyAccessService.resolve(secret);
		if (key.isEmpty()) {
			this.errorWriter.write(response, HttpServletResponse.SC_UNAUTHORIZED, AppConstants.ERROR_UNAUTHORIZED,
					AppConstants.MESSAGE_API_KEY_INVALID);
			return;
		}
		ApiKeyAccessDTO access = key.get();
		Instant now = Instant.now();
		Jwt jwt = Jwt.withTokenValue(AppConstants.API_KEY_PREFIX)
			.header("alg", "none")
			.subject(access.createdBy().toString())
			.claim(AppConstants.CLAIM_NAME, NAME_PREFIX + access.name())
			.claim(AppConstants.CLAIM_PORTALS, List.of(access.portalId().toString()))
			.claim(AppConstants.CLAIM_API_KEY_ID, access.keyId().toString())
			.claim(AppConstants.CLAIM_API_KEY_SCOPES, List.copyOf(access.permissions()))
			.issuedAt(now)
			.expiresAt(now.plus(TOKEN_LIFETIME))
			.build();
		SecurityContextHolder.getContext()
			.setAuthentication(new JwtAuthenticationToken(jwt,
					List.of(new SimpleGrantedAuthority(AppConstants.ROLE_PREFIX + AppConstants.ROLE_USER)),
					jwt.getSubject()));
		chain.doFilter(request, response);
	}

}
