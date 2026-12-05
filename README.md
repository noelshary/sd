# Hit Through Blocks (Fabric, Minecraft 1.21.11)

Client-Mod: Du kannst Mobs und Spieler **durch Blöcke hindurch** schlagen –
z. B. mit der Mace durch einen Obsidian-Block. Funktioniert mit jeder Waffe/Hand.

- Taste **Rechte Shift-Taste**: öffnet das Menü (in den Steuerungs-Einstellungen änderbar).
- Taste **R**: Mod schnell an/aus (Standard: an). Aus, wenn du die Wand abbauen willst.
- Reichweite = normale Angriffsreichweite des Spielers.
- Es werden nur Lebewesen anvisiert, Blöcke bleiben abbaubar, wenn niemand dahinter steht.

## Menü
- **Durch Blöcke schlagen:** AN/AUS
- **Ziele:** Alle Lebewesen / Nur Spieler / Nur Mobs
- **Reichweite:** 3.0 (Vanilla) / 3.5 / 3.9 Blöcke (Maximum). Gemessen von deinen Augen bis zur Hitbox
  des Gegners. Mit 3.9 schlägst du auch durch 2 Blöcke dicke Wände, wenn du nah an der Wand stehst.
- **Hitbox anzeigen:** zeichnet die Hitboxen aller Ziele in Reichweite, auch durch Wände.
  Grün = in Reichweite, Rot = dein aktuelles Ziel.
- **Nur mit Waffe in der Hand:** AN/AUS (Schwert, Axt, Mace, Dreizack) – praktisch, damit du mit Spitzhacke & Co.
  weiter normal Blöcke abbauen kannst.

Die Einstellungen werden in `config/hitthrough.json` gespeichert.

**Warum maximal 3.9?** Der Server akzeptiert Angriffe nur bis (Reichweite + 1.0) Blöcke Abstand zur Hitbox
(Vanilla: 3.0 + 1.0). Mehr Reichweite ginge nur mit einer Server-seitigen Änderung.

## Wie es funktioniert
`GameRendererMixin` hängt sich hinter `GameRenderer.updateCrosshairTarget`. Zeigt das Fadenkreuz auf
einen Block, wird nochmal ohne Blöcke nach einem Lebewesen in Reichweite gesucht und als Ziel gesetzt.
Der normale Angriffs-Code schickt dann ganz normal den Angriffs-Packet. Vanilla-Server prüfen nur die
Distanz, nicht die Sichtlinie.

## Bauen
**Am einfachsten:** auf GitHub pushen. Die Action in `.github/workflows/build.yml` baut die Jar automatisch
(Reiter *Actions* → letzter Lauf → *Artifacts*).

**Lokal:** Java 21 und Gradle 9.2+ nötig (Loom 1.14 braucht Gradle 9.2+):

    gradle build

Die Jar liegt dann in `build/libs/` (nimm die ohne `-sources`). In den `mods`-Ordner legen,
zusammen mit Fabric Loader (0.18.1+) und Fabric API für 1.21.11.

Optional einmalig den Wrapper erzeugen, dann geht auch `./gradlew build`:

    gradle wrapper --gradle-version 9.2.1

## Andere Minecraft-Version?
Ab Minecraft 26.1 gibt es keine Yarn-Mappings mehr (Mojang-Mappings, anderes Loom-Plugin) – dafür müsste
der Code angepasst werden. Für ältere 1.21.x-Versionen die Werte in `gradle.properties` von
https://fabricmc.net/develop übernehmen.

## Hinweis
Auf fremden Multiplayer-Servern ist Durch-Wände-Schlagen meist verboten und wird von Anti-Cheat erkannt.
Für Singleplayer / eigene Server gedacht.
