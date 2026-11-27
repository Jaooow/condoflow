package persistencia;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import modelo.Unidade;

/** Acesso às unidades: leitura pela view vw_unidade, escrita pelas procedures sp_unidade_*. */
public class UnidadeDAO {

    private static final String CALL_INSERIR = "{call sp_unidade_incluir(?, ?, ?)}";
    private static final String CALL_ATUALIZAR = "{call sp_unidade_atualizar(?, ?, ?)}";
    private static final String CALL_EXCLUIR = "{call sp_unidade_excluir(?)}";
    // vw_unidade já traz o condominio_id (vem do JOIN com bloco, feito dentro da view)
    private static final String SQL_BUSCAR =
            "SELECT id, bloco_id, numero, bloco_nome FROM vw_unidade WHERE id = ? AND condominio_id = ?";
    private static final String SQL_LISTAR =
            "SELECT id, bloco_id, numero, bloco_nome FROM vw_unidade "
            + "WHERE condominio_id = ? ORDER BY bloco_nome, numero";
    private static final String SQL_EXISTE_NUMERO =
            "SELECT COUNT(*) FROM vw_unidade WHERE bloco_id = ? AND numero = ? AND id <> ?";
    private static final String SQL_POSSUI_MORADORES =
            "SELECT COUNT(*) FROM vw_morador_unidade WHERE unidade_id = ?";

    /** Insere a unidade e preenche o id gerado pelo banco. */
    public void inserir(Unidade unidade) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_INSERIR)) {

            cs.setInt(1, unidade.getBlocoId());
            cs.setString(2, unidade.getNumero());
            cs.registerOutParameter(3, Types.INTEGER);
            cs.execute();
            unidade.setId(cs.getInt(3));
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao inserir a unidade.", e);
        }
    }

    public void atualizar(Unidade unidade) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_ATUALIZAR)) {

            cs.setInt(1, unidade.getId());
            cs.setInt(2, unidade.getBlocoId());
            cs.setString(3, unidade.getNumero());
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao atualizar a unidade.", e);
        }
    }

    public void excluir(int id) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_EXCLUIR)) {

            cs.setInt(1, id);
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao excluir a unidade.", e);
        }
    }

    /** Retorna a unidade do condomínio informado, ou null se não existir. */
    public Unidade buscarPorId(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {

            ps.setInt(1, id);
            ps.setInt(2, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao buscar a unidade.", e);
        }
    }

    public List<Unidade> listarPorCondominio(int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR)) {

            ps.setInt(1, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Unidade> unidades = new ArrayList<>();
                while (rs.next()) {
                    unidades.add(mapear(rs));
                }
                return unidades;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar as unidades.", e);
        }
    }

    /** Existe outra unidade (id diferente) com este número no bloco? */
    public boolean existeNumeroNoBloco(int blocoId, String numero, int idIgnorado) {
        return Consulta.existe(SQL_EXISTE_NUMERO, "Erro ao verificar o número da unidade.",
                blocoId, numero, idIgnorado);
    }

    public boolean possuiMoradores(int unidadeId) {
        return Consulta.existe(SQL_POSSUI_MORADORES, "Erro ao verificar os moradores da unidade.", unidadeId);
    }

    private Unidade mapear(ResultSet rs) throws SQLException {
        Unidade unidade = new Unidade();
        unidade.setId(rs.getInt("id"));
        unidade.setBlocoId(rs.getInt("bloco_id"));
        unidade.setNumero(rs.getString("numero"));
        unidade.setBlocoNome(rs.getString("bloco_nome"));
        return unidade;
    }
}
