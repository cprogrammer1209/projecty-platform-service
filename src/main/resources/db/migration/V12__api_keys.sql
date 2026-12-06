-- API keys (Step 22): a secret an outside program sends as "Authorization: Bearer pyk_...". Only the hash is stored.
-- A key acts as the member who created it, with the permissions listed in api_key_permission.
CREATE TABLE api_key (
    id         UUID PRIMARY KEY,
    portal_id  UUID         NOT NULL REFERENCES portal (id),
    name       VARCHAR(80)  NOT NULL,
    prefix     VARCHAR(20)  NOT NULL,
    key_hash   VARCHAR(64)  NOT NULL UNIQUE,
    created_by UUID         NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL,
    expires_at TIMESTAMPTZ,
    revoked_at TIMESTAMPTZ
);

CREATE INDEX ix_api_key_portal ON api_key (portal_id, created_at DESC);

CREATE TABLE api_key_permission (
    api_key_id UUID        NOT NULL REFERENCES api_key (id),
    permission VARCHAR(60) NOT NULL,
    PRIMARY KEY (api_key_id, permission)
);

-- Only Admins manage API keys (same as MemberConstants.SYSTEM_PROFILES does for new portals). The permission is enforced by
-- this service alone, so there is no member re-announcement.
INSERT INTO profile_permission (profile_id, permission)
SELECT pr.id, 'API_KEYS_MANAGE'
FROM profile pr
WHERE pr.profile_key = 'ADMIN';
