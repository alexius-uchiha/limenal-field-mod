# Liminal Field

Eine Fabric-Mod fur Minecraft Java 26.3. Mit **K** fallst du in Ich-Perspektive durch eine Moosflache in eine eigene Superflat-Dimension. Dort stehen ein helles Farmhaus, zwanzig kleinere, verschlossene Hauser, ein weisser Zaun und ein Wasserturm auf endlosem Moosboden.

## Installation

1. Installiere Fabric Loader **0.20.1** und Fabric API **0.170.0+26.3** fur Minecraft Java **26.3**.
2. Lade die Datei `limenal-field-mod-0.1.0.jar` unter [Releases](https://github.com/alexius-uchiha/limenal-field-mod/releases) herunter.
3. Lege die JAR in den Minecraft-Ordner `mods`.
4. Starte Minecraft mit deinem Fabric-Profil und drucke im Spiel **K**.

Der Mod muss auf Client und Server installiert sein. Im Einzelspieler-Modus lauft beides gemeinsam. Die Taste ist unter **Optionen → Steuerung → Tastenbelegung** einstellbar. Mit K kommst du zur vorherigen Position in deiner ursprunglichen Dimension zuruck.

## Dimension

Interne Kennung: `limenal_field:field`. Der Boden besteht aus Moss; die Hauser haben keine Eingange und sind daher nicht begehbar.

## Kompilieren

Benotigt Java 25. Im Projektordner:

```sh
gradle clean build
```

Die Mod-JAR liegt danach in `build/libs/`.
