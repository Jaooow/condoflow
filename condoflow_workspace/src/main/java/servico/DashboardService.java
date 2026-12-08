package servico;

import dto.ComparativoDTO;
import dto.DashboardDTO;
import persistencia.DashboardDAO;

/** Monta os dados do painel financeiro. */
public class DashboardService {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    public DashboardDTO montar(int condominioId) {
        DashboardDTO dto = dashboardDAO.montar(condominioId);
        if (dto == null) {
            throw new RegraNegocioException("Condomínio não encontrado.");
        }
        return dto;
    }

    /** Comparativo entre todos os condomínios (perfil ADMIN); uf vazia = todas. */
    public ComparativoDTO comparativo(String uf) {
        return dashboardDAO.comparativo(uf == null || uf.isBlank() ? null : uf.trim().toUpperCase());
    }

    /** Atualiza a view materializada com o comparativo por UF/região. */
    public void atualizarComparativo() {
        dashboardDAO.atualizarPainel();
    }
}
