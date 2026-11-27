package persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Apoio aos DAOs para as consultas de contagem ("existe?") que se repetem. */
final class Consulta {

    private Consulta() {
    }

    /** Executa um SELECT COUNT(*) com parâmetros inteiros/texto e diz se o resultado é maior que zero. */
    static boolean existe(String sql, String erro, Object... parametros) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException(erro, e);
        }
    }
}
