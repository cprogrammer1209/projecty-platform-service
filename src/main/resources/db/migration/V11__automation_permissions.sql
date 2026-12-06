-- Automation service: AUTOMATION_VIEW for Admin, Manager and Employee; AUTOMATION_MANAGE and AUTOMATION_EXECUTE for Admin and
-- Manager. Same approach as V8 to V10: grant them to every existing portal's system profiles (as MemberConstants.SYSTEM_PROFILES
-- does for new portals), then announce every active member again so the Automation service's copy is up to date.

-- A. Grant the permissions to the existing system profiles.
INSERT INTO profile_permission (profile_id, permission)
SELECT pr.id, 'AUTOMATION_VIEW'
FROM profile pr
WHERE pr.profile_key IN ('ADMIN', 'MANAGER', 'EMPLOYEE');

INSERT INTO profile_permission (profile_id, permission)
SELECT pr.id, p.permission
FROM profile pr
CROSS JOIN (VALUES ('AUTOMATION_MANAGE'), ('AUTOMATION_EXECUTE')) AS p (permission)
WHERE pr.profile_key IN ('ADMIN', 'MANAGER');

-- B. Announce every active member once more with their current profileKey and permissions (same shape as the live event
-- plus "backfill": true). A consumer applies a repeated UserActivated safely.
INSERT INTO outbox_event (id, portal_id, aggregate_type, aggregate_id, event_type, payload, created_at)
SELECT gen_random_uuid(), m.portal_id, 'MEMBER', m.user_id, 'UserActivated',
       jsonb_build_object('portalId', m.portal_id, 'userId', m.user_id, 'profileId', m.profile_id,
                          'profileKey', pr.profile_key,
                          'permissions', COALESCE((SELECT jsonb_agg(pp.permission ORDER BY pp.permission)
                                                   FROM profile_permission pp WHERE pp.profile_id = pr.id), '[]'::jsonb),
                          'backfill', true),
       now()
FROM portal_member m
JOIN profile pr ON pr.id = m.profile_id
WHERE m.status = 'ACTIVE';
