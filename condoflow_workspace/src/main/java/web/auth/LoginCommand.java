package web.auth;

import java.util.Map;
import web.CookieUtil;

import modelo.Usuario;
import servico.UsuarioService;
import validacao.LoginValidator;
import web.Command;
import web.Sessao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class LoginCommand implements Command {
	
	private final LoginValidator validator = new LoginValidator();
    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {

    	String email = request.getParameter("email");
    	String senha = request.getParameter("senha");
        email = (email == null) ? "" : email.trim();

        Map<String, String> erros = validator.validar(email, senha);
        Usuario usuario = null;

        if (erros.isEmpty()) {
            usuario = usuarioService.autenticar(email, senha);
            if (usuario == null) {
                erros.put("geral", "E-mail ou senha inválidos.");
            }
        }

        if (!erros.isEmpty()) {
            // Falhou: mostra a tela de login de novo, com as mensagens (a senha nunca volta ao formulário)
            request.setAttribute("erros", erros);
            request.setAttribute("email", email);
            request.setAttribute("lembrar", "on".equals(request.getParameter("lembrar")));
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
            return;
        }

        // Sucesso: sessão nova (evita fixação de sessão) e sem o hash da senha
        HttpSession antiga = request.getSession(false);
        if (antiga != null) {
            antiga.invalidate();
        }
        usuario.setSenhaHash(null);
        request.getSession(true).setAttribute(Sessao.USUARIO_LOGADO, usuario);

        // Cookie "lembrar e-mail": só o e-mail, nunca a senha (validade de 30 dias)
        if ("on".equals(request.getParameter("lembrar"))) {
            CookieUtil.gravar(request, response, "emailLembrado", email, 60 * 60 * 24 * 30);
        }else {
            CookieUtil.remover(request, response, "emailLembrado");
        }
        // PRG: redireciona para um GET
        response.sendRedirect(request.getContextPath() + "/painel");
    }
}
