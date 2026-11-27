-- =============================================================================
-- CondoFlow | 04 - Funções e Procedures PL/SQL (executar como CONDOFLOW)
--
-- Convenções:
--   * As procedures NÃO fazem COMMIT: quem controla a transação é a aplicação Java
--     (camada de serviço, com Transacao.iniciar/confirmar/desfazer). Exceção: sp_atualizar_painel
--     (o refresh da view materializada confirma sozinho).
--   * Regras de negócio violadas -> RAISE_APPLICATION_ERROR(-20xxx, 'mensagem'): a Java
--     converte esses erros em RegraNegocioException e mostra a mensagem ao usuário.
--   * Faixas de erro:  -200xx condomínio/cadastros | -2004x cobrança | -2005x reserva
--                      -2006x área comum | -2007x vínculo de morador
-- =============================================================================

-- ---------------------------------------------------------------------------
-- FUNÇÃO 1 (cálculo): valor da cobrança atualizado com multa de 2% + juros de 1% ao mês (pro rata dia)
-- ---------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION fn_valor_atualizado (
    p_valor      IN NUMBER,
    p_vencimento IN DATE,
    p_data_ref   IN DATE DEFAULT SYSDATE
) RETURN NUMBER DETERMINISTIC
AS
    c_multa     CONSTANT NUMBER := 0.02;
    c_juros_mes CONSTANT NUMBER := 0.01;
    v_dias      NUMBER;
BEGIN
    v_dias := TRUNC(p_data_ref) - TRUNC(p_vencimento);
    IF v_dias <= 0 THEN
        RETURN p_valor;                                   -- em dia: sem acréscimo
    END IF;
    RETURN ROUND(p_valor * (1 + c_multa + c_juros_mes * v_dias / 30), 2);
END fn_valor_atualizado;
/

-- ---------------------------------------------------------------------------
-- FUNÇÃO 2 (validação): confere os dígitos verificadores de um CNPJ. Retorna 1 (válido) ou 0.
-- CNPJ nulo é aceito (o campo é opcional).
-- ---------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION fn_cnpj_valido (p_cnpj IN VARCHAR2) RETURN NUMBER
AS
    TYPE t_pesos IS VARRAY(13) OF NUMBER;
    v_p1   t_pesos := t_pesos(5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2);
    v_p2   t_pesos := t_pesos(6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2);
    v_num  VARCHAR2(30);
    v_soma NUMBER;
    v_dv1  NUMBER;
    v_dv2  NUMBER;
BEGIN
    IF p_cnpj IS NULL THEN
        RETURN 1;
    END IF;

    v_num := REGEXP_REPLACE(p_cnpj, '[^0-9]', '');          -- só os dígitos
    IF LENGTH(v_num) <> 14 OR REGEXP_LIKE(v_num, '^(.)\1{13}$') THEN
        RETURN 0;                                           -- tamanho errado ou todos iguais
    END IF;

    v_soma := 0;
    FOR i IN 1 .. 12 LOOP
        v_soma := v_soma + TO_NUMBER(SUBSTR(v_num, i, 1)) * v_p1(i);
    END LOOP;
    v_dv1 := MOD(v_soma, 11);
    v_dv1 := CASE WHEN v_dv1 < 2 THEN 0 ELSE 11 - v_dv1 END;

    v_soma := 0;
    FOR i IN 1 .. 13 LOOP
        v_soma := v_soma + TO_NUMBER(SUBSTR(v_num, i, 1)) * v_p2(i);
    END LOOP;
    v_dv2 := MOD(v_soma, 11);
    v_dv2 := CASE WHEN v_dv2 < 2 THEN 0 ELSE 11 - v_dv2 END;

    IF v_dv1 = TO_NUMBER(SUBSTR(v_num, 13, 1)) AND v_dv2 = TO_NUMBER(SUBSTR(v_num, 14, 1)) THEN
        RETURN 1;
    END IF;
    RETURN 0;
END fn_cnpj_valido;
/

-- ===========================================================================
-- CADASTROS (a aplicação não acessa as tabelas: tudo passa por estas procedures)
-- ===========================================================================

-- ---- Condomínio -----------------------------------------------------------
CREATE OR REPLACE PROCEDURE sp_condominio_atualizar (
    p_id           IN NUMBER,
    p_nome         IN VARCHAR2,
    p_cnpj         IN VARCHAR2,
    p_endereco     IN VARCHAR2,
    p_id_municipio IN NUMBER
) AS
    e_fk_invalida EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_fk_invalida, -2291);
BEGIN
    IF fn_cnpj_valido(p_cnpj) = 0 THEN
        RAISE_APPLICATION_ERROR(-20020, 'CNPJ inválido.');
    END IF;

    UPDATE condominio
       SET nome = p_nome, cnpj = p_cnpj, endereco = p_endereco, id_municipio = p_id_municipio
     WHERE id = p_id;

    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20021, 'Condomínio não encontrado.');
    END IF;
EXCEPTION
    WHEN e_fk_invalida THEN
        RAISE_APPLICATION_ERROR(-20022, 'Município inválido.');
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20023, 'Já existe um condomínio com este CNPJ.');
END sp_condominio_atualizar;
/

-- ---- Bloco ----------------------------------------------------------------
CREATE OR REPLACE PROCEDURE sp_bloco_incluir (
    p_condominio_id IN  NUMBER,
    p_nome          IN  VARCHAR2,
    p_id            OUT NUMBER
) AS
BEGIN
    INSERT INTO bloco (condominio_id, nome) VALUES (p_condominio_id, p_nome)
    RETURNING id INTO p_id;
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20010, 'Já existe um bloco com este nome.');
END sp_bloco_incluir;
/

CREATE OR REPLACE PROCEDURE sp_bloco_atualizar (
    p_id            IN NUMBER,
    p_condominio_id IN NUMBER,
    p_nome          IN VARCHAR2
) AS
BEGIN
    UPDATE bloco SET nome = p_nome WHERE id = p_id AND condominio_id = p_condominio_id;
    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20011, 'Bloco não encontrado.');
    END IF;
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20010, 'Já existe um bloco com este nome.');
END sp_bloco_atualizar;
/

CREATE OR REPLACE PROCEDURE sp_bloco_excluir (
    p_id            IN NUMBER,
    p_condominio_id IN NUMBER
) AS
    e_filhos EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_filhos, -2292);   -- registro filho encontrado
BEGIN
    DELETE FROM bloco WHERE id = p_id AND condominio_id = p_condominio_id;
    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20011, 'Bloco não encontrado.');
    END IF;
EXCEPTION
    WHEN e_filhos THEN
        RAISE_APPLICATION_ERROR(-20012, 'Não é possível excluir: o bloco possui unidades.');
END sp_bloco_excluir;
/

-- ---- Unidade --------------------------------------------------------------
CREATE OR REPLACE PROCEDURE sp_unidade_incluir (
    p_bloco_id IN  NUMBER,
    p_numero   IN  VARCHAR2,
    p_id       OUT NUMBER
) AS
BEGIN
    INSERT INTO unidade (bloco_id, numero) VALUES (p_bloco_id, p_numero)
    RETURNING id INTO p_id;
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20013, 'Já existe uma unidade com este número neste bloco.');
END sp_unidade_incluir;
/

CREATE OR REPLACE PROCEDURE sp_unidade_atualizar (
    p_id       IN NUMBER,
    p_bloco_id IN NUMBER,
    p_numero   IN VARCHAR2
) AS
BEGIN
    UPDATE unidade SET bloco_id = p_bloco_id, numero = p_numero WHERE id = p_id;
    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20014, 'Unidade não encontrada.');
    END IF;
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20013, 'Já existe uma unidade com este número neste bloco.');
END sp_unidade_atualizar;
/

CREATE OR REPLACE PROCEDURE sp_unidade_excluir (p_id IN NUMBER) AS
    e_filhos EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_filhos, -2292);
BEGIN
    DELETE FROM unidade WHERE id = p_id;
    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20014, 'Unidade não encontrada.');
    END IF;
EXCEPTION
    WHEN e_filhos THEN
        RAISE_APPLICATION_ERROR(-20015, 'Não é possível excluir: a unidade possui moradores, cobranças ou reservas.');
END sp_unidade_excluir;
/

-- ---- Usuário --------------------------------------------------------------
CREATE OR REPLACE PROCEDURE sp_usuario_incluir (
    p_condominio_id IN  NUMBER,
    p_nome          IN  VARCHAR2,
    p_email         IN  VARCHAR2,
    p_senha_hash    IN  VARCHAR2,
    p_perfil        IN  VARCHAR2,
    p_ativo         IN  NUMBER,
    p_id            OUT NUMBER
) AS
BEGIN
    INSERT INTO usuario (condominio_id, nome, email, senha_hash, perfil, ativo)
    VALUES (p_condominio_id, p_nome, p_email, p_senha_hash, p_perfil, p_ativo)
    RETURNING id INTO p_id;
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20030, 'Já existe um usuário com este e-mail.');
END sp_usuario_incluir;
/

-- p_senha_hash nulo = mantém a senha atual
CREATE OR REPLACE PROCEDURE sp_usuario_atualizar (
    p_id            IN NUMBER,
    p_condominio_id IN NUMBER,
    p_nome          IN VARCHAR2,
    p_email         IN VARCHAR2,
    p_perfil        IN VARCHAR2,
    p_ativo         IN NUMBER,
    p_senha_hash    IN VARCHAR2
) AS
BEGIN
    UPDATE usuario
       SET nome = p_nome, email = p_email, perfil = p_perfil, ativo = p_ativo,
           senha_hash = NVL(p_senha_hash, senha_hash)
     WHERE id = p_id AND condominio_id = p_condominio_id;
    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20031, 'Usuário não encontrado.');
    END IF;
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20030, 'Já existe um usuário com este e-mail.');
END sp_usuario_atualizar;
/

CREATE OR REPLACE PROCEDURE sp_usuario_excluir (
    p_id            IN NUMBER,
    p_condominio_id IN NUMBER
) AS
    e_filhos EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_filhos, -2292);
BEGIN
    DELETE FROM usuario WHERE id = p_id AND condominio_id = p_condominio_id;
    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20031, 'Usuário não encontrado.');
    END IF;
EXCEPTION
    WHEN e_filhos THEN
        RAISE_APPLICATION_ERROR(-20032, 'Não é possível excluir: o usuário possui vínculos ou reservas. Desative-o.');
END sp_usuario_excluir;
/

-- ---- Vínculo morador <-> unidade (N:M) ------------------------------------
CREATE OR REPLACE PROCEDURE sp_vincular_morador (
    p_unidade_id    IN NUMBER,
    p_usuario_id    IN NUMBER,
    p_tipo          IN VARCHAR2,
    p_condominio_id IN NUMBER
) AS
    v_n NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_n
      FROM unidade u JOIN bloco b ON b.id = u.bloco_id
     WHERE u.id = p_unidade_id AND b.condominio_id = p_condominio_id;
    IF v_n = 0 THEN
        RAISE_APPLICATION_ERROR(-20070, 'Unidade não encontrada.');
    END IF;

    SELECT COUNT(*) INTO v_n
      FROM usuario WHERE id = p_usuario_id AND condominio_id = p_condominio_id;
    IF v_n = 0 THEN
        RAISE_APPLICATION_ERROR(-20071, 'Usuário não encontrado.');
    END IF;

    INSERT INTO unidade_morador (unidade_id, usuario_id, tipo)
    VALUES (p_unidade_id, p_usuario_id, p_tipo);
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20072, 'Este usuário já está vinculado a esta unidade.');
END sp_vincular_morador;
/

CREATE OR REPLACE PROCEDURE sp_desvincular_morador (
    p_unidade_id    IN NUMBER,
    p_usuario_id    IN NUMBER,
    p_condominio_id IN NUMBER
) AS
BEGIN
    DELETE FROM unidade_morador um
     WHERE um.unidade_id = p_unidade_id
       AND um.usuario_id = p_usuario_id
       AND EXISTS (SELECT 1 FROM unidade u JOIN bloco b ON b.id = u.bloco_id
                    WHERE u.id = um.unidade_id AND b.condominio_id = p_condominio_id);
    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20073, 'Vínculo não encontrado.');
    END IF;
END sp_desvincular_morador;
/

-- ===========================================================================
-- COBRANÇAS
-- ===========================================================================

-- PROCEDURE DE NEGÓCIO 1: gera a cobrança de condomínio do mês para TODAS as unidades do condomínio.
-- É tudo-ou-nada (se der erro, a Java desfaz a transação). Unidades já cobradas no mês são puladas.
CREATE OR REPLACE PROCEDURE sp_gerar_cobranca_lote (
    p_condominio_id IN  NUMBER,
    p_competencia   IN  DATE,
    p_valor         IN  NUMBER,
    p_vencimento    IN  DATE,
    p_descricao     IN  VARCHAR2,
    p_qtde          OUT NUMBER
) AS
    v_comp DATE := TRUNC(p_competencia, 'MM');
BEGIN
    IF p_valor IS NULL OR p_valor <= 0 THEN
        RAISE_APPLICATION_ERROR(-20040, 'O valor deve ser maior que zero.');
    END IF;
    IF p_vencimento < v_comp THEN
        RAISE_APPLICATION_ERROR(-20041, 'O vencimento não pode ser anterior à competência.');
    END IF;

    INSERT INTO cobranca (unidade_id, tipo, descricao, competencia, valor, vencimento, status)
    SELECT u.id, 'CONDOMINIO', p_descricao, v_comp, p_valor, p_vencimento, 'ABERTA'
      FROM unidade u
      JOIN bloco b ON b.id = u.bloco_id
     WHERE b.condominio_id = p_condominio_id
       AND NOT EXISTS (SELECT 1 FROM cobranca c
                        WHERE c.unidade_id = u.id AND c.tipo = 'CONDOMINIO'
                          AND c.competencia = v_comp AND c.status <> 'CANCELADA');

    p_qtde := SQL%ROWCOUNT;
    IF p_qtde = 0 THEN
        RAISE_APPLICATION_ERROR(-20042,
            'Nenhuma cobrança gerada: o condomínio não tem unidades ou o mês já foi cobrado.');
    END IF;
END sp_gerar_cobranca_lote;
/

-- PROCEDURE DE NEGÓCIO 2: baixa (pagamento) de uma cobrança em aberto.
-- Trava a linha (FOR UPDATE) para duas baixas simultâneas não se atropelarem.
-- O valor pago precisa cobrir o valor atualizado (multa + juros) na data do pagamento.
CREATE OR REPLACE PROCEDURE sp_baixar_cobranca (
    p_id            IN NUMBER,
    p_condominio_id IN NUMBER,
    p_valor_pago    IN NUMBER,
    p_data          IN DATE
) AS
    v_status  cobranca.status%TYPE;
    v_valor   cobranca.valor%TYPE;
    v_venc    cobranca.vencimento%TYPE;
    v_devido  NUMBER;
BEGIN
    BEGIN
        SELECT c.status, c.valor, c.vencimento
          INTO v_status, v_valor, v_venc
          FROM cobranca c
          JOIN unidade u ON u.id = c.unidade_id
          JOIN bloco b   ON b.id = u.bloco_id
         WHERE c.id = p_id AND b.condominio_id = p_condominio_id
           FOR UPDATE OF c.status;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20043, 'Cobrança não encontrada.');
    END;

    IF v_status <> 'ABERTA' THEN
        RAISE_APPLICATION_ERROR(-20044, 'Somente cobranças em aberto podem ser baixadas.');
    END IF;
    IF p_data IS NULL OR TRUNC(p_data) > TRUNC(SYSDATE) THEN
        RAISE_APPLICATION_ERROR(-20046, 'A data do pagamento não pode ser futura.');
    END IF;

    v_devido := fn_valor_atualizado(v_valor, v_venc, p_data);
    IF p_valor_pago IS NULL OR p_valor_pago < v_devido THEN
        RAISE_APPLICATION_ERROR(-20045,
            'Valor pago menor que o devido (R$ ' || TO_CHAR(v_devido, 'FM9999990.00') || ').');
    END IF;

    UPDATE cobranca
       SET status = 'PAGA', valor_pago = p_valor_pago, data_pagamento = TRUNC(p_data)
     WHERE id = p_id;
END sp_baixar_cobranca;
/

CREATE OR REPLACE PROCEDURE sp_cancelar_cobranca (
    p_id            IN NUMBER,
    p_condominio_id IN NUMBER
) AS
    v_status cobranca.status%TYPE;
BEGIN
    BEGIN
        SELECT c.status INTO v_status
          FROM cobranca c
          JOIN unidade u ON u.id = c.unidade_id
          JOIN bloco b   ON b.id = u.bloco_id
         WHERE c.id = p_id AND b.condominio_id = p_condominio_id
           FOR UPDATE OF c.status;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20043, 'Cobrança não encontrada.');
    END;

    IF v_status <> 'ABERTA' THEN
        RAISE_APPLICATION_ERROR(-20047, 'Somente cobranças em aberto podem ser canceladas.');
    END IF;

    UPDATE cobranca SET status = 'CANCELADA' WHERE id = p_id;
END sp_cancelar_cobranca;
/

-- Atualiza a view materializada do painel (comparativo por UF/região). Confirma sozinho (DBMS_MVIEW).
CREATE OR REPLACE PROCEDURE sp_atualizar_painel AS
BEGIN
    DBMS_MVIEW.REFRESH('MV_INADIMPLENCIA_UF', 'C');
END sp_atualizar_painel;
/

-- ===========================================================================
-- ÁREAS COMUNS E RESERVAS
-- ===========================================================================
CREATE OR REPLACE PROCEDURE sp_area_incluir (
    p_condominio_id   IN  NUMBER,
    p_nome            IN  VARCHAR2,
    p_capacidade      IN  NUMBER,
    p_taxa_uso        IN  NUMBER,
    p_hora_abertura   IN  NUMBER,
    p_hora_fechamento IN  NUMBER,
    p_ativa           IN  NUMBER,
    p_id              OUT NUMBER
) AS
BEGIN
    INSERT INTO area_comum (condominio_id, nome, capacidade, taxa_uso, hora_abertura, hora_fechamento, ativa)
    VALUES (p_condominio_id, p_nome, p_capacidade, p_taxa_uso, p_hora_abertura, p_hora_fechamento, p_ativa)
    RETURNING id INTO p_id;
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20060, 'Já existe uma área comum com este nome.');
END sp_area_incluir;
/

CREATE OR REPLACE PROCEDURE sp_area_atualizar (
    p_id              IN NUMBER,
    p_condominio_id   IN NUMBER,
    p_nome            IN VARCHAR2,
    p_capacidade      IN NUMBER,
    p_taxa_uso        IN NUMBER,
    p_hora_abertura   IN NUMBER,
    p_hora_fechamento IN NUMBER,
    p_ativa           IN NUMBER
) AS
BEGIN
    UPDATE area_comum
       SET nome = p_nome, capacidade = p_capacidade, taxa_uso = p_taxa_uso,
           hora_abertura = p_hora_abertura, hora_fechamento = p_hora_fechamento, ativa = p_ativa
     WHERE id = p_id AND condominio_id = p_condominio_id;
    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20061, 'Área comum não encontrada.');
    END IF;
EXCEPTION
    WHEN DUP_VAL_ON_INDEX THEN
        RAISE_APPLICATION_ERROR(-20060, 'Já existe uma área comum com este nome.');
END sp_area_atualizar;
/

CREATE OR REPLACE PROCEDURE sp_area_excluir (
    p_id            IN NUMBER,
    p_condominio_id IN NUMBER
) AS
    e_filhos EXCEPTION;
    PRAGMA EXCEPTION_INIT(e_filhos, -2292);
BEGIN
    DELETE FROM area_comum WHERE id = p_id AND condominio_id = p_condominio_id;
    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20061, 'Área comum não encontrada.');
    END IF;
EXCEPTION
    WHEN e_filhos THEN
        RAISE_APPLICATION_ERROR(-20062, 'Não é possível excluir: a área possui reservas. Desative-a.');
END sp_area_excluir;
/

-- PROCEDURE DE NEGÓCIO 3: cria uma reserva evitando conflito de horário.
-- CONTROLE DE CONCORRÊNCIA: SELECT ... FOR UPDATE na linha da área serializa as reservas da MESMA
-- área; dois moradores tentando o mesmo horário ao mesmo tempo não conseguem ambos (o segundo espera
-- o primeiro confirmar e então enxerga o conflito).
CREATE OR REPLACE PROCEDURE sp_criar_reserva (
    p_area_id       IN  NUMBER,
    p_unidade_id    IN  NUMBER,
    p_usuario_id    IN  NUMBER,
    p_condominio_id IN  NUMBER,
    p_data          IN  DATE,
    p_hora_inicio   IN  NUMBER,
    p_hora_fim      IN  NUMBER,
    p_id            OUT NUMBER
) AS
    v_abertura   area_comum.hora_abertura%TYPE;
    v_fechamento area_comum.hora_fechamento%TYPE;
    v_ativa      area_comum.ativa%TYPE;
    v_n          NUMBER;
BEGIN
    BEGIN
        SELECT hora_abertura, hora_fechamento, ativa
          INTO v_abertura, v_fechamento, v_ativa
          FROM area_comum
         WHERE id = p_area_id AND condominio_id = p_condominio_id
           FOR UPDATE;                                   -- trava: serializa reservas da área
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20050, 'Área comum não encontrada.');
    END;

    IF v_ativa = 0 THEN
        RAISE_APPLICATION_ERROR(-20051, 'Esta área comum está desativada.');
    END IF;

    SELECT COUNT(*) INTO v_n
      FROM unidade u JOIN bloco b ON b.id = u.bloco_id
     WHERE u.id = p_unidade_id AND b.condominio_id = p_condominio_id;
    IF v_n = 0 THEN
        RAISE_APPLICATION_ERROR(-20052, 'Unidade inválida.');
    END IF;

    IF TRUNC(p_data) < TRUNC(SYSDATE) THEN
        RAISE_APPLICATION_ERROR(-20053, 'A data da reserva não pode ser passada.');
    END IF;
    IF p_hora_fim <= p_hora_inicio THEN
        RAISE_APPLICATION_ERROR(-20054, 'A hora final deve ser maior que a inicial.');
    END IF;
    IF p_hora_inicio < v_abertura OR p_hora_fim > v_fechamento THEN
        RAISE_APPLICATION_ERROR(-20055,
            'Horário fora do funcionamento da área (' || v_abertura || 'h às ' || v_fechamento || 'h).');
    END IF;

    SELECT COUNT(*) INTO v_n
      FROM reserva
     WHERE area_id = p_area_id
       AND data_reserva = TRUNC(p_data)
       AND status = 'ATIVA'
       AND p_hora_inicio < hora_fim
       AND p_hora_fim   > hora_inicio;                   -- intervalos que se sobrepõem
    IF v_n > 0 THEN
        RAISE_APPLICATION_ERROR(-20056, 'Horário indisponível: já existe uma reserva neste intervalo.');
    END IF;

    INSERT INTO reserva (area_id, unidade_id, usuario_id, data_reserva, hora_inicio, hora_fim, status)
    VALUES (p_area_id, p_unidade_id, p_usuario_id, TRUNC(p_data), p_hora_inicio, p_hora_fim, 'ATIVA')
    RETURNING id INTO p_id;
END sp_criar_reserva;
/

-- Gera a cobrança da taxa de uso da área para uma reserva (se a área tiver taxa).
-- Chamada pela Java na MESMA transação de sp_criar_reserva (as duas valem juntas ou nenhuma).
CREATE OR REPLACE PROCEDURE sp_cobranca_da_reserva (
    p_reserva_id    IN  NUMBER,
    p_condominio_id IN  NUMBER,
    p_cobranca_id   OUT NUMBER
) AS
    v_unidade_id reserva.unidade_id%TYPE;
    v_data       reserva.data_reserva%TYPE;
    v_nome       area_comum.nome%TYPE;
    v_taxa       area_comum.taxa_uso%TYPE;
BEGIN
    p_cobranca_id := NULL;

    BEGIN
        SELECT r.unidade_id, r.data_reserva, a.nome, a.taxa_uso
          INTO v_unidade_id, v_data, v_nome, v_taxa
          FROM reserva r
          JOIN area_comum a ON a.id = r.area_id
         WHERE r.id = p_reserva_id AND a.condominio_id = p_condominio_id AND r.status = 'ATIVA'
           FOR UPDATE OF r.status;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20058, 'Reserva não encontrada.');
    END;

    IF v_taxa > 0 THEN
        INSERT INTO cobranca (unidade_id, tipo, descricao, competencia, valor, vencimento, status)
        VALUES (v_unidade_id, 'RESERVA',
                'Reserva: ' || v_nome || ' em ' || TO_CHAR(v_data, 'DD/MM/YYYY'),
                TRUNC(v_data, 'MM'), v_taxa, TRUNC(SYSDATE) + 5, 'ABERTA')
        RETURNING id INTO p_cobranca_id;

        UPDATE reserva SET cobranca_id = p_cobranca_id WHERE id = p_reserva_id;
    END IF;
END sp_cobranca_da_reserva;
/

-- Cancela a reserva e, se houver cobrança da taxa ainda em aberto, cancela também.
CREATE OR REPLACE PROCEDURE sp_cancelar_reserva (
    p_id            IN NUMBER,
    p_condominio_id IN NUMBER
) AS
    v_status  reserva.status%TYPE;
    v_data    reserva.data_reserva%TYPE;
    v_cobr    reserva.cobranca_id%TYPE;
BEGIN
    BEGIN
        SELECT r.status, r.data_reserva, r.cobranca_id
          INTO v_status, v_data, v_cobr
          FROM reserva r
          JOIN area_comum a ON a.id = r.area_id
         WHERE r.id = p_id AND a.condominio_id = p_condominio_id
           FOR UPDATE OF r.status;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20058, 'Reserva não encontrada.');
    END;

    IF v_status <> 'ATIVA' THEN
        RAISE_APPLICATION_ERROR(-20059, 'A reserva já está cancelada.');
    END IF;
    IF TRUNC(v_data) < TRUNC(SYSDATE) THEN
        RAISE_APPLICATION_ERROR(-20057, 'Reservas passadas não podem ser canceladas.');
    END IF;

    UPDATE reserva SET status = 'CANCELADA' WHERE id = p_id;
    IF v_cobr IS NOT NULL THEN
        UPDATE cobranca SET status = 'CANCELADA' WHERE id = v_cobr AND status = 'ABERTA';
    END IF;
END sp_cancelar_reserva;
/

-- Confere se houve erro de compilação em algum objeto (deve listar 0 linhas)
SELECT name, type, line, text FROM user_errors ORDER BY name, sequence;
