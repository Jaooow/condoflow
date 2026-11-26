package persistencia;

import java.sql.Connection;
import java.sql.SQLException;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Fábrica de conexões. O pool é configurado no Tomcat (META-INF/context.xml)
 * e localizado aqui por JNDI.
 */
public class ConnectionFactory {

    private static final String NOME_JNDI = "java:comp/env/jdbc/condoflow";

    private static volatile DataSource dataSource;

    private ConnectionFactory() {
    }

    /** Localiza o DataSource por JNDI, se ainda não foi localizado. */
    public static synchronized void iniciar() {
        if (dataSource != null) {
            return;
        }
        try {
            Context contexto = new InitialContext();
            dataSource = (DataSource) contexto.lookup(NOME_JNDI);
        } catch (NamingException e) {
            throw new DataAccessException("DataSource JNDI não encontrado: " + NOME_JNDI, e);
        }
    }

    /** Empresta uma conexão do pool. Quem chama deve fechá-la (try-with-resources). */
    public static Connection getConnection() {
        if (dataSource == null) {
            iniciar();
        }
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            throw new DataAccessException("Não foi possível obter uma conexão com o banco de dados.", e);
        }
    }

    /** O pool pertence ao Tomcat: aqui só soltamos a referência. */
    public static synchronized void encerrar() {
        dataSource = null;
    }
}