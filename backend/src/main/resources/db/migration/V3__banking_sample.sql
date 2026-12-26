INSERT INTO app_user (id, email, display_name, password_hash, created_at, updated_at)
VALUES (
    '10000000-0000-0000-0000-000000000001',
    'local@opensv.dev',
    'Local developer',
    NULL,
    NOW(),
    NOW()
);

INSERT INTO team (id, name, created_at, updated_at)
VALUES (
    '20000000-0000-0000-0000-000000000001',
    'Retail payments',
    NOW(),
    NOW()
);

INSERT INTO team_membership (team_id, user_id, role_name)
VALUES (
    '20000000-0000-0000-0000-000000000001',
    '10000000-0000-0000-0000-000000000001',
    'OWNER'
);

INSERT INTO environment (id, code, name, created_at, updated_at)
VALUES
    ('30000000-0000-0000-0000-000000000001', 'DEV', 'Development', NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000002', 'SIT', 'System integration', NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000003', 'UAT', 'User acceptance', NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000004', 'PRE-PRODUCTION', 'Pre-production', NOW(), NOW());

INSERT INTO virtualisation_engine (id, engine_key, display_name, created_at, updated_at)
VALUES (
    '40000000-0000-0000-0000-000000000001',
    'wiremock',
    'WireMock OSS',
    NOW(),
    NOW()
);

INSERT INTO engine_instance (id, engine_id, name, base_url, status, created_at, updated_at)
VALUES (
    '50000000-0000-0000-0000-000000000001',
    '40000000-0000-0000-0000-000000000001',
    'Local WireMock',
    'http://wiremock:8080',
    'RUNNING',
    NOW(),
    NOW()
);

INSERT INTO project (id, name, description, owner_id, team_id, created_at, updated_at)
VALUES (
    '60000000-0000-0000-0000-000000000001',
    'Retail payments',
    'Virtual APIs for account balances, payments, and card authorisation used by the retail bank channels.',
    '10000000-0000-0000-0000-000000000001',
    '20000000-0000-0000-0000-000000000001',
    NOW(),
    NOW()
);

INSERT INTO virtual_service (
    id, project_id, environment_id, engine_instance_id, name, base_path, status, created_at, updated_at
)
VALUES (
    '70000000-0000-0000-0000-000000000001',
    '60000000-0000-0000-0000-000000000001',
    '30000000-0000-0000-0000-000000000001',
    '50000000-0000-0000-0000-000000000001',
    'Account balance',
    '/retail/accounts',
    'STOPPED',
    NOW(),
    NOW()
);

INSERT INTO api_mapping (
    id, virtual_service_id, http_method, url_pattern, query_parameters, request_headers, body_pattern,
    response_status, response_headers, response_body, fixed_delay_ms, priority, created_at, updated_at
)
VALUES (
    '80000000-0000-0000-0000-000000000001',
    '70000000-0000-0000-0000-000000000001',
    'GET',
    '/retail/accounts/{accountId}/balance',
    NULL,
    NULL,
    NULL,
    200,
    '{"Content-Type":"application/json"}',
    '{"accountId":"100245781","currency":"AUD","availableBalance":"1842.55","ledgerBalance":"1900.00"}',
    0,
    5,
    NOW(),
    NOW()
);
