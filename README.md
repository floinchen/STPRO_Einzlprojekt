# Author
Florentine Loreen

## Projektstatus

Das Spiel ist ein rundenbasiertes Champion-Kampfspiel in der Konsole. Zu Beginn wird einer von vier Champions gewählt. Anschließend kämpft dieser nacheinander gegen die drei anderen Champions. Verliert er einen Kampf, endet das Spiel sofort. Zum Schluss zeigt ein Ending Screen die gewonnenen Runden und wie oft welcher Angriff verwendet wurde.

## Überblick

Jeder Champion besitzt drei eigene Fähigkeiten. Der Spieler wählt vor jedem Angriff eine Fähigkeit aus (1 bis 3) oder beendet mit 8 das Spiel; Gegner wählen ihre Fähigkeiten automatisch. Treffer, Ausweichen, Stärke und Schutz werden zufällig anhand der Championwerte bestimmt. Angriffe treffen häufiger als zuvor: Die Trefferchance basiert auf einer höheren Grundchance, und die Ausweichchance ist deutlich geringer. Die Champions stehen sich als schwarz-weiße Textfiguren in der Konsole gegenüber, darüber jeweils ein Lebensbalken. Angriffe werden mit kleinen Animationen dargestellt; danach erscheint das Angriffsergebnis Zeichen für Zeichen.

## Features

Der aktuelle Stand der geplanten und umgesetzten Funktionen wird in [FEATURES.md](FEATURES.md) festgehalten.

## Entwicklung

Das Projekt ist in Java umgesetzt. Der Einstiegspunkt befindet sich in `src/Main.java`.

## Ausführen

Voraussetzung ist ein installiertes JDK (Java 8 oder neuer).

**In IntelliJ IDEA:** Den Projektordner öffnen, `src/Main.java` öffnen und `Main` über den grünen Start-Pfeil ausführen. IntelliJ kompiliert dabei automatisch.

**Im Terminal:** Im Projektordner folgende Befehle ausführen:

```
javac -encoding UTF-8 -d out src/Main.java
java -cp out Main
```

Der erste Befehl kompiliert das Spiel in den Ordner `out`, der zweite startet es. Die Option `-encoding UTF-8` sorgt dafür, dass die Umlaute im Quelltext richtig eingelesen werden.
