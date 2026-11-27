package web.financeiro;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.CobrancaService;
import servico.RegraNegocioException;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /cobrancas/cancelar: cancela a cobrança em aberto e redireciona (PRG). */
public class CobrancaCancelarCommand implements Command {

    private final CobrancaService cobrancaService = new CobrancaService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        try {
            cobrancaService.cancelar(Parametros.inteiro(request, "id"), usuario.getCondominioId());
            Sessao.avisar(request, "Cobrança cancelada.");
        } catch (RegraNegocioException e) {
            Sessao.alertar(request, e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/cobrancas");
    }
}
