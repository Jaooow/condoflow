package web.bloco;

import modelo.Usuario;
import servico.BlocoService;
import servico.RegraNegocioException;
import web.Command;
import web.Parametros;
import web.Sessao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** POST /blocos/excluir: exclui o bloco e redireciona (PRG). */
public class BlocoExcluirCommand implements Command {

    private final BlocoService blocoService = new BlocoService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);
        int id = Parametros.inteiro(request, "id");

        try {
            blocoService.excluir(id, usuario.getCondominioId());
            Sessao.avisar(request, "Bloco excluído.");
        } catch (RegraNegocioException e) {
            Sessao.alertar(request, e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/blocos");
    }
}