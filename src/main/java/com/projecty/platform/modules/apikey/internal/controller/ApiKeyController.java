package com.projecty.platform.modules.apikey.internal.controller;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import com.projecty.platform.common.constants.AppConstants;
import com.projecty.platform.common.dto.AppResponse;
import com.projecty.platform.common.security.annotation.RequirePermission;
import com.projecty.platform.modules.apikey.internal.dto.ApiKeyCreateDTO;
import com.projecty.platform.modules.apikey.internal.dto.ApiKeyCreatedResponseDTO;
import com.projecty.platform.modules.apikey.internal.dto.ApiKeyResponseDTO;
import com.projecty.platform.modules.apikey.internal.service.ApiKeyService;
import com.projecty.platform.modules.shared.constants.PermissionConstants;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Settings → Developer → API keys. Not part of the public API: a key can't manage keys.
 */
@RestController
@RequestMapping("/api/portal/api-keys")
public class ApiKeyController {

	private final ApiKeyService apiKeyService;

	public ApiKeyController(ApiKeyService apiKeyService) {
		this.apiKeyService = apiKeyService;
	}

	@GetMapping
	@RequirePermission(PermissionConstants.API_KEYS_MANAGE)
	public AppResponse<List<ApiKeyResponseDTO>> list() {
		return AppResponse.ok(this.apiKeyService.list());
	}

	@PostMapping
	@RequirePermission(PermissionConstants.API_KEYS_MANAGE)
	public AppResponse<ApiKeyCreatedResponseDTO> create(@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody ApiKeyCreateDTO request) {
		return AppResponse.ok(this.apiKeyService.create(UUID.fromString(jwt.getSubject()),
				jwt.getClaimAsString(AppConstants.CLAIM_NAME), request));
	}

	@DeleteMapping("/{id}")
	@RequirePermission(PermissionConstants.API_KEYS_MANAGE)
	public AppResponse<ApiKeyResponseDTO> revoke(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return AppResponse.ok(this.apiKeyService.revoke(UUID.fromString(jwt.getSubject()),
				jwt.getClaimAsString(AppConstants.CLAIM_NAME), id));
	}

}
