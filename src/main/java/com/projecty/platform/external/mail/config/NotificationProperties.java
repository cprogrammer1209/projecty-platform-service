package com.projecty.platform.external.mail.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Where the Notification service is and the key that service-to-service calls to it carry.
 */
@ConfigurationProperties("projecty.notification")
public record NotificationProperties(String baseUrl, String serviceKey) {
}
