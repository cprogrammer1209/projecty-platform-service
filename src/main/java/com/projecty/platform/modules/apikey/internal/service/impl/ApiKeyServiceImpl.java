package com.projecty.platform.modules.apikey.internal.service.impl;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.projecty.platform.common.constants.AppConstants;
import com.projecty.platform.common.dto.ApiKeyAccessDTO;
import com.projecty.platform.common.exception.AppException;
import com.projecty.platform.common.service.PortalAccessService;
import com.projecty.platform.common.service.RequestPortalContext;
import com.projecty.platform.external.redis.service.KeyValueStore;
import com.projecty.platform.modules.account.api.UserLookUpService;
import com.projecty.platform.modules.account.api.dto.UserResponseDTO;
import com.projecty.platform.modules.apikey.internal.constants.ApiKeyConstants;
import com.projecty.platform.modules.apikey.internal.dto.ApiKeyCreateDTO;
import com.projecty.platform.modules.apikey.internal.dto.ApiKeyCreatedResponseDTO;
import com.projecty.platform.modules.apikey.internal.dto.ApiKeyResponseDTO;
import com.projecty.platform.modules.apikey.internal.entity.ApiKey;
import com.projecty.platform.modules.apikey.internal.mapper.ApiKeyMapper;
import com.projecty.platform.modules.apikey.internal.repository.ApiKeyRepository;
import com.projecty.platform.modules.apikey.internal.service.ApiKeyService;
import com.projecty.platform.modules.audit.api.AuditWriteService;
import com.projecty.platform.modules.audit.api.dto.AuditEventCreateDTO;
import com.projecty.platform.modules.outbox.api.OutboxWriteService;
import com.projecty.platform.modules.outbox.api.dto.OutboxEventCreateDTO;
import com.projecty.platform.modules.shared.constants.AuditEventConstants;
import com.projecty.platform.modules.shared.constants.OutboxEventConstants;
import com.projecty.platform.modules.shared.helper.OpaqueTokenHelper;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Composite service: owns API keys. Creating or revoking a key is audited and published as an event in the same
 * transaction; the Work service keeps its own copy of the keys from those events.
 */
@Service
public class ApiKeyServiceImpl implements ApiKeyService {

	private final ApiKeyRepository repository;

	private final PortalAccessService portalAccessService;

	private final RequestPortalContext portalContext;

	private final UserLookUpService userLookUpService;

	private final AuditWriteService auditWriteService;

	private final OutboxWriteService outboxWriteService;

	private final KeyValueStore keyValueStore;

	private final ApiKeyMapper mapper;

	private final Clock clock;

	public ApiKeyServiceImpl(ApiKeyRepository repository, PortalAccessService portalAccessService,
			RequestPortalContext portalContext, UserLookUpService userLookUpService,
			AuditWriteService auditWriteService, OutboxWriteService outboxWriteService, KeyValueStore keyValueStore,
			ApiKeyMapper mapper, Clock clock) {
		this.repository = repository;
		this.portalAccessService = portalAccessService;
		this.portalContext = portalContext;
		this.userLookUpService = userLookUpService;
		this.auditWriteService = auditWriteService;
		this.outboxWriteService = outboxWriteService;
		this.keyValueStore = keyValueStore;
		this.mapper = mapper;
		this.clock = clock;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ApiKeyResponseDTO> list() {
		UUID portalId = this.portalContext.requirePortalId();
		List<ApiKey> keys = this.repository.findByPortalIdOrderByCreatedAtDesc(portalId);
		Map<UUID, String> names = this.userLookUpService.findByIds(keys.stream().map(ApiKey::getCreatedBy).distinct().toList())
			.stream()
			.collect(Collectors.toMap(UserResponseDTO::id, UserResponseDTO::fullName, (a, b) -> a));
		Instant now = this.clock.instant();
		return keys.stream().map((k) -> this.mapper.toResponse(k, names.get(k.getCreatedBy()), now)).toList();
	}

	@Override
	@Transactional
	public ApiKeyCreatedResponseDTO create(UUID actorId, String actorName, ApiKeyCreateDTO request) {
		UUID portalId = this.portalContext.requirePortalId();
		Set<String> permissions = Set.copyOf(request.permissions());
		Set<String> own = this.portalAccessService.permissions(portalId, actorId);
		if (permissions.isEmpty() || !ApiKeyConstants.GRANTABLE_PERMISSIONS.containsAll(permissions)
				|| !own.containsAll(permissions)) {
			throw new AppException(HttpStatus.BAD_REQUEST, ApiKeyConstants.ERROR_API_KEY_PERMISSIONS_INVALID,
					ApiKeyConstants.MESSAGE_API_KEY_PERMISSIONS_INVALID);
		}
		Instant now = this.clock.instant();
		Integer days = request.expiresInDays();
		if (days != null && (days < 1 || days > ApiKeyConstants.MAX_EXPIRY_DAYS)) {
			throw new AppException(HttpStatus.BAD_REQUEST, AppConstants.ERROR_VALIDATION_FAILED,
					ApiKeyConstants.MESSAGE_API_KEY_EXPIRY_INVALID);
		}
		String secret = AppConstants.API_KEY_PREFIX + OpaqueTokenHelper.generate();
		String prefix = secret.substring(0, AppConstants.API_KEY_PREFIX.length() + ApiKeyConstants.DISPLAY_PREFIX_LENGTH);
		String name = request.name().strip();
		ApiKey key = this.repository.save(new ApiKey(portalId, name, prefix, OpaqueTokenHelper.hash(secret), permissions,
				actorId, now, days == null ? null : now.plus(Duration.ofDays(days))));

		Map<String, Object> payload = new HashMap<>();
		payload.put("portalId", portalId);
		payload.put("keyId", key.getId());
		payload.put("keyHash", key.getKeyHash());
		payload.put("name", name);
		payload.put("permissions", permissions.stream().sorted().toList());
		payload.put("createdBy", actorId);
		payload.put("expiresAt", key.getExpiresAt() == null ? null : key.getExpiresAt().toString());
		this.outboxWriteService.publish(new OutboxEventCreateDTO(portalId, OutboxEventConstants.AGGREGATE_API_KEY,
				key.getId(), OutboxEventConstants.EVENT_API_KEY_CREATED, actorId, actorName, payload));
		this.auditWriteService.record(new AuditEventCreateDTO(AuditEventConstants.CATEGORY_SECURITY,
				AuditEventConstants.ACTION_API_KEY_CREATED, AuditEventConstants.ACTOR_USER, actorId, actorName, portalId,
				null, name, ApiKeyConstants.DETAIL_CREATED.formatted(name)));
		return new ApiKeyCreatedResponseDTO(this.mapper.toResponse(key, actorName, now), secret);
	}

	@Override
	@Transactional
	public ApiKeyResponseDTO revoke(UUID actorId, String actorName, UUID keyId) {
		UUID portalId = this.portalContext.requirePortalId();
		ApiKey key = this.repository.findByIdAndPortalId(keyId, portalId)
			.orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ApiKeyConstants.ERROR_API_KEY_NOT_FOUND,
					ApiKeyConstants.MESSAGE_API_KEY_NOT_FOUND));
		Instant now = this.clock.instant();
		if (key.getRevokedAt() == null) {
			key.revoke(now);
			this.outboxWriteService.publish(new OutboxEventCreateDTO(portalId, OutboxEventConstants.AGGREGATE_API_KEY,
					key.getId(), OutboxEventConstants.EVENT_API_KEY_REVOKED, actorId, actorName,
					Map.of("portalId", portalId, "keyId", key.getId(), "revokedByUserId", actorId)));
			this.auditWriteService.record(new AuditEventCreateDTO(AuditEventConstants.CATEGORY_SECURITY,
					AuditEventConstants.ACTION_API_KEY_REVOKED, AuditEventConstants.ACTOR_USER, actorId, actorName,
					portalId, null, key.getName(), ApiKeyConstants.DETAIL_REVOKED.formatted(key.getName())));
			denyAfterCommit(key.getId());
		}
		return this.mapper.toResponse(key, null, now);
	}

	/** Other services learn of the revocation from the event; this closes the gap until they have applied it. */
	private void denyAfterCommit(UUID keyId) {
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				ApiKeyServiceImpl.this.keyValueStore.put(ApiKeyConstants.DENYLIST_KEY_PREFIX + keyId,
						ApiKeyConstants.DENYLIST_VALUE, ApiKeyConstants.DENYLIST_TTL);
			}
		});
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<ApiKeyAccessDTO> resolve(String secret) {
		return this.repository.findByKeyHash(OpaqueTokenHelper.hash(secret))
			.filter((k) -> k.isUsable(this.clock.instant()))
			.map((k) -> new ApiKeyAccessDTO(k.getId(), k.getPortalId(), k.getCreatedBy(), k.getName(),
					Set.copyOf(k.getPermissions())));
	}

}
