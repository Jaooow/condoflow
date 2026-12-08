<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Áreas comuns"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<c:if test="${sessionScope.usuarioLogado.perfil == 'SINDICO'}">
    <p class="mb-4"><a href="<c:url value='/areas/nova'/>" class="btn-primario">Nova área</a></p>
</c:if>
<c:choose>
<c:when test="${empty areas}"><div class="cartao text-slate-500">Nenhuma área cadastrada.</div></c:when>
<c:otherwise>
	<div class="tabela-wrap"><table class="tabela">
	    <thead><tr><th>Nome</th><th class="text-right">Capacidade</th><th class="text-right">Taxa de uso</th><th>Horário</th><th>Situação</th><th class="text-right">Ações</th></tr></thead>
	    <tbody>
	    <c:forEach var="a" items="${areas}">
	        <tr>
	            <td><c:out value="${a.nome}"/></td>
	            <td class="text-right"><c:out value="${a.capacidade}"/></td>
	            <td class="text-right"><fmt:formatNumber value="${a.taxaUso}" type="currency"/></td>
	            <td><c:out value="${a.horaAbertura}"/>h às <c:out value="${a.horaFechamento}"/>h</td>
	            <td><span class="${a.ativa ? 'selo-verde' : 'selo-cinza'}"><c:out value="${a.ativa ? 'Ativa' : 'Inativa'}"/></span></td>
	            <td class="text-right">
	                <c:if test="${a.ativa}">
	                    <a class="link-acao mr-3" href="<c:url value='/reservas/disponibilidade'><c:param name='areaId' value='${a.id}'/></c:url>">Horários</a>
	                </c:if>
	                <c:if test="${sessionScope.usuarioLogado.perfil == 'SINDICO'}">
	                    <a class="link-acao mr-3" href="<c:url value='/areas/editar'><c:param name='id' value='${a.id}'/></c:url>">Editar</a>
	                    <form method="post" action="<c:url value='/areas/excluir'/>" class="inline" onsubmit="return confirm('Excluir esta área?');">
	                        <input type="hidden" name="id" value="${a.id}">
	                        <button type="submit" class="text-sm font-medium text-red-600 hover:text-red-800">Excluir</button>
	                    </form>
	                </c:if>
	            </td>
	        </tr>
	    </c:forEach>
	    </tbody>
	</table></div>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
