package com.survivalcraft.game;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import java.util.ArrayList;
import java.util.Locale;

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
  public static final int TYPE_CABIN = 10;

  public static final int BIOME_GRASS = 0;
  public static final int BIOME_DESERT = 1;
  public static final int BIOME_SNOW = 2;
  public static final int BIOME_CITY = 3;

  public static boolean isCabin(int type, int biome, String name) {
    if (type == TYPE_CABIN) return true;
    if (name != null && name.toLowerCase(Locale.ROOT).contains("cabin")) return true;
    return type == TYPE_FAMILY_HOUSE && (biome == BIOME_GRASS || biome == BIOME_SNOW);
  }

  public static class Building {
    public float x, y, w, h;
    public int type;
    public int biome;
    public int style;
    public String name;
    public float fuelReserve = 0f;
    public boolean discovered = false;

    public Building(float x, float y, float w, float h, int type, String name) {
      this(x, y, w, h, type, BIOME_GRASS, name);
    }

    public Building(float x, float y, float w, float h, int type, int biome, String name) {
      this.type = type; this.biome = biome; this.name = name;
      this.style = Math.abs((int) (x * 31 + y * 17 + type * 7)) % 7;

      if (isCabin(type, biome, name)) {
        float targetW = Math.max(w * 1.5f, 220f);
        float targetH = Math.max(h * 1.5f, 185f);
        this.x = x - (targetW - w) * 0.5f;
        this.y = y - (targetH - h) * 0.5f;
        this.w = targetW;
        this.h = targetH;
      } else {
        this.x = x; this.y = y; this.w = w; this.h = h;
      }

      if (type == TYPE_GAS_STATION) this.fuelReserve = 280f;
    }

    public boolean contains(float px, float py) {
      return px >= x && px <= x + w && py >= y && py <= y + h;
    }

    public float getPumpX() { return x + w * 0.5f; }
    public float getPumpY() { return y + h + 16f; }
  }

  public final ArrayList<Building> buildings = new ArrayList<>();

  private final Paint pFill = new Paint();
  private final Paint pStroke = new Paint();
  private final Path tmpPath = new Path();

  public GameBuildings() {
    pFill.setStyle(Paint.Style.FILL);
    pFill.setAntiAlias(true);
    pStroke.setStyle(Paint.Style.STROKE);
    pStroke.setAntiAlias(true);
  }

  public void updateAndRender(Canvas c, float cameraX, float cameraY, float playerX, float playerY) {
    for (Building b : buildings) {
      float l = b.x - cameraX, t = b.y - cameraY;
      float r = l + b.w, btm = t + b.h;

      if (r < -80 || l > c.getWidth() + 80 || btm + 36 < -80 || t > c.getHeight() + 80) continue;

      if (b.type == TYPE_GAS_STATION) {
        if (b.contains(playerX, playerY)) {
          drawGasStationInterior(c, l, t, r, btm, b);
        } else {
          drawGasStationExterior(c, l, t, r, btm, b);
        }
        drawGasPumpsAndCanopy(c, l, r, btm, b);
      } else if (b.biome == BIOME_CITY) {
        if (b.contains(playerX, playerY)) {
          drawCityInterior(c, l, t, r, btm, b);
        } else {
          drawCityExterior(c, l, t, r, btm, b);
        }
      } else if (isCabin(b.type, b.biome, b.name)) {
        if (b.contains(playerX, playerY)) {
          drawCabinInterior(c, l, t, r, btm, b);
        } else {
          drawCabinExterior(c, l, t, r, btm, b);
        }
      } else {
        if (b.contains(playerX, playerY)) {
          drawInterior(c, l, t, r, btm, b);
        } else {
          drawExterior(c, l, t, r, btm, b);
        }
      }
    }
  }

  // =========================================================================
  // WOODS CABIN (Multi-Wing Stone & Half-Timbered Exterior + 4-Room Interior)
  // =========================================================================
  private void drawCabinExterior(Canvas c, float l, float t, float r, float btm, Building b) {
    float w = b.w;
    float h = b.h;

    // Layout anchors
    float mainL = l + w * 0.25f;
    float mainR = r - w * 0.13f;
    float mw = mainR - mainL;
    float gableMidX = (mainL + mainR) * 0.5f;

    float leftWallTop = t + h * 0.36f;
    float leftRoofTop = t + h * 0.10f;
    float leftBtm = btm - h * 0.12f;

    float groundTop = btm - h * 0.27f;
    float upperTop = t + h * 0.34f;
    float ridgeTopY = t - h * 0.14f;
    float gableApexY = upperTop - h * 0.22f;

    // Soft ground shadows
    pFill.setColor(0x55000000);
    c.drawRect(l - 6f, leftBtm - 4f, mainL + 6f, leftBtm + 8f, pFill);
    c.drawRect(mainL - 6f, btm - 4f, mainR + 8f, btm + 9f, pFill);
    c.drawRect(mainR - 2f, btm - 16f, r + 6f, btm - 4f, pFill);

    // Warm dirt path apron at front door
    float doorW = 24f;
    float doorH = 26f;
    float doorL = gableMidX + 4f;
    pFill.setColor(0x88c9b382);
    c.drawRect(doorL - 6f, btm, doorL + doorW + 6f, btm + 10f, pFill);

    // -----------------------------------------------------------------------
    // 1. LEFT STONE WING + SIDE DECK BENCH + CORNER BARREL
    // -----------------------------------------------------------------------
    // Wooden bench/deck along far-left wall
    pFill.setColor(0xff8c603b);
    c.drawRect(l - 6f, leftWallTop + 16f, l + 2f, leftBtm - 6f, pFill);
    pStroke.setColor(0xff4a2c16);
    pStroke.setStrokeWidth(1.5f);
    c.drawRect(l - 6f, leftWallTop + 16f, l + 2f, leftBtm - 6f, pStroke);

    // Left wing stone wall
    drawStoneMasonry(c, l, leftWallTop, mainL + 4f, leftBtm);

    // Small window on left stone wall
    drawCabinWindow(c, l + 10f, leftWallTop + 12f, 14f, 16f);

    // Left wing pitched slate roof
    tmpPath.reset();
    tmpPath.moveTo(l - 6f, leftWallTop + 4f);
    tmpPath.lineTo(l + 4f, leftRoofTop);
    tmpPath.lineTo(mainL + 10f, leftRoofTop - 4f);
    tmpPath.lineTo(mainL + 10f, leftWallTop + 4f);
    tmpPath.close();
    pFill.setColor(0xff6b625d);
    c.drawPath(tmpPath, pFill);
    drawSlateShinglesRect(c, l - 2f, leftRoofTop, mainL + 6f, leftWallTop + 2f);
    pStroke.setColor(0xff3e3531);
    pStroke.setStrokeWidth(2.2f);
    c.drawPath(tmpPath, pStroke);

    // Wooden barrel tucked in left-front corner
    drawWoodenBarrel(c, mainL - 10f, leftBtm - 12f, 14f, 18f);

    // -----------------------------------------------------------------------
    // 2. RIGHT LEAN-TO STRIPED AWNING & HAY BALES
    // -----------------------------------------------------------------------
    float awnTop = upperTop + 4f;
    float awnBtm = btm - 10f;

    // Support posts under awning
    pFill.setColor(0xff543318);
    c.drawRect(r - 4f, groundTop - 4f, r, awnBtm, pFill);

    // Stacked golden hay bales under awning
    drawHayBale(c, mainR + 2f, awnBtm - 22f, r - mainR - 5f, 12f);
    drawHayBale(c, mainR + 3f, awnBtm - 12f, r - mainR - 5f, 12f);

    // Sloped cloth awning with blue-grey & cream stripes
    int stripes = 7;
    float awnW = (r + 3f) - mainR;
    for (int i = 0; i < stripes; i++) {
      float f0 = (float) i / stripes;
      float f1 = (float) (i + 1) / stripes;
      float y0L = awnTop + (groundTop - 8f - awnTop) * f0;
      float y1L = awnTop + (groundTop - 8f - awnTop) * f1;
      float y0R = awnTop + 10f + (groundTop + 4f - (awnTop + 10f)) * f0;
      float y1R = awnTop + 10f + (groundTop + 4f - (awnTop + 10f)) * f1;

      tmpPath.reset();
      tmpPath.moveTo(mainR, y0L);
      tmpPath.lineTo(mainR + awnW, y0R);
      tmpPath.lineTo(mainR + awnW, y1R);
      tmpPath.lineTo(mainR, y1L);
      tmpPath.close();

      pFill.setColor((i % 2 == 0) ? 0xff86a2b3 : 0xffe8e4d9);
      c.drawPath(tmpPath, pFill);
    }
    pStroke.setColor(0xff4a3626);
    pStroke.setStrokeWidth(1.5f);
    tmpPath.reset();
    tmpPath.moveTo(mainR, awnTop);
    tmpPath.lineTo(mainR + awnW, awnTop + 10f);
    tmpPath.lineTo(mainR + awnW, groundTop + 4f);
    tmpPath.lineTo(mainR, groundTop - 8f);
    tmpPath.close();
    c.drawPath(tmpPath, pStroke);

    // -----------------------------------------------------------------------
    // 3. MAIN FRONT WING - STONE GROUND FLOOR
    // -----------------------------------------------------------------------
    drawStoneMasonry(c, mainL, groundTop, mainR, btm);

    // Ground floor left window + green/yellow flower planter box
    float gWinX = mainL + 12f;
    float gWinY = groundTop + 7f;
    drawCabinWindow(c, gWinX, gWinY, 17f, 16f);

    pFill.setColor(0xff5c3b21);
    c.drawRect(gWinX - 3f, btm - 7f, gWinX + 20f, btm + 1f, pFill);
    pFill.setColor(0xff4a8c32);
    c.drawCircle(gWinX + 1f, btm - 6f, 4f, pFill);
    c.drawCircle(gWinX + 7f, btm - 7f, 4.5f, pFill);
    c.drawCircle(gWinX + 14f, btm - 6f, 4f, pFill);
    pFill.setColor(0xfff1c40f);
    c.drawCircle(gWinX + 2f, btm - 7f, 1.8f, pFill);
    c.drawCircle(gWinX + 8f, btm - 8f, 2f, pFill);
    c.drawCircle(gWinX + 15f, btm - 7f, 1.8f, pFill);

    // Front oak plank door + iron ring handle
    float doorTop = btm - doorH;
    pFill.setColor(0xff6b4728);
    c.drawRect(doorL, doorTop, doorL + doorW, btm, pFill);
    pStroke.setColor(0xff3e2715);
    pStroke.setStrokeWidth(2f);
    c.drawRect(doorL, doorTop, doorL + doorW, btm, pStroke);
    pStroke.setStrokeWidth(1.2f);
    for (float dx = doorL + 6f; dx < doorL + doorW - 2f; dx += 6f) {
      c.drawLine(dx, doorTop + 1f, dx, btm - 1f, pStroke);
    }
    // Stone lintel & iron ring
    pFill.setColor(0xff5a5e63);
    c.drawRect(doorL - 2f, doorTop - 4f, doorL + doorW + 2f, doorTop, pFill);
    pStroke.setColor(0xff221e1b);
    pStroke.setStrokeWidth(1.8f);
    c.drawCircle(doorL + doorW - 6f, doorTop + doorH * 0.55f, 3f, pStroke);

    // -----------------------------------------------------------------------
    // 4. MAIN FRONT WING - HALF-TIMBERED UPPER STORY & GABLE
    // -----------------------------------------------------------------------
    // Warm ochre plaster body + gable triangle
    tmpPath.reset();
    tmpPath.moveTo(mainL, groundTop);
    tmpPath.lineTo(mainL, upperTop);
    tmpPath.lineTo(gableMidX, gableApexY + 6f);
    tmpPath.lineTo(mainR, upperTop);
    tmpPath.lineTo(mainR, groundTop);
    tmpPath.close();
    pFill.setColor(0xffd9b47c);
    c.drawPath(tmpPath, pFill);

    // Subtle vertical plaster shading under eave
    pFill.setColor(0x28543318);
    c.drawRect(mainL, upperTop, mainR, upperTop + 6f, pFill);

    // Dark oak timber framing beams
    pFill.setColor(0xff543318);
    c.drawRect(mainL - 2f, groundTop - 5f, mainR + 2f, groundTop + 1f, pFill); // sill beam
    c.drawRect(mainL, upperTop - 3f, mainR, upperTop + 3f, pFill); // eave beam
    c.drawRect(mainL, upperTop, mainL + 5f, groundTop, pFill); // left post
    c.drawRect(mainR - 5f, upperTop, mainR, groundTop, pFill); // right post
    c.drawRect(gableMidX - 2.5f, gableApexY + 6f, gableMidX + 2.5f, groundTop, pFill); // center post

    // Two upper casement windows
    float uWinY = upperTop + 10f;
    drawCabinWindow(c, mainL + mw * 0.14f, uWinY, 17f, 17f);
    drawCabinWindow(c, mainR - mw * 0.14f - 17f, uWinY, 17f, 17f);

    // Small decorative wooden railing / trim panel at gable center
    pFill.setColor(0xff704826);
    c.drawRect(gableMidX - 13f, upperTop - 1f, gableMidX + 13f, upperTop + 8f, pFill);
    pStroke.setColor(0xff3e2511);
    pStroke.setStrokeWidth(1.5f);
    c.drawRect(gableMidX - 13f, upperTop - 1f, gableMidX + 13f, upperTop + 8f, pStroke);
    for (float rx = gableMidX - 9f; rx <= gableMidX + 9f; rx += 4.5f) {
      c.drawLine(rx, upperTop - 1f, rx, upperTop + 8f, pStroke);
    }

    // -----------------------------------------------------------------------
    // 5. STEEP PITCHED SLATE ROOF & STONE CHIMNEY
    // -----------------------------------------------------------------------
    // Left roof slope (North-South ridge down to left eave)
    tmpPath.reset();
    tmpPath.moveTo(gableMidX, ridgeTopY);
    tmpPath.lineTo(mainL - 8f, ridgeTopY + 18f);
    tmpPath.lineTo(mainL - 8f, upperTop + 7f);
    tmpPath.lineTo(gableMidX, gableApexY);
    tmpPath.close();
    pFill.setColor(0xff6b615c);
    c.drawPath(tmpPath, pFill);

    // Right roof slope (North-South ridge down to right eave)
    tmpPath.reset();
    tmpPath.moveTo(gableMidX, ridgeTopY);
    tmpPath.lineTo(mainR + 8f, ridgeTopY + 18f);
    tmpPath.lineTo(mainR + 8f, upperTop + 7f);
    tmpPath.lineTo(gableMidX, gableApexY);
    tmpPath.close();
    pFill.setColor(0xff5e5550);
    c.drawPath(tmpPath, pFill);

    // Staggered slate shingle tiles on left & right slopes
    drawGableSlateShingles(c, mainL - 6f, gableMidX, ridgeTopY, gableApexY, upperTop + 5f, true);
    drawGableSlateShingles(c, gableMidX, mainR + 6f, ridgeTopY, gableApexY, upperTop + 5f, false);

    // Ridge beam & front gable bargeboard trim
    pStroke.setColor(0xff3b322e);
    pStroke.setStrokeWidth(3f);
    c.drawLine(gableMidX, ridgeTopY, gableMidX, gableApexY, pStroke);

    pStroke.setColor(0xff4a2d16);
    pStroke.setStrokeWidth(4f);
    c.drawLine(mainL - 8f, upperTop + 7f, gableMidX, gableApexY, pStroke);
    c.drawLine(gableMidX, gableApexY, mainR + 8f, upperTop + 7f, pStroke);

    // Stone chimney rising from upper-left roof slope
    float chimL = gableMidX - mw * 0.28f;
    float chimR = chimL + 16f;
    float chimT = ridgeTopY - 6f;
    float chimB = ridgeTopY + 24f;
    drawStoneMasonry(c, chimL, chimT, chimR, chimB);
    pFill.setColor(0xff4d4744);
    c.drawRect(chimL - 2f, chimT - 4f, chimR + 2f, chimT + 2f, pFill);
    pStroke.setColor(0xff2d2826);
    pStroke.setStrokeWidth(1.5f);
    c.drawRect(chimL - 2f, chimT - 4f, chimR + 2f, chimT + 2f, pStroke);

    // Snow caps if in snow biome
    if (b.biome == BIOME_SNOW) {
      pFill.setColor(0xfff4f8fc);
      c.drawRect(chimL - 2f, chimT - 5f, chimR + 2f, chimT, pFill);
      tmpPath.reset();
      tmpPath.moveTo(mainL - 8f, upperTop + 5f);
      tmpPath.lineTo(gableMidX, gableApexY - 2f);
      tmpPath.lineTo(mainR + 8f, upperTop + 5f);
      tmpPath.lineTo(mainR + 8f, upperTop + 10f);
      tmpPath.lineTo(gableMidX, gableApexY + 3f);
      tmpPath.lineTo(mainL - 8f, upperTop + 10f);
      tmpPath.close();
      c.drawPath(tmpPath, pFill);
    }
  }

  private void drawStoneMasonry(Canvas c, float l, float t, float r, float btm) {
    pFill.setColor(0xff7e8287);
    c.drawRect(l, t, r, btm, pFill);

    float rowH = 7f;
    int rowIdx = 0;
    for (float sy = t + 1f; sy < btm - 2f; sy += rowH) {
      float offset = (rowIdx % 2 == 0) ? 0f : 6f;
      for (float sx = l + offset; sx < r - 3f; sx += 12f) {
        float bw = Math.min(10f, r - sx - 1f);
        float bh = Math.min(rowH - 1.5f, btm - sy - 1f);
        if (bw > 2f && bh > 2f) {
          int shade = ((int) (sx * 3 + sy * 5) % 3);
          pFill.setColor(shade == 0 ? 0xff8d9196 : (shade == 1 ? 0xff6f7378 : 0xff7b7f85));
          c.drawRect(sx + 0.5f, sy, sx + bw, sy + bh, pFill);
        }
      }
      rowIdx++;
    }

    // Subtle foundation dirt shadow
    pFill.setColor(0x33181a1c);
    c.drawRect(l, btm - 5f, r, btm, pFill);

    pStroke.setColor(0xff4a4d52);
    pStroke.setStrokeWidth(1.4f);
    c.drawRect(l, t, r, btm, pStroke);
  }

  private void drawSlateShinglesRect(Canvas c, float l, float t, float r, float btm) {
    float rowH = 7f;
    int row = 0;
    for (float sy = t + 2f; sy < btm - 3f; sy += rowH) {
      float off = (row % 2 == 0) ? 0f : 5f;
      for (float sx = l + off; sx < r - 4f; sx += 10f) {
        pFill.setColor(((row + (int) sx) % 2 == 0) ? 0xff7a706b : 0xff5a514d);
        c.drawRect(sx, sy, Math.min(r - 1f, sx + 8f), Math.min(btm - 1f, sy + 5.5f), pFill);
      }
      row++;
    }
  }

  private void drawGableSlateShingles(Canvas c, float x0, float x1, float ridgeTopY,
      float gableApexY, float eaveBtmY, boolean isLeft) {
    float rowH = 8f;
    float spanX = x1 - x0;
    int rows = Math.max(4, (int) ((eaveBtmY - ridgeTopY) / rowH));

    for (int r = 0; r < rows; r++) {
      float f = (float) r / rows;
      float sy = ridgeTopY + 14f + (eaveBtmY - (ridgeTopY + 14f)) * f;
      float off = (r % 2 == 0) ? 0f : 5f;

      for (float sx = x0 + 2f + off; sx < x1 - 7f; sx += 10f) {
        float slopeFactor = isLeft ? ((sx - x0) / spanX) : ((x1 - sx) / spanX);
        float maxTop = ridgeTopY + (1f - slopeFactor) * 18f;
        float maxBtm = eaveBtmY - slopeFactor * (eaveBtmY - gableApexY);
        if (sy >= maxTop && sy + 6f <= maxBtm) {
          int tone = (r * 7 + (int) sx) % 3;
          pFill.setColor(tone == 0 ? 0xff7c726c : (tone == 1 ? 0xff625954 : 0xff524a46));
          c.drawRect(sx, sy, sx + 8.5f, sy + 6.5f, pFill);
          pStroke.setColor(0xff3e3734);
          pStroke.setStrokeWidth(0.9f);
          c.drawRect(sx, sy, sx + 8.5f, sy + 6.5f, pStroke);
        }
      }
    }
  }

  private void drawCabinWindow(Canvas c, float x, float y, float w, float h) {
    pFill.setColor(0xff362a21);
    c.drawRect(x, y, x + w, y + h, pFill);
    pFill.setColor(0xff5b7080);
    c.drawRect(x + 2f, y + 2f, x + w - 2f, y + h - 2f, pFill);
    pStroke.setColor(0xff4a2d16);
    pStroke.setStrokeWidth(1.8f);
    c.drawRect(x, y, x + w, y + h, pStroke);
    c.drawLine(x + w * 0.5f, y + 1f, x + w * 0.5f, y + h - 1f, pStroke);
    c.drawLine(x + 1f, y + h * 0.5f, x + w - 1f, y + h * 0.5f, pStroke);
  }

  private void drawWoodenBarrel(Canvas c, float x, float y, float w, float h) {
    pFill.setColor(0xff9c6b3b);
    c.drawRect(x, y, x + w, y + h, pFill);
    pFill.setColor(0xff7d522a);
    c.drawRect(x + 2f, y + 1f, x + w - 2f, y + 4f, pFill);
    pFill.setColor(0xff3a3532);
    c.drawRect(x, y + 4f, x + w, y + 6.5f, pFill);
    c.drawRect(x, y + h - 6f, x + w, y + h - 3.5f, pFill);
    pStroke.setColor(0xff422813);
    pStroke.setStrokeWidth(1.2f);
    c.drawRect(x, y, x + w, y + h, pStroke);
  }

  private void drawHayBale(Canvas c, float x, float y, float w, float h) {
    pFill.setColor(0xffc99c49);
    c.drawRect(x, y, x + w, y + h, pFill);
    pStroke.setColor(0xff8c6623);
    pStroke.setStrokeWidth(1.2f);
    c.drawRect(x, y, x + w, y + h, pStroke);
    c.drawLine(x + w * 0.3f, y, x + w * 0.3f, y + h, pStroke);
    c.drawLine(x + w * 0.7f, y, x + w * 0.7f, y + h, pStroke);
  }

  private void drawCabinInterior(Canvas c, float l, float t, float r, float btm, Building b) {
    float w = b.w;
    float h = b.h;
    float splitX = l + w * 0.48f;
    float splitY = t + h * 0.49f;

    // -----------------------------------------------------------------------
    // 1. FLOORING (Aged left-wing wood & warm right-wing oak planks)
    // -----------------------------------------------------------------------
    pFill.setColor(0xffb5895a);
    c.drawRect(l, t, splitX, btm, pFill);
    pFill.setColor(0xffcca06e);
    c.drawRect(splitX, t, r, btm, pFill);

    pStroke.setColor(0xff946b42);
    pStroke.setStrokeWidth(1.3f);
    for (float fx = l + 12f; fx < r - 4f; fx += 12f) {
      c.drawLine(fx, t + 5f, fx, btm - 5f, pStroke);
    }
    for (float fy = t + 16f; fy < btm - 6f; fy += 24f) {
      c.drawLine(l + 5f, fy, r - 5f, fy, pStroke);
    }

    // Stone kitchen hearth floor in top-left corner
    pFill.setColor(0xff7d828a);
    c.drawRect(l + 6f, t + 6f, l + 46f, t + 36f, pFill);
    pStroke.setColor(0xff585c63);
    pStroke.setStrokeWidth(1.2f);
    c.drawRect(l + 6f, t + 6f, l + 46f, t + 36f, pStroke);

    // -----------------------------------------------------------------------
    // 2. OUTER WALLS + MAIN FRONT DOORWAY
    // -----------------------------------------------------------------------
    pFill.setColor(0xff42362f);
    c.drawRect(l, t, r, t + 6f, pFill);       // Top wall
    c.drawRect(l, t, l + 6f, btm, pFill);     // Left wall
    c.drawRect(r - 6f, t, r, btm, pFill);     // Right wall

    float doorW = 30f;
    float doorL = splitX + (r - splitX) * 0.5f - doorW * 0.5f;
    float doorR = doorL + doorW;
    c.drawRect(l, btm - 6f, doorL, btm, pFill);
    c.drawRect(doorR, btm - 6f, r, btm, pFill);

    // Window light highlights along outer walls
    pFill.setColor(0xff80b3cc);
    c.drawRect(l + 18f, t + 1f, l + 34f, t + 5f, pFill);
    c.drawRect(splitX + 20f, t + 1f, splitX + 38f, t + 5f, pFill);
    c.drawRect(l + 16f, btm - 5f, l + 34f, btm - 1f, pFill);

    // -----------------------------------------------------------------------
    // 3. INTERIOR PARTITION WALLS (4 Rooms with Wide Connecting Doorways)
    // -----------------------------------------------------------------------
    pFill.setColor(0xff543d2b);
    float hDoorW = 26f;
    float leftHallX = l + (splitX - l) * 0.5f - hDoorW * 0.5f;
    float rightHallX = splitX + (r - splitX) * 0.5f - hDoorW * 0.5f;

    // Horizontal divider wall (with doorway into Kitchen & doorway into Bedroom)
    c.drawRect(l + 6f, splitY - 2.5f, leftHallX, splitY + 2.5f, pFill);
    c.drawRect(leftHallX + hDoorW, splitY - 2.5f, rightHallX, splitY + 2.5f, pFill);
    c.drawRect(rightHallX + hDoorW, splitY - 2.5f, r - 6f, splitY + 2.5f, pFill);

    // Vertical divider wall (with upper & lower connecting doorways)
    float vDoorH = 26f;
    float topDoorY = t + (splitY - t) * 0.5f - vDoorH * 0.5f;
    float btmDoorY = splitY + (btm - splitY) * 0.5f - vDoorH * 0.5f;
    c.drawRect(splitX - 2.5f, t + 6f, splitX + 2.5f, topDoorY, pFill);
    c.drawRect(splitX - 2.5f, topDoorY + vDoorH, splitX + 2.5f, btmDoorY, pFill);
    c.drawRect(splitX - 2.5f, btmDoorY + vDoorH, splitX + 2.5f, btm - 6f, pFill);

    // -----------------------------------------------------------------------
    // ROOM 1 (TOP-LEFT): KITCHEN & HEARTH
    // -----------------------------------------------------------------------
    // Stone hearth / wood-burning stove
    pFill.setColor(0xff4a4e54);
    c.drawRect(l + 10f, t + 8f, l + 38f, t + 24f, pFill);
    pFill.setColor(0xffe67e22);
    c.drawCircle(l + 24f, t + 18f, 4.5f, pFill);
    pFill.setColor(0xfff1c40f);
    c.drawCircle(l + 24f, t + 18f, 2.2f, pFill);

    // Kitchen dining table + benches + bread/plates
    float ktL = l + 54f, ktT = t + 22f, ktR = splitX - 14f, ktB = t + 48f;
    pFill.setColor(0xff784f2b);
    c.drawRect(ktL, ktT, ktR, ktB, pFill);
    pFill.setColor(0xff9c6b3b);
    c.drawRect(ktL - 4f, ktT + 4f, ktL - 1f, ktB - 4f, pFill);
    c.drawRect(ktR + 1f, ktT + 4f, ktR + 4f, ktB - 4f, pFill);
    pFill.setColor(0xfff0e6d2);
    c.drawCircle(ktL + 10f, ktT + 12f, 3.5f, pFill);
    pFill.setColor(0xffd49b4b);
    c.drawRect(ktR - 14f, ktT + 8f, ktR - 5f, ktT + 16f, pFill);

    // Pantry barrel
    drawWoodenBarrel(c, l + 10f, splitY - 26f, 15f, 17f);

    // -----------------------------------------------------------------------
    // ROOM 2 (TOP-RIGHT): MASTER BEDROOM
    // -----------------------------------------------------------------------
    // Bedroom rug
    pFill.setColor(0xff8c3b32);
    c.drawRect(splitX + 18f, t + 42f, r - 22f, splitY - 12f, pFill);
    pFill.setColor(0xffd9a75b);
    c.drawRect(splitX + 23f, t + 46f, r - 27f, splitY - 16f, pFill);

    // Double wooden bed
    float bedL = r - 44f, bedT = t + 8f, bedR = r - 9f, bedB = t + 42f;
    pFill.setColor(0xff5c3b21);
    c.drawRect(bedL, bedT, bedR, bedB, pFill);
    pFill.setColor(0xff3b6e8c);
    c.drawRect(bedL + 2f, bedT + 10f, bedR - 2f, bedB - 2f, pFill);
    pFill.setColor(0xffffffff);
    c.drawRect(bedL + 3f, bedT + 3f, bedL + 15f, bedT + 9f, pFill);
    c.drawRect(bedL + 19f, bedT + 3f, bedR - 3f, bedT + 9f, pFill);

    // Nightstand + glowing lantern
    pFill.setColor(0xff6e472a);
    c.drawRect(bedL - 16f, t + 9f, bedL - 3f, t + 22f, pFill);
    pFill.setColor(0xfff1c40f);
    c.drawCircle(bedL - 9.5f, t + 15.5f, 3f, pFill);

    // Wooden wardrobe / chest on left side of bedroom
    pFill.setColor(0xff5c3b21);
    c.drawRect(splitX + 10f, t + 8f, splitX + 34f, t + 22f, pFill);

    // -----------------------------------------------------------------------
    // ROOM 3 (BOTTOM-LEFT): WORKSHOP & STORAGE ROOM
    // -----------------------------------------------------------------------
    // Workbench along left wall
    pFill.setColor(0xff6e472a);
    c.drawRect(l + 8f, splitY + 12f, l + 24f, btm - 28f, pFill);
    pFill.setColor(0xff95a5a6);
    c.drawRect(l + 12f, splitY + 20f, l + 18f, splitY + 29f, pFill);

    // Supply crates & barrels
    pFill.setColor(0xff8c6239);
    c.drawRect(l + 32f, btm - 28f, l + 50f, btm - 10f, pFill);
    pStroke.setColor(0xff4a2c16);
    pStroke.setStrokeWidth(1.4f);
    c.drawRect(l + 32f, btm - 28f, l + 50f, btm - 10f, pStroke);
    c.drawLine(l + 32f, btm - 28f, l + 50f, btm - 10f, pStroke);

    pFill.setColor(0xffa67c4e);
    c.drawRect(l + 54f, btm - 24f, l + 69f, btm - 10f, pFill);
    c.drawRect(l + 54f, btm - 24f, l + 69f, btm - 10f, pStroke);

    drawWoodenBarrel(c, splitX - 24f, splitY + 10f, 15f, 18f);

    // -----------------------------------------------------------------------
    // ROOM 4 (BOTTOM-RIGHT): ENTRY & LIVING ROOM
    // -----------------------------------------------------------------------
    // Ornate living room rug
    float rugL = splitX + 18f, rugR = r - 24f;
    float rugT = splitY + 18f, rugB = btm - 20f;
    pFill.setColor(0xff36506c);
    c.drawRect(rugL, rugT, rugR, rugB, pFill);
    pFill.setColor(0xffb84435);
    c.drawRect(rugL + 4f, rugT + 4f, rugR - 4f, rugB - 4f, pFill);
    pFill.setColor(0xffdfa85b);
    c.drawRect(rugL + 9f, rugT + 8f, rugR - 9f, rugB - 8f, pFill);

    // Wooden armchair / sofa + small coffee table
    pFill.setColor(0xff7d3c2e);
    c.drawRect(splitX + 12f, splitY + 26f, splitX + 26f, splitY + 52f, pFill);
    pFill.setColor(0xff5c3b21);
    c.drawRect(splitX + 12f, splitY + 26f, splitX + 16f, splitY + 52f, pFill);

    // Bookshelf along right wall
    float shelfL = r - 18f, shelfR = r - 7f, shelfT = splitY + 12f, shelfB = btm - 20f;
    pFill.setColor(0xff6e472a);
    c.drawRect(shelfL, shelfT, shelfR, shelfB, pFill);
    pFill.setColor(0xffc0392b); c.drawRect(shelfL + 2f, shelfT + 4f, shelfR - 2f, shelfT + 10f, pFill);
    pFill.setColor(0xff27ae60); c.drawRect(shelfL + 2f, shelfT + 13f, shelfR - 2f, shelfT + 19f, pFill);
    pFill.setColor(0xfff39c12); c.drawRect(shelfL + 2f, shelfT + 22f, shelfR - 2f, shelfT + 28f, pFill);
  }

  // =========================================================================
  // GRITTY POST-APOCALYPTIC CITY BUILDINGS (Guns / Meds / Bank / Urban)
  // =========================================================================
  private void drawCityExterior(Canvas c, float l, float t, float r, float btm, Building b) {
    // Deep drop shadow
    pFill.setColor(0x66000000);
    c.drawRect(l - 5f, btm - 4f, r + 7f, btm + 8f, pFill);

    float roofBottom = t + b.h * 0.42f;
    boolean isMed = (b.type == TYPE_CLINIC || b.type == TYPE_PHARMACY);
    boolean isArmory = (b.type == TYPE_HARDWARE || b.type == TYPE_POLICE);
    boolean isBank = (b.type == TYPE_DINER);

    // Wall color by district role
    int wallCol = 0xff6b7078; // Concrete gray
    int blockLine = 0xff4c5159;
    if (isMed) { wallCol = 0xff9aa1ab; blockLine = 0xff707680; }
    else if (isArmory) { wallCol = 0xff4c5259; blockLine = 0xff32363b; }
    else if (isBank) { wallCol = 0xff5e5852; blockLine = 0xff3e3935; }
    else if (b.style % 2 == 0) { wallCol = 0xff6b4238; blockLine = 0xff472922; } // Weathered dark brick

    // Draw main wall
    pFill.setColor(wallCol);
    c.drawRect(l, roofBottom - 2f, r, btm, pFill);

    // Cinderblock / brick lines
    pStroke.setColor(blockLine);
    pStroke.setStrokeWidth(1.5f);
    for (float ly = roofBottom + 6f; ly < btm; ly += 7f) {
      c.drawLine(l, ly, r, ly, pStroke);
    }
    for (float lx = l + 12f; lx < r; lx += 16f) {
      c.drawLine(lx, roofBottom, lx, btm, pStroke);
    }

    // Grime & dirt along bottom foundation
    pFill.setColor(0x55181a1c);
    c.drawRect(l, btm - 9f, r, btm, pFill);

    // Graffiti tag marks on left wall
    pStroke.setColor((b.style % 2 == 0) ? 0xaaeceff4 : 0xaaeb4d4b);
    pStroke.setStrokeWidth(1.4f);
    c.drawLine(l + 6f, btm - 18f, l + 14f, btm - 12f, pStroke);
    c.drawLine(l + 14f, btm - 18f, l + 7f, btm - 11f, pStroke);
    c.drawLine(l + 16f, btm - 15f, l + 22f, btm - 15f, pStroke);

    // Flat weathered tar/gravel roof
    pFill.setColor(0xff2c3036);
    c.drawRect(l - 4f, t - 4f, r + 4f, roofBottom, pFill);

    // Raised concrete parapet border around roof
    pStroke.setColor(0xff5a6069);
    pStroke.setStrokeWidth(3f);
    c.drawRect(l - 3f, t - 3f, r + 3f, roofBottom - 1f, pStroke);

    // Rooftop AC Unit & Vent Box
    float acX = l + b.w * 0.62f, acY = t + 4f;
    pFill.setColor(0xff6c7480);
    c.drawRect(acX, acY, acX + 18f, acY + 13f, pFill);
    pStroke.setColor(0xff383d45); pStroke.setStrokeWidth(1.5f);
    c.drawRect(acX, acY, acX + 18f, acY + 13f, pStroke);
    pFill.setColor(0xff23272e);
    c.drawCircle(acX + 9f, acY + 6.5f, 4f, pFill);

    // Snow cap if in snow biome
    if (b.biome == BIOME_SNOW) {
      pFill.setColor(0xfff0f6fc);
      c.drawRect(l - 4f, t - 4f, r + 4f, t + 4f, pFill);
    }

    // Overgrown creeping vines on roof & left corner
    pFill.setColor(0xff1e471a);
    c.drawCircle(l + 2f, t + 3f, 7f, pFill);
    c.drawCircle(l + 10f, t + 1f, 6f, pFill);
    c.drawCircle(l + 4f, t + 12f, 6f, pFill);
    c.drawCircle(l + 6f, roofBottom + 3f, 6f, pFill);
    pFill.setColor(0xff347528);
    c.drawCircle(l + 4f, t + 5f, 4.5f, pFill);
    c.drawCircle(l + 12f, t + 3f, 4f, pFill);
    c.drawCircle(l + 3f, roofBottom + 1f, 4f, pFill);

    // Dark broken windows + wooden planks nailed across
    float winY = roofBottom + 8f, winW = 16f, winH = 16f;
    float wL = l + 10f, wR = r - 10f - winW;
    pFill.setColor(0xff15191f);
    c.drawRect(wL, winY, wL + winW, winY + winH, pFill);
    c.drawRect(wR, winY, wR + winW, winY + winH, pFill);
    pStroke.setColor(0xff2b3038); pStroke.setStrokeWidth(2f);
    c.drawRect(wL, winY, wL + winW, winY + winH, pStroke);
    c.drawRect(wR, winY, wR + winW, winY + winH, pStroke);

    // Boarded planks or Bank bars
    if (isBank) {
      pStroke.setColor(0xff9aa3ad); pStroke.setStrokeWidth(1.5f);
      for (float bx = wL + 4f; bx < wL + winW; bx += 4f) c.drawLine(bx, winY, bx, winY + winH, pStroke);
      for (float bx = wR + 4f; bx < wR + winW; bx += 4f) c.drawLine(bx, winY, bx, winY + winH, pStroke);
    } else {
      pFill.setColor(0xff6b4728);
      c.drawRect(wL - 1f, winY + 3f, wL + winW + 1f, winY + 7f, pFill);
      c.drawRect(wL - 1f, winY + 10f, wL + winW + 1f, winY + 14f, pFill);
      c.drawRect(wR - 1f, winY + 4f, wR + winW + 1f, winY + 8f, pFill);
      c.drawRect(wR - 1f, winY + 11f, wR + winW + 1f, winY + 15f, pFill);
    }

    // Doorway & steel shutter frame
    float doorW = 32f, doorL = l + (b.w - doorW) / 2f;
    pFill.setColor(0xff14171a);
    c.drawRect(doorL, btm - 22f, doorL + doorW, btm, pFill);
    pFill.setColor(isArmory ? 0xff3b424a : 0xff4c535e);
    c.drawRect(doorL - 2f, btm - 25f, doorL + doorW + 2f, btm - 21f, pFill);

    // Thematic Sign Badges on Roof Fascia (Tied to Meds / Guns / Money)
    float midX = l + b.w * 0.5f;
    float signY = roofBottom - 7f;
    if (isMed) {
      // Bold White/Red Cross Medical Badge
      pFill.setColor(0xfff0f4f8);
      c.drawRect(midX - 9f, signY - 6f, midX + 9f, signY + 6f, pFill);
      pFill.setColor(0xffd63031);
      c.drawRect(midX - 2f, signY - 4.5f, midX + 2f, signY + 4.5f, pFill);
      c.drawRect(midX - 5f, signY - 1.8f, midX + 5f, signY + 1.8f, pFill);
    } else if (isArmory) {
      // Tactical Armory Orange/Black Sign
      pFill.setColor(0xff22262b);
      c.drawRect(midX - 14f, signY - 5f, midX + 14f, signY + 5f, pFill);
      pFill.setColor(0xffe67e22);
      c.drawRect(midX - 12f, signY - 3f, midX + 12f, signY + 3f, pFill);
      pFill.setColor(0xff1a1d21);
      c.drawCircle(midX, signY, 2f, pFill);
    } else if (isBank) {
      // Bank Gold Trim Emblem
      pFill.setColor(0xff24211c);
      c.drawRect(midX - 12f, signY - 5f, midX + 12f, signY + 5f, pFill);
      pFill.setColor(0xfff1c40f);
      c.drawRect(midX - 9f, signY - 3f, midX + 9f, signY + 3f, pFill);
    }
  }

  private void drawCityInterior(Canvas c, float l, float t, float r, float btm, Building b) {
    // Gritty tiled concrete floor
    pFill.setColor(0xff4a5058);
    c.drawRect(l, t, r, btm, pFill);

    pStroke.setColor(0xff383d45);
    pStroke.setStrokeWidth(1f);
    for (float fx = l + 10f; fx < r - 4f; fx += 10f) c.drawLine(fx, t + 4f, fx, btm - 4f, pStroke);
    for (float fy = t + 10f; fy < btm - 4f; fy += 10f) c.drawLine(l + 4f, fy, r - 4f, fy, pStroke);

    // Concrete interior walls
    pFill.setColor(0xff262a30);
    c.drawRect(l, t, r, t + 5f, pFill);
    c.drawRect(l, t, l + 5f, btm, pFill);
    c.drawRect(r - 5f, t, r, btm, pFill);
    float doorW = 34f, doorL = l + (b.w - doorW) / 2f, doorR = doorL + doorW;
    c.drawRect(l, btm - 5f, doorL, btm, pFill);
    c.drawRect(doorR, btm - 5f, r, btm, pFill);

    boolean isMed = (b.type == TYPE_CLINIC || b.type == TYPE_PHARMACY);
    boolean isArmory = (b.type == TYPE_HARDWARE || b.type == TYPE_POLICE);

    // Metal Supply Counter
    pFill.setColor(isMed ? 0xffcbd3de : (isArmory ? 0xff3b424d : 0xff6e573e));
    c.drawRect(r - 36f, t + 8f, r - 7f, t + 22f, pFill);

    // Supply Crates / Med Beds
    if (isMed) {
      pFill.setColor(0xffdde3eb);
      c.drawRect(l + 8f, t + 8f, l + 34f, t + 18f, pFill);
      pFill.setColor(0xffd63031);
      c.drawRect(l + 18f, t + 10f, l + 24f, t + 16f, pFill);
    } else {
      pFill.setColor(0xff4c5e3a);
      c.drawRect(l + 8f, t + 8f, l + 22f, t + 18f, pFill);
      pFill.setColor(0xff6b5235);
      c.drawRect(l + 24f, t + 8f, l + 36f, t + 18f, pFill);
    }
  }

  private void drawGasStationExterior(Canvas c, float l, float t, float r, float btm, Building b) {
    pFill.setColor(0x55000000);
    c.drawRect(l - 4f, btm - 4f, r + 6f, btm + 6f, pFill);

    float roofBottom = t + b.h * 0.36f;

    // Cream & brick mini-mart walls
    pFill.setColor(0xffe6dfd1);
    c.drawRect(l, roofBottom - 2f, r, btm, pFill);
    pFill.setColor(0xff9e4131);
    c.drawRect(l, btm - 12f, r, btm, pFill);

    // Flat retro canopy roof with red & yellow stripe
    pFill.setColor(0xff3a424d);
    c.drawRect(l - 4f, t - 4f, r + 4f, roofBottom, pFill);
    pFill.setColor(0xffd63c2e);
    c.drawRect(l - 4f, roofBottom - 8f, r + 4f, roofBottom - 3f, pFill);
    pFill.setColor(0xfff5c438);
    c.drawRect(l - 4f, roofBottom - 3f, r + 4f, roofBottom + 1f, pFill);

    if (b.biome == BIOME_SNOW) {
      pFill.setColor(0xfff5faff);
      c.drawRect(l - 4f, t - 4f, r + 4f, t + 4f, pFill);
    }

    // Storefront glass windows
    float winY = roofBottom + 8f, winH = 17f, winW = 18f;
    pFill.setColor(0xff7ec8f2);
    c.drawRect(l + 10f, winY, l + 10f + winW, winY + winH, pFill);
    c.drawRect(r - 10f - winW, winY, r - 10f, winY + winH, pFill);
    pStroke.setColor(0xff2c3340); pStroke.setStrokeWidth(1.8f);
    c.drawRect(l + 10f, winY, l + 10f + winW, winY + winH, pStroke);
    c.drawRect(r - 10f - winW, winY, r - 10f, winY + winH, pStroke);

    // Doorway
    float doorW = 32f, doorL = l + (b.w - doorW) / 2f;
    pFill.setColor(0xff221711);
    c.drawRect(doorL, btm - 22f, doorL + doorW, btm, pFill);
    pFill.setColor(0xffd63c2e);
    c.drawRect(doorL - 2f, btm - 25f, doorL + doorW + 2f, btm - 21f, pFill);
  }

  private void drawGasStationInterior(Canvas c, float l, float t, float r, float btm, Building b) {
    pFill.setColor(0xffcfd4db);
    c.drawRect(l, t, r, btm, pFill);

    // Checkered mini-mart floor
    pFill.setColor(0xffb8bfc9);
    for (float fx = l + 6f; fx < r - 10f; fx += 12f) {
      for (float fy = t + 6f; fy < btm - 10f; fy += 12f) {
        if ((((int) (fx + fy)) / 12) % 2 == 0) {
          c.drawRect(fx, fy, Math.min(r - 5f, fx + 6f), Math.min(btm - 5f, fy + 6f), pFill);
        }
      }
    }

    pFill.setColor(0xff3b424d);
    c.drawRect(l, t, r, t + 5f, pFill);
    c.drawRect(l, t, l + 5f, btm, pFill);
    c.drawRect(r - 5f, t, r, btm, pFill);
    float doorW = 34f, doorL = l + (b.w - doorW) / 2f, doorR = doorL + doorW;
    c.drawRect(l, btm - 5f, doorL, btm, pFill);
    c.drawRect(doorR, btm - 5f, r, btm, pFill);

    // Checkout counter & snack shelves
    pFill.setColor(0xff8c4332);
    c.drawRect(r - 34f, t + 8f, r - 7f, t + 22f, pFill);
    pFill.setColor(0xff525c6b);
    c.drawRect(l + 8f, t + 8f, l + 36f, t + 18f, pFill);
    pFill.setColor(0xff2e86de); c.drawRect(l + 10f, t + 10f, l + 16f, t + 15f, pFill);
    pFill.setColor(0xffe67e22); c.drawRect(l + 18f, t + 10f, l + 24f, t + 15f, pFill);
    pFill.setColor(0xff2ecc71); c.drawRect(l + 26f, t + 10f, l + 32f, t + 15f, pFill);
  }

  private void drawGasPumpsAndCanopy(Canvas c, float l, float r, float btm, Building b) {
    pFill.setColor(0xff5b616b);
    c.drawRect(l + 4f, btm + 2f, r - 4f, btm + 26f, pFill);
    pStroke.setColor(0xff3e434a); pStroke.setStrokeWidth(1.5f);
    c.drawRect(l + 4f, btm + 2f, r - 4f, btm + 26f, pStroke);

    float midX = (l + r) * 0.5f;
    for (int side = -1; side <= 1; side += 2) {
      float px = midX + side * 16f;
      float py = btm + 10f;
      pFill.setColor(0xff20242b);
      c.drawRect(px - 5f, py - 2f, px + 5f, py + 12f, pFill);
      pFill.setColor(0xffd63c2e);
      c.drawRect(px - 4f, py - 1f, px + 4f, py + 11f, pFill);
      pFill.setColor(0xffd5dde8);
      c.drawRect(px - 3f, py + 1f, px + 3f, py + 5f, pFill);
      pFill.setColor(b.fuelReserve > 1f ? 0xff5eff82 : 0xff6b7280);
      c.drawRect(px - 2f, py + 2f, px + 2f, py + 4f, pFill);
    }
  }

  private void drawExterior(Canvas c, float l, float t, float r, float btm, Building b) {
    pFill.setColor(0x55000000);
    c.drawRect(l - 6f, btm - 4f, r + 8f, btm + 8f, pFill);

    float roofBottom = t + b.h * 0.44f;

    if (b.biome == BIOME_DESERT) {
      drawDesertPueblo(c, l, t, r, btm, b);
      return;
    }

    int sidingColor = 0xffd4a773;
    int sidingLine = 0xffa47949;
    int roofColor = 0xffb53a29;
    int roofDark = 0xff832417;
    int roofTrim = 0xfffaeed9;

    switch (b.style) {
      case 0:
        roofColor = 0xff296ca3; roofDark = 0xff1b4a72; sidingColor = 0xffe6ebf0; sidingLine = 0xffb0bac4; break;
      case 1:
        roofColor = 0xff2e7d4a; roofDark = 0xff1c5330; sidingColor = 0xffbfa482; sidingLine = 0xff8c755c; break;
      case 2:
        roofColor = 0xffb53a29; roofDark = 0xff832417; sidingColor = 0xfff0eee6; sidingLine = 0xff4a2c16; break;
      case 3:
        roofColor = 0xffc98327; roofDark = 0xff935b13; sidingColor = 0xffcca878; sidingLine = 0xff9e7a4b; break;
      case 4:
        roofColor = 0xff7d488e; roofDark = 0xff583165; sidingColor = 0xffded6cb; sidingLine = 0xffaa9f91; break;
      case 5:
        roofColor = 0xff4a5361; roofDark = 0xff333a45; sidingColor = 0xff9c4e3b; sidingLine = 0xff6b2d1f; break;
      default:
        roofColor = 0xffa34127; roofDark = 0xff752c17; sidingColor = 0xffc79663; sidingLine = 0xff916436; break;
    }

    pFill.setColor(sidingColor);
    c.drawRect(l, roofBottom - 2f, r, btm, pFill);

    if (b.style == 2) {
      pStroke.setColor(0xff4a2c16);
      pStroke.setStrokeWidth(3f);
      c.drawRect(l, roofBottom, r, btm, pStroke);
      c.drawLine(l + b.w * 0.28f, roofBottom, l + b.w * 0.28f, btm, pStroke);
      c.drawLine(r - b.w * 0.28f, roofBottom, r - b.w * 0.28f, btm, pStroke);
      c.drawLine(l, roofBottom, l + b.w * 0.28f, btm, pStroke);
      c.drawLine(r - b.w * 0.28f, roofBottom, r, btm, pStroke);
    } else {
      pStroke.setColor(sidingLine);
      pStroke.setStrokeWidth(2f);
      for (float ly = roofBottom + 6f; ly < btm; ly += 8f) {
        c.drawLine(l, ly, r, ly, pStroke);
      }
    }

    if (b.style == 0 || b.style == 4 || b.biome == BIOME_SNOW) {
      pFill.setColor(0xff6e7580);
      c.drawRect(l + 12f, t - 14f, l + 22f, roofBottom - 6f, pFill);
      pFill.setColor(0xff4d535c);
      c.drawRect(l + 10f, t - 16f, l + 24f, t - 12f, pFill);
    }

    pFill.setColor(roofColor);
    c.drawRect(l - 5f, t - 6f, r + 5f, roofBottom, pFill);

    pStroke.setColor(roofDark);
    pStroke.setStrokeWidth(2.5f);
    for (float ry = t + 2f; ry < roofBottom - 2f; ry += 7f) {
      c.drawLine(l - 5f, ry, r + 5f, ry, pStroke);
    }

    if (b.biome == BIOME_SNOW) {
      pFill.setColor(0xfff5faff);
      c.drawRect(l - 5f, t - 6f, r + 5f, t + 4f, pFill);
      for (float ix = l - 2f; ix < r + 2f; ix += 8f) {
        c.drawRect(ix, roofBottom - 1f, ix + 3f, roofBottom + 4f, pFill);
      }
    }

    pFill.setColor(roofTrim);
    c.drawRect(l - 6f, roofBottom - 3f, r + 6f, roofBottom + 3f, pFill);

    if (b.style == 1 || b.style == 3) {
      pFill.setColor(0xff2d7a3e);
      c.drawCircle(l + 4f, roofBottom - 2f, 6f, pFill);
      c.drawCircle(l + 10f, roofBottom + 4f, 5f, pFill);
      c.drawCircle(l + 6f, roofBottom + 14f, 7f, pFill);
      c.drawCircle(l + 8f, btm - 10f, 6f, pFill);
      c.drawCircle(r - 8f, roofBottom + 2f, 5f, pFill);
    }

    float winY = roofBottom + 10f;
    float winW = 16f, winH = 18f;

    pFill.setColor(0xff8ad2f8);
    c.drawRect(l + 14f, winY, l + 14f + winW, winY + winH, pFill);
    pStroke.setColor(0xff3d2817); pStroke.setStrokeWidth(2f);
    c.drawRect(l + 14f, winY, l + 14f + winW, winY + winH, pStroke);

    pFill.setColor(0xff8ad2f8);
    c.drawRect(r - 14f - winW, winY, r - 14f, winY + winH, pFill);
    c.drawRect(r - 14f - winW, winY, r - 14f, winY + winH, pStroke);

    if (b.style == 4 || b.style == 1) {
      pFill.setColor(0xff5c3b21);
      c.drawRect(l + 12f, winY + winH, l + 16f + winW, winY + winH + 4f, pFill);
      c.drawRect(r - 16f - winW, winY + winH, r - 12f, winY + winH + 4f, pFill);
      pFill.setColor(0xffe74c3c); c.drawCircle(l + 16f, winY + winH + 2f, 2f, pFill);
      pFill.setColor(0xfff1c40f); c.drawCircle(l + 23f, winY + winH + 2f, 2f, pFill);
      pFill.setColor(0xff9b59b6); c.drawCircle(r - 20f, winY + winH + 2f, 2f, pFill);
    }

    if (b.style == 5) {
      float awnY = roofBottom + 2f;
      for (float ax = l + 8f; ax < r - 8f; ax += 8f) {
        pFill.setColor((((int) ax / 8) % 2 == 0) ? 0xffc0392b : 0xffffffff);
        c.drawRect(ax, awnY, ax + 8f, awnY + 9f, pFill);
      }
    }

    float doorW = 32f;
    float doorL = l + (b.w - doorW) / 2f;
    float doorR = doorL + doorW;
    pFill.setColor(0xff221711);
    c.drawRect(doorL, btm - 22f, doorR, btm, pFill);
    pFill.setColor(0xff6e4a2d);
    c.drawRect(doorL - 2f, btm - 25f, doorR + 2f, btm - 21f, pFill);

    if (b.style == 0) {
      pFill.setColor(0xff8c603b);
      c.drawRect(doorL - 8f, btm - 3f, doorR + 8f, btm + 5f, pFill);
    }
  }

  private void drawDesertPueblo(Canvas c, float l, float t, float r, float btm, Building b) {
    pFill.setColor(0xffd2a679);
    c.drawRect(l, t + 4f, r, btm, pFill);

    pFill.setColor(0xffb8895b);
    c.drawRect(l - 3f, t, r + 3f, t + 10f, pFill);

    pFill.setColor(0xff543419);
    for (float vx = l + 14f; vx < r - 10f; vx += 16f) {
      c.drawCircle(vx, t + 16f, 3.5f, pFill);
    }

    float winY = t + 28f;
    pFill.setColor(0xff74b9ff);
    c.drawRect(l + 14f, winY, l + 30f, winY + 16f, pFill);
    c.drawRect(r - 30f, winY, r - 14f, winY + 16f, pFill);

    float doorW = 32f;
    float doorL = l + (b.w - doorW) / 2f;
    c.drawRect(doorL, btm - 22f, doorL + doorW, btm, pFill);
  }

  private void drawInterior(Canvas c, float l, float t, float r, float btm, Building b) {
    pFill.setColor(b.biome == BIOME_DESERT ? 0xffdeb887 : 0xffc99d6d);
    c.drawRect(l, t, r, btm, pFill);

    pStroke.setColor(0xffab8152);
    pStroke.setStrokeWidth(1.5f);
    for (float fx = l + 12f; fx < r - 4f; fx += 12f) {
      c.drawLine(fx, t + 4f, fx, btm - 4f, pStroke);
    }

    pFill.setColor(0xff42362f);
    c.drawRect(l, t, r, t + 5f, pFill);
    c.drawRect(l, t, l + 5f, btm, pFill);
    c.drawRect(r - 5f, t, r, btm, pFill);

    float doorW = 34f;
    float doorL = l + (b.w - doorW) / 2f;
    float doorR = doorL + doorW;
    c.drawRect(l, btm - 5f, doorL, btm, pFill);
    c.drawRect(doorR, btm - 5f, r, btm, pFill);

    float rugL = l + 26f, rugR = r - 26f;
    float rugT = t + 24f, rugB = btm - 22f;
    pFill.setColor(0xff36506c);
    c.drawRect(rugL, rugT, rugR, rugB, pFill);
    pFill.setColor(0xffb84435);
    c.drawRect(rugL + 4f, rugT + 4f, rugR - 4f, rugB - 4f, pFill);
    pFill.setColor(0xffdfa85b);
    c.drawRect(rugL + 10f, rugT + 8f, rugR - 10f, rugB - 8f, pFill);

    float bedL = r - 32f, bedR = r - 6f;
    float bedT = t + 6f,  bedB = t + 36f;
    pFill.setColor(0xff5c3b21);
    c.drawRect(bedL, bedT, bedR, bedB, pFill);
    pFill.setColor(0xff4a8cd4);
    c.drawRect(bedL + 2f, bedT + 8f, bedR - 2f, bedB - 2f, pFill);
    pFill.setColor(0xffffffff);
    c.drawRect(bedL + 3f, bedT + 3f, bedR - 3f, bedT + 8f, pFill);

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
      if (zx >= b.x - 3f && zx <= b.x + b.w + 3f && zy >= b.y - 3f && zy <= b.y + b.h + 3f) {
        return true;
      }
    }
    return false;
  }
}
