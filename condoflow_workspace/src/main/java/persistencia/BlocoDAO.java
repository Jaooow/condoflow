package persistencia;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import modelo.Bloco;

/**
 * Acesso aos blocos. A aplicação não enxerga a tabela: lê pela view vw_bloco
 * e grava pelas procedures sp_bloco_*.
 */
public class BlocoDAO {

    private static final String CALL_INSERIR = "{call sp_bloco_incluir(?, ?, ?)}";
    private static final String CALL_ATUALIZAR = "{call sp_bloco_atualizar(?, ?, ?)}";
    private static final String CALL_EXCLUIR = "{call sp_bloco_excluir(?, ?)}";
    private static final String SQL_BUSCAR =
            "SELECT id, condominio_id, nome FROM vw_bloco WHERE id = ? AND condominio_id = ?";
    private static final String SQL_LISTAR =
            "SELECT id, condominio_id, nome FROM vw_bloco WHERE condominio_id = ? ORDER BY nome";
    private static final String SQL_EXISTE_NOME =
            "SELECT COUNT(*) FROM vw_bloco WHERE condominio_id = ? AND nome = ? AND id <> ?";
    private static final String SQL_POSSUI_UNIDADES =
            "SELECT COUNT(*) FROM vw_unidade WHERE bloco_id = ?";

    /** Insere o bloco e preenche o id gerado pelo banco. */
    public void inserir(Bloco bloco) {
        try (Connection con = ConnectionFactory.getConnection()) {
            inserir(con, bloco);
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao inserir o bloco.", e);
        }
    }

    /** Versão para uso em transação: usa a conexão recebida e NÃO a fecha. */
    public void inserir(Connection con, Bloco bloco) {
        try (CallableStatement cs = con.prepareCall(CALL_INSERIR)) {
            cs.setInt(1, bloco.getCondominioId());
            cs.setString(2, bloco.getNome());
            cs.registerOutParameter(3, Types.INTEGER);
            cs.execute();
            bloco.setId(cs.getInt(3));
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao inserir o bloco.", e);
        }
    }

    public void atualizar(Bloco bloco) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_ATUALIZAR)) {
            cs.setInt(1, bloco.getId());
            cs.setInt(2, bloco.getCondominioId());
            cs.setString(3, bloco.getNome());
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao atualizar o bloco.", e);
        }
    }

    public void excluir(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_EXCLUIR)) {
            cs.setInt(1, id);
            cs.setInt(2, condominioId);
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao excluir o bloco.", e);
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
        return Consulta.existe(SQL_EXISTE_NOME, "Erro ao verificar o nome do bloco.",
                condominioId, nome, idIgnorado);
    }

    public boolean possuiUnidades(int blocoId) {
        return Consulta.existe(SQL_POSSUI_UNIDADES, "Erro ao verificar as unidades do bloco.", blocoId);
    }

    private Bloco mapear(ResultSet rs) throws SQLException {
        Bloco bloco = new Bloco();
        bloco.setId(rs.getInt("id"));
        bloco.setCondominioId(rs.getInt("condominio_id"));
        bloco.setNome(rs.getString("nome"));
        return bloco;
    }
}
