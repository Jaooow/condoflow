-- CondoFlow | 06 - Views e view materializada (executar como CONDOFLOW)
-- A aplicação lê dados SOMENTE por estas views (o usuário da aplicação não enxerga as tabelas).

-- ----- Geografia (IBGE) --------------------------------------------------
CREATE OR REPLACE VIEW vw_regiao AS
SELECT id_regiao AS id, sigla_regiao AS sigla, nome FROM tab_regiao;

CREATE OR REPLACE VIEW vw_uf AS
SELECT id_uf AS id, sigla_uf AS sigla, nome, id_regiao FROM tab_uf;

CREATE OR REPLACE VIEW vw_municipio AS
SELECT id_municipio AS id, nome, id_uf FROM tab_municipio;

-- VIEW GERENCIAL 1: condomínios com a localização completa (município, UF e região do IBGE)
CREATE OR REPLACE VIEW vw_condominio_geografia AS
SELECT c.id,
       c.nome,
       c.cnpj,
       c.endereco,
       c.id_municipio,
       m.nome        AS municipio,
       u.id_uf,
       u.sigla_uf,
       u.nome        AS uf_nome,
       r.id_regiao,
       r.sigla_regiao,
       r.nome        AS regiao_nome
  FROM condominio c
  JOIN tab_municipio m ON m.id_municipio = c.id_municipio
  JOIN tab_uf u        ON u.id_uf = m.id_uf
  JOIN tab_regiao r    ON r.id_regiao = u.id_regiao;

-- ----- Cadastros ---------------------------------------------------------
CREATE OR REPLACE VIEW vw_bloco AS
SELECT id, condominio_id, nome FROM bloco;

CREATE OR REPLACE VIEW vw_unidade AS
SELECT u.id, u.bloco_id, u.numero, b.nome AS bloco_nome, b.condominio_id
  FROM unidade u JOIN bloco b ON b.id = u.bloco_id;

-- Sem o hash da senha
CREATE OR REPLACE VIEW vw_usuario AS
SELECT id, condominio_id, nome, email, perfil, ativo FROM usuario;

-- Usada SOMENTE no login (traz o hash). Não é concedida ao perfil analista.
CREATE OR REPLACE VIEW vw_usuario_login AS
SELECT id, condominio_id, nome, email, senha_hash, perfil, ativo FROM usuario;

CREATE OR REPLACE VIEW vw_morador_unidade AS
SELECT um.unidade_id, um.usuario_id, um.tipo,
       us.nome AS usuario_nome, us.email AS usuario_email,
       b.condominio_id, b.nome AS bloco_nome, u.numero AS unidade_numero
  FROM unidade_morador um
  JOIN usuario us ON us.id = um.usuario_id
  JOIN unidade u  ON u.id = um.unidade_id
  JOIN bloco b    ON b.id = u.bloco_id;

CREATE OR REPLACE VIEW vw_area_comum AS
SELECT id, condominio_id, nome, capacidade, taxa_uso, hora_abertura, hora_fechamento, ativa
  FROM area_comum;

-- ----- Financeiro --------------------------------------------------------
-- VIEW GERENCIAL 2: cobranças com a unidade, a situação (VENCIDA calculada) e o valor atualizado
CREATE OR REPLACE VIEW vw_cobranca AS
SELECT c.id,
       c.unidade_id,
       b.condominio_id,
       b.nome AS bloco_nome,
       u.numero AS unidade_numero,
       c.tipo,
       c.descricao,
       c.competencia,
       c.valor,
       c.vencimento,
       c.status,
       CASE WHEN c.status = 'ABERTA' AND c.vencimento < TRUNC(SYSDATE) THEN 'VENCIDA'
            ELSE c.status END AS situacao,
       c.valor_pago,
       c.data_pagamento,
       CASE WHEN c.status = 'ABERTA'
            THEN fn_valor_atualizado(c.valor, c.vencimento, TRUNC(SYSDATE))
            ELSE c.valor END AS valor_atualizado,
       CASE WHEN c.status = 'ABERTA' AND c.vencimento < TRUNC(SYSDATE)
            THEN TRUNC(SYSDATE) - c.vencimento ELSE 0 END AS dias_atraso
  FROM cobranca c
  JOIN unidade u ON u.id = c.unidade_id
  JOIN bloco b   ON b.id = u.bloco_id;

-- VIEW GERENCIAL 3: inadimplência por unidade (quantas cobranças vencidas, quanto se deve já com
-- multa e juros, maior atraso e quem são os moradores)
CREATE OR REPLACE VIEW vw_inadimplencia_unidade AS
SELECT v.condominio_id,
       v.unidade_id,
       v.bloco_nome,
       v.unidade_numero,
       COUNT(*)                   AS qtde_vencidas,
       SUM(v.valor)               AS valor_original,
       SUM(v.valor_atualizado)    AS valor_atualizado,
       MAX(v.dias_atraso)         AS maior_atraso,
       (SELECT LISTAGG(us.nome, ', ') WITHIN GROUP (ORDER BY us.nome)
          FROM unidade_morador um JOIN usuario us ON us.id = um.usuario_id
         WHERE um.unidade_id = v.unidade_id) AS moradores
  FROM vw_cobranca v
 WHERE v.situacao = 'VENCIDA'
 GROUP BY v.condominio_id, v.unidade_id, v.bloco_nome, v.unidade_numero;

-- VIEW GERENCIAL 4: resumo financeiro de cada condomínio (base do dashboard)
CREATE OR REPLACE VIEW vw_resumo_condominio AS
SELECT c.id AS condominio_id,
       c.nome AS condominio_nome,
       NVL(SUM(CASE WHEN v.status <> 'CANCELADA' THEN v.valor END), 0)                AS total_emitido,
       NVL(SUM(CASE WHEN v.status = 'PAGA' THEN v.valor_pago END), 0)                 AS total_recebido,
       NVL(SUM(CASE WHEN v.status = 'ABERTA' THEN v.valor END), 0)                    AS total_em_aberto,
       NVL(SUM(CASE WHEN v.situacao = 'VENCIDA' THEN v.valor_atualizado END), 0)      AS total_vencido,
       NVL(SUM(CASE WHEN v.situacao = 'VENCIDA' THEN v.valor END), 0)                 AS total_vencido_original,
       COUNT(CASE WHEN v.situacao = 'VENCIDA' THEN 1 END)                             AS qtde_vencidas,
       COUNT(DISTINCT CASE WHEN v.situacao = 'VENCIDA' THEN v.unidade_id END)         AS unidades_inadimplentes
  FROM condominio c
  LEFT JOIN vw_cobranca v ON v.condominio_id = c.id
 GROUP BY c.id, c.nome;

-- ----- Reservas ----------------------------------------------------------
-- VIEW GERENCIAL 5: reservas com área, unidade e quem reservou
CREATE OR REPLACE VIEW vw_reserva AS
SELECT r.id,
       r.area_id,
       a.condominio_id,
       a.nome       AS area_nome,
       r.unidade_id,
       b.nome       AS bloco_nome,
       u.numero     AS unidade_numero,
       r.usuario_id,
       us.nome      AS usuario_nome,
       r.data_reserva,
       r.hora_inicio,
       r.hora_fim,
       r.status,
       r.cobranca_id
  FROM reserva r
  JOIN area_comum a ON a.id = r.area_id
  JOIN unidade u    ON u.id = r.unidade_id
  JOIN bloco b      ON b.id = u.bloco_id
  JOIN usuario us   ON us.id = r.usuario_id;

-- ----- VIEW MATERIALIZADA: inadimplência por UF/região (todas as cidades atendidas) -------------
-- Usada no dashboard para o síndico comparar o seu condomínio com a média da sua UF e região.
-- Atualização sob demanda (sp_atualizar_painel). Todas as 27 UFs aparecem (LEFT JOIN), mesmo sem condomínio.
CREATE MATERIALIZED VIEW mv_inadimplencia_uf
BUILD IMMEDIATE
REFRESH COMPLETE ON DEMAND
AS
SELECT r.id_regiao,
       r.sigla_regiao,
       r.nome                                                                   AS regiao_nome,
       u.id_uf,
       u.sigla_uf,
       u.nome                                                                   AS uf_nome,
       COUNT(DISTINCT c.id)                                                     AS qtde_condominios,
       NVL(SUM(CASE WHEN co.status <> 'CANCELADA' THEN co.valor END), 0)        AS total_emitido,
       NVL(SUM(CASE WHEN co.status = 'ABERTA' AND co.vencimento < TRUNC(SYSDATE)
                    THEN co.valor END), 0)                                      AS total_vencido,
       CASE WHEN SUM(CASE WHEN co.status <> 'CANCELADA' THEN co.valor END) > 0
            THEN ROUND(100 * NVL(SUM(CASE WHEN co.status = 'ABERTA' AND co.vencimento < TRUNC(SYSDATE)
                                          THEN co.valor END), 0)
                           / SUM(CASE WHEN co.status <> 'CANCELADA' THEN co.valor END), 2)
            ELSE 0 END                                                          AS pct_inadimplencia
  FROM tab_regiao r
  JOIN tab_uf u            ON u.id_regiao = r.id_regiao
  LEFT JOIN tab_municipio m ON m.id_uf = u.id_uf
  LEFT JOIN condominio c    ON c.id_municipio = m.id_municipio
  LEFT JOIN bloco b         ON b.condominio_id = c.id
  LEFT JOIN unidade un      ON un.bloco_id = b.id
  LEFT JOIN cobranca co     ON co.unidade_id = un.id
 GROUP BY r.id_regiao, r.sigla_regiao, r.nome, u.id_uf, u.sigla_uf, u.nome;

SELECT object_name, object_type FROM user_objects WHERE status = 'INVALID';
