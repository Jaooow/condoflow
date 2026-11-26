package validacao;

import java.util.LinkedHashMap;
import java.util.Map;

/** Valida os campos do formulário de unidade. Retorna campo -> mensagem de erro. */
public class UnidadeValidator {

    public Map<String, String> validar(int blocoId, String numero) {
        Map<String, String> erros = new LinkedHashMap<>();

        if (blocoId == 0) {
            erros.put("blocoId", "Selecione o bloco.");
        }

        if (numero == null || numero.isBlank()) {
            erros.put("numero", "Informe o número da unidade.");
        } else if (numero.length() > 10) {
            erros.put("numero", "O número pode ter no máximo 10 caracteres.");
        } else if (!numero.matches("^[A-Za-z0-9-]+$")) {
            erros.put("numero", "Use apenas letras, números e hífen.");
        }

        return erros;
    }
}