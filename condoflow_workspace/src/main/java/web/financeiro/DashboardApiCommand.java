package web.financeiro;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.DashboardService;
import web.Command;
import web.Sessao;

/** GET /api/dashboard: os mesmos dados do painel em JSON (saída pelo DashboardDTO). */
public class DashboardApiCommand implements Command {

    private final DashboardService dashboardService = new DashboardService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(dashboardService.montar(usuario.getCondominioId()).toJson());
    }
}
