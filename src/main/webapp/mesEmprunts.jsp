<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="java.util.*, metier.Emprunt" %>

<div class="container">
    <h2 class="mb-3">Mes emprunts</h2>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <%
    List<Emprunt> emprunts = (List<Emprunt>) request.getAttribute("emprunts");
    if (emprunts == null) emprunts = new ArrayList<>();
    %>

    <table class="table table-striped">
        <thead>
            <tr><th>Titre</th><th>Auteur</th><th>Date emprunt</th><th>Date retour</th><th>Action</th></tr>
        </thead>
        <tbody>
        <% for (Emprunt e : emprunts) { %>
            <tr>
                <td><%= e.getTitreLivre() %></td>
                <td><%= e.getAuteurLivre() %></td>
                <td><%= e.getDateEmprunt() %></td>
                <td><%= e.getDateRetour() != null ? e.getDateRetour() : "-" %></td>
                <td>
                    <% if (e.getDateRetour() == null) { %>
                        <form method="post" action="<%= request.getContextPath() %>/emprunts" style="display:inline">
                            <input type="hidden" name="action" value="retourner">
                            <input type="hidden" name="empruntId" value="<%= e.getId() %>">
                            <button class="btn btn-sm btn-warning" type="submit">Retourner</button>
                        </form>
                    <% } else { %>
                        -
                    <% } %>
                </td>
            </tr>
        <% } %>
        </tbody>
    </table>

    <a class="btn btn-secondary" href="<%= request.getContextPath() %>/livres">Retour à la liste</a>
</div>
<%@ include file="footer.jspf" %>