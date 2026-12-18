#!/bin/bash
# Tablet-App lokal aufrufen (z. B. in Termux auf dem Tablet):
#   bash start.sh
# Danach in Chrome öffnen: http://127.0.0.1:8000
# Auf dem Tablet: Chrome-Menü -> "Zum Startbildschirm hinzufügen" = wie eine App.
cd "$(dirname "$0")"
echo "DSH Tablet läuft jetzt auf http://127.0.0.1:8000  (Beenden: Ctrl+C)"
python3 -m http.server 8000 --bind 127.0.0.1
