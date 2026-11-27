package web.espacos;

import java.time.LocalDate;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.RegraNegocioException;
import servico.ReservaService;
import validacao.ReservaValidator;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /reservas/salvar: valida, reserva (transação) e redireciona (PRG). */
public class ReservaSalvarCommand implements Command {

    private final ReservaValidator validator = new ReservaValidator();
    private final ReservaService reservaService = new ReservaService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        int areaId = Parametros.inteiro(request, "areaId");
        int unidadeId = Parametros.inteiro(request, "unidadeId");
        LocalDate data = Parametros.data(request, "data");
        int horaInicio = Parametros.inteiro(request, "horaInicio");
        int horaFim = Parametros.inteiro(request, "horaFim");

        Map<String, String> erros = validator.validar(areaId, unidadeId, data, horaInicio, horaFim);

        if (erros.isEmpty()) {
            try {
                boolean comTaxa = reservaService.reservar(usuario, areaId, unidadeId, data, horaInicio, horaFim);
                Sessao.avisar(request, comTaxa
                        ? "Reserva confirmada. A taxa de uso foi lançada como cobrança da unidade."
                        : "Reserva confirmada.");
                response.sendRedirect(request.getContextPath() + "/reservas");
                return;
            } catch (RegraNegocioException e) {
                erros.put("geral", e.getMessage());
            }
        }

        ReservaFormCommand.carregarListas(request, usuario);
        request.setAttribute("erros", erros);
        request.setAttribute("areaId", areaId);
        request.setAttribute("unidadeId", unidadeId);
        request.setAttribute("data", Parametros.texto(request, "data"));
        request.setAttribute("horaInicio", Parametros.texto(request, "horaInicio"));
        request.setAttribute("horaFim", Parametros.texto(request, "horaFim"));
        request.getRequestDispatcher("/WEB-INF/jsp/reserva/form.jsp").forward(request, response);
    }
}
