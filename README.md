# MSE-Projekt

Projektarbeit im Modul **Mobile Software Engineering** (WS 26/27, THM, Fachbereich MNI).

SkinSentry ist eine Android-Anwendung zur lokalen Unterstützung bei der Dokumentation und Einschätzung von Hautstellen. Die Verarbeitung erfolgt möglichst direkt auf dem Gerät; für den MVP ist kein Backend vorgesehen.

## Struktur

| Ordner | Inhalt |
|---|---|
| `android/` | Android-App (Kotlin, Jetpack Compose) |
| `docs/konzept/` | Projektkonzept (Prüfungsleistung, LaTeX + BibTeX) |
| `docs/ui-mock/` | UI-Mocks / Skizzen |
| `.github/workflows/` | GitHub-Actions-Workflows für Continuous Integration |

## Setup

### Voraussetzungen

- [Android Studio](https://developer.android.com/studio)
- JDK 17
- Android SDK

### Android-App

Siehe [`android/README.md`](android/README.md).

## Git-Workflow

Integrationsbranch ist `develop`; `main` enthält nur freigegebene Stände.

Jedes Issue wird in einem eigenen Branch von `develop` umgesetzt, benannt mit Issue-Nummer und Kurzname:

- neue Funktionen: `feature/<issue-nr>-<kurzname>`, z. B. `feature/19-kamera`
- Fehlerbehebungen: `fix/<issue-nr>-<kurzname>`, z. B. `fix/21-kamera-berechtigung`

```bash
git checkout develop
git pull
git checkout -b feature/19-kamera
```

Änderungen werden über einen Pull Request nach `develop` integriert und erst nach grüner CI gemergt. Ein Release erfolgt per Pull Request von `develop` nach `main`; Pull Requests nach `main` sind nur von `develop` erlaubt (geprüft durch `.github/workflows/main-guard.yml`).

Abhängigkeiten zwischen Issues stehen als „Blocked by“ unter „Relationships“. Ein Issue darf beginnen, sobald alle Issues, von denen es abhängt, nach `develop` gemergt sind (Board-Spalte „Merged“). Die Markierung „Blocked“ bei GitHub verschwindet erst, wenn die Issues mit dem Release geschlossen werden.

Befehle im Detail: [`android/README.md`](android/README.md#git-workflow).

## Continuous Integration

GitHub Actions prüft automatisch:

- den Debug-Build
- die Unit-Tests
- Android Lint

Die CI-Pipeline wird bei Pushes auf `feature/**`, `fix/**`, `develop` und `main` sowie bei Pull Requests nach `develop` und `main` ausgeführt.

## Team

- _Name_ – _Rolle_

