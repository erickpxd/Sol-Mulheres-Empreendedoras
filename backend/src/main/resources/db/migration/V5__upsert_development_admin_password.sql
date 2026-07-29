INSERT INTO users (id, nome, email, senha, role, created_at, updated_at)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    'Admin SOL',
    'admin@sol.test',
    '$2a$10$0zp6Ohai5wItYDgk62Dn2e4kDaExywsvKc5S9SAL/efSSmr0ZG7mS',
    'ADMIN',
    NOW(),
    NOW()
)
ON CONFLICT (email) DO UPDATE
SET
    nome = EXCLUDED.nome,
    senha = EXCLUDED.senha,
    role = EXCLUDED.role,
    updated_at = NOW();
