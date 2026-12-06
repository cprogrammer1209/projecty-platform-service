package com.projecty.platform.modules.apikey.internal.mapper;

import java.time.Instant;

import com.projecty.platform.modules.apikey.internal.dto.ApiKeyResponseDTO;
import com.projecty.platform.modules.apikey.internal.entity.ApiKey;

import org.springframework.stereotype.Component;

@Component
public class ApiKeyMapper {

	public ApiKeyResponseDTO toResponse(ApiKey key, String createdByName, Instant now) {
		String status = key.getRevokedAt() != null ? "REVOKED" : key.isUsable(now) ? "ACTIVE" : "EXPIRED";
		return new ApiKeyResponseDTO(key.getId(), key.getName(), key.getPrefix(),
				key.getPermissions().stream().sorted().toList(), key.getCreatedBy(), createdByName, key.getCreatedAt(),
				key.getExpiresAt(), key.getRevokedAt(), status);
	}

}
