package web;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import modelo.Perfil;

public final class Permissoes {

    private static final Map<String, Set<Perfil>> REGRAS = new ConcurrentHashMap<>();

    private Permissoes() {
    }

    /** Define que apenas os perfis informados acessam o prefixo (ex.: "/financeiro"). */
    public static void exigir(String prefixo, Perfil... perfis) {
        if (perfis.length == 0) {
            throw new IllegalArgumentException("Informe ao menos um perfil para " + prefixo);
        }
        REGRAS.put(prefixo, EnumSet.copyOf(Arrays.asList(perfis)));
    }

    /** Vale a regra do prefixo mais específico que combina com o caminho. */
    public static boolean permitido(String caminho, Perfil perfil) {
        String melhor = null;
        for (String prefixo : REGRAS.keySet()) {
            boolean combina = caminho.equals(prefixo) || caminho.startsWith(prefixo + "/");
            if (combina && (melhor == null || prefixo.length() > melhor.length())) {
                melhor = prefixo;
            }
        }
        return melhor == null || REGRAS.get(melhor).contains(perfil);
    }
}