package validacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Valida o formulário de geração de cobranças do mês. Retorna campo -> mensagem de erro. */
public class CobrancaLoteValidator {

    public Map<String, String> validar(LocalDate competencia, BigDecimal valor, LocalDate vencimento,
            String descricao) {
        Map<String, String> erros = new LinkedHashMap<>();

        if (competencia == null) {
            erros.put("competencia", "Informe o mês de competência.");
        }

        if (valor == null) {
            erros.put("valor", "Informe um valor válido.");
        } else if (valor.signum() <= 0) {
            erros.put("valor", "O valor deve ser maior que zero.");
        } else if (valor.scale() > 2) {
            erros.put("valor", "Use no máximo 2 casas decimais.");
        } else if (valor.compareTo(new BigDecimal("9999999999")) > 0) {
            erros.put("valor", "Valor muito alto.");
        }

        if (vencimento == null) {
            erros.put("vencimento", "Informe a data de vencimento.");
        } else if (competencia != null && vencimento.isBefore(competencia)) {
            erros.put("vencimento", "O vencimento não pode ser anterior ao mês de competência.");
        }

        if (descricao == null || descricao.isBlank()) {
            erros.put("descricao", "Informe a descrição.");
        } else if (descricao.length() > 120) {
            erros.put("descricao", "A descrição pode ter no máximo 120 caracteres.");
        }

        return erros;
    }
}
