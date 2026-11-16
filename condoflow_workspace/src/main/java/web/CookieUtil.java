package web;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Operações de cookies reutilizadas pelos Commands. O valor é codificado (URL encoding). */
public final class CookieUtil {

    private CookieUtil() {
    }

    /** Retorna o valor do cookie, ou null se não existir. */
    public static String ler(HttpServletRequest request, String nome) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(nome)) {
                try {
                    return URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
                } catch (IllegalArgumentException e) {
                    return null; // valor adulterado no navegador
                }
            }
        }
        return null;
    }

    public static void gravar(HttpServletRequest request, HttpServletResponse response,
            String nome, String valor, int segundos) {
        Cookie cookie = new Cookie(nome, URLEncoder.encode(valor, StandardCharsets.UTF_8));
        cookie.setMaxAge(segundos);
        cookie.setHttpOnly(true); // não acessível por JavaScript
        cookie.setPath(caminho(request));
        response.addCookie(cookie);
    }

    public static void remover(HttpServletRequest request, HttpServletResponse response, String nome) {
        Cookie cookie = new Cookie(nome, "");
        cookie.setMaxAge(0); // 0 = o navegador apaga o cookie
        cookie.setPath(caminho(request));
        response.addCookie(cookie);
    }

    private static String caminho(HttpServletRequest request) {
        String contexto = request.getContextPath();
        return contexto.isEmpty() ? "/" : contexto;
    }
}