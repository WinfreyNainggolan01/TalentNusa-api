INSERT INTO identity.roles (id, code, display_name, description, created_at, updated_at, created_by, updated_by)
VALUES
    ('10000000-0000-0000-0000-000000000001', 'ADMIN', 'System Administrator', 'Full platform access', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system'),
    ('10000000-0000-0000-0000-000000000002', 'HR_MANAGER', 'HR Manager', 'Manage employees, organization, recruitment, and announcements', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system'),
    ('10000000-0000-0000-0000-000000000003', 'RECRUITER', 'Talent Recruiter', 'Manage job openings and applicant stages', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system'),
    ('10000000-0000-0000-0000-000000000004', 'MANAGER', 'Department Manager', 'View team attendance and review candidates', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system'),
    ('10000000-0000-0000-0000-000000000005', 'EMPLOYEE', 'Employee', 'Self-service attendance, directory, and peer recognition', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system');

INSERT INTO org.company_profiles (id, legal_name, short_code, tax_id_number, industry, email, phone, headquarters_address, created_at, updated_at, created_by, updated_by)
VALUES
    ('20000000-0000-0000-0000-000000000001', 'PT Talenta Nusa Teknologi', 'TNT', '01.234.567.8-901.000', 'Information Technology', 'people@talentanusa.id', '+62-21-5550199', 'Jl. Jend. Sudirman Kav. 52-53, Jakarta Selatan', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system');

INSERT INTO org.branch_offices (id, code, name, city, address, timezone, active, created_at, updated_at, created_by, updated_by)
VALUES
    ('21000000-0000-0000-0000-000000000001', 'JKT-HQ', 'Jakarta Head Office', 'Jakarta Selatan', 'SCBD Lot 10, Jakarta Selatan', 'Asia/Jakarta', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system'),
    ('21000000-0000-0000-0000-000000000002', 'BDG-TECH', 'Bandung Engineering Hub', 'Bandung', 'Jl. Dipatiukur No. 45, Bandung', 'Asia/Jakarta', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system');

INSERT INTO org.departments (id, code, name, parent_department_id, active, created_at, updated_at, created_by, updated_by)
VALUES
    ('22000000-0000-0000-0000-000000000001', 'PEOPLE', 'People & Culture', NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system'),
    ('22000000-0000-0000-0000-000000000002', 'ENG', 'Platform Engineering', NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system'),
    ('22000000-0000-0000-0000-000000000003', 'PROD', 'Product Management', NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system');

INSERT INTO org.job_positions (id, code, title, level_name, grade_band, active, created_at, updated_at, created_by, updated_by)
VALUES
    ('23000000-0000-0000-0000-000000000001', 'HR-MGR', 'People Operations Manager', 'Manager', 'G6', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system'),
    ('23000000-0000-0000-0000-000000000002', 'BE-SR', 'Senior Backend Engineer', 'Senior', 'G5', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system'),
    ('23000000-0000-0000-0000-000000000003', 'TA-SPEC', 'Talent Acquisition Specialist', 'Specialist', 'G4', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system', 'system');

