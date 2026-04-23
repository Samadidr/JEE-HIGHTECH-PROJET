<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<%@ page import="metier.Livre" %>
<%
Livre l = (Livre) request.getAttribute("livre");
%>
<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-6">
            <div class="card">
                <div class="card-body">
                    <h4 class="card-title mb-3">Modifier le livre</h4>
                    <form method="post" action="<%= request.getContextPath() %>/livres">
                        <input type="hidden" name="id" value="<%= l != null ? l.getId() : "" %>">
                        <div class="mb-3">
                            <label class="form-label">Titre</label>
                            <input class="form-control" type="text" name="titre" value="<%= l != null ? l.getTitre() : "" %>">
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Auteur</label>
                            <input class="form-control" type="text" name="auteur" value="<%= l != null ? l.getAuteur() : "" %>">
                        </div>
                        <button class="btn btn-primary" type="submit">Enregistrer</button>
                        <a class="btn btn-secondary ms-2" href="<%= request.getContextPath() %>/livres">Annuler</a>
                    </form>
                </div>
            </div>
        </div>
    </div>
                <%@ include file="footer.jspf" %>
</div>
