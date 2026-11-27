package dto;

import java.math.BigDecimal;
import java.util.List;

import util.Json;

/**
 * Dados agregados do painel financeiro (um objeto só, montado no serviço a partir de várias
 * consultas às views): números do condomínio e comparativo com a média da UF, da região e o ranking.
 */
public class DashboardDTO {

    /** Uma UF do ranking (linha da view materializada mv_inadimplencia_uf). */
    public static class LinhaUf {
        private final String sigla;
        private final String nome;
        private final int condominios;
        private final BigDecimal percentual;

        public LinhaUf(String sigla, String nome, int condominios, BigDecimal percentual) {
            this.sigla = sigla;
            this.nome = nome;
            this.condominios = condominios;
            this.percentual = percentual;
        }

        public String getSigla() { return sigla; }
        public String getNome() { return nome; }
        public int getCondominios() { return condominios; }
        public BigDecimal getPercentual() { return percentual; }
    }

    private String condominioNome;
    private String municipio;
    private String ufSigla;
    private String regiaoNome;
    private BigDecimal totalEmitido = BigDecimal.ZERO;
    private BigDecimal totalRecebido = BigDecimal.ZERO;
    private BigDecimal totalEmAberto = BigDecimal.ZERO;
    private BigDecimal totalVencido = BigDecimal.ZERO;          // com multa e juros
    private int qtdeVencidas;
    private int unidadesInadimplentes;
    private BigDecimal percInadimplencia = BigDecimal.ZERO;     // do condomínio
    private BigDecimal percMediaUf = BigDecimal.ZERO;
    private BigDecimal percMediaRegiao = BigDecimal.ZERO;
    private List<LinhaUf> ranking = List.of();

    public String getCondominioNome() { return condominioNome; }
    public void setCondominioNome(String v) { this.condominioNome = v; }
    public String getMunicipio() { return municipio; }
    public void setMunicipio(String v) { this.municipio = v; }
    public String getUfSigla() { return ufSigla; }
    public void setUfSigla(String v) { this.ufSigla = v; }
    public String getRegiaoNome() { return regiaoNome; }
    public void setRegiaoNome(String v) { this.regiaoNome = v; }
    public BigDecimal getTotalEmitido() { return totalEmitido; }
    public void setTotalEmitido(BigDecimal v) { this.totalEmitido = v; }
    public BigDecimal getTotalRecebido() { return totalRecebido; }
    public void setTotalRecebido(BigDecimal v) { this.totalRecebido = v; }
    public BigDecimal getTotalEmAberto() { return totalEmAberto; }
    public void setTotalEmAberto(BigDecimal v) { this.totalEmAberto = v; }
    public BigDecimal getTotalVencido() { return totalVencido; }
    public void setTotalVencido(BigDecimal v) { this.totalVencido = v; }
    public int getQtdeVencidas() { return qtdeVencidas; }
    public void setQtdeVencidas(int v) { this.qtdeVencidas = v; }
    public int getUnidadesInadimplentes() { return unidadesInadimplentes; }
    public void setUnidadesInadimplentes(int v) { this.unidadesInadimplentes = v; }
    public BigDecimal getPercInadimplencia() { return percInadimplencia; }
    public void setPercInadimplencia(BigDecimal v) { this.percInadimplencia = v; }
    public BigDecimal getPercMediaUf() { return percMediaUf; }
    public void setPercMediaUf(BigDecimal v) { this.percMediaUf = v; }
    public BigDecimal getPercMediaRegiao() { return percMediaRegiao; }
    public void setPercMediaRegiao(BigDecimal v) { this.percMediaRegiao = v; }
    public List<LinhaUf> getRanking() { return ranking; }
    public void setRanking(List<LinhaUf> v) { this.ranking = v; }

    /** Saída JSON da API (GET /api/dashboard). */
    public String toJson() {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"condominio\":").append(Json.texto(condominioNome));
        sb.append(",\"municipio\":").append(Json.texto(municipio));
        sb.append(",\"uf\":").append(Json.texto(ufSigla));
        sb.append(",\"regiao\":").append(Json.texto(regiaoNome));
        sb.append(",\"totalEmitido\":").append(totalEmitido.toPlainString());
        sb.append(",\"totalRecebido\":").append(totalRecebido.toPlainString());
        sb.append(",\"totalEmAberto\":").append(totalEmAberto.toPlainString());
        sb.append(",\"totalVencido\":").append(totalVencido.toPlainString());
        sb.append(",\"unidadesInadimplentes\":").append(unidadesInadimplentes);
        sb.append(",\"percInadimplencia\":").append(percInadimplencia.toPlainString());
        sb.append(",\"percMediaUf\":").append(percMediaUf.toPlainString());
        sb.append(",\"percMediaRegiao\":").append(percMediaRegiao.toPlainString());
        sb.append(",\"ranking\":[");
        for (int i = 0; i < ranking.size(); i++) {
            LinhaUf l = ranking.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append("{\"uf\":").append(Json.texto(l.getSigla()))
              .append(",\"condominios\":").append(l.getCondominios())
              .append(",\"percentual\":").append(l.getPercentual().toPlainString()).append('}');
        }
        return sb.append("]}").toString();
    }
}
