-- Seed inicial para desenvolvimento e testes (senha padrão: Easy@123)

INSERT INTO empresas (id, nome, documento, status)
VALUES (
    '11111111-1111-1111-1111-111111111111',
    'Empresa Demonstração',
    '00.000.000/0001-00',
    'ATIVO'
);

INSERT INTO estoques (id, empresa_id, nome, endereco)
VALUES (
    '22222222-2222-2222-2222-222222222222',
    '11111111-1111-1111-1111-111111111111',
    'Estoque Central',
    'Depósito Principal'
);

INSERT INTO usuarios (id, nome, email, senha_hash, perfil, status)
VALUES
    (
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1',
        'Administrador',
        'admin@easyinventory.com',
        '$2a$10$YgM1qPateHvT7v6f2hFW1.GjTm/j7mmYKs0cVglABFmAKaJmSR6Cm',
        'ADMIN',
        'ATIVO'
    ),
    (
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2',
        'Supervisor',
        'supervisor@easyinventory.com',
        '$2a$10$YgM1qPateHvT7v6f2hFW1.GjTm/j7mmYKs0cVglABFmAKaJmSR6Cm',
        'SUPERVISOR',
        'ATIVO'
    ),
    (
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3',
        'Operador',
        'operador@easyinventory.com',
        '$2a$10$YgM1qPateHvT7v6f2hFW1.GjTm/j7mmYKs0cVglABFmAKaJmSR6Cm',
        'OPERADOR',
        'ATIVO'
    );

INSERT INTO empresa_usuarios (id, empresa_id, usuario_id, perfil)
VALUES
    (
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1',
        '11111111-1111-1111-1111-111111111111',
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1',
        'ADMIN'
    ),
    (
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb2',
        '11111111-1111-1111-1111-111111111111',
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2',
        'SUPERVISOR'
    ),
    (
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb3',
        '11111111-1111-1111-1111-111111111111',
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3',
        'OPERADOR'
    );
