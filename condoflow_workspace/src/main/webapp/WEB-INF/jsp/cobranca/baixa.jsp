<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Dar baixa na cobrança"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<c:if test="${not empty erros.geral}"><div class="alerta-erro"><c:out value="${erros.geral}"/></div></c:if>
	<div class="cartao mb-4 max-w-lg">
	    <dl class="grid grid-cols-2 gap-y-2 text-sm">
	        <dt class="text-slate-500">Unidade</dt><dd><c:out value="${cobranca.blocoNome}"/> - <c:out value="${cobranca.unidadeNumero}"/></dd>
	        <dt class="text-slate-500">Descrição</dt><dd><c:out value="${cobranca.descricao}"/></dd>
	        <dt class="text-slate-500">Vencimento</dt><dd><c:out value="${cobranca.vencimentoFmt}"/></dd>
	        <dt class="text-slate-500">Valor original</dt><dd><fmt:formatNumber value="${cobranca.valor}" type="currency"/></dd>
	        <dt class="text-slate-500">Valor atualizado hoje</dt><dd class="font-semibold"><fmt:formatNumber value="${cobranca.valorAtualizado}" type="currency"/></dd>
	    </dl>
	</div>
	<form method="post" action="<c:url value='/cobrancas/baixar'/>" novalidate class="cartao max-w-lg space-y-4">
	    <input type="hidden" name="id" value="${cobranca.id}">
	    <div>
	        <label for="valorPago" class="rotulo">Valor pago (R$)</label>
	        <input type="text" id="valorPago" name="valorPago" inputmode="decimal" class="campo" value="<c:out value='${valorPago}'/>">
	        <c:if test="${not empty erros.valorPago}"><p class="campo-erro"><c:out value="${erros.valorPago}"/></p></c:if>
	    </div>
	    <div>
	        <label for="dataPagamento" class="rotulo">Data do pagamento</label>
	        <input type="date" id="dataPagamento" name="dataPagamento" class="campo" value="<c:out value='${dataPagamento}'/>">
	        <c:if test="${not empty erros.dataPagamento}"><p class="campo-erro"><c:out value="${erros.dataPagamento}"/></p></c:if>
	    </div>
	    <div class="flex gap-3">
	        <button type="submit" class="btn-primario">Confirmar pagamento</button>
	        <a href="<c:url value='/cobrancas'/>" class="btn-neutro">Voltar</a>
	    </div>
	</form>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
