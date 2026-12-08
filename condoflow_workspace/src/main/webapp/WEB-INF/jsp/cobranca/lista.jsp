<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Cobranças"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
	<div class="mb-4 flex flex-wrap items-end gap-3">
	    <form method="get" action="<c:url value='/cobrancas'/>" class="flex flex-wrap items-end gap-3">
	        <div>
	            <label for="situacao" class="rotulo">Situação</label>
	            <select id="situacao" name="situacao" class="campo">
	                <option value="">Todas</option>
	                <option value="ABERTA" ${situacao == 'ABERTA' ? 'selected' : ''}>A vencer</option>
	                <option value="VENCIDA" ${situacao == 'VENCIDA' ? 'selected' : ''}>Vencidas</option>
	                <option value="PAGA" ${situacao == 'PAGA' ? 'selected' : ''}>Pagas</option>
	                <option value="CANCELADA" ${situacao == 'CANCELADA' ? 'selected' : ''}>Canceladas</option>
	            </select>
	        </div>
	        <div>
	            <label for="competencia" class="rotulo">Competência</label>
	            <input type="month" id="competencia" name="competencia" class="campo" value="<c:out value='${competencia}'/>">
	        </div>
	        <button type="submit" class="btn-neutro">Filtrar</button>
	    </form>
	    <a href="<c:url value='/cobrancas/lote'/>" class="btn-primario sm:ml-auto">Gerar cobranças do mês</a>
	</div>

<c:choose>
<c:when test="${empty cobrancas}"><div class="cartao text-slate-500">Nenhuma cobrança encontrada.</div></c:when>
<c:otherwise>
<p class="mb-2 text-xs text-slate-500">Mostrando até 300 cobranças. Valor atualizado inclui multa de 2% e juros de 1% ao mês.</p>
	<div class="tabela-wrap"><table class="tabela">
	    <thead><tr><th>Unidade</th><th>Tipo</th><th>Competência</th><th>Vencimento</th><th class="text-right">Valor</th><th class="text-right">Atualizado</th><th>Situação</th><th class="text-right">Ações</th></tr></thead>
	    <tbody>
	    <c:forEach var="cb" items="${cobrancas}">
	        <tr>
	            <td><c:out value="${cb.blocoNome}"/> - <c:out value="${cb.unidadeNumero}"/></td>
	            <td><c:out value="${cb.tipo}"/></td>
	            <td><c:out value="${cb.competenciaFmt}"/></td>
	            <td><c:out value="${cb.vencimentoFmt}"/></td>
	            <td class="text-right"><fmt:formatNumber value="${cb.valor}" type="currency"/></td>
	            <td class="text-right"><fmt:formatNumber value="${cb.valorAtualizado}" type="currency"/></td>
	            <td>
	                <c:choose>
	                    <c:when test="${cb.situacao == 'PAGA'}"><span class="selo-verde">Paga em <c:out value="${cb.dataPagamentoFmt}"/></span></c:when>
	                    <c:when test="${cb.situacao == 'VENCIDA'}"><span class="selo-vermelho">Vencida (<c:out value="${cb.diasAtraso}"/> dias)</span></c:when>
	                    <c:when test="${cb.situacao == 'CANCELADA'}"><span class="selo-cinza">Cancelada</span></c:when>
	                    <c:otherwise><span class="selo-amarelo">A vencer</span></c:otherwise>
	                </c:choose>
	            </td>
	            <td class="text-right">
	                <c:if test="${cb.status == 'ABERTA'}">
	                    <a class="link-acao mr-3" href="<c:url value='/cobrancas/baixar'><c:param name='id' value='${cb.id}'/></c:url>">Dar baixa</a>
	                    <form method="post" action="<c:url value='/cobrancas/cancelar'/>" class="inline" onsubmit="return confirm('Cancelar esta cobrança?');">
	                        <input type="hidden" name="id" value="${cb.id}">
	                        <button type="submit" class="text-sm font-medium text-red-600 hover:text-red-800">Cancelar</button>
	                    </form>
	                </c:if>
	            </td>
	        </tr>
	    </c:forEach>
	    </tbody>
	</table></div>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
