-- Notification service: NOTIFICATION_MANAGE (the portal's email settings) for Admin only, because it holds mail credentials.
-- Same approach as V11: grant it to every existing portal's Admin profile (as MemberConstants.SYSTEM_PROFILES does for new
-- portals), then announce the active Admins again so the Notification service's copy is up to date.

-- A. Grant the permission to the existing Admin profiles.
INSERT INTO profile_permission (profile_id, permission)
SELECT pr.id, 'NOTIFICATION_MANAGE'
FROM profile pr
WHERE pr.profile_key = 'ADMIN';

-- B. Announce every active Admin once more with their current profileKey and permissions (same shape as the live event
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
WHERE m.status = 'ACTIVE' AND pr.profile_key = 'ADMIN';
