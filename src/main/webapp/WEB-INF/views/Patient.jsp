<%--
  Created by IntelliJ IDEA.
  User: tsiky-christelle
  Date: 30/11/2026
  Time: 09:44
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.monApp.Entity.Patient" %>
<%
 List<Patient> patients = (List<Patient>) request.getAttribute("patients");
 %>
<html>
  <head>
    <title>Liste des patients </title>
  </head>
  <body>
  <%if(request.getAttribute("success")!=null){ %>
    <p style="color:green;"><%= request.getAttribute("success") %></p>
  <%} %>
  <%if(request.getAttribute("error")!=null){ %>
    <p style="color:red;"><%= request.getAttribute("error") %></p>
  <%} %>
  <a href="<%= request.getContextPath() %>/patient/insert">Ajouter un patient</a>
  <a href="<%= request.getContextPath() %>/patient/genererQrCode">Générer les QR codes pour tous les patients</a>
  <h1>Liste des patients</h1>
  <table border= 1>
  <tr>
    <th>Nom</th>
    <th>Prénom</th>
    <th>Date de naissance</th>
    <th>Action</th>

 </tr>
 
  <% for (Patient patient : patients) { %>
  <tr>
    <td><a href="<%= request.getContextPath() %>/patient/info?id=<%= patient.getId() %>"><%= patient.getNom() %></a></td>
    <td><%= patient.getPrenom() %></td>
    <td><%= patient.getDateNaissance() %></td>
    <td><a href="<%= request.getContextPath() %>/patient/edit?id=<%= patient.getId() %>">Edit</a> | <a href="<%= request.getContextPath() %>/patient/delete?id=<%= patient.getId() %>">Delete</a></td>
    </tr>
    <% } %>
  
  <table>

  
  </body>
</html>
