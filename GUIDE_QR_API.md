# Guide : QR code → fiche patient PHP → API Java

Ce document explique comment faire en sorte que le scan du QR code d'un patient
ouvre une **page PHP** (`php/fiche.php`) qui récupère les informations du patient
auprès d'une **API JSON** exposée par l'application Java, puis affiche la fiche.

## 1. Vue d'ensemble

```
Telephone / navigateur scanne le QR
        |
        v
http://localhost:8000/fiche.php?id=5         (serveur PHP integre)
        |
        | GET serveur-a-serveur
        v
http://localhost:8080/Patient/api/patient?id=5   (API Java -> JSON)
        |
        v
PostgreSQL (tables patient + sexe)
        |
        v
Reponse JSON { id, nom, prenom, sexe, ... }
        |
        v
fiche.php affiche le HTML de la fiche patient
```

- Le QR ne contient pas les données : il contient seulement l'URL `fiche.php?id=...`.
- Les données sont lues **côté serveur** par PHP via l'API Java (pas de CORS à gérer).
- L'API Java lit la base via le repository existant.

## 2. Prérequis

- Tomcat 10 (application `Patient` déployée sur `http://localhost:8080/Patient/`)
- PostgreSQL accessible avec les tables `patient` et `sexe` (`src/table.sql`)
- PHP (CLI ou Apache + php-fpm)
- Le port `8080` (Tomcat) et le port `8000` (PHP) ouverts en local

## 3. Partie Java : exposer l'API JSON

### 3.1 Le framework

Le framework `sprint0:framework` fournit :

- l'annotation `@Controller` : la classe est détectée automatiquement dans le
  package `com.monApp.Controller` (voir `listener.AppInitializer`) ;
- l'annotation `@Inject` : injecte les repositories ;
- l'annotation `@Url2(url = "...", value = "GET|POST")` : mappe une URL à une méthode ;
- l'annotation `@JSON` : sérialise la valeur retournée en JSON (via Gson).

Cela signifie qu'**aucune modification de `web.xml` n'est nécessaire** pour l'API.

### 3.2 Le contrôleur API

Fichier : `src/main/java/com/monApp/Controller/PatientApiController.java`

```java
package com.monApp.Controller;

import java.util.LinkedHashMap;
import java.util.Map;

import com.monApp.Entity.Patient;
import com.monApp.Repository.PatientRepository;

import annotation.Controller;
import annotation.Inject;
import annotation.JSON;
import annotation.Url2;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class PatientApiController {
    @Inject
    PatientRepository patientRepository;

    @JSON
    @Url2(url = "/api/patient", value = "GET")
    public Object getPatient(Integer id, HttpServletResponse response) {
        if (id == null || id <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return error("Identifiant de patient invalide");
        }

        Patient patient = patientRepository.findById(id).orElse(null);
        if (patient == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return error("Patient introuvable");
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", patient.getId());
        data.put("nom", patient.getNom());
        data.put("prenom", patient.getPrenom());
        data.put("dateNaissance", patient.getDateNaissance() == null
                ? null : patient.getDateNaissance().toString());
        data.put("sexe", patient.getSexe() == null
                ? null : patient.getSexe().getLibelle());
        data.put("telephone", patient.getTelephone());
        data.put("email", patient.getEmail());
        data.put("adresse", patient.getAdresse());
        return data;
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("error", message);
        return data;
    }
}
```

Points importants :

- Le paramètre `id` est lié automatiquement depuis `?id=...`. Cela nécessite la
  compilation avec `-parameters` (déjà activé dans `pom.xml` via
  `<maven.compiler.parameters>true</maven.compiler.parameters>` et dans `deploy.sh`).
- Retourner une `Map` évite de sérialiser l'entité JPA et sa relation `Sexe`.
- `HttpServletResponse` est injecté par le framework : il permet de renvoyer
  `400` ou `404` correctement.

### 3.3 Tester l'API

```bash
curl -i "http://localhost:8080/Patient/api/patient?id=1"
```

Réponse attendue (exemple) :

```json
{
  "id": 1,
  "nom": "Rakoto",
  "prenom": "Jean",
  "dateNaissance": "1990-05-12",
  "sexe": "Masculin",
  "telephone": "0340000000",
  "email": "jean@example.com",
  "adresse": "Antananarivo"
}
```

En cas d'identifiant inconnu : HTTP `404` avec `{"error":"Patient introuvable"}`.

## 4. Partie QR : pointer vers `fiche.php`

### 4.1 Configuration

Fichier : `src/main/resources/spring.properties`

```properties
upload.dir=/var/lib/tomcat10/uploads/Patient
patient.qr.storage-dir=/usr/local/cdn/patient
patient.qr.base-url=http://localhost:8000
patient.qr.page-path=/fiche.php?id=
```

L'URL encodée dans le QR est :

```
patient.qr.base-url + patient.qr.page-path + id
= http://localhost:8000/fiche.php?id=5
```

### 4.2 Génération de l'URL

Fichier : `src/main/java/com/monApp/Service/PatientQrCodeService.java`

```java
private static final String DEFAULT_PAGE_PATH = "/fiche.php?id=";

// dans le constructeur
String pagePath = properties.getProperty("patient.qr.page-path", DEFAULT_PAGE_PATH);
if (pagePath == null || pagePath.isBlank()) {
    pagePath = DEFAULT_PAGE_PATH;
}
this.patientPagePath = pagePath;

// dans ensureQrCode(...)
String patientPageUrl = patientPageBaseUrl + patientPagePath + patient.getId();
```

### 4.3 Régénérer les QR existants

Les QR déjà générés sont mis en cache sur disque et ne sont **pas** recréés
(voir `PatientQrCodeService.ensureQrCode`). Il faut supprimer les anciens fichiers :

```bash
sudo rm -f /usr/local/cdn/patient/*/qrcode/*.jpg
```

Ils seront régénérés à la prochaine ouverture de la liste des patients ou de la
fiche du patient.

> ⚠️ `localhost` pointe vers la machine qui exécute le navigateur. Le QR
> fonctionnera donc sur la machine elle-même. Pour scanner depuis un téléphone,
> remplacez `localhost` par l'adresse IP LAN de la machine (ex.
> `http://192.168.1.50:8000`) dans `patient.qr.base-url`, puis régénérez les QR.

## 5. Partie PHP : la fiche patient

Fichier : `php/fiche.php` (code complet fourni dans le dépôt).

Comportement :

1. Lit `?id=` et vérifie qu'il s'agit d'un entier positif.
2. Appelle `http://localhost:8080/Patient/api/patient?id=<id>` avec `file_get_contents`.
3. Décode le JSON et gère les erreurs (`404`, API indisponible, réponse invalide).
4. Affiche la fiche en échappant les valeurs avec `htmlspecialchars` (anti-XSS).
5. Affiche aussi le QR code via `http://localhost:8080/Patient/patient/qr?id=<id>`.

Extrait clé :

```php
$url = API_BASE_URL . '/api/patient?id=' . urlencode((string) $id);
$raw = @file_get_contents($url, false, $context);
$data = json_decode($raw, true);
```

## 6. Déploiement

### 6.1 Compiler et déployer l'application Java

```bash
./deploy.sh
```

Le script compile (`mvn clean package`), copie le WAR dans Tomcat et redémarre
`tomcat10`.

### 6.2 Lancer le serveur PHP (développement)

Depuis la racine du projet :

```bash
php -S localhost:8000 -t php
```

- `-t php` définit `php/` comme racine web.
- La fiche est alors disponible sur `http://localhost:8000/fiche.php?id=1`.

Pour un accès depuis un téléphone sur le même réseau :

```bash
php -S 0.0.0.0:8000 -t php
```

et utilisez l'IP LAN de la machine dans `patient.qr.base-url`.

### 6.3 Option production : Apache + php-fpm

Installer Apache et PHP-FPM, faire pointer un VirtualHost sur le dossier `php/`,
puis adapter `patient.qr.base-url` vers l'URL publique du serveur PHP.

## 7. Tests de bout en bout

1. API Java :

   ```bash
   curl -i "http://localhost:8080/Patient/api/patient?id=1"
   ```

2. Page PHP :

   ```bash
   curl -i "http://localhost:8000/fiche.php?id=1"
   ```

3. QR :
   - supprimer les anciens QR (`sudo rm -f /usr/local/cdn/patient/*/qrcode/*.jpg`) ;
   - ouvrir la liste des patients pour régénérer ;
   - scanner le QR et vérifier l'ouverture de `http://localhost:8000/fiche.php?id=<id>`.

## 8. Sécurité et dépannage

### Sécurité

- Toujours valider `id` côté PHP (`ctype_digit`) et côté Java (`id > 0`).
- Toujours échapper l'affichage PHP avec `htmlspecialchars` (fait dans `fiche.php`).
- L'API est actuellement publique. Pour la protéger : ajouter un token
  (paramètre ou en-tête) vérifié dans `PatientApiController`, ou utiliser les
  annotations d'authentification du framework (`@Auth`).
- Ne pas exposer PostgreSQL directement ; passer uniquement par Tomcat.

### Dépannage

| Symptôme | Cause probable | Solution |
| --- | --- | --- |
| `Impossible de contacter l'API patient` | Tomcat arrêté ou mauvaise URL | vérifier `http://localhost:8080/Patient/api/patient?id=1` |
| `Patient introuvable` | id absent en base | vérifier la table `patient` |
| Le QR ouvre encore l'ancienne page | QR en cache | supprimer `/usr/local/cdn/patient/*/qrcode/*.jpg` |
| `404` sur `fiche.php` | mauvaise racine PHP | lancer `php -S ... -t php` depuis la racine du projet |
| Le scan depuis un téléphone ne marche pas | `localhost` = téléphone | utiliser l'IP LAN de la machine |
| `NoClassDefFoundError: com/google/gson/Gson` | Gson absent du WAR | vérifier `target/Patient/WEB-INF/lib/gson-*.jar` |
