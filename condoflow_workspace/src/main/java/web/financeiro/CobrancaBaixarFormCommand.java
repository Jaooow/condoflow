package web.financeiro;

import java.time.LocalDate;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Cobranca;
import modelo.Usuario;
import servico.CobrancaService;
import web.Command;
import web.Parametros;
import web.Sessao;

/** GET /cobrancas/baixar?id=: formulário de pagamento (já sugere o valor atualizado com multa e juros). */
public class CobrancaBaixarFormCommand implements Command {

    private final CobrancaService cobrancaService = new CobrancaService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        Cobranca cobranca = cobrancaService.buscar(Parametros.inteiro(request, "id"), usuario.getCondominioId());
        if (cobranca == null || !"ABERTA".equals(cobranca.getStatus())) {
            Sessao.alertar(request, "Cobrança não encontrada ou já encerrada.");
            response.sendRedirect(request.getContextPath() + "/cobrancas");
            return;
        }

        request.setAttribute("cobranca", cobranca);
        request.setAttribute("valorPago", cobranca.getValorAtualizado().toPlainString());
        request.setAttribute("dataPagamento", LocalDate.now().toString());
        request.getRequestDispatcher("/WEB-INF/jsp/cobranca/baixa.jsp").forward(request, response);
    }
}
