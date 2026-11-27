package validacao;

import java.util.LinkedHashMap;
import java.util.Map;

/** Valida os campos do formulário do condomínio. Retorna campo -> mensagem de erro. */
public class CondominioValidator {

    public Map<String, String> validar(String nome, String cnpj, String endereco, int municipioId) {
        Map<String, String> erros = new LinkedHashMap<>();

        if (nome == null || nome.isBlank()) {
            erros.put("nome", "Informe o nome do condomínio.");
        } else if (nome.length() > 100) {
            erros.put("nome", "O nome pode ter no máximo 100 caracteres.");
        }

        // CNPJ é opcional; os dígitos verificadores são conferidos no banco (fn_cnpj_valido)
        if (cnpj != null && !cnpj.isBlank() && !cnpj.matches("^\\d{2}\\.?\\d{3}\\.?\\d{3}/?\\d{4}-?\\d{2}$")) {
            erros.put("cnpj", "Informe um CNPJ válido (14 dígitos).");
        }

        if (endereco != null && endereco.length() > 200) {
            erros.put("endereco", "O endereço pode ter no máximo 200 caracteres.");
        }

        if (municipioId == 0) {
            erros.put("municipioId", "Selecione a região, a UF e o município.");
        }

        return erros;
    }
}
