package web.espacos;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.RegraNegocioException;
import servico.ReservaService;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /reservas/cancelar: cancela a reserva e redireciona (PRG). */
public class ReservaCancelarCommand implements Command {

    private final ReservaService reservaService = new ReservaService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        try {
            reservaService.cancelar(usuario, Parametros.inteiro(request, "id"));
            Sessao.avisar(request, "Reserva cancelada.");
        } catch (RegraNegocioException e) {
            Sessao.alertar(request, e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/reservas");
    }
}
