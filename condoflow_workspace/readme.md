# CondoFlow (Oracle) - como executar

## 1. Banco de dados (Oracle XE 21c ou Free 23ai)
Antes: **pare o Tomcat** (ele mantém conexões abertas com os usuários que serão recriados).
Descubra o serviço: `SELECT name FROM v$pdbs;` (XEPDB1 no XE, FREEPDB1 no Free). Ajuste o `ALTER SESSION SET CONTAINER` do script 01 e a URL em `src/main/webapp/META-INF/context.xml`.

Pasta `src/main/resources/db/oracle/`, nesta ordem:

| # | Script | Executar como | O que faz |
|---|--------|---------------|-----------|
| 01 | usuarios-e-roles | SYS (SYSDBA) | usuários CONDOFLOW (dono), CF_APP (aplicação), CF_LEITOR, CF_GESTOR; roles |
| 02 | ibge | CONDOFLOW | base IBGE do professor (intacta) |
| 03 | tabelas | CONDOFLOW | 9 tabelas novas (1:N e N:M), índices |
| 04 | funcoes-procedures | CONDOFLOW | 2 funções + procedures (com EXCEPTION / RAISE_APPLICATION_ERROR) |
| 05 | triggers | CONDOFLOW | 3 triggers |
| 06 | views | CONDOFLOW | views + view materializada |
| 07 | seguranca | CONDOFLOW | GRANTs às roles |
| 08 | carga | CONDOFLOW | dados de demonstração + volume (~34 condomínios, ~63 mil cobranças) |
| 09 | testes-banco | CONDOFLOW | testes (termina em ROLLBACK) |
| 99 | limpar | SYSTEM | remove tudo |

Confira no final do 04/05/06 a consulta `user_errors`: não deve listar nada.

## 2. Aplicação
- `build.gradle` agora usa o driver `ojdbc11` (o MySQL saiu).
- Rode `gradle clean war deploy` (ou o fluxo habitual do Eclipse/SmartTomcat) e inicie o Tomcat.
- O CSS (Tailwind) já está compilado em `webapp/css/app.css`. Só precisa de Node se mudar as telas: `npm install` e `npm run css`.

Logins de teste (senha `123456`): `sindico@`, `conselheiro@`, `porteiro@`, `morador@`, `morador2@` + `condoflow.com.br`.

## 3. Arquitetura (Opção C: o app só usa views e procedures)
- CF_APP **não tem acesso às tabelas**: lê `vw_*` e executa `sp_*`.
- Erros de regra de negócio: `RAISE_APPLICATION_ERROR(-20xxx)` -> `BancoErros` -> `RegraNegocioException` -> mensagem na tela.
- Procedures não dão COMMIT: a transação é do Service (`Transacao`).
- Concorrência: `SELECT ... FOR UPDATE` em `sp_criar_reserva` e `sp_baixar_cobranca`.

## 4. Roteiro de teste na tela
1. Entrar como síndico -> Condomínio (selects Região > UF > Município).
2. Blocos / Unidades / Moradores (vincular e remover).
3. Cobranças -> Gerar mês (repetir o mesmo mês: erro amigável) -> Dar baixa (valor menor que o atualizado: erro).
4. Inadimplência e Painel financeiro (comparativo com UF/região; "Atualizar painel" reconstrói a view materializada).
5. Áreas -> Reservas (conflito de horário, fora do horário, data passada; área com taxa gera cobrança).
6. Entrar como morador: só vê o menu de espaços e só reserva para as próprias unidades.

## 5. Onde está cada tópico
JDBC/DAO/PreparedStatement/CallableStatement: `persistencia/` · Transações: `servico/` + `Transacao` · Validator: `validacao/` · PRG: `*SalvarCommand` + `Sessao` · Front Controller/Command: `web/FrontController`, `web/*/*Rotas` · Filters: `filtro/` · Page Controller: `DisponibilidadeServlet` · DTO/API: `dto/`, `/api/*` · JNDI: `context.xml` · Tailwind: `src/main/css/input.css`.

## 6. Modelo (MER)
```mermaid
erDiagram
  TAB_MUNICIPIO ||--o{ CONDOMINIO : "localiza"
  CONDOMINIO ||--o{ USUARIO : tem
  CONDOMINIO ||--o{ BLOCO : tem
  BLOCO ||--o{ UNIDADE : tem
  UNIDADE ||--o{ UNIDADE_MORADOR : ""
  USUARIO ||--o{ UNIDADE_MORADOR : ""
  UNIDADE ||--o{ COBRANCA : recebe
  CONDOMINIO ||--o{ AREA_COMUM : tem
  AREA_COMUM ||--o{ RESERVA : "e reservada"
  UNIDADE ||--o{ RESERVA : faz
  COBRANCA |o--o| RESERVA : "taxa de uso"
  USUARIO ||--o{ LOG_AUDITORIA : ""
```
