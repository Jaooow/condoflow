package web.auth;

import web.Command;
import web.CookieUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** GET /login: mostra o formulário, preenchendo o e-mail se o usuário pediu para lembrá-lo. */
public class LoginFormCommand implements Command {

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String email = CookieUtil.ler(request, "emailLembrado");
        if (email != null) {
            request.setAttribute("email", email);
            request.setAttribute("lembrar", true);
        }
        request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
    }
}