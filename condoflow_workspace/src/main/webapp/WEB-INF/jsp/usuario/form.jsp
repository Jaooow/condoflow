<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Usuário"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<c:if test="${not empty erros.geral}"><div class="alerta-erro"><c:out value="${erros.geral}"/></div></c:if>
<form method="post" action="<c:url value='/usuarios/salvar'/>" novalidate autocomplete="off" class="cartao max-w-lg space-y-4">
    <input type="hidden" name="id" value="${usuario.id}">
    <div>
        <label for="nome" class="rotulo">Nome</label>
        <input type="text" id="nome" name="nome" maxlength="100" class="campo" value="<c:out value='${usuario.nome}'/>">
        <c:if test="${not empty erros.nome}"><p class="campo-erro"><c:out value="${erros.nome}"/></p></c:if>
    </div>
    <div>
        <label for="email" class="rotulo">E-mail</label>
        <input type="email" id="email" name="email" maxlength="120" class="campo" value="<c:out value='${usuario.email}'/>">
        <c:if test="${not empty erros.email}"><p class="campo-erro"><c:out value="${erros.email}"/></p></c:if>
    </div>
    <div>
        <label for="perfil" class="rotulo">Perfil</label>
        <select id="perfil" name="perfil" class="campo">
            <option value="">Selecione...</option>
            <c:forEach var="p" items="${perfis}">
                <option value="${p}" ${p == usuario.perfil ? 'selected' : ''}><c:out value="${p.rotulo}"/></option>
            </c:forEach>
        </select>
        <c:if test="${not empty erros.perfil}"><p class="campo-erro"><c:out value="${erros.perfil}"/></p></c:if>
    </div>
    <div>
        <label for="senha" class="rotulo">Senha
            <c:if test="${usuario.id != 0}"><span class="font-normal text-slate-400">(em branco mantém a atual)</span></c:if></label>
        <input type="password" id="senha" name="senha" maxlength="100" autocomplete="new-password" class="campo">
        <c:if test="${not empty erros.senha}"><p class="campo-erro"><c:out value="${erros.senha}"/></p></c:if>
    </div>
    <label class="flex items-center gap-2 text-sm text-slate-600">
        <input type="checkbox" name="ativo" class="rounded border-slate-300" ${usuario.ativo ? 'checked' : ''}>
        Ativo (usuário inativo não consegue entrar)
    </label>
    <div class="flex gap-3">
        <button type="submit" class="btn-primario">Salvar</button>
        <a href="<c:url value='/usuarios'/>" class="btn-neutro">Cancelar</a>
    </div>
</form>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
