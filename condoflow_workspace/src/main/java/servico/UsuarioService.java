package servico;

import java.util.List;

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

    public List<Usuario> listar(int condominioId) {
        return usuarioDAO.listarPorCondominio(condominioId);
    }

    /** Retorna o usuário (sem o hash da senha), ou null se não existir neste condomínio. */
    public Usuario buscar(int id, int condominioId) {
        return usuarioDAO.buscarPorId(id, condominioId);
    }

    /**
     * Insere (id = 0) ou atualiza o usuário no condomínio de quem está logado.
     * Senha em branco na edição mantém a senha atual.
     */
    public void salvar(Usuario usuario, String senha, Usuario logado) {
        usuario.setCondominioId(logado.getCondominioId());
        boolean novo = usuario.getId() == 0;

        if (!novo) {
            Usuario atual = usuarioDAO.buscarPorId(usuario.getId(), logado.getCondominioId());
            if (atual == null) {
                throw new RegraNegocioException("Usuário não encontrado.");
            }
            if (atual.getId() == logado.getId()
                    && (atual.getPerfil() != usuario.getPerfil() || !usuario.isAtivo())) {
                throw new RegraNegocioException(
                        "Você não pode alterar o seu próprio perfil nem desativar a sua conta.");
            }
        }

        if (usuarioDAO.existeEmail(usuario.getEmail(), usuario.getId())) {
            throw new RegraNegocioException("Já existe um usuário com este e-mail.");
        }

        if (senha != null && !senha.isEmpty()) {
            usuario.setSenhaHash(SenhaUtil.gerarHash(senha));
        } else if (novo) {
            throw new RegraNegocioException("Informe a senha.");
        } else {
            usuario.setSenhaHash(null); // mantém a senha atual
        }

        if (novo) {
            usuarioDAO.inserir(usuario);
        } else {
            usuarioDAO.atualizar(usuario);
        }
    }

    public void excluir(int id, Usuario logado) {
        if (usuarioDAO.buscarPorId(id, logado.getCondominioId()) == null) {
            throw new RegraNegocioException("Usuário não encontrado.");
        }
        if (id == logado.getId()) {
            throw new RegraNegocioException("Você não pode excluir o seu próprio usuário.");
        }
        if (usuarioDAO.possuiVinculos(id)) {
            throw new RegraNegocioException(
                    "Não é possível excluir: o usuário está vinculado a uma unidade. Desative-o.");
        }
        usuarioDAO.excluir(id, logado.getCondominioId());
    }
}