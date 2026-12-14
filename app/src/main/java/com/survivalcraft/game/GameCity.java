package com.survivalcraft.game;

public class GameCity {

  public static long gridKey(int gx, int gy) {
    return (((long) gx) << 32) | (gy & 0xffffffffL);
  }

  public static int cellHash(int tx, int ty) {
    return Math.abs((tx * 73856093) ^ (ty * 19349663) ^ 0x5bd1e995);
  }

  public static boolean isCitySector(int sx, int sy) {
    if (sx == 0 && sy == 0) return false;
    if ((sx == 1 && sy == 0) || (sx == -1 && sy == 0) || (sx == 0 && sy == -1)) return true;
    return (cellHash(sx, sy) % 3) == 0;
  }

  public static boolean isCityTile(int gx, int gy) {
    return isCitySector((gx + 8) >> 4, (gy + 8) >> 4);
  }

  public static boolean isCityRoad(int lx, int ly) {
    return lx == 6 || lx == 7 || ly == 7 || ly == 8;
  }

  public static boolean isCitySidewalk(int lx, int ly) {
    return !isCityRoad(lx, ly) && (lx == 5 || lx == 8 || ly == 6 || ly == 9);
  }

  public static boolean isCityBuildingTile(int gx, int gy) {
    int sx = (gx + 8) >> 4, sy = (gy + 8) >> 4;
    if (!isCitySector(sx, sy)) return false;
    int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
    return (lx >= 1 && lx <= 3 && ly >= 2 && ly <= 4)
        || (lx >= 10 && lx <= 13 && ly >= 2 && ly <= 4)
        || (lx >= 1 && lx <= 3 && ly >= 11 && ly <= 13)
        || (lx >= 10 && lx <= 13 && ly >= 11 && ly <= 13);
  }

  public static boolean isWreckedCarTile(int gx, int gy) {
    int sx = (gx + 8) >> 4, sy = (gy + 8) >> 4;
    if (!isCitySector(sx, sy)) return false;
    int lx = (gx + 8) & 15, ly = (gy + 8) & 15, h = cellHash(sx, sy);
    return (lx == 6 && ly == (2 + (h % 3))) || (ly == 7 && lx == (11 + ((h >> 3) % 3)));
  }

  public static boolean isStreetlampTile(int gx, int gy) {
    int sx = (gx + 8) >> 4, sy = (gy + 8) >> 4;
    if (!isCitySector(sx, sy)) return false;
    int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
    return (lx == 5 && ly == 6) || (lx == 8 && ly == 9) || (lx == 5 && ly == 13) || (lx == 8 && ly == 2);
  }

  public static boolean isRubbleTile(int gx, int gy) {
    int sx = (gx + 8) >> 4, sy = (gy + 8) >> 4;
    if (!isCitySector(sx, sy)) return false;
    int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
    if (isCityBuildingTile(gx, gy) || isWreckedCarTile(gx, gy) || isStreetlampTile(gx, gy) || isCityRoad(lx, ly)) return false;
    return (cellHash(gx, gy) % 13) == 0;
  }

  public static boolean isSolidCityTile(int gx, int gy) {
    return isCityBuildingTile(gx, gy) || isWreckedCarTile(gx, gy) || isRubbleTile(gx, gy);
  }

  public static boolean hasTreeAtCell(int tx, int ty, int hash) {
    if (Math.abs(tx) <= 1 && Math.abs(ty) <= 1) return false;
    int gx = (tx * 48 + 12 + (hash % 24)) >> 4, gy = (ty * 48 + 12 + ((hash >> 5) % 24)) >> 4;
    if (isCityTile(gx, gy)) return false;
    return (hash % 9) == 0;
  }
}
