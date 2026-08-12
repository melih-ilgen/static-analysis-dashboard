> 🎓 **Academic Project Note:** This project was developed as part of the **Software Engineering II** course at Munich University of Applied Sciences (HM). It expands on the static analysis dashboard architecture with custom features, high test coverage, and strict sd&m layering.

# Analysis-Dashboard

Das Analysis-Dashboard ist eine Web-Anwendung, die Warnungen aus der statischen Analyse tabellarisch und grafisch darstellt.
Die Anwendung ist hauptsächlich in Java 21 geschrieben und besteht aus einem Backend und Frontend.
Das Backend nutzt das Spring Framework 7 und aktuell die In-Memory Datenbank H2.
Die Datenbank kann durch entsprechendes Anpassen der Konfigurationsdateien auch auf eine SQL-Datenbank wie MySQL oder Postgres umgestellt werden.
Das Frontend ist in Thymeleaf geschrieben und nutzt verschiedene JavaScript-Bibliotheken.
Die Anwendung kann mit einem beliebigen Browser auf dem eigenen Rechner oder einem Smartphone genutzt werden.
Die Funktionsweise ist an mein [Jenkins Warnings Plugin](https://github.com/jenkinsci/warnings-ng-plugin) angelehnt.

Das Analysis-Dashboard hat nicht viele Features, die Anwendung dient aktuell nur der Vertiefung der Vorlesungsinhalte und soll auch für eine Semesterarbeit überschaubar bleiben.
Nach dem Start der Anwendung sehen Sie im Browser zunächst die Übersicht:

![Willkommensseite des Analysis-Dashboards](doc/intro.png)

Momentan sind folgende Features enthalten: Warnungen können zunächst unabhängig in einer Datei gesammelt werden, beispielsweise über Maven CheckStyle.
Diese Dateien können dann in das Dashboard auf den Server hochgeladen werden.

![Hochladen einer Datei](doc/upload.png)

Im Server wird die hochgeladene Datei verarbeitet und die darin enthaltenen Warnungen werden in die Datenbank geschrieben.
Diese Daten können dann in verschiedenen Reports auf der Weboberfläche dargestellt werden.
Zunächst kann man eine Zusammenfassung der hochgeladenen Reports in einer Tabelle sehen.

![Tabellarische Zusammenfassung der gespeicherten Reports](doc/reports-table.png)

Nach Selektion eines Reports kann man einen Chart mit den verschiedenen Kategorien der Warnungen sehen.

![Grafische Darstellung der Verteilung der enthaltenen Warnungen nach Kategorie](doc/category-chart.png)

Für weitere Details siehe auch die Demo in den Praktika.

## Starten der Anwendung

Die Anwendung lässt über die Entwicklungsumgebung starten, indem Sie in IntelliJ den vordefinierten Runner `AnalysisDashboard` starten.
Wenn Sie Maven und JDK korrekt auf dem eigenen Rechner installiert haben, können Sie die Anwendung auch über die Console mit folgendem Aufruf starten:

```sh
mvn spring-boot:run
```

Die Anwendung startet in diesem `development` Profil innerhalb des eingebetteteen Tomcat Servers mit einer In-Memory Datenbank.
Die Anwendung kann dann im Browser über die URL `http://localhost:8080` erreicht werden.
Sollte der Port `8080` auf Ihrem Rechner anderweitig belegt sein, können Sie diesen in der Konfigurationsdatei `src/main/resources/application.properties` anpassen oder die Umgebungsvariable `PORT` entsprechend setzen.
Laden Sie anschließend jeweils einen statischen Report aus Ihrem `target` Ordner hoch und verifizieren Sie die Funktionsweise der Anwendung.
Zur Vereinfachung ist bereits ein Beispiel-Report in der Anwendung bereitgestellt.

### Docker Unterstützung

Das Projekt ist bereits so konfiguriert, dass die Anwendung über Maven automatisch in ein Docker-Image gepackt werden kann.
Dazu muss das folgende Maven Command ausgeführt werden, dann wird die Anwendung in die lokale Docker-Registry gepackt:

```sh
mvn package jib:dockerBuild
```

Anschließend ist das Image lokal verfügbar und kann über Docker genutzt werden.
Zur einfachen Ausführung des Docker Images ist bereits eine Docker Compose Konfiguration enthalten, die Sie mit folgendem Befehl starten können:

```sh
docker compose up
```

Achtung: Das Docker Image unserer Anwendung ist nicht in einer öffentlichen Registry verfügbar, sondern wird lokal erstellt.
Das bedeutet, dass Sie die Anwendung zunächst mit dem oben genannten Maven Command bauen müssen, damit das Image in Ihrer lokalen Docker-Registry verfügbar ist, bevor Sie die Docker Compose Konfiguration starten können.
Diese Konfiguration startet die Anwendung und zusätzlich den Datenbank-Server PostgreSQL jeweils in einem Docker-Container.
Anschließend ist die Datenbank über die Adresse `jdbc:postgresql://localhost:5432/postgres` und die Anwendung über den Port `http://localhost:8080` erreichbar.
Die Docker-Umgebung ist so konfiguriert, dass das Datenbankschema initial automatisch erstellt wird und die Datenbankinhalte in nachfolgenden Aufrufen persistiert bleiben, damit Sie die Anwendung auch über mehrere Aufrufe hinweg testen können.

## Modul- und Integrationstests

Das vorgegebene Projekt enthält bereits eine umfassende Menge von Modul- und Integrationstests.
Diese lassen sich in der Entwicklungsumgebung starten, indem Sie in IntelliJ den vordefinierten Runner `All tests in analysis-dashboard` starten.
Wenn Sie Maven und JDK korrekt auf dem eigenen Rechner installiert haben, können Sie die Tests auch über die Console mit folgendem Aufruf starten:

```sh
mvn verify
```

## Code Coverage

Die Maven und IntelliJ-Konfiguration ist bereits so eingerichtet, dass die Line und Branch Coverage automatisch gemessen werden.
Um die Code Coverage in IntelliJ anzuzeigen, müssen Sie den Runner mit *Run With Coverage* ausführen.
Anschließend öffnet IntelliJ die Coverage View und zeigt den Quelltext mit den farblich entsprechend markierten Zeilen.
Nach dem Maven Build können Sie den Coverage Report im Verzeichnis `target/site/jacoco` finden.

## Mutation Coverage

Um die Mutation Coverage zu messen, ist im Maven POM (`pom.xml`) die Unterstützung für [PITest](https://pitest.org/) bereits konfiguriert.
Führen Sie dazu den folgenden Maven Befehl in der Console aus:

```sh
mvn verify -P pit
```

Anschließend können Sie den Mutation Coverage Report im Verzeichnis `target/pit-reports` finden.

## Statische Codeanalyse

Neben den dynamischen Tests ist auch die statische Codeanalyse ein wichtiger Bestandteil der Qualitätssicherung.
Die statische Codeanalyse wird in diesem Projekt mit den Tools [Checkstyle](https://checkstyle.sourceforge.io/), [PMD](https://pmd.github.io/), [ErrorProne](https://errorprone.info/) und [SpotBugs](https://spotbugs.github.io/) automatisiert durchgeführt.
Die Konfiguration dieser Tools ist bereits im Projekt enthalten (`etc` Verzeichnis und `pom.xml`) und kann über Maven gestartet werden.
Führen Sie dazu den folgenden Maven Befehl in der Console aus:

```sh
mvn verify
```

Maven gibt dann Warnungen direkt in der Console aus, wenn die statische Codeanalyse Fehler findet.
Alternativ können Sie passende XML-Reports im Verzeichnis `target/` finden.
Das ist natürlich etwas umständlich, daher können Sie die Reports für CheckStyle, SpotBugs und auch PMD in IntelliJ erzeugen, wenn Sie die entsprechenden Plugins installieren.
Aktuell ist eingestellt, dass die statische Codeanalyse bei Fehlern den Build abbricht, damit Sie die Fehler direkt in der Console sehen und beheben können.

Wenn Sie alle Fehler gesammelt in den Reports sehen möchten, können Sie die statische Codeanalyse auch mit einem speziellen Profil starten, dann wird die Verarbeitung bei Fehlern nicht abgebrochen und die Fehler werden in den entsprechenden XML-Reports gesammelt.

```sh
mvn verify -P ci
```

Alternativ sehen Sie all diese Reports auch in der CI/CD Pipeline in GitLab.
Diese werden dort mit meinem [Autograding GitLab Step](https://github.com/uhafner/autograding-gitlab-action) automatisch generiert und in der Pipeline als Merge Request Kommentar angezeigt.

## Java Formatierung

Korrekte Java-Codeformatierung ist ein wichtiger Bestandteil der Qualitätssicherung und trägt zur Lesbarkeit und Wartbarkeit des Codes bei.
Die Java-Formatierung in diesem Projekt wird mit dem Tool
[Spotless](https://github.com/diffplug/spotless) automatisiert durchgeführt.
Dieses Tool bietet eine Vielzahl von Formatierungsregeln für verschiedene Programmiersprachen, einschließlich Java, und unterstützt auch die Integration in Build-Tools wie Maven oder Gradle.
Diese Regeln werden regelmäßig aktualisiert und optimiert, um die Codequalität und die Lesbarkeit zu verbessern.
Wir verwenden hier den Palantir's [Java Format Style Guide](https://github.com/palantir/palantir-java-format) als Standard.
Die Konfiguration für Spotless ist bereits im Projekt enthalten (`pom.xml`) und kann über Maven gestartet werden.
Führen Sie dazu den folgenden Maven Befehl in der Console aus:

```sh
mvn spotless:apply
```

Alternativ können Sie auch die integrierte Spotless-Unterstützung in IntelliJ IDEA nutzen, indem Sie das Plugin "Spotless" über den Marketplace installieren.

## Automatisiertes Refactoring mit Open Rewrite

[Open Rewrite](https://docs.openrewrite.org/) ist ein Tool, mit dem Sie automatisierte Refactorings durchführen können.
Die Konfiguration für Open Rewrite ist bereits im Projekt enthalten (`pom.xml`).
Sie können damit neuen Code auf die aktuelle Codebasis anpassen, beispielsweise um die Migration auf eine neue Java Version oder neue Bibliotheken zu erleichtern.
Stellen Sie vor dem Start von Open Rewrite sicher:

- Alle Tests sind erfolgreich: Nur so ist sicher, dass die Funktionalität erhalten bleibt und sich keine Fehler einschleichen.
- Alle geänderten Dateien sind in einem Commit gesichert: Damit können Änderungen leicht rückgängig gemacht werden, falls etwas schiefgeht.

Starten Sie Open Rewrite mit folgendem Maven Befehl:

```sh
mvn rewrite:run
```

Wie beim manuellen Refactoring ist es wichtig, dass Sie die Tests nach dem Refactoring ausführen, um sicherzustellen, dass die Funktionalität erhalten bleibt.
Ebenso sollten Sie die statische Codeanalyse vor und nach dem Refactoring durchführen, um sicherzustellen, dass die Codequalität erhalten bleibt oder sich sogar verbessert.
Prüfen Sie sicherheitshalber auch die generierten Änderungen, bevor Sie diese in die Codebasis übernehmen, um sicherzustellen, dass sie sinnvoll sind und keine unerwünschten Nebenwirkungen haben.

## Statische Struktur

Wie bereits oben beschrieben, besteht die Anwendung aus zwei Teilen.
Das Backend ist in Java geschrieben und nutzt das Spring Framework.
Das Frontend ist in Thymeleaf geschrieben und nutzt verschiedene JavaScript-Bibliotheken.

Die statische Struktur des Java-Teils ist in folgendem Paket-Diagramm dargestellt.
Alle Klassen sind in einem Package `edu.hm.hafner.dashboard` organisiert, das wiederum in drei Subpackages unterteilt ist: `web`, `usecase` und `persistence`.
Die Klassen im Paket `web` sind für die Kommunikation mit dem Frontend zuständig, die Klassen im Paket `usecase` implementieren die Anwendungsfälle (fachliche Logik) während die Klassen im Paket `persistence` für die Datenhaltung zuständig sind.

![Statische Struktur des Analysis-Dashboards](doc/package.svg)

## Abhängigkeiten

Die Anwendung nutzt verschiedene Bibliotheken und Frameworks.
Die wichtigsten Abhängigkeiten werden automatisch in einem Komponentendiagramm dargestellt.
Dazu wird das [Maven DepGraph Plugin](https://github.com/ferstl/depgraph-maven-plugin) genutzt. Das Plugin ist bereits im POM konfiguriert und kann über den folgenden Maven Befehl in der Console gestartet werden:

```sh
mvn verify -P depgraph
```

Das Plugin erzeugt dann ein passendes UML-Diagramm im Verzeichnis `doc` mit dem Namen `dependency-graph.puml`.
Das Diagramm zeigt die Abhängigkeiten der Anwendung zu anderen Bibliotheken und Frameworks.

![Wichtigste Abhängigkeiten des Analysis-Dashboards](doc/dependency-graph.svg)
