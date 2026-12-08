package validacao;

import java.util.LinkedHashMap;
import java.util.Map;

import modelo.Perfil;

/** Valida os campos do formulário de usuário. Retorna campo -> mensagem de erro. */
public class UsuarioValidator {

    public Map<String, String> validar(String nome, String email, String perfil, String senha, boolean novo) {
        Map<String, String> erros = new LinkedHashMap<>();

        if (nome == null || nome.isBlank()) {
            erros.put("nome", "Informe o nome.");
        } else if (nome.length() > 100) {
            erros.put("nome", "O nome pode ter no máximo 100 caracteres.");
        }

        if (email == null || email.isBlank()) {
            erros.put("email", "Informe o e-mail.");
        } else if (email.length() > 120 || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            erros.put("email", "Informe um e-mail válido.");
        }

        if (!perfilValido(perfil)) {
            erros.put("perfil", "Selecione o perfil.");
        }

        boolean informouSenha = senha != null && !senha.isEmpty();
        if (novo && !informouSenha) {
            erros.put("senha", "Informe a senha.");
        } else if (informouSenha && (senha.length() < 6 || senha.length() > 100)) {
            erros.put("senha", "A senha deve ter entre 6 e 100 caracteres.");
        }

        return erros;
    }

    private boolean perfilValido(String perfil) {
        for (Perfil p : Perfil.doCondominio()) {
            if (p.name().equals(perfil)) {
                return true;
            }
        }
        return false;
    }
}