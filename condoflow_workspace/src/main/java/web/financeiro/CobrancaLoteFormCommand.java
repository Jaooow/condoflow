package web.financeiro;

import java.time.LocalDate;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import web.Command;

/** GET /cobrancas/lote: formulário para gerar a cobrança do mês para todas as unidades. */
public class CobrancaLoteFormCommand implements Command {

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        LocalDate proximoMes = LocalDate.now().withDayOfMonth(1).plusMonths(1);

        request.setAttribute("competencia", proximoMes.toString().substring(0, 7)); // aaaa-mm
        request.setAttribute("vencimento", proximoMes.plusDays(9).toString());      // dia 10
        request.setAttribute("descricao", "Taxa condominial");
        request.getRequestDispatcher("/WEB-INF/jsp/cobranca/lote.jsp").forward(request, response);
    }
}
