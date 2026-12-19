<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titre" value="Administration — Inscrits" scope="request"/>
<%@ include file="fragments/entete.jspf" %>

<c:if test="${not empty flash}">
    <div class="alert alert-ok"><c:out value="${flash}"/></div>
</c:if>
<c:if test="${not empty erreur}">
    <div class="alert alert-danger"><c:out value="${erreur}"/></div>
</c:if>

<div class="toolbar">
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/modules/nouveau">+ Nouveau module</a>
    <form action="${pageContext.request.contextPath}/admin/maintenance" method="post" style="display:inline;">
        <button type="submit" class="btn">
            Maintenance : <strong>${applicationScope.maintenance ? 'activée' : 'désactivée'}</strong>
            (${applicationScope.maintenance ? 'Désactiver' : 'Activer'})
        </button>
    </form>
</div>

<c:choose>
    <c:when test="${not empty moduleSelectionne}">
        <div class="card" style="margin-bottom: 1.5rem;">
            <h2 style="font-size: 1.2rem; margin-bottom: 0.75rem; color: #1e3a5f;">
                Inscrits à <c:out value="${moduleSelectionne.code}"/> — <c:out value="${moduleSelectionne.intitule}"/>
            </h2>
            <c:choose>
                <c:when test="${empty inscrits}">
                    <p>Aucun étudiant inscrit à ce module.</p>
                </c:when>
                <c:otherwise>
                    <ul style="margin-left: 1.25rem;">
                        <c:forEach var="e" items="${inscrits}">
                            <li><c:out value="${e.cne}"/> — <c:out value="${e.prenom} ${e.nom}"/> (<c:out value="${e.filiere}"/>)</li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
            <p style="margin-top: 1rem;">
                <a class="btn" href="${pageContext.request.contextPath}/admin/inscrits">&laquo; Tous les modules</a>
            </p>
        </div>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
            <tr>
                <th>Module</th>
                <th>Intitulé</th>
                <th>Inscrits</th>
                <th>Places restantes</th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="m" items="${modules}">
                <tr>
                    <td>
                        <a href="${pageContext.request.contextPath}/admin/inscrits?code=${m.code}">
                            <strong><c:out value="${m.code}"/></strong>
                        </a>
                    </td>
                    <td><c:out value="${m.intitule}"/></td>
                    <td><c:out value="${nbInscrits[m.code]}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${m.complet}">
                                <span class="badge badge-danger">0 (complet)</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge badge-ok"><c:out value="${m.places}"/></span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <form action="${pageContext.request.contextPath}/admin/modules/supprimer" method="post" style="display:inline;"
                              onsubmit="return confirm('Supprimer le module ${m.code} ?');">
                            <input type="hidden" name="code" value="${m.code}"/>
                            <button type="submit" class="btn btn-danger">Supprimer</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="fragments/pied.jspf" %>