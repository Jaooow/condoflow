package persistencia;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import modelo.Cobranca;
import modelo.Inadimplente;

/**
 * Acesso às cobranças. Leitura pelas views vw_cobranca e vw_inadimplencia_unidade; escrita pelas
 * procedures (as regras de negócio estão no banco, em PL/SQL). As procedures não confirmam a
 * transação: as versões que recebem Connection deixam o COMMIT para a camada de serviço.
 */
public class CobrancaDAO {

    private static final String COLUNAS =
            "SELECT id, unidade_id, bloco_nome, unidade_numero, tipo, descricao, competencia, valor, "
            + "vencimento, status, situacao, valor_pago, data_pagamento, valor_atualizado, dias_atraso "
            + "FROM vw_cobranca ";

    // Limite de 300 linhas na tela (a massa de dados é grande); os filtros refinam a busca.
    private static final String SQL_LISTAR = COLUNAS
            + "WHERE condominio_id = ? AND (? IS NULL OR situacao = ?) "
            + "AND (? IS NULL OR competencia = ?) "
            + "ORDER BY vencimento DESC, bloco_nome, unidade_numero FETCH FIRST 300 ROWS ONLY";
    private static final String SQL_BUSCAR = COLUNAS + "WHERE id = ? AND condominio_id = ?";
    private static final String SQL_INADIMPLENTES =
            "SELECT unidade_id, bloco_nome, unidade_numero, qtde_vencidas, valor_original, "
            + "valor_atualizado, maior_atraso, moradores FROM vw_inadimplencia_unidade "
            + "WHERE condominio_id = ? ORDER BY valor_atualizado DESC";

    private static final String CALL_LOTE = "{call sp_gerar_cobranca_lote(?, ?, ?, ?, ?, ?)}";
    private static final String CALL_BAIXAR = "{call sp_baixar_cobranca(?, ?, ?, ?)}";
    private static final String CALL_CANCELAR = "{call sp_cancelar_cobranca(?, ?)}";
    private static final String CALL_DA_RESERVA = "{call sp_cobranca_da_reserva(?, ?, ?)}";

    /** Lista as cobranças do condomínio. situacao e competencia podem ser null (sem filtro). */
    public List<Cobranca> listar(int condominioId, String situacao, LocalDate competencia) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR)) {

            Date comp = competencia == null ? null : Date.valueOf(competencia);
            ps.setInt(1, condominioId);
            ps.setString(2, situacao);
            ps.setString(3, situacao);
            ps.setDate(4, comp);
            ps.setDate(5, comp);
            try (ResultSet rs = ps.executeQuery()) {
                List<Cobranca> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar as cobranças.", e);
        }
    }

    public Cobranca buscarPorId(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {

            ps.setInt(1, id);
            ps.setInt(2, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao buscar a cobrança.", e);
        }
    }

    public List<Inadimplente> listarInadimplentes(int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INADIMPLENTES)) {

            ps.setInt(1, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Inadimplente> lista = new ArrayList<>();
                while (rs.next()) {
                    Inadimplente i = new Inadimplente();
                    i.setUnidadeId(rs.getInt("unidade_id"));
                    i.setBlocoNome(rs.getString("bloco_nome"));
                    i.setUnidadeNumero(rs.getString("unidade_numero"));
                    i.setQtdeVencidas(rs.getInt("qtde_vencidas"));
                    i.setValorOriginal(rs.getBigDecimal("valor_original"));
                    i.setValorAtualizado(rs.getBigDecimal("valor_atualizado"));
                    i.setMaiorAtraso(rs.getInt("maior_atraso"));
                    i.setMoradores(rs.getString("moradores"));
                    lista.add(i);
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar a inadimplência.", e);
        }
    }

    /** Gera a cobrança do mês para todas as unidades. Usa a conexão da transação; retorna a quantidade. */
    public int gerarLote(Connection con, int condominioId, LocalDate competencia, BigDecimal valor,
            LocalDate vencimento, String descricao) {
        try (CallableStatement cs = con.prepareCall(CALL_LOTE)) {
            cs.setInt(1, condominioId);
            cs.setDate(2, Date.valueOf(competencia));
            cs.setBigDecimal(3, valor);
            cs.setDate(4, Date.valueOf(vencimento));
            cs.setString(5, descricao);
            cs.registerOutParameter(6, Types.INTEGER);
            cs.execute();
            return cs.getInt(6);
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao gerar as cobranças.", e);
        }
    }

    public void baixar(int id, int condominioId, BigDecimal valorPago, LocalDate data) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_BAIXAR)) {

            cs.setInt(1, id);
            cs.setInt(2, condominioId);
            cs.setBigDecimal(3, valorPago);
            cs.setDate(4, Date.valueOf(data));
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao baixar a cobrança.", e);
        }
    }

    public void cancelar(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_CANCELAR)) {

            cs.setInt(1, id);
            cs.setInt(2, condominioId);
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao cancelar a cobrança.", e);
        }
    }

    /** Gera a cobrança da taxa de uso da reserva (na transação da reserva). Retorna o id, ou 0 se não há taxa. */
    public int gerarDaReserva(Connection con, int reservaId, int condominioId) {
        try (CallableStatement cs = con.prepareCall(CALL_DA_RESERVA)) {
            cs.setInt(1, reservaId);
            cs.setInt(2, condominioId);
            cs.registerOutParameter(3, Types.INTEGER);
            cs.execute();
            return cs.getInt(3); // NULL do banco vira 0
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao gerar a cobrança da reserva.", e);
        }
    }

    private Cobranca mapear(ResultSet rs) throws SQLException {
        Cobranca c = new Cobranca();
        c.setId(rs.getInt("id"));
        c.setUnidadeId(rs.getInt("unidade_id"));
        c.setBlocoNome(rs.getString("bloco_nome"));
        c.setUnidadeNumero(rs.getString("unidade_numero"));
        c.setTipo(rs.getString("tipo"));
        c.setDescricao(rs.getString("descricao"));
        c.setCompetencia(rs.getDate("competencia").toLocalDate());
        c.setValor(rs.getBigDecimal("valor"));
        c.setVencimento(rs.getDate("vencimento").toLocalDate());
        c.setStatus(rs.getString("status"));
        c.setSituacao(rs.getString("situacao"));
        c.setValorPago(rs.getBigDecimal("valor_pago"));
        Date pagamento = rs.getDate("data_pagamento");
        c.setDataPagamento(pagamento == null ? null : pagamento.toLocalDate());
        c.setValorAtualizado(rs.getBigDecimal("valor_atualizado"));
        c.setDiasAtraso(rs.getInt("dias_atraso"));
        return c;
    }
}
