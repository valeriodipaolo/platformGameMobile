#!/bin/sh
# Controlli automatici sulla logica di gioco dei due livelli (salto, blocchi, gemme, punti vita, corridoio 3D).
set -e
cd "$(dirname "$0")/../.."
OUT=build/preview
mkdir -p "$OUT/classes"
export JAVA_TOOL_OPTIONS="$JAVA_TOOL_OPTIONS -Drj.hp=99"      # i robot automatici non finiscono i punti vita
javac -nowarn -d "$OUT/classes" app/src/main/java/com/valeriodipaolo/platformgame/core/*.java \
    app/src/main/java/com/valeriodipaolo/platformgame/core3d/*.java tools/preview/Check.java tools/preview/Check3.java tools/preview/Check3N.java tools/preview/CheckFire.java tools/preview/CheckMini.java tools/preview/CheckMini3.java tools/preview/CheckSpring.java tools/preview/CheckB.java tools/preview/Check3B.java tools/preview/CheckGate.java tools/preview/CheckIsland.java tools/preview/CheckBranch.java tools/preview/Check2Sections.java tools/preview/CheckRelief.java tools/preview/CheckDesign.java tools/preview/CheckTap.java tools/preview/CheckDrawn.java tools/preview/CheckBuried.java tools/preview/CheckRogo.java tools/preview/CheckSky.java tools/preview/CheckBody.java tools/preview/CheckFrame.java tools/preview/CheckRun.java tools/preview/CheckField.java tools/preview/CheckStill.java tools/preview/CheckFoes.java tools/preview/CheckWings.java tools/preview/CheckInside.java tools/preview/CheckStranded.java tools/preview/CheckPause.java tools/preview/CheckView.java tools/preview/CheckHung.java tools/preview/CheckChase.java tools/preview/CheckCrates.java tools/preview/CheckStory.java tools/preview/CheckEdges.java tools/preview/CheckPerch.java tools/preview/CheckBurr.java tools/preview/CheckCharge.java tools/preview/CheckBypass.java tools/preview/CheckSides.java
java -Drj.old=true -cp "$OUT/classes" Check       # i livelli 2D di prima; l'estate rifatta la prova CheckField
java -Drj.nocrates=true -cp "$OUT/classes" Check3      # il robot automatico non sa rimbalzare sulle casse: quelle le prova CheckCrates
java -Drj.nocrates=true -cp "$OUT/classes" CheckFire
java -Drj.nocrates=true -cp "$OUT/classes" CheckSpring
java -Drj.old=true -cp "$OUT/classes" CheckB
java -Drj.nocrates=true -cp "$OUT/classes" Check3B
java -cp "$OUT/classes" CheckGate
java -cp "$OUT/classes" CheckIsland
java -cp "$OUT/classes" CheckBranch
java -Drj.old=true -cp "$OUT/classes" Check2Sections
java -cp "$OUT/classes" CheckRelief
java -cp "$OUT/classes" CheckDesign
java -cp "$OUT/classes" CheckTap
java -cp "$OUT/classes" CheckStill
java -cp "$OUT/classes" CheckDrawn
java -cp "$OUT/classes" CheckBuried
java -cp "$OUT/classes" CheckRogo
java -cp "$OUT/classes" CheckSky
java -cp "$OUT/classes" CheckBody
java -Xmx2g -cp "$OUT/classes" CheckFrame
java -cp "$OUT/classes" CheckRun
java -cp "$OUT/classes" com.valeriodipaolo.platformgame.core.CheckMini   # minigiochi 2D
java -cp "$OUT/classes" com.valeriodipaolo.platformgame.core3d.CheckMini3   # minigiochi 3D
java -Xmx3g -cp "$OUT/classes" CheckField
java -Xmx3g -cp "$OUT/classes" Check3N   # livelli 3D nuovi: tutto si raggiunge anche col solo salto singolo
java -cp "$OUT/classes" com.valeriodipaolo.platformgame.core3d.CheckCharge   # la frana, i livelli da scarico, l'acqua che ricarica
java -cp "$OUT/classes" com.valeriodipaolo.platformgame.core.CheckBurr   # ricci appesi alle casse
java -cp "$OUT/classes" CheckChase         # inseguiti: le casse si prendono senza fermarsi
java -cp "$OUT/classes" CheckHung          # casse sospese: solo col salto
java -cp "$OUT/classes" CheckFoes          # nemici 2D e 3D: stesse specie, stessi colpi
java -cp "$OUT/classes" CheckView          # cielo 2D: casse sospese e segreto nel quadro; mai gemme nel vento
java -cp "$OUT/classes" CheckPause         # il tasto pausa, le scelte e le conferme
java -Xmx2g -cp "$OUT/classes" CheckInside         # casse 3D sospese mai conficcate in nuvolette, isolotti, rocce; niente casse dove il terreno cede
java -cp "$OUT/classes" CheckWings         # aquile e angeli: ci si rimbalza sopra, e non restano mai fermi
java -cp "$OUT/classes" CheckCrates        # estate con le casse, 3D: le stanze si attraversano, cadendo tornano
# le versioni vecchie dei livelli 3D riprogettati (Levels3N) devono continuare a funzionare
echo "--- versioni vecchie dei livelli 3D riprogettati ---"
for c in Check3 CheckFire CheckSpring Check3B CheckGate CheckIsland CheckBranch CheckRelief; do java -Drj.old=true -cp "$OUT/classes" $c; done
java -Xmx2g -cp "$OUT/classes" CheckStranded       # cielo 3D: dove non si può risalire la nuvola cede; stelle e soli invincibili
java -Drj.hp=0 -cp "$OUT/classes" CheckStory      # la modalità storia: livelli in fila, salvataggio, punti vita, abilità
java -cp "$OUT/classes" CheckEdges      # niente fossi nascosti scendendo, massi che rotolano solo in giù
java -cp "$OUT/classes" CheckPerch      # nessun nemico appoggiato sulle casse
java -cp "$OUT/classes" CheckBypass      # montagna 3D: le pareti da scalare non si aggirano, niente corridoi ai lati
java -cp "$OUT/classes" com.valeriodipaolo.platformgame.core3d.CheckSides      # montagna 3D: casse di lato non stirate, camera mai dentro il monte
