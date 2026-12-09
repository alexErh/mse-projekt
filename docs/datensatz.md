# Datensatzentscheidung für das MSE-Training
**Stand 8. Dezember 2026 · Entscheidung für den Kursprototyp:** PAD-UFES-20 V1 allein für das überwachte Training auf Smartphone-Fotos verwenden. Gegenstand der Prüfung sind die veröffentlichten Datensatzlizenzen für den Studienzweck. Die medizinische Eignung der App ist eine gesonderte Frage.

## Kandidaten und Lizenzbedingungen

| Quelle und eindeutig geprüfter Umfang | Lizenz | Nutzbarkeit im Studienprojekt |
|---|---|---|
| [PAD-UFES-20 V1, Mendeley Data](https://data.mendeley.com/datasets/zr7vgbcyr2/1), DOI 10.17632/zr7vgbcyr2.1 | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/deed.de) | Training, Bearbeitung und Weitergabe unter den Lizenzbedingungen möglich. Bei Veröffentlichung von Bildmaterial Urheber, Quelle und Lizenz angeben, Bearbeitungen kennzeichnen und vorhandene Rechtehinweise erhalten. |
| [HAM10000, veröffentlichte ISIC-Sammlung 212](https://api.isic-archive.com/collections/212/), [Publikation](https://doi.org/10.1038/sdata.2018.161) | CC BY-NC 4.0 laut Sammlung | Nichtkommerzielles Kursprojekt unter Namensnennung und Lizenzbedingungen grundsätzlich möglich. Bei Weiterverwendung den konkreten Bezugsweg dokumentieren. Eine kommerzielle App benötigt eine dafür geeignete Rechtebasis. |
| [ISIC Challenge 2018, Task 3 Training](https://challenge.isic-archive.com/data/) | CC BY-NC laut Challenge-Seite, dort stehen die verlangten Quellenangaben | Für nichtkommerzielles Kurstraining mit den angegebenen Credits geeignet. Der Klassifikationstrainingssatz enthält HAM10000. Für andere Jahrgänge oder individuelle Archivbilder die jeweils ausgewiesene Lizenz prüfen. [ISIC-FAQ](https://www.isic-archive.com/blank-1) |

**Quellenvermerk für Projektbericht und Demo:** Pacheco, A. G. C. et al. (2020), *PAD-UFES-20*, Mendeley Data, V1. Bearbeitung im MSE-Projekt: RGB-Konvertierung, Skalierung mit Rand, Spiegelung im Training und Zusammenfassung der Diagnosecodes. [Originaldaten und vollständige Autorenliste](https://doi.org/10.17632/zr7vgbcyr2.1) · [Lizenz](https://creativecommons.org/licenses/by/4.0/)

## Warum zunächst ein Datensatz?
PAD enthält 2.298 klinische Smartphone-Aufnahmen von 1.641 Läsionen bei 1.373 Personen. Damit ist der Aufnahmeweg näher an der geplanten Kamera-App. Klinisch aufgenommene Fotos unterscheiden sich dennoch von frei aufgenommenen Nutzerfotos. HAM10000 und die genannte ISIC-Challenge enthalten dermatoskopische Aufnahmen. Das wahllose Mischen erschwert die Interpretation der Testleistung. Zudem würde ein Zusammenführen von HAM10000 und ISIC 2018 Task 3 dieselben Beispiele mehrfach einbringen. [PAD](https://data.mendeley.com/datasets/zr7vgbcyr2/1) · [HAM10000](https://doi.org/10.1038/sdata.2018.161) · [ISIC](https://challenge.isic-archive.com/data/)

Ein späteres getrenntes Vortraining auf Dermatoskopie und anschließendes Fine-Tuning auf PAD lässt sich gegen diese Baseline testen. Dafür Quellen und Lizenzpflichten separat dokumentieren, Duplikate vor der Aufteilung entfernen und denselben zurückgehaltenen Smartphone-Testfold für die abschließende Bewertung verwenden. HAM10000 bündelt aktinische Keratosen und Morbus Bowen unter `akiec`. Nach der unten gewählten Definition liegen sie in verschiedenen Stufen. Das Sammellabel eignet sich daher ohne weitere Annotation nicht als gemeinsames Trainingsziel.

## Drei Projektklassen
Die Einteilung beschreibt die hinterlegte Referenzdiagnose. Es fehlen validierte Labels für individuelle Krebswahrscheinlichkeit und zeitliche Dringlichkeit. Das Projekt trainiert eine dreiklassige Bildklassifikation mit fester Ausgabereihenfolge.

| Index | Stufe | Originaldiagnose in PAD | Begründung |
|---|---|---|---|
| 0 | niedrig | NEV (Nävus), SEK (seborrhoische Keratose) | Im Datensatz als gutartige Veränderungen klassifiziert. |
| 1 | mittel | ACK (aktinische Keratose) | Präkanzeröse Veränderung. Ein Teil kann sich zu einem Plattenepithelkarzinom entwickeln. |
| 2 | hoch | BCC (Basalzellkarzinom), SCC (Plattenepithelkarzinom einschließlich Morbus Bowen), MEL (Melanom) | Krebsdiagnosen. PAD fasst Morbus Bowen als SCC in situ mit SCC zusammen. |

Die drei Krebsdiagnosen wurden laut Autoren durch Biopsie bestätigt. Für andere Diagnosen liegen teilweise klinische Experteneinschätzungen vor. Diese Unterschiede in der Referenzqualität gehören zur Interpretation der Metriken. [Datensatzbeschreibung](https://data.mendeley.com/datasets/zr7vgbcyr2/1) · [AAD zu aktinischer Keratose](https://www.aad.org/member/clinical-quality/guidelines/actinic-keratosis)

## Verzerrungen und UC-02
- **Hauttyp:** In einer Auswertung mit dokumentiertem Fitzpatrick-Typ dominieren II und III. Typ V war zehnmal vertreten, Typ VI einmal. Eine hohe Gesamt-Accuracy liefert für so kleine Gruppen kaum Evidenz. Fitzpatrick beschreibt die Reaktion auf Sonne und ist nur ein indirektes Maß für Hautfarbe. [Verteilung, Tabelle 1](https://pmc.ncbi.nlm.nih.gov/articles/PMC12188081/)
- **Alter und Auswahl:** Das berichtete mittlere Alter beträgt 60,5 Jahre. Die Rekrutierung erfolgte über ein dermatologisches Versorgungsprogramm in Brasilien. Alter, Auswahl der fotografierten Läsionen und Aufnahmebedingungen begrenzen die Übertragbarkeit auf jüngere Personen sowie auf eine ungefilterte App-Nutzung. [Altersverteilung](https://pmc.ncbi.nlm.nih.gov/articles/PMC12188081/) · [Datenpublikation](https://doi.org/10.1016/j.dib.2020.106221)
- **UC-02 / UC-07:** Das [Projektkonzept](konzept/Konzept.md) schließt unter 18-Jährige, Fitzpatrick-Typ V und VI sowie Aufnahmen von Schleimhäuten und Nägeln aus. Der [Meilensteinplan](Meilensteinplan.md) ergänzt offene Wunden sowie durch Haare oder Tattoos verdeckte Stellen. Die App verweist ausgeschlossene Fälle zur ärztlichen Abklärung. In PAD sind Alter und teilweise Phototyp verfügbar. Die grobe Körperregion genügt für den Ausschluss von Nagel- und Schleimhautaufnahmen nicht, Wunden und Verdeckungen sind nicht zuverlässig annotiert. Der Trainingslauf bewertet die gesamte PAD-Stichprobe. Seine Kennzahlen gelten daher für diesen internen Testsplit; die UC-02-Eignungsprüfung ist Aufgabe der App.
- **Auswertung:** Aufteilung nach Patient statt Bild. Das Notebook zeigt Häufigkeiten nach Diagnose, Alter und Hauttyp, korrekte Zuordnungen je Untergruppe samt Personenanzahl und für jede Originaldiagnose die vorhergesagte Stufe. Bei geringer Fallzahl bleiben Untergruppenwerte deskriptiv.

## Lokale Ablage und Start
1. Die zentrale `.gitignore` im Projektstamm schließt `ki/data/` und `ki/runs/` aus. Ab Repository-Wurzel mit `git check-ignore -v ki/data/pad-ufes-20/metadata.csv` prüfen. `git ls-files -- ki/data` sollte leer bleiben.
2. Unter Windows in einer PowerShell ab Repository-Wurzel ausführen:

   ```powershell
   py -3.11 -m venv ki/.venv
   ki/.venv/Scripts/python.exe -m pip install -r ki/requirements.txt
   ```

3. `ki/hautlaesionen.ipynb` in PyCharm oder VS Code öffnen und `ki/.venv/Scripts/python.exe` als Kernel wählen. Beim ersten Durchlauf lädt das Notebook automatisch die Original-CSV und drei Bildarchive. Alternativ die Dateien auf der [Downloadseite](https://data.mendeley.com/datasets/zr7vgbcyr2/1) laden, `metadata.csv` in `ki/data/pad-ufes-20/` legen und die drei Bildarchive darunter entpacken. Rund 3,6 GB Download und zusätzlich Platz für Bilder und Checkpoints einplanen. [Dateiliste](https://pyhealth.readthedocs.io/en/latest/api/datasets/pyhealth.datasets.PADUFES20Dataset.html)
4. Während des Trainings stehen unter `ki/runs/pad-mobilenet-v1/` Lernkurven, CSV-Verlauf und Checkpoints. Nach der Schlussauswertung liegen dort `best.keras`, Testmetriken, Vorhersagen und Konfusionsmatrix. Bei Abbruch denselben Lauf erneut starten. Für neue Experimente einen neuen Laufnamen wählen.

### Lokaler HAM10000-Vergleichsbestand
Als Ablage ist `ki/data/ham10000/` vorgesehen. Das Archiv `ISIC2018_Task3_Training_Input.zip` enthält die 10.015 JPEG-Bilder sowie Lizenz- und Attributionsdateien. Die Diagnoselabels sind ein [separater Download](https://isic-archive.s3.amazonaws.com/challenges/2018/ISIC2018_Task3_Training_GroundTruth.zip). Für den PAD-Trainingslauf wird HAM10000 nicht benötigt.
