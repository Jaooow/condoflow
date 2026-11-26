package persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import modelo.Bloco;

public class BlocoDAO {

	private static final String SQL_INSERIR =
            "INSERT INTO bloco (condominio_id, nome) VALUES (?, ?)";
    private static final String SQL_ATUALIZAR =
            "UPDATE bloco SET nome = ? WHERE id = ? AND condominio_id = ?";
    private static final String SQL_EXCLUIR =
            "DELETE FROM bloco WHERE id = ? AND condominio_id = ?";
    private static final String SQL_BUSCAR =
            "SELECT id, condominio_id, nome FROM bloco WHERE id = ? AND condominio_id = ?";
    private static final String SQL_LISTAR =
            "SELECT id, condominio_id, nome FROM bloco WHERE condominio_id = ? ORDER BY nome";
    private static final String SQL_EXISTE_NOME =
            "SELECT COUNT(*) FROM bloco WHERE condominio_id = ? AND nome = ? AND id <> ?";
    private static final String SQL_POSSUI_UNIDADES =
            "SELECT COUNT(*) FROM unidade WHERE bloco_id = ?";

    /** Insere o bloco e preenche o id gerado pelo banco. */
    public void inserir(Bloco bloco) {
        try (Connection con = ConnectionFactory.getConnection()) {
            inserir(con, bloco);
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao inserir o bloco.", e);
        }
    }

    /** Versão para uso em transação: usa a conexão recebida e NÃO a fecha. */
    public void inserir(Connection con, Bloco bloco) {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, bloco.getCondominioId());
            ps.setString(2, bloco.getNome());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    bloco.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao inserir o bloco.", e);
        }
    }

    public void atualizar(Bloco bloco) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ATUALIZAR)) {

            ps.setString(1, bloco.getNome());
            ps.setInt(2, bloco.getId());
            ps.setInt(3, bloco.getCondominioId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao atualizar o bloco.", e);
        }
    }

    public void excluir(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXCLUIR)) {

            ps.setInt(1, id);
            ps.setInt(2, condominioId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao excluir o bloco.", e);
        }
    }

    /** Retorna o bloco do condomínio informado, ou null se não existir. */
    public Bloco buscarPorId(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {

            ps.setInt(1, id);
            ps.setInt(2, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao buscar o bloco.", e);
        }
    }

    public List<Bloco> listarPorCondominio(int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR)) {

            ps.setInt(1, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Bloco> blocos = new ArrayList<>();
                while (rs.next()) {
                    blocos.add(mapear(rs));
                }
                return blocos;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar os blocos.", e);
        }
    }

    /** Existe outro bloco (id diferente) com este nome no condomínio? */
    public boolean existeComNome(int condominioId, String nome, int idIgnorado) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE_NOME)) {

            ps.setInt(1, condominioId);
            ps.setString(2, nome);
            ps.setInt(3, idIgnorado);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao verificar o nome do bloco.", e);
        }
    }

    public boolean possuiUnidades(int blocoId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_POSSUI_UNIDADES)) {

            ps.setInt(1, blocoId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao verificar as unidades do bloco.", e);
        }
    }

    private Bloco mapear(ResultSet rs) throws SQLException {
        Bloco bloco = new Bloco();
        bloco.setId(rs.getInt("id"));
        bloco.setCondominioId(rs.getInt("condominio_id"));
        bloco.setNome(rs.getString("nome"));
        return bloco;
    }

}
