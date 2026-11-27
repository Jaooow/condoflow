-- =============================================================================
-- CondoFlow | 99 - Apaga TUDO (executar como SYSTEM). Pare o Tomcat antes.
-- Depois, recomece por 01-usuarios-e-roles.sql.
-- =============================================================================
BEGIN
    FOR u IN (SELECT username FROM dba_users
               WHERE username IN ('CF_APP', 'CF_ANALISTA', 'CF_GESTOR', 'CONDOFLOW')) LOOP
        EXECUTE IMMEDIATE 'DROP USER ' || u.username || ' CASCADE';
    END LOOP;
    FOR r IN (SELECT role FROM dba_roles WHERE role IN ('CF_ADMIN', 'CF_ANALISTA', 'CF_OPERACIONAL')) LOOP
        EXECUTE IMMEDIATE 'DROP ROLE ' || r.role;
    END LOOP;
END;
/
