package persistencia;

import java.sql.Connection;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class ConnectionFactory {
	private static final String URL = "jdbc:mysql://localhost:3306/condoflow";
    private static final String USUARIO = "condoflow";
    private static final String SENHA = "condoflow123";

    private static volatile HikariDataSource dataSource;

    private ConnectionFactory() {
    }

    /** Cria o pool, se ainda não existir. */
    public static synchronized void iniciar() {
        if (dataSource != null) {
            return;
        }
        HikariConfig config = new HikariConfig();
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setJdbcUrl(URL);
        config.setUsername(USUARIO);
        config.setPassword(SENHA);
        config.setPoolName("condoflow-pool");
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        dataSource = new HikariDataSource(config);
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

    /** Fecha o pool. Será chamado quando a aplicação parar. */
    public static synchronized void encerrar() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }
}
