<%-- Itens de menu do módulo Núcleo --%>
<c:if test="${sessionScope.usuarioLogado.perfil == 'SINDICO'}">
    <li><a href="<c:url value='/blocos'/>">Blocos</a></li>
    <li><a href="<c:url value='/unidades'/>">Unidades</a></li>
</c:if>