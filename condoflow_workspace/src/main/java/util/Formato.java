package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Formatação de datas para exibição (padrão brasileiro). */
public final class Formato {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MM/yyyy");

    private Formato() {
    }

    /** 2026-11-27 -> "27/11/2026" (null vira "-"). */
    public static String data(LocalDate data) {
        return data == null ? "-" : data.format(DATA);
    }

    /** 2026-11-01 -> "11/2026" (null vira "-"). */
    public static String mes(LocalDate data) {
        return data == null ? "-" : data.format(MES);
    }
}
