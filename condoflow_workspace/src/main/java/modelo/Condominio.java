package modelo;

public class Condominio {

    private int id;
    private String nome;
    private String cnpj;
    private String endereco;
    private int municipioId;
    // só para exibição (vêm da view com os dados do IBGE)
    private String municipioNome;
    private int ufId;
    private String ufSigla;
    private int regiaoId;
    private String regiaoNome;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public int getMunicipioId() { return municipioId; }
    public void setMunicipioId(int municipioId) { this.municipioId = municipioId; }
    public String getMunicipioNome() { return municipioNome; }
    public void setMunicipioNome(String municipioNome) { this.municipioNome = municipioNome; }
    public int getUfId() { return ufId; }
    public void setUfId(int ufId) { this.ufId = ufId; }
    public String getUfSigla() { return ufSigla; }
    public void setUfSigla(String ufSigla) { this.ufSigla = ufSigla; }
    public int getRegiaoId() { return regiaoId; }
    public void setRegiaoId(int regiaoId) { this.regiaoId = regiaoId; }
    public String getRegiaoNome() { return regiaoNome; }
    public void setRegiaoNome(String regiaoNome) { this.regiaoNome = regiaoNome; }
}
