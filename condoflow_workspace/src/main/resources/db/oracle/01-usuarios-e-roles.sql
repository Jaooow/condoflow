-- CondoFlow | 01 - Usuários e roles
-- Executar como SYS (SYSDBA), pois só o SYS pode conceder EXECUTE em DBMS_MVIEW e DBMS_RANDOM

ALTER SESSION SET CONTAINER = XEPDB1;


BEGIN
    FOR u IN (SELECT username FROM dba_users
               WHERE username IN ('CF_APP', 'CF_LEITOR', 'CF_GESTOR', 'CONDOFLOW')) LOOP
        EXECUTE IMMEDIATE 'DROP USER ' || u.username || ' CASCADE';
    END LOOP;
    FOR r IN (SELECT role FROM dba_roles
               WHERE role IN ('CF_ADMIN', 'CF_ANALISTA', 'CF_OPERACIONAL')) LOOP
        EXECUTE IMMEDIATE 'DROP ROLE ' || r.role;
    END LOOP;
END;
/

-- Dono do schema: cria e é dono de todas as tabelas, views e procedures
CREATE USER condoflow IDENTIFIED BY condoflow123
    DEFAULT TABLESPACE users QUOTA UNLIMITED ON users;

GRANT CREATE SESSION, CREATE TABLE, CREATE VIEW, CREATE PROCEDURE,
      CREATE TRIGGER, CREATE SEQUENCE, CREATE MATERIALIZED VIEW TO condoflow;

GRANT EXECUTE ON DBMS_MVIEW  TO condoflow;   -- refresh da view materializada
GRANT EXECUTE ON DBMS_RANDOM TO condoflow;   -- gerador da massa de dados

-- Papéis
CREATE ROLE cf_admin;       -- acesso total aos objetos do CondoFlow
CREATE ROLE cf_analista;     -- apenas VIEWS gerenciais
CREATE ROLE cf_operacional;  -- VIEWS (leitura) + PROCEDURES (escrita)

-- Usuários de cada perfil (cf_leitor: usuário e role não podem ter o mesmo nome)
CREATE USER cf_app IDENTIFIED BY cfapp123;
CREATE USER cf_leitor IDENTIFIED BY cfleitor123;
CREATE USER cf_gestor IDENTIFIED BY cfgestor123;

GRANT CREATE SESSION TO cf_app, cf_leitor, cf_gestor;
GRANT cf_operacional TO cf_app;
GRANT cf_analista    TO cf_leitor;
GRANT cf_admin       TO cf_gestor;


