package modelo;

/** Perfis de acesso do sistema (definidos no plano de negócios). */
public enum Perfil {
    SINDICO("Síndico"),
    CONSELHEIRO("Conselheiro"),
    PORTEIRO("Porteiro"),
    MORADOR("Morador");

    private final String rotulo;

    Perfil(String rotulo) {
        this.rotulo = rotulo;
    }

    /** Nome para exibir nas telas. */
    public String getRotulo() {
        return rotulo;
    }
}