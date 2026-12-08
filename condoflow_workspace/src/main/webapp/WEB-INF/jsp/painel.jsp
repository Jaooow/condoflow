<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Início"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<c:set var="perfil" value="${sessionScope.usuarioLogado.perfil}"/>
<p class="mb-6 text-slate-600">
    Olá, <strong><c:out value="${sessionScope.usuarioLogado.nome}"/></strong>
    (<c:out value="${perfil.rotulo}"/>).
</p>

<div class="mb-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
    <c:if test="${perfil == 'SINDICO' || perfil == 'CONSELHEIRO'}">
        <a href="<c:url value='/financeiro/dashboard'/>" class="cartao block transition hover:border-indigo-300">
            <p class="font-medium text-slate-900">Painel financeiro</p>
            <p class="mt-1 text-sm text-slate-500">Arrecadação, inadimplência e comparação com a UF e a região.</p>
        </a>
        <a href="<c:url value='/inadimplencia'/>" class="cartao block transition hover:border-indigo-300">
            <p class="font-medium text-slate-900">Inadimplência</p>
            <p class="mt-1 text-sm text-slate-500">Unidades com cobranças vencidas e valores atualizados.</p>
        </a>
    </c:if>
    <c:if test="${perfil == 'SINDICO'}">
        <a href="<c:url value='/cobrancas'/>" class="cartao block transition hover:border-indigo-300">
            <p class="font-medium text-slate-900">Cobranças</p>
            <p class="mt-1 text-sm text-slate-500">Gerar o mês, dar baixa e cancelar.</p>
        </a>
        <a href="<c:url value='/unidades'/>" class="cartao block transition hover:border-indigo-300">
            <p class="font-medium text-slate-900">Unidades e moradores</p>
            <p class="mt-1 text-sm text-slate-500">Blocos, unidades e vínculos com moradores.</p>
        </a>
    </c:if>
    <c:if test="${perfil == 'ADMIN'}">
        <a href="<c:url value='/admin/comparativo'/>" class="cartao block transition hover:border-indigo-300">
            <p class="font-medium text-slate-900">Comparativo entre condomínios</p>
            <p class="mt-1 text-sm text-slate-500">Inadimplência de todos os condomínios, por UF e região.</p>
        </a>
    </c:if>
    <c:if test="${perfil != 'ADMIN'}">
    <a href="<c:url value='/reservas/nova'/>" class="cartao block transition hover:border-indigo-300">
        <p class="font-medium text-slate-900">Nova reserva</p>
        <p class="mt-1 text-sm text-slate-500">Reserve salão, churrasqueira ou quadra.</p>
    </a>
    <a href="<c:url value='/reservas/disponibilidade'/>" class="cartao block transition hover:border-indigo-300">
        <p class="font-medium text-slate-900">Disponibilidade</p>
        <p class="mt-1 text-sm text-slate-500">Veja os horários livres de cada área.</p>
    </a>
    </c:if>
</div>

<div class="cartao">
    <p class="text-sm text-slate-500">Usuários online agora</p>
    <p class="text-3xl font-semibold text-slate-900"><c:out value="${totalOnline}"/></p>
    <c:if test="${not empty nomesOnline}">
        <ul class="mt-3 list-inside list-disc text-sm text-slate-600">
            <c:forEach var="nome" items="${nomesOnline}"><li><c:out value="${nome}"/></li></c:forEach>
        </ul>
    </c:if>
</div>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
