package com.projecty.platform.modules.apikey.internal.constants;

import java.time.Duration;
import java.util.Set;

import com.projecty.platform.modules.shared.constants.PermissionConstants;

public final class ApiKeyConstants {

	/**
	 * The permissions an API key can be given: the ones the public endpoints ask for (see {@code @PublicApi}). Anything
	 * else, like managing users or API keys, is refused when a key is created.
	 */
	public static final Set<String> GRANTABLE_PERMISSIONS = Set.of(PermissionConstants.PROJECTS_VIEW,
			PermissionConstants.PROJECTS_CREATE, PermissionConstants.PROJECTS_EDIT, PermissionConstants.PROJECTS_DELETE,
			PermissionConstants.TASKS_VIEW, PermissionConstants.TASKS_CREATE, PermissionConstants.TASKS_EDIT,
			PermissionConstants.TASKS_DELETE, PermissionConstants.CUSTOM_FIELDS_VIEW, PermissionConstants.USERS_VIEW);

	public static final int NAME_MAX_LENGTH = 80;

	public static final int MAX_EXPIRY_DAYS = 730;

	/** Characters of the secret after {@code pyk_} that are kept for display. */
	public static final int DISPLAY_PREFIX_LENGTH = 8;

	/** Key of a revoked API key: {@code denylist:apikey:{keyId}}. Shared contract with the Work service. */
	public static final String DENYLIST_KEY_PREFIX = "denylist:apikey:";

	public static final String DENYLIST_VALUE = "1";

	/** Long enough for every service to have applied the {@code ApiKeyRevoked} event. */
	public static final Duration DENYLIST_TTL = Duration.ofHours(1);

	public static final String ERROR_API_KEY_NOT_FOUND = "API_KEY_NOT_FOUND";

	public static final String ERROR_API_KEY_PERMISSIONS_INVALID = "API_KEY_PERMISSIONS_INVALID";

	public static final String MESSAGE_API_KEY_NOT_FOUND = "API key not found.";

	public static final String MESSAGE_API_KEY_PERMISSIONS_INVALID = "Choose at least one permission, and only ones you have yourself that apply to API keys.";

	public static final String MESSAGE_API_KEY_EXPIRY_INVALID = "The expiry must be between 1 and 730 days.";

	public static final String DETAIL_CREATED = "Created API key \"%s\"";

	public static final String DETAIL_REVOKED = "Revoked API key \"%s\"";

	private ApiKeyConstants() {
	}

}
