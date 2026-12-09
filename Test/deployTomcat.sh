#!/bin/bash
APP_NAME="Framework-Test"
BUILD_DIR="build"
LIB_DIR="WEB-INF/lib"          # ← était "lib"
TOMCAT_WEBAPPS="/home/kamado/Tomcat/tomcat/apache-tomcat-10.0.16/webapps"

# Vérification que le .jar Framework est présent
if [ -z "$(ls $LIB_DIR/*.jar 2>/dev/null)" ]; then
    echo "❌ Aucun .jar trouvé dans $LIB_DIR/. Lance d'abord Framework/deployTest.sh"
    exit 1
fi

# Nettoyage
rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR/WEB-INF/lib"
mkdir -p "$BUILD_DIR/WEB-INF/classes"

# ── Compilation des controllers ────────────────────
mkdir -p build/WEB-INF/classes
find src/ -name "*.java" -print 2>/dev/null > sources.txt
if [ -s sources.txt ]; then
javac -cp "${LIB_DIR}"/*.jar -d "$BUILD_DIR/WEB-INF/classes" @sources.txt
if [ $? -ne 0 ]; then
    rm -f sources.txt
    echo "❌ Erreur de compilation controllers. Abandon."
    exit 1
fi
fi
rm -f sources.txt

# Copier web.xml, .jar et views
cp "web.xml" "$BUILD_DIR/WEB-INF/"
cp "$LIB_DIR/"*.jar "$BUILD_DIR/WEB-INF/lib/"
cp -r ../Framework/src/main/webapp/WEB-INF/views "$BUILD_DIR/WEB-INF/"

# Générer le .war
cd "$BUILD_DIR" || exit
jar -cvf "$APP_NAME.war" .
cd ..

# Déploiement dans Tomcat
cp -f "$BUILD_DIR/$APP_NAME.war" "$TOMCAT_WEBAPPS/"
cp -f "$BUILD_DIR/$APP_NAME.war" "$TOMCAT_WEBAPPS/patients.war"

echo ""
echo "✅ Déploiement de $APP_NAME.war terminé dans Tomcat."
echo "   Redémarrez Tomcat si nécessaire."
echo ""
echo "⏳ Attente du rechargement Tomcat..."
sleep 5
echo "Accueil             : http://localhost:8080/Framework-Test/zeze"
echo "Liste Contrôleurs   : http://localhost:8080/Framework-Test/app/LsControlleur"
echo "Gestion des Mappings: http://localhost:8080/Framework-Test/app/"
echo "view                : http://localhost:8080/Framework-Test/app/andrana"
echo "JSON                : http://localhost:8080/Framework-Test/app/jsonReponse"
echo "JSON 2              : http://localhost:8080/Framework-Test/app/nEwMeth"

echo "=============Patient============"
echo "Login               : http://localhost:8080/patients/login"