package com.survivalcraft.game;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import java.util.ArrayList;

public class GameBuildings {
  public static final int TYPE_FAMILY_HOUSE = 0;
  public static final int TYPE_GARAGE = 1;
  public static final int TYPE_GAS_STATION = 2;
  public static final int TYPE_CLINIC = 3;
  public static final int TYPE_PHARMACY = 4;
  public static final int TYPE_HARDWARE = 5;
  public static final int TYPE_POLICE = 6;
  public static final int TYPE_DINER = 7;
  public static final int TYPE_AUTO_SHOP = 8;
  public static final int TYPE_APARTMENT = 9;

  public static final int BIOME_GRASS = 0;
  public static final int BIOME_DESERT = 1;
  public static final int BIOME_SNOW = 2;
  public static final int BIOME_CITY = 3;

  public static class Building {
    public float x, y, w, h;
    public int type;
    public int biome;
    public String name;

    public Building(float x, float y, float w, float h, int type, String name) {
      this(x, y, w, h, type, BIOME_GRASS, name);
    }

    public Building(float x, float y, float w, float h, int type, int biome, String name) {
      this.x = x; this.y = y; this.w = w; this.h = h;
      this.type = type; this.biome = biome; this.name = name;
    }

    public boolean contains(float px, float py) {
      return px >= x && px <= x + w && py >= y && py <= y + h;
    }
  }

  public final ArrayList<Building> buildings = new ArrayList<>();

  private final Paint pFill = new Paint();
  private final Paint pStroke = new Paint();

  public GameBuildings() {
    pFill.setStyle(Paint.Style.FILL);
    pStroke.setStyle(Paint.Style.STROKE);
  }

  public void generateCluster(float cx, float cy, String theme) {
    int currentBiome = BIOME_GRASS;
    if (theme != null) {
      if (theme.contains("desert")) currentBiome = BIOME_DESERT;
      else if (theme.contains("snow")) currentBiome = BIOME_SNOW;
      else if (theme.contains("city")) currentBiome = BIOME_CITY;
    }

    // BIG FOOTPRINT: 110 wide x 85 high (fills the lot and provides a huge walkable room)
    float bw = 110f;
    float bh = 85f;

    // Corner lots around the road
    buildings.add(new Building(cx - 125f, cy - 105f, bw, bh, TYPE_FAMILY_HOUSE, currentBiome, "Residential House"));
    buildings.add(new Building(cx + 25f,  cy - 105f, bw, bh, TYPE_PHARMACY,     currentBiome, "Town Shop"));
    buildings.add(new Building(cx - 125f, cy + 25f,  bw, bh, TYPE_CLINIC,       currentBiome, "Clinic"));
    buildings.add(new Building(cx + 25f,  cy + 25f,  bw, bh, TYPE_HARDWARE,     currentBiome, "Workshop"));

    // Outer wilderness homes
    buildings.add(new Building(cx - 280f, cy - 200f, bw, bh, TYPE_FAMILY_HOUSE, currentBiome, "Cabin"));
    buildings.add(new Building(cx + 260f, cy + 220f, bw, bh, TYPE_APARTMENT,    currentBiome, "Outpost"));
  }

  public void updateAndRender(Canvas c, float cameraX, float cameraY, float playerX, float playerY) {
    for (Building b : buildings) {
      float l = b.x - cameraX, t = b.y - cameraY;
      float r = l + b.w, btm = t + b.h;

      if (r < -40 || l > c.getWidth() + 40 || btm < -40 || t > c.getHeight() + 40) continue;

      if (b.contains(playerX, playerY)) {
        drawInterior(c, l, t, r, btm, b);
      } else {
        drawExterior(c, l, t, r, btm, b);
      }
    }
  }

  private void drawExterior(Canvas c, float l, float t, float r, float btm, Building b) {
    pFill.setColor(0x55000000);
    c.drawRect(l - 6f, btm - 4f, r + 8f, btm + 8f, pFill);

    int sidingColor, sidingLineColor, roofColor, roofDark, roofTrim;

    if (b.biome == BIOME_DESERT) {
      sidingColor = 0xffdfbe8c; sidingLineColor = 0xffbe9d6b;
      roofColor   = 0xffc86a3d; roofDark       = 0xff9c4e28;
      roofTrim    = 0xffeed8b8;
    } else if (b.biome == BIOME_SNOW) {
      sidingColor = 0xff5a4332; sidingLineColor = 0xff402e21;
      roofColor   = 0xff3a5169; roofDark       = 0xff253648;
      roofTrim    = 0xffeef5fb;
    } else {
      sidingColor = 0xffd4a773; sidingLineColor = 0xffa47949; roofTrim = 0xfffaeed9;
      switch (Math.abs(b.type) % 5) {
        case 0: roofColor = 0xffb53a29; roofDark = 0xff832417; break; // Red
        case 1: roofColor = 0xff296ca3; roofDark = 0xff1b4a72; break; // Blue
        case 2: roofColor = 0xff2e7d4a; roofDark = 0xff1c5330; break; // Green
        case 3: roofColor = 0xff7d488e; roofDark = 0xff583165; break; // Purple
        default:roofColor = 0xffc98327; roofDark = 0xff935b13; break; // Gold
      }
    }

    // Wood / Stone Facade
    pFill.setColor(sidingColor);
    c.drawRect(l, t + b.h * 0.38f, r, btm, pFill);

    pStroke.setColor(sidingLineColor);
    pStroke.setStrokeWidth(2f);
    for (float ly = t + b.h * 0.48f; ly < btm; ly += 9f) {
      c.drawLine(l, ly, r, ly, pStroke);
    }

    // Roof & Shingles
    pFill.setColor(roofColor);
    c.drawRect(l - 4f, t - 6f, r + 4f, t + b.h * 0.42f, pFill);

    pStroke.setColor(roofDark);
    pStroke.setStrokeWidth(2.5f);
    for (float ry = t; ry < t + b.h * 0.39f; ry += 7f) {
      c.drawLine(l - 4f, ry, r + 4f, ry, pStroke);
    }

    if (b.biome == BIOME_SNOW) {
      pFill.setColor(0xfff5faff);
      c.drawRect(l - 4f, t - 6f, r + 4f, t + 4f, pFill);
    }

    // Trim
    pFill.setColor(roofTrim);
    c.drawRect(l - 6f, t + b.h * 0.42f - 3f, r + 6f, t + b.h * 0.42f + 3f, pFill);

    // Large Windows
    float winY = t + b.h * 0.52f;
    float winW = 16f, winH = 18f;

    pFill.setColor(0xff8ad2f8);
    c.drawRect(l + 14f, winY, l + 14f + winW, winY + winH, pFill);
    pStroke.setColor(0xff4a311d); pStroke.setStrokeWidth(2f);
    c.drawRect(l + 14f, winY, l + 14f + winW, winY + winH, pStroke);

    pFill.setColor(0xff8ad2f8);
    c.drawRect(r - 14f - winW, winY, r - 14f, winY + winH, pFill);
    c.drawRect(r - 14f - winW, winY, r - 14f, winY + winH, pStroke);

    // Wide Walk-in Doorway
    float doorW = 32f;
    float doorL = l + (b.w - doorW) / 2f;
    float doorR = doorL + doorW;
    pFill.setColor(0xff221711);
    c.drawRect(doorL, btm - 22f, doorR, btm, pFill);
    pFill.setColor(0xff6e4a2d);
    c.drawRect(doorL - 2f, btm - 25f, doorR + 2f, btm - 21f, pFill);
  }

  // HUGE WALKABLE INTERIOR
  private void drawInterior(Canvas c, float l, float t, float r, float btm, Building b) {
    // 1. Floor
    pFill.setColor(b.biome == BIOME_DESERT ? 0xffdeb887 : 0xffc99d6d);
    c.drawRect(l, t, r, btm, pFill);

    pStroke.setColor(0xffab8152);
    pStroke.setStrokeWidth(1.5f);
    for (float fx = l + 12f; fx < r - 4f; fx += 12f) {
      c.drawLine(fx, t + 4f, fx, btm - 4f, pStroke);
    }

    // 2. Thin Walls
    pFill.setColor(0xff42362f);
    c.drawRect(l, t, r, t + 5f, pFill);
    c.drawRect(l, t, l + 5f, btm, pFill);
    c.drawRect(r - 5f, t, r, btm, pFill);

    float doorW = 32f;
    float doorL = l + (b.w - doorW) / 2f;
    float doorR = doorL + doorW;
    c.drawRect(l, btm - 5f, doorL, btm, pFill);
    c.drawRect(doorR, btm - 5f, r, btm, pFill);

    // 3. Central Rug (Walkable)
    float rugL = l + 28f, rugR = r - 28f;
    float rugT = t + 24f, rugB = btm - 22f;
    pFill.setColor(0xff36506c);
    c.drawRect(rugL, rugT, rugR, rugB, pFill);
    pFill.setColor(0xffb84435);
    c.drawRect(rugL + 4f, rugT + 4f, rugR - 4f, rugB - 4f, pFill);
    pFill.setColor(0xffdfa85b);
    c.drawRect(rugL + 10f, rugT + 8f, rugR - 10f, rugB - 8f, pFill);

    // 4. Large Bed (Top-right corner)
    float bedL = r - 32f, bedR = r - 6f;
    float bedT = t + 6f,  bedB = t + 36f;
    pFill.setColor(0xff5c3b21);
    c.drawRect(bedL, bedT, bedR, bedB, pFill);
    pFill.setColor(0xff4a8cd4);
    c.drawRect(bedL + 2f, bedT + 8f, bedR - 2f, bedB - 2f, pFill);
    pFill.setColor(0xffffffff);
    c.drawRect(bedL + 3f, bedT + 3f, bedR - 3f, bedT + 8f, pFill);

    // 5. Bookshelf (Top-left wall)
    float shelfL = l + 7f, shelfR = l + 34f;
    float shelfT = t + 6f, shelfB = t + 16f;
    pFill.setColor(0xff6e472a);
    c.drawRect(shelfL, shelfT, shelfR, shelfB, pFill);
    pFill.setColor(0xffc0392b); c.drawRect(shelfL + 3f, shelfT + 2f, shelfL + 8f, shelfB - 2f, pFill);
    pFill.setColor(0xff27ae60); c.drawRect(shelfL + 10f, shelfT + 2f, shelfL + 15f, shelfB - 2f, pFill);
    pFill.setColor(0xfff39c12); c.drawRect(shelfL + 17f, shelfT + 2f, shelfL + 22f, shelfB - 2f, pFill);
  }

  public boolean isBlockedForZombies(float zx, float zy) {
    for (Building b : buildings) {
      if (zx >= b.x && zx <= b.x + b.w && zy >= b.y && zy <= b.y + b.h) {
        float doorW = 32f;
        float doorL = b.x + (b.w - doorW) / 2f;
        float doorR = doorL + doorW;
        boolean doorGap = (zx >= doorL && zx <= doorR && zy >= b.y + b.h - 8f);
        if (!doorGap) return true;
      }
    }
    return false;
  }
}
