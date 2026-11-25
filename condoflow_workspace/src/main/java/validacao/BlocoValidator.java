package validacao;

import java.util.LinkedHashMap;
import java.util.Map;

/** Valida os campos do formulário de bloco. Retorna campo -> mensagem de erro. */
public class BlocoValidator {
	
	public Map<String, String> validar(String nome) {
        Map<String, String> erros = new LinkedHashMap<>();

        if (nome == null || nome.isBlank()) {
            erros.put("nome", "Informe o nome do bloco.");
        } else if (nome.length() > 50) {
            erros.put("nome", "O nome pode ter no máximo 50 caracteres.");
        }

        return erros;
    }
}
