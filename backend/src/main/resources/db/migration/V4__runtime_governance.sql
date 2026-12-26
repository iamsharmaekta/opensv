ALTER TABLE api_mapping
    ADD COLUMN fault_type VARCHAR(40),
    ADD COLUMN templating_enabled BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE scenario
    ADD COLUMN http_status INTEGER,
    ADD COLUMN delay_ms INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN fault_type VARCHAR(40),
    ADD COLUMN response_body TEXT;

ALTER TABLE request_log
    ADD COLUMN engine_request_id VARCHAR(80);

CREATE UNIQUE INDEX uq_request_log_engine_request ON request_log (engine_request_id);

ALTER TABLE app_user
    ADD COLUMN role_name VARCHAR(40) NOT NULL DEFAULT 'VIEWER';

CREATE TABLE project_permission (
    project_id UUID NOT NULL REFERENCES project (id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    role_name VARCHAR(40) NOT NULL,
    PRIMARY KEY (project_id, user_id)
);

UPDATE app_user
SET password_hash = '$2y$05$rSXRXQO1I84npGEOoyzfa.f8L4feUzNGoPUFxGhsbH6FQz6VGMlSG',
    role_name = 'ADMIN'
WHERE email = 'local@opensv.dev';

INSERT INTO virtualisation_engine (id, engine_key, display_name, created_at, updated_at)
VALUES (
    '40000000-0000-0000-0000-000000000002',
    'memory',
    'In-memory engine',
    NOW(),
    NOW()
);

INSERT INTO engine_instance (id, engine_id, name, base_url, status, created_at, updated_at)
VALUES (
    '50000000-0000-0000-0000-000000000002',
    '40000000-0000-0000-0000-000000000002',
    'Local in-memory',
    'memory://local',
    'RUNNING',
    NOW(),
    NOW()
);

INSERT INTO scenario (id, name, kind, description, http_status, delay_ms, fault_type, response_body, created_at, updated_at)
VALUES
    ('90000000-0000-0000-0000-000000000001', 'Successful response', 'SUCCESS', 'Return HTTP 200 with the mapping body.', 200, 0, NULL, NULL, NOW(), NOW()),
    ('90000000-0000-0000-0000-000000000002', 'Validation failure', 'HTTP_400', 'Return HTTP 400 for invalid input.', 400, 0, NULL, '{"error":"validation_failed"}', NOW(), NOW()),
    ('90000000-0000-0000-0000-000000000003', 'Authentication failure', 'HTTP_401', 'Return HTTP 401 when credentials are missing.', 401, 0, NULL, '{"error":"unauthenticated"}', NOW(), NOW()),
    ('90000000-0000-0000-0000-000000000004', 'Forbidden', 'HTTP_403', 'Return HTTP 403 for insufficient permission.', 403, 0, NULL, '{"error":"forbidden"}', NOW(), NOW()),
    ('90000000-0000-0000-0000-000000000005', 'Not found', 'HTTP_404', 'Return HTTP 404 for an unknown resource.', 404, 0, NULL, '{"error":"not_found"}', NOW(), NOW()),
    ('90000000-0000-0000-0000-000000000006', 'Server error', 'HTTP_500', 'Return HTTP 500 for an unexpected failure.', 500, 0, NULL, '{"error":"server_error"}', NOW(), NOW()),
    ('90000000-0000-0000-0000-000000000007', 'Service unavailable', 'HTTP_503', 'Return HTTP 503 when the downstream is offline.', 503, 0, NULL, '{"error":"unavailable"}', NOW(), NOW()),
    ('90000000-0000-0000-0000-000000000008', 'High latency', 'LATENCY', 'Delay the stub response by two seconds.', 200, 2000, NULL, NULL, NOW(), NOW()),
    ('90000000-0000-0000-0000-000000000009', 'Timeout', 'TIMEOUT', 'Hold the response long enough for the client to time out.', 200, 15000, NULL, NULL, NOW(), NOW()),
    ('90000000-0000-0000-0000-000000000010', 'Connection failure', 'CONNECTION_FAILURE', 'Reset the connection instead of returning a body.', 200, 0, 'CONNECTION_RESET_BY_PEER', NULL, NOW(), NOW()),
    ('90000000-0000-0000-0000-000000000011', 'Stateful payment sequence', 'STATEFUL', 'Authorise a payment, then capture it on the next call.', 200, 0, NULL, '{"state":"authorised"}', NOW(), NOW());

INSERT INTO api_specification (id, project_id, name, version_label, document, created_at, updated_at)
VALUES (
    'a0000000-0000-0000-0000-000000000001',
    '60000000-0000-0000-0000-000000000001',
    'Retail accounts',
    '1.0.0',
    '{"openapi":"3.0.3","info":{"title":"Retail accounts","version":"1.0.0"},"paths":{"/retail/accounts/{accountId}/balance":{"get":{"summary":"Account balance","responses":{"200":{"description":"Balance","content":{"application/json":{"example":{"accountId":"100245781","currency":"AUD","availableBalance":"1842.55"}}}}}}}}}',
    NOW(),
    NOW()
);

INSERT INTO project_permission (project_id, user_id, role_name)
VALUES (
    '60000000-0000-0000-0000-000000000001',
    '10000000-0000-0000-0000-000000000001',
    'OWNER'
);
