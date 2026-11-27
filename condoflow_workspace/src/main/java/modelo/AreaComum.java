package modelo;

import java.math.BigDecimal;

public class AreaComum {

    private int id;
    private int condominioId;
    private String nome;
    private int capacidade;
    private BigDecimal taxaUso = BigDecimal.ZERO;
    private int horaAbertura = 8;
    private int horaFechamento = 22;
    private boolean ativa = true;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCondominioId() { return condominioId; }
    public void setCondominioId(int condominioId) { this.condominioId = condominioId; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getCapacidade() { return capacidade; }
    public void setCapacidade(int capacidade) { this.capacidade = capacidade; }
    public BigDecimal getTaxaUso() { return taxaUso; }
    public void setTaxaUso(BigDecimal taxaUso) { this.taxaUso = taxaUso; }
    public int getHoraAbertura() { return horaAbertura; }
    public void setHoraAbertura(int horaAbertura) { this.horaAbertura = horaAbertura; }
    public int getHoraFechamento() { return horaFechamento; }
    public void setHoraFechamento(int horaFechamento) { this.horaFechamento = horaFechamento; }
    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }
}
