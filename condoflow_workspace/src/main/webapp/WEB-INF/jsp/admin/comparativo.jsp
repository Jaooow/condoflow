<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Comparativo entre condomínios"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<p class="-mt-4 mb-6 text-sm text-slate-500">Visão do administrador do sistema (somente leitura): todos os condomínios da base, com UF e região do IBGE.</p>

<div class="mb-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
    <div class="cartao"><p class="text-sm text-slate-500">Condomínios</p>
        <p class="text-2xl font-semibold"><c:out value="${comparativo.condominios.size()}"/></p></div>
    <div class="cartao"><p class="text-sm text-slate-500">Total emitido</p>
        <p class="text-2xl font-semibold"><fmt:formatNumber value="${comparativo.totalEmitido}" type="currency"/></p></div>
    <div class="cartao"><p class="text-sm text-slate-500">Recebido</p>
        <p class="text-2xl font-semibold text-emerald-700"><fmt:formatNumber value="${comparativo.totalRecebido}" type="currency"/></p></div>
    <div class="cartao"><p class="text-sm text-slate-500">Vencido (com multa e juros)</p>
        <p class="text-2xl font-semibold text-red-700"><fmt:formatNumber value="${comparativo.totalVencido}" type="currency"/></p></div>
</div>

<div class="mb-8 cartao">
    <h2 class="mb-4 font-medium text-slate-900">Inadimplência por UF</h2>
    <p class="mb-3 text-xs text-slate-500">Dados da view materializada <code>mv_inadimplencia_uf</code>. Clique na UF para ver só os condomínios dela.</p>
    <div class="space-y-2">
        <c:forEach var="l" items="${comparativo.ufs}">
            <div class="flex items-center gap-3 text-sm">
                <a href="<c:url value='/admin/comparativo'><c:param name='uf' value='${l.sigla}'/></c:url>"
                   class="w-8 font-medium ${l.sigla == ufSelecionada ? 'text-indigo-700' : 'text-slate-600'}"><c:out value="${l.sigla}"/></a>
                <div class="h-2.5 flex-1 rounded-full bg-slate-100">
                    <div class="h-2.5 rounded-full ${l.sigla == ufSelecionada ? 'bg-indigo-600' : 'bg-slate-400'}" style="width: <c:out value='${l.percentual}'/>%"></div>
                </div>
                <span class="w-14 text-right"><fmt:formatNumber value="${l.percentual}" pattern="0.0"/>%</span>
                <span class="hidden w-28 text-right text-xs text-slate-400 sm:inline"><c:out value="${l.condominios}"/> condomínio(s)</span>
            </div>
        </c:forEach>
    </div>
</div>

<form method="get" action="<c:url value='/admin/comparativo'/>" class="mb-6 flex flex-wrap items-end gap-3">
    <div>
        <label for="uf" class="rotulo">UF</label>
        <select id="uf" name="uf" class="campo">
            <option value="">Todas</option>
            <c:forEach var="l" items="${comparativo.ufs}">
                <option value="${l.sigla}" ${l.sigla == ufSelecionada ? 'selected' : ''}><c:out value="${l.sigla}"/></option>
            </c:forEach>
        </select>
    </div>
    <button type="submit" class="btn-neutro">Filtrar</button>
</form>

<c:choose>
<c:when test="${empty comparativo.condominios}"><div class="cartao text-slate-500">Nenhum condomínio encontrado.</div></c:when>
<c:otherwise>
<p class="mb-2 text-xs text-slate-500">Ordenado pela maior % de inadimplência (view <code>vw_comparativo_condominios</code>).</p>
<div class="tabela-wrap"><table class="tabela">
    <thead><tr><th>Condomínio</th><th>Município/UF</th><th>Região</th><th class="text-right">Emitido</th><th class="text-right">Recebido</th><th class="text-right">Vencido</th><th class="text-right">Unid. inadimplentes</th><th class="text-right">% inadimplência</th></tr></thead>
    <tbody>
    <c:forEach var="l" items="${comparativo.condominios}">
        <tr>
            <td><c:out value="${l.nome}"/></td>
            <td><c:out value="${l.municipio}"/>/<c:out value="${l.uf}"/></td>
            <td><c:out value="${l.regiao}"/></td>
            <td class="text-right"><fmt:formatNumber value="${l.totalEmitido}" type="currency"/></td>
            <td class="text-right"><fmt:formatNumber value="${l.totalRecebido}" type="currency"/></td>
            <td class="text-right text-red-700"><fmt:formatNumber value="${l.totalVencido}" type="currency"/></td>
            <td class="text-right"><c:out value="${l.unidadesInadimplentes}"/></td>
            <td class="text-right font-semibold"><fmt:formatNumber value="${l.percentual}" pattern="0.0"/>%</td>
        </tr>
    </c:forEach>
    </tbody>
</table></div>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
