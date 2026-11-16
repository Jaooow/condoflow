package web.listener;

import persistencia.ConnectionFactory;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class ContextoListener implements ServletContextListener{
	@Override
    public void contextInitialized(ServletContextEvent evento) {
        ConnectionFactory.iniciar();
        evento.getServletContext().log("CondoFlow: pool de conexões iniciado.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        ConnectionFactory.encerrar();
        evento.getServletContext().log("CondoFlow: pool de conexões encerrado.");
    }
}
