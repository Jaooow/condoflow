package modelo;

public class Bloco {
	
	private int id;
    private int condominioId;
    private String nome;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCondominioId() {
        return condominioId;
    }

    public void setCondominioId(int condominioId) {
        this.condominioId = condominioId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

}
