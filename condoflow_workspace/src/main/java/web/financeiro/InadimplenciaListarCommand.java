package web.financeiro;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.CobrancaService;
import web.Command;
import web.Sessao;

/** GET /inadimplencia: unidades com cobranças vencidas (valores já com multa e juros). */
public class InadimplenciaListarCommand implements Command {

    private final CobrancaService cobrancaService = new CobrancaService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        request.setAttribute("inadimplentes", cobrancaService.inadimplentes(usuario.getCondominioId()));
        request.getRequestDispatcher("/WEB-INF/jsp/inadimplencia/lista.jsp").forward(request, response);
    }
}
