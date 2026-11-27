package servico;

import modelo.Condominio;
import persistencia.CondominioDAO;

/** Regras de negócio do cadastro do condomínio. */
public class CondominioService {

    private final CondominioDAO condominioDAO = new CondominioDAO();

    public Condominio buscar(int id) {
        return condominioDAO.buscarPorId(id);
    }

    /** Atualiza o condomínio de quem está logado (o id vem da sessão, nunca do formulário). */
    public void salvar(Condominio condominio, int condominioId) {
        condominio.setId(condominioId);
        condominio.setCnpj(formatarCnpj(condominio.getCnpj()));
        // CNPJ (dígitos verificadores), município e duplicidade são conferidos pela procedure
        condominioDAO.atualizar(condominio);
    }

    /** "11222333000181" -> "11.222.333/0001-81"; vazio vira null (campo opcional). */
    private String formatarCnpj(String cnpj) {
        if (cnpj == null || cnpj.isBlank()) {
            return null;
        }
        String d = cnpj.replaceAll("\\D", "");
        return d.substring(0, 2) + "." + d.substring(2, 5) + "." + d.substring(5, 8) + "/"
                + d.substring(8, 12) + "-" + d.substring(12);
    }
}
