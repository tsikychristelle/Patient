#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="/home/tsiky-christelle/Documents/S5/Mr_Naina/Projet/Framework/Patient/"
TOMCAT_HOME="/usr/share/tomcat10"
DEPLOY_DIR="/var/lib/tomcat10/webapps"
APP_NAME="Patient"

cd "$PROJECT_DIR"

echo "Compilation du projet..."
mvn clean package -Dmaven.compiler.parameters=true

WAR_FILE="$PROJECT_DIR/target/$APP_NAME.war"
EXPLODED_DIR="$DEPLOY_DIR/$APP_NAME"
DEPLOY_WAR="$DEPLOY_DIR/$APP_NAME.war"

if [ ! -f "$WAR_FILE" ]; then
  echo "Erreur: WAR introuvable: $WAR_FILE"
  exit 1
fi

echo "Nettoyage de l'ancienne version..."
sudo rm -rf "$EXPLODED_DIR" "$DEPLOY_WAR"

echo "Déploiement dans Tomcat..."
sudo cp "$WAR_FILE" "$DEPLOY_WAR"

# echo "Redémarrage de Tomcat..."
# "$TOMCAT_HOME/bin/shutdown.sh" || true
# sleep 2
# "$TOMCAT_HOME/bin/startup.sh"
sudo systemctl restart tomcat10
echo "Déploiement terminé: http://localhost:8080/$APP_NAME/"