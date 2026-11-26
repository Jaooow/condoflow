package servico;

/** Violação de regra de negócio. A mensagem pode ser mostrada ao usuário. */
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}