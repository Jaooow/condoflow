package web.financeiro;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.CobrancaService;
import servico.RegraNegocioException;
import util.Formato;
import validacao.CobrancaLoteValidator;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /cobrancas/lote/gerar: valida, gera as cobranças (transação) e redireciona (PRG). */
public class CobrancaLoteGerarCommand implements Command {

    private final CobrancaLoteValidator validator = new CobrancaLoteValidator();
    private final CobrancaService cobrancaService = new CobrancaService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        LocalDate competencia = Parametros.mes(request, "competencia");
        BigDecimal valor = Parametros.decimal(request, "valor");
        LocalDate vencimento = Parametros.data(request, "vencimento");
        String descricao = Parametros.texto(request, "descricao");

        Map<String, String> erros = validator.validar(competencia, valor, vencimento, descricao);

        if (erros.isEmpty()) {
            try {
                int qtde = cobrancaService.gerarLote(usuario.getCondominioId(), competencia, valor,
                        vencimento, descricao);
                Sessao.avisar(request, qtde + " cobranças geradas para " + Formato.mes(competencia) + ".");
                response.sendRedirect(request.getContextPath() + "/cobrancas");
                return;
            } catch (RegraNegocioException e) {
                erros.put("geral", e.getMessage());
            }
        }

        request.setAttribute("erros", erros);
        request.setAttribute("competencia", Parametros.texto(request, "competencia"));
        request.setAttribute("valor", Parametros.texto(request, "valor"));
        request.setAttribute("vencimento", Parametros.texto(request, "vencimento"));
        request.setAttribute("descricao", descricao);
        request.getRequestDispatcher("/WEB-INF/jsp/cobranca/lote.jsp").forward(request, response);
    }
}
