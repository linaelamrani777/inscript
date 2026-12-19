<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Erreur</title>
</head>
<body>

    <h2 style="color:red;"><c:out value="${erreur}" /></h2>
    <p><a href="${pageContext.request.contextPath}/modules">&laquo; Retour au catalogue</a></p>

</body>
</html>