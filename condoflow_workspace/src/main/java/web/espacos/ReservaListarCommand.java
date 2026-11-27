package web.espacos;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.ReservaService;
import web.Command;
import web.Sessao;

/** GET /reservas: reservas futuras (o morador vê só as da sua unidade). */
public class ReservaListarCommand implements Command {

    private final ReservaService reservaService = new ReservaService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        request.setAttribute("reservas", reservaService.listar(usuario));
        request.setAttribute("aviso", Sessao.consumirAviso(request));
        request.setAttribute("erro", Sessao.consumirErro(request));
        request.getRequestDispatcher("/WEB-INF/jsp/reserva/lista.jsp").forward(request, response);
    }
}
