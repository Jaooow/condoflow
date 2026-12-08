package web.espacos;

import java.util.Map;

import modelo.Perfil;
import web.Command;
import web.Permissoes;
import web.Rotas;

/**
 * Rotas do Módulo 3 (Espaços): áreas comuns e reservas.
 * A página de disponibilidade é atendida por um Page Controller (DisponibilidadeServlet).
 */
public class EspacosRotas implements Rotas {

    @Override
    public void registrar(Map<String, Command> rotas) {
        // Áreas comuns: todos veem; só o síndico cadastra
        rotas.put("GET:/areas", new AreaListarCommand());
        rotas.put("GET:/areas/nova", new AreaFormCommand());
        rotas.put("GET:/areas/editar", new AreaFormCommand());
        rotas.put("POST:/areas/salvar", new AreaSalvarCommand());
        rotas.put("POST:/areas/excluir", new AreaExcluirCommand());
        Permissoes.exigir("/areas", Perfil.SINDICO, Perfil.CONSELHEIRO, Perfil.PORTEIRO, Perfil.MORADOR); // ADMIN não
        Permissoes.exigir("/areas/nova", Perfil.SINDICO);
        Permissoes.exigir("/areas/editar", Perfil.SINDICO);
        Permissoes.exigir("/areas/salvar", Perfil.SINDICO);
        Permissoes.exigir("/areas/excluir", Perfil.SINDICO);

        // Reservas: todos os perfis (o morador só enxerga e usa as da sua unidade; ver ReservaService)
        rotas.put("GET:/reservas", new ReservaListarCommand());
        rotas.put("GET:/reservas/nova", new ReservaFormCommand());
        rotas.put("POST:/reservas/salvar", new ReservaSalvarCommand());
        rotas.put("POST:/reservas/cancelar", new ReservaCancelarCommand());
        Permissoes.exigir("/reservas", Perfil.SINDICO, Perfil.CONSELHEIRO, Perfil.PORTEIRO, Perfil.MORADOR); // ADMIN não
    }
}
