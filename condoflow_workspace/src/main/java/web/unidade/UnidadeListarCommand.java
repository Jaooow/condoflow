package web.unidade;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.UnidadeService;
import web.Command;
import web.Sessao;

/** GET /unidades: lista as unidades do condomínio do usuário logado. */
public class UnidadeListarCommand implements Command {

    private final UnidadeService unidadeService = new UnidadeService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        request.setAttribute("unidades", unidadeService.listar(usuario.getCondominioId()));
        request.setAttribute("aviso", Sessao.consumirAviso(request));
        request.setAttribute("erro", Sessao.consumirErro(request));

        request.getRequestDispatcher("/WEB-INF/jsp/unidade/lista.jsp").forward(request, response);
    }
}