<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Reservas"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<p class="mb-4"><a href="<c:url value='/reservas/nova'/>" class="btn-primario">Nova reserva</a></p>
<c:choose>
<c:when test="${empty reservas}"><div class="cartao text-slate-500">Nenhuma reserva futura.</div></c:when>
<c:otherwise>
	<div class="tabela-wrap"><table class="tabela">
	    <thead><tr><th>Data</th><th>Horário</th><th>Área</th><th>Unidade</th><th>Reservado por</th><th class="text-right">Ações</th></tr></thead>
	    <tbody>
	    <c:forEach var="r" items="${reservas}">
	        <tr>
	            <td><c:out value="${r.dataFmt}"/></td>
	            <td><c:out value="${r.horaInicio}"/>h às <c:out value="${r.horaFim}"/>h</td>
	            <td><c:out value="${r.areaNome}"/></td>
	            <td><c:out value="${r.blocoNome}"/> - <c:out value="${r.unidadeNumero}"/></td>
	            <td><c:out value="${r.usuarioNome}"/></td>
	            <td class="text-right">
	                <form method="post" action="<c:url value='/reservas/cancelar'/>" class="inline" onsubmit="return confirm('Cancelar esta reserva?');">
	                    <input type="hidden" name="id" value="${r.id}">
	                    <button type="submit" class="text-sm font-medium text-red-600 hover:text-red-800">Cancelar</button>
	                </form>
	            </td>
	        </tr>
	    </c:forEach>
	    </tbody>
	</table></div>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
