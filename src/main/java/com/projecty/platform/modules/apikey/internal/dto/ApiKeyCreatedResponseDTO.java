package com.projecty.platform.modules.apikey.internal.dto;

/**
 * The response to creating a key: the only time the secret is shown.
 */
public record ApiKeyCreatedResponseDTO(ApiKeyResponseDTO key, String secret) {
}
