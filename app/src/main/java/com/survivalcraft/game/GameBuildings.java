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
  private final Paint roofPaint = new Paint();
  private final Paint floorPaint = new Paint();
  private final Paint wallPaint = new Paint();
  private final RectF dst = new RectF();

  public GameBuildings() {
    roofPaint.setColor(0xff9e4a38);
    floorPaint.setColor(0xffb89c76);
    wallPaint.setColor(0xff4a3b32);
  }

  public void generateCluster(float cx, float cy, String theme) {
    if (theme.equals("suburbs")) {
      buildings.add(new Building(cx - 55f, cy - 45f, 42f, 34f, TYPE_FAMILY_HOUSE, "Family House"));
      buildings.add(new Building(cx + 15f, cy - 45f, 36f, 36f, TYPE_GARAGE, "Detached Garage"));
      buildings.add(new Building(cx - 55f, cy + 15f, 44f, 36f, TYPE_GAS_STATION, "Gas Station Mini-Mart"));
      buildings.add(new Building(cx + 15f, cy + 15f, 40f, 35f, TYPE_CLINIC, "Rural Clinic"));
    } else {
      buildings.add(new Building(cx - 58f, cy - 48f, 45f, 38f, TYPE_PHARMACY, "City Pharmacy"));
      buildings.add(new Building(cx + 10f, cy - 48f, 46f, 38f, TYPE_HARDWARE, "Hardware Store"));
      buildings.add(new Building(cx - 58f, cy + 10f, 42f, 40f, TYPE_POLICE, "Police Post"));
      buildings.add(new Building(cx + 10f, cy + 10f, 48f, 42f, TYPE_DINER, "City Diner"));
    }
  }

  public void updateAndRender(Canvas c, float cameraX, float cameraY, float playerX, float playerY) {
    for (Building b : buildings) {
      float l = b.x - cameraX, t = b.y - cameraY;
      float r = l + b.w, btm = t + b.h;

      dst.set(l + 3f, t + 3f, r - 3f, btm - 3f);
      c.drawRect(dst, floorPaint);

      floorPaint.setColor(0xff8c6747);
      c.drawRect(l + 6f, t + 6f, l + 18f, t + 12f, floorPaint);
      floorPaint.setColor(0xffb89c76);

      c.drawRect(l, t, r, t + 4f, wallPaint);
      c.drawRect(l, t, l + 4f, btm, wallPaint);
      c.drawRect(r - 4f, t, r, btm, wallPaint);
      c.drawRect(l, btm - 4f, l + b.w * 0.35f, btm, wallPaint);
      c.drawRect(l + b.w * 0.65f, btm - 4f, r, btm, wallPaint);

      if (!b.contains(playerX, playerY)) {
        roofPaint.setAlpha(245);
        dst.set(l, t, r, btm);
        c.drawRect(dst, roofPaint);
        roofPaint.setColor(0xff7a3729);
        c.drawRect(l, t + b.h * 0.45f, r, t + b.h * 0.55f, roofPaint);
        roofPaint.setColor(0xff9e4a38);
      }
    }
  }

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
