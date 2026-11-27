-- =============================================================================
-- CondoFlow | 08 - Carga de dados (executar como CONDOFLOW, depois de 03 a 07)
--
--   1) Condomínio de demonstração (id 1, Araraquara) com os usuários de teste (senha: 123456)
--   2) Massa de dados: +34 condomínios em capitais/cidades do IBGE de todas as 27 UFs, com
--      blocos, unidades, moradores, síndicos, ~63 mil cobranças (jan/2025 a nov/2026),
--      áreas comuns e reservas, tudo coerente (chaves e datas consistentes).
--   Os dados geográficos (regiões, UFs, municípios) vêm de 02-ibge.sql (dados reais do IBGE).
--   A semente do gerador aleatório é fixa: a carga é reproduzível.
-- =============================================================================

BEGIN
    DBMS_RANDOM.SEED(42);
END;
/

-- ---- 1) Condomínio de demonstração ---------------------------------------
INSERT INTO condominio (nome, cnpj, endereco, id_municipio)
VALUES ('Edifício Torres do Sol', '11.222.333/0001-81', 'Avenida do Estado, nº 767', 3503208);

INSERT INTO usuario (condominio_id, nome, email, senha_hash, perfil, ativo)
SELECT c.id, t.nome, t.email,
       '120000:v1LBXcm4x12Dsk+nkgc3vA==:oPv+/rOOfCYMFI2vS4L5A52xABqO3p6s1XkRlsyDb8E=', t.perfil, 1
  FROM condominio c
 CROSS JOIN (SELECT 'Síndico de Teste' nome, 'sindico@condoflow.com.br' email, 'SINDICO' perfil FROM dual
             UNION ALL SELECT 'Conselheiro de Teste', 'conselheiro@condoflow.com.br', 'CONSELHEIRO' FROM dual
             UNION ALL SELECT 'Porteiro de Teste', 'porteiro@condoflow.com.br', 'PORTEIRO' FROM dual
             UNION ALL SELECT 'Morador de Teste', 'morador@condoflow.com.br', 'MORADOR' FROM dual
             UNION ALL SELECT 'Moradora de Teste 2', 'morador2@condoflow.com.br', 'MORADOR' FROM dual) t
 WHERE c.cnpj = '11.222.333/0001-81';

INSERT INTO bloco (condominio_id, nome)
SELECT c.id, b.nome
  FROM condominio c
 CROSS JOIN (SELECT 'Bloco A' nome FROM dual UNION ALL SELECT 'Bloco B' FROM dual
             UNION ALL SELECT 'Bloco C' FROM dual) b
 WHERE c.cnpj = '11.222.333/0001-81';

INSERT INTO unidade (bloco_id, numero)
SELECT b.id, n.numero
  FROM bloco b
  JOIN condominio c ON c.id = b.condominio_id
 CROSS JOIN (SELECT '101' numero FROM dual UNION ALL SELECT '102' FROM dual
             UNION ALL SELECT '201' FROM dual UNION ALL SELECT '202' FROM dual) n
 WHERE c.cnpj = '11.222.333/0001-81';

INSERT INTO unidade_morador (unidade_id, usuario_id, tipo)
SELECT u.id, us.id, 'PROPRIETARIO'
  FROM unidade u JOIN bloco b ON b.id = u.bloco_id
  JOIN usuario us ON us.email = 'morador@condoflow.com.br'
 WHERE b.nome = 'Bloco A' AND u.numero = '101'
   AND b.condominio_id = us.condominio_id;

INSERT INTO unidade_morador (unidade_id, usuario_id, tipo)
SELECT u.id, us.id, 'INQUILINO'
  FROM unidade u JOIN bloco b ON b.id = u.bloco_id
  JOIN usuario us ON us.email = 'morador2@condoflow.com.br'
 WHERE b.nome = 'Bloco A' AND u.numero = '102'
   AND b.condominio_id = us.condominio_id;

-- ---- 2) Massa de dados ------------------------------------------------------
-- 34 condomínios, um em cada cidade abaixo (códigos IBGE de capitais e polos regionais)
INSERT INTO condominio (nome, endereco, id_municipio)
SELECT DECODE(MOD(l.rn, 6), 0, 'Residencial Aurora', 1, 'Edifício Solar', 2, 'Condomínio Parque Verde',
                            3, 'Residencial Bela Vista', 4, 'Edifício Horizonte', 'Condomínio Jardim Real')
       || ' ' || m.nome,
       'Rua das Palmeiras, ' || (100 + l.rn * 7),
       m.id_municipio
  FROM (SELECT ROWNUM rn, COLUMN_VALUE AS id
          FROM TABLE(SYS.ODCINUMBERLIST(
               3550308, 3509502, 3548906, 3543402, 3552205, 3549904, 3304557, 3106200, 3170206,
               4106902, 4113700, 4314902, 4205407, 4209102, 5300108, 5208707, 5002704, 5103403,
               2927408, 2304400, 2611606, 2408102, 2507507, 2704302, 2800308, 2111300, 2211001,
               3205309, 1302603, 1501402, 1100205, 1200401, 1400100, 1600303, 1721000))) l
  JOIN tab_municipio m ON m.id_municipio = l.id
 ORDER BY l.rn;

-- um síndico por condomínio da massa
INSERT INTO usuario (condominio_id, nome, email, senha_hash, perfil, ativo)
SELECT c.id, 'Síndico ' || c.id, 'sindico' || c.id || '@condoflow.test',
       '120000:v1LBXcm4x12Dsk+nkgc3vA==:oPv+/rOOfCYMFI2vS4L5A52xABqO3p6s1XkRlsyDb8E=', 'SINDICO', 1
  FROM condominio c
 WHERE c.cnpj IS NULL;

-- 3 a 6 blocos por condomínio
INSERT INTO bloco (condominio_id, nome)
SELECT c.id, 'Bloco ' || CHR(64 + l.n)
  FROM condominio c
  JOIN (SELECT LEVEL n FROM dual CONNECT BY LEVEL <= 6) l ON l.n <= 3 + MOD(c.id, 4)
 WHERE c.cnpj IS NULL;

-- 12 a 24 unidades por bloco (andares de 4 apartamentos: 101..104, 201..204 ...)
INSERT INTO unidade (bloco_id, numero)
SELECT b.id, TO_CHAR(100 * CEIL(l.n / 4) + MOD(l.n - 1, 4) + 1)
  FROM bloco b
  JOIN condominio c ON c.id = b.condominio_id
  JOIN (SELECT LEVEL n FROM dual CONNECT BY LEVEL <= 24) l ON l.n <= 4 * (3 + MOD(b.condominio_id, 4))
 WHERE c.cnpj IS NULL;

-- um morador proprietário por unidade
INSERT INTO usuario (condominio_id, nome, email, senha_hash, perfil, ativo)
SELECT b.condominio_id,
       DECODE(MOD(u.id, 10), 0, 'Ana', 1, 'Bruno', 2, 'Carla', 3, 'Diego', 4, 'Elisa',
                             5, 'Fábio', 6, 'Gabriela', 7, 'Hugo', 8, 'Isabela', 'João')
       || ' ' ||
       DECODE(MOD(TRUNC(u.id / 10), 10), 0, 'Silva', 1, 'Souza', 2, 'Oliveira', 3, 'Santos', 4, 'Lima',
                                         5, 'Pereira', 6, 'Costa', 7, 'Ribeiro', 8, 'Almeida', 'Carvalho'),
       'morador' || u.id || '@condoflow.test',
       '120000:v1LBXcm4x12Dsk+nkgc3vA==:oPv+/rOOfCYMFI2vS4L5A52xABqO3p6s1XkRlsyDb8E=', 'MORADOR', 1
  FROM unidade u
  JOIN bloco b ON b.id = u.bloco_id
  JOIN condominio c ON c.id = b.condominio_id
 WHERE c.cnpj IS NULL;

INSERT INTO unidade_morador (unidade_id, usuario_id, tipo)
SELECT u.id, us.id, 'PROPRIETARIO'
  FROM unidade u
  JOIN usuario us ON us.email = 'morador' || u.id || '@condoflow.test';

-- áreas comuns (todos os condomínios, inclusive o de demonstração)
INSERT INTO area_comum (condominio_id, nome, capacidade, taxa_uso, hora_abertura, hora_fechamento)
SELECT c.id, a.nome, a.cap, a.taxa, a.ab, a.fe
  FROM condominio c
 CROSS JOIN (SELECT 'Salão de Festas' nome, 80 cap, 150 taxa, 8 ab, 22 fe FROM dual
             UNION ALL SELECT 'Churrasqueira', 30, 80, 10, 22 FROM dual
             UNION ALL SELECT 'Quadra Poliesportiva', 20, 0, 7, 22 FROM dual) a;

-- cobranças mensais de jan/2025 a nov/2026 (vencimento dia 10). Nos últimos meses a
-- inadimplência é maior. Cobranças pagas já trazem multa/juros se pagas em atraso.
INSERT INTO cobranca (unidade_id, tipo, descricao, competencia, valor, vencimento,
                      status, valor_pago, data_pagamento)
SELECT x.unidade_id, 'CONDOMINIO', 'Taxa condominial ' || TO_CHAR(x.comp, 'MM/YYYY'),
       x.comp, x.valor, x.venc,
       CASE WHEN x.r > 0.995 THEN 'CANCELADA' WHEN x.r < x.limite THEN 'PAGA' ELSE 'ABERTA' END,
       CASE WHEN x.r < x.limite THEN fn_valor_atualizado(x.valor, x.venc, x.venc + x.atraso) END,
       CASE WHEN x.r < x.limite THEN x.venc + x.atraso END
  FROM (SELECT u.id AS unidade_id,
               m.comp,
               250 + MOD(b.condominio_id * 53, 400)               AS valor,
               m.comp + 9                                          AS venc,
               DBMS_RANDOM.VALUE                                   AS r,
               MOD(ROWNUM, 15)                                     AS atraso,
               CASE WHEN m.comp >= DATE '2026-08-01' THEN 0.55 ELSE 0.85 END AS limite
          FROM unidade u
          JOIN bloco b ON b.id = u.bloco_id
         CROSS JOIN (SELECT ADD_MONTHS(DATE '2025-01-01', LEVEL - 1) AS comp
                       FROM dual CONNECT BY LEVEL <= 23) m) x;

-- reservas: uma a cada 3 dias por área (out/2026 a jan/2027), 10h às 14h, sem conflitos
INSERT INTO reserva (area_id, unidade_id, usuario_id, data_reserva, hora_inicio, hora_fim, status)
SELECT a.id, un.id, s.id, DATE '2026-10-01' + d.k * 3, 10, 14,
       CASE WHEN MOD(d.k, 7) = 0 THEN 'CANCELADA' ELSE 'ATIVA' END
  FROM area_comum a
 CROSS JOIN (SELECT LEVEL - 1 AS k FROM dual CONNECT BY LEVEL <= 40) d
  JOIN (SELECT u.id, b.condominio_id,
               ROW_NUMBER() OVER (PARTITION BY b.condominio_id ORDER BY u.id) AS rn,
               COUNT(*)     OVER (PARTITION BY b.condominio_id)              AS cnt
          FROM unidade u JOIN bloco b ON b.id = u.bloco_id) un
    ON un.condominio_id = a.condominio_id AND un.rn = MOD(d.k * 7 + a.id, un.cnt) + 1
  JOIN (SELECT condominio_id, MIN(id) AS id FROM usuario WHERE perfil = 'SINDICO' GROUP BY condominio_id) s
    ON s.condominio_id = a.condominio_id;

COMMIT;

-- Atualiza a view materializada e as estatísticas do otimizador
BEGIN
    DBMS_MVIEW.REFRESH('MV_INADIMPLENCIA_UF', 'C');
    DBMS_STATS.GATHER_SCHEMA_STATS(USER);
END;
/

-- Conferência da carga
SELECT 'regioes' tabela, COUNT(*) qtde FROM tab_regiao
UNION ALL SELECT 'ufs', COUNT(*) FROM tab_uf
UNION ALL SELECT 'municipios', COUNT(*) FROM tab_municipio
UNION ALL SELECT 'condominios', COUNT(*) FROM condominio
UNION ALL SELECT 'blocos', COUNT(*) FROM bloco
UNION ALL SELECT 'unidades', COUNT(*) FROM unidade
UNION ALL SELECT 'usuarios', COUNT(*) FROM usuario
UNION ALL SELECT 'moradores (N:M)', COUNT(*) FROM unidade_morador
UNION ALL SELECT 'cobrancas', COUNT(*) FROM cobranca
UNION ALL SELECT 'areas', COUNT(*) FROM area_comum
UNION ALL SELECT 'reservas', COUNT(*) FROM reserva;
