<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Unidades"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<p class="mb-4"><a href="<c:url value='/unidades/novo'/>" class="btn-primario">Nova unidade</a></p>
<c:choose>
<c:when test="${empty unidades}"><div class="cartao text-slate-500">Nenhuma unidade cadastrada.</div></c:when>
<c:otherwise>
	<div class="tabela-wrap"><table class="tabela">
	    <thead><tr><th>Bloco</th><th>Número</th><th class="text-right">Ações</th></tr></thead>
	    <tbody>
	    <c:forEach var="u" items="${unidades}">
	        <tr>
	            <td><c:out value="${u.blocoNome}"/></td>
	            <td><c:out value="${u.numero}"/></td>
	            <td class="text-right">
	                <a class="link-acao mr-3" href="<c:url value='/unidades/moradores'><c:param name='id' value='${u.id}'/></c:url>">Moradores</a>
	                <a class="link-acao mr-3" href="<c:url value='/unidades/editar'><c:param name='id' value='${u.id}'/></c:url>">Editar</a>
	                <form method="post" action="<c:url value='/unidades/excluir'/>" class="inline" onsubmit="return confirm('Excluir esta unidade?');">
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
