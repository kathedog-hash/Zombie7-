package com.survivalcraft.game;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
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
  public static final int TYPE_CHURCH = 11;
  public static final int TYPE_WAREHOUSE = 12;
  public static final int TYPE_MARKET = 13;

  public static final int BIOME_GRASS = 0;
  public static final int BIOME_DESERT = 1;
  public static final int BIOME_SNOW = 2;
  public static final int BIOME_CITY = 3;

  public static boolean isCabin(int type, int biome, String name) {
    if (type == TYPE_CABIN) return true;
    return name != null && name.toLowerCase(Locale.ROOT).contains("cabin");
  }

  public static float getDoorCenterX(Building b) {
    if (isCabin(b.type, b.biome, b.name)) return b.x + b.w * 0.56f;
    if (b.type == TYPE_GAS_STATION) return b.x + b.w * 0.21f;
    return b.x + b.w * 0.5f;
  }

  public static float getDoorWidth(Building b) {
    if (b.type == TYPE_GAS_STATION) return Math.min(34f, b.w * 0.22f);
    return 34f;
  }

  public static class Building {
    public float x, y, w, h;
    public int type;
    public int biome;
    public int style;
    public String name;
    public float fuelReserve = 0f;
    public boolean discovered = false;
    public boolean restored = false;
    public boolean playerBuilt = false;
    public int hp = 200;
    public int maxHp = 200;
    public float rentTimer = 0f;

    public Building(float x, float y, float w, float h, int type, String name) {
      this(x, y, w, h, type, BIOME_GRASS, name);
    }

    public Building(float x, float y, float w, float h, int type, int biome, String name) {
      this.type = type;
      this.biome = biome;
      this.name = name;
      this.style = Math.abs((int) (x * 31 + y * 17 + type * 7)) % 7;

      if (isCabin(type, biome, name)) {
        float targetW = Math.max(w * 1.5f, 220f);
        float targetH = Math.max(h * 1.5f, 185f);
        this.x = x - (targetW - w) * 0.5f;
        this.y = y - (targetH - h) * 0.5f;
        this.w = targetW;
        this.h = targetH;
      } else {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
      }

      if (type == TYPE_GAS_STATION) this.fuelReserve = 280f;
      if (type == TYPE_POLICE || type == TYPE_WAREHOUSE) {
        this.maxHp = 280;
        this.hp = 280;
      } else if (type == TYPE_CHURCH) {
        this.maxHp = 240;
        this.hp = 240;
      } else if (type == TYPE_APARTMENT || type == TYPE_CLINIC) {
        this.maxHp = 220;
        this.hp = 220;
      }
    }

    public boolean contains(float px, float py) {
      return px >= x && px <= x + w && py >= y && py <= y + h;
    }

    public float getPumpX() { return x + w * 0.66f; }
    public float getPumpY() { return y + h + 14f; }
  }

  public final ArrayList<Building> buildings = new ArrayList<>();

  private boolean worldIsNight = false;
  private boolean worldIsRaining = false;
  private float worldAnimTime = 0f;

  private final Paint pFill = new Paint();
  private final Paint pStroke = new Paint();
  private final Paint pText = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Path tmpPath = new Path();

  public GameBuildings() {
    pFill.setStyle(Paint.Style.FILL);
    pFill.setAntiAlias(true);
    pStroke.setStyle(Paint.Style.STROKE);
    pStroke.setAntiAlias(true);
    pText.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
    pText.setTextAlign(Paint.Align.CENTER);
  }

  public void setWorldMood(boolean isNight, boolean isRaining, float animTime) {
    this.worldIsNight = isNight;
    this.worldIsRaining = isRaining;
    this.worldAnimTime = animTime;
  }

  public boolean canPlaceBuilding(float x, float y, float w, float h, float minSpacing) {
    for (Building existing : buildings) {
      if (x + w + minSpacing > existing.x &&
          x - minSpacing < existing.x + existing.w &&
          y + h + minSpacing > existing.y &&
          y - minSpacing < existing.y + existing.h) {
        return false;
      }
    }
    return true;
  }

  public boolean tryAddBuilding(Building b, float minSpacing) {
    if (!canPlaceBuilding(b.x, b.y, b.w, b.h, minSpacing)) {
      return false;
    }
    buildings.add(b);
    return true;
  }

  public void updateAndRender(Canvas c, float cameraX, float cameraY, float playerX, float playerY) {
    for (Building b : buildings) {
      float l = b.x - cameraX, t = b.y - cameraY;
      float r = l + b.w, btm = t + b.h;

      if (r + 36 < -80 || l - 24 > c.getWidth() + 80 || btm + 44 < -80 || t - 36 > c.getHeight() + 80) continue;

      if (b.type == TYPE_GAS_STATION) {
        if (b.contains(playerX, playerY)) {
          drawGasStationInterior(c, l, t, r, btm, b);
        } else {
          drawGasStationExterior(c, l, t, r, btm, b);
        }
        drawGasPumpsAndCanopy(c, l, t, r, btm, b);
      } else if (b.biome == BIOME_CITY || isNewCityStyleType(b.type)) {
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

      // Small HP bar if a building has taken damage
      if (b.hp < b.maxHp) {
        float bw = Math.min(48f, b.w * 0.55f);
        float bx = (l + r) * 0.5f - bw * 0.5f;
        float by = t - 9f;
        float rat = Math.max(0f, Math.min(1f, b.hp / (float) Math.max(1, b.maxHp)));
        pFill.setColor(0xcc12161d);
        c.drawRect(bx - 1f, by - 1f, bx + bw + 1f, by + 3.5f, pFill);
        pFill.setColor(rat > 0.45f ? 0xffffc44d : 0xffff4d4d);
        c.drawRect(bx, by, bx + bw * rat, by + 2.5f, pFill);
      }
    }
  }

  // Call this AFTER GameView's dark night overlay for crisp glowing windows & beacons
  public void drawGlowOverlay(Canvas c, float cameraX, float cameraY) {
    if (!worldIsNight) return;
    for (Building b : buildings) {
      float l = b.x - cameraX, t = b.y - cameraY;
      float r = l + b.w, btm = t + b.h;
      if (r + 36 < -60 || l - 24 > c.getWidth() + 60 || btm + 40 < -60 || t - 36 > c.getHeight() + 60) continue;

      if (b.type == TYPE_POLICE) {
        float towerX = l + b.w * 0.37f;
        float tipY = t - b.h * 0.25f;
        boolean blinkOn = ((int) (worldAnimTime * 2.5f)) % 2 == 0;
        pFill.setColor(blinkOn ? 0x555eff82 : 0x55ff3b3b);
        c.drawCircle(towerX, tipY, 10f, pFill);
        pFill.setColor(blinkOn ? 0xff7eff98 : 0xffff4d4d);
        c.drawCircle(towerX, tipY, 2.2f, pFill);
      } else if (b.type == TYPE_GAS_STATION) {
        // Pole sign glow
        float signX = r + Math.max(11f, b.w * 0.09f);
        float signY = t + b.h * 0.22f;
        pFill.setColor(b.restored ? 0x38ffe880 : 0x1affc860);
        c.drawCircle(signX, signY, 18f, pFill);
        // OPEN sign glow
        float storeW = b.w * 0.42f;
        pFill.setColor(b.restored ? 0x44ff7733 : 0x28ff5522);
        c.drawCircle(l + storeW * 0.72f, t + b.h * 0.56f, 9f, pFill);
      }

      if (!b.restored) continue;
      // Subtle warm glow over restored city building windows
      if (b.type == TYPE_CLINIC || b.type == TYPE_PHARMACY || b.type == TYPE_APARTMENT || b.type == TYPE_FAMILY_HOUSE) {
        pFill.setColor(0x1effd066);
        c.drawRect(l + b.w * 0.08f, t + b.h * 0.36f, r - b.w * 0.08f, btm - b.h * 0.08f, pFill);
      } else if (b.type == TYPE_MARKET || b.type == TYPE_DINER) {
        pFill.setColor(0x22ffd875);
        c.drawRect(l + b.w * 0.06f, t + b.h * 0.68f, r - b.w * 0.06f, btm - 2f, pFill);
      } else if (b.type == TYPE_CHURCH) {
        pFill.setColor(0x24ffe08a);
        c.drawCircle(l + b.w * 0.5f, t + b.h * 0.48f, b.w * 0.14f, pFill);
      }
    }
  }

  private boolean isNewCityStyleType(int type) {
    return type == TYPE_POLICE || type == TYPE_CHURCH || type == TYPE_WAREHOUSE
        || type == TYPE_MARKET || type == TYPE_APARTMENT
        || type == TYPE_CLINIC || type == TYPE_PHARMACY;
  }

  // =========================================================================
  // DISPATCHER FOR ALL 7 CITY BUILDINGS (Clean/Restored OR Abandoned/Ruined)
  // =========================================================================
  private void drawCityExterior(Canvas c, float l, float t, float r, float btm, Building b) {
    // Contact shadow + subtle sidewalk base apron
    pFill.setColor(0x55000000);
    c.drawRect(l - 4f, btm - 2f, r + 5f, btm + 7f, pFill);
    pFill.setColor(b.restored ? 0xff8d939c : 0xff6e737a);
    c.drawRect(l - 4f, btm, r + 4f, btm + 8f, pFill);
    pStroke.setColor(0xff4a4f57);
    pStroke.setStrokeWidth(0.8f);
    for (float sx = l - 4f; sx < r + 4f; sx += 14f) {
      c.drawLine(sx, btm, sx, btm + 8f, pStroke);
    }

    if (b.type == TYPE_POLICE) {
      drawPoliceStation(c, l, t, r, btm, b);
    } else if (b.type == TYPE_CHURCH) {
      drawChurch(c, l, t, r, btm, b);
    } else if (b.type == TYPE_WAREHOUSE || b.type == TYPE_HARDWARE) {
      drawWarehouse(c, l, t, r, btm, b);
    } else if (b.type == TYPE_CLINIC || b.type == TYPE_PHARMACY) {
      drawHospitalClinic(c, l, t, r, btm, b);
    } else if (b.type == TYPE_MARKET || b.type == TYPE_DINER) {
      drawMarket(c, l, t, r, btm, b);
    } else {
      // TYPE_APARTMENT, TYPE_FAMILY_HOUSE (in city), fallback
      drawBrickApartment(c, l, t, r, btm, b);
    }

    if (b.biome == BIOME_SNOW) {
      pFill.setColor(0xeef0f6fc);
      c.drawRect(l - 3f, t - 2f, r + 3f, t + 4f, pFill);
    }
  }

  // =========================================================================
  // 1. POLICE STATION
  // =========================================================================
  private void drawPoliceStation(Canvas c, float l, float t, float r, float btm, Building b) {
    float w = b.w, h = b.h, midX = l + w * 0.5f;
    float roofBtm = t + h * 0.28f;
    boolean clean = b.restored;

    // Radio lattice tower & satellite dish on roof
    float twX = l + w * 0.37f;
    float twTop = t - h * 0.24f;
    pStroke.setColor(clean ? 0xff6b7280 : 0xff464a52);
    pStroke.setStrokeWidth(1.4f);
    c.drawLine(twX, t + 2f, twX, twTop, pStroke);
    for (float ry = twTop + 4f; ry < t; ry += 5f) {
      c.drawLine(twX - 3.5f, ry, twX + 3.5f, ry, pStroke);
    }
    // Red/green beacon tip
    boolean blinkOn = ((int) (worldAnimTime * 2.5f)) % 2 == 0;
    pFill.setColor(worldIsNight && blinkOn ? 0xff5eff82 : 0xffe03131);
    c.drawCircle(twX, twTop - 1f, 2f, pFill);
    // Satellite dish
    pFill.setColor(clean ? 0xffdfe6ee : 0xff959ea8);
    c.drawCircle(twX + 6f, twTop + 10f, 3.8f, pFill);
    // Flagpole & flag
    float fpX = r - w * 0.14f;
    pStroke.setColor(0xffcfd8e3);
    pStroke.setStrokeWidth(1.2f);
    c.drawLine(fpX, t + 2f, fpX, t - h * 0.14f, pStroke);
    pFill.setColor(0xffc93b3b);
    c.drawRect(fpX - 9f, t - h * 0.14f, fpX, t - h * 0.08f, pFill);
    pFill.setColor(0xffffffff);
    c.drawRect(fpX - 9f, t - h * 0.12f, fpX, t - h * 0.11f, pFill);
    c.drawRect(fpX - 9f, t - h * 0.095f, fpX, t - h * 0.088f, pFill);

    // Side concrete pillars
    pFill.setColor(clean ? 0xffa6aeb8 : 0xff70757d);
    c.drawRect(r - 1f, t - 2f, r + 4f, btm + 2f, pFill);

    // Main wall
    pFill.setColor(clean ? 0xff748499 : 0xff565e6b);
    c.drawRect(l, roofBtm, r, btm, pFill);
    pStroke.setColor(clean ? 0xff58677a : 0xff3b4048);
    pStroke.setStrokeWidth(1f);
    for (float sx = l + w * 0.25f; sx < r - 4f; sx += w * 0.25f) {
      c.drawLine(sx, roofBtm, sx, btm, pStroke);
    }

    // Flat roof + AC units + skylight
    pFill.setColor(clean ? 0xff5a6069 : 0xff42464d);
    c.drawRect(l - 3f, t - 2f, r + 3f, roofBtm, pFill);
    pFill.setColor(clean ? 0xff31363d : 0xff25282e);
    c.drawRect(l - 3f, roofBtm - 4f, r + 3f, roofBtm + 1f, pFill);
    drawAcUnit(c, l + w * 0.10f, t + h * 0.05f, w * 0.13f, h * 0.14f, clean);
    drawAcUnit(c, l + w * 0.26f, t + h * 0.05f, w * 0.13f, h * 0.14f, clean);
    // Skylight
    pFill.setColor(clean ? 0xff7ec8f2 : 0xff26313d);
    c.drawRect(r - w * 0.28f, t + h * 0.06f, r - w * 0.17f, t + h * 0.16f, pFill);
    pStroke.setColor(0xff23272e); pStroke.setStrokeWidth(1f);
    c.drawRect(r - w * 0.28f, t + h * 0.06f, r - w * 0.17f, t + h * 0.16f, pStroke);

    // Trim band under roof
    pFill.setColor(0xff264473);
    c.drawRect(l, roofBtm + 1f, r, roofBtm + 4f, pFill);

    // POLICE sign banner
    float signL = l + w * 0.24f, signR = r - w * 0.24f;
    float signT = roofBtm + h * 0.09f, signB = signT + h * 0.15f;
    pFill.setColor(clean ? 0xff2b4875 : 0xff203047);
    c.drawRect(signL, signT, signR, signB, pFill);
    pStroke.setColor(clean ? 0xffffffff : 0xff8d99a6);
    pStroke.setStrokeWidth(1f);
    c.drawRect(signL, signT, signR, signB, pStroke);
    pText.setColor(clean ? 0xffeef4fc : 0xffa6b0ba);
    pText.setTextSize(Math.max(6f, h * 0.105f));
    c.drawText(clean ? "POLICE" : "P L CE", midX, signB - h * 0.035f, pText);

    // Gold sheriff star above door
    drawStar(c, midX, signB + h * 0.09f, Math.max(4f, h * 0.075f), clean ? 0xfff5c438 : 0xff9c7c28);

    // Barred windows (2x2 on left, 2x2 on right)
    float winW = w * 0.14f, winH = h * 0.17f;
    float[] wx = {l + w * 0.06f, l + w * 0.22f, r - w * 0.36f, r - w * 0.20f};
    float[] wy = {roofBtm + h * 0.23f, roofBtm + h * 0.44f};
    for (float cy : wy) {
      for (float cx : wx) {
        int glass = (clean && worldIsNight) ? 0xffffd278 : (clean ? 0xff70b5e8 : 0xff1e242e);
        pFill.setColor(glass);
        c.drawRect(cx, cy, cx + winW, cy + winH, pFill);
        pStroke.setColor(0xff232830);
        pStroke.setStrokeWidth(1.1f);
        c.drawRect(cx, cy, cx + winW, cy + winH, pStroke);
        for (float bx = cx + winW * 0.25f; bx < cx + winW - 1f; bx += winW * 0.25f) {
          c.drawLine(bx, cy, bx, cy + winH, pStroke);
        }
        if (!clean && ((int) (cx + cy)) % 3 == 0) drawWoodBoard(c, cx - 1f, cy + winH * 0.4f, winW + 2f, 3f);
      }
    }

    // Blue glass double entrance doors + canopy + yellow bollards
    float dW = w * 0.26f, dH = h * 0.27f, dL = midX - dW * 0.5f, dT = btm - dH;
    pFill.setColor(clean && worldIsNight ? 0xffffcb6b : (clean ? 0xff6aa8de : 0xff1a2029));
    c.drawRect(dL, dT, dL + dW, btm, pFill);
    pStroke.setColor(0xff384352);
    pStroke.setStrokeWidth(1.6f);
    c.drawRect(dL, dT, dL + dW, btm, pStroke);
    c.drawLine(midX, dT, midX, btm, pStroke);
    pFill.setColor(0xff264473);
    c.drawRect(dL - 3f, dT - 3f, dL + dW + 3f, dT + 1f, pFill);
    // Bollards
    drawBollard(c, dL - w * 0.09f, btm - 6f);
    drawBollard(c, dL + dW + w * 0.09f, btm - 6f);

    if (!clean) {
      drawRedX(c, midX, dT + dH * 0.5f, 8f);
      drawVines(c, l + 4f, roofBtm + 4f, 12f, 20f);
    }
  }

  // =========================================================================
  // 2. CHURCH (Stone Brick, Spire + Gold Cross, Clock, Stained Glass)
  // =========================================================================
  private void drawChurch(Canvas c, float l, float t, float r, float btm, Building b) {
    float w = b.w, h = b.h, midX = l + w * 0.5f;
    boolean clean = b.restored;
    float roofTop = t + h * 0.22f;
    float wallTop = t + h * 0.44f;

    // Concrete side wall pillar
    pFill.setColor(clean ? 0xffa6aeb8 : 0xff70757d);
    c.drawRect(r - 1f, t + h * 0.02f, r + 4f, btm + 2f, pFill);

    // Side pitched slate roofs
    tmpPath.reset();
    tmpPath.moveTo(l - 2f, wallTop);
    tmpPath.lineTo(l + w * 0.16f, roofTop);
    tmpPath.lineTo(r - w * 0.16f, roofTop);
    tmpPath.lineTo(r + 2f, wallTop);
    tmpPath.close();
    pFill.setColor(clean ? 0xff464c57 : 0xff2e3238);
    c.drawPath(tmpPath, pFill);
    pStroke.setColor(0xff23262b);
    pStroke.setStrokeWidth(0.9f);
    for (float ry = roofTop + 4f; ry < wallTop; ry += 4f) {
      c.drawLine(l + 4f, ry, r - 4f, ry, pStroke);
    }

    // Small roof vents
    pFill.setColor(0xff2b2e33);
    c.drawRect(l + w * 0.12f, roofTop + 2f, l + w * 0.17f, wallTop - 4f, pFill);
    c.drawRect(r - w * 0.17f, roofTop + 2f, r - w * 0.12f, wallTop - 4f, pFill);

    // Stone brick main facade
    pFill.setColor(clean ? 0xffc7bca6 : 0xff8a8275);
    c.drawRect(l, wallTop, r, btm, pFill);
    // Central tower body rising higher
    float twL = midX - w * 0.21f, twR = midX + w * 0.21f;
    c.drawRect(twL, t + h * 0.14f, twR, btm, pFill);

    // Stone brick lines
    pStroke.setColor(clean ? 0xff9e937f : 0xff5e584e);
    pStroke.setStrokeWidth(0.9f);
    for (float sy = wallTop; sy < btm; sy += 5f) {
      c.drawLine(l, sy, r, sy, pStroke);
    }
    for (float sx = l + 8f; sx < r; sx += 10f) {
      c.drawLine(sx, wallTop, sx, btm, pStroke);
    }

    // Steep steeple spire + Gold Cross
    tmpPath.reset();
    tmpPath.moveTo(twL - 4f, t + h * 0.22f);
    tmpPath.lineTo(midX, t - h * 0.16f);
    tmpPath.lineTo(twR + 4f, t + h * 0.22f);
    tmpPath.close();
    pFill.setColor(clean ? 0xff495366 : 0xff303642);
    c.drawPath(tmpPath, pFill);
    pStroke.setColor(0xff232833);
    pStroke.setStrokeWidth(1.2f);
    c.drawPath(tmpPath, pStroke);

    // Gold Cross at peak
    float crY = t - h * 0.22f;
    pFill.setColor(clean ? 0xfff5c438 : 0xffa68529);
    c.drawRect(midX - 1.5f, crY - 6f, midX + 1.5f, crY + 6f, pFill);
    c.drawRect(midX - 4.5f, crY - 3f, midX + 4.5f, crY - 0.5f, pFill);

    // Dark louvered belfry window
    float bfW = w * 0.18f, bfH = h * 0.15f, bfT = t + h * 0.22f;
    pFill.setColor(0xff1e2229);
    c.drawRect(midX - bfW * 0.5f, bfT, midX + bfW * 0.5f, bfT + bfH, pFill);
    pStroke.setColor(0xff383e4a);
    pStroke.setStrokeWidth(0.9f);
    for (float ly = bfT + 3f; ly < bfT + bfH; ly += 3f) {
      c.drawLine(midX - bfW * 0.5f, ly, midX + bfW * 0.5f, ly, pStroke);
    }

    // Round white clock face
    float clkY = bfT + bfH + h * 0.09f;
    float clkR = Math.max(4.5f, h * 0.075f);
    pFill.setColor(clean ? 0xfff5f0e1 : 0xff9e988c);
    c.drawCircle(midX, clkY, clkR, pFill);
    pStroke.setColor(0xff26221e);
    pStroke.setStrokeWidth(1.1f);
    c.drawCircle(midX, clkY, clkR, pStroke);
    c.drawLine(midX, clkY, midX, clkY - clkR * 0.6f, pStroke);
    c.drawLine(midX, clkY, midX + clkR * 0.45f, clkY + clkR * 0.15f, pStroke);

    // Stained-glass arched windows (left & right)
    float sgW = w * 0.15f, sgH = h * 0.28f, sgY = wallTop + h * 0.16f;
    drawStainedGlass(c, l + w * 0.08f, sgY, sgW, sgH, clean);
    drawStainedGlass(c, r - w * 0.08f - sgW, sgY, sgW, sgH, clean);

    // Arched double wooden doors + steps
    float dW = w * 0.24f, dH = h * 0.28f, dL = midX - dW * 0.5f, dT = btm - dH;
    pFill.setColor(clean ? 0xff704a2b : 0xff47301d);
    c.drawRect(dL, dT + 5f, dL + dW, btm, pFill);
    c.drawArc(dL, dT, dL + dW, dT + 12f, 180f, 180f, true, pFill);
    pStroke.setColor(0xff301f12);
    pStroke.setStrokeWidth(1.3f);
    c.drawLine(midX, dT, midX, btm, pStroke);
    pFill.setColor(0xffe6c04d);
    c.drawCircle(midX - 3f, dT + dH * 0.62f, 1.4f, pFill);
    c.drawCircle(midX + 3f, dT + dH * 0.62f, 1.4f, pFill);
    pFill.setColor(0xff8c8882);
    c.drawRect(dL - 3f, btm - 1f, dL + dW + 3f, btm + 3f, pFill);

    // Green bushes beside door
    pFill.setColor(clean ? 0xff2d7330 : 0xff2f4a28);
    c.drawOval(l + w * 0.06f, btm - 10f, dL - 4f, btm + 1f, pFill);
    c.drawOval(dL + dW + 4f, btm - 10f, r - w * 0.06f, btm + 1f, pFill);

    if (!clean) {
      drawWoodBoard(c, dL - 2f, dT + dH * 0.4f, dW + 4f, 3.5f);
      drawWoodBoard(c, dL - 1f, dT + dH * 0.65f, dW + 2f, 3.5f);
      drawVines(c, l + 4f, wallTop + 6f, 12f, 24f);
    }
  }

  private void drawStainedGlass(Canvas c, float x, float y, float w, float h, boolean clean) {
    int[] panes = clean
        ? new int[]{0xff2b8cff, 0xffe03131, 0xfff5c438, 0xff40c057}
        : new int[]{0xff263a52, 0xff5e2828, 0xff6e5e2e, 0xff2b4730};
    float hw = w * 0.5f, ph = (h - 4f) / 3f;
    pFill.setColor(clean && worldIsNight ? 0xff52a8ff : panes[0]);
    c.drawRect(x, y + 3f, x + hw, y + 3f + ph, pFill);
    pFill.setColor(clean && worldIsNight ? 0xffff6666 : panes[1]);
    c.drawRect(x + hw, y + 3f, x + w, y + 3f + ph, pFill);
    pFill.setColor(clean && worldIsNight ? 0xff66ff88 : panes[3]);
    c.drawRect(x, y + 3f + ph, x + hw, y + 3f + ph * 2f, pFill);
    pFill.setColor(clean && worldIsNight ? 0xffffe066 : panes[2]);
    c.drawRect(x + hw, y + 3f + ph, x + w, y + 3f + ph * 2f, pFill);
    pFill.setColor(panes[2]);
    c.drawRect(x, y + 3f + ph * 2f, x + hw, y + h, pFill);
    pFill.setColor(panes[0]);
    c.drawRect(x + hw, y + 3f + ph * 2f, x + w, y + h, pFill);
    pStroke.setColor(0xff2b2723);
    pStroke.setStrokeWidth(1.2f);
    c.drawRect(x, y + 3f, x + w, y + h, pStroke);
    c.drawLine(x + hw, y + 3f, x + hw, y + h, pStroke);
  }

  // =========================================================================
  // 3. WAREHOUSE & OFFICE (Loading Bays 1 & 2, Forklift, Smokestack, Office)
  // =========================================================================
  private void drawWarehouse(Canvas c, float l, float t, float r, float btm, Building b) {
    float w = b.w, h = b.h;
    boolean clean = b.restored;
    float upperBtm = t + h * 0.36f;

    // Tall red-brick smokestack on upper right
    float smL = r - w * 0.16f, smR = r - w * 0.08f, smT = t - h * 0.24f;
    pFill.setColor(clean ? 0xff9c4b36 : 0xff63382c);
    c.drawRect(smL, smT, smR, t + h * 0.18f, pFill);
    pFill.setColor(0xffeef2f7);
    c.drawRect(smL, smT + 4f, smR, smT + 7f, pFill);
    pFill.setColor(0xffc93b3b);
    c.drawRect(smL, smT + 7f, smR, smT + 10f, pFill);
    pStroke.setColor(0xff3b211a);
    pStroke.setStrokeWidth(0.9f);
    for (float fy = smT + 4f; fy < t + h * 0.18f; fy += 4f) c.drawLine(smL, fy, smR, fy, pStroke);

    // Main corrugated steel warehouse wall
    pFill.setColor(clean ? 0xff9299a3 : 0xff616770);
    c.drawRect(l, t, r, btm, pFill);
    pStroke.setColor(clean ? 0xff757c87 : 0xff494e57);
    pStroke.setStrokeWidth(1f);
    for (float sx = l + 5f; sx < r; sx += 5f) c.drawLine(sx, upperBtm, sx, btm, pStroke);

    // Upper clerestory industrial windows
    pFill.setColor(clean ? 0xff79818c : 0xff4c525c);
    c.drawRect(l, t, r, upperBtm, pFill);
    int winCount = 4;
    float wGap = 3f, winW = (w - 10f - wGap * (winCount - 1)) / winCount;
    for (int i = 0; i < winCount; i++) {
      float wx = l + 5f + i * (winW + wGap);
      int gCol = (clean && worldIsNight) ? 0xffffcc66 : (clean ? 0xff75b4e8 : 0xff222830);
      pFill.setColor(gCol);
      c.drawRect(wx, t + h * 0.08f, wx + winW, t + h * 0.24f, pFill);
      pStroke.setColor(0xff353a42); pStroke.setStrokeWidth(1f);
      c.drawRect(wx, t + h * 0.08f, wx + winW, t + h * 0.24f, pStroke);
      c.drawLine(wx + winW * 0.5f, t + h * 0.08f, wx + winW * 0.5f, t + h * 0.24f, pStroke);
    }

    // Loading Bay 1 (closed roll-up shutter) & Bay 2 (half-open with crates)
    float bayW = w * 0.25f, bayH = h * 0.44f, bayT = btm - bayH - 4f;
    float bay1L = l + w * 0.05f, bay2L = bay1L + bayW + w * 0.05f;
    drawLoadingBay(c, bay1L, bayT, bayW, bayH, "1", false, clean);
    drawLoadingBay(c, bay2L, bayT, bayW, bayH, "2", true, clean);

    // Stacked cardboard crates + small blue/yellow forklift
    pFill.setColor(clean ? 0xffc79b5e : 0xff7d623b);
    c.drawRect(bay1L + bayW - 6f, btm - 15f, bay1L + bayW + 6f, btm - 4f, pFill);
    c.drawRect(bay2L + 2f, btm - 12f, bay2L + 11f, btm - 4f, pFill);
    // Forklift
    float flX = bay2L + bayW * 0.55f, flY = btm - 10f;
    pFill.setColor(0xff2b6cb8);
    c.drawRect(flX, flY, flX + 10f, flY + 7f, pFill);
    pFill.setColor(0xfff5c438);
    c.drawRect(flX + 10f, flY + 2f, flX + 15f, flY + 7f, pFill);

    // Right attached red-brick OFFICE wing
    float offL = r - w * 0.31f, offT = t + h * 0.46f;
    pFill.setColor(clean ? 0xff9e4f3b : 0xff66352a);
    c.drawRect(offL, offT, r, btm, pFill);
    pStroke.setColor(0xff47241c); pStroke.setStrokeWidth(0.9f);
    for (float fy = offT + 5f; fy < btm; fy += 5f) c.drawLine(offL, fy, r, fy, pStroke);

    // OFFICE sign
    pText.setColor(clean ? 0xffa8f59c : 0xff6e9966);
    pText.setTextSize(Math.max(5.2f, h * 0.085f));
    c.drawText("OFFICE", (offL + r) * 0.5f, offT + h * 0.14f, pText);

    // Two office windows + brown door
    int owCol = (clean && worldIsNight) ? 0xffffcb66 : (clean ? 0xff70b5e8 : 0xff1e242b);
    float ow = (r - offL) * 0.25f, oh = h * 0.14f;
    pFill.setColor(owCol);
    c.drawRect(offL + 3f, offT + h * 0.19f, offL + 3f + ow, offT + h * 0.19f + oh, pFill);
    c.drawRect(r - 3f - ow, offT + h * 0.19f, r - 3f, offT + h * 0.19f + oh, pFill);
    float dW = (r - offL) * 0.28f;
    float dL = (offL + r) * 0.5f - dW * 0.5f;
    pFill.setColor(0xff543822);
    c.drawRect(dL, btm - h * 0.24f, dL + dW, btm, pFill);
    pFill.setColor(0xfff5c438);
    c.drawCircle(dL + dW - 2.5f, btm - h * 0.12f, 1.1f, pFill);

    if (!clean) {
      drawVines(c, l + 2f, upperBtm + 2f, 10f, 18f);
      drawRedX(c, dL + dW * 0.5f, btm - h * 0.12f, 5f);
    }
  }

  private void drawLoadingBay(Canvas c, float x, float y, float w, float h, String num, boolean open, boolean clean) {
    // Yellow bay header plaque
    pFill.setColor(clean ? 0xfff5c438 : 0xff9e7e28);
    c.drawRect(x + w * 0.18f, y - 6f, x + w * 0.82f, y, pFill);
    pText.setColor(0xff1e2228);
    pText.setTextSize(5.5f);
    c.drawText(num, x + w * 0.5f, y - 1f, pText);

    // Bay interior / shutter
    pFill.setColor(open ? 0xff1c2026 : (clean ? 0xffcbd3de : 0xff78808a));
    c.drawRect(x, y, x + w, y + h, pFill);
    float shutterBtm = open ? (y + h * 0.42f) : (y + h);
    pFill.setColor(clean ? 0xffcfd6de : 0xff7f8791);
    c.drawRect(x, y, x + w, shutterBtm, pFill);
    pStroke.setColor(0xff545b66);
    pStroke.setStrokeWidth(0.9f);
    for (float sy = y + 3f; sy < shutterBtm; sy += 3.5f) c.drawLine(x, sy, x + w, sy, pStroke);
    c.drawRect(x, y, x + w, y + h, pStroke);
    // Yellow safety bollards
    drawBollard(c, x + 2f, y + h - 2f);
    drawBollard(c, x + w - 2f, y + h - 2f);
  }

  // =========================================================================
  // 4. HOSPITAL / CLINIC (3x5 Grid Windows, Red Cross Banner, Glass Doors)
  // =========================================================================
  private void drawHospitalClinic(Canvas c, float l, float t, float r, float btm, Building b) {
    float w = b.w, h = b.h, midX = l + w * 0.5f;
    float roofBtm = t + h * 0.25f;
    boolean clean = b.restored;

    // Flat roof + AC units + vents
    pFill.setColor(clean ? 0xff737a85 : 0xff4c5159);
    c.drawRect(l - 2f, t - 2f, r + 2f, roofBtm, pFill);
    pFill.setColor(clean ? 0xff4a5059 : 0xff2b2e33);
    c.drawRect(l - 2f, roofBtm - 3f, r + 2f, roofBtm + 1f, pFill);
    drawAcUnit(c, l + w * 0.09f, t + h * 0.04f, w * 0.12f, h * 0.13f, clean);
    drawAcUnit(c, l + w * 0.24f, t + h * 0.04f, w * 0.12f, h * 0.13f, clean);
    if (!clean) {
      // Dark roof hole
      pFill.setColor(0xff14171c);
      c.drawRect(r - w * 0.28f, t + 2f, r - w * 0.10f, roofBtm - 3f, pFill);
      pStroke.setColor(0xff4a331e); pStroke.setStrokeWidth(1.2f);
      c.drawLine(r - w * 0.28f, roofBtm - 3f, r - w * 0.10f, t + 2f, pStroke);
    }

    // Off-white concrete facade
    pFill.setColor(clean ? 0xffe6e2d8 : 0xffa39e93);
    c.drawRect(l, roofBtm, r, btm, pFill);
    pFill.setColor(clean ? 0xff9e988c : 0xff6e6a62);
    c.drawRect(l, btm - 4f, r, btm, pFill);

    // 3x5 Grid of windows
    int cols = 5, rows = 3;
    float gapX = w * 0.04f, gapY = h * 0.05f;
    float winW = (w - gapX * (cols + 1)) / cols;
    float winH = ((btm - roofBtm - 8f) - gapY * (rows + 1)) / rows;
    for (int row = 0; row < rows; row++) {
      for (int col = 0; col < cols; col++) {
        // Leave center slot on top row for Red Cross sign, bottom row for Door
        if (row == 0 && col == 2) continue;
        if (row == 2 && col == 2) continue;
        float wx = l + gapX + col * (winW + gapX);
        float wy = roofBtm + gapY + row * (winH + gapY);
        boolean lit = clean && worldIsNight && ((row + col + b.style) % 3 != 0);
        int gCol = lit ? 0xffffcc66 : (clean ? 0xff6bb0e8 : 0xff1c2129);
        pFill.setColor(gCol);
        c.drawRect(wx, wy, wx + winW, wy + winH, pFill);
        pStroke.setColor(0xff2c313a); pStroke.setStrokeWidth(1f);
        c.drawRect(wx, wy, wx + winW, wy + winH, pStroke);
        c.drawLine(wx + winW * 0.5f, wy, wx + winW * 0.5f, wy + winH, pStroke);
        c.drawLine(wx, wy + winH * 0.5f, wx + winW, wy + winH * 0.5f, pStroke);
        if (!clean && (row + col) % 2 == 0) {
          drawWoodBoard(c, wx - 1f, wy + winH * 0.35f, winW + 2f, 2.8f);
        }
      }
    }

    // White Medical Cross banner (top center)
    float sW = w * 0.22f, sH = h * 0.16f, sT = roofBtm + gapY;
    pFill.setColor(clean ? 0xffffffff : 0xffcfd4db);
    c.drawRect(midX - sW * 0.5f, sT, midX + sW * 0.5f, sT + sH, pFill);
    pFill.setColor(clean ? 0xffd63031 : 0xff8f2626);
    float cr = Math.min(sW, sH) * 0.36f;
    c.drawRect(midX - cr * 0.38f, sT + sH * 0.5f - cr, midX + cr * 0.38f, sT + sH * 0.5f + cr, pFill);
    c.drawRect(midX - cr, sT + sH * 0.5f - cr * 0.38f, midX + cr, sT + sH * 0.5f + cr * 0.38f, pFill);

    // Entrance blue overhang + double glass doors
    float dW = w * 0.24f, dH = h * 0.28f, dL = midX - dW * 0.5f, dT = btm - dH;
    pFill.setColor(clean && worldIsNight ? 0xffffd16e : (clean ? 0xff62a8e3 : 0xff161a21));
    c.drawRect(dL, dT, dL + dW, btm, pFill);
    pStroke.setColor(0xff2c3340); pStroke.setStrokeWidth(1.3f);
    c.drawRect(dL, dT, dL + dW, btm, pStroke);
    c.drawLine(midX, dT, midX, btm, pStroke);
    pFill.setColor(clean ? 0xff3b78b8 : 0xff2b4766);
    c.drawRect(dL - 3f, dT - 3.5f, dL + dW + 3f, dT + 1f, pFill);

    if (!clean) {
      drawRedX(c, midX, dT + dH * 0.52f, 8f);
      drawVines(c, l + 2f, roofBtm + 2f, 12f, 22f);
      drawVines(c, r - 12f, roofBtm + 2f, 10f, 18f);
    }
  }

  // =========================================================================
  // 5. BRICK APARTMENT (Water Tower, Orange Shutters, Flowers, Fire Escape)
  // =========================================================================
  private void drawBrickApartment(Canvas c, float l, float t, float r, float btm, Building b) {
    float w = b.w, h = b.h, midX = l + w * 0.5f;
    float roofBtm = t + h * 0.25f;
    boolean clean = b.restored;

    // Flat roof + AC units + wooden rooftop water tower
    pFill.setColor(clean ? 0xff6e7580 : 0xff494e57);
    c.drawRect(l - 2f, t - 2f, r + 2f, roofBtm, pFill);
    pFill.setColor(clean ? 0xff454b54 : 0xff292d33);
    c.drawRect(l - 2f, roofBtm - 3f, r + 2f, roofBtm + 1f, pFill);
    drawAcUnit(c, l + w * 0.10f, t + h * 0.04f, w * 0.13f, h * 0.13f, clean);

    // Rooftop wooden water tower
    float wtX = midX + w * 0.06f;
    pStroke.setColor(0xff422d1b); pStroke.setStrokeWidth(1.2f);
    c.drawLine(wtX - 4f, t + h * 0.16f, wtX - 4f, t - h * 0.02f, pStroke);
    c.drawLine(wtX + 4f, t + h * 0.16f, wtX + 4f, t - h * 0.02f, pStroke);
    pFill.setColor(clean ? 0xff7c512f : 0xff4f341f);
    c.drawRect(wtX - 6f, t - h * 0.12f, wtX + 6f, t - h * 0.01f, pFill);
    tmpPath.reset();
    tmpPath.moveTo(wtX - 7f, t - h * 0.12f);
    tmpPath.lineTo(wtX, t - h * 0.19f);
    tmpPath.lineTo(wtX + 7f, t - h * 0.12f);
    tmpPath.close();
    pFill.setColor(clean ? 0xff59381d : 0xff3b2615);
    c.drawPath(tmpPath, pFill);

    // Brick wall
    pFill.setColor(clean ? 0xff9c4d3b : 0xff6b382c);
    c.drawRect(l, roofBtm, r, btm, pFill);
    pStroke.setColor(clean ? 0xff6e3325 : 0xff47231b);
    pStroke.setStrokeWidth(0.9f);
    for (float fy = roofBtm + 5f; fy < btm; fy += 5f) c.drawLine(l, fy, r, fy, pStroke);

    // 3x4 Grid of windows with orange shutters
    int cols = 4, rows = 3;
    float gapX = w * 0.07f, gapY = h * 0.055f;
    float winW = (w - gapX * (cols + 1)) / cols;
    float winH = ((btm - roofBtm - 6f) - gapY * (rows + 1)) / rows;
    for (int row = 0; row < rows; row++) {
      for (int col = 0; col < cols; col++) {
        if (row == 2 && (col == 1 || col == 2)) continue; // front door space
        float wx = l + gapX + col * (winW + gapX);
        float wy = roofBtm + gapY + row * (winH + gapY);
        // Shutters
        pFill.setColor(clean ? 0xffd97c29 : 0xff70421b);
        c.drawRect(wx - 2f, wy, wx, wy + winH, pFill);
        c.drawRect(wx + winW, wy, wx + winW + 2f, wy + winH, pFill);
        boolean lit = worldIsNight && (clean ? ((row + col + b.style) % 4 != 0) : ((row + col) == 2));
        int gCol = lit ? (clean ? 0xffffcb66 : 0xffe88c38) : (clean ? 0xff6cb0e6 : 0xff1a1f26);
        pFill.setColor(gCol);
        c.drawRect(wx, wy, wx + winW, wy + winH, pFill);
        pStroke.setColor(0xff2c313a); pStroke.setStrokeWidth(0.9f);
        c.drawRect(wx, wy, wx + winW, wy + winH, pStroke);
        c.drawLine(wx + winW * 0.5f, wy, wx + winW * 0.5f, wy + winH, pStroke);
        if (!clean && (row + col) % 2 == 1) drawWoodBoard(c, wx - 1f, wy + winH * 0.45f, winW + 2f, 2.8f);
        // Ground-floor flower boxes
        if (clean && row == 2) {
          pFill.setColor(0xff54361d);
          c.drawRect(wx - 1f, wy + winH, wx + winW + 1f, wy + winH + 3f, pFill);
          pFill.setColor(0xff59ad31); c.drawCircle(wx + 2f, wy + winH + 1f, 1.8f, pFill);
          pFill.setColor(0xfff5c438); c.drawCircle(wx + winW * 0.5f, wy + winH + 0.5f, 1.6f, pFill);
          pFill.setColor(0xffe03131); c.drawCircle(wx + winW - 2f, wy + winH + 1f, 1.8f, pFill);
        }
      }
    }

    // Black iron fire escape on rightmost column
    float feL = r - gapX - winW - 2f, feR = r - gapX + 2f;
    pStroke.setColor(0xff1e2228); pStroke.setStrokeWidth(1.4f);
    float feY1 = roofBtm + gapY + winH, feY2 = feY1 + gapY + winH;
    c.drawLine(feL, feY1, feR, feY1, pStroke);
    c.drawLine(feL, feY2, feR, feY2, pStroke);
    c.drawLine(feL + 2f, feY1, feR - 2f, feY2, pStroke);
    c.drawLine(feR - 2f, feY1, feL + 2f, feY2, pStroke);

    // Double brown front doors
    float dW = w * 0.24f, dH = h * 0.27f, dL = midX - dW * 0.5f, dT = btm - dH;
    pFill.setColor(clean ? 0xff6b4426 : 0xff3d2817);
    c.drawRect(dL, dT, dL + dW, btm, pFill);
    pStroke.setColor(0xff29190e); pStroke.setStrokeWidth(1.2f);
    c.drawRect(dL, dT, dL + dW, btm, pStroke);
    c.drawLine(midX, dT, midX, btm, pStroke);
    pFill.setColor(0xfff5c438);
    c.drawCircle(midX + 3f, dT + dH * 0.55f, 1.2f, pFill);

    if (!clean) {
      drawRedX(c, midX, dT + dH * 0.52f, 8f);
      pText.setColor(0xccde3b3b);
      pText.setTextSize(5.5f);
      c.drawText("HELP", l + w * 0.24f, btm - 4f, pText);
      drawVines(c, r - 12f, roofBtm + 4f, 10f, 20f);
    }
  }

  // =========================================================================
  // 6. MARKET (Green MARKET Sign, Striped Awning, Stocked Display Window)
  // =========================================================================
  private void drawMarket(Canvas c, float l, float t, float r, float btm, Building b) {
    float w = b.w, h = b.h, midX = l + w * 0.5f;
    float roofBtm = t + h * 0.25f;
    boolean clean = b.restored;

    // Flat roof + 3 AC units
    pFill.setColor(clean ? 0xff737a85 : 0xff4c5159);
    c.drawRect(l - 2f, t - 2f, r + 2f, roofBtm, pFill);
    drawAcUnit(c, l + w * 0.10f, t + h * 0.04f, w * 0.11f, h * 0.13f, clean);
    drawAcUnit(c, l + w * 0.27f, t + h * 0.04f, w * 0.11f, h * 0.13f, clean);
    drawAcUnit(c, r - w * 0.21f, t + h * 0.04f, w * 0.11f, h * 0.13f, clean);

    // Cream stucco body
    pFill.setColor(clean ? 0xffe8e2d3 : 0xff9c9689);
    c.drawRect(l, roofBtm, r, btm, pFill);

    // Upper row of 5 blue windows
    int cols = 5;
    float gapX = w * 0.045f, winW = (w - gapX * (cols + 1)) / cols;
    float wy = roofBtm + h * 0.06f, winH = h * 0.15f;
    for (int col = 0; col < cols; col++) {
      float wx = l + gapX + col * (winW + gapX);
      int gCol = (clean && worldIsNight) ? 0xffffcb66 : (clean ? 0xff6bb0e8 : 0xff1e242b);
      pFill.setColor(gCol);
      c.drawRect(wx, wy, wx + winW, wy + winH, pFill);
      pStroke.setColor(0xff2b3038); pStroke.setStrokeWidth(0.9f);
      c.drawRect(wx, wy, wx + winW, wy + winH, pStroke);
      if (!clean && col == 0) drawWoodBoard(c, wx - 1f, wy + winH * 0.4f, winW + 2f, 2.8f);
    }

    // Dark green MARKET banner sign
    float sL = l + w * 0.10f, sR = r - w * 0.10f;
    float sT = wy + winH + h * 0.05f, sB = sT + h * 0.14f;
    pFill.setColor(clean ? 0xff284d3b : 0xff1e3328);
    c.drawRect(sL, sT, sR, sB, pFill);
    pText.setColor(clean ? 0xfff0f7f2 : 0xff94a399);
    pText.setTextSize(Math.max(5.8f, h * 0.095f));
    c.drawText(clean ? "MARKET" : "M RK T", midX, sB - h * 0.03f, pText);

    // Red & white striped awning
    float awnT = sB + 2f, awnB = awnT + h * 0.085f;
    int stripes = 11;
    float stW = (w - 6f) / stripes;
    for (int i = 0; i < stripes; i++) {
      if (!clean && (i == 4 || i == 8)) continue; // torn awning gaps
      pFill.setColor((i % 2 == 0) ? (clean ? 0xffc93b2b : 0xff6e2b24) : (clean ? 0xffffffff : 0xff8a867e));
      c.drawRect(l + 3f + i * stW, awnT, l + 3f + (i + 1) * stW, awnB, pFill);
    }

    // Storefront display window (colorful shelves) + right entrance door
    float shopT = awnB + 1f, shopB = btm - 2f;
    float doorW = w * 0.20f, doorL = r - doorW - 3f;
    pFill.setColor(clean ? (worldIsNight ? 0xffffdc85 : 0xffd2dce6) : 0xff181c21);
    c.drawRect(l + 4f, shopT, doorL - 2f, shopB, pFill);
    if (clean) {
      int[] boxCols = {0xff2b8cff, 0xffe03131, 0xfff5c438, 0xff40c057};
      float sw = (doorL - 6f - l - 4f) / 7f;
      for (int rIdx = 0; rIdx < 2; rIdx++) {
        for (int cIdx = 0; cIdx < 7; cIdx++) {
          pFill.setColor(boxCols[(rIdx * 3 + cIdx) % boxCols.length]);
          float bx = l + 6f + cIdx * sw;
          float by = shopT + 3f + rIdx * ((shopB - shopT) * 0.45f);
          c.drawRect(bx, by, bx + sw - 1.5f, by + 4.5f, pFill);
        }
      }
    } else {
      // Fallen boxes scattered in dark broken shop
      pFill.setColor(0xffc99f5e);
      c.drawRect(l + 10f, shopB - 5f, l + 15f, shopB - 1f, pFill);
      pFill.setColor(0xff4a8cd4);
      c.drawRect(l + 24f, shopB - 4f, l + 28f, shopB - 1f, pFill);
      pText.setColor(0xbbebede8);
      pText.setTextSize(4.8f);
      c.drawText("NO FOOD", l + w * 0.28f, wy + winH - 1f, pText);
    }

    // Blue glass entrance door
    pFill.setColor(clean && worldIsNight ? 0xffffd16e : (clean ? 0xff62a8e3 : 0xff161a21));
    c.drawRect(doorL, shopT, doorL + doorW, btm, pFill);
    pStroke.setColor(0xff2c3340); pStroke.setStrokeWidth(1.1f);
    c.drawRect(doorL, shopT, doorL + doorW, btm, pStroke);

    if (!clean) drawVines(c, l + 2f, roofBtm + 2f, 10f, 18f);
  }

  // =========================================================================
  // 7. GAS & GO + FUEL STOP (Store, OPEN, ICE, Canopy, 3 Pumps, GAS Sign)
  // =========================================================================
  private void drawGasStationExterior(Canvas c, float l, float t, float r, float btm, Building b) {
    float w = b.w, h = b.h;
    boolean clean = b.restored;

    // Concrete apron behind & below pumps
    pFill.setColor(clean ? 0xff8c939e : 0xff636870);
    c.drawRect(l - 2f, t + h * 0.34f, r + 4f, btm + 26f, pFill);

    // ---- LEFT HALF: GAS&GO CONVENIENCE STORE ----
    float stL = l, stR = l + w * 0.42f;
    float roofBtm = t + h * 0.30f;
    pFill.setColor(clean ? 0xff6e7580 : 0xff4c5159);
    c.drawRect(stL - 2f, t + h * 0.08f, stR + 2f, roofBtm, pFill);
    drawAcUnit(c, stL + (stR - stL) * 0.10f, t + h * 0.11f, (stR - stL) * 0.18f, h * 0.13f, clean);
    drawAcUnit(c, stL + (stR - stL) * 0.34f, t + h * 0.11f, (stR - stL) * 0.18f, h * 0.13f, clean);

    // Cream store front wall
    pFill.setColor(clean ? 0xffe6dfd1 : 0xff9e978b);
    c.drawRect(stL, roofBtm, stR, btm, pFill);

    // Red GAS&GO fascia banner
    pFill.setColor(clean ? 0xffc93b2b : 0xff702b24);
    c.drawRect(stL - 1f, roofBtm + 2f, stR + 1f, roofBtm + h * 0.15f, pFill);
    pText.setColor(clean ? 0xfff5f7fa : 0xff9e9fa3);
    pText.setTextSize(Math.max(5.2f, h * 0.085f));
    c.drawText(clean ? "GAS&GO" : "G S&G", (stL + stR) * 0.5f, roofBtm + h * 0.13f, pText);

    // Storefront windows + OPEN sign + ICE box + double doors
    float sfT = roofBtm + h * 0.20f, sfB = btm - 2f;
    float dW = (stR - stL) * 0.26f, dL = (stL + stR) * 0.5f - dW * 0.5f;
    int gCol = clean && worldIsNight ? 0xffffd16e : (clean ? 0xff7ec8f2 : 0xff181c21);
    pFill.setColor(gCol);
    c.drawRect(stL + 3f, sfT, dL - 2f, sfB, pFill);
    c.drawRect(dL + dW + 2f, sfT, stR - 3f, sfB, pFill);
    // Glowing OPEN sign
    pFill.setColor(0xff1e2228);
    c.drawRect(dL + dW + 3f, sfT + 1f, stR - 6f, sfT + h * 0.12f, pFill);
    pText.setColor(clean ? 0xffff6b35 : 0xffb84a2a);
    pText.setTextSize(Math.max(4.5f, h * 0.072f));
    c.drawText(clean ? "OPEN" : "OP N", (dL + dW + stR) * 0.5f - 1f, sfT + h * 0.105f, pText);
    // Double doors
    pFill.setColor(clean && worldIsNight ? 0xffffc860 : (clean ? 0xff5ca2de : 0xff14171c));
    c.drawRect(dL, sfT, dL + dW, btm, pFill);
    pStroke.setColor(0xff2b3038); pStroke.setStrokeWidth(1.1f);
    c.drawRect(dL, sfT, dL + dW, btm, pStroke);
    c.drawLine(dL + dW * 0.5f, sfT, dL + dW * 0.5f, btm, pStroke);
    // Blue ICE chest on far left
    pFill.setColor(clean ? 0xffeef2f7 : 0xff8c929c);
    c.drawRect(stL + 2f, btm - 12f, stL + 14f, btm + 2f, pFill);
    pFill.setColor(clean ? 0xff2b6cb8 : 0xff284566);
    c.drawRect(stL + 3f, btm - 10f, stL + 13f, btm - 4f, pFill);

    if (!clean) {
      drawWoodBoard(c, stL + 2f, sfT + 4f, dL - stL - 3f, 3f);
      drawWoodBoard(c, dL - 2f, sfT + 8f, dW + 4f, 3f);
      drawRedX(c, dL + dW * 0.5f, sfT + (btm - sfT) * 0.5f, 7f);
    }

    // ---- RIGHT HALF: FUEL STOP BUILDING + CANOPY ----
    float fsL = l + w * 0.44f, fsR = r;
    float backH = h * 0.34f;
    pFill.setColor(clean ? 0xffd6dbe0 : 0xff8b9199);
    c.drawRect(fsL, t, fsR, t + backH, pFill);
    pFill.setColor(clean ? 0xffc93b2b : 0xff702b24);
    c.drawRect(fsL, t + backH * 0.45f, fsR, t + backH * 0.58f, pFill);
    // Small clerestory windows
    float cwW = (fsR - fsL) * 0.10f;
    for (int i = 0; i < 4; i++) {
      float wx = fsL + (fsR - fsL) * (0.10f + i * 0.24f);
      pFill.setColor(clean ? 0xff6bb0e8 : 0xff1e242b);
      c.drawRect(wx, t + backH * 0.16f, wx + cwW, t + backH * 0.40f, pFill);
    }
    // Red FUEL STOP canopy overhang
    float canT = t + backH + 2f, canB = canT + h * 0.20f;
    pFill.setColor(clean ? 0xffc93b2b : 0xff6e2b24);
    c.drawRect(fsL - 1f, canT, fsR + 1f, canB, pFill);
    pFill.setColor(clean ? 0xffeef2f7 : 0xff8c8882);
    c.drawRect(fsL - 1f, canT + 2f, fsR + 1f, canT + 5f, pFill);
    pText.setColor(clean ? 0xffffffff : 0xff9e9ea3);
    pText.setTextSize(Math.max(5.2f, h * 0.082f));
    c.drawText(clean ? "FUEL STOP" : "FU L ST P", (fsL + fsR) * 0.5f, canB - 3f, pText);

    // Tall roadside GAS price pole sign (to right of canopy)
    float poleX = r + Math.max(10f, w * 0.09f);
    pStroke.setColor(0xff4c5159); pStroke.setStrokeWidth(2f);
    c.drawLine(poleX, t + h * 0.36f, poleX, btm + 12f, pStroke);
    float psW = 20f, psH = 22f, psL = poleX - psW * 0.5f, psT = t + h * 0.06f;
    pFill.setColor(0xff23272e);
    c.drawRect(psL - 1f, psT - 1f, psL + psW + 1f, psT + psH + 1f, pFill);
    pFill.setColor(clean ? 0xffc93b2b : 0xff6e2b24);
    c.drawRect(psL, psT, psL + psW, psT + 9f, pFill);
    pText.setColor(0xffffffff); pText.setTextSize(5f);
    c.drawText("GAS", poleX, psT + 6.5f, pText);
    pText.setColor(clean ? 0xfff5c438 : 0xffa68a38); pText.setTextSize(4.2f);
    c.drawText(clean ? "REG $2" : "RE $9", poleX, psT + 14.5f, pText);
    if (clean) c.drawText("DSL $3", poleX, psT + 20f, pText);
  }

  private void drawGasPumpsAndCanopy(Canvas c, float l, float t, float r, float btm, Building b) {
    float w = b.w;
    boolean clean = b.restored;
    float fsL = l + w * 0.44f, fsR = r;
    float canB = t + b.h * 0.56f;

    // 3 Pump islands with pillars & yellow/black hazard base
    for (int i = 0; i < 3; i++) {
      float px = fsL + (fsR - fsL) * (0.20f + i * 0.30f);
      // Canopy support pole
      pFill.setColor(clean ? 0xffdfe6ee : 0xff707680);
      c.drawRect(px - 1.5f, canB, px + 1.5f, btm + 2f, pFill);
      // Dual pump housing
      float pW = 14f, pH = 18f, pL = px - pW * 0.5f, pT = btm - 2f;
      pFill.setColor(clean ? 0xffcfd6de : 0xff7a808a);
      c.drawRect(pL, pT, pL + pW, pT + pH, pFill);
      pFill.setColor(clean ? 0xffc93b2b : 0xff6e2b24);
      c.drawRect(pL + 1f, pT + 1f, pL + 6f, pT + 13f, pFill);
      c.drawRect(pL + 8f, pT + 1f, pL + 13f, pT + 13f, pFill);
      pFill.setColor(b.fuelReserve > 1f ? 0xff5eff82 : 0xff6b7280);
      c.drawRect(pL + 2f, pT + 3f, pL + 5f, pT + 6f, pFill);
      c.drawRect(pL + 9f, pT + 3f, pL + 12f, pT + 6f, pFill);
      // Yellow/black hazard base stripe
      for (int s = 0; s < 4; s++) {
        pFill.setColor((s % 2 == 0) ? 0xfff5c438 : 0xff23272e);
        c.drawRect(pL + s * (pW / 4f), pT + pH, pL + (s + 1) * (pW / 4f), pT + pH + 3f, pFill);
      }
      // White lane arrow painted below pump
      pFill.setColor(clean ? 0xccdfe6ee : 0x669aa4b0);
      c.drawRect(px - 1f, pT + pH + 6f, px + 1f, pT + pH + 10f, pFill);
    }
  }

  // =========================================================================
  // SMALL ARCHITECTURAL HELPERS
  // =========================================================================
  private void drawAcUnit(Canvas c, float x, float y, float w, float h, boolean clean) {
    pFill.setColor(clean ? 0xffa6aeb8 : 0xff686e78);
    c.drawRect(x, y, x + w, y + h, pFill);
    pStroke.setColor(0xff383d45); pStroke.setStrokeWidth(0.9f);
    c.drawRect(x, y, x + w, y + h, pStroke);
    pFill.setColor(0xff23272e);
    c.drawCircle(x + w * 0.5f, y + h * 0.5f, Math.min(w, h) * 0.30f, pFill);
  }

  private void drawBollard(Canvas c, float cx, float btmY) {
    pFill.setColor(0xff383e47);
    c.drawRect(cx - 1.5f, btmY - 6f, cx + 1.5f, btmY, pFill);
    pFill.setColor(0xfff5c438);
    c.drawRect(cx - 1.5f, btmY - 6f, cx + 1.5f, btmY - 4f, pFill);
  }

  private void drawWoodBoard(Canvas c, float x, float y, float w, float h) {
    pFill.setColor(0xff78512f);
    c.drawRect(x, y, x + w, y + h, pFill);
    pStroke.setColor(0xff3d2614); pStroke.setStrokeWidth(0.7f);
    c.drawRect(x, y, x + w, y + h, pStroke);
  }

  private void drawRedX(Canvas c, float cx, float cy, float r) {
    pStroke.setColor(0xffc9302c);
    pStroke.setStrokeWidth(2.2f);
    c.drawLine(cx - r, cy - r, cx + r, cy + r, pStroke);
    c.drawLine(cx + r, cy - r, cx - r, cy + r, pStroke);
  }

  private void drawVines(Canvas c, float x, float y, float w, float h) {
    pFill.setColor(0xff2b6928);
    c.drawCircle(x + 2f, y + 2f, 3.2f, pFill);
    c.drawCircle(x + 5f, y + 7f, 2.8f, pFill);
    c.drawCircle(x + 3f, y + 13f, 2.6f, pFill);
    pFill.setColor(0xff499432);
    c.drawCircle(x + w * 0.5f, y + 4f, 2.5f, pFill);
    c.drawCircle(x + 6f, y + h * 0.55f, 2.2f, pFill);
  }

  private void drawStar(Canvas c, float cx, float cy, float rad, int color) {
    tmpPath.reset();
    for (int i = 0; i < 10; i++) {
      double ang = Math.toRadians(-90 + i * 36);
      float rr = (i % 2 == 0) ? rad : rad * 0.45f;
      float px = cx + (float) Math.cos(ang) * rr;
      float py = cy + (float) Math.sin(ang) * rr;
      if (i == 0) tmpPath.moveTo(px, py);
      else tmpPath.lineTo(px, py);
    }
    tmpPath.close();
    pFill.setColor(color);
    c.drawPath(tmpPath, pFill);
  }

  // =========================================================================
  // INTERIORS (City & Gas Station)
  // =========================================================================
  private void drawCityInterior(Canvas c, float l, float t, float r, float btm, Building b) {
    pFill.setColor(0xff4a5058);
    c.drawRect(l, t, r, btm, pFill);

    pStroke.setColor(0xff383d45);
    pStroke.setStrokeWidth(1f);
    for (float fx = l + 10f; fx < r - 4f; fx += 10f) c.drawLine(fx, t + 4f, fx, btm - 4f, pStroke);
    for (float fy = t + 10f; fy < btm - 4f; fy += 10f) c.drawLine(l + 4f, fy, r - 4f, fy, pStroke);

    pFill.setColor(0xff262a30);
    c.drawRect(l, t, r, t + 5f, pFill);
    c.drawRect(l, t, l + 5f, btm, pFill);
    c.drawRect(r - 5f, t, r, btm, pFill);
    float doorW = getDoorWidth(b), doorL = l + (b.w - doorW) / 2f, doorR = doorL + doorW;
    c.drawRect(l, btm - 5f, doorL, btm, pFill);
    c.drawRect(doorR, btm - 5f, r, btm, pFill);

    boolean isMed = (b.type == TYPE_CLINIC || b.type == TYPE_PHARMACY);
    boolean isArmory = (b.type == TYPE_HARDWARE || b.type == TYPE_POLICE || b.type == TYPE_WAREHOUSE);

    pFill.setColor(isMed ? 0xffcbd3de : (isArmory ? 0xff3b424d : 0xff6e573e));
    c.drawRect(r - 36f, t + 8f, r - 7f, t + 22f, pFill);

    if (isMed) {
      pFill.setColor(0xffdde3eb);
      c.drawRect(l + 8f, t + 8f, l + 34f, t + 18f, pFill);
      pFill.setColor(0xffd63031);
      c.drawRect(l + 18f, t + 10f, l + 24f, t + 16f, pFill);
    } else if (b.type == TYPE_CHURCH) {
      pFill.setColor(0xff6b4426);
      c.drawRect(l + 12f, t + 26f, l + 36f, t + 32f, pFill);
      c.drawRect(l + 12f, t + 38f, l + 36f, t + 44f, pFill);
      c.drawRect(r - 36f, t + 26f, r - 12f, t + 32f, pFill);
      c.drawRect(r - 36f, t + 38f, r - 12f, t + 44f, pFill);
    } else {
      pFill.setColor(0xff4c5e3a);
      c.drawRect(l + 8f, t + 8f, l + 22f, t + 18f, pFill);
      pFill.setColor(0xff6b5235);
      c.drawRect(l + 24f, t + 8f, l + 36f, t + 18f, pFill);
    }
  }

  private void drawGasStationInterior(Canvas c, float l, float t, float r, float btm, Building b) {
    pFill.setColor(0xffcfd4db);
    c.drawRect(l, t, r, btm, pFill);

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
    float doorW = getDoorWidth(b), doorL = getDoorCenterX(b) - b.x + l - doorW * 0.5f, doorR = doorL + doorW;
    c.drawRect(l, btm - 5f, doorL, btm, pFill);
    c.drawRect(doorR, btm - 5f, r, btm, pFill);

    pFill.setColor(0xff8c4332);
    c.drawRect(r - 34f, t + 8f, r - 7f, t + 22f, pFill);
    pFill.setColor(0xff525c6b);
    c.drawRect(l + 8f, t + 8f, l + 36f, t + 18f, pFill);
    pFill.setColor(0xff2e86de); c.drawRect(l + 10f, t + 10f, l + 16f, t + 15f, pFill);
    pFill.setColor(0xffe67e22); c.drawRect(l + 18f, t + 10f, l + 24f, t + 15f, pFill);
    pFill.setColor(0xff2ecc71); c.drawRect(l + 26f, t + 10f, l + 32f, t + 15f, pFill);
  }

  // =========================================================================
  // WOODS CABIN (Multi-Wing Wood Log & Timber Exterior + 4-Room Interior)
  // =========================================================================
  private void drawCabinExterior(Canvas c, float l, float t, float r, float btm, Building b) {
    float w = b.w;
    float h = b.h;

    float mainL = l + w * 0.25f;
    float mainR = r - w * 0.13f;
    float mw = mainR - mainL;
    float gableMidX = l + w * 0.56f;

    float leftWallTop = t + h * 0.36f;
    float leftRoofTop = t + h * 0.10f;
    float leftBtm = btm - 2f;

    float groundTop = btm - h * 0.27f;
    float upperTop = t + h * 0.34f;
    float ridgeTopY = t - h * 0.14f;
    float gableApexY = upperTop - h * 0.22f;

    pFill.setColor(0x55000000);
    c.drawRect(l - 6f, leftBtm - 4f, mainL + 6f, leftBtm + 8f, pFill);
    c.drawRect(mainL - 6f, btm - 4f, mainR + 8f, btm + 9f, pFill);
    c.drawRect(mainR - 2f, btm - 16f, r + 6f, btm - 4f, pFill);

    float doorW = 30f;
    float doorH = 26f;
    float doorL = gableMidX - doorW * 0.5f;
    pFill.setColor(0x88c9b382);
    c.drawRect(doorL - 6f, btm, doorL + doorW + 6f, btm + 10f, pFill);

    pFill.setColor(0xff8c603b);
    c.drawRect(l - 6f, leftWallTop + 16f, l + 2f, leftBtm - 6f, pFill);
    pStroke.setColor(0xff4a2c16);
    pStroke.setStrokeWidth(1.5f);
    c.drawRect(l - 6f, leftWallTop + 16f, l + 2f, leftBtm - 6f, pStroke);

    drawCabinWoodWalls(c, l, leftWallTop, mainL + 4f, leftBtm);
    drawCabinWindow(c, l + 10f, leftWallTop + 12f, 14f, 16f);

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

    drawWoodenBarrel(c, mainL - 10f, leftBtm - 22f, 14f, 18f);

    float awnTop = upperTop + 4f;
    float awnBtm = btm - 10f;

    pFill.setColor(0xff543318);
    c.drawRect(r - 4f, groundTop - 4f, r, awnBtm, pFill);

    drawHayBale(c, mainR + 2f, awnBtm - 22f, r - mainR - 5f, 12f);
    drawHayBale(c, mainR + 3f, awnBtm - 12f, r - mainR - 5f, 12f);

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

    drawCabinWoodWalls(c, mainL, groundTop, mainR, btm);

    float gWinX = mainL + 10f;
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
    pFill.setColor(0xff4a2d16);
    c.drawRect(doorL - 2f, doorTop - 4f, doorL + doorW + 2f, doorTop, pFill);
    pStroke.setColor(0xff221e1b);
    pStroke.setStrokeWidth(1.8f);
    c.drawCircle(doorL + doorW - 6f, doorTop + doorH * 0.55f, 3f, pStroke);

    tmpPath.reset();
    tmpPath.moveTo(mainL, groundTop);
    tmpPath.lineTo(mainL, upperTop);
    tmpPath.lineTo(gableMidX, gableApexY + 6f);
    tmpPath.lineTo(mainR, upperTop);
    tmpPath.lineTo(mainR, groundTop);
    tmpPath.close();
    pFill.setColor(0xffd9b47c);
    c.drawPath(tmpPath, pFill);

    pFill.setColor(0x28543318);
    c.drawRect(mainL, upperTop, mainR, upperTop + 6f, pFill);

    pFill.setColor(0xff543318);
    c.drawRect(mainL - 2f, groundTop - 5f, mainR + 2f, groundTop + 1f, pFill);
    c.drawRect(mainL, upperTop - 3f, mainR, upperTop + 3f, pFill);
    c.drawRect(mainL, upperTop, mainL + 5f, groundTop, pFill);
    c.drawRect(mainR - 5f, upperTop, mainR, groundTop, pFill);
    c.drawRect(gableMidX - 2.5f, gableApexY + 6f, gableMidX + 2.5f, groundTop, pFill);

    float uWinY = upperTop + 10f;
    drawCabinWindow(c, mainL + mw * 0.14f, uWinY, 17f, 17f);
    drawCabinWindow(c, mainR - mw * 0.14f - 17f, uWinY, 17f, 17f);

    pFill.setColor(0xff704826);
    c.drawRect(gableMidX - 13f, upperTop - 1f, gableMidX + 13f, upperTop + 8f, pFill);
    pStroke.setColor(0xff3e2511);
    pStroke.setStrokeWidth(1.5f);
    c.drawRect(gableMidX - 13f, upperTop - 1f, gableMidX + 13f, upperTop + 8f, pStroke);
    for (float rx = gableMidX - 9f; rx <= gableMidX + 9f; rx += 4.5f) {
      c.drawLine(rx, upperTop - 1f, rx, upperTop + 8f, pStroke);
    }

    tmpPath.reset();
    tmpPath.moveTo(gableMidX, ridgeTopY);
    tmpPath.lineTo(mainL - 8f, ridgeTopY + 18f);
    tmpPath.lineTo(mainL - 8f, upperTop + 7f);
    tmpPath.lineTo(gableMidX, gableApexY);
    tmpPath.close();
    pFill.setColor(0xff6b615c);
    c.drawPath(tmpPath, pFill);

    tmpPath.reset();
    tmpPath.moveTo(gableMidX, ridgeTopY);
    tmpPath.lineTo(mainR + 8f, ridgeTopY + 18f);
    tmpPath.lineTo(mainR + 8f, upperTop + 7f);
    tmpPath.lineTo(gableMidX, gableApexY);
    tmpPath.close();
    pFill.setColor(0xff5e5550);
    c.drawPath(tmpPath, pFill);

    drawGableSlateShingles(c, mainL - 6f, gableMidX, ridgeTopY, gableApexY, upperTop + 5f, true);
    drawGableSlateShingles(c, gableMidX, mainR + 6f, ridgeTopY, gableApexY, upperTop + 5f, false);

    pStroke.setColor(0xff3b322e);
    pStroke.setStrokeWidth(3f);
    c.drawLine(gableMidX, ridgeTopY, gableMidX, gableApexY, pStroke);

    pStroke.setColor(0xff4a2d16);
    pStroke.setStrokeWidth(4f);
    c.drawLine(mainL - 8f, upperTop + 7f, gableMidX, gableApexY, pStroke);
    c.drawLine(gableMidX, gableApexY, mainR + 8f, upperTop + 7f, pStroke);

    float chimL = gableMidX - mw * 0.28f;
    float chimR = chimL + 16f;
    float chimT = ridgeTopY - 6f;
    float chimB = ridgeTopY + 24f;
    drawChimneyStone(c, chimL, chimT, chimR, chimB);
    pFill.setColor(0xff4d4744);
    c.drawRect(chimL - 2f, chimT - 4f, chimR + 2f, chimT + 2f, pFill);
    pStroke.setColor(0xff2d2826);
    pStroke.setStrokeWidth(1.5f);
    c.drawRect(chimL - 2f, chimT - 4f, chimR + 2f, chimT + 2f, pStroke);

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

  private void drawCabinWoodWalls(Canvas c, float l, float t, float r, float btm) {
    pFill.setColor(0xff9c693b);
    c.drawRect(l, t, r, btm, pFill);

    float logH = 7f;
    int row = 0;
    for (float ly = t; ly < btm - 1f; ly += logH) {
      float bh = Math.min(logH, btm - ly);
      pFill.setColor((row % 2 == 0) ? 0xffa67242 : 0xff8f5e33);
      c.drawRect(l, ly, r, ly + bh, pFill);
      pFill.setColor(0x22ffe4b5);
      c.drawRect(l, ly, r, ly + 1.5f, pFill);
      pStroke.setColor(0xff59371b);
      pStroke.setStrokeWidth(1.3f);
      c.drawLine(l, ly + bh, r, ly + bh, pStroke);
      row++;
    }

    pFill.setColor(0xff5c3a1e);
    c.drawRect(l, t, l + 4.5f, btm, pFill);
    c.drawRect(r - 4.5f, t, r, btm, pFill);
    pFill.setColor(0x33181a1c);
    c.drawRect(l, btm - 5f, r, btm, pFill);
    pStroke.setColor(0xff3e2511);
    pStroke.setStrokeWidth(1.4f);
    c.drawRect(l, t, r, btm, pStroke);
  }

  private void drawChimneyStone(Canvas c, float l, float t, float r, float btm) {
    pFill.setColor(0xff7e8287);
    c.drawRect(l, t, r, btm, pFill);
    float rowH = 7f;
    int row = 0;
    for (float sy = t + 1f; sy < btm - 2f; sy += rowH) {
      float offset = (row % 2 == 0) ? 0f : 5f;
      int col = 0;
      for (float sx = l + offset; sx < r - 3f; sx += 9f) {
        float bw = Math.min(8f, r - sx - 1f);
        float bh = Math.min(rowH - 1.5f, btm - sy - 1f);
        if (bw > 2f && bh > 2f) {
          int shade = (row * 3 + col) % 3;
          pFill.setColor(shade == 0 ? 0xff8d9196 : (shade == 1 ? 0xff6f7378 : 0xff7b7f85));
          c.drawRect(sx + 0.5f, sy, sx + bw, sy + bh, pFill);
        }
        col++;
      }
      row++;
    }
    pStroke.setColor(0xff4a4d52);
    pStroke.setStrokeWidth(1.4f);
    c.drawRect(l, t, r, btm, pStroke);
  }

  private void drawSlateShinglesRect(Canvas c, float l, float t, float r, float btm) {
    float rowH = 7f;
    int row = 0;
    for (float sy = t + 2f; sy < btm - 3f; sy += rowH) {
      float off = (row % 2 == 0) ? 0f : 5f;
      int col = 0;
      for (float sx = l + off; sx < r - 4f; sx += 10f) {
        pFill.setColor(((row + col) % 2 == 0) ? 0xff7a706b : 0xff5a514d);
        c.drawRect(sx, sy, Math.min(r - 1f, sx + 8f), Math.min(btm - 1f, sy + 5.5f), pFill);
        col++;
      }
      row++;
    }
  }

  private void drawGableSlateShingles(Canvas c, float x0, float x1, float ridgeTopY,
      float gableApexY, float eaveBtmY, boolean isLeft) {
    float rowH = 8f, stepX = 10f, spanX = x1 - x0;
    int rows = Math.max(4, (int) ((eaveBtmY - ridgeTopY) / rowH));
    int maxCols = Math.max(1, (int) (spanX / stepX));

    for (int r = 0; r < rows; r++) {
      float f = (float) r / rows;
      float sy = ridgeTopY + 14f + (eaveBtmY - (ridgeTopY + 14f)) * f;
      float off = (r % 2 == 0) ? 0f : 5f;
      for (int cIdx = 0; cIdx < maxCols; cIdx++) {
        float sx = x0 + 2f + off + cIdx * stepX;
        if (sx >= x1 - 7f) break;
        float slopeFactor = isLeft ? ((sx - x0) / spanX) : ((x1 - sx) / spanX);
        float maxTop = ridgeTopY + (1f - slopeFactor) * 18f;
        float maxBtm = eaveBtmY - slopeFactor * (eaveBtmY - gableApexY);
        if (sy >= maxTop && sy + 6f <= maxBtm) {
          int tone = (r * 7 + cIdx * 3) % 3;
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
    pFill.setColor(worldIsNight ? 0xffffcb66 : 0xff5b7080);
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
    float splitX = l + w * 0.45f;
    float splitY = t + h * 0.49f;

    pFill.setColor(0xffb5895a);
    c.drawRect(l, t, splitX, btm, pFill);
    pFill.setColor(0xffcca06e);
    c.drawRect(splitX, t, r, btm, pFill);

    pStroke.setColor(0xff946b42);
    pStroke.setStrokeWidth(1.3f);
    for (float fx = l + 12f; fx < r - 4f; fx += 12f) c.drawLine(fx, t + 5f, fx, btm - 5f, pStroke);
    for (float fy = t + 16f; fy < btm - 6f; fy += 24f) c.drawLine(l + 5f, fy, r - 5f, fy, pStroke);

    pFill.setColor(0xff7d828a);
    c.drawRect(l + 6f, t + 6f, l + 46f, t + 36f, pFill);
    pStroke.setColor(0xff585c63);
    pStroke.setStrokeWidth(1.2f);
    c.drawRect(l + 6f, t + 6f, l + 46f, t + 36f, pStroke);

    pFill.setColor(0xff42362f);
    c.drawRect(l, t, r, t + 6f, pFill);
    c.drawRect(l, t, l + 6f, btm, pFill);
    c.drawRect(r - 6f, t, r, btm, pFill);

    float doorW = getDoorWidth(b);
    float doorL = l + w * 0.56f - doorW * 0.5f;
    float doorR = doorL + doorW;
    c.drawRect(l, btm - 6f, doorL, btm, pFill);
    c.drawRect(doorR, btm - 6f, r, btm, pFill);

    pFill.setColor(0xff80b3cc);
    c.drawRect(l + 18f, t + 1f, l + 34f, t + 5f, pFill);
    c.drawRect(splitX + 20f, t + 1f, splitX + 38f, t + 5f, pFill);
    c.drawRect(l + 16f, btm - 5f, l + 34f, btm - 1f, pFill);

    pFill.setColor(0xff543d2b);
    float hDoorW = 30f;
    float leftHallX = l + (splitX - l) * 0.5f - hDoorW * 0.5f;
    float rightHallX = splitX + (r - splitX) * 0.5f - hDoorW * 0.5f;

    c.drawRect(l + 6f, splitY - 2.5f, leftHallX, splitY + 2.5f, pFill);
    c.drawRect(leftHallX + hDoorW, splitY - 2.5f, rightHallX, splitY + 2.5f, pFill);
    c.drawRect(rightHallX + hDoorW, splitY - 2.5f, r - 6f, splitY + 2.5f, pFill);

    float vDoorH = 30f;
    float topDoorY = t + (splitY - t) * 0.5f - vDoorH * 0.5f;
    float btmDoorY = splitY + (btm - splitY) * 0.5f - vDoorH * 0.5f;
    c.drawRect(splitX - 2.5f, t + 6f, splitX + 2.5f, topDoorY, pFill);
    c.drawRect(splitX - 2.5f, topDoorY + vDoorH, splitX + 2.5f, btmDoorY, pFill);
    c.drawRect(splitX - 2.5f, btmDoorY + vDoorH, splitX + 2.5f, btm - 6f, pFill);

    pFill.setColor(0xff4a4e54);
    c.drawRect(l + 10f, t + 8f, l + 38f, t + 24f, pFill);
    pFill.setColor(0xffe67e22);
    c.drawCircle(l + 24f, t + 18f, 4.5f, pFill);
    pFill.setColor(0xfff1c40f);
    c.drawCircle(l + 24f, t + 18f, 2.2f, pFill);

    float ktL = l + 50f, ktT = t + 22f, ktR = splitX - 12f, ktB = t + 48f;
    pFill.setColor(0xff784f2b);
    c.drawRect(ktL, ktT, ktR, ktB, pFill);
    pFill.setColor(0xff9c6b3b);
    c.drawRect(ktL - 4f, ktT + 4f, ktL - 1f, ktB - 4f, pFill);
    c.drawRect(ktR + 1f, ktT + 4f, ktR + 4f, ktB - 4f, pFill);
    pFill.setColor(0xfff0e6d2);
    c.drawCircle(ktL + 10f, ktT + 12f, 3.5f, pFill);
    pFill.setColor(0xffd49b4b);
    c.drawRect(ktR - 14f, ktT + 8f, ktR - 5f, ktT + 16f, pFill);

    drawWoodenBarrel(c, l + 10f, splitY - 26f, 15f, 17f);

    pFill.setColor(0xff8c3b32);
    c.drawRect(splitX + 18f, t + 42f, r - 22f, splitY - 12f, pFill);
    pFill.setColor(0xffd9a75b);
    c.drawRect(splitX + 23f, t + 46f, r - 27f, splitY - 16f, pFill);

    float bedL = r - 44f, bedT = t + 8f, bedR = r - 9f, bedB = t + 42f;
    pFill.setColor(0xff5c3b21);
    c.drawRect(bedL, bedT, bedR, bedB, pFill);
    pFill.setColor(0xff3b6e8c);
    c.drawRect(bedL + 2f, bedT + 10f, bedR - 2f, bedB - 2f, pFill);
    pFill.setColor(0xffffffff);
    c.drawRect(bedL + 3f, bedT + 3f, bedL + 15f, bedT + 9f, pFill);
    c.drawRect(bedL + 19f, bedT + 3f, bedR - 3f, bedT + 9f, pFill);

    pFill.setColor(0xff6e472a);
    c.drawRect(bedL - 16f, t + 9f, bedL - 3f, t + 22f, pFill);
    pFill.setColor(0xfff1c40f);
    c.drawCircle(bedL - 9.5f, t + 15.5f, 3f, pFill);

    pFill.setColor(0xff5c3b21);
    c.drawRect(splitX + 10f, t + 8f, splitX + 34f, t + 22f, pFill);

    pFill.setColor(0xff6e472a);
    c.drawRect(l + 8f, splitY + 12f, l + 24f, btm - 28f, pFill);
    pFill.setColor(0xff95a5a6);
    c.drawRect(l + 12f, splitY + 20f, l + 18f, splitY + 29f, pFill);

    pFill.setColor(0xff8c6239);
    c.drawRect(l + 32f, btm - 28f, l + 50f, btm - 10f, pFill);
    pStroke.setColor(0xff4a2c16);
    pStroke.setStrokeWidth(1.4f);
    c.drawRect(l + 32f, btm - 28f, l + 50f, btm - 10f, pStroke);
    c.drawLine(l + 32f, btm - 28f, l + 50f, btm - 10f, pStroke);

    drawWoodenBarrel(c, splitX - 24f, splitY + 10f, 15f, 18f);

    float rugL = splitX + 32f, rugR = r - 24f;
    float rugT = splitY + 18f, rugB = btm - 20f;
    pFill.setColor(0xff36506c);
    c.drawRect(rugL, rugT, rugR, rugB, pFill);
    pFill.setColor(0xffb84435);
    c.drawRect(rugL + 4f, rugT + 4f, rugR - 4f, rugB - 4f, pFill);
    pFill.setColor(0xffdfa85b);
    c.drawRect(rugL + 9f, rugT + 8f, rugR - 9f, rugB - 8f, pFill);

    float shelfL = r - 18f, shelfR = r - 7f, shelfT = splitY + 12f, shelfB = btm - 20f;
    pFill.setColor(0xff6e472a);
    c.drawRect(shelfL, shelfT, shelfR, shelfB, pFill);
    pFill.setColor(0xffc0392b); c.drawRect(shelfL + 2f, shelfT + 4f, shelfR - 2f, shelfT + 10f, pFill);
    pFill.setColor(0xff27ae60); c.drawRect(shelfL + 2f, shelfT + 13f, shelfR - 2f, shelfT + 19f, pFill);
    pFill.setColor(0xfff39c12); c.drawRect(shelfL + 2f, shelfT + 22f, shelfR - 2f, shelfT + 28f, pFill);
  }

  // =========================================================================
  // RURAL / SUBURBAN HOUSES & DESERT PUEBLO (Unchanged!)
  // =========================================================================
  private void drawExterior(Canvas c, float l, float t, float r, float btm, Building b) {
    pFill.setColor(0x55000000);
    c.drawRect(l - 6f, btm - 4f, r + 8f, btm + 8f, pFill);
    float roofBottom = t + b.h * 0.44f;

    if (b.biome == BIOME_DESERT) {
      drawDesertPueblo(c, l, t, r, btm, b);
      return;
    }

    int sidingColor = 0xffd4a773, sidingLine = 0xffa47949;
    int roofColor = 0xffb53a29, roofDark = 0xff832417, roofTrim = 0xfffaeed9;
    switch (b.style) {
      case 0: roofColor = 0xff296ca3; roofDark = 0xff1b4a72; sidingColor = 0xffe6ebf0; sidingLine = 0xffb0bac4; break;
      case 1: roofColor = 0xff2e7d4a; roofDark = 0xff1c5330; sidingColor = 0xffbfa482; sidingLine = 0xff8c755c; break;
      case 2: roofColor = 0xffb53a29; roofDark = 0xff832417; sidingColor = 0xfff0eee6; sidingLine = 0xff4a2c16; break;
      case 3: roofColor = 0xffc98327; roofDark = 0xff935b13; sidingColor = 0xffcca878; sidingLine = 0xff9e7a4b; break;
      case 4: roofColor = 0xff7d488e; roofDark = 0xff583165; sidingColor = 0xffded6cb; sidingLine = 0xffaa9f91; break;
      case 5: roofColor = 0xff4a5361; roofDark = 0xff333a45; sidingColor = 0xff9c4e3b; sidingLine = 0xff6b2d1f; break;
      default: roofColor = 0xffa34127; roofDark = 0xff752c17; sidingColor = 0xffc79663; sidingLine = 0xff916436; break;
    }

    pFill.setColor(sidingColor);
    c.drawRect(l, roofBottom - 2f, r, btm, pFill);

    if (b.style == 2) {
      pStroke.setColor(0xff4a2c16); pStroke.setStrokeWidth(3f);
      c.drawRect(l, roofBottom, r, btm, pStroke);
      c.drawLine(l + b.w * 0.28f, roofBottom, l + b.w * 0.28f, btm, pStroke);
      c.drawLine(r - b.w * 0.28f, roofBottom, r - b.w * 0.28f, btm, pStroke);
      c.drawLine(l, roofBottom, l + b.w * 0.28f, btm, pStroke);
      c.drawLine(r - b.w * 0.28f, roofBottom, r, btm, pStroke);
    } else {
      pStroke.setColor(sidingLine); pStroke.setStrokeWidth(2f);
      for (float ly = roofBottom + 6f; ly < btm; ly += 8f) c.drawLine(l, ly, r, ly, pStroke);
    }

    if (b.style == 0 || b.style == 4 || b.biome == BIOME_SNOW) {
      pFill.setColor(0xff6e7580);
      c.drawRect(l + 12f, t - 14f, l + 22f, roofBottom - 6f, pFill);
      pFill.setColor(0xff4d535c);
      c.drawRect(l + 10f, t - 16f, l + 24f, t - 12f, pFill);
    }

    pFill.setColor(roofColor);
    c.drawRect(l - 5f, t - 6f, r + 5f, roofBottom, pFill);
    pStroke.setColor(roofDark); pStroke.setStrokeWidth(2.5f);
    for (float ry = t + 2f; ry < roofBottom - 2f; ry += 7f) c.drawLine(l - 5f, ry, r + 5f, ry, pStroke);

    if (b.biome == BIOME_SNOW) {
      pFill.setColor(0xfff5faff);
      c.drawRect(l - 5f, t - 6f, r + 5f, t + 4f, pFill);
      for (float ix = l - 2f; ix < r + 2f; ix += 8f) c.drawRect(ix, roofBottom - 1f, ix + 3f, roofBottom + 4f, pFill);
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

    float winY = roofBottom + 10f, winW = 16f, winH = 18f;
    int winCol = worldIsNight ? 0xffffcb66 : 0xff8ad2f8;
    pFill.setColor(winCol);
    c.drawRect(l + 14f, winY, l + 14f + winW, winY + winH, pFill);
    pStroke.setColor(0xff3d2817); pStroke.setStrokeWidth(2f);
    c.drawRect(l + 14f, winY, l + 14f + winW, winY + winH, pStroke);
    pFill.setColor(winCol);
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

    float doorW = 32f, doorL = l + (b.w - doorW) / 2f, doorR = doorL + doorW;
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
    for (float vx = l + 14f; vx < r - 10f; vx += 16f) c.drawCircle(vx, t + 16f, 3.5f, pFill);
    float winY = t + 28f;
    pFill.setColor(worldIsNight ? 0xffffcb66 : 0xff74b9ff);
    c.drawRect(l + 14f, winY, l + 30f, winY + 16f, pFill);
    c.drawRect(r - 30f, winY, r - 14f, winY + 16f, pFill);
    float doorW = 32f, doorL = l + (b.w - doorW) / 2f;
    pFill.setColor(0xff543419);
    c.drawRect(doorL, btm - 22f, doorL + doorW, btm, pFill);
  }

  private void drawInterior(Canvas c, float l, float t, float r, float btm, Building b) {
    pFill.setColor(b.biome == BIOME_DESERT ? 0xffdeb887 : 0xffc99d6d);
    c.drawRect(l, t, r, btm, pFill);
    pStroke.setColor(0xffab8152); pStroke.setStrokeWidth(1.5f);
    for (float fx = l + 12f; fx < r - 4f; fx += 12f) c.drawLine(fx, t + 4f, fx, btm - 4f, pStroke);

    pFill.setColor(0xff42362f);
    c.drawRect(l, t, r, t + 5f, pFill);
    c.drawRect(l, t, l + 5f, btm, pFill);
    c.drawRect(r - 5f, t, r, btm, pFill);

    float doorW = 34f, doorL = l + (b.w - doorW) / 2f, doorR = doorL + doorW;
    c.drawRect(l, btm - 5f, doorL, btm, pFill);
    c.drawRect(doorR, btm - 5f, r, btm, pFill);

    float rugL = l + 26f, rugR = r - 26f, rugT = t + 24f, rugB = btm - 22f;
    pFill.setColor(0xff36506c); c.drawRect(rugL, rugT, rugR, rugB, pFill);
    pFill.setColor(0xffb84435); c.drawRect(rugL + 4f, rugT + 4f, rugR - 4f, rugB - 4f, pFill);
    pFill.setColor(0xffdfa85b); c.drawRect(rugL + 10f, rugT + 8f, rugR - 10f, rugB - 8f, pFill);

    float bedL = r - 32f, bedR = r - 6f, bedT = t + 6f, bedB = t + 36f;
    pFill.setColor(0xff5c3b21); c.drawRect(bedL, bedT, bedR, bedB, pFill);
    pFill.setColor(0xff4a8cd4); c.drawRect(bedL + 2f, bedT + 8f, bedR - 2f, bedB - 2f, pFill);
    pFill.setColor(0xffffffff); c.drawRect(bedL + 3f, bedT + 3f, bedR - 3f, bedT + 8f, pFill);

    float shelfL = l + 7f, shelfR = l + 34f, shelfT = t + 6f, shelfB = t + 16f;
    pFill.setColor(0xff6e472a); c.drawRect(shelfL, shelfT, shelfR, shelfB, pFill);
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
