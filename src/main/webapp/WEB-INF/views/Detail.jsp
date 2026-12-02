<%--
  Created by IntelliJ IDEA.
  User: tsiky-christelle
  Date: 01/12/2026
  Time: 09:03
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.monApp.Entity.Patient" %>
<%@ page import="com.monApp.Entity.Sexe" %>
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
    Sexe sexe = (Sexe) request.getAttribute("sexe");
%>
<html>
  <head>
    <title>Info sur le patient</title>
  </head>
  <body>
    <% if (patient == null || sexe == null) { %>
      <h1><%= esc(String.valueOf(request.getAttribute("error") == null ? "Patient introuvable" : request.getAttribute("error"))) %></h1>
      <a href="${pageContext.request.contextPath}/">Retour à la liste</a>
    <% } else { %>
      <h1>Informations sur le patient</h1>
      <p>Nom: <%= esc(patient.getNom()) %></p>
      <p>Prénom: <%= esc(patient.getPrenom()) %></p>
      <p>Sexe: <%= esc(sexe.getLibelle()) %></p>
      <p>Date de naissance: <%= patient.getDateNaissance() == null ? "" : patient.getDateNaissance().toString() %></p>
      <p>Telephone: <%= esc(patient.getTelephone()) %></p>
      <p>Adresse: <%= esc(patient.getAdresse()) %></p>
      <p>Email: <%= esc(patient.getEmail()) %></p>
      <a href="${pageContext.request.contextPath}/">Retour à la liste</a>
    <% } %>
  </body>
</html>
