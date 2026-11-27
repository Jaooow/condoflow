package web.nucleo;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Localidade;
import servico.IbgeService;
import util.Json;
import web.Command;
import web.Parametros;

/**
 * API JSON da base do IBGE, usada pelos selects em cascata do formulário do condomínio:
 * GET /api/ibge/ufs?regiao=3 e GET /api/ibge/municipios?uf=35.
 */
public class IbgeApiCommand implements Command {

    public static final String UFS = "ufs";
    public static final String MUNICIPIOS = "municipios";

    private final IbgeService ibgeService = new IbgeService();
    private final String tipo;

    public IbgeApiCommand(String tipo) {
        this.tipo = tipo;
    }

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Localidade> lista = UFS.equals(tipo)
                ? ibgeService.ufs(Parametros.inteiro(request, "regiao"))
                : ibgeService.municipios(Parametros.inteiro(request, "uf"));

        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < lista.size(); i++) {
            Localidade l = lista.get(i);
            if (i > 0) {
                json.append(',');
            }
            json.append("{\"id\":").append(l.getId()).append(",\"nome\":").append(Json.texto(l.getNome()));
            if (l.getSigla() != null) {
                json.append(",\"sigla\":").append(Json.texto(l.getSigla()));
            }
            json.append('}');
        }
        json.append(']');

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(json.toString());
    }
}
