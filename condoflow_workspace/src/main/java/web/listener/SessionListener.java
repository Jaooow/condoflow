package web.listener;

import modelo.Usuario;
import web.Sessao;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

/**
 * Acompanha o ciclo de vida das sessões para saber quem está online: o usuário
 * entra no registro quando o login grava o atributo na sessão e sai quando o
 * atributo é removido ou a sessão termina (logout ou expiração).
 */
@WebListener
public class SessionListener implements HttpSessionAttributeListener, HttpSessionListener {

    @Override
    public void attributeAdded(HttpSessionBindingEvent evento) {
        if (Sessao.USUARIO_LOGADO.equals(evento.getName())) {
            UsuariosOnline.entrar(evento.getSession().getId(), (Usuario) evento.getValue());
        }
    }

    @Override
    public void attributeReplaced(HttpSessionBindingEvent evento) {
        if (Sessao.USUARIO_LOGADO.equals(evento.getName())) {
            // getValue() traz o valor ANTIGO; o novo está na sessão
            Usuario atual = (Usuario) evento.getSession().getAttribute(Sessao.USUARIO_LOGADO);
            UsuariosOnline.entrar(evento.getSession().getId(), atual);
        }
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent evento) {
        if (Sessao.USUARIO_LOGADO.equals(evento.getName())) {
            UsuariosOnline.sair(evento.getSession().getId());
        }
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent evento) {
        UsuariosOnline.sair(evento.getSession().getId());
    }
}