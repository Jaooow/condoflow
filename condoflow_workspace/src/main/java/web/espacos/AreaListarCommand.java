package web.espacos;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.AreaComumService;
import web.Command;
import web.Sessao;

/** GET /areas: lista as áreas comuns do condomínio (todos os perfis veem). */
public class AreaListarCommand implements Command {

    private final AreaComumService areaService = new AreaComumService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        request.setAttribute("areas", areaService.listar(usuario.getCondominioId()));
        request.setAttribute("aviso", Sessao.consumirAviso(request));
        request.setAttribute("erro", Sessao.consumirErro(request));
        request.getRequestDispatcher("/WEB-INF/jsp/area/lista.jsp").forward(request, response);
    }
}
