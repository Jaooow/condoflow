package web.governanca;

import java.util.Map;

import web.Command;
import web.Rotas;

public class GovernancaRotas implements Rotas {

    @Override
    public void registrar(Map<String, Command> rotas) {
       
        // rotas.put("GET:/reservas", new ReservaListarCommand());
        // Permissoes.exigir("/assembleias", Perfil.SINDICO, Perfil.CONSELHEIRO, Perfil.MORADOR);
    }
}