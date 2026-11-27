package web.espacos;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.AreaComumService;
import servico.ReservaService;
import web.Command;
import web.Parametros;
import web.Sessao;

/** GET /reservas/nova: formulário de reserva (aceita areaId e data já escolhidos na disponibilidade). */
public class ReservaFormCommand implements Command {

    private final AreaComumService areaService = new AreaComumService();
    private final ReservaService reservaService = new ReservaService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        carregarListas(request, usuario);
        request.setAttribute("areaId", Parametros.inteiro(request, "areaId"));
        request.setAttribute("data", Parametros.texto(request, "data"));
        request.setAttribute("horaInicio", Parametros.texto(request, "horaInicio"));
        request.setAttribute("horaFim", Parametros.texto(request, "horaFim"));
        request.getRequestDispatcher("/WEB-INF/jsp/reserva/form.jsp").forward(request, response);
    }

    /** Áreas ativas e unidades que o usuário pode escolher. */
    static void carregarListas(HttpServletRequest request, Usuario usuario) {
        request.setAttribute("areas", new AreaComumService().listar(usuario.getCondominioId()).stream()
                .filter(a -> a.isAtiva()).toList());
        request.setAttribute("unidades", new ReservaService().unidadesPermitidas(usuario));
    }
}
