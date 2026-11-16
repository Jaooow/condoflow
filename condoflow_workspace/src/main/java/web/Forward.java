package web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**  encaminha a requisição para uma página (JSP) */
public class Forward implements Command {

   private final String pagina;

    public Forward(String pagina) {
    	this.pagina = pagina;
    }
    
	@Override
	public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.getRequestDispatcher(pagina).forward(request, response);
	}

}
