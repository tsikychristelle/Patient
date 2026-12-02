<%--
  Created by IntelliJ IDEA.
  User: tsiky-christelle
  Date: 02/12/2026
  Time: 10:58
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.monApp.Entity.Sexe" %>
<%@ page import="java.util.List" %>
<%
    List<Sexe> sexes = (List<Sexe>) request.getAttribute("sexes");
%>
<html>
  <head>
    <title>Insertion de patient</title>
  </head>
  <body>
  <form action ="<%= request.getContextPath() %>/patient/save" method="POST">
    <p>
      <label for="nom">Nom :</label>
      <input id="nom" type="text" name="nom" required>
    </p>
    <p>
      <label for="prenom">Prénom :</label>
      <input id="prenom" type="text" name="prenom" required>
    </p>
    <p>
      <label for="dateNaissance">Date de naissance :</label>
      <input id="dateNaissance" type="date" name="dateNaissance">
    </p>
    <p>
      <label for="idSexe">Sexe :</label>
      <select id="idSexe" name="sexeId">
        <option value="">-- Choisir --</option>
        <% if (sexes != null) { %>
          <% for (Sexe sexe : sexes) { %>
            <option value="<%= sexe.getId() %>"><%= sexe.getLibelle() %></option>
          <% } %>
        <% } %>
      </select>

    </p>
    <p>
    <label for="telephone">Telephone:</label>
            <input id="telephone" type="text" name="telephone">
    </p>
    <p>
    <label for="adresse">Adresse:</label>
            <input id="adresse" type="text" name="adresse">
    </p>
    <p>
    <label for="email">Email:</label>
            <input id="email" type="text" name="email">
    </p>
    <button type="submit">Ajouter</button>
  
  </body>
</html>
