<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Área comum"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<c:if test="${not empty erros.geral}"><div class="alerta-erro"><c:out value="${erros.geral}"/></div></c:if>
	<form method="post" action="<c:url value='/areas/salvar'/>" novalidate class="cartao max-w-lg space-y-4">
	    <input type="hidden" name="id" value="${area.id}">
	    <div>
	        <label for="nome" class="rotulo">Nome</label>
	        <input type="text" id="nome" name="nome" maxlength="60" class="campo" value="<c:out value='${area.nome}'/>">
	        <c:if test="${not empty erros.nome}"><p class="campo-erro"><c:out value="${erros.nome}"/></p></c:if>
	    </div>
	    <div class="grid gap-4 sm:grid-cols-2">
	        <div>
	            <label for="capacidade" class="rotulo">Capacidade (pessoas)</label>
	            <input type="number" id="capacidade" name="capacidade" min="1" class="campo" value="${area.capacidade == 0 ? '' : area.capacidade}">
	            <c:if test="${not empty erros.capacidade}"><p class="campo-erro"><c:out value="${erros.capacidade}"/></p></c:if>
	        </div>
	        <div>
	            <label for="taxaUso" class="rotulo">Taxa de uso (R$)</label>
	            <input type="text" id="taxaUso" name="taxaUso" inputmode="decimal" class="campo" value="<c:out value='${area.taxaUso}'/>">
	            <c:if test="${not empty erros.taxaUso}"><p class="campo-erro"><c:out value="${erros.taxaUso}"/></p></c:if>
	        </div>
	        <div>
	            <label for="horaAbertura" class="rotulo">Abre às (hora)</label>
	            <input type="number" id="horaAbertura" name="horaAbertura" min="0" max="23" class="campo" value="${area.id == 0 && area.horaAbertura == 0 ? 8 : area.horaAbertura}">
	            <c:if test="${not empty erros.horaAbertura}"><p class="campo-erro"><c:out value="${erros.horaAbertura}"/></p></c:if>
	        </div>
	        <div>
	            <label for="horaFechamento" class="rotulo">Fecha às (hora)</label>
	            <input type="number" id="horaFechamento" name="horaFechamento" min="1" max="24" class="campo" value="${area.horaFechamento == 0 ? 22 : area.horaFechamento}">
	            <c:if test="${not empty erros.horaFechamento}"><p class="campo-erro"><c:out value="${erros.horaFechamento}"/></p></c:if>
	        </div>
	    </div>
	    <label class="flex items-center gap-2 text-sm text-slate-600">
	        <input type="checkbox" name="ativa" class="rounded border-slate-300" ${area.id == 0 || area.ativa ? 'checked' : ''}>
	        Ativa (disponível para reservas)
	    </label>
	    <div class="flex gap-3">
	        <button type="submit" class="btn-primario">Salvar</button>
	        <a href="<c:url value='/areas'/>" class="btn-neutro">Cancelar</a>
	    </div>
	</form>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
