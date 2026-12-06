package com.projecty.platform.modules.apikey.internal.entity;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

/**
 * A secret an outside program uses instead of a login (API-US-01). Only the hash of the secret is stored. The key acts
 * as the member who created it, with the permissions it was given.
 */
@Entity
@Table(name = "api_key")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ApiKey {

	@Id
	@UuidGenerator(style = UuidGenerator.Style.VERSION_7)
	private UUID id;

	private UUID portalId;

	private String name;

	/** The first characters of the secret, to recognise the key in the list. */
	private String prefix;

	private String keyHash;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "api_key_permission", joinColumns = @JoinColumn(name = "api_key_id"))
	@Column(name = "permission")
	private Set<String> permissions = new HashSet<>();

	private UUID createdBy;

	@Column(updatable = false)
	private Instant createdAt;

	private Instant expiresAt;

	private Instant revokedAt;

	public ApiKey(UUID portalId, String name, String prefix, String keyHash, Set<String> permissions, UUID createdBy,
			Instant now, Instant expiresAt) {
		this.portalId = portalId;
		this.name = name;
		this.prefix = prefix;
		this.keyHash = keyHash;
		this.permissions = new HashSet<>(permissions);
		this.createdBy = createdBy;
		this.createdAt = now;
		this.expiresAt = expiresAt;
	}

	public boolean isUsable(Instant now) {
		return this.revokedAt == null && (this.expiresAt == null || now.isBefore(this.expiresAt));
	}

	public void revoke(Instant now) {
		this.revokedAt = now;
	}

}
