<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Recherche de modules" scope="request"/>
<%@ include file="fragments/entete.jspf" %>

<form method="get" action="${pageContext.request.contextPath}/recherche" class="toolbar">
    <input type="text" name="q" value="<c:out value='${param.q}'/>"
           placeholder="Code ou intitulé (ex: Java, M231...)" style="flex:1; max-width:360px;">
    <button type="submit" class="btn btn-primary">Rechercher</button>
</form>

<c:if test="${not empty q}">
    <p style="margin-bottom: 1rem;">
        Résultats pour « <strong><c:out value="${q}"/></strong> » (${modules.size()} trouvé(s)) :
    </p>
    <c:choose>
        <c:when test="${empty modules}">
            <div class="alert alert-danger">Aucun module ne correspond à « <c:out value="${q}"/> ».</div>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                <tr>
                    <th>Code</th>
                    <th>Intitulé</th>
                    <th>Filière</th>
                    <th>Semestre</th>
                    <th>Places</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="m" items="${modules}">
                    <tr>
                        <td><strong><c:out value="${m.code}"/></strong></td>
                        <td><c:out value="${m.intitule}"/></td>
                        <td><c:out value="${m.filiere}"/></td>
                        <td>S<c:out value="${m.semestre}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${m.complet}">
                                    <span class="badge badge-danger">Complet</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-ok"><c:out value="${m.places}"/></span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <a class="btn" href="${pageContext.request.contextPath}/module?code=${m.code}">Détails</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</c:if>

<%@ include file="fragments/pied.jspf" %>