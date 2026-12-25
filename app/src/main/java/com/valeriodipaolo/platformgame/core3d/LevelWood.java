package com.valeriodipaolo.platformgame.core3d;

/** L'estate rifatta: smista i tre livelli del bosco sul lago (vedi Wood). */
final class LevelWood {
    private LevelWood() {}

    static void build(World3D w, int id) {
        switch (id) {
            case 57: Levels3N.base(w, LevelLake.rows()); LevelLake.build(w); break;
            case 58: Levels3N.base(w, LevelGlades.rows()); LevelGlades.build(w); break;
            case 59: Levels3N.base(w, LevelRail.rows()); LevelRail.build(w); break;
            default: throw new IllegalArgumentException("livello " + id);
        }
    }

    static void finish(World3D w, int id) {
        switch (id) {
            case 57: LevelLake.finish(w); break;
            case 58: LevelGlades.finish(w); break;
            case 59: LevelRail.finish(w); break;
            default: break;
        }
    }
}
