package web.financeiro;

import java.time.LocalDate;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.CobrancaService;
import web.Command;
import web.Parametros;
import web.Sessao;

/** GET /cobrancas: lista as cobranças do condomínio, com filtro por situação e mês. */
public class CobrancaListarCommand implements Command {

    private final CobrancaService cobrancaService = new CobrancaService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        String situacao = Parametros.texto(request, "situacao");
        LocalDate competencia = Parametros.mes(request, "competencia");

        request.setAttribute("cobrancas", cobrancaService.listar(usuario.getCondominioId(), situacao, competencia));
        request.setAttribute("situacao", situacao);
        request.setAttribute("competencia", Parametros.texto(request, "competencia"));
        request.setAttribute("aviso", Sessao.consumirAviso(request));
        request.setAttribute("erro", Sessao.consumirErro(request));
        request.getRequestDispatcher("/WEB-INF/jsp/cobranca/lista.jsp").forward(request, response);
    }
}
