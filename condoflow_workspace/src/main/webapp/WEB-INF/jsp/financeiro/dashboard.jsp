<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Painel financeiro"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
	<p class="-mt-4 mb-6 text-sm text-slate-500">
	    <c:out value="${painel.condominioNome}"/> · <c:out value="${painel.municipio}"/>/<c:out value="${painel.ufSigla}"/> · Região <c:out value="${painel.regiaoNome}"/>
	</p>
	
	<div class="mb-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
	    <div class="cartao"><p class="text-sm text-slate-500">Total emitido</p>
	        <p class="text-2xl font-semibold"><fmt:formatNumber value="${painel.totalEmitido}" type="currency"/></p></div>
	    <div class="cartao"><p class="text-sm text-slate-500">Recebido</p>
	        <p class="text-2xl font-semibold text-emerald-700"><fmt:formatNumber value="${painel.totalRecebido}" type="currency"/></p></div>
	    <div class="cartao"><p class="text-sm text-slate-500">A vencer</p>
	        <p class="text-2xl font-semibold text-amber-600"><fmt:formatNumber value="${painel.totalEmAberto}" type="currency"/></p></div>
	    <div class="cartao"><p class="text-sm text-slate-500">Vencido (com multa e juros)</p>
	        <p class="text-2xl font-semibold text-red-700"><fmt:formatNumber value="${painel.totalVencido}" type="currency"/></p>
	        <p class="mt-1 text-xs text-slate-500"><c:out value="${painel.qtdeVencidas}"/> cobranças · <c:out value="${painel.unidadesInadimplentes}"/> unidades</p></div>
	</div>
	
	<div class="mb-8 cartao">
	    <h2 class="mb-4 font-medium text-slate-900">% de inadimplência: seu condomínio × média da UF × média da região</h2>
	    <div class="space-y-4">
	        <div>
	            <div class="mb-1 flex justify-between text-sm"><span>Este condomínio</span><span class="font-medium"><fmt:formatNumber value="${painel.percInadimplencia}" pattern="0.0"/>%</span></div>
	            <div class="h-3 rounded-full bg-slate-100"><div class="h-3 rounded-full bg-indigo-600" style="width: <c:out value='${painel.percInadimplencia}'/>%"></div></div>
	        </div>
	        <div>
	            <div class="mb-1 flex justify-between text-sm"><span>Média da UF (<c:out value="${painel.ufSigla}"/>)</span><span class="font-medium"><fmt:formatNumber value="${painel.percMediaUf}" pattern="0.0"/>%</span></div>
	            <div class="h-3 rounded-full bg-slate-100"><div class="h-3 rounded-full bg-sky-500" style="width: <c:out value='${painel.percMediaUf}'/>%"></div></div>
	        </div>
	        <div>
	            <div class="mb-1 flex justify-between text-sm"><span>Média da região <c:out value="${painel.regiaoNome}"/></span><span class="font-medium"><fmt:formatNumber value="${painel.percMediaRegiao}" pattern="0.0"/>%</span></div>
	            <div class="h-3 rounded-full bg-slate-100"><div class="h-3 rounded-full bg-slate-500" style="width: <c:out value='${painel.percMediaRegiao}'/>%"></div></div>
	        </div>
	    </div>
	</div>
	
	<div class="cartao">
	    <div class="mb-4 flex flex-wrap items-center justify-between gap-3">
	        <h2 class="font-medium text-slate-900">Ranking de inadimplência por UF</h2>
	        <c:if test="${sessionScope.usuarioLogado.perfil == 'SINDICO'}">
	            <form method="post" action="<c:url value='/financeiro/dashboard/atualizar'/>">
	                <button type="submit" class="btn-neutro">Atualizar painel</button>
	            </form>
	        </c:if>
	    </div>
	    <p class="mb-3 text-xs text-slate-500">Dados da view materializada <code>mv_inadimplencia_uf</code> (atualizada sob demanda), cruzando os condomínios com a base do IBGE.</p>
	    <div class="space-y-2">
	        <c:forEach var="l" items="${painel.ranking}">
	            <div class="flex items-center gap-3 text-sm">
	                <span class="w-8 font-medium ${l.sigla == painel.ufSigla ? 'text-indigo-700' : 'text-slate-600'}"><c:out value="${l.sigla}"/></span>
	                <div class="h-2.5 flex-1 rounded-full bg-slate-100">
	                    <div class="h-2.5 rounded-full ${l.sigla == painel.ufSigla ? 'bg-indigo-600' : 'bg-slate-400'}" style="width: <c:out value='${l.percentual}'/>%"></div>
	                </div>
	                <span class="w-14 text-right"><fmt:formatNumber value="${l.percentual}" pattern="0.0"/>%</span>
	                <span class="hidden w-28 text-right text-xs text-slate-400 sm:inline"><c:out value="${l.condominios}"/> condomínio(s)</span>
	            </div>
	        </c:forEach>
	    </div>
	</div>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
