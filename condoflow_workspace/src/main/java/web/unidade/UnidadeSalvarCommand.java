package web.unidade;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.Unidade;
import modelo.Usuario;
import servico.BlocoService;
import servico.RegraNegocioException;
import servico.UnidadeService;
import validacao.UnidadeValidator;
import web.Command;
import web.Parametros;
import web.Sessao;

/** POST /unidades/salvar: valida, grava e redireciona (PRG). */
public class UnidadeSalvarCommand implements Command {

    private final UnidadeValidator validator = new UnidadeValidator();
    private final UnidadeService unidadeService = new UnidadeService();
    private final BlocoService blocoService = new BlocoService();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Usuario usuario = Sessao.usuarioLogado(request);

        String numero = request.getParameter("numero");
        numero = (numero == null) ? "" : numero.trim();

        Unidade unidade = new Unidade();
        unidade.setId(Parametros.inteiro(request, "id"));
        unidade.setBlocoId(Parametros.inteiro(request, "blocoId"));
        unidade.setNumero(numero);

        Map<String, String> erros = validator.validar(unidade.getBlocoId(), numero);

        if (erros.isEmpty()) {
            try {
                unidadeService.salvar(unidade, usuario.getCondominioId());
                Sessao.avisar(request, "Unidade salva com sucesso.");
                response.sendRedirect(request.getContextPath() + "/unidades"); // PRG
                return;
            } catch (RegraNegocioException e) {
                erros.put("geral", e.getMessage());
            }
        }

        // Falhou: mostra o formulário de novo, com as mensagens
        request.setAttribute("erros", erros);
        request.setAttribute("unidade", unidade);
        request.setAttribute("blocos", blocoService.listar(usuario.getCondominioId()));
        request.getRequestDispatcher("/WEB-INF/jsp/unidade/form.jsp").forward(request, response);
    }
}