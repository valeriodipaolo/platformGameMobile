package com.valeriodipaolo.platformgame.core3d;

/** L'estate rifatta: smista i tre livelli del bosco sul lago (vedi Wood). */
final class LevelWood {
    private LevelWood() {}

    static void build(World3D w, int id) {
        switch (id) {
            case 2: Levels3N.base(w, LevelLake.rows()); LevelLake.build(w); break;
            case 14: Levels3N.base(w, LevelGlades.rows()); LevelGlades.build(w); break;
            case 41: Levels3N.base(w, LevelRail.rows()); LevelRail.build(w); break;
            default: throw new IllegalArgumentException("livello " + id);
        }
    }

    static void finish(World3D w, int id) {
        switch (id) {
            case 2: LevelLake.finish(w); break;
            case 14: LevelGlades.finish(w); break;
            case 41: LevelRail.finish(w); break;
            default: break;
        }
    }
}
