# Liminal Field

Eine kleine Fabric-Mod fur Minecraft Java 26.3. Mit **K** fallst du durch einen animierten Boden in eine eigene Dimension. Dort findest du sanfte grune Hugel, ein helles Farmhaus, zwei kleine Hauser, einen weissen Lattenzaun und einen Wasserturm.

## Installation

1. Installiere Fabric Loader **0.20.1** und Fabric API **0.170.0+26.3** fur Minecraft Java **26.3**.
2. Lade die Datei `limenal-field-mod-0.1.0.jar` unter [Releases](https://github.com/alexius-uchiha/limenal-field-mod/releases) herunter.
3. Lege die JAR in den Minecraft-Ordner `mods`.
4. Starte Minecraft mit deinem Fabric-Profil und drucke im Spiel **K**.

Der Mod muss auf dem Client und auf dem Server installiert sein. Im Einzelspieler-Modus lauft beides gemeinsam. Die Taste ist unter **Optionen → Steuerung → Tastenbelegung** einstellbar.

## Dimension

Interne Kennung: `limenal_field:field`. K schaltet zwischen der Felddimension und dem Spawnpunkt der Oberwelt um.

## Kompilieren

Benotigt Java 25. Im Projektordner:

```sh
gradle clean build
```

Die Mod-JAR liegt danach in `build/libs/`.
