#!/data/data/com.termux/files/usr/bin/bash
# ============================================================
# DeepSeek Harness (echtes dsh) DIREKT auf dem Android-Tablet
# installieren und als Web-Oberfläche unter 127.0.0.1:3080 starten.
# Kein PC nötig. Ausführen in der App "Termux" (aus F-Droid!).
# ============================================================
set -e

echo "== 1/5  Termux einrichten =="
termux-setup-storage || true          # fragt nach Speicher-Freigabe -> Erlauben tippen
termux-wake-lock || true               # verhindert, dass Android Termux abschaltet

echo "== 2/5  Node.js + Git installieren (kann ein paar Minuten dauern) =="
pkg update -y && pkg upgrade -y
pkg install -y nodejs git

NODE_V=$(node -v)
echo "Node-Version: $NODE_V"
case "$NODE_V" in
  v2[2-9]*|v[3-9][0-9]*|v[0-9][0-9][0-9]*) : ;;  # 22+ ok
  *) echo "WARNUNG: Node 22+ empfohlen. Falls npx unten meckert, zuerst 'pkg install nodejs-lts' versuchen." ;;
esac

echo "== 3/5  Arbeitsordner anlegen =="
mkdir -p "$HOME/dsh-workspace"
cd "$HOME/dsh-workspace"

echo "== 4/5  DeepSeek Harness herunterladen (erstes Mal: einige Minuten, Tablet ans Ladegerät!) =="
# Baut nichts selbst: laedt das offizielle npm-Paket @deepseek-ai/dsh
npx -y @deepseek-ai/dsh --version || true

echo "== 5/5  Web-Oberflaeche starten =="
echo
echo "  >>> Es erscheint gleich eine Adresse wie:"
echo "  >>> http://127.0.0.1:3080/?token=xxxxxxxx"
echo "  >>> Diese KOMPLETTE Adresse in Chrome auf dem Tablet oeffnen."
echo "  >>> Danach: Settings -> Models -> DeepSeek API-Key eintragen,"
echo "  >>> dann 'Choose workspace' -> ~/dsh-workspace auswaehlen."
echo "  >>> Dieses Fenster offen lassen, solange du arbeitest."
echo
exec npx -y @deepseek-ai/dsh web --no-open
