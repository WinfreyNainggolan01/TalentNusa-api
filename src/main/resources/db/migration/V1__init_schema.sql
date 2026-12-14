CREATE SCHEMA IF NOT EXISTS identity;
CREATE SCHEMA IF NOT EXISTS org;
CREATE SCHEMA IF NOT EXISTS workforce;
CREATE SCHEMA IF NOT EXISTS talent;
CREATE SCHEMA IF NOT EXISTS engagement;

-- ==========================================
-- IDENTITY & ACCESS
-- ==========================================
CREATE TABLE identity.roles (
    id           UUID PRIMARY KEY,
    code         VARCHAR(40) NOT NULL UNIQUE,
    display_name VARCHAR(80) NOT NULL,
    description  VARCHAR(255),
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by   VARCHAR(120),
    updated_by   VARCHAR(120)
);

CREATE TABLE identity.accounts (
    id            UUID PRIMARY KEY,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(150) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    last_login_at TIMESTAMP WITH TIME ZONE,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by    VARCHAR(120),
    updated_by    VARCHAR(120)
);

CREATE TABLE identity.account_roles (
    account_id UUID NOT NULL REFERENCES identity.accounts(id) ON DELETE CASCADE,
    role_id    UUID NOT NULL REFERENCES identity.roles(id) ON DELETE CASCADE,
    PRIMARY KEY (account_id, role_id)
);

CREATE TABLE identity.refresh_tokens (
    id         UUID PRIMARY KEY,
    account_id UUID NOT NULL REFERENCES identity.accounts(id) ON DELETE CASCADE,
    token_hash VARCHAR(128) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked    BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by VARCHAR(120),
    updated_by VARCHAR(120)
);

-- ==========================================
-- ORGANIZATION MASTER DATA
-- ==========================================
CREATE TABLE org.company_profiles (
    id                   UUID PRIMARY KEY,
    legal_name           VARCHAR(150) NOT NULL,
    short_code           VARCHAR(20) NOT NULL UNIQUE,
    tax_id_number        VARCHAR(40),
    industry             VARCHAR(80),
    email                VARCHAR(120),
    phone                VARCHAR(40),
    headquarters_address VARCHAR(255),
    created_at           TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at           TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by           VARCHAR(120),
    updated_by           VARCHAR(120)
);

CREATE TABLE org.branch_offices (
    id         UUID PRIMARY KEY,
    code       VARCHAR(20) NOT NULL UNIQUE,
    name       VARCHAR(120) NOT NULL,
    city       VARCHAR(80) NOT NULL,
    address    VARCHAR(255),
    timezone   VARCHAR(50) NOT NULL DEFAULT 'Asia/Jakarta',
    active     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by VARCHAR(120),
    updated_by VARCHAR(120)
);

CREATE TABLE org.departments (
    id                   UUID PRIMARY KEY,
    code                 VARCHAR(20) NOT NULL UNIQUE,
    name                 VARCHAR(120) NOT NULL,
    parent_department_id UUID REFERENCES org.departments(id),
    active               BOOLEAN NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at           TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by           VARCHAR(120),
    updated_by           VARCHAR(120)
);

CREATE TABLE org.job_positions (
    id         UUID PRIMARY KEY,
    code       VARCHAR(20) NOT NULL UNIQUE,
    title      VARCHAR(120) NOT NULL,
    level_name VARCHAR(50) NOT NULL,
    grade_band VARCHAR(20),
    active     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by VARCHAR(120),
    updated_by VARCHAR(120)
);

-- ==========================================
-- WORKFORCE & ATTENDANCE
-- ==========================================
CREATE TABLE workforce.employees (
    id              UUID PRIMARY KEY,
    account_id      UUID UNIQUE REFERENCES identity.accounts(id),
    employee_code   VARCHAR(30) NOT NULL UNIQUE,
    full_name       VARCHAR(150) NOT NULL,
    work_email      VARCHAR(150) NOT NULL UNIQUE,
    phone_number    VARCHAR(30),
    branch_id       UUID NOT NULL REFERENCES org.branch_offices(id),
    department_id   UUID NOT NULL REFERENCES org.departments(id),
    position_id     UUID NOT NULL REFERENCES org.job_positions(id),
    manager_id      UUID REFERENCES workforce.employees(id),
    employment_type VARCHAR(30) NOT NULL,
    status          VARCHAR(30) NOT NULL,
    join_date       DATE NOT NULL,
    resign_date     DATE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by      VARCHAR(120),
    updated_by      VARCHAR(120)
);

CREATE TABLE workforce.employee_mutations (
    id                 UUID PRIMARY KEY,
    employee_id        UUID NOT NULL REFERENCES workforce.employees(id) ON DELETE CASCADE,
    mutation_type      VARCHAR(40) NOT NULL,
    from_branch_id     UUID REFERENCES org.branch_offices(id),
    to_branch_id       UUID REFERENCES org.branch_offices(id),
    from_department_id UUID REFERENCES org.departments(id),
    to_department_id   UUID REFERENCES org.departments(id),
    from_position_id   UUID REFERENCES org.job_positions(id),
    to_position_id     UUID REFERENCES org.job_positions(id),
    effective_date     DATE NOT NULL,
    reason             VARCHAR(255),
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by         VARCHAR(120),
    updated_by         VARCHAR(120)
);

CREATE TABLE workforce.attendance_records (
    id                  UUID PRIMARY KEY,
    employee_id         UUID NOT NULL REFERENCES workforce.employees(id) ON DELETE CASCADE,
    work_date           DATE NOT NULL,
    scheduled_in        TIME NOT NULL,
    scheduled_out       TIME NOT NULL,
    clock_in_at         TIMESTAMP WITH TIME ZONE,
    clock_out_at        TIMESTAMP WITH TIME ZONE,
    channel             VARCHAR(20),
    status              VARCHAR(20) NOT NULL,
    late_minutes        INTEGER,
    early_leave_minutes INTEGER,
    notes               VARCHAR(255),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by          VARCHAR(120),
    updated_by          VARCHAR(120),
    CONSTRAINT uk_attendance_employee_date UNIQUE (employee_id, work_date)
);

CREATE INDEX idx_attendance_work_date ON workforce.attendance_records(work_date);

-- ==========================================
-- TALENT ACQUISITION
-- ==========================================
CREATE TABLE talent.job_openings (
    id               UUID PRIMARY KEY,
    requisition_code VARCHAR(30) NOT NULL UNIQUE,
    title            VARCHAR(150) NOT NULL,
    department_id    UUID NOT NULL REFERENCES org.departments(id),
    branch_id        UUID NOT NULL REFERENCES org.branch_offices(id),
    employment_type  VARCHAR(30) NOT NULL,
    headcount        INTEGER NOT NULL,
    status           VARCHAR(20) NOT NULL,
    closing_date     DATE,
    description      TEXT,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by       VARCHAR(120),
    updated_by       VARCHAR(120)
);

CREATE TABLE talent.applicants (
    id               UUID PRIMARY KEY,
    opening_id       UUID NOT NULL REFERENCES talent.job_openings(id) ON DELETE CASCADE,
    full_name        VARCHAR(150) NOT NULL,
    email            VARCHAR(150) NOT NULL,
    phone            VARCHAR(40),
    source           VARCHAR(60),
    stage            VARCHAR(30) NOT NULL,
    assessment_score INTEGER,
    reviewer_notes   VARCHAR(500),
    applied_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by       VARCHAR(120),
    updated_by       VARCHAR(120)
);

-- ==========================================
-- ENGAGEMENT & COMMUNICATIONS
-- ==========================================
CREATE TABLE engagement.announcements (
    id           UUID PRIMARY KEY,
    title        VARCHAR(150) NOT NULL,
    category     VARCHAR(40) NOT NULL,
    content      TEXT NOT NULL,
    pinned       BOOLEAN NOT NULL DEFAULT FALSE,
    published_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by   VARCHAR(120),
    updated_by   VARCHAR(120)
);

CREATE TABLE engagement.recognition_entries (
    id                    UUID PRIMARY KEY,
    sender_employee_id    UUID NOT NULL REFERENCES workforce.employees(id),
    recipient_employee_id UUID NOT NULL REFERENCES workforce.employees(id),
    core_value            VARCHAR(30) NOT NULL,
    points                INTEGER NOT NULL,
    message               VARCHAR(400) NOT NULL,
    created_at            TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at            TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by            VARCHAR(120),
    updated_by            VARCHAR(120)
);

