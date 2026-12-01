## Android-Entwicklung

Die Android-Anwendung befindet sich in diesem Verzeichnis.

### Voraussetzungen

- Android Studio
- JDK 17
- Android SDK

Das Verzeichnis `android/` kann direkt als Android-Studio-Projekt geöffnet werden.

Vor einem Commit sollten die folgenden Prüfungen lokal erfolgreich durchlaufen:

```bash

./gradlew assembleDebug
./gradlew test
./gradlew lint
```

## Git-Workflow

Die Entwicklung erfolgt in separaten Branches, die von `develop` abzweigen. Branch-Namen enthalten die Issue-Nummer. Weder auf `develop` noch auf `main` wird direkt entwickelt.

Für eine neue Funktion:

```bash
git checkout develop
git pull
git checkout -b feature/<issue-nr>-<kurzname>
```

Beispiel:

```bash
git checkout -b feature/19-kamera
```

Für eine Fehlerbehebung:

```bash
git checkout develop
git pull
git checkout -b fix/<issue-nr>-<kurzname>
```

Beispiel:

```bash
git checkout -b fix/21-kamera-berechtigung
```

Nach Abschluss der Änderungen:

```bash
git add .
git commit -m "#19: Änderung kurz beschreiben"
git push -u origin <branch-name>
```

Anschließend wird ein Pull Request nach `develop` erstellt.

Ein Release erfolgt per Pull Request von `develop` nach `main`. Pull Requests nach `main` sind nur von `develop` erlaubt (`.github/workflows/main-guard.yml`).

## Continuous Integration

Für das Projekt wird GitHub Actions verwendet. Die Android-CI-Pipeline wird automatisch ausgeführt bei:

- Pushes auf `feature/**`
- Pushes auf `fix/**`
- Pushes auf `develop`
- Pushes auf `main`
- Pull Requests nach `develop`
- Pull Requests nach `main`

Die Pipeline prüft automatisch:

- ob die Debug-Version gebaut werden kann (`assembleDebug`)
- ob die Unit-Tests erfolgreich durchlaufen (`test`)
- ob Android Lint ohne Fehler durchläuft (`lint`)

Ein Pull Request wird erst nach erfolgreichem Durchlauf der CI-Pipeline in `develop` gemergt.