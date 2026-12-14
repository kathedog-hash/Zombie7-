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

  // Biome identifiers
  public static final int BIOME_GRASS = 0;
  public static final int BIOME_DESERT = 1;
  public static final int BIOME_SNOW = 2;
  public static final int BIOME_CITY = 3;

  public static class Building {
    public float x, y, w, h;
    public int type;
    public int biome;
    public String name;

    // 1. ORIGINAL 6-PARAMETER CONSTRUCTOR (Keeps GameView & BUILD button working)
    public Building(float x, float y, float w, float h, int type, String name) {
      this(x, y, w, h, type, BIOME_GRASS, name);
    }

    // 2. NEW 7-PARAMETER CONSTRUCTOR (For biome-specific world generation)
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
  private final RectF dst = new RectF();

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

    float bw = 70f;
    float bh = 54f;

    // 4 intersection corner lots
    buildings.add(new Building(cx - 78f, cy - 70f, bw, bh, TYPE_FAMILY_HOUSE, currentBiome, "Town House"));
    buildings.add(new Building(cx + 12f, cy - 70f, bw, bh, TYPE_PHARMACY,     currentBiome, "Local Market"));
    buildings.add(new Building(cx - 78f, cy + 18f, bw, bh, TYPE_CLINIC,       currentBiome, "Clinic / Home"));
    buildings.add(new Building(cx + 12f, cy + 18f, bw, bh, TYPE_HARDWARE,     currentBiome, "Workshop"));

    // Outer lands / wilderness
    buildings.add(new Building(cx - 210f, cy - 140f, bw, bh, TYPE_FAMILY_HOUSE, currentBiome, "Outpost Cabin"));
    buildings.add(new Building(cx + 170f, cy - 150f, bw, bh, TYPE_GARAGE,       currentBiome, "Storage Shed"));
    buildings.add(new Building(cx - 190f, cy + 160f, bw, bh, TYPE_DINER,        currentBiome, "Rambler House"));
    buildings.add(new Building(cx + 180f, cy + 170f, bw, bh, TYPE_APARTMENT,    currentBiome, "Wilderness Haven"));
  }

  public void updateAndRender(Canvas c, float cameraX, float cameraY, float playerX, float playerY) {
    for (Building b : buildings) {
      float l = b.x - cameraX, t = b.y - cameraY;
      float r = l + b.w, btm = t + b.h;

      if (r < -30 || l > c.getWidth() + 30 || btm < -30 || t > c.getHeight() + 30) continue;

      if (b.contains(playerX, playerY)) {
        drawInterior(c, l, t, r, btm, b);
      } else {
        drawExterior(c, l, t, r, btm, b);
      }
    }
  }

  private void drawExterior(Canvas c, float l, float t, float r, float btm, Building b) {
    pFill.setColor(0x55000000);
    c.drawRect(l - 4f, btm - 3f, r + 5f, btm + 6f, pFill);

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
        case 0: roofColor = 0xffb53a29; roofDark = 0xff832417; break;
        case 1: roofColor = 0xff296ca3; roofDark = 0xff1b4a72; break;
        case 2: roofColor = 0xff2e7d4a; roofDark = 0xff1c5330; break;
        case 3: roofColor = 0xff7d488e; roofDark = 0xff583165; break;
        default:roofColor = 0xffc98327; roofDark = 0xff935b13; break;
      }
    }

    pFill.setColor(sidingColor);
    c.drawRect(l, t + b.h * 0.38f, r, btm, pFill);

    pStroke.setColor(sidingLineColor);
    pStroke.setStrokeWidth(1.6f);
    for (float ly = t + b.h * 0.48f; ly < btm; ly += 6f) {
      c.drawLine(l, ly, r, ly, pStroke);
    }

    pFill.setColor(roofColor);
    c.drawRect(l - 3f, t - 4f, r + 3f, t + b.h * 0.42f, pFill);

    pStroke.setColor(roofDark);
    pStroke.setStrokeWidth(2f);
    for (float ry = t; ry < t + b.h * 0.39f; ry += 5f) {
      c.drawLine(l - 3f, ry, r + 3f, ry, pStroke);
    }

    if (b.biome == BIOME_SNOW) {
      pFill.setColor(0xfff5faff);
      c.drawRect(l - 3f, t - 4f, r + 3f, t + 3f, pFill);
    }

    pFill.setColor(roofTrim);
    c.drawRect(l - 4f, t + b.h * 0.42f - 2f, r + 4f, t + b.h * 0.42f + 2f, pFill);

    float winY = t + b.h * 0.52f;
    float winW = 10f, winH = 11f;

    pFill.setColor(0xff8ad2f8);
    c.drawRect(l + 8f, winY, l + 8f + winW, winY + winH, pFill);
    pStroke.setColor(0xff4a311d); pStroke.setStrokeWidth(1.5f);
    c.drawRect(l + 8f, winY, l + 8f + winW, winY + winH, pStroke);

    pFill.setColor(0xff8ad2f8);
    c.drawRect(r - 8f - winW, winY, r - 8f, winY + winH, pFill);
    c.drawRect(r - 8f - winW, winY, r - 8f, winY + winH, pStroke);

    if (b.biome == BIOME_GRASS) {
      pFill.setColor(0xff5c3b21);
      c.drawRect(l + 7f, winY + winH, l + 9f + winW, winY + winH + 3f, pFill);
      pFill.setColor(0xffe74c3c);
      c.drawCircle(l + 10f, winY + winH + 1f, 1.5f, pFill);
      pFill.setColor(0xfff1c40f);
      c.drawCircle(l + 15f, winY + winH + 1f, 1.5f, pFill);
    }

    float doorL = l + (b.w - 22f) / 2f;
    float doorR = doorL + 22f;
    pFill.setColor(0xff221711);
    c.drawRect(doorL, btm - 16f, doorR, btm, pFill);
    pFill.setColor(0xff6e4a2d);
    c.drawRect(doorL - 1f, btm - 18f, doorR + 1f, btm - 15f, pFill);
  }

  private void drawInterior(Canvas c, float l, float t, float r, float btm, Building b) {
    if (b.biome == BIOME_DESERT) {
      pFill.setColor(0xffdeb887);
      c.drawRect(l, t, r, btm, pFill);
      pStroke.setColor(0xffc29b68); pStroke.setStrokeWidth(1.2f);
      for (float fx = l + 8f; fx < r; fx += 8f) c.drawLine(fx, t, fx, btm, pStroke);
      for (float fy = t + 8f; fy < btm; fy += 8f) c.drawLine(l, fy, r, fy, pStroke);
    } else {
      pFill.setColor(0xffc99d6d);
      c.drawRect(l, t, r, btm, pFill);
      pStroke.setColor(0xffab8152); pStroke.setStrokeWidth(1.2f);
      for (float fx = l + 8f; fx < r - 2f; fx += 8f) c.drawLine(fx, t + 4f, fx, btm - 4f, pStroke);
    }

    pFill.setColor(0xff42362f);
    c.drawRect(l, t, r, t + 4f, pFill);
    c.drawRect(l, t, l + 4f, btm, pFill);
    c.drawRect(r - 4f, t, r, btm, pFill);

    float doorL = l + (b.w - 22f) / 2f;
    float doorR = doorL + 22f;
    c.drawRect(l, btm - 4f, doorL, btm, pFill);
    c.drawRect(doorR, btm - 4f, r, btm, pFill);

    float rugL = l + 16f, rugR = r - 16f;
    float rugT = t + 15f, rugB = btm - 16f;
    pFill.setColor(0xff36506c);
    c.drawRect(rugL, rugT, rugR, rugB, pFill);
    pFill.setColor(0xffb84435);
    c.drawRect(rugL + 3f, rugT + 3f, rugR - 3f, rugB - 3f, pFill);
    pFill.setColor(0xffdfa85b);
    c.drawRect(rugL + 7f, rugT + 6f, rugR - 7f, rugB - 6f, pFill);

    float bedL = r - 22f, bedR = r - 5f;
    float bedT = t + 5f,  bedB = t + 24f;
    pFill.setColor(0xff5c3b21);
    c.drawRect(bedL, bedT, bedR, bedB, pFill);
    pFill.setColor(0xff4a8cd4);
    c.drawRect(bedL + 1f, bedT + 5f, bedR - 1f, bedB - 1f, pFill);
    pFill.setColor(0xffffffff);
    c.drawRect(bedL + 2f, bedT + 2f, bedR - 2f, bedT + 5f, pFill);

    float shelfL = l + 6f, shelfR = l + 22f;
    float shelfT = t + 5f, shelfB = t + 11f;
    pFill.setColor(0xff6e472a);
    c.drawRect(shelfL, shelfT, shelfR, shelfB, pFill);
    pFill.setColor(0xffc0392b);
    c.drawRect(shelfL + 2f, shelfT + 1f, shelfL + 5f, shelfB - 1f, pFill);
    pFill.setColor(0xff27ae60);
    c.drawRect(shelfL + 6f, shelfT + 1f, shelfL + 9f, shelfB - 1f, pFill);
    pFill.setColor(0xfff39c12);
    c.drawRect(shelfL + 10f, shelfT + 1f, shelfL + 14f, shelfB - 1f, pFill);

    float potX = l + (b.w / 2f) - 4f;
    pFill.setColor(0xff995d3f);
    c.drawRect(potX, t + 5f, potX + 8f, t + 10f, pFill);
    pFill.setColor(0xff2ecc71);
    c.drawCircle(potX + 4f, t + 5f, 3.5f, pFill);
  }

  public boolean isBlockedForZombies(float zx, float zy) {
    for (Building b : buildings) {
      if (zx >= b.x && zx <= b.x + b.w && zy >= b.y && zy <= b.y + b.h) {
        float doorL = b.x + (b.w - 22f) / 2f;
        float doorR = doorL + 22f;
        boolean doorGap = (zx >= doorL && zx <= doorR && zy >= b.y + b.h - 6f);
        if (!doorGap) return true;
      }
    }
    return false;
  }
}
