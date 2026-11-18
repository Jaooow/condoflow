<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav>
    <ul>
        <li><a href="<c:url value='/painel'/>">Início</a></li>
        <%@ include file="/WEB-INF/jsp/layout/menu-nucleo.jsp" %>
        <%@ include file="/WEB-INF/jsp/layout/menu-financeiro.jsp" %>
        <%@ include file="/WEB-INF/jsp/layout/menu-governanca.jsp" %>
    </ul>
</nav>