package modelo;

public class Unidade {

    private int id;
    private int blocoId;
    private String numero;
    private String blocoNome; // só para exibição (vem do JOIN com bloco)

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBlocoId() {
        return blocoId;
    }

    public void setBlocoId(int blocoId) {
        this.blocoId = blocoId;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getBlocoNome() {
        return blocoNome;
    }

    public void setBlocoNome(String blocoNome) {
        this.blocoNome = blocoNome;
    }
}