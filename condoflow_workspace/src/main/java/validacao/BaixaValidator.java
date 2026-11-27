package validacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Valida o formulário de baixa (pagamento) de cobrança. Retorna campo -> mensagem de erro. */
public class BaixaValidator {

    public Map<String, String> validar(BigDecimal valorPago, LocalDate dataPagamento) {
        Map<String, String> erros = new LinkedHashMap<>();

        if (valorPago == null) {
            erros.put("valorPago", "Informe um valor válido.");
        } else if (valorPago.signum() <= 0) {
            erros.put("valorPago", "O valor pago deve ser maior que zero.");
        } else if (valorPago.scale() > 2) {
            erros.put("valorPago", "Use no máximo 2 casas decimais.");
        }

        if (dataPagamento == null) {
            erros.put("dataPagamento", "Informe a data do pagamento.");
        } else if (dataPagamento.isAfter(LocalDate.now())) {
            erros.put("dataPagamento", "A data do pagamento não pode ser futura.");
        }

        return erros;
    }
}
