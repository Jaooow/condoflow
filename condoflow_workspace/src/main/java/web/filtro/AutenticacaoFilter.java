package web.filtro;

import java.io.IOException;
import java.util.List;

import web.Permissoes;
import web.Sessao;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.Usuario;

@WebFilter("/*")
public class AutenticacaoFilter implements Filter {

    private static final String ROTA_LOGIN = "/login";
    private static final List<String> PREFIXOS_PUBLICOS = List.of("/css/", "/js/", "/img/");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String caminho = request.getServletPath();

        if (ehPublico(caminho)) {
            chain.doFilter(req, res);
            return;
        }

        Usuario usuario = usuarioLogado(request);
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + ROTA_LOGIN);
            return;
        }

        if (!Permissoes.permitido(caminho, usuario.getPerfil())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Páginas protegidas não ficam guardadas no cache do navegador
        // (assim, "Voltar" depois do logout não mostra a página).
        response.setHeader("Cache-Control", "no-store");
        chain.doFilter(req, res);
    }

    private boolean ehPublico(String caminho) {
        if (caminho.equals(ROTA_LOGIN)) {
            return true;
        }
        return PREFIXOS_PUBLICOS.stream().anyMatch(caminho::startsWith);
    }

    private Usuario usuarioLogado(HttpServletRequest request) {
        HttpSession sessao = request.getSession(false); // não cria sessão nova
        return sessao == null ? null : (Usuario) sessao.getAttribute(Sessao.USUARIO_LOGADO);
    }
}