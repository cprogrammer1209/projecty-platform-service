package com.projecty.platform.modules.apikey.internal.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.projecty.platform.modules.apikey.internal.entity.ApiKey;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {

	Optional<ApiKey> findByKeyHash(String keyHash);

	List<ApiKey> findByPortalIdOrderByCreatedAtDesc(UUID portalId);

	Optional<ApiKey> findByIdAndPortalId(UUID id, UUID portalId);

}
