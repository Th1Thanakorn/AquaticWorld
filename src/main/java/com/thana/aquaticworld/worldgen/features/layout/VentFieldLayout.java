package com.thana.aquaticworld.worldgen.features.layout;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;

import java.util.ArrayList;
import java.util.List;

public final class VentFieldLayout {

    static final int CELL_SIZE = 96;
    static final int MIN_CENTER_DISTANCE = 62;

    private static final int SEARCH_CELLS = 3;

    private static final double MIN_HALF_LENGTH = 19.0d;
    private static final double MAX_HALF_LENGTH = 27.0d;
    private static final double MIN_HALF_WIDTH = 8.0d;
    private static final double MAX_HALF_WIDTH = 12.0d;

    private static final long CENTER_SALT = 0x4C7A2D19B83E5F61L;
    private static final long SHAPE_SALT = 0x1E5D8B37A49C620FL;

    private VentFieldLayout() {}

    public static List<VentComplex> collectForChunk(long worldSeed, int minX, int minZ) {
        List<VentComplex> complexes = new ArrayList<>();

        int minCellX = Math.floorDiv(minX, CELL_SIZE) - SEARCH_CELLS;
        int maxCellX = Math.floorDiv(minX + 15, CELL_SIZE) + SEARCH_CELLS;
        int minCellZ = Math.floorDiv(minZ, CELL_SIZE) - SEARCH_CELLS;
        int maxCellZ = Math.floorDiv(minZ + 15, CELL_SIZE) + SEARCH_CELLS;

        for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
            for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
                VentComplex candidate = complexForCell(worldSeed, cellX, cellZ);
                if (isAccepted(worldSeed, candidate)) {
                    complexes.add(candidate);
                }
            }
        }

        return complexes;
    }

    public static VentComplex nearestComplex(List<VentComplex> complexes, int x, int z) {
        VentComplex nearest = null;
        double nearestDistanceSquared = Double.POSITIVE_INFINITY;

        for (VentComplex complex : complexes) {
            double dx = (double) x - complex.centerX();
            double dz = (double) z - complex.centerZ();
            double distanceSquared = dx * dx + dz * dz;

            if (distanceSquared < nearestDistanceSquared) {
                nearest = complex;
                nearestDistanceSquared = distanceSquared;
            }
        }
        return nearest;
    }

    public static double radial(long worldSeed, List<VentComplex> complexes, int x, int z) {
        VentComplex nearest = null;
        double nearestDistanceSquared = Double.POSITIVE_INFINITY;
        double secondDistanceSquared = Double.POSITIVE_INFINITY;

        for (VentComplex complex : complexes) {
            double dx = (double) x - complex.centerX();
            double dz = (double) z - complex.centerZ();
            double distanceSquared = dx * dx + dz * dz;

            if (distanceSquared < nearestDistanceSquared) {
                secondDistanceSquared = nearestDistanceSquared;
                nearestDistanceSquared = distanceSquared;
                nearest = complex;
            } else if (distanceSquared < secondDistanceSquared) {
                secondDistanceSquared = distanceSquared;
            }
        }

        if (nearest == null || !Double.isFinite(secondDistanceSquared)) {
            return 1.0d;
        }

        double nearestDistance = Math.sqrt(nearestDistanceSquared);
        double secondDistance = Math.sqrt(secondDistanceSquared);
        double radialBase = 2.0d * nearestDistance / (nearestDistance + secondDistance);

        double boundaryFactor = Math.sin(Math.PI * radialBase);
        double warp = valueNoise(worldSeed ^ SHAPE_SALT, x / 22.0d, z / 22.0d) * 0.035d * boundaryFactor;

        double fissureRadial = baseRadial(nearest, x, z);
        double fissureInfluence = 1.0d - smoothstep((fissureRadial - 0.45d) / 0.90d);
        double fissureBias = 0.14d * fissureInfluence * boundaryFactor;

        return Mth.clamp(radialBase + warp - fissureBias, 0.0d, 1.0d);
    }

    public static VentSite nearestSite(VentComplex complex, int x, int z) {
        VentSite nearest = null;
        long nearestDistanceSquared = Long.MAX_VALUE;

        for (VentSite site : complex.sites()) {
            long dx = (long) x - site.x();
            long dz = (long) z - site.z();
            long distanceSquared = dx * dx + dz * dz;

            if (distanceSquared < nearestDistanceSquared) {
                nearest = site;
                nearestDistanceSquared = distanceSquared;
            }
        }

        return nearest;
    }

    public static double distanceToSite(VentSite site, int x, int z) {
        return Math.sqrt(distanceSquaredToSite(site, x, z));
    }

    static long distanceSquaredToSite(VentSite site, int x, int z) {
        long dx = (long) x - site.x();
        long dz = (long) z - site.z();
        return dx * dx + dz * dz;
    }

    public static RandomSource randomAt(long seed, int x, int z) {
        return positionalFactory(seed).at(x, 0, z);
    }

    private static RandomSource randomForCell(long seed, int cellX, int cellZ) {
        return positionalFactory(seed ^ CENTER_SALT).at(cellX, 0, cellZ);
    }

    private static PositionalRandomFactory positionalFactory(long seed) {
        return RandomSource.create(seed).forkPositional();
    }

    public static double randomUnit(long seed, int x, int z) {
        return randomAt(seed, x, z).nextDouble();
    }

    public static double valueNoise(long seed, double x, double z) {
        int x0 = Mth.floor(x);
        int z0 = Mth.floor(z);

        double tx = fade(x - x0);
        double tz = fade(z - z0);

        PositionalRandomFactory randomFactory = positionalFactory(seed);
        double a = randomFactory.at(x0, 0, z0).nextDouble() * 2.0d - 1.0d;
        double b = randomFactory.at(x0 + 1, 0, z0).nextDouble() * 2.0d - 1.0d;
        double c = randomFactory.at(x0, 0, z0 + 1).nextDouble() * 2.0d - 1.0d;
        double d = randomFactory.at(x0 + 1, 0, z0 + 1).nextDouble() * 2.0d - 1.0d;

        double top = Mth.lerp(tx, a, b);
        double bottom = Mth.lerp(tx, c, d);
        return Mth.lerp(tz, top, bottom);
    }

    public static double smoothstep(double t) {
        t = Mth.clamp(t, 0.0d, 1.0d);
        return t * t * (3.0d - 2.0d * t);
    }

    private static double fade(double t) {
        return t * t * (3.0d - 2.0d * t);
    }

    private static double baseRadial(VentComplex complex, int x, int z) {
        double dx = x - complex.centerX();
        double dz = z - complex.centerZ();

        double along = dx * complex.axisX() + dz * complex.axisZ();
        double across = -dx * complex.axisZ() + dz * complex.axisX();

        double alongT = along / complex.halfLength();
        double acrossT = across / complex.halfWidth();
        return Math.sqrt(alongT * alongT + acrossT * acrossT);
    }

    private static VentComplex complexForCell(long worldSeed, int cellX, int cellZ) {
        RandomSource random = randomForCell(worldSeed, cellX, cellZ);

        long priority = random.nextLong();

        int centerX = cellX * CELL_SIZE + random.nextInt(CELL_SIZE);
        int centerZ = cellZ * CELL_SIZE + random.nextInt(CELL_SIZE);

        double angle = random.nextDouble() * Math.PI;
        double axisX = Math.cos(angle);
        double axisZ = Math.sin(angle);

        double halfLength = Mth.lerp(random.nextDouble(), MIN_HALF_LENGTH, MAX_HALF_LENGTH);
        double halfWidth = Mth.lerp(random.nextDouble(), MIN_HALF_WIDTH, MAX_HALF_WIDTH);

        int siteCount = 2 + random.nextInt(4); // 2–5 vent sites.
        List<VentSite> sites = new ArrayList<>(siteCount);

        double siteSpacing = 1.8d * halfLength / (siteCount - 1);
        for (int i = 0; i < siteCount; i++) {
            double along = (i - (siteCount - 1) * 0.5d) * siteSpacing + (random.nextDouble() * 2.0d - 1.0d) * siteSpacing * 0.10d;
            double across = (random.nextDouble() * 2.0d - 1.0d) * halfWidth * 0.35d;

            int siteX = centerX + (int) Math.round(axisX * along - axisZ * across);
            int siteZ = centerZ + (int) Math.round(axisZ * along + axisX * across);
            sites.add(new VentSite(i, siteX, siteZ));
        }

        return new VentComplex(cellX, cellZ, centerX, centerZ, priority, axisX, axisZ, halfLength, halfWidth, List.copyOf(sites));
    }

    private static boolean isAccepted(long worldSeed, VentComplex candidate) {
        long minDistanceSquared = (long) MIN_CENTER_DISTANCE * MIN_CENTER_DISTANCE;

        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                if (offsetX == 0 && offsetZ == 0) {
                    continue;
                }

                VentComplex other = complexForCell(worldSeed, candidate.cellX() + offsetX, candidate.cellZ() + offsetZ);
                long dx = (long) candidate.centerX() - other.centerX();
                long dz = (long) candidate.centerZ() - other.centerZ();
                if (dx * dx + dz * dz >= minDistanceSquared) {
                    continue;
                }

                int priorityComparison = Long.compareUnsigned(other.priority(), candidate.priority());
                if (priorityComparison < 0 || (priorityComparison == 0 && compareCellOrder(other, candidate) < 0)) {
                    return false;
                }
            }
        }

        return true;
    }

    private static int compareCellOrder(VentComplex a, VentComplex b) {
        int xComparison = Integer.compare(a.cellX(), b.cellX());
        return xComparison != 0 ? xComparison : Integer.compare(a.cellZ(), b.cellZ());
    }

    public record VentSite(int index, int x, int z) {}

    public record VentComplex(int cellX, int cellZ, int centerX, int centerZ, long priority, double axisX, double axisZ, double halfLength, double halfWidth, List<VentSite> sites) {
        public long key() {
            return ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        }
    }
}
