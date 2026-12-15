package com.survivalcraft.game;

public class GameDirector {
  public static class MegaSettlement {
    public final String name;
    public final String subtitle;
    public final float cx, cy, halfW, halfH;

    public MegaSettlement(String name, String subtitle, float cx, float cy, float halfW, float halfH) {
      this.name = name;
      this.subtitle = subtitle;
      this.cx = cx;
      this.cy = cy;
      this.halfW = halfW;
      this.halfH = halfH;
    }
  }

  public static final MegaSettlement[] MEGA_SETTLEMENTS = {
      new MegaSettlement(
          GameSettlements.SETTLEMENTS[0].name,
          GameSettlements.SETTLEMENTS[0].subtitle,
          GameSettlements.SETTLEMENTS[0].cx,
          GameSettlements.SETTLEMENTS[0].cy,
          GameSettlements.SETTLEMENTS[0].halfW,
          GameSettlements.SETTLEMENTS[0].halfH),
      new MegaSettlement(
          GameSettlements.SETTLEMENTS[1].name,
          GameSettlements.SETTLEMENTS[1].subtitle,
          GameSettlements.SETTLEMENTS[1].cx,
          GameSettlements.SETTLEMENTS[1].cy,
          GameSettlements.SETTLEMENTS[1].halfW,
          GameSettlements.SETTLEMENTS[1].halfH),
      new MegaSettlement(
          GameSettlements.SETTLEMENTS[2].name,
          GameSettlements.SETTLEMENTS[2].subtitle,
          GameSettlements.SETTLEMENTS[2].cx,
          GameSettlements.SETTLEMENTS[2].cy,
          GameSettlements.SETTLEMENTS[2].halfW,
          GameSettlements.SETTLEMENTS[2].halfH)
  };

  public static boolean isInsideExpandedSettlement(float wx, float wy) {
    return GameSettlements.isInsideAnySettlement(wx, wy, 0f);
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
