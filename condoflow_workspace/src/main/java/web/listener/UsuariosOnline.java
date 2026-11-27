package web.listener;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import modelo.Usuario;

/** Registro (em memória) dos usuários com sessão logada. */
public final class UsuariosOnline {

    private static final Map<String, Usuario> POR_SESSAO = new ConcurrentHashMap<>();

    private UsuariosOnline() {
    }

    static void entrar(String idSessao, Usuario usuario) {
        POR_SESSAO.put(idSessao, usuario);
    }

    static void sair(String idSessao) {
        POR_SESSAO.remove(idSessao);
    }

    /** Quantidade de sessões logadas. */
    public static int total() {
        return POR_SESSAO.size();
    }

    /** Nomes dos usuários logados, sem repetição e em ordem alfabética. */
    public static List<String> nomes() {
        return POR_SESSAO.values().stream().map(Usuario::getNome).distinct().sorted().toList();
    }
}