package sts2;

import java.util.Random;

public class RNG {
    private static Random rng = new Random();

    public static int nextInt(int n) {
        return rng.nextInt(n);
    }

    public static int range(int lo, int hi) {
        return lo + rng.nextInt(hi - lo + 1);
    }

    public static boolean chance(int percent) {
        return rng.nextInt(100) < percent;
    }
}
