package modelo;

/** Perfis de acesso do sistema (definidos no plano de negócios). */
public enum Perfil {
    SINDICO("Síndico"),
    CONSELHEIRO("Conselheiro"),
    PORTEIRO("Porteiro"),
    MORADOR("Morador"),
    ADMIN("Administrador do sistema"); // não pertence a condomínio: só vê o comparativo geral

    private final String rotulo;

    Perfil(String rotulo) {
        this.rotulo = rotulo;
    }

    /** Perfis que o síndico pode atribuir (todos, menos ADMIN). */
    public static Perfil[] doCondominio() {
        return new Perfil[] { SINDICO, CONSELHEIRO, PORTEIRO, MORADOR };
    }

    /** Nome para exibir nas telas. */
    public String getRotulo() {
        return rotulo;
    }
}