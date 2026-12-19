package com.survivalcraft.game;

import java.util.ArrayList;
import java.util.Random;

public class GameFactions {
  public static final int TYPE_RAIDER = 0;
  public static final int TYPE_SURVIVOR = 1;

  public static int playerReputation = 0; // Negative = raider enemy, Positive = hero
  public static String activeBountyName = null;
  public static boolean bountyClaimed = false;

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
    public boolean alive = true, facingRight = true, helped = false, isBountyTarget = false;
    public String dialogue = "";
    public int rewardItem = -1, rewardCount = 1;

    public FactionNpc(float x, float y, int type, Random rnd, boolean bTarget) {
      this.x = x; this.y = y; this.type = type; this.isBountyTarget = bTarget;
      this.wx = x; this.wy = y; this.wanderTimer = 3f + rnd.nextFloat() * 4f;
      if (type == TYPE_RAIDER) {
        hp = bTarget ? 110 : 60;
        maxHp = hp;
        speed = bTarget ? 58f : 56f;
        state = 1;
        if (bTarget) dialogue = "You're the bounty target! Dead or alive, you're mine!";
      } else {
        hp = 30; maxHp = 30; speed = 36f; state = 2;
        int roll = rnd.nextInt(8);
        if (roll == 0) { dialogue = "Water... please, I'm dying of thirst!"; rewardItem = GameView.ITEM_AMMO; rewardCount = 8; }
        else if (roll == 1) { dialogue = "Bandages! I'm bleeding out here!"; rewardItem = GameView.ITEM_ANTIBIOTICS; rewardCount = 1; }
        else if (roll == 2) { dialogue = "Zombies cornered me! Help me clear them!"; rewardItem = GameView.ITEM_SCRAP; rewardCount = 5; }
        else if (roll == 3) { dialogue = "Take this canned ration, just don't let those ghouls get me."; rewardItem = GameView.ITEM_RATION; rewardCount = 1; }
        else if (roll == 4) { dialogue = "My car ran dry on the highway! Got a Full Gas Can?"; rewardItem = GameView.ITEM_CASH; rewardCount = 50; }
        else if (roll == 5) { dialogue = "I've been sick for days... got any fresh Milk or meds?"; rewardItem = GameView.ITEM_MEDKIT; rewardCount = 1; }
        else if (roll == 6) { dialogue = "Bandits took our supplies! Help us drive them off!"; rewardItem = GameView.ITEM_GUN_REVOLVER; rewardCount = 1; }
        else { dialogue = "Take these spare bullets, traveler. Stay safe out there."; rewardItem = GameView.ITEM_AMMO; rewardCount = 12; }
      }
    }
  }

  public final ArrayList<FactionNpc> factionNpcs = new ArrayList<>();
  public final ArrayList<FactionCamp> camps = new ArrayList<>();

  public void initCamps() {
    camps.clear();
    camps.add(new FactionCamp(-5800f, -3900f, TYPE_RAIDER, "Scrapyard Raiders"));
    camps.add(new FactionCamp(4600f, 5400f, TYPE_SURVIVOR, "Highway Survivors"));
    camps.add(new FactionCamp(-26000f, -29000f, TYPE_RAIDER, "Ironjaw Raider Fort"));
    camps.add(new FactionCamp(30000f, -25000f, TYPE_SURVIVOR, "Pine Ridge Survivors"));
    camps.add(new FactionCamp(-12000f, 39500f, TYPE_RAIDER, "Redline Ambush Camp"));
    camps.add(new FactionCamp(16500f, 15200f, TYPE_RAIDER, "Blackwood Raider Camp"));
    camps.add(new FactionCamp(-18200f, -14500f, TYPE_SURVIVOR, "Ash Valley Survivors"));
    camps.add(new FactionCamp(34000f, 29000f, TYPE_RAIDER, "Badlands Raider Outpost"));
    camps.add(new FactionCamp(-32000f, 18500f, TYPE_SURVIVOR, "Frostpeak Encampment"));
  }

  public void spawnFactionEvent(float px, float py, Random rnd) {
    if (Math.hypot(px, py) < 3000f) return;
    if (factionNpcs.size() >= 14) return;
    double ang = rnd.nextDouble() * Math.PI * 2.0;
    float dist = 340f + rnd.nextFloat() * 240f;
    float sx = px + (float) Math.cos(ang) * dist;
    float sy = py + (float) Math.sin(ang) * dist;

    if (GameSettlements.isInsideAnySettlement(sx, sy, 40f)) return;

    // If player reputation is very low, raiders send hit squads!
    int type = TYPE_RAIDER;
    if (playerReputation >= -5 || rnd.nextFloat() >= 0.65f) {
      type = (rnd.nextFloat() < 0.55f) ? TYPE_RAIDER : TYPE_SURVIVOR;
    }

    factionNpcs.add(new FactionNpc(sx, sy, type, rnd, false));

    // Patrol or Hit Squad backup
    if (type == TYPE_RAIDER && rnd.nextFloat() < (playerReputation <= -10 ? 0.85f : 0.40f)) {
      factionNpcs.add(new FactionNpc(sx + 15f, sy + 15f, TYPE_RAIDER, rnd, playerReputation <= -10));
    }
  }

  public void updateFactions(float dt, float px, float py, Random rnd) {
    for (FactionCamp c : camps) {
      float dc = (float) Math.hypot(px - c.x, py - c.y);
      if (dc < 460f) {
        c.discovered = true;
        if (!c.populated) {
          c.populated = true;
          int count = (c.type == TYPE_RAIDER) ? 5 : 4;
          for (int k = 0; k < count; k++) {
            float ox = (rnd.nextFloat() - 0.5f) * 90f;
            float oy = (rnd.nextFloat() - 0.5f) * 90f;
            boolean isBounty = (c.type == TYPE_RAIDER && k == 0 && c.name.equals(activeBountyName));
            factionNpcs.add(new FactionNpc(c.x + ox, c.y + oy, c.type, rnd, isBounty));
          }
        }
      }
    }

    for (int i = factionNpcs.size() - 1; i >= 0; i--) {
      FactionNpc n = factionNpcs.get(i);
      if (!n.alive) {
        if (n.type == TYPE_RAIDER) {
          playerReputation = Math.min(100, playerReputation + 1);
          if (n.isBountyTarget && activeBountyName != null) {
            bountyClaimed = false; // Flag for player to claim at settlement
          }
        }
        factionNpcs.remove(i);
        continue;
      }
      if (n.hitFlash > 0f) n.hitFlash -= dt;
      if (n.attackCooldown > 0f) n.attackCooldown -= dt;

      float dP = (float) Math.hypot(px - n.x, py - n.y);
      if (dP > 750f) { factionNpcs.remove(i); continue; }

      FactionNpc targetNpc = null;
      if (n.type == TYPE_RAIDER) {
        float nearestTargetDist = 220f;
        for (int j = 0; j < factionNpcs.size(); j++) {
          FactionNpc other = factionNpcs.get(j);
          if (other.alive && other.type == TYPE_SURVIVOR) {
            float dOther = (float) Math.hypot(other.x - n.x, other.y - n.y);
            if (dOther < nearestTargetDist) {
              nearestTargetDist = dOther;
              targetNpc = other;
            }
          }
        }
      }

      if (n.type == TYPE_RAIDER) {
        float targetX = px, targetY = py, targetD = dP;
        if (targetNpc != null) {
          targetX = targetNpc.x; targetY = targetNpc.y;
          targetD = (float) Math.hypot(targetX - n.x, targetY - n.y);
        }

        if (targetD < 240f) {
          n.state = 1;
          float dx = targetX - n.x, dy = targetY - n.y, d = Math.max(1f, targetD);
          n.facingRight = dx >= 0f;
          if (d > 18f) {
            n.x += (dx / d) * n.speed * dt;
            n.y += (dy / d) * n.speed * dt;
          } else if (n.attackCooldown <= 0f) {
            n.attackCooldown = 1.1f;
            if (targetNpc != null) {
              targetNpc.hp -= 12;
              targetNpc.hitFlash = 0.15f;
              if (targetNpc.hp <= 0) targetNpc.alive = false;
            }
          }
        } else {
          n.wanderTimer -= dt;
          if (n.wanderTimer <= 0f) {
            n.wanderTimer = 3f + rnd.nextFloat() * 4f;
            double ang = rnd.nextDouble() * Math.PI * 2.0;
            n.wx = n.x + (float) Math.cos(ang) * 55f;
            n.wy = n.y + (float) Math.sin(ang) * 55f;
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
