package modelo;

/** Região, UF ou município do IBGE (id, nome e, quando existe, a sigla). */
public class Localidade {

    private int id;
    private String nome;
    private String sigla;

    public Localidade(int id, String nome, String sigla) {
        this.id = id;
        this.nome = nome;
        this.sigla = sigla;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getSigla() {
        return sigla;
    }
}
