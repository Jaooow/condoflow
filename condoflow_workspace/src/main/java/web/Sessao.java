package web;

import modelo.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Atributos da sessão HTTP e atalhos para usá-los. */
public final class Sessao {

    public static final String USUARIO_LOGADO = "usuarioLogado";

    private static final String AVISO = "aviso";
    private static final String ERRO = "erro";

    private Sessao() {
    }

    /** Usuário logado, ou null se não houver sessão. */
    public static Usuario usuarioLogado(HttpServletRequest request) {
        HttpSession sessao = request.getSession(false);
        return sessao == null ? null : (Usuario) sessao.getAttribute(USUARIO_LOGADO);
    }

    /** Guarda uma mensagem de sucesso para a próxima página (sobrevive ao redirect). */
    public static void avisar(HttpServletRequest request, String mensagem) {
        request.getSession().setAttribute(AVISO, mensagem);
    }

    /** Guarda uma mensagem de erro para a próxima página (sobrevive ao redirect). */
    public static void alertar(HttpServletRequest request, String mensagem) {
        request.getSession().setAttribute(ERRO, mensagem);
    }

    /** Lê e apaga a mensagem de sucesso (aparece uma vez só). */
    public static String consumirAviso(HttpServletRequest request) {
        return consumir(request, AVISO);
    }

    /** Lê e apaga a mensagem de erro (aparece uma vez só). */
    public static String consumirErro(HttpServletRequest request) {
        return consumir(request, ERRO);
    }

    private static String consumir(HttpServletRequest request, String chave) {
        HttpSession sessao = request.getSession(false);
        if (sessao == null) {
            return null;
        }
        String mensagem = (String) sessao.getAttribute(chave);
        sessao.removeAttribute(chave);
        return mensagem;
    }
}