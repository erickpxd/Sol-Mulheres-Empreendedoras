INSERT INTO users (id, nome, email, senha, role, created_at, updated_at)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    'Admin SOL',
    'admin@sol.test',
    '$2b$10$6JtNZGZATHTPRCQJy2a5GeTk0xwCxHMuyfce3XDFCPYrBUiBjOPAK',
    'ADMIN',
    NOW(),
    NOW()
)
ON CONFLICT (email) DO NOTHING;
