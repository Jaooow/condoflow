<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Usuários"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<p class="mb-4"><a href="<c:url value='/usuarios/novo'/>" class="btn-primario">Novo usuário</a></p>
<c:choose>
<c:when test="${empty usuarios}"><div class="cartao text-slate-500">Nenhum usuário cadastrado.</div></c:when>
<c:otherwise>
<div class="tabela-wrap"><table class="tabela">
    <thead><tr><th>Nome</th><th>E-mail</th><th>Perfil</th><th>Situação</th><th class="text-right">Ações</th></tr></thead>
    <tbody>
    <c:forEach var="u" items="${usuarios}">
        <tr>
            <td><c:out value="${u.nome}"/></td>
            <td><c:out value="${u.email}"/></td>
            <td><c:out value="${u.perfil.rotulo}"/></td>
            <td><span class="${u.ativo ? 'selo-verde' : 'selo-cinza'}"><c:out value="${u.ativo ? 'Ativo' : 'Inativo'}"/></span></td>
            <td class="text-right">
                <a class="link-acao mr-3" href="<c:url value='/usuarios/editar'><c:param name='id' value='${u.id}'/></c:url>">Editar</a>
                <form method="post" action="<c:url value='/usuarios/excluir'/>" class="inline" onsubmit="return confirm('Excluir este usuário?');">
                    <input type="hidden" name="id" value="${u.id}">
                    <button type="submit" class="text-sm font-medium text-red-600 hover:text-red-800">Excluir</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table></div>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
