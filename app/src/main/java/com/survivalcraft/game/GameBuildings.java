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

  public static class Building {
    public float x, y, w, h;
    public int type;
    public String name;

    public Building(float x, float y, float w, float h, int type, String name) {
      this.x = x; this.y = y; this.w = w; this.h = h; this.type = type; this.name = name;
    }

    public boolean contains(float px, float py) {
      return px >= x && px <= x + w && py >= y && py <= y + h;
    }
  }

  public final ArrayList<Building> buildings = new ArrayList<>();

  // Pre-allocated paints to keep 60 FPS without lag
  private final Paint pFill = new Paint();
  private final Paint pStroke = new Paint();
  private final RectF dst = new RectF();

  public GameBuildings() {
    pFill.setStyle(Paint.Style.FILL);
    pStroke.setStyle(Paint.Style.STROKE);
  }

  // SPREAD OUT: Placed farther apart across the land so they aren't crammed together
  public void generateCluster(float cx, float cy, String theme) {
    if (theme.equals("suburbs")) {
      buildings.add(new Building(cx - 130f, cy - 110f, 44f, 36f, TYPE_FAMILY_HOUSE, "Family House"));
      buildings.add(new Building(cx + 90f,  cy - 110f, 40f, 36f, TYPE_GARAGE,       "Detached Garage"));
      buildings.add(new Building(cx - 130f, cy + 90f,  46f, 38f, TYPE_GAS_STATION,  "Gas Station Mini-Mart"));
      buildings.add(new Building(cx + 90f,  cy + 90f,  42f, 36f, TYPE_CLINIC,       "Rural Clinic"));
    } else {
      buildings.add(new Building(cx - 135f, cy - 115f, 46f, 38f, TYPE_PHARMACY,     "City Pharmacy"));
      buildings.add(new Building(cx + 85f,  cy - 115f, 48f, 38f, TYPE_HARDWARE,     "Hardware Store"));
      buildings.add(new Building(cx - 135f, cy + 85f,  44f, 40f, TYPE_POLICE,       "Police Post"));
      buildings.add(new Building(cx + 85f,  cy + 85f,  50f, 42f, TYPE_DINER,        "City Diner"));
    }
  }

  public void updateAndRender(Canvas c, float cameraX, float cameraY, float playerX, float playerY) {
    for (Building b : buildings) {
      float l = b.x - cameraX, t = b.y - cameraY;
      float r = l + b.w, btm = t + b.h;

      // Screen culling: don't draw if completely offscreen
      if (r < -20 || l > c.getWidth() + 20 || btm < -20 || t > c.getHeight() + 20) {
        continue;
      }

      boolean isPlayerInside = b.contains(playerX, playerY);

      if (isPlayerInside) {
        drawInterior(c, l, t, r, btm, b);
      } else {
        drawExterior(c, l, t, r, btm, b);
      }
    }
  }

  // --- EXTERIOR (Detailed pixel roofs, siding, windows, and doorway) ---
  private void drawExterior(Canvas c, float l, float t, float r, float btm, Building b) {
    // 1. Ground Drop Shadow
    pFill.setColor(0x55000000);
    c.drawRect(l - 3f, btm - 3f, r + 4f, btm + 5f, pFill);

    // 2. Base Wooden Siding
    pFill.setColor(0xffc89d6c);
    c.drawRect(l, t + b.h * 0.40f, r, btm, pFill);

    // Wood plank horizontal lines
    pStroke.setColor(0xff9e754a);
    pStroke.setStrokeWidth(1.5f);
    for (float ly = t + b.h * 0.50f; ly < btm; ly += 5f) {
      c.drawLine(l, ly, r, ly, pStroke);
    }

    // 3. Colored Shingle Roof (Styles match reference images)
    int roofColorMain;
    int roofColorDark;
    int trimColor = 0xffe8caa4;

    switch (b.type) {
      case TYPE_GARAGE:
        roofColorMain = 0xff2c6b9e; roofColorDark = 0xff1f4e75; break; // Blue roof
      case TYPE_GAS_STATION:
      case TYPE_CLINIC:
        roofColorMain = 0xff27ae60; roofColorDark = 0xff1e7e45; break; // Green roof
      case TYPE_PHARMACY:
        roofColorMain = 0xff8e44ad; roofColorDark = 0xff6c3483; break; // Purple roof
      case TYPE_HARDWARE:
        roofColorMain = 0xffd35400; roofColorDark = 0xffa04000; break; // Amber roof
      default:
        roofColorMain = 0xffb33927; roofColorDark = 0xff892b1e; break; // Classic Red roof
    }

    // Roof body & overhang
    pFill.setColor(roofColorMain);
    c.drawRect(l - 2f, t - 3f, r + 2f, t + b.h * 0.45f, pFill);

    // Shingle rows & pixel seams
    pStroke.setColor(roofColorDark);
    pStroke.setStrokeWidth(1.8f);
    for (float ry = t; ry < t + b.h * 0.42f; ry += 4f) {
      c.drawLine(l - 2f, ry, r + 2f, ry, pStroke);
    }

    // Roof bottom wooden trim
    pFill.setColor(trimColor);
    c.drawRect(l - 3f, t + b.h * 0.45f - 2f, r + 3f, t + b.h * 0.45f + 1f, pFill);

    // 4. Windows with Glass and Wood Frame
    float winY = t + b.h * 0.52f;
    float winH = 9f;
    float winW = 8f;

    // Left window
    pFill.setColor(0xff74b9ff); // Glass blue
    c.drawRect(l + 5f, winY, l + 5f + winW, winY + winH, pFill);
    pStroke.setColor(0xff4a3525);
    pStroke.setStrokeWidth(1.2f);
    c.drawRect(l + 5f, winY, l + 5f + winW, winY + winH, pStroke);

    // Right window
    pFill.setColor(0xff74b9ff);
    c.drawRect(r - 5f - winW, winY, r - 5f, winY + winH, pFill);
    c.drawRect(r - 5f - winW, winY, r - 5f, winY + winH, pStroke);

    // 5. Open Entrance Doorway
    float doorL = l + b.w * 0.35f;
    float doorR = l + b.w * 0.65f;
    pFill.setColor(0xff2d1f18); // Dark entryway
    c.drawRect(doorL, btm - 10f, doorR, btm, pFill);
    pFill.setColor(0xff5c3e28); // Door step
    c.drawRect(doorL - 1f, btm - 2f, doorR + 1f, btm, pFill);
  }

  // --- INTERIOR (Wooden floorboards, woven rug, bed, bookshelf) ---
  private void drawInterior(Canvas c, float l, float t, float r, float btm, Building b) {
    // 1. Hardwood Floor Planks
    pFill.setColor(0xffc89d6c);
    c.drawRect(l, t, r, btm, pFill);

    pStroke.setColor(0xffab7e52);
    pStroke.setStrokeWidth(1.2f);
    for (float fx = l + 4f; fx < r - 2f; fx += 6f) {
      c.drawLine(fx, t + 4f, fx, btm - 3f, pStroke);
    }

    // 2. Thick Outer Walls (Matches original collision shape)
    pFill.setColor(0xff4a3b32);
    c.drawRect(l, t, r, t + 4f, pFill); // North
    c.drawRect(l, t, l + 4f, btm, pFill); // West
    c.drawRect(r - 4f, t, r, btm, pFill); // East
    c.drawRect(l, btm - 4f, l + b.w * 0.35f, btm, pFill); // South-left
    c.drawRect(l + b.w * 0.65f, btm - 4f, r, btm, pFill); // South-right

    // 3. Central Woven Rug (Blue & Red pattern like Slynyrd reference)
    float rugL = l + b.w * 0.28f, rugR = l + b.w * 0.72f;
    float rugT = t + b.h * 0.38f, rugB = t + b.h * 0.72f;
    pFill.setColor(0xff3d5a80); // Blue border
    c.drawRect(rugL, rugT, rugR, rugB, pFill);
    pFill.setColor(0xffb84a39); // Red body
    c.drawRect(rugL + 2f, rugT + 2f, rugR - 2f, rugB - 2f, pFill);
    pFill.setColor(0xffe0a96d); // Gold center diamond
    c.drawRect(rugL + 5f, rugT + 4f, rugR - 5f, rugB - 4f, pFill);

    // 4. Bed (Top-right corner)
    float bedL = r - 16f, bedR = r - 5f;
    float bedT = t + 5f,  bedB = t + 19f;
    pFill.setColor(0xff684128); // Wood frame
    c.drawRect(bedL, bedT, bedR, bedB, pFill);
    pFill.setColor(0xff5b92e5); // Blue quilt
    c.drawRect(bedL + 1f, bedT + 4f, bedR - 1f, bedB - 1f, pFill);
    pFill.setColor(0xffffffff); // White pillow
    c.drawRect(bedL + 1.5f, bedT + 1.5f, bedR - 1.5f, bedT + 4f, pFill);

    // 5. Bookshelf (Top-left wall)
    float shelfL = l + 5f, shelfR = l + 16f;
    float shelfT = t + 5f, shelfB = t + 10f;
    pFill.setColor(0xff6e4a2e); // Wooden shelf
    c.drawRect(shelfL, shelfT, shelfR, shelfB, pFill);
    pFill.setColor(0xffc0392b); // Red book
    c.drawRect(shelfL + 1.5f, shelfT + 1f, shelfL + 3.5f, shelfB - 1f, pFill);
    pFill.setColor(0xff27ae60); // Green book
    c.drawRect(shelfL + 4.5f, shelfT + 1f, shelfL + 6.5f, shelfB - 1f, pFill);
    pFill.setColor(0xfff39c12); // Gold book
    c.drawRect(shelfL + 7.5f, shelfT + 1f, shelfL + 9.5f, shelfB - 1f, pFill);
  }

  // PRESERVED: Exact zombie collision logic untouched
  public boolean isBlockedForZombies(float zx, float zy) {
    for (Building b : buildings) {
      if (zx >= b.x && zx <= b.x + b.w && zy >= b.y && zy <= b.y + b.h) {
        boolean doorGap = (zx >= b.x + b.w * 0.35f && zx <= b.x + b.w * 0.65f && zy >= b.y + b.h - 6f);
        if (!doorGap) return true;
      }
    }
    return false;
  }
}
