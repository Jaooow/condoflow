package web.usuario;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Perfil;
import modelo.Usuario;
import servico.RegraNegocioException;
import servico.UsuarioService;
import validacao.UsuarioValidator;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /usuarios/salvar: valida, grava e redireciona (PRG). */
public class UsuarioSalvarCommand implements Command {

    private final UsuarioValidator validator = new UsuarioValidator();
    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario logado = Sessao.usuarioLogado(request);

        String nome = textoOuVazio(request.getParameter("nome"));
        String email = textoOuVazio(request.getParameter("email"));
        String perfilTexto = request.getParameter("perfil");
        String senha = request.getParameter("senha") == null ? "" : request.getParameter("senha");

        Usuario usuario = new Usuario();
        usuario.setId(Parametros.inteiro(request, "id"));
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setPerfil(converterPerfil(perfilTexto));
        usuario.setAtivo("on".equals(request.getParameter("ativo")));

        Map<String, String> erros = validator.validar(nome, email, perfilTexto, senha, usuario.getId() == 0);

        if (erros.isEmpty()) {
            try {
                usuarioService.salvar(usuario, senha, logado);

                // Se o usuário editou a si mesmo, atualiza o nome mostrado no painel
                if (usuario.getId() == logado.getId()) {
                    Usuario atualizado = usuarioService.buscar(logado.getId(), logado.getCondominioId());
                    request.getSession().setAttribute(Sessao.USUARIO_LOGADO, atualizado);
                }

                Sessao.avisar(request, "Usuário salvo com sucesso.");
                response.sendRedirect(request.getContextPath() + "/usuarios"); // PRG
                return;
            } catch (RegraNegocioException e) {
                erros.put("geral", e.getMessage());
            }
        }

        // Falhou: mostra o formulário de novo, com as mensagens (a senha nunca volta)
        request.setAttribute("erros", erros);
        request.setAttribute("usuario", usuario);
        request.setAttribute("perfis", Perfil.doCondominio());
        request.getRequestDispatcher("/WEB-INF/jsp/usuario/form.jsp").forward(request, response);
    }

    private String textoOuVazio(String texto) {
        return texto == null ? "" : texto.trim();
    }

    private Perfil converterPerfil(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            return Perfil.valueOf(texto);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}