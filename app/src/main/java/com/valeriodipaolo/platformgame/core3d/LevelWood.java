package com.valeriodipaolo.platformgame.core3d;

/** L'estate rifatta: smista i tre livelli del bosco sul lago (vedi Wood). */
final class LevelWood {
    private LevelWood() {}

    static void build(World3D w, int id) {
        switch (id) {
            case 57: LevelLake.use(w.crated()); Levels3N.base(w, LevelLake.rows()); LevelLake.build(w); if (w.crated()) Crates3D.lake(w); break;
            case 58: LevelGlades.use(w.crated()); Levels3N.base(w, LevelGlades.rows()); LevelGlades.build(w); if (w.crated()) Crates3D.glades(w); break;
            case 80: case 82: case 84: LevelAlp.build(w, id); break;
            case 88: case 91: LevelLands.build(w, id); break;
            case 59: Levels3N.base(w, LevelRail.rows()); LevelRail.build(w); break;
            default: throw new IllegalArgumentException("livello " + id);
        }
    }

    static void finish(World3D w, int id) {
        switch (id) {
            case 57: LevelLake.finish(w); if (w.crated()) Crates3D.finish(w); break;
            case 58: LevelGlades.finish(w); if (w.crated()) Crates3D.finish(w); break;
            case 80: case 82: case 84: LevelAlp.finish(w, id); break;
            case 88: case 91: LevelLands.finish(w, id); break;
            case 59: LevelRail.finish(w); break;
            default: break;
        }
    }
}
