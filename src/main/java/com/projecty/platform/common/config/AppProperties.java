package com.projecty.platform.common.config;

import java.util.List;

import com.projecty.platform.common.constants.AppConstants;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * App-wide settings under {@code projecty.*}. Module settings live in each module's own properties class.
 * {@code refreshCookie.secure} must be true outside local development (HTTPS only). {@code refreshCookie.sameSite} is
 * Strict unless the Angular app is served from another site than the API; then it must be None, which browsers only
 * accept together with {@code secure}.
 */
@ConfigurationProperties("projecty")
public record AppProperties(String frontendUrl, Cors cors, RefreshCookie refreshCookie) {

	public record Cors(List<String> allowedOrigins) {
	}

	public record RefreshCookie(boolean secure, @DefaultValue(AppConstants.REFRESH_COOKIE_SAME_SITE) String sameSite) {
	}

}
