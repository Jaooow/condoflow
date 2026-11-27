-- =============================================================================
-- CondoFlow | 07 - Controle de acesso: GRANTs às roles (executar como CONDOFLOW)
-- (usuários e roles foram criados em 01-usuarios-e-roles.sql)
--
--   CF_OPERACIONAL (usuário da aplicação web, cf_app): lê pelas VIEWS e grava só
--                  pelas PROCEDURES. NÃO tem acesso direto a nenhuma tabela.
--   CF_ANALISTA    (cf_analista): somente leitura das views gerenciais. Não vê senhas,
--                  usuários nem a view de login.
--   CF_ADMIN       (cf_gestor): acesso total aos objetos do CondoFlow.
-- =============================================================================

-- ---- CF_OPERACIONAL ------------------------------------------------------
BEGIN
    -- leitura: todas as views e a view materializada
    FOR o IN (SELECT object_name FROM user_objects
               WHERE object_type = 'VIEW' OR object_name = 'MV_INADIMPLENCIA_UF'
              GROUP BY object_name) LOOP
        EXECUTE IMMEDIATE 'GRANT SELECT ON ' || o.object_name || ' TO cf_operacional';
    END LOOP;
    -- escrita: somente procedures
    FOR o IN (SELECT object_name FROM user_objects WHERE object_type = 'PROCEDURE') LOOP
        EXECUTE IMMEDIATE 'GRANT EXECUTE ON ' || o.object_name || ' TO cf_operacional';
    END LOOP;
END;
/

-- ---- CF_ANALISTA (apenas views gerenciais, sem dados de login) --------------
GRANT SELECT ON vw_regiao                 TO cf_analista;
GRANT SELECT ON vw_uf                     TO cf_analista;
GRANT SELECT ON vw_municipio              TO cf_analista;
GRANT SELECT ON vw_condominio_geografia   TO cf_analista;
GRANT SELECT ON vw_cobranca               TO cf_analista;
GRANT SELECT ON vw_inadimplencia_unidade  TO cf_analista;
GRANT SELECT ON vw_resumo_condominio      TO cf_analista;
GRANT SELECT ON vw_reserva                TO cf_analista;
GRANT SELECT ON mv_inadimplencia_uf       TO cf_analista;

-- ---- CF_ADMIN (tudo) ---------------------------------------------------------
BEGIN
    FOR t IN (SELECT table_name FROM user_tables WHERE table_name <> 'MV_INADIMPLENCIA_UF') LOOP
        EXECUTE IMMEDIATE 'GRANT SELECT, INSERT, UPDATE, DELETE ON ' || t.table_name || ' TO cf_admin';
    END LOOP;
    FOR o IN (SELECT object_name FROM user_objects
               WHERE object_type IN ('PROCEDURE', 'FUNCTION')) LOOP
        EXECUTE IMMEDIATE 'GRANT EXECUTE ON ' || o.object_name || ' TO cf_admin';
    END LOOP;
    FOR o IN (SELECT object_name FROM user_objects WHERE object_type = 'VIEW') LOOP
        EXECUTE IMMEDIATE 'GRANT SELECT ON ' || o.object_name || ' TO cf_admin';
    END LOOP;
END;
/
GRANT SELECT ON mv_inadimplencia_uf TO cf_admin;
