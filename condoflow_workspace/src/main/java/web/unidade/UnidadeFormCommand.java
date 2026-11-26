package web.unidade;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Unidade;
import modelo.Usuario;
import servico.BlocoService;
import servico.UnidadeService;
import web.Command;
import web.Parametros;
import web.Sessao;

/** GET /unidades/novo e GET /unidades/editar?id=: mostra o formulário. */
public class UnidadeFormCommand implements Command {

    private final UnidadeService unidadeService = new UnidadeService();
    private final BlocoService blocoService = new BlocoService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);
        int id = Parametros.inteiro(request, "id");

        Unidade unidade = new Unidade(); // id = 0: unidade nova
        if (id != 0) {
            unidade = unidadeService.buscar(id, usuario.getCondominioId());
            if (unidade == null) {
                Sessao.alertar(request, "Unidade não encontrada.");
                response.sendRedirect(request.getContextPath() + "/unidades");
                return;
            }
        }

        request.setAttribute("unidade", unidade);
        request.setAttribute("blocos", blocoService.listar(usuario.getCondominioId()));
        request.getRequestDispatcher("/WEB-INF/jsp/unidade/form.jsp").forward(request, response);
    }
}