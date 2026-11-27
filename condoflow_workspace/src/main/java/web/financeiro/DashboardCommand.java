package web.financeiro;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.DashboardService;
import web.Command;
import web.Sessao;

/** GET /financeiro/dashboard: painel com os números do condomínio e o comparativo por UF/região (IBGE). */
public class DashboardCommand implements Command {

    private final DashboardService dashboardService = new DashboardService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        request.setAttribute("painel", dashboardService.montar(usuario.getCondominioId()));
        request.setAttribute("aviso", Sessao.consumirAviso(request));
        request.setAttribute("erro", Sessao.consumirErro(request));
        request.getRequestDispatcher("/WEB-INF/jsp/financeiro/dashboard.jsp").forward(request, response);
    }
}
