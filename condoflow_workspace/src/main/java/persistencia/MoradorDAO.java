package persistencia;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import modelo.Unidade;
import modelo.Vinculo;

/** Vínculo morador <-> unidade (relacionamento N:M). Leitura: vw_morador_unidade; escrita: procedures. */
public class MoradorDAO {

    private static final String SQL_POR_UNIDADE =
            "SELECT unidade_id, usuario_id, usuario_nome, usuario_email, tipo "
            + "FROM vw_morador_unidade WHERE unidade_id = ? AND condominio_id = ? ORDER BY usuario_nome";
    private static final String SQL_UNIDADES_DO_USUARIO =
            "SELECT unidade_id, unidade_numero, bloco_nome FROM vw_morador_unidade "
            + "WHERE usuario_id = ? AND condominio_id = ? ORDER BY bloco_nome, unidade_numero";
    private static final String CALL_VINCULAR = "{call sp_vincular_morador(?, ?, ?, ?)}";
    private static final String CALL_DESVINCULAR = "{call sp_desvincular_morador(?, ?, ?)}";

    public List<Vinculo> listarPorUnidade(int unidadeId, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_POR_UNIDADE)) {

            ps.setInt(1, unidadeId);
            ps.setInt(2, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Vinculo> vinculos = new ArrayList<>();
                while (rs.next()) {
                    Vinculo v = new Vinculo();
                    v.setUnidadeId(rs.getInt("unidade_id"));
                    v.setUsuarioId(rs.getInt("usuario_id"));
                    v.setUsuarioNome(rs.getString("usuario_nome"));
                    v.setUsuarioEmail(rs.getString("usuario_email"));
                    v.setTipo(rs.getString("tipo"));
                    vinculos.add(v);
                }
                return vinculos;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar os moradores da unidade.", e);
        }
    }

    /** Unidades em que o usuário mora (usadas para limitar as reservas do morador). */
    public List<Unidade> unidadesDoUsuario(int usuarioId, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UNIDADES_DO_USUARIO)) {

            ps.setInt(1, usuarioId);
            ps.setInt(2, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Unidade> unidades = new ArrayList<>();
                while (rs.next()) {
                    Unidade u = new Unidade();
                    u.setId(rs.getInt("unidade_id"));
                    u.setNumero(rs.getString("unidade_numero"));
                    u.setBlocoNome(rs.getString("bloco_nome"));
                    unidades.add(u);
                }
                return unidades;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar as unidades do usuário.", e);
        }
    }

    public void vincular(int unidadeId, int usuarioId, String tipo, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_VINCULAR)) {

            cs.setInt(1, unidadeId);
            cs.setInt(2, usuarioId);
            cs.setString(3, tipo);
            cs.setInt(4, condominioId);
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao vincular o morador.", e);
        }
    }

    public void desvincular(int unidadeId, int usuarioId, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_DESVINCULAR)) {

            cs.setInt(1, unidadeId);
            cs.setInt(2, usuarioId);
            cs.setInt(3, condominioId);
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao desvincular o morador.", e);
        }
    }
}
