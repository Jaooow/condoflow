package validacao;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Valida o formulário de reserva. Retorna campo -> mensagem de erro. */
public class ReservaValidator {

    public Map<String, String> validar(int areaId, int unidadeId, LocalDate data, int horaInicio, int horaFim) {
        Map<String, String> erros = new LinkedHashMap<>();

        if (areaId == 0) {
            erros.put("areaId", "Selecione a área.");
        }
        if (unidadeId == 0) {
            erros.put("unidadeId", "Selecione a unidade.");
        }

        if (data == null) {
            erros.put("data", "Informe a data.");
        } else if (data.isBefore(LocalDate.now())) {
            erros.put("data", "A data não pode ser passada.");
        }

        if (horaInicio < 0 || horaInicio > 23) {
            erros.put("horaInicio", "Hora inicial entre 0h e 23h.");
        }
        if (horaFim < 1 || horaFim > 24) {
            erros.put("horaFim", "Hora final entre 1h e 24h.");
        } else if (horaFim <= horaInicio) {
            erros.put("horaFim", "A hora final deve ser maior que a inicial.");
        }

        return erros;
    }
}
