CREATE TABLE app_user (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    display_name VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE team (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE team_membership (
    team_id UUID NOT NULL REFERENCES team (id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    role_name VARCHAR(40) NOT NULL,
    PRIMARY KEY (team_id, user_id)
);

CREATE TABLE project (
    id UUID PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(2000),
    owner_id UUID NOT NULL REFERENCES app_user (id),
    team_id UUID REFERENCES team (id),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_project_owner ON project (owner_id);
CREATE INDEX idx_project_team ON project (team_id);

CREATE TABLE environment (
    id UUID PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(80) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE virtualisation_engine (
    id UUID PRIMARY KEY,
    engine_key VARCHAR(40) NOT NULL UNIQUE,
    display_name VARCHAR(80) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE engine_instance (
    id UUID PRIMARY KEY,
    engine_id UUID NOT NULL REFERENCES virtualisation_engine (id),
    name VARCHAR(120) NOT NULL,
    base_url VARCHAR(500) NOT NULL,
    status VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_engine_instance_engine ON engine_instance (engine_id);

CREATE TABLE virtual_service (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES project (id) ON DELETE CASCADE,
    environment_id UUID NOT NULL REFERENCES environment (id),
    engine_instance_id UUID NOT NULL REFERENCES engine_instance (id),
    name VARCHAR(160) NOT NULL,
    base_path VARCHAR(300) NOT NULL,
    status VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_virtual_service_project_name UNIQUE (project_id, name)
);

CREATE INDEX idx_virtual_service_project ON virtual_service (project_id);
CREATE INDEX idx_virtual_service_status ON virtual_service (status);

CREATE TABLE api_mapping (
    id UUID PRIMARY KEY,
    virtual_service_id UUID NOT NULL REFERENCES virtual_service (id) ON DELETE CASCADE,
    http_method VARCHAR(10) NOT NULL,
    url_pattern VARCHAR(500) NOT NULL,
    query_parameters TEXT,
    request_headers TEXT,
    body_pattern TEXT,
    response_status INTEGER NOT NULL,
    response_headers TEXT,
    response_body TEXT,
    fixed_delay_ms INTEGER NOT NULL DEFAULT 0,
    priority INTEGER NOT NULL DEFAULT 5,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_api_mapping_service ON api_mapping (virtual_service_id);

CREATE TABLE api_specification (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES project (id) ON DELETE CASCADE,
    name VARCHAR(160) NOT NULL,
    version_label VARCHAR(40) NOT NULL,
    document TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE scenario (
    id UUID PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    kind VARCHAR(80) NOT NULL,
    description VARCHAR(1000),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE request_log (
    id UUID PRIMARY KEY,
    virtual_service_id UUID REFERENCES virtual_service (id) ON DELETE SET NULL,
    http_method VARCHAR(10) NOT NULL,
    request_url VARCHAR(1000) NOT NULL,
    request_headers TEXT,
    request_body TEXT,
    response_status INTEGER,
    response_body TEXT,
    duration_ms INTEGER,
    occurred_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_request_log_occurred ON request_log (occurred_at DESC);

CREATE TABLE audit_event (
    id UUID PRIMARY KEY,
    actor_email VARCHAR(255),
    action VARCHAR(80) NOT NULL,
    resource_type VARCHAR(80) NOT NULL,
    resource_id UUID,
    detail VARCHAR(2000),
    occurred_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_audit_event_occurred ON audit_event (occurred_at DESC);
