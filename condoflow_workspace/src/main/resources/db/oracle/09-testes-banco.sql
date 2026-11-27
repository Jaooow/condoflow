-- =============================================================================
-- CondoFlow | 09 - Testes do banco (executar como CONDOFLOW; tudo termina em ROLLBACK)
-- Ative a saída:  SET SERVEROUTPUT ON   (SQL Developer: menu Exibir > Saída do SGBD)
-- Cada linha deve começar com OK. Se aparecer FALHOU, copie a linha e envie para análise.
-- =============================================================================
SET SERVEROUTPUT ON

DECLARE
    v_cond   NUMBER;
    v_qtde   NUMBER;
    v_id     NUMBER;
    v_res    NUMBER;
    v_cob    NUMBER;
    v_area   NUMBER;
    v_unid   NUMBER;
    v_user   NUMBER;
    v_log0   NUMBER;
    v_log1   NUMBER;
    PROCEDURE ok(p_msg VARCHAR2) IS BEGIN DBMS_OUTPUT.PUT_LINE('OK      ' || p_msg); END;
    PROCEDURE falhou(p_msg VARCHAR2) IS BEGIN DBMS_OUTPUT.PUT_LINE('FALHOU  ' || p_msg); END;
    PROCEDURE espera_erro(p_msg VARCHAR2, p_codigo NUMBER, p_codigo_obtido NUMBER) IS
    BEGIN
        IF p_codigo = p_codigo_obtido THEN ok(p_msg || ' (erro ' || p_codigo || ')');
        ELSE falhou(p_msg || ' - esperado ' || p_codigo || ', obtido ' || p_codigo_obtido); END IF;
    END;
BEGIN
    SELECT id INTO v_cond FROM condominio WHERE cnpj = '11.222.333/0001-81';

    -- 1. funções
    IF fn_valor_atualizado(100, TRUNC(SYSDATE) - 30, TRUNC(SYSDATE)) = 103 THEN ok('fn_valor_atualizado: 30 dias de atraso = 103,00');
    ELSE falhou('fn_valor_atualizado'); END IF;
    IF fn_valor_atualizado(100, TRUNC(SYSDATE) + 5, TRUNC(SYSDATE)) = 100 THEN ok('fn_valor_atualizado: em dia = 100,00');
    ELSE falhou('fn_valor_atualizado em dia'); END IF;
    IF fn_cnpj_valido('11.222.333/0001-81') = 1 AND fn_cnpj_valido('11.222.333/0001-82') = 0
       AND fn_cnpj_valido('11.111.111/1111-11') = 0 AND fn_cnpj_valido(NULL) = 1 THEN ok('fn_cnpj_valido');
    ELSE falhou('fn_cnpj_valido'); END IF;

    -- 2. lote de cobranças (12 unidades do condomínio de demonstração)
    sp_gerar_cobranca_lote(v_cond, DATE '2027-03-01', 450, DATE '2027-03-10', 'Taxa condominial 03/2027', v_qtde);
    IF v_qtde = 12 THEN ok('sp_gerar_cobranca_lote gerou 12 cobranças'); ELSE falhou('lote gerou ' || v_qtde); END IF;
    BEGIN
        sp_gerar_cobranca_lote(v_cond, DATE '2027-03-01', 450, DATE '2027-03-10', 'duplicada', v_qtde);
        falhou('lote duplicado deveria falhar');
    EXCEPTION WHEN OTHERS THEN espera_erro('lote duplicado bloqueado', -20042, SQLCODE); END;
    BEGIN
        sp_gerar_cobranca_lote(v_cond, DATE '2027-04-01', 0, DATE '2027-04-10', 'zero', v_qtde);
        falhou('valor zero deveria falhar');
    EXCEPTION WHEN OTHERS THEN espera_erro('valor zero bloqueado', -20040, SQLCODE); END;

    -- 3. baixa + trigger de auditoria
    SELECT MIN(id) INTO v_cob FROM cobranca WHERE descricao = 'Taxa condominial 03/2027';
    SELECT COUNT(*) INTO v_log0 FROM log_auditoria WHERE tabela = 'COBRANCA' AND registro_id = v_cob;
    BEGIN
        sp_baixar_cobranca(v_cob, v_cond, 10, TRUNC(SYSDATE));
        falhou('valor insuficiente deveria falhar');
    EXCEPTION WHEN OTHERS THEN espera_erro('baixa com valor insuficiente bloqueada', -20045, SQLCODE); END;
    sp_baixar_cobranca(v_cob, v_cond, 450, TRUNC(SYSDATE));
    SELECT COUNT(*) INTO v_log1 FROM log_auditoria WHERE tabela = 'COBRANCA' AND registro_id = v_cob;
    IF v_log1 = v_log0 + 1 THEN ok('trg_cobranca_auditoria gravou o log da baixa'); ELSE falhou('trigger de auditoria'); END IF;
    BEGIN
        sp_baixar_cobranca(v_cob, v_cond, 450, TRUNC(SYSDATE));
        falhou('baixa dupla deveria falhar');
    EXCEPTION WHEN OTHERS THEN espera_erro('baixa dupla bloqueada', -20044, SQLCODE); END;

    -- 4. reservas: conflito de horário, horário fora do funcionamento, taxa na mesma transação
    SELECT id INTO v_area FROM area_comum WHERE condominio_id = v_cond AND nome = 'Salão de Festas';
    SELECT MIN(u.id) INTO v_unid FROM unidade u JOIN bloco b ON b.id = u.bloco_id WHERE b.condominio_id = v_cond;
    SELECT MIN(id) INTO v_user FROM usuario WHERE condominio_id = v_cond AND perfil = 'SINDICO';
    sp_criar_reserva(v_area, v_unid, v_user, v_cond, TRUNC(SYSDATE) + 60, 18, 22, v_res);
    ok('sp_criar_reserva criou a reserva ' || v_res);
    BEGIN
        sp_criar_reserva(v_area, v_unid, v_user, v_cond, TRUNC(SYSDATE) + 60, 20, 22, v_id);
        falhou('conflito deveria falhar');
    EXCEPTION WHEN OTHERS THEN espera_erro('conflito de horário bloqueado', -20056, SQLCODE); END;
    BEGIN
        sp_criar_reserva(v_area, v_unid, v_user, v_cond, TRUNC(SYSDATE) + 61, 5, 9, v_id);
        falhou('fora do horário deveria falhar');
    EXCEPTION WHEN OTHERS THEN espera_erro('horário fora do funcionamento bloqueado', -20055, SQLCODE); END;
    BEGIN
        sp_criar_reserva(v_area, v_unid, v_user, v_cond, TRUNC(SYSDATE) - 1, 10, 12, v_id);
        falhou('data passada deveria falhar');
    EXCEPTION WHEN OTHERS THEN espera_erro('data passada bloqueada', -20053, SQLCODE); END;
    BEGIN   -- o trigger barra até a gravação direta na tabela
        INSERT INTO reserva (area_id, unidade_id, usuario_id, data_reserva, hora_inicio, hora_fim)
        VALUES (v_area, v_unid, v_user, TRUNC(SYSDATE) + 70, 3, 5);
        falhou('trigger deveria barrar');
    EXCEPTION WHEN OTHERS THEN espera_erro('trg_reserva_valida barrou INSERT direto', -20055, SQLCODE); END;
    sp_cobranca_da_reserva(v_res, v_cond, v_cob);
    IF v_cob IS NOT NULL THEN ok('sp_cobranca_da_reserva gerou a cobrança ' || v_cob || ' da taxa'); ELSE falhou('cobrança da reserva'); END IF;
    sp_cancelar_reserva(v_res, v_cond);
    SELECT COUNT(*) INTO v_qtde FROM cobranca WHERE id = v_cob AND status = 'CANCELADA';
    IF v_qtde = 1 THEN ok('sp_cancelar_reserva cancelou também a cobrança da taxa'); ELSE falhou('cancelamento da taxa'); END IF;

    -- 5. cadastros e erros de negócio
    BEGIN
        sp_condominio_atualizar(v_cond, 'Torres do Sol', '11.222.333/0001-99', 'Rua X', 3503208);
        falhou('CNPJ inválido deveria falhar');
    EXCEPTION WHEN OTHERS THEN espera_erro('CNPJ inválido bloqueado', -20020, SQLCODE); END;
    BEGIN
        sp_condominio_atualizar(v_cond, 'Torres do Sol', '11.222.333/0001-81', 'Rua X', 9999999);
        falhou('município inválido deveria falhar');
    EXCEPTION WHEN OTHERS THEN espera_erro('município inexistente bloqueado', -20022, SQLCODE); END;
    BEGIN
        sp_bloco_incluir(v_cond, 'Bloco A', v_id);
        falhou('bloco duplicado deveria falhar');
    EXCEPTION WHEN OTHERS THEN espera_erro('bloco duplicado bloqueado', -20010, SQLCODE); END;
    BEGIN
        sp_usuario_incluir(v_cond, 'Outro', 'sindico@condoflow.com.br', 'x', 'MORADOR', 1, v_id);
        falhou('e-mail duplicado deveria falhar');
    EXCEPTION WHEN OTHERS THEN espera_erro('e-mail duplicado bloqueado', -20030, SQLCODE); END;

    ROLLBACK;   -- nada do teste permanece no banco
    DBMS_OUTPUT.PUT_LINE('--- fim dos testes (ROLLBACK executado) ---');
END;
/

-- Views e view materializada devem responder:
SELECT COUNT(*) AS inadimplentes_demo FROM vw_inadimplencia_unidade
 WHERE condominio_id = (SELECT id FROM condominio WHERE cnpj = '11.222.333/0001-81');
SELECT sigla_uf, qtde_condominios, pct_inadimplencia FROM mv_inadimplencia_uf ORDER BY pct_inadimplencia DESC FETCH FIRST 5 ROWS ONLY;

-- =============================================================================
-- TESTES DE SEGURANÇA (conecte com cada usuário e rode; o resultado esperado está ao lado)
--   cf_app      : SELECT * FROM condoflow.cobranca;          -> ORA-00942 (sem acesso às tabelas)
--                 SELECT COUNT(*) FROM condoflow.vw_cobranca; -> funciona
--                 DELETE FROM condoflow.cobranca;             -> ORA-00942
--   cf_analista : SELECT COUNT(*) FROM condoflow.vw_resumo_condominio;  -> funciona
--                 SELECT * FROM condoflow.vw_usuario_login;             -> ORA-00942 (sem senhas)
--                 BEGIN condoflow.sp_baixar_cobranca(1,1,1,SYSDATE); END; -> ORA-06550/00942 (sem EXECUTE)
--   cf_gestor   : SELECT COUNT(*) FROM condoflow.cobranca;    -> funciona (admin)
-- =============================================================================

-- Desempenho: compare o plano com e sem índice (índice ix_cobranca_status_venc)
-- EXPLAIN PLAN FOR SELECT * FROM cobranca WHERE status = 'ABERTA' AND vencimento < TRUNC(SYSDATE);
-- SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY);
