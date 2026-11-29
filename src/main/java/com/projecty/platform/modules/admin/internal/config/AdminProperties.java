package com.projecty.platform.modules.admin.internal.config;

import java.time.Duration;

import com.projecty.platform.modules.admin.internal.constants.AdminConstants;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Admin console sessions are shorter than customer ones. {@code bootstrap} creates the first admin when none
 * exists; leave its email blank to skip.
 */
@ConfigurationProperties("projecty.admin")
public record AdminProperties(Duration idleTimeout, Duration absoluteTimeout, boolean refreshCookieSecure,
		@DefaultValue(AdminConstants.REFRESH_COOKIE_SAME_SITE) String refreshCookieSameSite, int lockoutMaxAttempts, Duration lockoutWindow, Duration lockoutDuration, Bootstrap bootstrap) {

	public record Bootstrap(String email, String password, String fullName) {
	}

}
