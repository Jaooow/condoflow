<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Disponibilidade de horários"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
	<form method="get" action="<c:url value='/reservas/disponibilidade'/>" class="mb-6 flex flex-wrap items-end gap-3">
	    <div>
	        <label for="areaId" class="rotulo">Área</label>
	        <select id="areaId" name="areaId" class="campo">
	            <c:forEach var="a" items="${areas}">
	                <option value="${a.id}" ${a.id == area.id ? 'selected' : ''}><c:out value="${a.nome}"/></option>
	            </c:forEach>
	        </select>
	    </div>
	    <div>
	        <label for="data" class="rotulo">Data</label>
	        <input type="date" id="data" name="data" class="campo" value="<c:out value='${data}'/>">
	    </div>
	    <button type="submit" class="btn-neutro">Ver horários</button>
	</form>

<c:choose>
<c:when test="${empty area}"><div class="cartao text-slate-500">Nenhuma área ativa cadastrada.</div></c:when>
<c:otherwise>
	<div class="cartao max-w-xl">
	    <h2 class="mb-3 font-medium text-slate-900"><c:out value="${area.nome}"/> em <c:out value="${data}"/></h2>
	    <ul class="divide-y divide-slate-100 text-sm">
	        <c:forEach var="f" items="${faixas}">
	            <li class="flex items-center justify-between py-2">
	                <span class="w-24 text-slate-600"><c:out value="${f.hora}"/>h às <c:out value="${f.hora + 1}"/>h</span>
	                <c:choose>
	                    <c:when test="${f.ocupada}"><span class="selo-vermelho">Ocupado</span><span class="ml-3 flex-1 truncate text-slate-500"><c:out value="${f.detalhe}"/></span></c:when>
	                    <c:otherwise><span class="selo-verde">Livre</span><span class="flex-1"></span></c:otherwise>
	                </c:choose>
	            </li>
	        </c:forEach>
	    </ul>
	    <a href="<c:url value='/reservas/nova'><c:param name='areaId' value='${area.id}'/><c:param name='data' value='${data}'/></c:url>" class="btn-primario mt-4">Reservar nesta data</a>
	</div>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
