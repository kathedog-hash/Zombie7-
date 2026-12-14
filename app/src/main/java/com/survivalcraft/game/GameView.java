package com.survivalcraft.game;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class GameView extends View {

  private static final float VIRTUAL_HEIGHT = 270f, SWING_DURATION = 0.22f, GRID_SIZE = 16f;
  private static final int STATE_MENU = 0, STATE_PLAYING = 1;
  private static final int ST_WOOD = 0, ST_STONE = 1, ST_GATE = 2, ST_FIRE = 3, ST_SPIKE = 4, ST_TOWER = 5;
  private static final int[] COST_W = {2, 0, 3, 4, 2, 8}, COST_S = {0, 2, 1, 2, 1, 6};
  private static final String[] ST_NAMES = {"Wood Wall", "Stone Wall", "Player Gate", "Campfire", "Spike Trap", "Watchtower"};
  private static final String[] TRACK_NAMES = {"1. Ruined Dusk", "2. Soft Rain", "3. Hollow Pines", "4. Warm Ember"};

  private final SharedPreferences prefs;
  private final Paint spritePaint = new Paint(), flashPaint = new Paint(), hurtPaint = new Paint();
  private final Paint uiPaint = new Paint(Paint.ANTI_ALIAS_FLAG), shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Random random = new Random(7);

  private final Bitmap[] grassTiles = new Bitmap[6], roadTiles = new Bitmap[2], campfireBmps = new Bitmap[2];
  private final Bitmap[] playerRight = new Bitmap[2], playerLeft = new Bitmap[2];
  private final Bitmap[][] zombieRight = new Bitmap[3][2], zombieLeft = new Bitmap[3][2];
  private Bitmap sidewalkBmp, ruinWallBmp, rubbleBmp, wreckedCarBmp, streetlampBmp;
  private Bitmap pineTreeBmp, oakTreeBmp, stumpBmp, logBmp, rockBmp;
  private Bitmap pondFullBmp, pondDryBmp, berryBushRipeBmp, berryBushBareBmp, foodDropBmp;
  private Bitmap woodWallBmp, stoneWallBmp, gateClosedBmp, gateOpenBmp, spikeTrapBmp, towerBmp;
  private Bitmap iconHeart, iconHunger, iconThirst, iconGear;

  private volatile int gameState = STATE_MENU;
  private float menuPanTime = 0f, px = 0f, py = 0f, cameraX = 0f, cameraY = 0f;
  private boolean facingRight = true;
  private float aimX = 1f, aimY = 0f, walkCycle = 0f, swingTimer = 0f;
  private float playerHurtFlash = 0f, drinkCooldown = 0f, campfireHealTimer = 0f, shakeTimer = 0f, shakeIntensity = 0f, dayTime = 0.15f;
  private boolean hasMoved = false, hasAttacked = false, hintDismissed = false;
  private float hintFadeTimer = 1.0f;
  private boolean settingsOpen = false, craftOpen = false, buildMode = false;
  private int selectedStructure = ST_WOOD, draggingSlider = 0;

  private final RectF playBtnRect = new RectF(), restartBtnRect = new RectF(), settingsBtnRect = new RectF();
  private final RectF buildBtnRect = new RectF(), craftBtnRect = new RectF(), minimapRect = new RectF(), hintRect = new RectF();
  private final Path minimapClip = new Path();
  private final RectF[] buildSlotRects = {new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
  private final RectF modalRect = new RectF(), modalCloseRect = new RectF();
  private final RectF musicSliderRect = new RectF(), sfxSliderRect = new RectF(), muteToggleRect = new RectF();
  private final RectF trackPrevRect = new RectF(), trackNextRect = new RectF(), autoCycleRect = new RectF();
  private final RectF[] craftItemRects = {new RectF(), new RectF(), new RectF(), new RectF()};

  private int movePointerId = -1;
  private float joyX = 0f, joyY = 0f;
  private boolean moving = false;

  private volatile int health = 100;
  private int hunger = 100, thirst = 100, wood = 0, stone = 0, kills = 0, bestKills = 0;
  private boolean newBestThisRun = false;
  private int batDamage = 1, batLevel = 1, reachLevel = 1;
  private float hungerDrainTimer = 0f, thirstDrainTimer = 0f, starveDrainTimer = 0f;
  private float survivalSeconds = 0f, spawnTimer = 0f, resourceRespawnTimer = 0f;
  private long lastFrameNs = 0L;

  private volatile boolean musicMuted = false, autoCycle = true, viewVisible = true, audioRunning = false;
  private volatile float musicVolume = 0.70f, sfxVolume = 0.80f;
  private volatile int currentTrack = 0, sfxFlags = 0;
  private Thread audioThread;

  private final ArrayList<Zombie> zombies = new ArrayList<>();
  private final ArrayList<Resource> resources = new ArrayList<>();
  private final ArrayList<Pond> ponds = new ArrayList<>();
  private final ArrayList<BerryBush> berryBushes = new ArrayList<>();
  private final ArrayList<FoodDrop> foodDrops = new ArrayList<>();
  private final ArrayList<TowerBolt> bolts = new ArrayList<>();
  private final ArrayList<FloatingText> floatingTexts = new ArrayList<>();
  private final HashMap<Long, Float> choppedTrees = new HashMap<>();
  private final HashMap<Long, Structure> structures = new HashMap<>();
  private final ArrayList<DrawItem> drawList = new ArrayList<>();
  private final Rect srcRect = new Rect();
  private final RectF dstRect = new RectF();

  private static class Zombie {
    float x, y, vx, vy, speed, attackCooldown, spikeCooldown, hitFlash, animOffset;
    int variant, hp, damage;
    boolean alive = true, facingRight = true;
    Zombie(float x, float y, int v, float anim) {
      this.x = x; this.y = y; this.variant = v; this.animOffset = anim;
      if (v == 1) { hp = 1; speed = 41f; damage = 6; }
      else if (v == 2) { hp = 4; speed = 19f; damage = 13; }
      else { hp = 2; speed = 27f; damage = 8; }
    }
  }
  private static class Resource { float x, y; int type; Resource(float x, float y, int t) { this.x = x; this.y = y; this.type = t; } }
  private static class Pond { float x, y, refillTimer; int sipsLeft = 3; Pond(float x, float y) { this.x = x; this.y = y; } }
  private static class BerryBush { float x, y, regrowTimer; boolean ripe = true; BerryBush(float x, float y) { this.x = x; this.y = y; } }
  private static class FoodDrop { float x, y, life = 45f; FoodDrop(float x, float y) { this.x = x; this.y = y; } }
  private static class TowerBolt { float x, y, vx, vy, life = 0.8f; TowerBolt(float x, float y, float vx, float vy) { this.x = x; this.y = y; this.vx = vx; this.vy = vy; } }
  private static class Structure { int gx, gy, type; float fireTimer = 0.5f; Structure(int gx, int gy, int t) { this.gx = gx; this.gy = gy; this.type = t; } }
  private static class FloatingText { float x, y, timer = 0.95f; String text; int color; FloatingText(float x, float y, String t, int c) { this.x = x; this.y = y; this.text = t; this.color = c; } }
  private static class DrawItem {
    float sortY, drawX, drawY, drawW, drawH, shadowX, shadowY, shadowRx, shadowRy;
    boolean drawShadow = true, isPlayer, flashWhite, flashRed;
    Bitmap bmp;
  }

  private final Comparator<DrawItem> ySorter = new Comparator<DrawItem>() {
    @Override public int compare(DrawItem a, DrawItem b) { return Float.compare(a.sortY, b.sortY); }
  };

  public GameView(Context c) {
    super(c);
    setFocusable(true);
    prefs = c.getSharedPreferences("survivalcraft_prefs", Context.MODE_PRIVATE);
    bestKills = prefs.getInt("best_kills", 0);
    spritePaint.setFilterBitmap(false); spritePaint.setDither(false); spritePaint.setAntiAlias(false);
    flashPaint.setFilterBitmap(false); flashPaint.setColorFilter(new PorterDuffColorFilter(0xffffffff, PorterDuff.Mode.SRC_ATOP));
    hurtPaint.setFilterBitmap(false); hurtPaint.setColorFilter(new PorterDuffColorFilter(0xffff3b3b, PorterDuff.Mode.SRC_ATOP));
    shadowPaint.setColor(0x45000000);
    uiPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
    buildTiles();
    buildSprites();
    resetWorld();
  }

  private float getRightSafeMargin(float dp) {
    float insetR = 0f;
    if (Build.VERSION.SDK_INT >= 23) {
      WindowInsets wi = getRootWindowInsets();
      if (wi != null) insetR = wi.getSystemWindowInsetRight();
    }
    return Math.max(62f * dp, insetR + 12f * dp);
  }

  private void resetWorld() {
    px = 0f; py = 0f; health = 100; hunger = 100; thirst = 100;
    wood = 0; stone = 0; kills = 0; newBestThisRun = false;
    batDamage = 1; batLevel = 1; reachLevel = 1;
    facingRight = true; aimX = 1f; aimY = 0f;
    moving = false; movePointerId = -1; joyX = joyY = 0f;
    swingTimer = 0f; playerHurtFlash = 0f; drinkCooldown = 0f; campfireHealTimer = 0f;
    shakeTimer = 0f; dayTime = 0.15f;
    hungerDrainTimer = 0f; thirstDrainTimer = 0f; starveDrainTimer = 0f;
    survivalSeconds = 0f; spawnTimer = 0f; resourceRespawnTimer = 0f;
    buildMode = false; settingsOpen = false; craftOpen = false;
    hasMoved = false; hasAttacked = false; hintFadeTimer = 1.0f; hintDismissed = false;
    zombies.clear(); resources.clear(); ponds.clear(); berryBushes.clear();
    foodDrops.clear(); bolts.clear(); floatingTexts.clear(); choppedTrees.clear(); structures.clear();

    for (int i = 0; i < 24; i++) {
      float rx = random.nextInt(440) - 220, ry = random.nextInt(280) - 140;
      if (Math.hypot(rx, ry) < 28) rx += 40;
      if (!isSolidCityTile((int) Math.floor(rx / GRID_SIZE), (int) Math.floor(ry / GRID_SIZE)))
        resources.add(new Resource(rx, ry, i % 2));
    }
    spawnPondAtAngle(85f, 115f);
    for (int i = 0; i < 5; i++) spawnPondAtAngle(135f, 290f);
    spawnBushAtAngle(65f, 115f);
    spawnBushAtAngle(90f, 145f);
    for (int i = 0; i < 6; i++) spawnBushAtAngle(140f, 290f);
    for (int i = 0; i < 6; i++) spawnZombieNearPlayer(78f, 175f);
  }

  private void spawnPondAtAngle(float minD, float maxD) {
    for (int t = 0; t < 8; t++) {
      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);
      float x = px + (float) Math.cos(a) * d, y = py + (float) Math.sin(a) * d;
      if (!isCityTile((int) Math.floor(x / GRID_SIZE), (int) Math.floor(y / GRID_SIZE))) { ponds.add(new Pond(x, y)); return; }
    }
  }

  private void spawnBushAtAngle(float minD, float maxD) {
    for (int t = 0; t < 8; t++) {
      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);
      float x = px + (float) Math.cos(a) * d, y = py + (float) Math.sin(a) * d;
      if (!isSolidCityTile((int) Math.floor(x / GRID_SIZE), (int) Math.floor(y / GRID_SIZE))) { berryBushes.add(new BerryBush(x, y)); return; }
    }
  }

  private void spawnZombieNearPlayer(float minD, float maxD) {
    for (int attempt = 0; attempt < 14; attempt++) {
      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);
      float zx = px + (float) Math.cos(a) * d, zy = py + (float) Math.sin(a) * d;
      int gx = (int) Math.floor(zx / GRID_SIZE), gy = (int) Math.floor(zy / GRID_SIZE);
      if (isSolidCityTile(gx, gy) || structures.containsKey(gridKey(gx, gy))) continue;
      float roll = random.nextFloat();
      int v = (kills >= 5 && roll < 0.22f) ? 1 : (kills >= 10 && roll > 0.84f ? 2 : 0);
      zombies.add(new Zombie(zx, zy, v, random.nextFloat() * 10f));
      return;
    }
  }

  private static long gridKey(int gx, int gy) { return (((long) gx) << 32) | (gy & 0xffffffffL); }
  private static int cellHash(int tx, int ty) { return Math.abs((tx * 73856093) ^ (ty * 19349663) ^ 0x5bd1e995); }
  private static boolean isCitySector(int sx, int sy) {
    if (sx == 0 && sy == 0) return false;
    return (sx == 1 && sy == 0) || (sx == -1 && sy == 0) || (sx == 0 && sy == -1) || (cellHash(sx, sy) % 3 == 0);
  }
  private static boolean isCityTile(int gx, int gy) { return isCitySector((gx + 8) >> 4, (gy + 8) >> 4); }
  private static boolean isCityRoad(int lx, int ly) { return lx == 6 || lx == 7 || ly == 7 || ly == 8; }
  private static boolean isCitySidewalk(int lx, int ly) { return !isCityRoad(lx, ly) && (lx == 5 || lx == 8 || ly == 6 || ly == 9); }
  private static boolean isCityBuildingTile(int gx, int gy) {
    if (!isCityTile(gx, gy)) return false;
    int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
    return (lx >= 1 && lx <= 3 && ly >= 2 && ly <= 4) || (lx >= 10 && lx <= 13 && ly >= 2 && ly <= 4)
        || (lx >= 1 && lx <= 3 && ly >= 11 && ly <= 13) || (lx >= 10 && lx <= 13 && ly >= 11 && ly <= 13);
  }
  private static boolean isWreckedCarTile(int gx, int gy) {
    if (!isCityTile(gx, gy)) return false;
    int sx = (gx + 8) >> 4, sy = (gy + 8) >> 4, lx = (gx + 8) & 15, ly = (gy + 8) & 15, h = cellHash(sx, sy);
    return (lx == 6 && ly == (2 + (h % 3))) || (ly == 7 && lx == (11 + ((h >> 3) % 3)));
  }
  private static boolean isStreetlampTile(int gx, int gy) {
    if (!isCityTile(gx, gy)) return false;
    int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
    return (lx == 5 && ly == 6) || (lx == 8 && ly == 9) || (lx == 5 && ly == 13) || (lx == 8 && ly == 2);
  }
  private static boolean isRubbleTile(int gx, int gy) {
    if (!isCityTile(gx, gy)) return false;
    int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
    if (isCityBuildingTile(gx, gy) || isWreckedCarTile(gx, gy) || isStreetlampTile(gx, gy) || isCityRoad(lx, ly)) return false;
    return (cellHash(gx, gy) % 13) == 0;
  }
  private static boolean isSolidCityTile(int gx, int gy) { return isCityBuildingTile(gx, gy) || isWreckedCarTile(gx, gy) || isRubbleTile(gx, gy); }
  private static boolean isSolidToZombies(int t) { return t == ST_WOOD || t == ST_STONE || t == ST_GATE || t == ST_TOWER; }
  private static boolean isSolidToPlayer(int t) { return t == ST_WOOD || t == ST_STONE || t == ST_TOWER; }
  private static boolean hasTreeAtCell(int tx, int ty, int hash) {
    if (Math.abs(tx) <= 1 && Math.abs(ty) <= 1) return false;
    if (isCityTile((tx * 48 + 12 + (hash % 24)) >> 4, (ty * 48 + 12 + ((hash >> 5) % 24)) >> 4)) return false;
    return (hash % 9) == 0;
  }

  @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); viewVisible = (getVisibility() == VISIBLE); startAudio(); }
  @Override protected void onDetachedFromWindow() { stopAudio(); super.onDetachedFromWindow(); }
  @Override protected void onWindowVisibilityChanged(int v) { super.onWindowVisibilityChanged(v); viewVisible = (v == VISIBLE); }

  @Override protected void onDraw(Canvas c) {
    super.onDraw(c);
    int w = getWidth(), h = getHeight();
    if (w <= 0 || h <= 0) return;
    long nowNs = System.nanoTime();
    float dt = (lastFrameNs == 0L) ? 0.016f : (nowNs - lastFrameNs) / 1_000_000_000f;
    lastFrameNs = nowNs;
    if (dt > 0.05f) dt = 0.05f;

    float dp = getResources().getDisplayMetrics().density, rSafe = getRightSafeMargin(dp);
    float worldScale = h / VIRTUAL_HEIGHT, viewW = w / worldScale, viewH = VIRTUAL_HEIGHT;

    if (gameState == STATE_MENU) {
      menuPanTime += dt;
      cameraX = 140f + (float) Math.sin(menuPanTime * 0.25) * 90f - viewW / 2f;
      cameraY = (float) Math.cos(menuPanTime * 0.18) * 55f - viewH / 2f;
      c.drawColor(0xff678d44);
      c.save(); c.scale(worldScale, worldScale);
      drawGround(c, viewW, viewH);
      drawList.clear(); collectVisibleTrees(viewW, viewH); collectVisibleCityProps(viewW, viewH);
      drawSortedEntities(c);
      c.restore();
      drawStartScreen(c, w, h, dp, rSafe);
      if (settingsOpen) drawSettingsModal(c, w, h, dp);
    } else {
      if (!settingsOpen && !craftOpen) updateGame(dt);
      float sx = (shakeTimer > 0f) ? (random.nextFloat() * 2f - 1f) * shakeIntensity : 0f;
      float sy = (shakeTimer > 0f) ? (random.nextFloat() * 2f - 1f) * shakeIntensity : 0f;
      cameraX = px - viewW / 2f + sx; cameraY = py - viewH / 2f + sy;

      c.drawColor(0xff678d44);
      c.save(); c.scale(worldScale, worldScale);
      drawGround(c, viewW, viewH);
      prepareAndDrawEntities(c, viewW, viewH);
      drawBolts(c);
      if (buildMode && health > 0) drawBuildPreview(c);
      drawFloatingTexts(c);
      c.restore();

      drawDayNightOverlay(c, worldScale, viewW, viewH);
      if (playerHurtFlash > 0f) c.drawColor(((int) (Math.min(1f, playerHurtFlash / 0.25f) * 85f) << 24) | 0xff2222);

      drawHud(c, dp);
      drawMinimap(c, w, dp, rSafe);
      drawBottomButtons(c, w, h, dp, rSafe);
      if (buildMode && health > 0) drawBuildToolbar(c, h, dp);

      if (health <= 0) drawGameOverOverlay(c, w, h, dp);
      else if (settingsOpen) drawSettingsModal(c, w, h, dp);
      else if (craftOpen) drawCraftModal(c, w, h, dp);
    }
    postInvalidateOnAnimation();
  }

  private void drawGround(Canvas c, float viewW, float viewH) {
    int tile = 16, sX = (int) Math.floor(cameraX / tile) - 1, eX = sX + (int) Math.ceil(viewW / tile) + 3;
    int sY = (int) Math.floor(cameraY / tile) - 1, eY = sY + (int) Math.ceil(viewH / tile) + 3;
    for (int tx = sX; tx < eX; tx++) for (int ty = sY; ty < eY; ty++) {
      Bitmap b;
      if (isCityTile(tx, ty)) {
        int lx = (tx + 8) & 15, ly = (ty + 8) & 15;
        if (isCityRoad(lx, ly)) b = ((lx == 6 && ly % 2 == 0) || (ly == 7 && tx % 2 == 0)) ? roadTiles[1] : roadTiles[0];
        else if (isCitySidewalk(lx, ly)) b = sidewalkBmp;
        else b = grassTiles[(cellHash(tx, ty) % 3 == 0) ? 4 : 1];
      } else {
        int m = cellHash(tx, ty) % 24;
        b = grassTiles[(m < 10) ? 0 : (m < 16 ? 1 : (m < 20 ? 2 : (m < 22 ? 3 : (m == 22 ? 4 : 5))))];
      }
      srcRect.set(0, 0, b.getWidth(), b.getHeight());
      dstRect.set(tx * tile - cameraX, ty * tile - cameraY, (tx + 1) * tile - cameraX, (ty + 1) * tile - cameraY);
      c.drawBitmap(b, srcRect, dstRect, spritePaint);
    }
  }

  private void collectVisibleTrees(float viewW, float viewH) {
    int cell = 48, sX = (int) Math.floor((cameraX - 32) / cell), eX = (int) Math.floor((cameraX + viewW + 32) / cell);
    int sY = (int) Math.floor((cameraY - 32) / cell), eY = (int) Math.floor((cameraY + viewH + 40) / cell);
    for (int tx = sX; tx <= eX; tx++) for (int ty = sY; ty <= eY; ty++) {
      int hash = cellHash(tx, ty);
      if (!hasTreeAtCell(tx, ty, hash)) continue;
      float wX = tx * cell + 12 + (hash % 24), wY = ty * cell + 12 + ((hash >> 5) % 24);
      boolean chop = choppedTrees.containsKey(gridKey(tx, ty));
      Bitmap bmp = chop ? stumpBmp : (((hash >> 9) % 3) == 0 ? oakTreeBmp : pineTreeBmp);
      addSpriteItem(bmp, wY, wX - cameraX, wY - cameraY, chop ? 4.5f : 6.5f, chop ? 1.8f : 2.5f, false, false);
    }
  }

  private void collectVisibleCityProps(float viewW, float viewH) {
    int sX = (int) Math.floor((cameraX - 24) / GRID_SIZE), eX = (int) Math.floor((cameraX + viewW + 24) / GRID_SIZE);
    int sY = (int) Math.floor((cameraY - 24) / GRID_SIZE), eY = (int) Math.floor((cameraY + viewH + 32) / GRID_SIZE);
    for (int gx = sX; gx <= eX; gx++) for (int gy = sY; gy <= eY; gy++) {
      if (!isCityTile(gx, gy)) continue;
      float sx = gx * GRID_SIZE - cameraX, sy = gy * GRID_SIZE - cameraY, wY = (gy + 1f) * GRID_SIZE;
      if (isCityBuildingTile(gx, gy)) {
        DrawItem it = new DrawItem();
        it.bmp = ruinWallBmp; it.sortY = wY; it.drawW = it.bmp.getWidth(); it.drawH = it.bmp.getHeight();
        it.drawX = sx; it.drawY = wY - it.drawH - cameraY; it.drawShadow = false; drawList.add(it);
      } else if (isWreckedCarTile(gx, gy)) addSpriteItem(wreckedCarBmp, wY - 1f, sx + 8f, sy + 14f, 8f, 3f, false, false);
      else if (isStreetlampTile(gx, gy)) addSpriteItem(streetlampBmp, wY - 2f, sx + 8f, sy + 13f, 3f, 1.5f, false, false);
      else if (isRubbleTile(gx, gy)) addSpriteItem(rubbleBmp, wY - 2f, sx + 8f, sy + 13f, 6f, 2.2f, false, false);
    }
  }

  private void prepareAndDrawEntities(Canvas c, float viewW, float viewH) {
    for (Pond p : ponds) {
      float sx = p.x - cameraX, sy = p.y - came
