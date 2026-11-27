package servico;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import modelo.Cobranca;
import modelo.Inadimplente;
import persistencia.CobrancaDAO;
import persistencia.Transacao;

/** Regras de negócio das cobranças (as regras de cálculo e integridade estão nas procedures do banco). */
public class CobrancaService {

    private static final Set<String> SITUACOES = Set.of("ABERTA", "VENCIDA", "PAGA", "CANCELADA");

    private final CobrancaDAO cobrancaDAO = new CobrancaDAO();

    /** Situação em branco ou desconhecida = sem filtro. */
    public List<Cobranca> listar(int condominioId, String situacao, LocalDate competencia) {
        String filtro = SITUACOES.contains(situacao) ? situacao : null;
        return cobrancaDAO.listar(condominioId, filtro, competencia);
    }

    public Cobranca buscar(int id, int condominioId) {
        return cobrancaDAO.buscarPorId(id, condominioId);
    }

    public List<Inadimplente> inadimplentes(int condominioId) {
        return cobrancaDAO.listarInadimplentes(condominioId);
    }

    /**
     * Gera a cobrança do mês para todas as unidades, numa TRANSAÇÃO: ou todas são geradas ou nenhuma.
     * Retorna quantas foram geradas.
     */
    public int gerarLote(int condominioId, LocalDate competencia, BigDecimal valor, LocalDate vencimento,
            String descricao) {
        Connection con = null;
        try {
            con = Transacao.iniciar();
            int qtde = cobrancaDAO.gerarLote(con, condominioId, competencia, valor, vencimento, descricao);
            Transacao.confirmar(con);
            return qtde;
        } catch (RuntimeException e) {
            Transacao.desfazer(con);
            throw e;
        } finally {
            Transacao.fechar(con);
        }
    }

    /** Baixa a cobrança. O valor pago precisa cobrir o valor atualizado (multa e juros) na data do pagamento. */
    public void baixar(int id, int condominioId, BigDecimal valorPago, LocalDate data) {
        if (cobrancaDAO.buscarPorId(id, condominioId) == null) {
            throw new RegraNegocioException("Cobrança não encontrada.");
        }
        cobrancaDAO.baixar(id, condominioId, valorPago, data);
    }

    public void cancelar(int id, int condominioId) {
        if (cobrancaDAO.buscarPorId(id, condominioId) == null) {
            throw new RegraNegocioException("Cobrança não encontrada.");
        }
        cobrancaDAO.cancelar(id, condominioId);
    }
}
