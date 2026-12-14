#!/usr/bin/env bash
# Compila backend y frontend (UTF-8), copia resources/ a out/ y ejecuta el juego (requiere JDK 17+).
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out/backend out/frontend
javac -encoding UTF-8 -Xlint:all -d out/backend $(find backend/src -name '*.java')
javac -encoding UTF-8 -Xlint:all -cp out/backend -d out/frontend $(find frontend/src -name '*.java')
cp -r resources out/resources
java -cp out/backend:out/frontend:out/resources com.lovecharm.frontend.LoveCharmApp
