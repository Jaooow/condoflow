package servico;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

import modelo.Perfil;
import modelo.Reserva;
import modelo.Unidade;
import modelo.Usuario;
import persistencia.CobrancaDAO;
import persistencia.MoradorDAO;
import persistencia.ReservaDAO;
import persistencia.Transacao;
import persistencia.UnidadeDAO;

/** Regras de negócio das reservas de áreas comuns. */
public class ReservaService {

    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final CobrancaDAO cobrancaDAO = new CobrancaDAO();
    private final MoradorDAO moradorDAO = new MoradorDAO();
    private final UnidadeDAO unidadeDAO = new UnidadeDAO();

    /** Morador vê só as reservas das suas unidades; os demais perfis veem todas do condomínio. */
    public List<Reserva> listar(Usuario logado) {
        if (logado.getPerfil() == Perfil.MORADOR) {
            return reservaDAO.listarFuturasDoUsuario(logado.getCondominioId(), logado.getId());
        }
        return reservaDAO.listarFuturas(logado.getCondominioId());
    }

    /** Unidades que o usuário pode escolher ao reservar. */
    public List<Unidade> unidadesPermitidas(Usuario logado) {
        if (logado.getPerfil() == Perfil.MORADOR) {
            return moradorDAO.unidadesDoUsuario(logado.getId(), logado.getCondominioId());
        }
        return unidadeDAO.listarPorCondominio(logado.getCondominioId());
    }

    public List<Reserva> ocupadas(int areaId, int condominioId, LocalDate data) {
        return reservaDAO.listarOcupadas(areaId, condominioId, data);
    }

    /**
     * Reserva a área numa TRANSAÇÃO com duas procedures: sp_criar_reserva (valida e grava) e
     * sp_cobranca_da_reserva (gera a cobrança da taxa de uso). Se qualquer uma falhar, nada é gravado.
     * Retorna true se foi gerada uma cobrança de taxa.
     */
    public boolean reservar(Usuario logado, int areaId, int unidadeId, LocalDate data, int horaInicio,
            int horaFim) {
        boolean permitida = unidadesPermitidas(logado).stream().anyMatch(u -> u.getId() == unidadeId);
        if (!permitida) {
            throw new RegraNegocioException(logado.getPerfil() == Perfil.MORADOR
                    ? "Você só pode reservar para a unidade em que mora."
                    : "Unidade inválida.");
        }

        Connection con = null;
        try {
            con = Transacao.iniciar();
            int reservaId = reservaDAO.criar(con, areaId, unidadeId, logado.getId(),
                    logado.getCondominioId(), data, horaInicio, horaFim);
            int cobrancaId = cobrancaDAO.gerarDaReserva(con, reservaId, logado.getCondominioId());
            Transacao.confirmar(con);
            return cobrancaId > 0;
        } catch (RuntimeException e) {
            Transacao.desfazer(con);
            throw e;
        } finally {
            Transacao.fechar(con);
        }
    }

    /** Cancela a reserva (e a cobrança da taxa, se ainda estiver em aberto). */
    public void cancelar(Usuario logado, int id) {
        Reserva reserva = reservaDAO.buscarPorId(id, logado.getCondominioId());
        if (reserva == null) {
            throw new RegraNegocioException("Reserva não encontrada.");
        }
        if (logado.getPerfil() == Perfil.MORADOR
                && unidadesPermitidas(logado).stream().noneMatch(u -> u.getId() == reserva.getUnidadeId())) {
            throw new RegraNegocioException("Você só pode cancelar reservas da sua unidade.");
        }
        reservaDAO.cancelar(id, logado.getCondominioId());
    }
}
