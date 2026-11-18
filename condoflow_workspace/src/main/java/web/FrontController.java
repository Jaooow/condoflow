package web;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import web.financeiro.FinanceiroRotas;
import web.governanca.GovernancaRotas;
import web.nucleo.NucleoRotas;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(value = "/", loadOnStartup = 1)
public class FrontController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final Map<String, Command> rotas = new HashMap<>();

    @Override
    public void init() throws ServletException {
        List<Rotas> modulos = List.of(new NucleoRotas(), new FinanceiroRotas(), new GovernancaRotas());
        for (Rotas modulo : modulos) {
            modulo.registrar(rotas);
        }
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String chave = request.getMethod() + ":" + request.getServletPath();
        Command comando = rotas.get(chave);

        if (comando == null) {
            
            getServletContext().getNamedDispatcher("default").forward(request, response);
            return;
        }

        try {
            comando.execute(request, response);
        } catch (Exception e) {
            log("Erro ao executar a rota " + chave, e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}