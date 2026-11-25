package web;

import jakarta.servlet.http.HttpServletRequest;

/** Leitura segura de parâmetros do request. */
public class Parametros {
	
	private Parametros() {
    }

    /** Lê um parâmetro inteiro. Retorna 0 se estiver ausente ou inválido. */
    public static int inteiro(HttpServletRequest request, String nome) {
        try {
            return Integer.parseInt(request.getParameter(nome));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
