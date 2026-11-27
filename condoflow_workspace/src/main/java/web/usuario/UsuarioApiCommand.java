package web.usuario;

import java.util.List;

import dto.UsuarioDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servico.UsuarioService;
import web.Command;
import web.Sessao;

/**
 * GET /api/usuarios: devolve os usuários do condomínio em JSON. A saída passa
 * pelo UsuarioDTO, que é o "filtro de saída": só os campos permitidos saem.
 */
public class UsuarioApiCommand implements Command {

    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario logado = Sessao.usuarioLogado(request);

        List<Usuario> usuarios = usuarioService.listar(logado.getCondominioId());

        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < usuarios.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            json.append(UsuarioDTO.de(usuarios.get(i)).toJson());
        }
        json.append(']');

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(json.toString());
    }
}