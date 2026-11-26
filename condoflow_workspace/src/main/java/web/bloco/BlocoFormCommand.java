package web.bloco;

import modelo.Bloco;
import modelo.Usuario;
import servico.BlocoService;
import web.Command;
import web.Parametros;
import web.Sessao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** GET /blocos/novo e GET /blocos/editar?id=: mostra o formulário. */
public class BlocoFormCommand implements Command {

    private final BlocoService blocoService = new BlocoService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);
        int id = Parametros.inteiro(request, "id");

        Bloco bloco = new Bloco(); // id = 0: bloco novo
        if (id != 0) {
            bloco = blocoService.buscar(id, usuario.getCondominioId());
            if (bloco == null) {
                Sessao.alertar(request, "Bloco não encontrado.");
                response.sendRedirect(request.getContextPath() + "/blocos");
                return;
            }
        }

        request.setAttribute("bloco", bloco);
        request.getRequestDispatcher("/WEB-INF/jsp/bloco/form.jsp").forward(request, response);
    }
}