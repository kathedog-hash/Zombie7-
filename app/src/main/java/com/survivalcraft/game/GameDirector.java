package com.survivalcraft.game;

public class GameDirector {
  // Scale world distances by 4.5x so travel takes ~5 mins on foot
  public static final float WORLD_SCALE = 4.5f;

  public static class MegaSettlement {
    public final String name;
    public final String subtitle;
    public final float cx, cy, halfW, halfH;

    public MegaSettlement(String name, String subtitle, float cx, float cy, float halfW, float halfH) {
      this.name = name;
      this.subtitle = subtitle;
      this.cx = cx * WORLD_SCALE;
      this.cy = cy * WORLD_SCALE;
      this.halfW = halfW * 1.5f;
      this.halfH = halfH * 1.5f;
    }
  }

  public static final MegaSettlement[] MEGA_SETTLEMENTS = {
      new MegaSettlement("Oakhaven Junction", "Timber & Farm Co-Op", 320f, -280f, 140f, 120f),
      new MegaSettlement("Rustwater Depot", "Mechanic & Scavenger Outpost", -360f, 240f, 140f, 120f),
      new MegaSettlement("Belltower Sanctuary", "Clinic & Radio Archive", 380f, 320f, 140f, 120f)
  };

  public static boolean isInsideExpandedSettlement(float wx, float wy) {
    for (MegaSettlement s : MEGA_SETTLEMENTS) {
      if (wx >= s.cx - s.halfW && wx <= s.cx + s.halfW
          && wy >= s.cy - s.halfH && wy <= s.cy + s.halfH) {
        return true;
      }
    }
    return false;
  }

  public static MegaSettlement getExpandedSettlementAt(float wx, float wy) {
    for (MegaSettlement s : MEGA_SETTLEMENTS) {
      if (wx >= s.cx - s.halfW && wx <= s.cx + s.halfW
          && wy >= s.cy - s.halfH && wy <= s.cy + s.halfH) {
        return s;
      }
    }
    return null;
  }
}
