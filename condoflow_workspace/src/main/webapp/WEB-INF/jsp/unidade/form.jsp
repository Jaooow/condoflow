<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Unidade"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<c:if test="${not empty erros.geral}"><div class="alerta-erro"><c:out value="${erros.geral}"/></div></c:if>
<c:choose>
<c:when test="${empty blocos}">
    <div class="cartao max-w-lg">
        <p class="mb-3 text-slate-600">Cadastre um bloco antes de criar unidades.</p>
        <a href="<c:url value='/blocos/novo'/>" class="btn-primario">Novo bloco</a>
    </div>
</c:when>
<c:otherwise>
	<form method="post" action="<c:url value='/unidades/salvar'/>" novalidate class="cartao max-w-lg space-y-4">
	    <input type="hidden" name="id" value="${unidade.id}">
	    <div>
	        <label for="blocoId" class="rotulo">Bloco</label>
	        <select id="blocoId" name="blocoId" class="campo">
	            <option value="0">Selecione...</option>
	            <c:forEach var="b" items="${blocos}">
	                <option value="${b.id}" ${b.id == unidade.blocoId ? 'selected' : ''}><c:out value="${b.nome}"/></option>
	            </c:forEach>
	        </select>
	        <c:if test="${not empty erros.blocoId}"><p class="campo-erro"><c:out value="${erros.blocoId}"/></p></c:if>
	    </div>
	    <div>
	        <label for="numero" class="rotulo">Número</label>
	        <input type="text" id="numero" name="numero" maxlength="10" class="campo" value="<c:out value='${unidade.numero}'/>">
	        <c:if test="${not empty erros.numero}"><p class="campo-erro"><c:out value="${erros.numero}"/></p></c:if>
	    </div>
	    <div class="flex gap-3">
	        <button type="submit" class="btn-primario">Salvar</button>
	        <a href="<c:url value='/unidades'/>" class="btn-neutro">Cancelar</a>
	    </div>
	</form>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
