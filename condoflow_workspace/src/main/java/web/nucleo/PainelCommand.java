package web.nucleo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Perfil;
import modelo.Usuario;
import web.Command;
import web.Sessao;
import web.listener.UsuariosOnline;

/** GET /painel: página inicial, com a quantidade de usuários online. */
public class PainelCommand implements Command {

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        request.setAttribute("totalOnline", UsuariosOnline.total());
        if (usuario.getPerfil() == Perfil.SINDICO) {
            request.setAttribute("nomesOnline", UsuariosOnline.nomes()); // só o síndico vê quem são
        }
        request.getRequestDispatcher("/WEB-INF/jsp/painel.jsp").forward(request, response);
    }
}