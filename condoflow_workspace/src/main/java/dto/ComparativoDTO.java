package dto;

import java.math.BigDecimal;
import java.util.List;

/** Painel do ADMIN: comparativo entre todos os condomínios e o ranking completo por UF. */
public class ComparativoDTO {

    /** Um condomínio (linha da view vw_comparativo_condominios). */
    public static class LinhaCondominio {
        private final String nome;
        private final String municipio;
        private final String uf;
        private final String regiao;
        private final BigDecimal totalEmitido;
        private final BigDecimal totalRecebido;
        private final BigDecimal totalVencido;
        private final int unidadesInadimplentes;
        private final BigDecimal percentual;

        public LinhaCondominio(String nome, String municipio, String uf, String regiao, BigDecimal totalEmitido,
                BigDecimal totalRecebido, BigDecimal totalVencido, int unidadesInadimplentes, BigDecimal percentual) {
            this.nome = nome;
            this.municipio = municipio;
            this.uf = uf;
            this.regiao = regiao;
            this.totalEmitido = totalEmitido;
            this.totalRecebido = totalRecebido;
            this.totalVencido = totalVencido;
            this.unidadesInadimplentes = unidadesInadimplentes;
            this.percentual = percentual;
        }

        public String getNome() { return nome; }
        public String getMunicipio() { return municipio; }
        public String getUf() { return uf; }
        public String getRegiao() { return regiao; }
        public BigDecimal getTotalEmitido() { return totalEmitido; }
        public BigDecimal getTotalRecebido() { return totalRecebido; }
        public BigDecimal getTotalVencido() { return totalVencido; }
        public int getUnidadesInadimplentes() { return unidadesInadimplentes; }
        public BigDecimal getPercentual() { return percentual; }
    }

    private List<LinhaCondominio> condominios = List.of();
    private List<DashboardDTO.LinhaUf> ufs = List.of();
    private BigDecimal totalEmitido = BigDecimal.ZERO;
    private BigDecimal totalRecebido = BigDecimal.ZERO;
    private BigDecimal totalVencido = BigDecimal.ZERO;

    public List<LinhaCondominio> getCondominios() { return condominios; }
    public List<DashboardDTO.LinhaUf> getUfs() { return ufs; }
    public BigDecimal getTotalEmitido() { return totalEmitido; }
    public BigDecimal getTotalRecebido() { return totalRecebido; }
    public BigDecimal getTotalVencido() { return totalVencido; }
    public void setUfs(List<DashboardDTO.LinhaUf> v) { this.ufs = v; }

    /** Guarda os condomínios e soma os totais gerais. */
    public void setCondominios(List<LinhaCondominio> v) {
        this.condominios = v;
        for (LinhaCondominio l : v) {
            totalEmitido = totalEmitido.add(l.getTotalEmitido());
            totalRecebido = totalRecebido.add(l.getTotalRecebido());
            totalVencido = totalVencido.add(l.getTotalVencido());
        }
    }
}
