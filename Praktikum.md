---
title: Software-Engineering Modularbeit
semester: Sommersemester 2026
author: Elias Franke
---
<h1 align="center" style="font-weight: 900; text-transform: uppercase; margin-bottom: 0;">
  Software Engineering 2 ModA
</h1>
<p align="center"><b>Freitag | RAUM R3.017 | 15:15–16:45</b></p>

---

<!-- TOC -->
* [Organisatorisches](#organisatorisches)
* [Vorgaben](#vorgaben)
  * [Branches](#branches)
  * [Tests](#tests)
  * [erste Aufgabe](#erste-aufgabe)
    * [für freiwillige Abgabe](#für-freiwillige-abgabe)
<!-- TOC -->

---


# Organisatorisches
Ist und bleibt Modularbeit
Gruppe 40
Gruppenwechsel nicht möglich
Alle Aufgaben anfangs gestellt
Individuelle Note pro Person
Bei Zusammenarbeit gemeinsame Teilnote
Bei Eigenleistung eigene Note

**Antritt ab erstem Commit**
**Erster Commit bis zum 15.04.**
ansonsten Teilnahme nicht mehr möglich

***28.06. 23:59 Finale Abgabe***

Intellij 2025.3/2026.1
Update Kit 21 oder 25
Maven 3.9.x für kommondozeile
Git 2.x (check with git --version)
jede Person in eignem Branch
**BEIM MERGEN SQUASH COMMIT** Wird benotet

# Vorgaben
für jedes Feature ein Branche/ für jede Aufgabe
wenn drinn steht pro Team kann aufgeteilt werden
wenn es heißt pro Teammitglied soll pro Person gemacht werden
Jeder Aufgabencommit wird pro Person gewertet.
Es gibt AddOn Bullet Points um die 1, zu erreichen
**TERMINPLANUNG IST TEAMSACHE**

## Branches
Es gibt 1 Branch
Alle Finalen Abgaben direkt in den Mainbranch mergen.
Müssen dieses mal nicht auf Prof Freigabe warten.
pro Feature/ Aufgaben eigene Merges
empfohlen sind kleine Änderungen.
Sprache der Merge messages
Mindestens 1 Review pro Merge

## Tests
Quality Monitor gibt die Tests und Architektur Tests.
Code Coverage ==> 100 % des codes Testen
Checkstyle und Spotbugs verwenden und auf 100%

## erste Aufgabe
Hello World
3 Mergerequests
jeder ein Bild oder Icon

src/main/java/edu/hm/hafner/dashboard/web/AnalysisDashboardController.java
/team als get hinzugefügt um die Anfrage an den Richtigen Punkt weiterzuleiten.
SurpressMutation eingefügt da eine einfache Weiterleitung zu überprüfen nicht im Verhältnis zum Aufwand steht.

Frontend
src/main/resources/templates/team.html erstellt
added a HTML file with name team.html
Einbauen der Teammitglieder
# TODO für alle: die Komponenten der html klasse verstehen und einfügen
genaue anweisungen siehe team.html

bilder
src/main/resources/static/images/
hier fügt ihr eure Bilder ein

für navigationsmenu
src/main/resources/templates/fragments/layout.html erweitern
in header ergänzt damit das team auch angezeigt wird
## Test aufgabe 2.1
in AnalysisDashboardControllerITest test schreiben für die coverage der neuen Seiten

### für freiwillige Abgabe
design der Seite überarbeiten
