-- CondoFlow | 10 - Perfil ADMIN (administrador do sistema) - executar como CONDOFLOW, depois do 08
--   O ADMIN não pertence a nenhum condomínio e só VISUALIZA o comparativo entre todos eles.

-- 1) Usuário ADMIN sem condomínio; os demais perfis continuam obrigados a ter um
ALTER TABLE usuario DROP CONSTRAINT ck_usuario_perfil;
ALTER TABLE usuario ADD CONSTRAINT ck_usuario_perfil
    CHECK (perfil IN ('ADMIN', 'SINDICO', 'CONSELHEIRO', 'PORTEIRO', 'MORADOR'));
ALTER TABLE usuario MODIFY condominio_id NULL;
ALTER TABLE usuario ADD CONSTRAINT ck_usuario_admin_condominio
    CHECK ((perfil = 'ADMIN' AND condominio_id IS NULL)
        OR (perfil <> 'ADMIN' AND condominio_id IS NOT NULL));

-- Login: admin@condoflow.com.br / 123456
INSERT INTO usuario (condominio_id, nome, email, senha_hash, perfil, ativo)
VALUES (NULL, 'Administrador do Sistema', 'admin@condoflow.com.br',
        '120000:v1LBXcm4x12Dsk+nkgc3vA==:oPv+/rOOfCYMFI2vS4L5A52xABqO3p6s1XkRlsyDb8E=', 'ADMIN', 1);

-- 2) Comparativo entre todos os condomínios (uma linha por condomínio, com UF/região do IBGE)
CREATE OR REPLACE VIEW vw_comparativo_condominios AS
SELECT g.id            AS condominio_id,
       g.nome,
       g.municipio,
       g.sigla_uf,
       g.regiao_nome,
       r.total_emitido,
       r.total_recebido,
       r.total_vencido,
       r.unidades_inadimplentes,
       CASE WHEN r.total_emitido > 0
            THEN ROUND(100 * r.total_vencido_original / r.total_emitido, 2)
            ELSE 0 END AS pct_inadimplencia
  FROM vw_condominio_geografia g
  JOIN vw_resumo_condominio r ON r.condominio_id = g.id;

GRANT SELECT ON vw_comparativo_condominios TO cf_operacional;
GRANT SELECT ON vw_comparativo_condominios TO cf_admin;

-- 3) SP com inadimplência maior: reabre 1 de cada 5 cobranças pagas e já vencidas
--    (o trigger trg_cobranca_auditoria registra cada mudança no log)
UPDATE cobranca co
   SET co.status = 'ABERTA', co.valor_pago = NULL, co.data_pagamento = NULL
 WHERE co.status = 'PAGA'
   AND co.vencimento < TRUNC(SYSDATE)
   AND MOD(co.id, 5) = 0
   AND co.unidade_id IN (SELECT un.id
                           FROM unidade un
                           JOIN bloco b          ON b.id = un.bloco_id
                           JOIN condominio c     ON c.id = b.condominio_id
                           JOIN tab_municipio m  ON m.id_municipio = c.id_municipio
                           JOIN tab_uf u         ON u.id_uf = m.id_uf
                          WHERE u.sigla_uf = 'SP');

COMMIT;

-- Atualiza a view materializada (ranking por UF)
BEGIN
    sp_atualizar_painel;
END;
/

-- Conferência: top 5 do ranking
SELECT sigla_uf, qtde_condominios, pct_inadimplencia
  FROM mv_inadimplencia_uf
 WHERE qtde_condominios > 0
 ORDER BY pct_inadimplencia DESC
 FETCH FIRST 5 ROWS ONLY;
