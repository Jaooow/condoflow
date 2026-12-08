<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/layout/topo.jsp"><jsp:param name="titulo" value="Moradores da unidade"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/layout/alertas.jsp"/>
<p class="mb-4 text-slate-600">Unidade <strong><c:out value="${unidade.blocoNome}"/> - <c:out value="${unidade.numero}"/></strong></p>

<c:choose>
<c:when test="${empty vinculos}"><div class="cartao mb-6 text-slate-500">Nenhum morador vinculado.</div></c:when>
<c:otherwise>
	<div class="tabela-wrap mb-6"><table class="tabela">
	    <thead><tr><th>Nome</th><th>E-mail</th><th>Vínculo</th><th class="text-right">Ações</th></tr></thead>
	    <tbody>
	    <c:forEach var="v" items="${vinculos}">
	        <tr>
	            <td><c:out value="${v.usuarioNome}"/></td>
	            <td><c:out value="${v.usuarioEmail}"/></td>
	            <td><span class="selo-cinza"><c:out value="${v.tipo}"/></span></td>
	            <td class="text-right">
	                <form method="post" action="<c:url value='/unidades/moradores/desvincular'/>" class="inline" onsubmit="return confirm('Remover este vínculo?');">
	                    <input type="hidden" name="unidadeId" value="${unidade.id}">
	                    <input type="hidden" name="usuarioId" value="${v.usuarioId}">
	                    <button type="submit" class="text-sm font-medium text-red-600 hover:text-red-800">Remover</button>
	                </form>
	            </td>
	        </tr>
	    </c:forEach>
	    </tbody>
	</table></div>
</c:otherwise>
</c:choose>

<form method="post" action="<c:url value='/unidades/moradores/vincular'/>" class="cartao max-w-xl space-y-4">
    <h2 class="font-medium text-slate-900">Vincular morador</h2>
    <input type="hidden" name="unidadeId" value="${unidade.id}">
    <div>
        <label for="usuarioId" class="rotulo">Morador</label>
        <select id="usuarioId" name="usuarioId" class="campo">
            <option value="0">Selecione...</option>
            <c:forEach var="m" items="${candidatos}">
                <option value="${m.id}"><c:out value="${m.nome}"/> (<c:out value="${m.email}"/>)</option>
            </c:forEach>
        </select>
    </div>
    <div>
        <label for="tipo" class="rotulo">Tipo de vínculo</label>
        <select id="tipo" name="tipo" class="campo">
            <option value="PROPRIETARIO">Proprietário</option>
            <option value="INQUILINO">Inquilino</option>
        </select>
    </div>
    <div class="flex gap-3">
        <button type="submit" class="btn-primario">Vincular</button>
        <a href="<c:url value='/unidades'/>" class="btn-neutro">Voltar</a>
    </div>
</form>
<jsp:include page="/WEB-INF/jsp/layout/rodape.jsp"/>
