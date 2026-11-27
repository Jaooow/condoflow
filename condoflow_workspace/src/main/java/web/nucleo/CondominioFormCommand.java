package web.nucleo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Condominio;
import modelo.Usuario;
import servico.CondominioService;
import servico.IbgeService;
import web.Command;
import web.Sessao;

/** GET /condominio: formulário com os dados do condomínio (região, UF e município do IBGE). */
public class CondominioFormCommand implements Command {

    private final CondominioService condominioService = new CondominioService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        Condominio condominio = condominioService.buscar(usuario.getCondominioId());
        if (condominio == null) {
            Sessao.alertar(request, "Condomínio não encontrado.");
            response.sendRedirect(request.getContextPath() + "/painel");
            return;
        }

        request.setAttribute("condominio", condominio);
        preencherListas(request, condominio.getRegiaoId(), condominio.getUfId());
        request.setAttribute("aviso", Sessao.consumirAviso(request));
        request.getRequestDispatcher("/WEB-INF/jsp/condominio/form.jsp").forward(request, response);
    }

    /** Carrega as listas dos três selects (região, UF da região e município da UF). */
    static void preencherListas(HttpServletRequest request, int regiaoId, int ufId) {
        IbgeService ibge = new IbgeService();
        request.setAttribute("regioes", ibge.regioes());
        request.setAttribute("ufs", regiaoId == 0 ? java.util.List.of() : ibge.ufs(regiaoId));
        request.setAttribute("municipios", ufId == 0 ? java.util.List.of() : ibge.municipios(ufId));
    }
}
