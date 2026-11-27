package web.financeiro;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servico.DashboardService;
import web.Command;
import web.Sessao;

/** POST /financeiro/dashboard/atualizar: atualiza a view materializada do comparativo e redireciona (PRG). */
public class DashboardAtualizarCommand implements Command {

    private final DashboardService dashboardService = new DashboardService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        dashboardService.atualizarComparativo();
        Sessao.avisar(request, "Comparativo por UF atualizado.");
        response.sendRedirect(request.getContextPath() + "/financeiro/dashboard");
    }
}
