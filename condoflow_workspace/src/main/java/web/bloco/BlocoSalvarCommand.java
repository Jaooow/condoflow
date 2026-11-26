package web.bloco;

import java.util.Map;

import modelo.Bloco;
import modelo.Usuario;
import servico.BlocoService;
import servico.RegraNegocioException;
import validacao.BlocoValidator;
import web.Command;
import web.Parametros;
import web.Sessao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** POST /blocos/salvar: valida, grava e redireciona (PRG). */
public class BlocoSalvarCommand implements Command {

    private final BlocoValidator validator = new BlocoValidator();
    private final BlocoService blocoService = new BlocoService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        String nome = request.getParameter("nome");
        nome = (nome == null) ? "" : nome.trim();

        Bloco bloco = new Bloco();
        bloco.setId(Parametros.inteiro(request, "id"));
        bloco.setCondominioId(usuario.getCondominioId()); // sempre da sessão, nunca do formulário
        bloco.setNome(nome);

        Map<String, String> erros = validator.validar(nome);

        if (erros.isEmpty()) {
            try {
                blocoService.salvar(bloco);
                Sessao.avisar(request, "Bloco salvo com sucesso.");
                response.sendRedirect(request.getContextPath() + "/blocos");
                return;
            } catch (RegraNegocioException e) {
                erros.put("geral", e.getMessage());
            }
        }

        // Falhou: mostra o formulário de novo, com as mensagens
        request.setAttribute("erros", erros);
        request.setAttribute("bloco", bloco);
        request.getRequestDispatcher("/WEB-INF/jsp/bloco/form.jsp").forward(request, response);
    }
}