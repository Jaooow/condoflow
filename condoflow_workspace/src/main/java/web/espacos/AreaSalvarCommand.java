package web.espacos;

import java.math.BigDecimal;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.AreaComum;
import modelo.Usuario;
import servico.AreaComumService;
import servico.RegraNegocioException;
import validacao.AreaComumValidator;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /areas/salvar: valida, grava e redireciona (PRG). */
public class AreaSalvarCommand implements Command {

    private final AreaComumValidator validator = new AreaComumValidator();
    private final AreaComumService areaService = new AreaComumService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        String nome = Parametros.texto(request, "nome");
        int capacidade = Parametros.inteiro(request, "capacidade");
        BigDecimal taxa = Parametros.decimal(request, "taxaUso");
        int abertura = Parametros.inteiro(request, "horaAbertura");
        int fechamento = Parametros.inteiro(request, "horaFechamento");

        AreaComum area = new AreaComum();
        area.setId(Parametros.inteiro(request, "id"));
        area.setCondominioId(usuario.getCondominioId()); // sempre da sessão
        area.setNome(nome);
        area.setCapacidade(capacidade);
        area.setTaxaUso(taxa == null ? BigDecimal.ZERO : taxa);
        area.setHoraAbertura(abertura);
        area.setHoraFechamento(fechamento);
        area.setAtiva("on".equals(request.getParameter("ativa")));

        Map<String, String> erros = validator.validar(nome, capacidade, taxa, abertura, fechamento);

        if (erros.isEmpty()) {
            try {
                areaService.salvar(area);
                Sessao.avisar(request, "Área comum salva com sucesso.");
                response.sendRedirect(request.getContextPath() + "/areas");
                return;
            } catch (RegraNegocioException e) {
                erros.put("geral", e.getMessage());
            }
        }

        request.setAttribute("erros", erros);
        request.setAttribute("area", area);
        request.getRequestDispatcher("/WEB-INF/jsp/area/form.jsp").forward(request, response);
    }
}
