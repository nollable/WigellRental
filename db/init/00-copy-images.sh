#!/bin/bash
# Kopierar bilbilderna till MySQL:s secure_file_priv-katalog, så att 02-seed.sql kan
# läsa in dem med LOAD_FILE(). Körs av MySQL-containern före SQL-filerna (bokstavsordning).
#
# Varför inte montera bilderna direkt på /var/lib/mysql-files/cars? Entrypointen i
# mysql-imagen gör chown på allt i den katalogen, och mot en read-only-montering går det
# inte. Containern skulle då inte starta alls. Bilderna monteras därför read-only på
# /seed-images/cars och kopieras härifrån. Init-skripten körs som mysql-användaren, som
# äger /var/lib/mysql-files. Kopiorna hamnar i containerns eget lager, inte i databasvolymen.
#
# Skriptet körs med set -e (från entrypointen): saknas mappen avbryts initieringen.

mkdir -p /var/lib/mysql-files/cars
cp -r /seed-images/cars/. /var/lib/mysql-files/cars/
echo "00-copy-images.sh: $(ls /var/lib/mysql-files/cars | wc -l) bilder kopierade till /var/lib/mysql-files/cars"
