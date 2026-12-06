package com.projecty.platform.modules.apikey.internal.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * An API key as listed. The secret is never part of it; {@code status} is ACTIVE, EXPIRED or REVOKED.
 */
public record ApiKeyResponseDTO(UUID id, String name, String prefix, List<String> permissions, UUID createdBy,
		String createdByName, Instant createdAt, Instant expiresAt, Instant revokedAt, String status) {
}
