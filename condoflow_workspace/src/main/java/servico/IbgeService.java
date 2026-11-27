package servico;

import java.util.List;

import modelo.Localidade;
import persistencia.IbgeDAO;

/** Consultas à base geográfica do IBGE (região, UF, município). */
public class IbgeService {

    private final IbgeDAO ibgeDAO = new IbgeDAO();

    public List<Localidade> regioes() {
        return ibgeDAO.regioes();
    }

    public List<Localidade> ufs(int regiaoId) {
        return ibgeDAO.ufsDaRegiao(regiaoId);
    }

    public List<Localidade> municipios(int ufId) {
        return ibgeDAO.municipiosDaUf(ufId);
    }
}
