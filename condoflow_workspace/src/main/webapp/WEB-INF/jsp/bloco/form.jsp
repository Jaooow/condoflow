<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Bloco"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<c:if test="${not empty erros.geral}"><div class="alerta-erro"><c:out value="${erros.geral}"/></div></c:if>
	<form method="post" action="<c:url value='/blocos/salvar'/>" novalidate class="cartao max-w-lg space-y-4">
	    <input type="hidden" name="id" value="${bloco.id}">
	    <div>
	        <label for="nome" class="rotulo">Nome</label>
	        <input type="text" id="nome" name="nome" maxlength="50" class="campo" value="<c:out value='${bloco.nome}'/>">
	        <c:if test="${not empty erros.nome}"><p class="campo-erro"><c:out value="${erros.nome}"/></p></c:if>
	    </div>
	    <div class="flex gap-3">
	        <button type="submit" class="btn-primario">Salvar</button>
	        <a href="<c:url value='/blocos'/>" class="btn-neutro">Cancelar</a>
	    </div>
	</form>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
