package modelo;

import java.math.BigDecimal;

/** Uma unidade com cobranças vencidas (linha da view vw_inadimplencia_unidade). */
public class Inadimplente {

    private int unidadeId;
    private String blocoNome;
    private String unidadeNumero;
    private int qtdeVencidas;
    private BigDecimal valorOriginal;
    private BigDecimal valorAtualizado;
    private int maiorAtraso;
    private String moradores;

    public int getUnidadeId() { return unidadeId; }
    public void setUnidadeId(int unidadeId) { this.unidadeId = unidadeId; }
    public String getBlocoNome() { return blocoNome; }
    public void setBlocoNome(String blocoNome) { this.blocoNome = blocoNome; }
    public String getUnidadeNumero() { return unidadeNumero; }
    public void setUnidadeNumero(String unidadeNumero) { this.unidadeNumero = unidadeNumero; }
    public int getQtdeVencidas() { return qtdeVencidas; }
    public void setQtdeVencidas(int qtdeVencidas) { this.qtdeVencidas = qtdeVencidas; }
    public BigDecimal getValorOriginal() { return valorOriginal; }
    public void setValorOriginal(BigDecimal valorOriginal) { this.valorOriginal = valorOriginal; }
    public BigDecimal getValorAtualizado() { return valorAtualizado; }
    public void setValorAtualizado(BigDecimal valorAtualizado) { this.valorAtualizado = valorAtualizado; }
    public int getMaiorAtraso() { return maiorAtraso; }
    public void setMaiorAtraso(int maiorAtraso) { this.maiorAtraso = maiorAtraso; }
    public String getMoradores() { return moradores; }
    public void setMoradores(String moradores) { this.moradores = moradores; }
}
