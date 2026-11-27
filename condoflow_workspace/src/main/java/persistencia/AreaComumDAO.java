package persistencia;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import modelo.AreaComum;

/** Áreas comuns: leitura pela view vw_area_comum; escrita pelas procedures sp_area_*. */
public class AreaComumDAO {

    private static final String COLUNAS =
            "SELECT id, condominio_id, nome, capacidade, taxa_uso, hora_abertura, hora_fechamento, ativa "
            + "FROM vw_area_comum ";
    private static final String SQL_LISTAR = COLUNAS + "WHERE condominio_id = ? ORDER BY nome";
    private static final String SQL_BUSCAR = COLUNAS + "WHERE id = ? AND condominio_id = ?";
    private static final String CALL_INSERIR = "{call sp_area_incluir(?, ?, ?, ?, ?, ?, ?, ?)}";
    private static final String CALL_ATUALIZAR = "{call sp_area_atualizar(?, ?, ?, ?, ?, ?, ?, ?)}";
    private static final String CALL_EXCLUIR = "{call sp_area_excluir(?, ?)}";

    public List<AreaComum> listarPorCondominio(int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR)) {

            ps.setInt(1, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                List<AreaComum> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar as áreas comuns.", e);
        }
    }

    public AreaComum buscarPorId(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {

            ps.setInt(1, id);
            ps.setInt(2, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao buscar a área comum.", e);
        }
    }

    public void inserir(AreaComum a) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_INSERIR)) {

            cs.setInt(1, a.getCondominioId());
            cs.setString(2, a.getNome());
            cs.setInt(3, a.getCapacidade());
            cs.setBigDecimal(4, a.getTaxaUso());
            cs.setInt(5, a.getHoraAbertura());
            cs.setInt(6, a.getHoraFechamento());
            cs.setInt(7, a.isAtiva() ? 1 : 0);
            cs.registerOutParameter(8, Types.INTEGER);
            cs.execute();
            a.setId(cs.getInt(8));
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao inserir a área comum.", e);
        }
    }

    public void atualizar(AreaComum a) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_ATUALIZAR)) {

            cs.setInt(1, a.getId());
            cs.setInt(2, a.getCondominioId());
            cs.setString(3, a.getNome());
            cs.setInt(4, a.getCapacidade());
            cs.setBigDecimal(5, a.getTaxaUso());
            cs.setInt(6, a.getHoraAbertura());
            cs.setInt(7, a.getHoraFechamento());
            cs.setInt(8, a.isAtiva() ? 1 : 0);
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao atualizar a área comum.", e);
        }
    }

    public void excluir(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_EXCLUIR)) {

            cs.setInt(1, id);
            cs.setInt(2, condominioId);
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao excluir a área comum.", e);
        }
    }

    private AreaComum mapear(ResultSet rs) throws SQLException {
        AreaComum a = new AreaComum();
        a.setId(rs.getInt("id"));
        a.setCondominioId(rs.getInt("condominio_id"));
        a.setNome(rs.getString("nome"));
        a.setCapacidade(rs.getInt("capacidade"));
        a.setTaxaUso(rs.getBigDecimal("taxa_uso"));
        a.setHoraAbertura(rs.getInt("hora_abertura"));
        a.setHoraFechamento(rs.getInt("hora_fechamento"));
        a.setAtiva(rs.getInt("ativa") != 0);
        return a;
    }
}
