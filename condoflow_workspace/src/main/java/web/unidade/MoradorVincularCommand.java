package web.unidade;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.MoradorService;
import servico.RegraNegocioException;
import validacao.VinculoValidator;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /unidades/moradores/vincular: vincula um morador à unidade e redireciona (PRG). */
public class MoradorVincularCommand implements Command {

    private final VinculoValidator validator = new VinculoValidator();
    private final MoradorService moradorService = new MoradorService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);
        int unidadeId = Parametros.inteiro(request, "unidadeId");
        int usuarioId = Parametros.inteiro(request, "usuarioId");
        String tipo = Parametros.texto(request, "tipo");

        Map<String, String> erros = validator.validar(usuarioId, tipo);
        if (erros.isEmpty()) {
            try {
                moradorService.vincular(unidadeId, usuarioId, tipo, usuario.getCondominioId());
                Sessao.avisar(request, "Morador vinculado à unidade.");
            } catch (RegraNegocioException e) {
                Sessao.alertar(request, e.getMessage());
            }
        } else {
            Sessao.alertar(request, String.join(" ", erros.values()));
        }

        response.sendRedirect(request.getContextPath() + "/unidades/moradores?id=" + unidadeId);
    }
}
