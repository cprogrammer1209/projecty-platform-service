package com.projecty.platform.modules.apikey.internal.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import com.projecty.platform.modules.apikey.internal.constants.ApiKeyConstants;

/**
 * @param expiresInDays days until the key stops working, or null for a key that does not expire
 * @param permissions permission names the key may use
 */
public record ApiKeyCreateDTO(@NotBlank @Size(max = ApiKeyConstants.NAME_MAX_LENGTH) String name, Integer expiresInDays,
		@NotEmpty Set<String> permissions) {
}
