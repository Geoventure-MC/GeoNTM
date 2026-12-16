package fr.geoventure.geontm.world.feature;

import net.minecraft.util.RandomSource;

/**
 * A reimplementation of 1.12.2's {@code NoiseGeneratorPerlin}: {@code n} octaves of simplex
 * noise summed as {@code Σ simplex[i].getValue(x·f, y·f) / f} with {@code f} starting at 1 and halving.
 *
 * <p><b>Why not vanilla's {@link net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise}:</b> the
 * modern class <i>normalises</i> its output by {@code 1/(2^octaves − 1)}, so its values land in roughly ±1
 * while 1.12's land in the ±tens. HBM's noise features compare against raw thresholds from that
 * unnormalised range: 1.5 and 1.75 for the ore caves, 5 for the schist stratum, and 230/275/300 for the
 * <i>product of three</i> layer noises. A normalised generator would make those features never or always
 * fire, so the octave loop is reproduced here and the constants stay literal.
 *
 * <p>The 2D simplex below is 1.12's {@code NoiseGeneratorSimplex} (and vanilla's {@code SimplexNoise} up to 26.1):
 * same permutation shuffle, {@code xo/yo/zo} offsets and gradient maths, so a given seed produces the same field.
 * It is kept here because 26.3's {@code SimplexNoise.get} rounds its result to a float, which changes every value.
 */
public final class LegacyPerlinNoise {

    private static final double SQRT_3 = Math.sqrt(3.0D);
    private static final double F2 = 0.5D * (SQRT_3 - 1.0D);
    private static final double G2 = (3.0D - SQRT_3) / 6.0D;
    private static final int[][] GRADIENT = {{1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1},
            {1, 0, -1}, {-1, 0, -1}, {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}};

    private final Simplex[] noiseLevels;

    public LegacyPerlinNoise(RandomSource random, int octaves) {
        this.noiseLevels = new Simplex[octaves];
        for (int i = 0; i < octaves; i++) {
            this.noiseLevels[i] = new Simplex(random);
        }
    }

    /** The old {@code getValue(x, y)}: octave sum with amplitude and frequency both halving. */
    public double getValue(double x, double y) {
        double value = 0.0D;
        double factor = 1.0D;
        for (Simplex level : this.noiseLevels) {
            value += level.get(x * factor, y * factor) / factor;
            factor /= 2.0D;
        }
        return value;
    }

    /** 1.12's {@code NoiseGeneratorSimplex}, 2D only, in double precision. */
    private static final class Simplex {
        private final int[] p = new int[512];

        Simplex(RandomSource random) {
            // xo/yo/zo: drawn as 1.12 and vanilla up to 26.1 did, but their 2D getValue never added them (26.3's does)
            random.nextDouble();
            random.nextDouble();
            random.nextDouble();
            for (int i = 0; i < 256; i++) p[i] = i;
            for (int i = 0; i < 256; i++) {
                int j = random.nextInt(256 - i) + i;
                int tmp = p[i];
                p[i] = p[j];
                p[j] = tmp;
                p[i + 256] = p[i];
            }
        }

        private int p(int x) {
            return p[x & 255];
        }

        private static double corner(int index, double x, double y) {
            double t = 0.5D - x * x - y * y;
            if (t < 0.0D) return 0.0D;
            t *= t;
            return t * t * (GRADIENT[index][0] * x + GRADIENT[index][1] * y);
        }

        double get(double xin, double yin) {
            double s = (xin + yin) * F2;
            int i = floor(xin + s);
            int j = floor(yin + s);
            double t = (i + j) * G2;
            double x0 = xin - (i - t);
            double y0 = yin - (j - t);
            int i1 = x0 > y0 ? 1 : 0;
            int j1 = x0 > y0 ? 0 : 1;
            double x1 = x0 - i1 + G2;
            double y1 = y0 - j1 + G2;
            double x2 = x0 - 1.0D + 2.0D * G2;
            double y2 = y0 - 1.0D + 2.0D * G2;
            int ii = i & 255;
            int jj = j & 255;
            int gi0 = p(ii + p(jj)) % 12;
            int gi1 = p(ii + i1 + p(jj + j1)) % 12;
            int gi2 = p(ii + 1 + p(jj + 1)) % 12;
            return 70.0D * (corner(gi0, x0, y0) + corner(gi1, x1, y1) + corner(gi2, x2, y2));
        }

        private static int floor(double value) {
            int i = (int) value;
            return value < i ? i - 1 : i;
        }
    }
}
