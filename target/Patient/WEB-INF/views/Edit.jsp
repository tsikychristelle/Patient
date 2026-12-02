<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.monApp.Entity.Patient" %>
<%@ page import="com.monApp.Entity.Sexe" %>
<%@ page import="java.util.List" %>
<%!
    private String esc(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
%>
<%
    Patient patient = (Patient) request.getAttribute("patient");
    List<Sexe> sexes = (List<Sexe>) request.getAttribute("sexes");
%>
<!DOCTYPE html>
<html>
  <head>
    <meta charset="UTF-8">
    <title>Modification du patient</title>
  </head>
  <body>
    <% if (patient == null) { %>
      <h1>Patient introuvable</h1>
      <a href="<%= request.getContextPath() %>/">Retour à la liste</a>
    <% } else { %>
      <h1>Modifier le patient</h1>
      <form action="<%= request.getContextPath() %>/patient/update" method="POST">
        <input type="hidden" name="id" value="<%= patient.getId() %>">

        <p>
          <label for="nom">Nom :</label>
          <input id="nom" type="text" name="nom" value="<%= esc(patient.getNom()) %>" required>
        </p>
        <p>
          <label for="prenom">Prénom :</label>
          <input id="prenom" type="text" name="prenom" value="<%= esc(patient.getPrenom()) %>" required>
        </p>
        <p>
          <label for="dateNaissance">Date de naissance :</label>
          <input id="dateNaissance" type="date" name="dateNaissance"
                 value="<%= patient.getDateNaissance() == null ? "" : patient.getDateNaissance().toString() %>">
        </p>
        <p>
          <label for="idSexe">Sexe :</label>
          <select id="idSexe" name="sexeId">
            <option value="">-- Choisir --</option>
            <% if (sexes != null) { %>
              <% for (Sexe sexe : sexes) { %>
                <option value="<%= sexe.getId() %>"
                    <%= patient.getSexe() != null && sexe.getId().equals(patient.getSexe().getId()) ? "selected" : "" %>>
                  <%= esc(sexe.getLibelle()) %>
                </option>
              <% } %>
            <% } %>
          </select>
        </p>
        <p>
          <label for="telephone">Téléphone :</label>
          <input id="telephone" type="text" name="telephone" value="<%= esc(patient.getTelephone()) %>">
        </p>
        <p>
          <label for="email">Email :</label>
          <input id="email" type="email" name="email" value="<%= esc(patient.getEmail()) %>">
        </p>
        <p>
          <label for="adresse">Adresse :</label>
          <input id="adresse" type="text" name="adresse" value="<%= esc(patient.getAdresse()) %>">
        </p>

        <button type="submit">Enregistrer</button>
        <a href="${pageContext.request.contextPath}/">Annuler</a>
      </form>
    <% } %>
  </body>
</html>
