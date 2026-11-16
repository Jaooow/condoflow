package persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import modelo.Perfil;
import modelo.Usuario;


public class UsuarioDAO {
	
	private static final String SQL_INSERIR =
            "INSERT INTO usuario (condominio_id, nome, email, senha_hash, perfil, ativo) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_BUSCAR_POR_EMAIL =
            "SELECT id, condominio_id, nome, email, senha_hash, perfil, ativo "
            + "FROM usuario WHERE email = ?";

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

    /** Retorna o usuário com o e-mail informado, ou null se não existir. */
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
