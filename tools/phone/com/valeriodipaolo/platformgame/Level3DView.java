package com.valeriodipaolo.platformgame;
import com.valeriodipaolo.platformgame.core3d.World3D;
final class Level3DView { Runnable go; void step(World3D w, float dt) { if (go != null) go.run(); } }
