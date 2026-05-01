<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ page import="java.util.*, metier.Livre" %>
<%@ include file="header.jspf" %>

<div class="container">
    <h2 class="mb-4">Liste des livres</h2>

    <div class="row g-3 mb-4">
      <div class="col-md-8">
        <form class="input-group" method="get" action="${pageContext.request.contextPath}/livres">
          <input class="form-control" name="q" placeholder="Rechercher par titre ou auteur" value="${fn:escapeXml(param.q)}">
          <button class="btn btn-outline-secondary" type="submit">Rechercher</button>
        </form>
      </div>
      <div class="col-md-4 text-end">
        <span class="badge bg-info text-dark">Résultats: ${fn:length(livres)}</span>
      </div>
    </div>

    <c:choose>
        <c:when test="${sessionScope.role == 'admin'}">
            <div class="card mb-4">
                <div class="card-body">
                    <form class="row g-2" method="post" action="${pageContext.request.contextPath}/livres">
                        <div class="col-md-5">
                            <input class="form-control" name="titre" placeholder="Titre">
                        </div>
                        <div class="col-md-5">
                            <input class="form-control" name="auteur" placeholder="Auteur">
                        </div>
                        <div class="col-md-2">
                            <button class="btn btn-success w-100" type="submit">Ajouter</button>
                        </div>
                    </form>
                </div>
            </div>
        </c:when>
        <c:otherwise>
            <p>Connectez-vous en tant qu'admin pour ajouter des livres.</p>
        </c:otherwise>
    </c:choose>

    <div class="list-group">
    <%
    List<Livre> livres = (List<Livre>) request.getAttribute("livres");
    for(Livre l : livres){
    %>
        <div class="list-group-item d-flex justify-content-between align-items-center">
            <div>
                <strong><%= l.getTitre() %></strong><br>
                <small class="text-muted"><%= l.getAuteur() %></small>
            </div>
            <div>
                <c:if test="${sessionScope.role == 'admin'}">
                    <a class="btn btn-sm btn-primary me-2" href="${pageContext.request.contextPath}/livres?action=edit&id=<%= l.getId() %>">Modifier</a>
                    <a class="btn btn-sm btn-danger me-2" href="${pageContext.request.contextPath}/livres?action=delete&id=<%= l.getId() %>" onclick="return confirm('Supprimer ce livre ?')">Supprimer</a>
                </c:if>

                <% 
                        String role = (String) session.getAttribute("role");
                        if ("user".equals(role) && l.isDisponible()) {
                %>
                        <form method="post" action="<%= request.getContextPath() %>/emprunts" style="display:inline">
                                <input type="hidden" name="action" value="emprunter">
                                <input type="hidden" name="livreId" value="<%= l.getId() %>">
                                <button class="btn btn-sm btn-outline-success" type="submit">Emprunter</button>
                        </form>
                <% } else if ("user".equals(role) && !l.isDisponible()) { %>
                        <span class="badge bg-secondary">Indisponible</span>
                <% } %>
            </div>
        </div>
    <% } %>
    </div>

</div>
    <%@ include file="footer.jspf" %>