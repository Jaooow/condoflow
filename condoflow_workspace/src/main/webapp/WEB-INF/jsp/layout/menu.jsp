<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- Menu lateral. Cada item aparece só para os perfis que têm permissão (as regras reais ficam em Permissoes). --%>
<c:set var="perfil" value="${sessionScope.usuarioLogado.perfil}"/>
<c:set var="rota" value="${requestScope['jakarta.servlet.forward.servlet_path']}"/>
<nav class="space-y-6 text-sm">
    <div>
        <a href="<c:url value='/painel'/>" class="${fn:startsWith(rota, '/painel') ? 'nav-ativo' : 'nav-link'}">Início</a>
    </div>

    <c:if test="${perfil == 'SINDICO'}">
        <div>
            <p class="nav-titulo">Cadastros</p>
            <a href="<c:url value='/condominio'/>" class="${fn:startsWith(rota, '/condominio') ? 'nav-ativo' : 'nav-link'}">Condomínio</a>
            <a href="<c:url value='/blocos'/>" class="${fn:startsWith(rota, '/blocos') ? 'nav-ativo' : 'nav-link'}">Blocos</a>
            <a href="<c:url value='/unidades'/>" class="${fn:startsWith(rota, '/unidades') ? 'nav-ativo' : 'nav-link'}">Unidades</a>
            <a href="<c:url value='/usuarios'/>" class="${fn:startsWith(rota, '/usuarios') ? 'nav-ativo' : 'nav-link'}">Usuários</a>
        </div>
    </c:if>

    <c:if test="${perfil == 'SINDICO' || perfil == 'CONSELHEIRO'}">
        <div>
            <p class="nav-titulo">Financeiro</p>
            <c:if test="${perfil == 'SINDICO'}">
                <a href="<c:url value='/cobrancas'/>" class="${fn:startsWith(rota, '/cobrancas') ? 'nav-ativo' : 'nav-link'}">Cobranças</a>
            </c:if>
            <a href="<c:url value='/inadimplencia'/>" class="${fn:startsWith(rota, '/inadimplencia') ? 'nav-ativo' : 'nav-link'}">Inadimplência</a>
            <a href="<c:url value='/financeiro/dashboard'/>" class="${fn:startsWith(rota, '/financeiro') ? 'nav-ativo' : 'nav-link'}">Painel financeiro</a>
        </div>
    </c:if>

    <c:if test="${perfil == 'ADMIN'}">
        <div>
            <p class="nav-titulo">Administração</p>
            <a href="<c:url value='/admin/comparativo'/>" class="${fn:startsWith(rota, '/admin') ? 'nav-ativo' : 'nav-link'}">Comparativo</a>
        </div>
    </c:if>

    <c:if test="${perfil != 'ADMIN'}">
    <div>
        <p class="nav-titulo">Espaços</p>
        <a href="<c:url value='/areas'/>" class="${fn:startsWith(rota, '/areas') ? 'nav-ativo' : 'nav-link'}">Áreas comuns</a>
        <a href="<c:url value='/reservas'/>" class="${rota == '/reservas' || rota == '/reservas/nova' ? 'nav-ativo' : 'nav-link'}">Reservas</a>
        <a href="<c:url value='/reservas/disponibilidade'/>" class="${fn:startsWith(rota, '/reservas/disponibilidade') ? 'nav-ativo' : 'nav-link'}">Disponibilidade</a>
    </div>
    </c:if>
</nav>
