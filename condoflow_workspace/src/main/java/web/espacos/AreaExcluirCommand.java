package web.espacos;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.AreaComumService;
import servico.RegraNegocioException;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /areas/excluir: exclui a área e redireciona (PRG). */
public class AreaExcluirCommand implements Command {

    private final AreaComumService areaService = new AreaComumService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        try {
            areaService.excluir(Parametros.inteiro(request, "id"), usuario.getCondominioId());
            Sessao.avisar(request, "Área comum excluída.");
        } catch (RegraNegocioException e) {
            Sessao.alertar(request, e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/areas");
    }
}
