package validacao;

import java.util.LinkedHashMap;
import java.util.Map;

/** Valida o formulário de vínculo morador-unidade. Retorna campo -> mensagem de erro. */
public class VinculoValidator {

    public Map<String, String> validar(int usuarioId, String tipo) {
        Map<String, String> erros = new LinkedHashMap<>();

        if (usuarioId == 0) {
            erros.put("usuarioId", "Selecione o morador.");
        }
        if (!"PROPRIETARIO".equals(tipo) && !"INQUILINO".equals(tipo)) {
            erros.put("tipo", "Selecione o tipo de vínculo.");
        }

        return erros;
    }
}
