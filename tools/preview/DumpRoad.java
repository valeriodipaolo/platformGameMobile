import com.valeriodipaolo.platformgame.core.StoryRoad;

/** Per tools/gen_mappa.py: i posti dei livelli sulla mappa ("n x y") e la curva della strada ("r x y"), in altezze di schermo. */
public class DumpRoad {
    public static void main(String[] a) {
        float[] p = new float[2];
        for (int i = 0; i < StoryRoad.X.length; i++) System.out.println("n " + StoryRoad.X[i] + " " + StoryRoad.Y[i]);
        for (int i = 0; i < StoryRoad.X.length - 1; i++) for (int k = 0; k < 40; k++) { StoryRoad.at(i, k / 40f, p); System.out.println("r " + p[0] + " " + p[1]); }
    }
}
