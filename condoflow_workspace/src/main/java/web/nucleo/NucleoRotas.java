package web.nucleo;

import java.util.Map;

import web.Command;
import web.Forward;
import web.Rotas;
import web.auth.LoginCommand;
import web.auth.LoginFormCommand;
import web.auth.LogoutCommand;

public class NucleoRotas implements Rotas {

    @Override
    public void registrar(Map<String, Command> rotas) {
        rotas.put("GET:/login", new LoginFormCommand());
        rotas.put("POST:/login", new LoginCommand());
        rotas.put("POST:/logout", new LogoutCommand());
        rotas.put("GET:/painel", new Forward("/WEB-INF/jsp/painel.jsp"));
    }
}