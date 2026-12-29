# platformGameMobile

Gioco platform 2D a scorrimento per Android (nome provvisorio: **Robo Jump**), scritto in Java nativo senza librerie esterne.

- Livello 1 (2D): prato a scorrimento con gemme, casse bonus, nemici, burroni e traguardo.
- Livello 3 (2D, autunno): colline arrotondate, zucche al posto delle casse, massi e mattoni morbidi, burroni più larghi; nemici nuovi: riccio (spinoso, si travolge con la giravolta), corvo (vola a onde), ghianda (procede a balzi).
- Livello 4 (3D, autunno): bosco di latifoglie rosse, arancio e gialle, sentieri stretti, un ponte di una sola casella, massi e zucche arrotondati, bordi dei burroni morbidi, foglie e vento. Stessi tre nuovi nemici.
- Livello 5 (2D, aurora boreale): tundra di notte con aurora in cielo, neve e ghiaccio, mattoni di ghiaccio, burroni larghi con appigli di mattoni e pietre, molti corvi.
- Livello 7 (2D, incendio): una corsa per salvarsi dal rogo. Un muro di fuoco insegue il robot (velocità crescente, con una radura dove si ferma), getti di fiamma a tempo con avviso, ponti e torri di tavole bruciate che crollano mezzo secondo dopo il tocco, bivio tra terreno incandescente e torre, sedici caselle di lava da superare su tavole sospese.
- Livello 8 (3D, incendio): fuga nel bosco in fiamme. Muro di fuoco alle spalle (bagliore rosso e «FUOCO!» quando si avvicina), tronchi in fiamme che rotolano di traverso, slalom tra muri di tronchi con un solo varco, braciere con getti a scacchiera, ponte sulla lava attraversato dai tronchi, radura con la cella energetica, rogo finale tra due strisce di lava.
- Ordine di gioco (`core/Levels.java`): estate (ID 1, 2), autunno (3, 4), inverno/aurora (5, 6), primavera (9, 10), incendio (7, 8), cielo (11, 12). Gli ID restano quelli storici. Il livello 10 (primavera 3D) include la fuga dalle api (`LevelTenBees`). Il livello 8 finisce con il portone che si apre su un muro di fuoco; poi il robot è in cielo (livello 11 in 2D con `LevelEleven`, tema 5; livello 12 in 3D con `LevelTwelve`): nuvole, sole, montagna lontana. Nemici nuovi del cielo: nuvola temporalesca (fulmine verticale dopo un avviso, si schiaccia dall'alto) e mulinello di vento (veloce, non si schiaccia). Nel livello 12 non c'è terreno ai lati: il sentiero è una lastra di nuvola sospesa.
- Livello 9 (2D, primavera): ciliegi in fiore, tre fiumi larghi 10 caselle che si superano solo con il fiore a molla all'ultima casella della riva (il fiore lancia in alto e in avanti), due balconi di pietra raggiungibili dai fiori (uno con la cella energetica), pochi rovi isolati (palla viola con spine bianche).
- Livello 10 (3D, primavera): giardino di ciliegi con petali al vento; tre fiumi larghi 10 m con una fila di fiori a molla in riva, due balconi di pietra a 4 m con la cella energetica, due campi di rovi a zigzag con corsia libera. Meccaniche: fiore a molla e rovi (`Level.SPRING`, `Level.thorns`, `World3D.springs/thorns`). In coda, senza stacchi: passato l'ultimo ciliegio il nido d'api cade e parte la fuga da uno sciame che insegue da dietro (`World3D.chase`, `hiveZ`, `LevelTenBees.append`).
- Livello 6 (3D, aurora boreale): lago ghiacciato sotto le tende dell'aurora che ondeggiano, abeti innevati, fiocchi di neve; lastre di ghiaccio, diagonale di fenditure, lago da attraversare di lastrone in lastrone, ponte a zig-zag e grotta segreta.
- Al posto della bandiera, nei livelli 2D c'è un portone di pietra che si apre quando si arriva alla fine (come nei livelli 3D).
- Livello 2 (3D, OpenGL ES 2.0): corridoio nel bosco visto da dietro le spalle. Cinque schemi di comando, da scegliere nel menu: joystick libero, joystick fisso, entrambi anche a 4 direzioni (senza diagonali), carro armato.
- Mosse: salto (più alto tenendo premuto), doppio salto, giravolta, planata.

## Struttura

- `app/src/main/java/.../core` — regole del gioco, livello e disegno della scena (Java puro, senza Android).
- `app/src/main/java/...` — parte Android: `MainActivity`, `GameView` (ciclo di gioco e tocchi), `AndroidPainter`.
- `app/src/main/res/drawable-nodpi` — grafica in PNG, generata da `tools/gen_assets.py`.
  Per usare una foto o un disegno al posto di un'immagine basta sostituire il PNG con lo stesso nome.
- `app/src/main/java/.../core3d` — livello 3D: regole (`World3D`), modelli e scena (`Scene3D`), matrici (Java puro).
- `GlRenderer`, `Level3DView` — disegno OpenGL e joystick del livello 3D; `MenuView` — scelta del livello.
- `tools/gen_autumn.py` — immagini dei livelli d'autunno (sfondi, terreno, blocchi, nemici, texture del bosco).
- `tools/gen_fire.py` — immagini dei livelli con l'incendio (cielo di fumo, pineta in fiamme, terreno bruciato, lava, fiamme, braci).
- `tools/gen_heaven.py` — immagini dei livelli del cielo (cielo radioso, montagna lontana, nuvole, marmo, mattoni dorati, trampolini di nuvola, texture 3D).
- `tools/gen_spring.py` — immagini dei livelli di primavera (cielo, ciliegi in fiore, prato fiorito, acqua, fiore a molla, rovi, texture 3D).
- `tools/gen_aurora.py` — immagini dei livelli con l'aurora boreale (cielo, pineta, neve, ghiaccio, tende d'aurora, fiocchi).
- `tools/gen_gate.py` — portone d'arrivo dei livelli 2D.
- `tools/gen_foes.py` — texture dei nemici 3D (pelo, piume, guscio, scaglie, corazza); i modelli sono in `core3d/FoeModels.java`.
- `tools/preview/FoeShot.java` — primi piani dei nemici 3D per controllarli al PC.
- `core3d/Decor.java`: dettagli dei livelli 3D (funghi, tronchi caduti, ceppi, radici, cespugli, sassolini, neve, cristalli); `core3d/HeroModel.java`: il protagonista con zaino, veste bianca e mantello di stoffa ricalcolato a ogni fotogramma. Texture: `python3 tools/gen_decor.py`. Primi piani del protagonista: `tools/preview/HeroShot.java` (scrive `build/preview/hero.png`).
- Collisioni 3D: `World3D.enemyBlocked` fa dietrofront ai nemici davanti a blocchi, casse, muro laterale e burroni; `tools/preview/Check3.java` lo verifica per ogni nemico dei livelli 2, 4 e 6 (`java -Dlv=4 -Donly=1 -cp build/preview/classes Check3`). Sprite 2D del robot, dello scarabeo e degli altri nemici: `tools/gen_assets.py hero spin enemy` e `tools/gen_autumn.py au_enemies` (rigenerano anche l'icona dell'app).
- `tools/preview/check.sh` — controlli automatici sulla logica dei due livelli (compresi i bot che li completano).
- `tools/preview/scenes.sh` — salva schermate dei due livelli in `build/preview` (il 3D con un renderer software).

## Build

Ogni push su `main` compila l'APK con GitHub Actions e lo pubblica nella release `latest`:
<https://github.com/valeriodipaolo/platformGameMobile/releases/latest/download/platformGame.apk>

## Seconda serie di livelli (13–24)

Per ogni livello esiste una versione nuova (stesso aspetto, lunghezza doppia, più difficile; i 3D hanno solo forme smussate):
13 prato (talpe, lumache), 14 bosco (3D), 15 autunno (castagne, gufi), 16 querceto (3D), 17 inverno (pinguini, pupazzi di neve), 18 ghiaccio (3D),
19 fuoco (lapilli, salamandre), 20 rogo (3D), 21 primavera (rane, piante carnivore), 22 giardino (3D), 23 cielo (stelle cadenti, solleoni), 24 cielo alto (3D).
Livelli 2D in `core/LevelsB.java`, 3D in `core3d/Levels3B.java`, modelli dei nemici 3D in `core3d/FoeModels2.java`, sprite 2D da `tools/gen_foes2.py`.
`tools/preview/check.sh` include i robot `CheckB` (2D) e `Check3B` (3D).

## Fine livello: portone, chiave e catapulta

- La **cella di energia** presente in ogni livello è la chiave del portone di fine livello: senza, il portone resta chiuso (compare un avviso) e sopra di esso c'è un muro altissimo che non si supera saltando.
- Con la cella il portone si apre all'avvicinarsi; il robot resta **libero di muoversi** e il livello termina solo qualche passo dopo l'ingresso.
- Poco prima del portone c'è una **catapulta**: stando sopra e premendo la trottola il robot viene lanciato all'inizio del livello (tenendo la cella), utile se si è arrivati al portone senza chiave.
- Ordine dei livelli per tema: ogni coppia della seconda serie segue la coppia dello stesso tema (1-2, 13-14, 3-4, 15-16, 5-6, 17-18, 9-10, 21-22, 7-8, 19-20, 11-12, 23-24).
- Controlli: `tools/preview/CheckGate.java` (chiusura, apertura, vittoria oltre l'ingresso, catapulta) in `check.sh`.

## Temi e livelli nuovi (29 dicembre 2026)

- **Primavera** (75–78), **Montagna** (79–85, al posto delle "Prove"), **Isola** (86–89), **Deserto** (90–93), **Fabbrica** (94–97). Ordine e gruppi in `core/Levels.java`.
- Livelli 2D in `core/Worlds2D.java` (attrezzi comuni, ciliegio, soffioni, montagna) e `core/Exotic2D.java` (marea, liane, sabbie, piramide, nastri, gru); le macchine sono liste di `core/Level.java` (`tides`, `gusts`, `belts`, `magnets`, `presses`, `beams`) mosse da `core/Sky2D.java` e `core/Game.java`.
- `core/Boxes2D.java`: un livello di sole casse sospese per ogni tema (98-105), sul modello di "Casse sul lago" (63); l'87 è diventato "Casse nella giungla".
- Azioni nate per la montagna: in 3D (`core3d/Alps.java` le regole, `core3d/AlpsArt.java` i disegni) arrampicarsi sui ferri, scorrere appesi ai cavi, spingere una palla di neve che cresce e riempie i crepacci; in 2D gli aghi di ghiaccio che cadono e restano piantati (`Level.needles`, `Level.THIN`) e i camini coi ferri, da salire a rimbalzi fra le pareti (`Level.flues`).
- Regole: il gettone non sta mai sulla strada né vicino a gemme, è un particolare fuori posto per chi guarda; i pericoli si annunciano con qualcosa che succede nel mondo (pietruzze prima del masso), mai con un'icona.
- Livelli 3D in `core3d/LevelSpring.java`, `core3d/LevelAlp.java`, `core3d/LevelLands.java`; montagna, laguna e canyon usano la macchina del bosco (`core3d/Wood.java`, varianti `alp` e `land`).
- Minigiochi: `core/MiniClimb.java`, `MiniDig.java`, `MiniWorm.java`, `MiniSort.java`.
- Immagini: `tools/gen_ciliegi.py`, `tools/gen_mondi2d.py`, `tools/gen_foes6.py`, `tools/gen_menu_temi.py`. Controlli: `CheckField`, `Check3N`, `CheckMini`.
