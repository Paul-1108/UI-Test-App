
# PaceTest – Wear OS Forschungsprototyp

## 1. Projektkontext

Diese App entsteht im Rahmen einer Bachelorarbeit im Studiengang
Media Engineering an der TH Nürnberg.

Titel der Bachelorarbeit:

"Entwicklung eines eventtauglichen Systems zur Bestimmung von
Lauftempo ohne GPS, mit Anwendung auf Hybrid-Sport-Veranstaltungen"

Das langfristige Ziel der Bachelorarbeit ist ein System zur
GPS-unabhängigen Tempobestimmung bei Sportveranstaltungen wie HYROX.
Hierfür sollen perspektivisch externe Messlinien verwendet werden,
die Athleten beim Überqueren erfassen.

Diese App ist ausdrücklich NICHT das spätere Gesamtsystem.

Sie dient ausschließlich als Forschungsprototyp für erste UI- und
Nutzertests. Sie darf eine Wegwerf-App sein und muss keine technische
Grundlage für das spätere System bilden.

GPS wird in dieser App lediglich zur Simulation eines
messlinienbasierten Tracking-Systems verwendet.

## 2. Untersuchungsziele

Mit der App sollen insbesondere folgende Fragen untersucht werden:

- Welche Messlinienabstände sind für Läufer sinnvoll?
- Wie häufig muss die Pace aktualisiert werden?
- Ab wann wird eine verzögerte Pace-Aktualisierung als störend empfunden?
- Welche Informationen benötigen Athleten während des Laufens?
- Welchen Mehrwert bieten zusätzliche Informationen wie Herzfrequenz,
  Durchschnittspace und Distanz?
- Wie hilfreich ist eine diskrete Fortschrittsanzeige?
- Welche Informationen sind während einer HYROX-Station relevant?
- Wie gut lassen sich die Informationen unter körperlicher Belastung
  erfassen?

Die Ergebnisse können später Einfluss auf die Anforderungen an das
eigentliche Tracking-System und dessen Benutzeroberfläche haben.

## 3. Entwicklungsumgebung

- IDE: Android Studio
- Programmiersprache: Kotlin
- Plattform: Wear OS
- Zielgerät: Samsung Galaxy Watch 5 Pro
- Display: Rund
- UI-Framework: Jetpack Compose for Wear OS
- Minimum SDK: API 30, sofern im bestehenden Projekt so konfiguriert
- Entwicklungssystem: Windows
- Deployment: Wireless ADB Debugging

Das Android-Studio-Projekt wurde bereits angelegt.
Die Uhr wurde erfolgreich mit Android Studio verbunden.

Vor Änderungen zunächst die bestehende Projektstruktur,
Gradle-Konfiguration und vorhandenen Abhängigkeiten überprüfen.

Keine bestehenden Versionsnummern ohne konkreten Grund verändern.

## 4. Grundlegende Entwicklungsprinzipien

Die App soll:

- vollständig auf der Smartwatch laufen,
- ohne verbundenes Smartphone funktionieren,
- ohne Internetverbindung funktionieren,
- möglichst wenig Nutzerinteraktion erfordern,
- einfach zu entwickeln und zu testen sein,
- während sportlicher Belastung gut bedienbar sein,
- zuverlässig und nachvollziehbar arbeiten.

Die App benötigt ausdrücklich KEIN:

- Backend
- Smartphone-Companion-App
- Benutzerkonto
- Authentifizierung
- Cloud-Speicher
- Datenbanksystem
- komplexes Architekturkonzept
- Dependency-Injection-Framework
- Multi-Modul-Projekt
- plattformübergreifendes Framework
- produktionsreifes Design

Overengineering vermeiden.

Eine einfache Trennung von UI, Sensorik und Workout-Logik ist
ausreichend. Die Architektur muss nicht für das spätere
Bachelorarbeits-System wiederverwendbar sein.

## 5. Startkonfiguration

Vor Beginn eines Trainings sollen folgende Einstellungen
vorgenommen werden können.

### 5.1 Trainingsmodus

Zwei Trainingsmodi:

1. Laufen
2. HYROX

#### Laufen

Eine durchgehende Laufphase ohne Stationswechsel.

Das Training wird manuell gestartet und beendet.

#### HYROX

Abwechselnde Lauf- und Stationsphasen.

Beispiel:

RUN 1 -> STATION 1 -> RUN 2 -> STATION 2 -> RUN 3

Die Anzahl der Phasen ist nicht fest vorgegeben.

Es sollen auch verkürzte HYROX-Simulationen möglich sein.

Das Training beginnt immer mit einer Laufphase.

Phasenwechsel erfolgen ausschließlich manuell durch den Benutzer.

### 5.2 Informationsmodus

Zwei Informationsmodi:

1. Minimal
2. Erweitert

#### Minimal

Während des Laufens:

- Segment-Pace

Während einer Station:

- Verstrichene Stationszeit

#### Erweitert

Während des Laufens:

- Segment-Pace
- Durchschnittspace der aktuellen Laufphase
- Aktuelle Herzfrequenz
- Diskrete zurückgelegte Distanz
- Segmentierter Fortschrittsring (nur im HYROX-Modus)

Während einer Station:

- Verstrichene Stationszeit
- Aktuelle Herzfrequenz

### 5.3 Messintervall

Folgende Messintervalle müssen auswählbar sein:

- 50 Meter
- 100 Meter
- 150 Meter
- 200 Meter

Das Messintervall bestimmt den Abstand zwischen zwei virtuellen
Messlinien und damit die Aktualisierungsfrequenz der Pace.

Das Messintervall ist unabhängig vom Informationsmodus.

### 5.4 Laufphasenlänge

Nur im HYROX-Modus verfügbar.

Der Benutzer kann die geplante Länge einer Laufphase in Metern
einstellen.

Beispiele:

- 400 m
- 600 m
- 1000 m

Die Länge soll frei konfigurierbar sein.

Die konfigurierte Länge dient zur Berechnung des
segmentierten Fortschrittsrings.

Sie löst KEINEN automatischen Phasenwechsel aus.

Im normalen Laufmodus wird keine Laufphasenlänge benötigt.

### 5.5 Trainingsstart

Das Training wird erst nach Bestätigung der Konfiguration gestartet.

Vor dem Start sollte sichergestellt werden, dass ein ausreichend
brauchbares GPS-Signal verfügbar ist.

Falls GPS noch nicht verfügbar ist, soll dies dem Benutzer
verständlich angezeigt werden.

## 6. Virtuelle Messlinien

### 6.1 Grundprinzip

Die App simuliert ein externes Messliniensystem.

Die Uhr ermittelt kontinuierlich die zurückgelegte Distanz
mithilfe von GPS-gestützten Trainingsdaten.

Sobald eine konfigurierte Distanzschwelle erreicht wird,
wird ein virtuelles Messereignis ausgelöst.

Beispiel bei 100 m Messintervall:

- 0 m: Laufphasenstart
- 100 m: Messereignis 1
- 200 m: Messereignis 2
- 300 m: Messereignis 3
- usw.

Die Messlinien werden anhand der kumulierten zurückgelegten
Distanz simuliert, nicht anhand fest eingetragener geografischer
Koordinaten.

Dadurch soll die App auf beliebigen Laufstrecken funktionieren.

Der Benutzer soll während des Laufens keine Messlinien
manuell auslösen müssen.

### 6.2 Diskrete Aktualisierung

Folgende Informationen dürfen ausschließlich beim Erreichen
einer virtuellen Messlinie aktualisiert werden:

- Segment-Pace
- Durchschnittspace
- Angezeigte Distanz
- Fortschrittsring

Zwischen zwei Messlinien bleiben diese Werte unverändert.

Beispiel bei 100 m Messintervall:

GPS-Distanz | Angezeigte Distanz
0 m         | 0 m
48 m        | 0 m
103 m       | 100 m
185 m       | 100 m
202 m       | 200 m
283 m       | 200 m
301 m       | 300 m

Keine kontinuierliche oder interpolierte Distanzanzeige.

Keine kontinuierliche GPS-Pace anzeigen.

Keine künstliche Glättung der angezeigten Pace zwischen
Messereignissen.

Diese Einschränkungen sind für den wissenschaftlichen
Versuchsaufbau ausdrücklich gewollt.

### 6.3 Erkennung von Messlinienüberquerungen

GPS- beziehungsweise Distanzmessungen können eine Messschwelle
überschreiten, ohne exakt auf dieser zu liegen.

Beispiel:

- Messung A: 97 m
- Messung B: 104 m
- Virtuelle Messlinie: 100 m

Der Zeitpunkt der Messlinienüberquerung sollte nach Möglichkeit
zwischen den beiden Messzeitpunkten linear interpoliert werden.

Hierbei handelt es sich ausschließlich um eine interne
Zeitinterpolation zur genaueren Bestimmung des Messereignisses.

Die angezeigte Distanz bleibt trotzdem diskret.

Jede Messlinie darf nur einmal ausgelöst werden.

Falls mehrere Messschwellen zwischen zwei Distanzmessungen liegen,
müssen diese in der richtigen Reihenfolge verarbeitet werden.

Offensichtlich fehlerhafte GPS- oder Distanzsprünge dürfen
nicht unkontrolliert Messereignisse auslösen.

Bei längeren Datenlücken sollen keine scheinbar präzisen
Messwerte erfunden werden.

## 7. Pace-Berechnung

Die Pace wird selbst aus den virtuellen Messereignissen berechnet.

Die von GPS oder Wear OS direkt gelieferte Pace darf nicht
für die eigentliche Trainingsanzeige verwendet werden.

Sie darf zu Debugging- oder Vergleichszwecken ausgelesen werden.

### 7.1 Segment-Pace

Die Segment-Pace beschreibt das durchschnittliche Lauftempo
zwischen den letzten beiden virtuellen Messlinien.

Formel:

segmentPaceSecondsPerKm =
segmentDurationSeconds / (segmentDistanceMeters / 1000.0)

Beispiel:

- Segmentdistanz: 100 m
- Segmentzeit: 30 s
- Segment-Pace: 300 s/km = 5:00 min/km

Die Segment-Pace ist die zentrale Information während des Laufens.

Vor Erreichen der ersten Messlinie wird keine Pace angezeigt.

Platzhalter: --:--

Der Beginn einer Laufphase gilt als erstes zeitliches
Referenzereignis bei Distanz 0 m.

### 7.2 Durchschnittspace

Die Durchschnittspace beschreibt das durchschnittliche
Lauftempo der gesamten aktuellen Laufphase bis zur zuletzt
erreichten virtuellen Messlinie.

Formel:

averagePaceSecondsPerKm =
elapsedRunningSeconds / (confirmedDistanceMeters / 1000.0)

Für elapsedRunningSeconds ist die Zeit zwischen dem Beginn
der Laufphase und dem letzten Messereignis zu verwenden.

Nicht die aktuelle, kontinuierlich weiterlaufende Zeit verwenden.

Die Durchschnittspace wird nur bei Messereignissen aktualisiert.

Keine arithmetische Mittelung einzelner Segment-Pace-Werte,
da Segmente unterschiedlich lang sein können.

Im HYROX-Modus wird die Durchschnittspace bei jeder neuen
Laufphase zurückgesetzt.

Im normalen Laufmodus bezieht sie sich auf den gesamten Lauf
seit Trainingsbeginn.

### 7.3 Darstellung

Pace-Werte werden im Format min:ss dargestellt.

Beispiele:

- 4:52
- 5:06
- 6:15

Die Einheit ist min/km.

Die Durchschnittspace soll beispielsweise als "Ø 5:06"
angezeigt werden.

Division durch null und ungültige Werte müssen verhindert werden.

## 8. Distanz

Es wird zwischen zwei Distanzwerten unterschieden.

### 8.1 Interne Distanz

Kontinuierlich erfasste GPS-gestützte Distanz.

Wird ausschließlich intern zur Erkennung virtueller
Messlinien und gegebenenfalls für Debugging verwendet.

### 8.2 Bestätigte Distanz

Distanz der zuletzt erreichten virtuellen Messlinie.

Wird im erweiterten Modus angezeigt.

Die bestätigte Distanz wird ausschließlich durch
Messereignisse aktualisiert.

Bei Beginn einer neuen Laufphase:

- Distanz auf 0 setzen
- Messlinienzählung zurücksetzen
- Segment-Pace zurücksetzen
- Durchschnittspace zurücksetzen
- Fortschrittsring zurücksetzen

Während Stationsphasen zurückgelegte Distanzen dürfen
nicht zur nächsten Laufphase hinzugerechnet werden.

Falls Health Services eine kumulierte Gesamtdistanz liefert,
kann beim Beginn einer Laufphase ein neuer Distanz-Offset
gespeichert werden.

## 9. Segmentierter Fortschrittsring

Der Fortschrittsring wird ausschließlich im erweiterten
HYROX-Modus während einer Laufphase angezeigt.

### 9.1 Grundprinzip

Der äußere Bereich des runden Smartwatch-Displays wird
für einen segmentierten Ring verwendet.

Jedes Ringsegment repräsentiert einen Messabschnitt.

Abgeschlossene Segmente werden farblich hervorgehoben.

Noch nicht abgeschlossene Segmente bleiben dunkelgrau.

Die Anzahl der Segmente ergibt sich aus der konfigurierten
Laufphasenlänge und dem Messintervall.

segmentCount = ceil(runLengthMeters / intervalMeters)

Beispiele bei 1000 m Laufphasenlänge:

- 50 m Intervall: 20 Segmente
- 100 m Intervall: 10 Segmente
- 150 m Intervall: 7 Segmente
- 200 m Intervall: 5 Segmente

### 9.2 Aktualisierung

Ein Ringsegment wird erst vollständig eingefärbt, wenn
die entsprechende virtuelle Messlinie erreicht wurde.

Keine kontinuierliche Füllanimation zwischen Messlinien.

Der Ring beginnt bei 12 Uhr und füllt sich im Uhrzeigersinn.

Zwischen den Segmenten sollen kleine sichtbare Abstände liegen.

### 9.3 Nicht teilbare Laufphasenlänge

Falls die Laufphasenlänge nicht vollständig durch das
Messintervall teilbar ist, wird das letzte Segment verkürzt.

Beispiel:

Laufphasenlänge: 1000 m
Messintervall: 150 m

Messlinien:

- 150 m
- 300 m
- 450 m
- 600 m
- 750 m
- 900 m
- 1000 m

Die ersten sechs Segmente repräsentieren jeweils 150 m.
Das letzte Segment repräsentiert 100 m.

Das letzte Segment soll auch grafisch proportional
kleiner dargestellt werden.

Bei der Pace-Berechnung muss die tatsächliche Länge
des jeweiligen Segments verwendet werden.

### 9.4 Erreichen der geplanten Laufphasenlänge

Sobald die konfigurierte Laufphasenlänge erreicht wird:

- Der Ring ist vollständig gefüllt.
- Die App bleibt in der Laufphase.
- Es findet kein automatischer Phasenwechsel statt.

Falls der Benutzer weiterläuft:

- Der Ring bleibt vollständig gefüllt.
- Weitere virtuelle Messlinien werden im gewählten
  Messintervall ausgelöst, ausgehend von der letzten Messlinie.
- Segment-Pace, Durchschnittspace und Distanz werden
  weiterhin aktualisiert.

Beim Wechsel in eine Stationsphase verschwindet der Ring.

Bei der nächsten Laufphase ist der Ring wieder leer.

## 10. HYROX-Phasenwechsel

### 10.1 Grundprinzip

HYROX besteht aus abwechselnden Lauf- und Stationsphasen.

Phasenwechsel werden ausschließlich manuell durch den
Benutzer ausgelöst.

Begründung:

Im späteren realen System existieren physische Messlinien,
die Lauf- und Stationsbereiche voneinander trennen.

Diese Grenzen sollen im Forschungsprototyp durch
manuelle Interaktionen simuliert werden.

Eine GPS-basierte Erkennung von Stationsbereichen würde
eine vorherige geografische Erfassung der Übungsorte
erfordern und zusätzliche Fehlerquellen erzeugen.

### 10.2 Wechsel von Lauf zu Station

- Laufphase beenden
- Stationszeit bei 0 starten
- Pace-Anzeigen ausblenden
- Distanzanzeige ausblenden
- Fortschrittsring ausblenden
- Virtuelle Zwischenmesslinien deaktivieren
- GPS nach Möglichkeit aktiv lassen
- Herzfrequenzmessung weiterführen, sofern aktiviert

### 10.3 Wechsel von Station zu Lauf

- Stationszeit beenden
- Neue Laufphase beginnen
- Neuen Startzeitpunkt speichern
- Neuen Distanz-Offset setzen
- Bestätigte Distanz auf 0 setzen
- Segment-Pace zurücksetzen
- Durchschnittspace zurücksetzen
- Messlinienzählung zurücksetzen
- Fortschrittsring zurücksetzen

### 10.4 Bedienung

Vorgeschlagene Bedienung:

- Langes Drücken auf den Trainingsscreen:
  Phasenwechsel auslösen.
- Kurze Vibration als Bestätigung des Phasenwechsels.
- Separates Trainingsmenü zum Beenden des Trainings.

Ein Phasenwechsel darf nicht versehentlich durch eine
normale Berührung des Displays ausgelöst werden.

Die genaue Geste zum Öffnen des Trainingsmenüs ist noch
nicht endgültig festgelegt.

Systemgesten von Wear OS dürfen nicht beeinträchtigt werden.

## 11. Stationszeit

Während einer Stationsphase wird die seit Beginn der
Station verstrichene Zeit angezeigt.

Die Stationszeit wird kontinuierlich, mindestens einmal
pro Sekunde, aktualisiert.

Format:

mm:ss

Bei längeren Stationszeiten gegebenenfalls hh:mm:ss.

Die Zeitmessung soll auf einer monotonen Systemuhr basieren,
beispielsweise SystemClock.elapsedRealtime().

Die Zeit darf nicht durch Änderungen der Systemuhr
verfälscht werden.

Die Stationszeit ist unabhängig von GPS-Messereignissen.

## 12. Herzfrequenz

Die Herzfrequenz wird über den integrierten optischen
Pulssensor der Smartwatch ermittelt.

Bevorzugte Schnittstelle:

Wear OS Health Services

Die Herzfrequenz soll:

- ohne Smartphone erfasst werden,
- während Laufphasen verfügbar sein,
- während Stationsphasen verfügbar sein,
- im erweiterten Modus kontinuierlich angezeigt werden,
- unabhängig von virtuellen Messlinien aktualisiert werden.

Darstellung beispielsweise:

168 bpm

Falls noch kein gültiger Herzfrequenzwert verfügbar ist,
einen geeigneten Platzhalter anzeigen.

Keine erfundenen Messwerte in der tatsächlichen App verwenden.

Im Minimalmodus wird keine Herzfrequenz angezeigt.

## 13. Benutzeroberfläche

### 13.1 Allgemeine Designprinzipien

- Schwarzer oder sehr dunkler Hintergrund
- Hoher Kontrast
- Große, gut lesbare Zahlen
- Wenig Text
- Klare visuelle Hierarchie
- Optimiert für runde Smartwatch-Displays
- Gut erfassbar während körperlicher Belastung
- Keine unnötigen Animationen
- Keine dekorativen Elemente ohne funktionalen Nutzen

Die konkreten Farben, Schriftgrößen und Abstände können
während der Entwicklung angepasst werden.

Die Segment-Pace beziehungsweise Stationszeit ist immer
die visuell dominanteste Information.

### 13.2 Laufmodus – Minimal

Schematisches Layout:

           PACE

           4:52
          min/km

Keine weiteren Trainingsinformationen.

### 13.3 Laufmodus – Erweitert

Schematisches Layout:

       SEGMENT PACE

           4:52
          min/km

          Ø 5:06

      168       2400
      bpm       Meter

Kein Fortschrittsring, da keine feste Laufphasenlänge
konfiguriert ist.

### 13.4 HYROX – Laufphase – Minimal

Schematisches Layout:

           PACE

           4:52
          min/km

Kein Fortschrittsring.

### 13.5 HYROX – Laufphase – Erweitert

Schematisches Layout:

       SEGMENT PACE

           4:52
          min/km

          Ø 5:06

      168        600
      bpm       Meter

Zusätzlich:

Segmentierter Fortschrittsring am äußeren Displayrand.

Vorgeschlagene Ringfarben:

- Abgeschlossen: Hellgrün
- Offen: Dunkelgrau

### 13.6 HYROX – Stationsphase – Minimal

Schematisches Layout:

          STATION

           2:34
          min:sec

### 13.7 HYROX – Stationsphase – Erweitert

Schematisches Layout:

          STATION

           2:34
          min:sec

            178
            bpm

Kein Fortschrittsring und keine Distanzanzeige.

## 14. Aktualisierungsverhalten

Segment-Pace:
Ausschließlich bei virtuellen Messereignissen.

Durchschnittspace:
Ausschließlich bei virtuellen Messereignissen.

Angezeigte Distanz:
Ausschließlich bei virtuellen Messereignissen.

Fortschrittsring:
Ausschließlich bei virtuellen Messereignissen.

Herzfrequenz:
Bei neuen gültigen Sensordaten.

Stationszeit:
Kontinuierlich, mindestens sekündlich.

Phasenwechsel:
Ausschließlich durch Benutzerinteraktion.

## 15. Technische Umsetzung

### 15.1 Sensorik

Bevorzugt Wear OS Health Services mit ExerciseClient verwenden.

Benötigte Daten:

- GPS-gestützte Distanz
- Herzfrequenz
- Zeitstempel der Messdaten
- Optional GPS-Position und Geschwindigkeit für Debugging

GPS soll während des Trainings aktiviert sein.

Die tatsächlich verfügbaren Datentypen und Capabilities
des Zielgeräts müssen zur Laufzeit überprüft werden.

Falls Health Services für bestimmte Anforderungen nicht
ausreicht, kann Android LocationManager verwendet werden.

Nicht ohne konkreten Grund mehrere parallele
Distanzmesssysteme implementieren.

Health Services kann sensorbasierte Distanzschätzungen
mit GPS-Daten kombinieren. Die gelieferten Werte sind
daher nicht zwangsläufig reine GPS-Rohmessungen.

Automatische Trainingspausen sollen deaktiviert werden.

### 15.2 Berechtigungen

Die erforderlichen Berechtigungen müssen passend zur
Android- und Wear-OS-Version implementiert werden.

Insbesondere:

- Standortzugriff
- Herzfrequenz beziehungsweise Gesundheitsdaten
- Gegebenenfalls Activity Recognition
- Gegebenenfalls Foreground-Service-Berechtigungen
- Vibration

Berechtigungen nur anfordern, wenn sie benötigt werden.

Fehlende oder verweigerte Berechtigungen sinnvoll behandeln.

Keine veralteten Berechtigungsmodelle ungeprüft übernehmen.

### 15.3 Hintergrundverhalten

Ein laufendes Training soll nicht verloren gehen,
wenn sich das Display ausschaltet oder die Activity
in den Hintergrund wechselt.

Sensorerfassung und Workout-Zustand sollen während eines
aktiven Trainings zuverlässig erhalten bleiben.

Falls erforderlich, einen geeigneten Foreground Service
für die Trainingssession verwenden.

Die UI muss nicht permanent im Vordergrund bleiben.

Bei Rückkehr zur App soll der aktuelle Trainingszustand
angezeigt werden.

Nach Trainingsende müssen Sensorerfassung und nicht mehr
benötigte Hintergrundprozesse beendet werden.

### 15.4 Zeitmessung

Monotone Zeitmessung verwenden.

Beispielsweise:

SystemClock.elapsedRealtime()

Bei Sensordaten möglichst deren tatsächliche Messzeitpunkte
statt der Empfangszeit der Callback-Funktion verwenden.

Zeitstempel aus unterschiedlichen Quellen müssen vor
gemeinsamer Verwendung auf eine kompatible Zeitbasis
gebracht werden.

### 15.5 Zustandsverwaltung

Eine einfache Zustandsverwaltung ist ausreichend.

Bevorzugt:

- ViewModel
- StateFlow
- Kotlin Coroutines
- Compose State

Die UI soll aus dem aktuellen Zustand abgeleitet werden.

Die Berechnung der Pace und die Erkennung von Messlinien
sollen nicht direkt in Composable-Funktionen stattfinden.

## 16. Vorgeschlagene Datenmodelle

Die folgenden Datenmodelle sind Vorschläge und können
bei Bedarf sinnvoll angepasst werden.

### WorkoutMode

- RUNNING
- HYROX

### InformationMode

- MINIMAL
- EXTENDED

### WorkoutPhase

- IDLE
- RUNNING
- STATION
- FINISHED

### WorkoutConfig

- workoutMode
- informationMode
- measurementIntervalMeters
- runLengthMeters (optional)

### WorkoutState

- phase
- phaseIndex
- phaseStartTimestamp
- internalDistanceMeters
- confirmedDistanceMeters
- nextCheckpointDistanceMeters
- completedSegments
- totalSegments
- segmentPaceSecondsPerKm
- averagePaceSecondsPerKm
- heartRateBpm
- stationElapsedSeconds
- gpsAvailable
- workoutActive

### CheckpointEvent

- timestamp
- distanceMeters
- segmentDistanceMeters
- segmentDurationSeconds
- segmentPaceSecondsPerKm
- averagePaceSecondsPerKm

Die Modelle müssen nicht exakt dieser Struktur entsprechen.

Einfachheit und Nachvollziehbarkeit haben Vorrang.

## 17. Vorgeschlagene Dateistruktur

Die bestehende Projektstruktur berücksichtigen.

Mögliche Aufteilung:

app/
presentation/
MainActivity.kt
SetupScreen.kt
RunningScreen.kt
StationScreen.kt
WorkoutMenu.kt
ProgressRing.kt
DebugScreen.kt
theme/
workout/
WorkoutConfig.kt
WorkoutState.kt
WorkoutViewModel.kt
CheckpointTracker.kt
PaceCalculator.kt
sensors/
HealthServicesManager.kt

Diese Struktur ist keine zwingende Vorgabe.

Keine zusätzlichen Abstraktionsschichten ohne konkreten Nutzen
einführen.

## 18. Datenspeicherung und Testprotokollierung

Eine dauerhafte Datenspeicherung ist aktuell noch nicht
endgültig spezifiziert.

Für die erste Implementierung ist keine Datenbank erforderlich.

Perspektivisch könnte ein einfacher lokaler CSV- oder
JSON-Export für die wissenschaftliche Auswertung sinnvoll sein.

Mögliche zu protokollierende Daten:

- Gewählte Testkonfiguration
- Zeitstempel
- GPS-gestützte Distanz
- Virtuelle Messereignisse
- Segment-Pace
- Durchschnittspace
- Herzfrequenz
- Phasenwechsel
- GPS-Ausfälle
- Trainingsbeginn und Trainingsende

Eine vollständige Exportfunktion erst implementieren,
wenn sie ausdrücklich angefordert wird.

Debug-Ausgaben über Logcat sind für die ersten
Entwicklungsschritte ausreichend.

## 19. Entwicklungsreihenfolge

Die App soll schrittweise entwickelt werden.

Nach jedem größeren Schritt soll ein lauffähiger
Zwischenstand existieren.

### Schritt 1: Projekt überprüfen

- Bestehende Projektstruktur analysieren.
- Gradle-Konfiguration überprüfen.
- Wear-OS-Konfiguration überprüfen.
- Bestehende Standard-App erfolgreich bauen.
- Keine unnötigen Änderungen vornehmen.

### Schritt 2: Sensor-Debug-Screen

Eine einfache Debug-Oberfläche implementieren.

Anzuzeigende Werte:

- GPS-Verfügbarkeit
- Kontinuierliche Distanz
- Herzfrequenz
- Optional Geschwindigkeit
- Verstrichene Trainingszeit

Start- und Stop-Funktion für die Sensorerfassung.

Ziel:

Praktisch überprüfen, welche Daten die Galaxy Watch 5 Pro
tatsächlich liefert und ob diese ohne Smartphone
verfügbar sind.

Noch keine vollständige Workout-UI implementieren.

### Schritt 3: Workout-Logik

- Virtuelle Messlinien implementieren.
- Segment-Pace berechnen.
- Durchschnittspace berechnen.
- Diskrete Distanz bestimmen.
- Messzeitpunkte interpolieren.
- Phasenwechsel implementieren.
- Stationszeit implementieren.
- Sonderfälle behandeln.

Die Logik zunächst unabhängig von der finalen UI testen.

### Schritt 4: Startmenü

- Trainingsmodus auswählen.
- Informationsmodus auswählen.
- Messintervall auswählen.
- Laufphasenlänge im HYROX-Modus konfigurieren.
- Training starten.

### Schritt 5: Workout-Anzeigen

- Minimaler Laufscreen
- Erweiterter Laufscreen
- Minimaler Stationsscreen
- Erweiterter Stationsscreen
- Segmentierter Fortschrittsring
- Manuelle Phasenwechsel
- Training beenden

### Schritt 6: Stabilität und Praxistests

- Verhalten bei ausgeschaltetem Display prüfen.
- Verhalten ohne Smartphone prüfen.
- GPS-Ausfälle prüfen.
- Herzfrequenzmessung prüfen.
- Phasenwechsel prüfen.
- Mehrere Messintervalle praktisch testen.
- Lesbarkeit und Bedienbarkeit prüfen.

### Schritt 7: Optionale Erweiterungen

- Testdatenprotokollierung
- CSV-/JSON-Export
- Weitere UI-Varianten

Nur nach Rücksprache implementieren.

## 20. Tests

Insbesondere die Workout-Logik soll durch einfache
Unit-Tests überprüfbar sein.

Wichtige Testfälle:

1. Segment-Pace bei bekannten Distanzen und Zeiten.
2. Durchschnittspace über mehrere Segmente.
3. Keine Pace vor der ersten Messlinie.
4. Diskrete Distanz zwischen Messlinien.
5. Keine doppelte Auslösung einer Messlinie.
6. Überschreiten mehrerer Messlinien in einem Update.
7. Interpolation eines Messlinienzeitpunkts.
8. Zurücksetzen beim Beginn einer neuen Laufphase.
9. Ignorieren der Stationsdistanz.
10. Nicht teilbare Laufphasenlänge.
11. Pace-Berechnung bei verkürztem letzten Segment.
12. Weiterlaufen nach Erreichen der geplanten Laufdistanz.
13. Kein automatischer Phasenwechsel.
14. Umgang mit ungültigen Sensorwerten.
15. Umgang mit fehlenden Berechtigungen.

Beispiel für einen Pace-Test:

100 m in 30 s = 5:00 min/km

Beispiel für einen Durchschnittspace-Test:

100 m in 30 s
100 m in 32 s
100 m in 28 s

Gesamtdistanz: 300 m
Gesamtzeit: 90 s
Durchschnittspace: 5:00 min/km

## 21. Nicht Bestandteil des aktuellen Projekts

Folgende Funktionen sollen nicht eigenständig ergänzt werden:

- GPS-unabhängige IMU-basierte Tempobestimmung
- RFID-Integration
- UWB-Integration
- Computer-Vision-Tracking
- Externe Messhardware
- Live-Kommunikation mit einem Event-Backend
- Automatische Stationserkennung
- Automatische Phasenwechsel
- Zielpace
- Herzfrequenzzonen
- Trainingspläne
- Kalorienanzeige
- Kartenansicht
- Navigation
- Ranglisten
- Wettkampfprognosen
- Vollständige HYROX-Wettkampfregeln
- Apple-Watch-Unterstützung
- Garmin-Unterstützung

Diese Funktionen liegen außerhalb des aktuellen
Versuchsaufbaus.

## 22. Zusammenarbeit mit dem Entwickler

Der Entwickler ist Student im Studiengang Media Engineering
und verfügt bereits über Kenntnisse in Kotlin, Java und
Android-Entwicklung.

Die Entwicklung dient auch dem Verständnis der eingesetzten
Technologien im Rahmen der Bachelorarbeit.

Daher:

- Code verständlich und nachvollziehbar schreiben.
- Aussagekräftige Variablen- und Funktionsnamen verwenden.
- Technisch relevante Entscheidungen kurz erklären.
- Nicht unnötig komplex abstrahieren.
- Wissenschaftlich relevante Berechnungen dokumentieren.
- Annahmen und technische Einschränkungen kennzeichnen.
- Keine Funktionen außerhalb des vereinbarten Umfangs ergänzen.
- Bei widersprüchlichen Anforderungen nachfragen.
- Bei größeren Designentscheidungen Rücksprache halten.
- In kleinen, nachvollziehbaren Schritten arbeiten.
- Nach Änderungen nach Möglichkeit einen Gradle-Build ausführen.
- Build- und Testergebnisse ehrlich kommunizieren.
- Nicht behaupten, dass Hardwarefunktionen getestet wurden,
  wenn kein tatsächlicher Gerätetest durchgeführt wurde.
- Keine nicht verifizierten Sensorfähigkeiten voraussetzen.
- Bestehende Änderungen des Entwicklers nicht ungefragt
  überschreiben.

Kommunikation mit dem Entwickler auf Deutsch.

Quellcode, Variablennamen, Klassennamen und technische
Kommentare vorzugsweise auf Englisch.

## 23. Aktueller Projektstand

- Funktionale App-Planung abgeschlossen.
- Android Studio installiert.
- Wear-OS-Projekt angelegt.
- Samsung Galaxy Watch 5 Pro vorhanden.
- Wireless Debugging erfolgreich eingerichtet.
- Verbindung zwischen Android Studio und Uhr hergestellt.
- Eigene App-Logik noch nicht implementiert.
- Erfolgreicher Build und Start der Standard-App noch
  nicht ausdrücklich bestätigt.

Nächster Schritt:

Bestehendes Projekt analysieren, Build überprüfen und
anschließend einen einfachen Sensor-Debug-Screen mit
GPS-gestützter Distanz und Herzfrequenz implementieren.

Nicht sofort die gesamte App implementieren.
