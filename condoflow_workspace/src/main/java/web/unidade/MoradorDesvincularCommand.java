package web.unidade;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.MoradorService;
import servico.RegraNegocioException;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /unidades/moradores/desvincular: remove o vínculo e redireciona (PRG). */
public class MoradorDesvincularCommand implements Command {

    private final MoradorService moradorService = new MoradorService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);
        int unidadeId = Parametros.inteiro(request, "unidadeId");
        int usuarioId = Parametros.inteiro(request, "usuarioId");

        try {
            moradorService.desvincular(unidadeId, usuarioId, usuario.getCondominioId());
            Sessao.avisar(request, "Vínculo removido.");
        } catch (RegraNegocioException e) {
            Sessao.alertar(request, e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/unidades/moradores?id=" + unidadeId);
    }
}
