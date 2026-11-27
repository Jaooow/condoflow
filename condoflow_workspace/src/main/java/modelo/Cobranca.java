package modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

import util.Formato;

public class Cobranca {

    private int id;
    private int unidadeId;
    private String blocoNome;
    private String unidadeNumero;
    private String tipo;
    private String descricao;
    private LocalDate competencia;
    private BigDecimal valor;
    private LocalDate vencimento;
    private String status;       // ABERTA, PAGA, CANCELADA
    private String situacao;     // status + VENCIDA (calculado pela view)
    private BigDecimal valorPago;
    private LocalDate dataPagamento;
    private BigDecimal valorAtualizado; // com multa e juros (calculado no banco)
    private int diasAtraso;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUnidadeId() { return unidadeId; }
    public void setUnidadeId(int unidadeId) { this.unidadeId = unidadeId; }
    public String getBlocoNome() { return blocoNome; }
    public void setBlocoNome(String blocoNome) { this.blocoNome = blocoNome; }
    public String getUnidadeNumero() { return unidadeNumero; }
    public void setUnidadeNumero(String unidadeNumero) { this.unidadeNumero = unidadeNumero; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDate getCompetencia() { return competencia; }
    public void setCompetencia(LocalDate competencia) { this.competencia = competencia; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public LocalDate getVencimento() { return vencimento; }
    public void setVencimento(LocalDate vencimento) { this.vencimento = vencimento; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSituacao() { return situacao; }
    public void setSituacao(String situacao) { this.situacao = situacao; }
    public BigDecimal getValorPago() { return valorPago; }
    public void setValorPago(BigDecimal valorPago) { this.valorPago = valorPago; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public void setDataPagamento(LocalDate dataPagamento) { this.dataPagamento = dataPagamento; }
    public BigDecimal getValorAtualizado() { return valorAtualizado; }
    public void setValorAtualizado(BigDecimal valorAtualizado) { this.valorAtualizado = valorAtualizado; }
    public int getDiasAtraso() { return diasAtraso; }
    public void setDiasAtraso(int diasAtraso) { this.diasAtraso = diasAtraso; }

    // formatos para exibição nas telas
    public String getCompetenciaFmt() { return Formato.mes(competencia); }
    public String getVencimentoFmt() { return Formato.data(vencimento); }
    public String getDataPagamentoFmt() { return Formato.data(dataPagamento); }
}
