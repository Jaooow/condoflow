<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Inadimplência por unidade"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
	<c:choose>
	<c:when test="${empty inadimplentes}"><div class="cartao text-slate-500">Nenhuma unidade inadimplente. 🎉</div></c:when>
	<c:otherwise>
	<p class="mb-2 text-xs text-slate-500">Ordenado pelo maior valor atualizado (multa de 2% + juros de 1% ao mês, calculados no banco).</p>
	<div class="tabela-wrap"><table class="tabela">
	    <thead><tr><th>Unidade</th><th>Moradores</th><th class="text-right">Vencidas</th><th class="text-right">Maior atraso</th><th class="text-right">Valor original</th><th class="text-right">Valor atualizado</th></tr></thead>
	    <tbody>
	    <c:forEach var="i" items="${inadimplentes}">
	        <tr>
	            <td><c:out value="${i.blocoNome}"/> - <c:out value="${i.unidadeNumero}"/></td>
	            <td class="max-w-xs truncate"><c:out value="${i.moradores}"/></td>
	            <td class="text-right"><c:out value="${i.qtdeVencidas}"/></td>
	            <td class="text-right"><c:out value="${i.maiorAtraso}"/> dias</td>
	            <td class="text-right"><fmt:formatNumber value="${i.valorOriginal}" type="currency"/></td>
	            <td class="text-right font-semibold text-red-700"><fmt:formatNumber value="${i.valorAtualizado}" type="currency"/></td>
	        </tr>
	    </c:forEach>
	    </tbody>
	</table></div>
	</c:otherwise>
	</c:choose>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
