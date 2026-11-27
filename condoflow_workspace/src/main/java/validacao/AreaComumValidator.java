package validacao;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Valida o formulário de área comum. Retorna campo -> mensagem de erro. */
public class AreaComumValidator {

    public Map<String, String> validar(String nome, int capacidade, BigDecimal taxaUso,
            int horaAbertura, int horaFechamento) {
        Map<String, String> erros = new LinkedHashMap<>();

        if (nome == null || nome.isBlank()) {
            erros.put("nome", "Informe o nome da área.");
        } else if (nome.length() > 60) {
            erros.put("nome", "O nome pode ter no máximo 60 caracteres.");
        }

        if (capacidade < 0 || capacidade > 9999) {
            erros.put("capacidade", "Informe uma capacidade entre 0 e 9999.");
        }

        if (taxaUso == null) {
            erros.put("taxaUso", "Informe a taxa (use 0 se for gratuita).");
        } else if (taxaUso.signum() < 0 || taxaUso.scale() > 2) {
            erros.put("taxaUso", "Informe um valor válido, com no máximo 2 casas decimais.");
        }

        if (horaAbertura < 0 || horaAbertura > 23) {
            erros.put("horaAbertura", "A abertura deve estar entre 0h e 23h.");
        }
        if (horaFechamento < 1 || horaFechamento > 24) {
            erros.put("horaFechamento", "O fechamento deve estar entre 1h e 24h.");
        } else if (horaFechamento <= horaAbertura) {
            erros.put("horaFechamento", "O fechamento deve ser depois da abertura.");
        }

        return erros;
    }
}
