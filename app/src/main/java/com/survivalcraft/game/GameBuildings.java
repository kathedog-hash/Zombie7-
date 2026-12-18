package com.survivalcraft.game;

import android.graphics.Canvas;
import android.graphics.Paint;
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
    public int style;
    public String name;
    public float fuelReserve = 0f;
    public boolean discovered = false;

    public Building(float x, float y, float w, float h, int type, String name) {
      this(x, y, w, h, type, BIOME_GRASS, name);
    }

    public Building(float x, float y, float w, float h, int type, int biome, String name) {
      this.x = x; this.y = y; this.w = w; this.h = h;
      this.type = type; this.biome = biome; this.name = name;
      this.style = Math.abs((int) (x * 31 + y * 17 + type * 7)) % 7;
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

  public GameBuildings() {
    pFill.setStyle(Paint.Style.FILL);
    pStroke.setStyle(Paint.Style.STROKE);
  }

  public void updateAndRender(Canvas c, float cameraX, float cameraY, float playerX, float playerY) {
    for (Building b : buildings) {
      float l = b.x - cameraX, t = b.y - cameraY;
      float r = l + b.w, btm = t + b.h;

      if (r < -48 || l > c.getWidth() + 48 || btm + 36 < -48 || t > c.getHeight() + 48) continue;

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
