package web.nucleo;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Condominio;
import modelo.Usuario;
import servico.CondominioService;
import servico.RegraNegocioException;
import validacao.CondominioValidator;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /condominio/salvar: valida, grava e redireciona (PRG). */
public class CondominioSalvarCommand implements Command {

    private final CondominioValidator validator = new CondominioValidator();
    private final CondominioService condominioService = new CondominioService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        Condominio condominio = new Condominio();
        condominio.setNome(Parametros.texto(request, "nome"));
        condominio.setCnpj(Parametros.texto(request, "cnpj"));
        condominio.setEndereco(Parametros.texto(request, "endereco"));
        condominio.setMunicipioId(Parametros.inteiro(request, "municipioId"));
        condominio.setRegiaoId(Parametros.inteiro(request, "regiaoId"));
        condominio.setUfId(Parametros.inteiro(request, "ufId"));

        Map<String, String> erros = validator.validar(condominio.getNome(), condominio.getCnpj(),
                condominio.getEndereco(), condominio.getMunicipioId());

        if (erros.isEmpty()) {
            try {
                condominioService.salvar(condominio, usuario.getCondominioId()); // id sempre da sessão
                Sessao.avisar(request, "Dados do condomínio salvos com sucesso.");
                response.sendRedirect(request.getContextPath() + "/condominio");
                return;
            } catch (RegraNegocioException e) {
                erros.put("geral", e.getMessage());
            }
        }

        request.setAttribute("erros", erros);
        request.setAttribute("condominio", condominio);
        CondominioFormCommand.preencherListas(request, condominio.getRegiaoId(), condominio.getUfId());
        request.getRequestDispatcher("/WEB-INF/jsp/condominio/form.jsp").forward(request, response);
    }
}
