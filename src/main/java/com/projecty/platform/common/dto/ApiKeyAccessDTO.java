package com.projecty.platform.common.dto;

import java.util.Set;
import java.util.UUID;

/**
 * A usable API key as security sees it: the portal it belongs to, the member it acts as and the permissions it was
 * given. The effective permissions are these, limited to what that member still has.
 */
public record ApiKeyAccessDTO(UUID keyId, UUID portalId, UUID createdBy, String name, Set<String> permissions) {
}
