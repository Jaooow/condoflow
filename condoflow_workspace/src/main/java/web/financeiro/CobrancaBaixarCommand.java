package web.financeiro;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Cobranca;
import modelo.Usuario;
import servico.CobrancaService;
import servico.RegraNegocioException;
import validacao.BaixaValidator;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /cobrancas/baixar: valida, registra o pagamento e redireciona (PRG). */
public class CobrancaBaixarCommand implements Command {

    private final BaixaValidator validator = new BaixaValidator();
    private final CobrancaService cobrancaService = new CobrancaService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);
        int id = Parametros.inteiro(request, "id");

        BigDecimal valorPago = Parametros.decimal(request, "valorPago");
        LocalDate data = Parametros.data(request, "dataPagamento");

        Map<String, String> erros = validator.validar(valorPago, data);

        if (erros.isEmpty()) {
            try {
                cobrancaService.baixar(id, usuario.getCondominioId(), valorPago, data);
                Sessao.avisar(request, "Pagamento registrado.");
                response.sendRedirect(request.getContextPath() + "/cobrancas");
                return;
            } catch (RegraNegocioException e) {
                erros.put("geral", e.getMessage());
            }
        }

        Cobranca cobranca = cobrancaService.buscar(id, usuario.getCondominioId());
        if (cobranca == null) {
            Sessao.alertar(request, "Cobrança não encontrada.");
            response.sendRedirect(request.getContextPath() + "/cobrancas");
            return;
        }
        request.setAttribute("cobranca", cobranca);
        request.setAttribute("erros", erros);
        request.setAttribute("valorPago", Parametros.texto(request, "valorPago"));
        request.setAttribute("dataPagamento", Parametros.texto(request, "dataPagamento"));
        request.getRequestDispatcher("/WEB-INF/jsp/cobranca/baixa.jsp").forward(request, response);
    }
}
