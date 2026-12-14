package com.survivalcraft.game;

import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;

public class GameWorld {
  public static final float GRID_SIZE = 16f, SWING_DURATION = 0.22f;
  public static final int ST_WOOD = 0, ST_STONE = 1, ST_GATE = 2, ST_FIRE = 3, ST_SPIKE = 4, ST_TOWER = 5;
  public static final int[] COST_W = {2, 0, 3, 4, 2, 8}, COST_S = {0, 2, 1, 2, 1, 6};
  public static final String[] ST_NAMES = {"Wood Wall", "Stone Wall", "Player Gate", "Campfire", "Spike Trap", "Watchtower"};

  public static class Zombie {
    public float x, y, vx, vy, speed, attackCooldown, spikeCooldown, hitFlash, animOffset;
    public int variant, hp, damage;
    public boolean alive = true, facingRight = true;
    public Zombie(float x, float y, int v, float anim) {
      this.x = x; this.y = y; this.variant = v; this.animOffset = anim;
      if (v == 1) { hp = 1; speed = 41f; damage = 6; }
      else if (v == 2) { hp = 4; speed = 19f; damage = 13; }
      else { hp = 2; speed = 27f; damage = 8; }
    }
  }
  public static class Resource { public float x, y; public int type; public Resource(float x, float y, int t) { this.x = x; this.y = y; this.type = t; } }
  public static class Pond { public float x, y, refillTimer; public int sipsLeft = 3; public Pond(float x, float y) { this.x = x; this.y = y; } }
  public static class BerryBush { public float x, y, regrowTimer; public boolean ripe = true; public BerryBush(float x, float y) { this.x = x; this.y = y; } }
  public static class FoodDrop { public float x, y, life = 45f; public FoodDrop(float x, float y) { this.x = x; this.y = y; } }
  public static class TowerBolt { public float x, y, vx, vy, life = 0.8f; public TowerBolt(float x, float y, float vx, float vy) { this.x = x; this.y = y; this.vx = vx; this.vy = vy; } }
  public static class Structure { public int gx, gy, type; public float fireTimer = 0.5f; public Structure(int gx, int gy, int t) { this.gx = gx; this.gy = gy; this.type = t; } }
  public static class FloatingText { public float x, y, timer = 0.95f; public String text; public int color; public FloatingText(float x, float y, String t, int c) { this.x = x; this.y = y; this.text = t; this.color = c; } }

  public final Random random = new Random(7);
  public final SharedPreferences prefs;
  public float px, py, aimX = 1f, aimY = 0f, walkCycle, swingTimer, playerHurtFlash, drinkCooldown, campfireHealTimer, shakeTimer, shakeIntensity, dayTime = 0.15f;
  public boolean facingRight = true, hasMoved, hasAttacked, hintDismissed, buildMode, newBestThisRun;
  public float hintFadeTimer = 1f, hungerDrainTimer, thirstDrainTimer, starveDrainTimer, survivalSeconds, spawnTimer, resourceRespawnTimer;
  public volatile int health = 100;
  public int hunger = 100, thirst = 100, wood, stone, kills, bestKills, batDamage = 1, batLevel = 1, reachLevel = 1, selectedStructure = ST_WOOD;

  public final ArrayList<Zombie> zombies = new ArrayList<>();
  public final ArrayList<Resource> resources = new ArrayList<>();
  public final ArrayList<Pond> ponds = new ArrayList<>();
  public final ArrayList<BerryBush> berryBushes = new ArrayList<>();
  public final ArrayList<FoodDrop> foodDrops = new ArrayList<>();
  public final ArrayList<TowerBolt> bolts = new ArrayList<>();
  public final ArrayList<FloatingText> floatingTexts = new ArrayList<>();
  public final HashMap<Long, Float> choppedTrees = new HashMap<>();
  public final HashMap<Long, Structure> structures = new HashMap<>();

  private static final int BFS_R = 20, BFS_S = BFS_R * 2 + 1;
  private final boolean[] bfsVis = new boolean[BFS_S * BFS_S];
  private final int[] bfsQx = new int[BFS_S * BFS_S], bfsQy = new int[BFS_S * BFS_S];

  public GameWorld(SharedPreferences p) { this.prefs = p; this.bestKills = p.getInt("best_kills", 0); }

  public void reset() {
    px = 0f; py = 0f; health = 100; hunger = 100; thirst = 100; wood = 0; stone = 0; kills = 0; newBestThisRun = false;
    batDamage = 1; batLevel = 1; reachLevel = 1; facingRight = true; aimX = 1f; aimY = 0f;
    swingTimer = 0f; playerHurtFlash = 0f; drinkCooldown = 0f; campfireHealTimer = 0f; shakeTimer = 0f; dayTime = 0.15f;
    hungerDrainTimer = 0f; thirstDrainTimer = 0f; starveDrainTimer = 0f; survivalSeconds = 0f; spawnTimer = 0f; resourceRespawnTimer = 0f;
    buildMode = false; hasMoved = false; hasAttacked = false; hintFadeTimer = 1f; hintDismissed = false;
    zombies.clear(); resources.clear(); ponds.clear(); berryBushes.clear(); foodDrops.clear(); bolts.clear();
    floatingTexts.clear(); choppedTrees.clear(); structures.clear();
    for (int i = 0; i < 24; i++) {
      float rx = random.nextInt(440) - 220, ry = random.nextInt(280) - 140;
      if (Math.hypot(rx, ry) < 28) rx += 40;
      if (!GameCity.isSolidCityTile((int) Math.floor(rx / GRID_SIZE), (int) Math.floor(ry / GRID_SIZE))) resources.add(new Resource(rx, ry, i % 2));
    }
    spawnPond(85f, 115f); for (int i = 0; i < 5; i++) spawnPond(135f, 290f);
    spawnBush(65f, 115f); spawnBush(90f, 145f); for (int i = 0; i < 6; i++) spawnBush(140f, 290f);
    for (int i = 0; i < 6; i++) spawnZombie(78f, 175f);
  }

  public void spawnPond(float minD, float maxD) {
    for (int t = 0; t < 8; t++) {
      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);
      float x = px + (float) Math.cos(a) * d, y = py + (float) Math.sin(a) * d;
      if (!GameCity.isCityTile((int) Math.floor(x / GRID_SIZE), (int) Math.floor(y / GRID_SIZE))) { ponds.add(new Pond(x, y)); return; }
    }
  }

  public void spawnBush(float minD, float maxD) {
    for (int t = 0; t < 8; t++) {
      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);
      float x = px + (float) Math.cos(a) * d, y = py + (float) Math.sin(a) * d;
      if (!GameCity.isSolidCityTile((int) Math.floor(x / GRID_SIZE), (int) Math.floor(y / GRID_SIZE))) { berryBushes.add(new BerryBush(x, y)); return; }
    }
  }

  public void spawnZombie(float minD, float maxD) {
    for (int attempt = 0; attempt < 14; attempt++) {
      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);
      float zx = px + (float) Math.cos(a) * d, zy = py + (float) Math.sin(a) * d;
      int gx = (int) Math.floor(zx / GRID_SIZE), gy = (int) Math.floor(zy / GRID_SIZE);
      if (GameCity.isSolidCityTile(gx, gy) || structures.containsKey(GameCity.gridKey(gx, gy)) || isEnclosed(gx, gy)) continue;
      float roll = random.nextFloat();
      int v = (kills >= 5 && roll < 0.22f) ? 1 : (kills >= 10 && roll > 0.84f ? 2 : 0);
      zombies.add(new Zombie(zx, zy, v, random.nextFloat() * 10f));
      return;
    }
  }

  private boolean isEnclosed(int sGx, int sGy) {
    if (structures.isEmpty()) return false;
    int minX = sGx - BFS_R, minY = sGy - BFS_R;
    for (int i = 0; i < bfsVis.length; i++) bfsVis[i] = false;
    int head = 0, tail = 0;
    bfsVis[BFS_R * BFS_S + BFS_R] = true; bfsQx[tail] = sGx; bfsQy[tail++] = sGy;
    while (head < tail) {
      int cx = bfsQx[head], cy = bfsQy[head++];
      if (cx <= minX || cx >= minX + BFS_S - 1 || cy <= minY || cy >= minY + BFS_S - 1) return false;
      for (int d = 0; d < 4; d++) {
        int nx = cx + (d == 0 ? 1 : (d == 1 ? -1 : 0)), ny = cy + (d == 2 ? 1 : (d == 3 ? -1 : 0));
        int idx = (ny - minY) * BFS_S + (nx - minX);
        if (bfsVis[idx] || GameCity.isSolidCityTile(nx, ny)) continue;
        Structure st = structures.get(GameCity.gridKey(nx, ny));
        if (st != null && isSolidToZombies(st.type)) continue;
        bfsVis[idx] = true; bfsQx[tail] = nx; bfsQy[tail++] = ny;
      }
    }
    return true;
  }

  public static boolean isSolidToZombies(int t) { return t == ST_WOOD || t == ST_STONE || t == ST_GATE || t == ST_TOWER; }
  public static boolean isSolidToPlayer(int t) { return t == ST_WOOD || t == ST_STONE || t == ST_TOWER; }

  public void update(float dt, boolean moving, float joyX, float joyY, GameAssets assets) {
    if (playerHurtFlash > 0f) playerHurtFlash = Math.max(0f, playerHurtFlash - dt);
    if (drinkCooldown > 0f) drinkCooldown = Math.max(0f, drinkCooldown - dt);
    if (campfireHealTimer > 0f) campfireHealTimer = Math.max(0f, campfireHealTimer - dt);
    if (shakeTimer > 0f) shakeTimer = Math.max(0f, shakeTimer - dt);
    if ((hintDismissed || (hasMoved && hasAttacked)) && hintFadeTimer > 0f) hintFadeTimer = Math.max(0f, hintFadeTimer - dt * 0.7f);
    for (int i = floatingTexts.size() - 1; i >= 0; i--) {
      FloatingText ft = floatingTexts.get(i); ft.y -= 14f * dt; ft.timer -= dt;
      if (ft.timer <= 0f) floatingTexts.remove(i);
    }
    if (health <= 0) return;
    survivalSeconds += dt; dayTime = (dayTime + dt / 95f) % 1.0f;

    if (moving) {
      float ox = px, oy = py;
      px += joyX * 58f * dt; resolvePlayerCollisions();
      py += joyY * 58f * dt; resolvePlayerCollisions();
      if (Math.hypot(px - ox, py - oy) > 0.05f) hasMoved = true;
      if (Math.abs(joyX) > 0.08f) facingRight = joyX >= 0;
      float len = (float) Math.hypot(joyX, joyY);
      if (len > 0.15f) { aimX = joyX / len; aimY = joyY / len; }
      walkCycle += dt * 9f;
    } else walkCycle = 0f;
    if (swingTimer > 0f) swingTimer = Math.max(0f, swingTimer - dt);

    for (Structure st : structures.values()) {
      float cx = (st.gx + 0.5f) * GRID_SIZE, cy = (st.gy + 0.5f) * GRID_SIZE;
      if (st.type == ST_FIRE && campfireHealTimer <= 0f && Math.hypot(px - cx, py - cy) < 30f) {
        boolean h = false;
        if (health < 100) { health = Math.min(100, health + 3); h = true; }
        if (hunger < 100) { hunger = Math.min(100, hunger + 4); h = true; }
        if (thirst < 100) { thirst = Math.min(100, thirst + 4); h = true; }
        campfireHealTimer = 1.6f;
        if (h) floatingTexts.add(new FloatingText(px, py - 15f, "+Campfire", 0xffffc266));
      } else if (st.type == ST_TOWER) {
        st.fireTimer -= dt;
        if (st.fireTimer <= 0f) {
          Zombie best = null; float bestD = 122f;
          for (Zombie z : zombies) if (z.alive) { float d = (float) Math.hypot(z.x - cx, z.y - cy); if (d < bestD) { bestD = d; best = z; } }
          if (best != null) {
            st.fireTimer = 1.05f; float d = Math.max(1f, bestD);
            bolts.add(new TowerBolt(cx, cy - 10f, ((best.x - cx) / d) * 215f, ((best.y - cy) / d) * 215f));
            assets.sfxFlags |= 1;
          } else st.fireTimer = 0.25f;
        }
      }
    }

    for (int i = bolts.size() - 1; i >= 0; i--) {
      TowerBolt b = bolts.get(i); b.x += b.vx * dt; b.y += b.vy * dt; b.life -= dt;
      if (b.life <= 0f) { bolts.remove(i); continue; }
      for (Zombie z : zombies) if (z.alive && Math.hypot(z.x - b.x, (z.y - 6f) - b.y) < 9f) {
        damageZombie(z, 1, b.vx * 0.28f, b.vy * 0.28f, assets); assets.sfxFlags |= 2; bolts.remove(i); break;
      }
    }

    Iterator<Map.Entry<Long, Float>> it = choppedTrees.entrySet().iterator();
    while (it.hasNext()) { Map.Entry<Long, Float> e = it.next(); float l = e.getValue() - dt; if (l <= 0f) it.remove(); else e.setValue(l); }

    for (int i = resources.size() - 1; i >= 0; i--) {
      Resource r = resources.get(i); float d = (float) Math.hypot(r.x - px, r.y - py);
      if (d < 13f) {
        if (r.type == 0) { wood++; floatingTexts.add(new FloatingText(r.x, r.y - 8f, "+1 Wood", 0xffe6ba7a)); }
        else { stone++; floatingTexts.add(new FloatingText(r.x, r.y - 8f, "+1 Stone", 0xffcfd8e0)); }
        assets.sfxFlags |= 8; resources.remove(i);
      } else if (d > 360f) resources.remove(i);
    }
    if (resources.size() < 26 && (resourceRespawnTimer += dt) >= 3f) {
      resourceRespawnTimer = 0f; double a = random.nextDouble() * Math.PI * 2.0; float d = 120f + random.nextFloat() * 145f;
      float rx = px + (float) Math.cos(a) * d, ry = py + (float) Math.sin(a) * d;
      if (!GameCity.isSolidCityTile((int) Math.floor(rx / GRID_SIZE), (int) Math.floor(ry / GRID_SIZE))) resources.add(new Resource(rx, ry, random.nextInt(2)));
    }

    for (Pond p : ponds) {
      if (p.sipsLeft <= 0 && (p.refillTimer -= dt) <= 0f) p.sipsLeft = 3;
      float d = (float) Math.hypot(p.x - px, p.y - py);
      if (d > 380f) {
        double a = random.nextDouble() * Math.PI * 2.0; float nd = 170f + random.nextFloat() * 110f;
        float nx = px + (float) Math.cos(a) * nd, ny = py + (float) Math.sin(a) * nd;
        if (!GameCity.isCityTile((int) Math.floor(nx / GRID_SIZE), (int) Math.floor(ny / GRID_SIZE))) { p.x = nx; p.y = ny; p.sipsLeft = 3; }
      } else if (d < 15f && p.sipsLeft > 0 && thirst < 98 && drinkCooldown <= 0f) {
        thirst = Math.min(100, thirst + 25); p.sipsLeft--; if (p.sipsLeft == 0) p.refillTimer = 22f;
        drinkCooldown = 0.85f; assets.sfxFlags |= 8; floatingTexts.add(new FloatingText(px, py - 14f, "+25 Thirst", 0xff5ec2ff));
      }
    }

    for (BerryBush b : berryBushes) {
      if (!b.ripe && (b.regrowTimer -= dt) <= 0f) b.ripe = true;
      float d = (float) Math.hypot(b.x - px, b.y - py);
      if (d > 370f) {
        double a = random.nextDouble() * Math.PI * 2.0; float nd = 165f + random.nextFloat() * 115f;
        float nx = px + (float) Math.cos(a) * nd, ny = py + (float) Math.sin(a) * nd;
        if (!GameCity.isSolidCityTile((int) Math.floor(nx / GRID_SIZE), (int) Math.floor(ny / GRID_SIZE))) { b.x = nx; b.y = ny; b.ripe = true; }
      } else if (d < 13f && b.ripe && hunger < 98) {
        hunger = Math.min(100, hunger + 25); b.ripe = false; b.regrowTimer = 22f; assets.sfxFlags |= 8;
        floatingTexts.add(new FloatingText(px, py - 14f, "+25 Hunger", 0xffffbe55));
      }
    }

    for (int i = foodDrops.size() - 1; i >= 0; i--) {
      FoodDrop fd = foodDrops.get(i);
      if ((fd.life -= dt) <= 0f) { foodDrops.remove(i); continue; }
      if (Math.hypot(fd.x - px, fd.y - py) < 13f && hunger < 100) {
        hunger = Math.min(100, hunger + 20); assets.sfxFlags |= 8;
        floatingTexts.add(new FloatingText(fd.x, fd.y - 10f, "+20 Food", 0xffffbe55)); foodDrops.remove(i);
      }
    }

    if ((hungerDrainTimer += dt) >= 4.5f) { hungerDrainTimer -= 4.5f; hunger = Math.max(0, hunger - 1); }
    if ((thirstDrainTimer += dt) >= 3.0f) { thirstDrainTimer -= 3.0f; thirst = Math.max(0, thirst - 1); }
    if (hunger == 0 || thirst == 0) { if ((starveDrainTimer += dt) >= 2.5f) { starveDrainTimer -= 2.5f; health = Math.max(0, health - 1); } }
    else starveDrainTimer = 0f;

    int aliveCount = 0;
    for (int i = zombies.size() - 1; i >= 0; i--) {
      Zombie z = zombies.get(i);
      if (!z.alive) { zombies.remove(i); continue; }
      aliveCount++;
      if (z.attackCooldown > 0f) z.attackCooldown -= dt;
      if (z.spikeCooldown > 0f) z.spikeCooldown -= dt;
      if (z.hitFlash > 0f) z.hitFlash -= dt;
      if (Math.abs(z.vx) > 0.5f || Math.abs(z.vy) > 0.5f) {
        z.x += z.vx * dt; resolveZombieCollision(z); z.y += z.vy * dt; resolveZombieCollision(z);
        float dec = (float) Math.pow(0.0015, dt); z.vx *= dec; z.vy *= dec;
      }
      Structure under = structures.get(GameCity.gridKey((int) Math.floor(z.x / GRID_SIZE), (int) Math.floor(z.y / GRID_SIZE)));
      boolean onSpikes = (under != null && under.type == ST_SPIKE);
      if (onSpikes && z.spikeCooldown <= 0f) { z.spikeCooldown = 0.65f; damageZombie(z, 1, 0f, 0f, assets); if (!z.alive) continue; }
      float dx = px - z.x, dy = py - z.y, d = (float) Math.hypot(dx, dy);
      if (Math.abs(dx) > 1f) z.facingRight = dx >= 0;
      if (z.hitFlash <= 0f) {
        if (d > 11.5f) {
          float spd = ((d < 175f) ? z.speed : 10f) * (onSpikes ? 0.5f : 1f);
          z.x += (dx / d) * spd * dt; resolveZombieCollision(z); z.y += (dy / d) * spd * dt; resolveZombieCollision(z);
        } else if (z.attackCooldown <= 0f) {
          health = Math.max(0, health - z.damage); z.attackCooldown = 1.05f;
          playerHurtFlash = 0.25f; shakeTimer = 0.16f; shakeIntensity = 2.4f; assets.sfxFlags |= 4;
          floatingTexts.add(new FloatingText(px, py - 15f, "-" + z.damage + " HP", 0xffff4f4f));
        }
      }
      if (d > 345f) z.alive = false;
    }
    if (aliveCount < 9 && (spawnTimer += dt) >= 2.3f) { spawnTimer = 0f; spawnZombie(135f, 210f); }
  }

  public void damageZombie(Zombie z, int dmg, float kx, float ky, GameAssets assets) {
    z.hp -= dmg; z.hitFlash = 0.15f; z.vx = kx; z.vy = ky;
    if (z.hp <= 0) {
      z.alive = false; kills++;
      if (kills > bestKills) { bestKills = kills; newBestThisRun = true; prefs.edit().putInt("best_kills", bestKills).apply(); }
      floatingTexts.add(new FloatingText(z.x, z.y - 14f, "KILL!", 0xffe8e878));
      if (z.variant == 2) { stone++; foodDrops.add(new FoodDrop(z.x, z.y)); }
      else if (random.nextFloat() < 0.40f) foodDrops.add(new FoodDrop(z.x, z.y));
    } else floatingTexts.add(new FloatingText(z.x, z.y - 14f, "-" + dmg, 0xffffffff));
  }

  private void resolvePlayerCollisions() {
    int cell = 48, ptx = (int) Math.floor(px / cell), pty = (int) Math.floor(py / cell);
    for (int tx = ptx - 1; tx <= ptx + 1; tx++) for (int ty = pty - 1; ty <= pty + 1; ty++) {
      int hash = GameCity.cellHash(tx, ty);
      if (!GameCity.hasTreeAtCell(tx, ty, hash) || choppedTrees.containsKey(GameCity.gridKey(tx, ty))) continue;
      float trX = tx * cell + 12 + (hash % 24), trY = ty * cell + 12 + ((hash >> 5) % 24);
      float dx = px - trX, dy = py - trY, d = (float) Math.hypot(dx, dy);
      if (d < 6.5f && d > 0.001f) { px = trX + (dx / d) * 6.5f; py = trY + (dy / d) * 6.5f; }
    }
    int pgx = (int) Math.floor(px / GRID_SIZE), pgy = (int) Math.floor(py / GRID_SIZE);
    for (int gx = pgx - 1; gx <= pgx + 1; gx++) for (int gy = pgy - 1; gy <= pgy + 1; gy++) {
      Structure st = structures.get(GameCity.gridKey(gx, gy));
      if ((st != null && isSolidToPlayer(st.type)) || GameCity.isSolidCityTile(gx, gy)) pushPoint(true, null, gx, gy, 5.5f);
    }
  }

  private void resolveZombieCollision(Zombie z) {
    float rad = (z.variant == 2) ? 8.2f : 7.2f;
    int zgx = (int) Math.floor(z.x / GRID_SIZE), zgy = (int) Math.floor(z.y / GRID_SIZE);
    for (int gx = zgx - 1; gx <= zgx + 1; gx++) for (int gy = zgy - 1; gy <= zgy + 1; gy++) {
      Structure st = structures.get(GameCity.gridKey(gx, gy));
      if ((st != null && isSolidToZombies(st.type)) || GameCity.isSolidCityTile(gx, gy)) pushPoint(false, z, gx, gy, rad);
    }
  }

  private void pushPoint(boolean isP, Zombie z, int gx, int gy, float rad) {
    float x = isP ? px : z.x, y = isP ? py : z.y;
    float minX = gx * GRID_SIZE, maxX = (gx + 1) * GRID_SIZE, minY = gy * GRID_SIZE, maxY = (gy + 1) * GRID_SIZE;
    float cx = Math.max(minX, Math.min(x, maxX)), cy = Math.max(minY, Math.min(y, maxY));
    float dx = x - cx, dy = y - cy, d2 = dx * dx + dy * dy;
    if (d2 < rad * rad) {
      if (d2 > 0.0001f) { float d = (float) Math.sqrt(d2); x = cx + (dx / d) * rad; y = cy + (dy / d) * rad; }
      else {
        float l = x - minX, r = maxX - x, t = y - minY, b = maxY - y, m = Math.min(Math.min(l, r), Math.min(t, b));
        if (m == l) x = minX - rad; else if (m == r) x = maxX + rad; else if (m == t) y = minY - rad; else y = maxY + rad;
      }
      if (isP) { px = x; py = y; } else { z.x = x; z.y = y; }
    }
  }

  public int[] getPreviewGridTarget() { return new int[]{(int) Math.floor((px + aimX * 20f) / GRID_SIZE), (int) Math.floor((py + aimY * 20f) / GRID_SIZE)}; }

  public boolean isPlacementValid(int gx, int gy) {
    if (structures.containsKey(GameCity.gridKey(gx, gy)) || GameCity.isSolidCityTile(gx, gy)) return false;
    float cx = (gx + 0.5f) * GRID_SIZE, cy = (gy + 0.5f) * GRID_SIZE;
    if (Math.abs(px - cx) < 10f && Math.abs(py - cy) < 10f) return false;
    int cell = 48, ctx = (int) Math.floor(cx / cell), cty = (int) Math.floor(cy / cell);
    for (int tx = ctx - 1; tx <= ctx + 1; tx++) for (int ty = cty - 1; ty <= cty + 1; ty++) {
      int hash = GameCity.cellHash(tx, ty);
      if (!GameCity.hasTreeAtCell(tx, ty, hash) || choppedTrees.containsKey(GameCity.gridKey(tx, ty))) continue;
      float trX = tx * cell + 12 + (hash % 24), trY = ty * cell + 12 + ((hash >> 5) % 24);
      if (Math.hypot(cx - trX, cy - trY) < 12f) return false;
    }
    for (Pond p : ponds) if (Math.hypot(cx - p.x, cy - p.y) < 15f) return false;
    return true;
  }

  public void handleBuildTap(float wX, float wY, GameAssets assets) {
    int tGx = (int) Math.floor(wX / GRID_SIZE), tGy = (int) Math.floor(wY / GRID_SIZE);
    long tKey = GameCity.gridKey(tGx, tGy);
    Structure ex = structures.get(tKey);
    if (ex != null) {
      int rw = COST_W[ex.type], rs = COST_S[ex.type]; wood += rw; stone += rs; structures.remove(tKey); assets.sfxFlags |= 8;
      floatingTexts.add(new FloatingText(wX, wY - 8f, "Refund +" + rw + "W +" + rs + "S", 0xffb3f0a8));
      return;
    }
    int[] tg = getPreviewGridTarget();
    int cw = COST_W[selectedStructure], cs = COST_S[selectedStructure];
    if (!isPlacementValid(tg[0], tg[1])) { floatingTexts.add(new FloatingText(px, py - 15f, "Blocked!", 0xffff6666)); return; }
    if (wood < cw || stone < cs) { floatingTexts.add(new FloatingText(px, py - 15f, "Need " + cw + "W " + cs + "S", 0xffff6666)); return; }
    wood -= cw; stone -= cs; structures.put(GameCity.gridKey(tg[0], tg[1]), new Structure(tg[0], tg[1], selectedStructure));
    assets.sfxFlags |= 8; shakeTimer = 0.08f; shakeIntensity = 1.0f;
    floatingTexts.add(new FloatingText((tg[0] + 0.5f) * GRID_SIZE, tg[1] * GRID_SIZE - 4f, ST_NAMES[selectedStructure], 0xff9ef58e));
  }

  public void tryCraftUpgrade(int i, GameAssets assets) {
    if (i == 0 && batLevel < 4 && wood >= 4 && stone >= 2) { wood -= 4; stone -= 2; batLevel++; batDamage++; assets.sfxFlags |= 8; floatingTexts.add(new FloatingText(px, py - 15f, "Bat Lv." + batLevel + "!", 0xffffd859)); }
    else if (i == 1 && reachLevel < 3 && wood >= 3 && stone >= 3) { wood -= 3; stone -= 3; reachLevel++; assets.sfxFlags |= 8; floatingTexts.add(new FloatingText(px, py - 15f, "Reach Lv." + reachLevel + "!", 0xffffd859)); }
    else if (i == 2 && health < 100 && wood >= 2 && stone >= 1) { wood -= 2; stone -= 1; health = Math.min(100, health + 35); assets.sfxFlags |= 8; floatingTexts.add(new FloatingText(px, py - 15f, "+35 Health", 0xff7ae070)); }
    else if (i == 3 && (hunger < 100 || thirst < 100) && wood >= 2 && stone >= 2) { wood -= 2; stone -= 2; hunger = Math.min(100, hunger + 35); thirst = Math.min(100, thirst + 35); assets.sfxFlags |= 8; floatingTexts.add(new FloatingText(px, py - 15f, "+35 Food & Water", 0xff70d8ff)); }
  }

  public void triggerAttack(GameAssets assets) {
    hasAttacked = true; swingTimer = SWING_DURATION; assets.sfxFlags |= 1;
    float rng = 32f + (reachLevel - 1) * 7f, kf = 135f + (reachLevel - 1) * 40f;
    int hits = 0;
    for (Zombie z : zombies) {
      if (!z.alive) continue;
      float dx = z.x - px, dy = z.y - py, d = (float) Math.hypot(dx, dy);
      if (d < rng) {
        hits++;
        float nx = (d > 0.01f) ? dx / d : (facingRight ? 1f : -1f), ny = (d > 0.01f) ? dy / d : 0f;
        damageZombie(z, batDamage, nx * kf, ny * kf, assets);
        if (hits >= 2) break;
      }
    }
    if (hits > 0) { assets.sfxFlags |= 2; shakeTimer = 0.10f; shakeIntensity = 1.5f; return; }
    int cell = 48, ptx = (int) Math.floor(px / cell), pty = (int) Math.floor(py / cell);
    for (int tx = ptx - 1; tx <= ptx + 1; tx++) for (int ty = pty - 1; ty <= pty + 1; ty++) {
      int hash = GameCity.cellHash(tx, ty);
      if (!GameCity.hasTreeAtCell(tx, ty, hash)) continue;
      long key = GameCity.gridKey(tx, ty);
      if (choppedTrees.containsKey(key)) continue;
      float trX = tx * cell + 12 + (hash % 24), trY = ty * cell + 12 + ((hash >> 5) % 24);
      if (Math.hypot(trX - px, trY - py) < 25f) {
        choppedTrees.put(key, 25f); wood++; assets.sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.1f;
        floatingTexts.add(new FloatingText(trX, trY - 12f, "+1 Wood", 0xffe6ba7a)); return;
      }
    }
  }
}
