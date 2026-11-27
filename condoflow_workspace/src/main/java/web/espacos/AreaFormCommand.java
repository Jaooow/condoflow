package web.espacos;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.AreaComum;
import modelo.Usuario;
import servico.AreaComumService;
import web.Command;
import web.Parametros;
import web.Sessao;

/** GET /areas/nova e GET /areas/editar?id=: mostra o formulário. */
public class AreaFormCommand implements Command {

    private final AreaComumService areaService = new AreaComumService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);
        int id = Parametros.inteiro(request, "id");

        AreaComum area = new AreaComum(); // id = 0: área nova
        if (id != 0) {
            area = areaService.buscar(id, usuario.getCondominioId());
            if (area == null) {
                Sessao.alertar(request, "Área comum não encontrada.");
                response.sendRedirect(request.getContextPath() + "/areas");
                return;
            }
        }

        request.setAttribute("area", area);
        request.getRequestDispatcher("/WEB-INF/jsp/area/form.jsp").forward(request, response);
    }
}
