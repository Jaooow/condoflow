<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
	<head>
	    <meta charset="UTF-8">
	    <title>CondoFlow - Usuários</title>
	</head>
	<body>
	    <h1>Usuários</h1>
	    <jsp:include page="/WEB-INF/jsp/layout/menu.jsp"/>
	
	    <c:if test="${not empty aviso}">
	        <p style="color: #1b5e20;"><c:out value="${aviso}"/></p>
	    </c:if>
	    <c:if test="${not empty erro}">
	        <p style="color: #b00020;"><c:out value="${erro}"/></p>
	    </c:if>
	
	    <p><a href="<c:url value='/usuarios/novo'/>">Novo usuário</a></p>
	
	    <c:choose>
	        <c:when test="${empty usuarios}">
	            <p>Nenhum usuário cadastrado.</p>
	        </c:when>
	        <c:otherwise>
	            <table border="1" cellpadding="6">
	                <thead>
	                    <tr><th>Nome</th><th>E-mail</th><th>Perfil</th><th>Situação</th><th>Ações</th></tr>
	                </thead>
	                <tbody>
	                    <c:forEach var="u" items="${usuarios}">
	                        <tr>
	                            <td><c:out value="${u.nome}"/></td>
	                            <td><c:out value="${u.email}"/></td>
	                            <td><c:out value="${u.perfil.rotulo}"/></td>
	                            <td><c:out value="${u.ativo ? 'Ativo' : 'Inativo'}"/></td>
	                            <td>
	                                <a href="<c:url value='/usuarios/editar'><c:param name='id' value='${u.id}'/></c:url>">Editar</a>
	                                <form method="post" action="<c:url value='/usuarios/excluir'/>" style="display: inline;"
	                                      onsubmit="return confirm('Excluir este usuário?');">
	                                    <input type="hidden" name="id" value="${u.id}">
	                                    <button type="submit">Excluir</button>
	                                </form>
	                            </td>
	                        </tr>
	                    </c:forEach>
	                </tbody>
	            </table>
	        </c:otherwise>
	    </c:choose>
	</body>
</html>