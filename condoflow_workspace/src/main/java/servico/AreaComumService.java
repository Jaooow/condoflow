package servico;

import java.util.List;

import modelo.AreaComum;
import persistencia.AreaComumDAO;

/** Regras de negócio das áreas comuns. */
public class AreaComumService {

    private final AreaComumDAO areaDAO = new AreaComumDAO();

    public List<AreaComum> listar(int condominioId) {
        return areaDAO.listarPorCondominio(condominioId);
    }

    /** Retorna a área, ou null se não existir neste condomínio. */
    public AreaComum buscar(int id, int condominioId) {
        return areaDAO.buscarPorId(id, condominioId);
    }

    /** Insere (id = 0) ou atualiza a área. */
    public void salvar(AreaComum area) {
        if (area.getId() == 0) {
            areaDAO.inserir(area);
        } else {
            areaDAO.atualizar(area);
        }
    }

    public void excluir(int id, int condominioId) {
        areaDAO.excluir(id, condominioId);
    }
}
