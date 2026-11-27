package persistencia;

import java.sql.SQLException;

import servico.RegraNegocioException;

/**
 * Traduz erros do Oracle. As regras de negócio que moram no banco (procedures e triggers)
 * sinalizam a violação com RAISE_APPLICATION_ERROR(-20000 a -20999, 'mensagem'): esses erros
 * viram RegraNegocioException (a mensagem é mostrada ao usuário). Qualquer outro erro é falha
 * técnica e vira DataAccessException.
 */
public final class BancoErros {

    private BancoErros() {
    }

    public static RuntimeException traduzir(String mensagemTecnica, SQLException e) {
        int codigo = e.getErrorCode();
        if (codigo >= 20000 && codigo <= 20999) {
            return new RegraNegocioException(extrairMensagem(e.getMessage(), codigo));
        }
        return new DataAccessException(mensagemTecnica, e);
    }

    /** "ORA-20056: Horário indisponível...\nORA-06512: ..." -> "Horário indisponível..." */
    private static String extrairMensagem(String texto, int codigo) {
        if (texto == null) {
            return "Operação não permitida.";
        }
        String prefixo = "ORA-" + codigo + ": ";
        int inicio = texto.indexOf(prefixo);
        String mensagem = inicio >= 0 ? texto.substring(inicio + prefixo.length()) : texto;
        int quebra = mensagem.indexOf('\n');
        return (quebra >= 0 ? mensagem.substring(0, quebra) : mensagem).trim();
    }
}
