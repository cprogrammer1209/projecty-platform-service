package com.projecty.platform.external.mail.dto;

/**
 * A provider-neutral email: a message and one action button. The Notification service renders it.
 */
public record EmailMessageDTO(String to, String subject, String message, String actionLabel, String actionUrl) {
}
