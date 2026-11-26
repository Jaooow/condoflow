package web.nucleo;

import java.util.Map;

import modelo.Perfil;
import web.Command;
import web.Forward;
import web.Permissoes;
import web.Rotas;
import web.auth.LoginCommand;
import web.auth.LoginFormCommand;
import web.auth.LogoutCommand;
import web.bloco.BlocoExcluirCommand;
import web.bloco.BlocoFormCommand;
import web.bloco.BlocoListarCommand;
import web.bloco.BlocoSalvarCommand;

/** Rotas do Módulo 1 (Núcleo). */
public class NucleoRotas implements Rotas {

    @Override
    public void registrar(Map<String, Command> rotas) {
        // Acesso
        rotas.put("GET:/login", new LoginFormCommand());
        rotas.put("POST:/login", new LoginCommand());
        rotas.put("POST:/logout", new LogoutCommand());
        rotas.put("GET:/painel", new Forward("/WEB-INF/jsp/painel.jsp"));

        // Blocos (somente síndico)
        rotas.put("GET:/blocos", new BlocoListarCommand());
        rotas.put("GET:/blocos/novo", new BlocoFormCommand());
        rotas.put("GET:/blocos/editar", new BlocoFormCommand());
        rotas.put("POST:/blocos/salvar", new BlocoSalvarCommand());
        rotas.put("POST:/blocos/excluir", new BlocoExcluirCommand());
        //teste
        Permissoes.exigir("/blocos", Perfil.SINDICO);
    }
}