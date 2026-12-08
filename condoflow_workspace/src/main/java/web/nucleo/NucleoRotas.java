package web.nucleo;

import java.util.Map;

import modelo.Perfil;
import web.Command;
import web.Permissoes;
import web.Rotas;
import web.admin.ComparativoCommand;
import web.auth.LoginCommand;
import web.auth.LoginFormCommand;
import web.auth.LogoutCommand;
import web.bloco.BlocoExcluirCommand;
import web.bloco.BlocoFormCommand;
import web.bloco.BlocoListarCommand;
import web.bloco.BlocoSalvarCommand;
import web.unidade.MoradorDesvincularCommand;
import web.unidade.MoradorVincularCommand;
import web.unidade.MoradoresListarCommand;
import web.unidade.UnidadeExcluirCommand;
import web.unidade.UnidadeFormCommand;
import web.unidade.UnidadeListarCommand;
import web.unidade.UnidadeSalvarCommand;
import web.usuario.UsuarioApiCommand;
import web.usuario.UsuarioExcluirCommand;
import web.usuario.UsuarioFormCommand;
import web.usuario.UsuarioListarCommand;
import web.usuario.UsuarioSalvarCommand;

/** Rotas do Módulo 1 (Núcleo). */
public class NucleoRotas implements Rotas {

    @Override
    public void registrar(Map<String, Command> rotas) {
        // Acesso
        rotas.put("GET:/login", new LoginFormCommand());
        rotas.put("POST:/login", new LoginCommand());
        rotas.put("POST:/logout", new LogoutCommand());
        rotas.put("GET:/painel", new PainelCommand());

        // Blocos (somente síndico)
        rotas.put("GET:/blocos", new BlocoListarCommand());
        rotas.put("GET:/blocos/novo", new BlocoFormCommand());
        rotas.put("GET:/blocos/editar", new BlocoFormCommand());
        rotas.put("POST:/blocos/salvar", new BlocoSalvarCommand());
        rotas.put("POST:/blocos/excluir", new BlocoExcluirCommand());
        Permissoes.exigir("/blocos", Perfil.SINDICO);

        // Unidades (somente síndico)
        rotas.put("GET:/unidades", new UnidadeListarCommand());
        rotas.put("GET:/unidades/novo", new UnidadeFormCommand());
        rotas.put("GET:/unidades/editar", new UnidadeFormCommand());
        rotas.put("POST:/unidades/salvar", new UnidadeSalvarCommand());
        rotas.put("POST:/unidades/excluir", new UnidadeExcluirCommand());
        // vínculo morador <-> unidade (relacionamento N:M)
        rotas.put("GET:/unidades/moradores", new MoradoresListarCommand());
        rotas.put("POST:/unidades/moradores/vincular", new MoradorVincularCommand());
        rotas.put("POST:/unidades/moradores/desvincular", new MoradorDesvincularCommand());
        Permissoes.exigir("/unidades", Perfil.SINDICO);

        // Usuários (somente síndico)
        rotas.put("GET:/usuarios", new UsuarioListarCommand());
        rotas.put("GET:/usuarios/novo", new UsuarioFormCommand());
        rotas.put("GET:/usuarios/editar", new UsuarioFormCommand());
        rotas.put("POST:/usuarios/salvar", new UsuarioSalvarCommand());
        rotas.put("POST:/usuarios/excluir", new UsuarioExcluirCommand());
        Permissoes.exigir("/usuarios", Perfil.SINDICO);

        // Dados do condomínio (somente síndico): endereço ligado ao município do IBGE
        rotas.put("GET:/condominio", new CondominioFormCommand());
        rotas.put("POST:/condominio/salvar", new CondominioSalvarCommand());
        Permissoes.exigir("/condominio", Perfil.SINDICO);

        // API JSON (somente síndico)
        rotas.put("GET:/api/usuarios", new UsuarioApiCommand());
        rotas.put("GET:/api/ibge/ufs", new IbgeApiCommand(IbgeApiCommand.UFS));
        rotas.put("GET:/api/ibge/municipios", new IbgeApiCommand(IbgeApiCommand.MUNICIPIOS));
        Permissoes.exigir("/api", Perfil.SINDICO);

        // Administrador do sistema (somente leitura): comparativo entre todos os condomínios
        rotas.put("GET:/admin/comparativo", new ComparativoCommand());
        Permissoes.exigir("/admin", Perfil.ADMIN);
    }
}