package web.bloco;

import modelo.Usuario;
import servico.BlocoService;
import web.Command;
import web.Sessao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** GET /blocos: lista os blocos do condomínio do usuário logado. */
public class BlocoListarCommand implements Command {

    private final BlocoService blocoService = new BlocoService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        request.setAttribute("blocos", blocoService.listar(usuario.getCondominioId()));
        request.setAttribute("aviso", Sessao.consumirAviso(request));
        request.setAttribute("erro", Sessao.consumirErro(request));

        request.getRequestDispatcher("/WEB-INF/jsp/bloco/lista.jsp").forward(request, response);
    }
}