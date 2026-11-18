
CREATE DATABASE IF NOT EXISTS condoflow
    CHARACTER SET utf8mb4;

CREATE USER IF NOT EXISTS 'condoflow'@'localhost' IDENTIFIED BY 'condoflow123';
GRANT ALL PRIVILEGES ON condoflow.* TO 'condoflow'@'localhost';

USE condoflow;

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS condominio (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cnpj VARCHAR(18),
    endereco VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    condominio_id INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,
    perfil VARCHAR(20) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_usuario_condominio FOREIGN KEY (condominio_id) REFERENCES condominio (id),
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('SINDICO', 'CONSELHEIRO', 'PORTEIRO', 'MORADOR'))
);

INSERT INTO condominio (nome, endereco)
SELECT 'Edifício Torres do Sol', 'Avenida do Estado, nº 767'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM condominio WHERE nome = 'Edifício Torres do Sol');

CREATE TABLE IF NOT EXISTS bloco (
    id INT AUTO_INCREMENT PRIMARY KEY,
    condominio_id INT NOT NULL,
    nome VARCHAR(50) NOT NULL,
    CONSTRAINT fk_bloco_condominio FOREIGN KEY (condominio_id) REFERENCES condominio (id),
    CONSTRAINT uq_bloco UNIQUE (condominio_id, nome)
);

CREATE TABLE IF NOT EXISTS unidade (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bloco_id INT NOT NULL,
    numero VARCHAR(10) NOT NULL,
    CONSTRAINT fk_unidade_bloco FOREIGN KEY (bloco_id) REFERENCES bloco (id),
    CONSTRAINT uq_unidade UNIQUE (bloco_id, numero)
);

CREATE TABLE IF NOT EXISTS unidade_morador (
    unidade_id INT NOT NULL,
    usuario_id INT NOT NULL,
    tipo VARCHAR(15) NOT NULL,
    PRIMARY KEY (unidade_id, usuario_id),
    CONSTRAINT fk_unidade_morador_unidade FOREIGN KEY (unidade_id) REFERENCES unidade (id),
    CONSTRAINT fk_unidade_morador_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT ck_unidade_morador_tipo CHECK (tipo IN ('PROPRIETARIO', 'INQUILINO'))
);

-- Dados de teste (senha de todos os usuários: 123456)
INSERT IGNORE INTO usuario (condominio_id, nome, email, senha_hash, perfil, ativo) VALUES
 (1, 'Síndico de Teste',      'sindico@condoflow.com.br',      '120000:v1LBXcm4x12Dsk+nkgc3vA==:oPv+/rOOfCYMFI2vS4L5A52xABqO3p6s1XkRlsyDb8E=', 'SINDICO',     TRUE),
 (1, 'Conselheiro de Teste',  'conselheiro@condoflow.com.br',  '120000:v1LBXcm4x12Dsk+nkgc3vA==:oPv+/rOOfCYMFI2vS4L5A52xABqO3p6s1XkRlsyDb8E=', 'CONSELHEIRO', TRUE),
 (1, 'Porteiro de Teste',     'porteiro@condoflow.com.br',     '120000:v1LBXcm4x12Dsk+nkgc3vA==:oPv+/rOOfCYMFI2vS4L5A52xABqO3p6s1XkRlsyDb8E=', 'PORTEIRO',    TRUE),
 (1, 'Morador de Teste',      'morador@condoflow.com.br',      '120000:v1LBXcm4x12Dsk+nkgc3vA==:oPv+/rOOfCYMFI2vS4L5A52xABqO3p6s1XkRlsyDb8E=', 'MORADOR',     TRUE),
 (1, 'Moradora de Teste 2',   'morador2@condoflow.com.br',     '120000:v1LBXcm4x12Dsk+nkgc3vA==:oPv+/rOOfCYMFI2vS4L5A52xABqO3p6s1XkRlsyDb8E=', 'MORADOR',     TRUE);

INSERT IGNORE INTO bloco (condominio_id, nome) VALUES (1, 'Bloco A'), (1, 'Bloco B'), (1, 'Bloco C');

INSERT IGNORE INTO unidade (bloco_id, numero)
SELECT b.id, n.numero
FROM bloco b
CROSS JOIN (SELECT '101' AS numero UNION ALL SELECT '102' UNION ALL SELECT '201' UNION ALL SELECT '202') n
WHERE b.condominio_id = 1;

INSERT IGNORE INTO unidade_morador (unidade_id, usuario_id, tipo)
SELECT u.id, us.id, 'PROPRIETARIO'
FROM unidade u
JOIN bloco b ON b.id = u.bloco_id
JOIN usuario us ON us.email = 'morador@condoflow.com.br'
WHERE b.nome = 'Bloco A' AND u.numero = '101';

INSERT IGNORE INTO unidade_morador (unidade_id, usuario_id, tipo)
SELECT u.id, us.id, 'INQUILINO'
FROM unidade u
JOIN bloco b ON b.id = u.bloco_id
JOIN usuario us ON us.email = 'morador2@condoflow.com.br'
WHERE b.nome = 'Bloco A' AND u.numero = '102';