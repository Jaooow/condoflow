package web.financeiro;

import java.util.Map;

import web.Command;
import web.Rotas;

public class FinanceiroRotas implements Rotas {

    @Override
    public void registrar(Map<String, Command> rotas) {
        
        // rotas.put("GET:/financeiro/lancamentos", new LancamentoListarCommand());
        // Permissoes.exigir("/financeiro", Perfil.SINDICO, Perfil.CONSELHEIRO);
    }
}