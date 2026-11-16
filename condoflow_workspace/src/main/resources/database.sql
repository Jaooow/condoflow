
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