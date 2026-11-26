package web.usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.UsuarioService;
import web.Command;
import web.Sessao;

/** GET /usuarios: lista os usuários do condomínio do usuário logado. */
public class UsuarioListarCommand implements Command {

    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario logado = Sessao.usuarioLogado(request);

        request.setAttribute("usuarios", usuarioService.listar(logado.getCondominioId()));
        request.setAttribute("aviso", Sessao.consumirAviso(request));
        request.setAttribute("erro", Sessao.consumirErro(request));

        request.getRequestDispatcher("/WEB-INF/jsp/usuario/lista.jsp").forward(request, response);
    }
}