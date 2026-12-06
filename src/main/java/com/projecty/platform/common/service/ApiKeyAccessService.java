package com.projecty.platform.common.service;

import java.util.Optional;

import com.projecty.platform.common.dto.ApiKeyAccessDTO;

/**
 * Port for authenticating an API key. Defined here so common/ needn't import a module; implemented by the apikey module.
 */
public interface ApiKeyAccessService {

	/**
	 * The key behind this secret, or empty if it is unknown, revoked or expired.
	 */
	Optional<ApiKeyAccessDTO> resolve(String secret);

}
