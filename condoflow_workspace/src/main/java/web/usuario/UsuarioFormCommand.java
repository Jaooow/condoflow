package web.usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Perfil;
import modelo.Usuario;
import servico.UsuarioService;
import web.Command;
import web.Parametros;
import web.Sessao;

/** GET /usuarios/novo e GET /usuarios/editar?id=: mostra o formulário. */
public class UsuarioFormCommand implements Command {

    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario logado = Sessao.usuarioLogado(request);
        int id = Parametros.inteiro(request, "id");

        Usuario usuario = new Usuario(); // id = 0: usuário novo
        usuario.setAtivo(true);
        usuario.setPerfil(Perfil.MORADOR);

        if (id != 0) {
            usuario = usuarioService.buscar(id, logado.getCondominioId());
            if (usuario == null) {
                Sessao.alertar(request, "Usuário não encontrado.");
                response.sendRedirect(request.getContextPath() + "/usuarios");
                return;
            }
        }

        request.setAttribute("usuario", usuario);
        request.setAttribute("perfis", Perfil.doCondominio());
        request.getRequestDispatcher("/WEB-INF/jsp/usuario/form.jsp").forward(request, response);
    }
}