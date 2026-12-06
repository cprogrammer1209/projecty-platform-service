package com.projecty.platform.modules.apikey.internal.service;

import java.util.List;
import java.util.UUID;

import com.projecty.platform.common.service.ApiKeyAccessService;
import com.projecty.platform.modules.apikey.internal.dto.ApiKeyCreateDTO;
import com.projecty.platform.modules.apikey.internal.dto.ApiKeyCreatedResponseDTO;
import com.projecty.platform.modules.apikey.internal.dto.ApiKeyResponseDTO;

/**
 * The portal's API keys (API-US-01) and the check security makes on every request that carries one.
 */
public interface ApiKeyService extends ApiKeyAccessService {

	List<ApiKeyResponseDTO> list();

	/** Creates a key in the request's portal; the secret is in the response and nowhere else. */
	ApiKeyCreatedResponseDTO create(UUID actorId, String actorName, ApiKeyCreateDTO request);

	/** Stops the key at once. Revoking a revoked key does nothing. */
	ApiKeyResponseDTO revoke(UUID actorId, String actorName, UUID keyId);

}
