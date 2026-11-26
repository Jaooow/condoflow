package persistencia;

import java.sql.Connection;
import java.sql.SQLException;

public final class Transacao {

    private Transacao() {
    }

    /** Pega uma conexão do pool e desliga o autocommit (início da transação). */
    public static Connection iniciar() {
        Connection con = ConnectionFactory.getConnection();
        try {
            con.setAutoCommit(false);
            return con;
        } catch (SQLException e) {
            fechar(con);
            throw new DataAccessException("Não foi possível iniciar a transação.", e);
        }
    }

    /** Confirma todas as alterações feitas desde o início. */
    public static void confirmar(Connection con) {
        try {
            con.commit();
        } catch (SQLException e) {
            throw new DataAccessException("Não foi possível confirmar a transação.", e);
        }
    }

    /** Desfaz todas as alterações feitas desde o início. Aceita null. */
    public static void desfazer(Connection con) {
        if (con == null) {
            return;
        }
        try {
            con.rollback();
        } catch (SQLException e) {
            // A transação já falhou; não há mais o que fazer com esta conexão.
        }
    }

    /** Religa o autocommit e devolve a conexão ao pool. Aceita null. */
    public static void fechar(Connection con) {
        if (con == null) {
            return;
        }
        try {
            con.setAutoCommit(true);
            con.close();
        } catch (SQLException e) {
            // Nada a fazer: a conexão será descartada pelo pool.
        }
    }
}