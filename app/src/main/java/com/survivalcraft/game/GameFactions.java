package com.survivalcraft.game;

import java.util.ArrayList;
import java.util.Random;

public class GameFactions {
  public static final int TYPE_RAIDER = 0;
  public static final int TYPE_SURVIVOR = 1;

  public static class FactionCamp {
    public final float x, y;
    public final int type;
    public final String name;
    public boolean discovered = false;
    public boolean populated = false;

    public FactionCamp(float x, float y, int type, String name) {
      this.x = x; this.y = y; this.type = type; this.name = name;
    }
  }

  public static class FactionNpc {
    public float x, y, vx, vy, speed, attackCooldown, hitFlash, wanderTimer, wx, wy;
    public int type, hp, maxHp, state;
    public boolean alive = true, facingRight = true, helped = false;
    public String dialogue = "";
    public int rewardItem = -1, rewardCount = 1;

    public FactionNpc(float x, float y, int type, Random rnd) {
      this.x = x; this.y = y; this.type = type;
      this.wx = x; this.wy = y; this.wanderTimer = 3f + rnd.nextFloat() * 4f;
      if (type == TYPE_RAIDER) {
        hp = 45; maxHp = 45; speed = 52f; state = 1;
      } else {
        hp = 30; maxHp = 30; speed = 36f; state = 2;
        int roll = rnd.nextInt(4);
        if (roll == 0) { dialogue = "Water... please, I'm dying of thirst!"; rewardItem = GameView.ITEM_AMMO; rewardCount = 6; }
        else if (roll == 1) { dialogue = "Bandages! I'm bleeding out here!"; rewardItem = GameView.ITEM_ANTIBIOTICS; rewardCount = 1; }
        else if (roll == 2) { dialogue = "Zombies cornered me! Help me clear them!"; rewardItem = GameView.ITEM_SCRAP; rewardCount = 4; }
        else { dialogue = "Take this canned ration, just don't let those ghouls get me."; rewardItem = GameView.ITEM_RATION; rewardCount = 1; }
      }
    }
  }

  public final ArrayList<FactionNpc> factionNpcs = new ArrayList<>();
  public final ArrayList<FactionCamp> camps = new ArrayList<>();

  public void initCamps() {
    camps.clear();
    // ~2 min walking (~7,000u) and ~5-6 min driving (~39,000-42,000u)
    camps.add(new FactionCamp(-5800f, -3900f, TYPE_RAIDER, "Scrapyard Raiders"));
    camps.add(new FactionCamp(4600f, 5400f, TYPE_SURVIVOR, "Highway Survivors"));
    camps.add(new FactionCamp(-26000f, -29000f, TYPE_RAIDER, "Ironjaw Raider Fort"));
    camps.add(new FactionCamp(30000f, -25000f, TYPE_SURVIVOR, "Pine Ridge Survivors"));
    camps.add(new FactionCamp(-12000f, 39500f, TYPE_RAIDER, "Redline Ambush Camp"));
  }

  public void spawnFactionEvent(float px, float py, Random rnd) {
    // Keep starter area around (0,0) clear of random faction spawns
    if (Math.hypot(px, py) < 3000f) return;
    if (factionNpcs.size() >= 8) return;
    double ang = rnd.nextDouble() * Math.PI * 2.0;
    float dist = 340f + rnd.nextFloat() * 240f;
    float sx = px + (float) Math.cos(ang) * dist;
    float sy = py + (float) Math.sin(ang) * dist;

    if (GameSettlements.isInsideAnySettlement(sx, sy, 40f)) return;

    int type = (rnd.nextFloat() < 0.55f) ? TYPE_RAIDER : TYPE_SURVIVOR;
    factionNpcs.add(new FactionNpc(sx, sy, type, rnd));
  }

  public void updateFactions(float dt, float px, float py, Random rnd) {
    for (FactionCamp c : camps) {
      float dc = (float) Math.hypot(px - c.x, py - c.y);
      if (dc < 460f) {
        c.discovered = true;
        if (!c.populated) {
          c.populated = true;
          int count = (c.type == TYPE_RAIDER) ? 4 : 3;
          for (int k = 0; k < count; k++) {
            float ox = (rnd.nextFloat() - 0.5f) * 90f;
            float oy = (rnd.nextFloat() - 0.5f) * 90f;
            factionNpcs.add(new FactionNpc(c.x + ox, c.y + oy, c.type, rnd));
          }
        }
      }
    }

    for (int i = factionNpcs.size() - 1; i >= 0; i--) {
      FactionNpc n = factionNpcs.get(i);
      if (!n.alive) { factionNpcs.remove(i); continue; }
      if (n.hitFlash > 0f) n.hitFlash -= dt;
      if (n.attackCooldown > 0f) n.attackCooldown -= dt;

      float dP = (float) Math.hypot(px - n.x, py - n.y);
      if (dP > 750f) { factionNpcs.remove(i); continue; }

      if (n.type == TYPE_RAIDER) {
        if (dP < 220f) {
          n.state = 1;
          float dx = px - n.x, dy = py - n.y, d = Math.max(1f, dP);
          n.facingRight = dx >= 0f;
          if (d > 18f) {
            n.x += (dx / d) * n.speed * dt;
            n.y += (dy / d) * n.speed * dt;
          } else if (n.attackCooldown <= 0f) {
            n.attackCooldown = 1.2f;
          }
        } else {
          n.wanderTimer -= dt;
          if (n.wanderTimer <= 0f) {
            n.wanderTimer = 3f + rnd.nextFloat() * 4f;
            double ang = rnd.nextDouble() * Math.PI * 2.0;
            n.wx = n.x + (float) Math.cos(ang) * 45f;
            n.wy = n.y + (float) Math.sin(ang) * 45f;
          }
          float wdx = n.wx - n.x, wdy = n.wy - n.y, wd = (float) Math.hypot(wdx, wdy);
          if (wd > 4f) {
            n.facingRight = wdx >= 0f;
            n.x += (wdx / wd) * (n.speed * 0.6f) * dt;
            n.y += (wdy / wd) * (n.speed * 0.6f) * dt;
          }
        }
      } else {
        if (dP < 160f && !n.helped) {
          float dx = px - n.x, dy = py - n.y;
          n.facingRight = dx >= 0f;
        }
      }
    }
  }

  public void damageFactionNpc(FactionNpc n, int dmg, float kx, float ky) {
    n.hp -= dmg;
    n.hitFlash = 0.15f;
    n.vx = kx; n.vy = ky;
    if (n.hp <= 0) {
      n.alive = false;
    }
  }
}
