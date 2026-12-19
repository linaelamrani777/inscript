<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Mon panier" scope="request"/>
<%@ include file="fragments/entete.jspf" %>

<c:if test="${not empty flash}">
    <div class="alert alert-ok"><c:out value="${flash}"/></div>
</c:if>

<c:choose>
    <c:when test="${empty modules}">
        <div class="card">
            <p>Votre panier est vide.</p>
            <p style="margin-top: 0.75rem;">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/modules">Parcourir le catalogue</a>
            </p>
        </div>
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
                        <form action="${pageContext.request.contextPath}/etudiant/panier" method="post" style="display:inline;">
                            <input type="hidden" name="action" value="retirer"/>
                            <input type="hidden" name="code" value="${m.code}"/>
                            <button type="submit" class="btn btn-danger">Retirer</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>

        <div class="toolbar" style="margin-top: 1.25rem;">
            <form action="${pageContext.request.contextPath}/etudiant/panier" method="post">
                <input type="hidden" name="action" value="valider"/>
                <button type="submit" class="btn btn-primary">Valider mes inscriptions</button>
            </form>
            <a class="btn" href="${pageContext.request.contextPath}/modules">Continuer mes choix</a>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="fragments/pied.jspf" %>