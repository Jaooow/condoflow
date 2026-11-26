package persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import modelo.Unidade;

public class UnidadeDAO {

    private static final String SQL_INSERIR =
            "INSERT INTO unidade (bloco_id, numero) VALUES (?, ?)";
    private static final String SQL_ATUALIZAR =
            "UPDATE unidade SET bloco_id = ?, numero = ? WHERE id = ?";
    private static final String SQL_EXCLUIR =
            "DELETE FROM unidade WHERE id = ?";
    private static final String SQL_BUSCAR =
            "SELECT u.id, u.bloco_id, u.numero, b.nome AS bloco_nome "
            + "FROM unidade u JOIN bloco b ON b.id = u.bloco_id "
            + "WHERE u.id = ? AND b.condominio_id = ?";
    private static final String SQL_LISTAR =
            "SELECT u.id, u.bloco_id, u.numero, b.nome AS bloco_nome "
            + "FROM unidade u JOIN bloco b ON b.id = u.bloco_id "
            + "WHERE b.condominio_id = ? ORDER BY b.nome, u.numero";
    private static final String SQL_EXISTE_NUMERO =
            "SELECT COUNT(*) FROM unidade WHERE bloco_id = ? AND numero = ? AND id <> ?";
    private static final String SQL_POSSUI_MORADORES =
            "SELECT COUNT(*) FROM unidade_morador WHERE unidade_id = ?";

    /** Insere a unidade e preenche o id gerado pelo banco. */
    public void inserir(Unidade unidade) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, unidade.getBlocoId());
            ps.setString(2, unidade.getNumero());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    unidade.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao inserir a unidade.", e);
        }
    }

    public void atualizar(Unidade unidade) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ATUALIZAR)) {

            ps.setInt(1, unidade.getBlocoId());
            ps.setString(2, unidade.getNumero());
            ps.setInt(3, unidade.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao atualizar a unidade.", e);
        }
    }

    public void excluir(int id) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXCLUIR)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao excluir a unidade.", e);
        }
    }

    /** Retorna a unidade se ela pertence ao condomínio informado, ou null. */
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
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE_NUMERO)) {

            ps.setInt(1, blocoId);
            ps.setString(2, numero);
            ps.setInt(3, idIgnorado);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao verificar o número da unidade.", e);
        }
    }

    public boolean possuiMoradores(int unidadeId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_POSSUI_MORADORES)) {

            ps.setInt(1, unidadeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao verificar os moradores da unidade.", e);
        }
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