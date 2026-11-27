package web.espacos;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.AreaComum;
import modelo.Reserva;
import modelo.Usuario;
import servico.AreaComumService;
import servico.ReservaService;
import web.Parametros;
import web.Sessao;

/**
 * PAGE CONTROLLER: este servlet cuida de UMA página só ("disponibilidade de horários de uma área
 * em um dia"): lê os parâmetros, consulta o serviço e escolhe a JSP. Diferente do Front Controller,
 * que atende todas as demais rotas por meio de Commands.
 * GET /reservas/disponibilidade?areaId=1&data=2026-12-05
 */
@WebServlet("/reservas/disponibilidade")
public class DisponibilidadeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** Uma hora da agenda do dia: livre ou ocupada (e por quem). */
    public static class Faixa {
        private final int hora;
        private final boolean ocupada;
        private final String detalhe;

        Faixa(int hora, boolean ocupada, String detalhe) {
            this.hora = hora;
            this.ocupada = ocupada;
            this.detalhe = detalhe;
        }

        public int getHora() { return hora; }
        public boolean isOcupada() { return ocupada; }
        public String getDetalhe() { return detalhe; }
    }

    private final AreaComumService areaService = new AreaComumService();
    private final ReservaService reservaService = new ReservaService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario usuario = Sessao.usuarioLogado(request);
        int condominioId = usuario.getCondominioId();

        List<AreaComum> areas = areaService.listar(condominioId).stream().filter(a -> a.isAtiva()).toList();
        int areaId = Parametros.inteiro(request, "areaId");
        LocalDate data = Parametros.data(request, "data");
        if (data == null || data.isBefore(LocalDate.now())) {
            data = LocalDate.now();
        }

        AreaComum area = areaId == 0
                ? (areas.isEmpty() ? null : areas.get(0))
                : areaService.buscar(areaId, condominioId);

        List<Faixa> faixas = new ArrayList<>();
        if (area != null) {
            List<Reserva> ocupadas = reservaService.ocupadas(area.getId(), condominioId, data);
            for (int hora = area.getHoraAbertura(); hora < area.getHoraFechamento(); hora++) {
                Reserva dona = null;
                for (Reserva r : ocupadas) {
                    if (hora >= r.getHoraInicio() && hora < r.getHoraFim()) {
                        dona = r;
                    }
                }
                faixas.add(new Faixa(hora, dona != null,
                        dona == null ? "" : "Unidade " + dona.getBlocoNome() + " " + dona.getUnidadeNumero()));
            }
        }

        request.setAttribute("areas", areas);
        request.setAttribute("area", area);
        request.setAttribute("data", data.toString());
        request.setAttribute("faixas", faixas);
        request.getRequestDispatcher("/WEB-INF/jsp/reserva/disponibilidade.jsp").forward(request, response);
    }
}
