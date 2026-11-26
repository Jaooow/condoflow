<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="pt-BR">
	<head>
	    <meta charset="UTF-8">
	    <title>CondoFlow - Blocos</title>
	</head>
	<body>
	    <h1>Blocos</h1>
	    <jsp:include page="/WEB-INF/jsp/layout/menu.jsp"/>
	
	    <c:if test="${not empty aviso}">
	        <p style="color: #1b5e20;"><c:out value="${aviso}"/></p>
	    </c:if>
	    <c:if test="${not empty erro}">
	        <p style="color: #b00020;"><c:out value="${erro}"/></p>
	    </c:if>
	
	    <p><a href="<c:url value='/blocos/novo'/>">Novo bloco</a></p>
	
	    <c:choose>
	        <c:when test="${empty blocos}">
	            <p>Nenhum bloco cadastrado.</p>
	        </c:when>
	        <c:otherwise>
	            <table border="1" cellpadding="6">
	                <thead>
	                    <tr><th>Nome</th><th>Ações</th></tr>
	                </thead>
	                <tbody>
	                    <c:forEach var="b" items="${blocos}">
	                        <tr>
	                            <td><c:out value="${b.nome}"/></td>
	                            <td>
	                                <a href="<c:url value='/blocos/editar'><c:param name='id' value='${b.id}'/></c:url>">Editar</a>
	                                <form method="post" action="<c:url value='/blocos/excluir'/>" style="display: inline;"
	                                      onsubmit="return confirm('Excluir este bloco?');">
	                                    <input type="hidden" name="id" value="${b.id}">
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