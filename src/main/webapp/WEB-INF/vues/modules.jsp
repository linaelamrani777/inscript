<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Catalogue des modules" scope="request"/>
<%@ include file="fragments/entete.jspf" %>

<div class="toolbar">
    <a class="btn ${empty filiereActive ? 'btn-primary' : ''}"
       href="${pageContext.request.contextPath}/modules">Toutes</a>
    <a class="btn ${filiereActive == 'GI' ? 'btn-primary' : ''}"
       href="${pageContext.request.contextPath}/modules?filiere=GI">GI</a>
    <a class="btn ${filiereActive == 'GM' ? 'btn-primary' : ''}"
       href="${pageContext.request.contextPath}/modules?filiere=GM">GM</a>
</div>

<c:choose>
    <c:when test="${empty modules}">
        <p>Aucun module disponible.</p>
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
                    <td>
                        <a href="${pageContext.request.contextPath}/module?code=${m.code}">
                            <strong><c:out value="${m.code}"/></strong>
                        </a>
                    </td>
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
                        <c:if test="${sessionScope.admin}">
                            <form method="post"
                                  action="${pageContext.request.contextPath}/admin/modules/supprimer"
                                  style="display:inline;"
                                  onsubmit="return confirm('Supprimer le module ${m.code} ?');">
                                <input type="hidden" name="code" value="${m.code}">
                                <button type="submit" class="btn btn-danger">Supprimer</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="fragments/pied.jspf" %>