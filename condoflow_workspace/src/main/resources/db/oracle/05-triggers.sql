-- =============================================================================
-- CondoFlow | 05 - Triggers (executar como CONDOFLOW)
-- =============================================================================

-- TRIGGER 1 (auditoria): registra em log_auditoria toda mudança de status ou valor pago
-- de uma cobrança (baixa, cancelamento): valor antigo, valor novo, usuário do banco e hora.
CREATE OR REPLACE TRIGGER trg_cobranca_auditoria
AFTER UPDATE OF status, valor_pago ON cobranca
FOR EACH ROW
BEGIN
    IF :OLD.status <> :NEW.status
       OR NVL(:OLD.valor_pago, -1) <> NVL(:NEW.valor_pago, -1) THEN
        INSERT INTO log_auditoria (tabela, registro_id, acao, valor_antigo, valor_novo, usuario_db)
        VALUES ('COBRANCA', :OLD.id, 'ATUALIZACAO',
                'status=' || :OLD.status || '; valor_pago=' || NVL(TO_CHAR(:OLD.valor_pago), 'nulo'),
                'status=' || :NEW.status || '; valor_pago=' || NVL(TO_CHAR(:NEW.valor_pago), 'nulo'),
                SYS_CONTEXT('USERENV', 'SESSION_USER'));
    END IF;
END trg_cobranca_auditoria;
/

-- TRIGGER 2 (integridade): garante que toda reserva respeita o horário de funcionamento da área,
-- mesmo que alguém grave direto na tabela (sem passar pela procedure).
CREATE OR REPLACE TRIGGER trg_reserva_valida
BEFORE INSERT OR UPDATE OF hora_inicio, hora_fim, area_id ON reserva
FOR EACH ROW
DECLARE
    v_abertura   area_comum.hora_abertura%TYPE;
    v_fechamento area_comum.hora_fechamento%TYPE;
BEGIN
    SELECT hora_abertura, hora_fechamento
      INTO v_abertura, v_fechamento
      FROM area_comum
     WHERE id = :NEW.area_id;

    IF :NEW.hora_inicio < v_abertura OR :NEW.hora_fim > v_fechamento THEN
        RAISE_APPLICATION_ERROR(-20055,
            'Horário fora do funcionamento da área (' || v_abertura || 'h às ' || v_fechamento || 'h).');
    END IF;
END trg_reserva_valida;
/

-- TRIGGER 3 (auditoria): registra exclusões de usuários.
CREATE OR REPLACE TRIGGER trg_usuario_exclusao
AFTER DELETE ON usuario
FOR EACH ROW
BEGIN
    INSERT INTO log_auditoria (tabela, registro_id, acao, valor_antigo, valor_novo, usuario_db)
    VALUES ('USUARIO', :OLD.id, 'EXCLUSAO',
            'nome=' || :OLD.nome || '; email=' || :OLD.email || '; perfil=' || :OLD.perfil,
            NULL, SYS_CONTEXT('USERENV', 'SESSION_USER'));
END trg_usuario_exclusao;
/

SELECT name, type, line, text FROM user_errors ORDER BY name, sequence;
