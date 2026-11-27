package dto;

import modelo.Usuario;
import util.Json;

/**
 * Visão pública de um usuário para a API: só os campos que podem sair do sistema.
 * O hash da senha (e qualquer campo novo da entidade) NÃO é exposto.
 */
public class UsuarioDTO {

    private final int id;
    private final String nome;
    private final String email;
    private final String perfil;
    private final boolean ativo;

    private UsuarioDTO(int id, String nome, String email, String perfil, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
        this.ativo = ativo;
    }

    /** Converte a entidade copiando apenas os campos permitidos. */
    public static UsuarioDTO de(Usuario usuario) {
        return new UsuarioDTO(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getPerfil().name(), usuario.isAtivo());
    }

    public String toJson() {
        return "{\"id\":" + id
                + ",\"nome\":" + Json.texto(nome)
                + ",\"email\":" + Json.texto(email)
                + ",\"perfil\":" + Json.texto(perfil)
                + ",\"ativo\":" + ativo + "}";
    }
}