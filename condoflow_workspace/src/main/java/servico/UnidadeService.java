package servico;

import java.util.List;

import modelo.Unidade;
import persistencia.UnidadeDAO;

/** Regras de negócio relacionadas a unidades. */
public class UnidadeService {

    private final UnidadeDAO unidadeDAO = new UnidadeDAO();
    private final BlocoService blocoService = new BlocoService();

    public List<Unidade> listar(int condominioId) {
        return unidadeDAO.listarPorCondominio(condominioId);
    }

    /** Retorna a unidade, ou null se não existir neste condomínio. */
    public Unidade buscar(int id, int condominioId) {
        return unidadeDAO.buscarPorId(id, condominioId);
    }

    /** Insere (id = 0) ou atualiza a unidade. */
    public void salvar(Unidade unidade, int condominioId) {
        if (blocoService.buscar(unidade.getBlocoId(), condominioId) == null) {
            throw new RegraNegocioException("Bloco inválido.");
        }
        if (unidade.getId() != 0 && unidadeDAO.buscarPorId(unidade.getId(), condominioId) == null) {
            throw new RegraNegocioException("Unidade não encontrada.");
        }
        if (unidadeDAO.existeNumeroNoBloco(unidade.getBlocoId(), unidade.getNumero(), unidade.getId())) {
            throw new RegraNegocioException("Já existe uma unidade com este número neste bloco.");
        }

        if (unidade.getId() == 0) {
            unidadeDAO.inserir(unidade);
        } else {
            unidadeDAO.atualizar(unidade);
        }
    }

    public void excluir(int id, int condominioId) {
        if (unidadeDAO.buscarPorId(id, condominioId) == null) {
            throw new RegraNegocioException("Unidade não encontrada.");
        }
        if (unidadeDAO.possuiMoradores(id)) {
            throw new RegraNegocioException("Não é possível excluir: a unidade possui moradores.");
        }
        unidadeDAO.excluir(id);
    }
}