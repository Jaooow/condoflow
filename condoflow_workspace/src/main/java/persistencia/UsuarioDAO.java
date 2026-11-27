package persistencia;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import modelo.Perfil;
import modelo.Usuario;

/**
 * Acesso aos usuários: leitura pelas views vw_usuario (sem o hash da senha) e vw_usuario_login
 * (com o hash, só para o login); escrita pelas procedures sp_usuario_*.
 */
public class UsuarioDAO {

    private static final String CALL_INSERIR = "{call sp_usuario_incluir(?, ?, ?, ?, ?, ?, ?)}";
    // senha nula = mantém a senha atual (a procedure usa NVL)
    private static final String CALL_ATUALIZAR = "{call sp_usuario_atualizar(?, ?, ?, ?, ?, ?, ?)}";
    private static final String CALL_EXCLUIR = "{call sp_usuario_excluir(?, ?)}";

    // Único SELECT que traz o hash da senha: é o do login.
    private static final String SQL_BUSCAR_POR_EMAIL =
            "SELECT id, condominio_id, nome, email, senha_hash, perfil, ativo "
            + "FROM vw_usuario_login WHERE email = ?";

    // Nas consultas abaixo o hash vem sempre NULL.
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, condominio_id, nome, email, NULL AS senha_hash, perfil, ativo "
            + "FROM vw_usuario WHERE id = ? AND condominio_id = ?";
    private static final String SQL_LISTAR =
            "SELECT id, condominio_id, nome, email, NULL AS senha_hash, perfil, ativo "
            + "FROM vw_usuario WHERE condominio_id = ? ORDER BY nome";
    private static final String SQL_EXISTE_EMAIL =
            "SELECT COUNT(*) FROM vw_usuario WHERE email = ? AND id <> ?";
    private static final String SQL_POSSUI_VINCULOS =
            "SELECT COUNT(*) FROM vw_morador_unidade WHERE usuario_id = ?";

    /** Insere o usuário e preenche o id gerado pelo banco. */
    public void inserir(Usuario usuario) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_INSERIR)) {

            cs.setInt(1, usuario.getCondominioId());
            cs.setString(2, usuario.getNome());
            cs.setString(3, usuario.getEmail());
            cs.setString(4, usuario.getSenhaHash());
            cs.setString(5, usuario.getPerfil().name());
            cs.setInt(6, usuario.isAtivo() ? 1 : 0);
            cs.registerOutParameter(7, Types.INTEGER);
            cs.execute();
            usuario.setId(cs.getInt(7));
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao inserir o usuário.", e);
        }
    }

    /** Retorna o usuário com o e-mail informado (com o hash da senha), ou null. */
    public Usuario buscarPorEmail(String email) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_EMAIL)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao buscar o usuário por e-mail.", e);
        }
    }

    /** Atualiza o usuário. Se senhaHash for null, a senha atual é mantida. */
    public void atualizar(Usuario usuario) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_ATUALIZAR)) {

            cs.setInt(1, usuario.getId());
            cs.setInt(2, usuario.getCondominioId());
            cs.setString(3, usuario.getNome());
            cs.setString(4, usuario.getEmail());
            cs.setString(5, usuario.getPerfil().name());
            cs.setInt(6, usuario.isAtivo() ? 1 : 0);
            cs.setString(7, usuario.getSenhaHash()); // null: mantém a senha
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao atualizar o usuário.", e);
        }
    }

    public void excluir(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_EXCLUIR)) {

            cs.setInt(1, id);
            cs.setInt(2, condominioId);
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao excluir o usuário.", e);
        }
    }

    /** Retorna o usuário do condomínio informado (sem o hash da senha), ou null. */
    public Usuario buscarPorId(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_ID)) {

            ps.setInt(1, id);
            ps.setInt(2, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao buscar o usuário.", e);
        }
    }

    public List<Usuario> listarPorCondominio(int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR)) {

            ps.setInt(1, condominioId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Usuario> usuarios = new ArrayList<>();
                while (rs.next()) {
                    usuarios.add(mapear(rs));
                }
                return usuarios;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar os usuários.", e);
        }
    }

    /** Existe outro usuário (id diferente) com este e-mail? */
    public boolean existeEmail(String email, int idIgnorado) {
        return Consulta.existe(SQL_EXISTE_EMAIL, "Erro ao verificar o e-mail.", email, idIgnorado);
    }

    /** O usuário está vinculado a alguma unidade? */
    public boolean possuiVinculos(int usuarioId) {
        return Consulta.existe(SQL_POSSUI_VINCULOS, "Erro ao verificar os vínculos do usuário.", usuarioId);
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setCondominioId(rs.getInt("condominio_id"));
        usuario.setNome(rs.getString("nome"));
        usuario.setEmail(rs.getString("email"));
        usuario.setSenhaHash(rs.getString("senha_hash"));
        usuario.setPerfil(Perfil.valueOf(rs.getString("perfil")));
        usuario.setAtivo(rs.getInt("ativo") != 0);
        return usuario;
    }
}
