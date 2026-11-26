package web.unidade;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.RegraNegocioException;
import servico.UnidadeService;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /unidades/excluir: exclui a unidade e redireciona (PRG). */
public class UnidadeExcluirCommand implements Command {

    private final UnidadeService unidadeService = new UnidadeService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);
        int id = Parametros.inteiro(request, "id");

        try {
            unidadeService.excluir(id, usuario.getCondominioId());
            Sessao.avisar(request, "Unidade excluída.");
        } catch (RegraNegocioException e) {
            Sessao.alertar(request, e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/unidades");
    }
}