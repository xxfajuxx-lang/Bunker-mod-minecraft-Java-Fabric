# NUCLEAR WINTER 0.1.0 (Fabric, Minecraft 26.4.1)

**Status: noch nicht kompiliert und nicht im Spiel getestet.**

## Bauen
Java 25 und Gradle 9.8.0 installieren, dann `gradle build`. Die Mod liegt in `build/libs/`
(die Datei ohne `-sources`). Zusammen mit Fabric API in den `mods`-Ordner legen.
Ohne PC-Setup: Ordnerinhalt in ein GitHub-Repository laden; der Workflow baut die JAR.

## Enthalten
- 13 Bunkerblöcke (5 Optiken, 8 Blöcke mit versteckten Leitungen)
- 5 sichtbare Leitungsarten mit automatischer Verbindung
- Bunker-Analysator: Klick auf Leitung = Netzgröße; Klick auf Wand/Boden = Raum dicht?, Volumen, Öffnung
- Rezepte, Beutetabellen, Kreativtab, Deutsch und Englisch

## Grenzen dieser Version
- Leitungen transportieren noch nichts (Maschinen folgen in Phase 3).
- Raumprüfung läuft auf Knopfdruck (max. 20.000 Blöcke), Räume werden noch nicht gespeichert.
- Teilblöcke (Treppen, Stufen, Glasscheiben) gelten als undicht.

## Fahrplan
| Phase | Inhalt | Stand |
|---|---|---|
| 1 | Projekt und Fabric-Grundlagen | geschrieben, ungetestet |
| 2 | Blöcke, Leitungen, Scanner, Raumerkennung | teilweise (Scanner-Chip fehlt) |
| 3 | Maschinen, Strom, Sauerstoff, Wasser, Filter | offen |
| 4 | Steuerung und Besitzerschutz | offen |
| 5 | Kameras und Überwachung | offen |
| 6 | Bombenhülsen und Fernverbindung (rein fiktiv) | offen |
| 7 | Funk, Sprache, Lautsprecher | offen |
| 8 | Funkrekorder und Archiv | offen |
| 9 | Computer, Server, Minispiel | offen |
| 10 | Katastrophen und Weltveränderung | offen |
| 11 | Integration und Tests | offen |
