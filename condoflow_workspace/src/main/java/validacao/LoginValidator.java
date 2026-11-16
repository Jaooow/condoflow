package validacao;

import java.util.LinkedHashMap;
import java.util.Map;


/** Valida os campos do formulário de login.*/
public class LoginValidator {
	public Map<String, String> validar(String email, String senha) {
        Map<String, String> erros = new LinkedHashMap<>();
	
        if (email == null || email.isBlank()) {
            erros.put("email", "Informe o e-mail.");
	    } else if (email.length() > 120 || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
	    	erros.put("email", "Informe um e-mail válido.");
	    }
	
	    if (senha == null || senha.isEmpty()) {
	    	erros.put("senha", "Informe a senha.");
	    }
	
	    return erros;
	}
}
