package servico;

import java.util.List;

import modelo.Perfil;
import modelo.Unidade;
import modelo.Usuario;
import modelo.Vinculo;
import persistencia.MoradorDAO;
import persistencia.UnidadeDAO;
import persistencia.UsuarioDAO;

/** Vínculo entre moradores e unidades (relacionamento N:M). */
public class MoradorService {

    private final MoradorDAO moradorDAO = new MoradorDAO();
    private final UnidadeDAO unidadeDAO = new UnidadeDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Unidade buscarUnidade(int unidadeId, int condominioId) {
        return unidadeDAO.buscarPorId(unidadeId, condominioId);
    }

    public List<Vinculo> listar(int unidadeId, int condominioId) {
        return moradorDAO.listarPorUnidade(unidadeId, condominioId);
    }

    /** Usuários ativos com perfil de morador, candidatos a vínculo. */
    public List<Usuario> candidatos(int condominioId) {
        return usuarioDAO.listarPorCondominio(condominioId).stream()
                .filter(u -> u.getPerfil() == Perfil.MORADOR && u.isAtivo())
                .toList();
    }

    public void vincular(int unidadeId, int usuarioId, String tipo, int condominioId) {
        moradorDAO.vincular(unidadeId, usuarioId, tipo, condominioId);
    }

    public void desvincular(int unidadeId, int usuarioId, int condominioId) {
        moradorDAO.desvincular(unidadeId, usuarioId, condominioId);
    }
}
