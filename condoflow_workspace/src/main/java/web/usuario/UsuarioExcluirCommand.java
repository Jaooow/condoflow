package web.usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.RegraNegocioException;
import servico.UsuarioService;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /usuarios/excluir: exclui o usuário e redireciona (PRG). */
public class UsuarioExcluirCommand implements Command {

    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario logado = Sessao.usuarioLogado(request);
        int id = Parametros.inteiro(request, "id");

        try {
            usuarioService.excluir(id, logado);
            Sessao.avisar(request, "Usuário excluído.");
        } catch (RegraNegocioException e) {
            Sessao.alertar(request, e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/usuarios");
    }
}