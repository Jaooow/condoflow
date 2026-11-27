package web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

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

    /** Lê um parâmetro de texto sem espaços nas pontas. Retorna "" se estiver ausente. */
    public static String texto(HttpServletRequest request, String nome) {
        String valor = request.getParameter(nome);
        return valor == null ? "" : valor.trim();
    }

    /** Lê um valor monetário ("350,00", "1.250,50" ou "350.00"). Retorna null se ausente ou inválido. */
    public static BigDecimal decimal(HttpServletRequest request, String nome) {
        String valor = texto(request, nome).replace(" ", "");
        if (valor.isEmpty()) {
            return null;
        }
        if (valor.contains(",")) {
            valor = valor.replace(".", "").replace(',', '.');
        }
        try {
            return new BigDecimal(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Lê uma data no formato do input type="date" (aaaa-mm-dd). Retorna null se ausente ou inválida. */
    public static LocalDate data(HttpServletRequest request, String nome) {
        String valor = texto(request, nome);
        if (valor.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Lê um mês no formato do input type="month" (aaaa-mm) e devolve o dia 1. Retorna null se inválido. */
    public static LocalDate mes(HttpServletRequest request, String nome) {
        String valor = texto(request, nome);
        if (valor.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(valor + "-01");
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
