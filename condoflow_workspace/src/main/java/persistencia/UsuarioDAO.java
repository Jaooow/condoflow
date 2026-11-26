package persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import modelo.Perfil;
import modelo.Usuario;

public class UsuarioDAO {

    private static final String SQL_INSERIR =
            "INSERT INTO usuario (condominio_id, nome, email, senha_hash, perfil, ativo) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    // Único SELECT que traz o hash da senha: é o do login.
    private static final String SQL_BUSCAR_POR_EMAIL =
            "SELECT id, condominio_id, nome, email, senha_hash, perfil, ativo "
            + "FROM usuario WHERE email = ?";

    // senha_hash = COALESCE(?, senha_hash): se o parâmetro for NULL, mantém a senha atual.
    private static final String SQL_ATUALIZAR =
            "UPDATE usuario SET nome = ?, email = ?, perfil = ?, ativo = ?, "
            + "senha_hash = COALESCE(?, senha_hash) WHERE id = ? AND condominio_id = ?";

    private static final String SQL_EXCLUIR =
            "DELETE FROM usuario WHERE id = ? AND condominio_id = ?";

    // Nas consultas abaixo o hash vem sempre NULL.
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, condominio_id, nome, email, NULL AS senha_hash, perfil, ativo "
            + "FROM usuario WHERE id = ? AND condominio_id = ?";

    private static final String SQL_LISTAR =
            "SELECT id, condominio_id, nome, email, NULL AS senha_hash, perfil, ativo "
            + "FROM usuario WHERE condominio_id = ? ORDER BY nome";

    private static final String SQL_EXISTE_EMAIL =
            "SELECT COUNT(*) FROM usuario WHERE email = ? AND id <> ?";

    private static final String SQL_POSSUI_VINCULOS =
            "SELECT COUNT(*) FROM unidade_morador WHERE usuario_id = ?";

    /** Insere o usuário e preenche o id gerado pelo banco. */
    public void inserir(Usuario usuario) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, usuario.getCondominioId());
            ps.setString(2, usuario.getNome());
            ps.setString(3, usuario.getEmail());
            ps.setString(4, usuario.getSenhaHash());
            ps.setString(5, usuario.getPerfil().name());
            ps.setBoolean(6, usuario.isAtivo());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    usuario.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao inserir o usuário.", e);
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
             PreparedStatement ps = con.prepareStatement(SQL_ATUALIZAR)) {

            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getPerfil().name());
            ps.setBoolean(4, usuario.isAtivo());
            ps.setString(5, usuario.getSenhaHash());
            ps.setInt(6, usuario.getId());
            ps.setInt(7, usuario.getCondominioId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao atualizar o usuário.", e);
        }
    }

    public void excluir(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXCLUIR)) {

            ps.setInt(1, id);
            ps.setInt(2, condominioId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao excluir o usuário.", e);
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
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE_EMAIL)) {

            ps.setString(1, email);
            ps.setInt(2, idIgnorado);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao verificar o e-mail.", e);
        }
    }

    /** O usuário está vinculado a alguma unidade? */
    public boolean possuiVinculos(int usuarioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_POSSUI_VINCULOS)) {

            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao verificar os vínculos do usuário.", e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setCondominioId(rs.getInt("condominio_id"));
        usuario.setNome(rs.getString("nome"));
        usuario.setEmail(rs.getString("email"));
        usuario.setSenhaHash(rs.getString("senha_hash"));
        usuario.setPerfil(Perfil.valueOf(rs.getString("perfil")));
        usuario.setAtivo(rs.getBoolean("ativo"));
        return usuario;
    }
}