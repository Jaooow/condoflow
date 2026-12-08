<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Nova reserva"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<c:if test="${not empty erros.geral}"><div class="alerta-erro"><c:out value="${erros.geral}"/></div></c:if>
<c:choose>
<c:when test="${empty areas}"><div class="cartao text-slate-500">Não há áreas ativas para reservar.</div></c:when>
<c:when test="${empty unidades}"><div class="cartao text-slate-500">Você não está vinculado a nenhuma unidade. Peça ao síndico para vincular seu usuário.</div></c:when>
<c:otherwise>
	<form method="post" action="<c:url value='/reservas/salvar'/>" novalidate class="cartao max-w-lg space-y-4">
	    <div>
	        <label for="areaId" class="rotulo">Área</label>
	        <select id="areaId" name="areaId" class="campo">
	            <option value="0">Selecione...</option>
	            <c:forEach var="a" items="${areas}">
	                <option value="${a.id}" ${a.id == areaId ? 'selected' : ''}>
	                    <c:out value="${a.nome}"/> (<c:out value="${a.horaAbertura}"/>h-<c:out value="${a.horaFechamento}"/>h)
	                </option>
	            </c:forEach>
	        </select>
	        <c:if test="${not empty erros.areaId}"><p class="campo-erro"><c:out value="${erros.areaId}"/></p></c:if>
	    </div>
	    <div>
	        <label for="unidadeId" class="rotulo">Unidade</label>
	        <select id="unidadeId" name="unidadeId" class="campo">
	            <option value="0">Selecione...</option>
	            <c:forEach var="u" items="${unidades}">
	                <option value="${u.id}" ${u.id == unidadeId ? 'selected' : ''}><c:out value="${u.blocoNome}"/> - <c:out value="${u.numero}"/></option>
	            </c:forEach>
	        </select>
	        <c:if test="${not empty erros.unidadeId}"><p class="campo-erro"><c:out value="${erros.unidadeId}"/></p></c:if>
	    </div>
	    <div>
	        <label for="data" class="rotulo">Data</label>
	        <input type="date" id="data" name="data" class="campo" value="<c:out value='${data}'/>">
	        <c:if test="${not empty erros.data}"><p class="campo-erro"><c:out value="${erros.data}"/></p></c:if>
	    </div>
	    <div class="grid gap-4 sm:grid-cols-2">
	        <div>
	            <label for="horaInicio" class="rotulo">Início (hora)</label>
	            <input type="number" id="horaInicio" name="horaInicio" min="0" max="23" class="campo" value="<c:out value='${horaInicio}'/>">
	            <c:if test="${not empty erros.horaInicio}"><p class="campo-erro"><c:out value="${erros.horaInicio}"/></p></c:if>
	        </div>
	        <div>
	            <label for="horaFim" class="rotulo">Fim (hora)</label>
	            <input type="number" id="horaFim" name="horaFim" min="1" max="24" class="campo" value="<c:out value='${horaFim}'/>">
	            <c:if test="${not empty erros.horaFim}"><p class="campo-erro"><c:out value="${erros.horaFim}"/></p></c:if>
	        </div>
	    </div>
	    <p class="text-xs text-slate-500">Áreas com taxa de uso geram uma cobrança automática para a unidade.</p>
	    <div class="flex gap-3">
	        <button type="submit" class="btn-primario">Reservar</button>
	        <a href="<c:url value='/reservas'/>" class="btn-neutro">Cancelar</a>
	    </div>
	</form>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
