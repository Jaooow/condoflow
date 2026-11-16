package servico;

import modelo.Usuario;
import persistencia.UsuarioDAO;

/** Regras de negócio relacionadas a usuários. */
public class UsuarioService {
	
	private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /**
     * Retorna o usuário se o e-mail existe, o usuário está ativo e a senha confere.
     * Caso contrário, retorna null (sem dizer qual das condições falhou).
     */
   public Usuario autenticar(String email, String senha) {
	  
	   Usuario usuario = usuarioDAO.buscarPorEmail(email);
	  
	   if (usuario == null || !usuario.isAtivo()) {
	        return null;
	   }
	 
	   return SenhaUtil.conferir(senha, usuario.getSenhaHash()) ? usuario : null;
	}

}
