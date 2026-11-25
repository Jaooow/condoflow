package servico;

import java.util.List;

import modelo.Bloco;
import persistencia.BlocoDAO;

/** Regras de negócio relacionadas a blocos. */
public class BlocoService {

	private final BlocoDAO blocoDAO = new BlocoDAO();

    public List<Bloco> listar(int condominioId) {
        return blocoDAO.listarPorCondominio(condominioId);
    }

    /** Retorna o bloco, ou null se não existir neste condomínio. */
    public Bloco buscar(int id, int condominioId) {
        return blocoDAO.buscarPorId(id, condominioId);
    }

    /** Insere (id = 0) ou atualiza o bloco. */
    public void salvar(Bloco bloco) {
        if (bloco.getId() != 0 && blocoDAO.buscarPorId(bloco.getId(), bloco.getCondominioId()) == null) {
            throw new RegraNegocioException("Bloco não encontrado.");
        }
        if (blocoDAO.existeComNome(bloco.getCondominioId(), bloco.getNome(), bloco.getId())) {
            throw new RegraNegocioException("Já existe um bloco com este nome.");
        }

        if (bloco.getId() == 0) {
            blocoDAO.inserir(bloco);
        } else {
            blocoDAO.atualizar(bloco);
        }
    }

    public void excluir(int id, int condominioId) {
        if (blocoDAO.buscarPorId(id, condominioId) == null) {
            throw new RegraNegocioException("Bloco não encontrado.");
        }
        if (blocoDAO.possuiUnidades(id)) {
            throw new RegraNegocioException("Não é possível excluir: o bloco possui unidades.");
        }
        blocoDAO.excluir(id, condominioId);
    }
}
