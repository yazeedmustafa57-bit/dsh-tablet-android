# DeepSeek Harness für dein Android-Tablet 📱

Du hast gefragt: Das offizielle **DeepSeek Harness (dsh)** gibt es nur für Windows und Mac –
kannst du es so umbauen, dass es auf deinem **Android-Tablet** funktioniert?

**Ja. Es gibt 3 Wege – ohne dass du einen PC brauchst, geht Weg 1 und 2:**

| Weg | Was | PC nötig? | Kosten |
|---|---|---|---|
| **1. Diese Tablet-App** (PWA) | Chat + Programmieren + Dateien speichern, direkt im Tablet-Browser | ❌ nein | Harness/App kostenlos, DeepSeek-API winziges Guthaben |
| **2. Echtes dsh per Termux** | Das Original von GitHub läuft auf dem Tablet selbst (`npx @deepseek-ai/dsh web`) | ❌ nein | wie oben (API-Key) |
| **3. Echtes dsh auf PC/Server** | dsh läuft woanders, du steuerst es vom Tablet-Browser (Web-Oberfläche ist für kleine Bildschirme gemacht) | ✅ ja (nur zum Laufenlassen) | wie oben |

> Wichtig ehrlich gesagt: **DeepSeek Harness ist Open Source und kostenlos** (github.com/deepseek-ai/deepseek-harness, MIT).
> Das **Modell dahinter (die API) kostet pro Nutzung** – du brauchst einen API-Key von
> [platform.deepseek.com](https://platform.deepseek.com/api_keys) und ein kleines Guthaben (ein paar Euro reichen lange).
> Der kostenlose Chat auf chat.deepseek.com ist etwas anderes als die API.
> Offiziell gibt es **keine Android-App** von DeepSeek – nur Windows/macOS-Desktop und die Web-Oberfläche.
> Diese Tablet-App hier ist eine inoffizielle, deutsche Nachbildung der Harness-Oberfläche für Tablets.

---

## ⭐ Weg 0: Fertige App installieren (schon gebaut – empfohlen!)

Die Datei **`DSH-Tablet.apk`** ist bereits gebaut, getestet und signiert. Du musst nichts programmieren oder bauen:

1. `DSH-Tablet.apk` auf dein Tablet herunterladen (in dieser Session über das Datei-Panel öffnen).
2. Das **APK antippen** → falls gefragt: „Installation aus dieser Quelle erlauben“ (Chrome/Dateien-App) → **Installieren**.
3. App „DSH Tablet“ öffnen → ☰ → **API-Key eintragen** (von platform.deepseek.com, kostet wenig Guthaben) → speichern → loslegen.
4. Die App enthält die Tablet-Oberfläche komplett eingebaut – kein Server, kein PC, kein Termux nötig.
   Gespeicherte Dateien landen in `Download/DSH-Tablet/` auf dem Tablet.
5. Über das ⋮-Menü kannst du optional eine eigene dsh-Adresse eintragen (echtes Harness aus Weg 2/3).

Hinweise: Die APK ist mit einem Test-Schlüssel signiert (für den eigenen Gebrauch ok).
Falls du später eine neue Version installierst und Android meckert, alte App einmal deinstallieren und neu installieren.
Neu bauen geht jederzeit mit `bash build-apk.sh` (braucht JDK + Android SDK).

---

## Weg 1: Tablet-App benutzen (einfachste, empfohlen zum Start)

Dateien in diesem Ordner: `index.html`, `manifest.webmanifest`, `sw.js`, `icon.svg`

### Variante A – auf dem Tablet selbst starten (Termux, kein PC)
1. App **Termux** installieren – aus **F-Droid** (f-droid.org), *nicht* aus dem Play Store (dort ist sie veraltet).
2. Diesen Ordner aufs Tablet kopieren (z. B. USB / Google Drive / E-Mail an dich selbst), Termux öffnen:
   ```bash
   pkg install -y python
   cd /sdcard/Download/<dieser-Ordner>   # dein Ordnername
   bash start.sh
   ```
   Ach ja: beim ersten Mal fragt Termux nach Speicher-Rechten → **Erlauben** tippen.
3. In **Chrome** öffnen: `http://127.0.0.1:8000`
4. Chrome-Menü (⋮) → **„Zum Startbildschirm hinzufügen“** → erscheint wie eine echte App. 🎉

### Variante B – ein Handy/PC startet sie, Tablet ist nur Browser
Auf dem Gerät mit Python: `python3 -m http.server 8000` in diesem Ordner, dann auf dem Tablet
`http://<IP-des-Geräts>:8000` im selben WLAN öffnen.

### In der App
1. ☰ öffnen → Key einfügen → Speichern. Zwei Möglichkeiten:
   - **Komplett kostenlos:** OpenRouter-Key (openrouter.ai/keys, Konto kostenlos, keine Kreditkarte) → unten ein Gratis-Modell wählen, oder
   - **DeepSeek API** (platform.deepseek.com, Guthaben nötig).
   *(Keys bleiben nur auf deinem Tablet, überstehen App-Updates und werden nie weitergegeben. Niemals posten!)*
2. **Sessions:** Jeder Chat wird automatisch gespeichert. „New Session“ öffnet einen neuen Chat –
   der alte bleibt links in der Liste und kann jederzeit wieder geöffnet werden (× löscht ihn, mit Nachfrage).
3. **Fotos & Dateien senden:** Über 📎/+ unten (oder Drag & Drop) Bilder und Textdateien anhängen.
   Bilder gehen mit OpenRouter-Modellen (Modell mit „· Bilder“ wählen), Textdateien wie CSV/JSON/Code gehen immer.
4. Modus „Workspace Write“ wählen, unten Aufgabe schreiben und senden.
5. Antworten mit Code enthalten **„Datei speichern“** – die Datei kommt in deine Dateien-Liste
   und wird auf das Tablet heruntergeladen (Ordner Download).
6. Dateien kannst du auch selbst anlegen (links unter „Dateien auf dem Tablet“).

Beispiel-Aufgaben stehen als ✨-Buttons über dem Eingabefeld.

**Wenn „Failed to fetch“ / Verbindungsfehler kommt:** DeepSeek blockt manchmal den direkten
Browser-Aufruf. Dann Weg 2 (Termux) benutzen – dort läuft alles lokal und zuverlässig.

---

## Weg 2: Echtes DeepSeek Harness direkt auf dem Tablet (Termux)

Das ist das Original von GitHub, läuft aber als Web-Seite im Browser – perfekt für Tablets gebaut.

1. **Termux** aus F-Droid installieren, öffnen.
2. Diese Datei `termux-install.sh` aufs Tablet kopieren und ausführen:
   ```bash
   bash termux-install.sh
   ```
   Das Skript installiert Node.js + Git, lädt `@deepseek-ai/dsh` und startet die Web-Oberfläche.
   ⏰ Erstes Mal dauert es ein paar Minuten → **Tablet ans Ladegerät hängen** und WLAN anlassen.
3. Im Terminal erscheint eine Adresse wie:
   `http://127.0.0.1:3080/?token=xxxx…`
   → **komplette Adresse** in Chrome öffnen (Token = dein Passwort, nicht weitergeben!).
4. In der Oberfläche: **Settings → Models** → DeepSeek API-Key eintragen →
   **Choose workspace** → Ordner `dsh-workspace` wählen → losprogrammieren.
   Der Agent kann dann Dateien schreiben, Ordner durchsuchen und Befehle ausführen.
5. Termux-Fenster **offen lassen**, solange du arbeitest. Später neu starten einfach mit:
   ```bash
   cd ~/dsh-workspace && npx -y @deepseek-ai/dsh web --no-open
   ```

> Grenzen auf dem Tablet: Sehr große Projekte und schwere Plugins (z. B. „Computer Use“) sind
> für Windows/Mac gedacht und laufen auf Android nicht. Normales Programmieren, Dateien, Chat: ja.

---

## Weg 3: dsh läuft auf einem PC/Server, Tablet steuert ihn

Falls du doch irgendwo einen PC oder einen kleinen Server hast:

Auf dem PC (Node.js installieren, dann):
```bash
npx @deepseek-ai/dsh web --host <IP-des-PCs-im-WLAN> --no-open
# Beispiel: npx @deepseek-ai/dsh web --host 192.168.1.25 --no-open
```
⚠️ `--host 0.0.0.0` geht **bewusst nicht** (Sicherheit – dsh wird sonst von jedem im Netz erreichbar).
Der PC muss seine konkrete WLAN-IP bekommen (Windows: `ipconfig`, Mac: Systemeinstellungen → WLAN → IP-Adresse).

Die gedruckte `http://192.168.x.x:3080/?token=…`-Adresse aufs Tablet schicken (z. B. per E-Mail an dich selbst)
und in Chrome öffnen. Tablet und PC müssen im **selben WLAN** sein. Von unterwegs: am besten per
[Tailscale](https://tailscale.com) (kostenlos) – dann ist die Verbindung verschlüsselt und sicher.
**Niemals** den Port 3080 ins offene Internet legen.

---

## Bonus: Android-App als Vorlage `android-webview/` (APK schon gebaut!)

Die App aus `android-webview/` (Java-WebView, startet die eingebaute Tablet-App aus `assets/index.html`)
wurde bereits gebaut: **`DSH-Tablet.apk`** liegt fertig im Paket (siehe Weg 0 oben).
Der Bau lief über `build-apk.sh` (aapt2 + javac + d8 + apksigner) – kein Android Studio nötig.

Zum Selbst-Umbauen: Ordner `android-webview/` in Android Studio öffnen, oder `bash build-apk.sh` ausführen
(braucht JDK 17 + Android SDK: `platforms;android-35`, `build-tools;35.0.0`).
Im ⋮-Menü der App lässt sich die dsh-Adresse (`http://192.168.x.x:3080/?token=…`) eintragen.

Alternativ existiert schon ein Community-Projekt: **dshgo** (github.com/xiazhi88/dshgo) –
Android-App + Plugin, das dsh im LAN erreichbar macht. Inoffiziell – vorher kurz den Code ansehen.

---

## Sicherheit (bitte lesen!)

- **API-Key und `?token=`-Adresse sind wie Passwörter.** Niemandem zeigen, nicht in Chats/Gruppen posten.
- dsh kann Dateien verändern und Befehle ausführen → nur im eigenen WLAN oder per Tailscale nutzen,
  nie in fremden WLANs (Café, Uni) und nie öffentlich ins Internet.
- Der API-Key in Weg 1 wird nur lokal in deinem Browser gespeichert; er verlässt das Tablet nur in Richtung `api.deepseek.com`.
- DeepSeek Harness ist eine **Developer Preview** – es kann Updates mit Änderungen geben.
  Offizielle Hilfe: [deepseek-harness.github.io](https://deepseek-harness.github.io/deepseek-harness/en/guide/quickstart) ·
  [GitHub](https://github.com/deepseek-ai/deepseek-harness) ·
  [API-Key erstellen](https://platform.deepseek.com/api_keys)

## Dateien in diesem Paket

| Datei | Zweck |
|---|---|
| `DSH-Tablet.apk` | **Fertige Android-App** zum direkten Installieren (Weg 0) |
| `build-apk.sh` | Baut die APK neu (JDK + Android SDK nötig) |
| `screenshot-tablet.png`, `screenshot-dsh.png` | So sehen Tablet-App und echtes dsh aus (hier getestet) |
| `index.html` | Tablet-App (Weg 1) – alles in einer Datei, Deutsch, Touch-optimiert |
| `manifest.webmanifest`, `sw.js`, `icon.svg` | „App installieren“ + offline laden |
| `start.sh` | App lokal starten (`http://127.0.0.1:8000`) |
| `termux-install.sh` | Echtes dsh auf dem Tablet installieren & starten (Weg 2) |
| `android-webview/` | APK-Vorlage zum Selbstbauen (Weg „Bonus“) |
| `README.md` | Diese Anleitung |
