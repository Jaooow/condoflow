package web.financeiro;

import java.util.Map;

import modelo.Perfil;
import web.Command;
import web.Permissoes;
import web.Rotas;

/** Rotas do Módulo 2 (Financeiro). */
public class FinanceiroRotas implements Rotas {

    @Override
    public void registrar(Map<String, Command> rotas) {
        // Cobranças (somente síndico)
        rotas.put("GET:/cobrancas", new CobrancaListarCommand());
        rotas.put("GET:/cobrancas/lote", new CobrancaLoteFormCommand());
        rotas.put("POST:/cobrancas/lote/gerar", new CobrancaLoteGerarCommand());
        rotas.put("GET:/cobrancas/baixar", new CobrancaBaixarFormCommand());
        rotas.put("POST:/cobrancas/baixar", new CobrancaBaixarCommand());
        rotas.put("POST:/cobrancas/cancelar", new CobrancaCancelarCommand());
        Permissoes.exigir("/cobrancas", Perfil.SINDICO);

        // Inadimplência e painel (síndico e conselheiro)
        rotas.put("GET:/inadimplencia", new InadimplenciaListarCommand());
        Permissoes.exigir("/inadimplencia", Perfil.SINDICO, Perfil.CONSELHEIRO);

        rotas.put("GET:/financeiro/dashboard", new DashboardCommand());
        rotas.put("POST:/financeiro/dashboard/atualizar", new DashboardAtualizarCommand());
        rotas.put("GET:/api/dashboard", new DashboardApiCommand());
        Permissoes.exigir("/financeiro", Perfil.SINDICO, Perfil.CONSELHEIRO);
        Permissoes.exigir("/financeiro/dashboard/atualizar", Perfil.SINDICO);
    }
}
