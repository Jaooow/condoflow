<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Gerar cobranças do mês"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<c:if test="${not empty erros.geral}"><div class="alerta-erro"><c:out value="${erros.geral}"/></div></c:if>
	<form method="post" action="<c:url value='/cobrancas/lote/gerar'/>" novalidate class="cartao max-w-lg space-y-4">
	    <p class="text-sm text-slate-500">Gera uma cobrança de condomínio para cada unidade. Se o mês já foi gerado, nada é duplicado e o sistema avisa.</p>
	    <div>
	        <label for="competencia" class="rotulo">Competência</label>
	        <input type="month" id="competencia" name="competencia" class="campo" value="<c:out value='${competencia}'/>">
	        <c:if test="${not empty erros.competencia}"><p class="campo-erro"><c:out value="${erros.competencia}"/></p></c:if>
	    </div>
	    <div>
	        <label for="valor" class="rotulo">Valor por unidade (R$)</label>
	        <input type="text" id="valor" name="valor" inputmode="decimal" class="campo" value="<c:out value='${valor}'/>">
	        <c:if test="${not empty erros.valor}"><p class="campo-erro"><c:out value="${erros.valor}"/></p></c:if>
	    </div>
	    <div>
	        <label for="vencimento" class="rotulo">Vencimento</label>
	        <input type="date" id="vencimento" name="vencimento" class="campo" value="<c:out value='${vencimento}'/>">
	        <c:if test="${not empty erros.vencimento}"><p class="campo-erro"><c:out value="${erros.vencimento}"/></p></c:if>
	    </div>
	    <div>
	        <label for="descricao" class="rotulo">Descrição</label>
	        <input type="text" id="descricao" name="descricao" maxlength="100" class="campo" value="<c:out value='${descricao}'/>">
	        <c:if test="${not empty erros.descricao}"><p class="campo-erro"><c:out value="${erros.descricao}"/></p></c:if>
	    </div>
	    <div class="flex gap-3">
	        <button type="submit" class="btn-primario">Gerar</button>
	        <a href="<c:url value='/cobrancas'/>" class="btn-neutro">Cancelar</a>
	    </div>
	</form>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
