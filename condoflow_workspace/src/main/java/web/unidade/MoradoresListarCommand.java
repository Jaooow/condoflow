package web.unidade;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Unidade;
import modelo.Usuario;
import servico.MoradorService;
import web.Command;
import web.Parametros;
import web.Sessao;

/** GET /unidades/moradores?id=: moradores vinculados à unidade e formulário para vincular outro. */
public class MoradoresListarCommand implements Command {

    private final MoradorService moradorService = new MoradorService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);
        int unidadeId = Parametros.inteiro(request, "id");

        Unidade unidade = moradorService.buscarUnidade(unidadeId, usuario.getCondominioId());
        if (unidade == null) {
            Sessao.alertar(request, "Unidade não encontrada.");
            response.sendRedirect(request.getContextPath() + "/unidades");
            return;
        }

        request.setAttribute("unidade", unidade);
        request.setAttribute("vinculos", moradorService.listar(unidadeId, usuario.getCondominioId()));
        request.setAttribute("candidatos", moradorService.candidatos(usuario.getCondominioId()));
        request.setAttribute("aviso", Sessao.consumirAviso(request));
        request.setAttribute("erro", Sessao.consumirErro(request));
        request.getRequestDispatcher("/WEB-INF/jsp/unidade/moradores.jsp").forward(request, response);
    }
}
