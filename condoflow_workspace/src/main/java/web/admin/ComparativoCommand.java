package web.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servico.DashboardService;
import web.Command;

/** GET /admin/comparativo: visão do ADMIN (somente leitura) com todos os condomínios e UFs. */
public class ComparativoCommand implements Command {

    private final DashboardService dashboardService = new DashboardService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String uf = request.getParameter("uf");

        request.setAttribute("comparativo", dashboardService.comparativo(uf));
        request.setAttribute("ufSelecionada", uf == null ? "" : uf.trim().toUpperCase());
        request.getRequestDispatcher("/WEB-INF/jsp/admin/comparativo.jsp").forward(request, response);
    }
}
