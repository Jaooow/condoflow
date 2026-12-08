<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Blocos"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<p class="mb-4"><a href="<c:url value='/blocos/novo'/>" class="btn-primario">Novo bloco</a></p>
<c:choose>
<c:when test="${empty blocos}"><div class="cartao text-slate-500">Nenhum bloco cadastrado.</div></c:when>
<c:otherwise>
	<div class="tabela-wrap"><table class="tabela">
	    <thead><tr><th>Nome</th><th class="text-right">Ações</th></tr></thead>
	    <tbody>
	    <c:forEach var="b" items="${blocos}">
	        <tr>
	            <td><c:out value="${b.nome}"/></td>
	            <td class="text-right">
	                <a class="link-acao mr-3" href="<c:url value='/blocos/editar'><c:param name='id' value='${b.id}'/></c:url>">Editar</a>
	                <form method="post" action="<c:url value='/blocos/excluir'/>" class="inline" onsubmit="return confirm('Excluir este bloco?');">
	                    <input type="hidden" name="id" value="${b.id}">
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
