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
import android.view.MotionEvent;
import android.view.View;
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
  private static final int STRUCT_WOOD_WALL = 0, STRUCT_STONE_WALL = 1, STRUCT_GATE = 2, STRUCT_CAMPFIRE = 3;
  private static final int[] STRUCT_COST_WOOD = {2, 0, 3, 4}, STRUCT_COST_STONE = {0, 2, 1, 2};
  private static final String[] STRUCT_NAMES = {"Wood Wall", "Stone Wall", "Player Gate", "Campfire"};
  private static final String[] TRACK_NAMES = {
      "1. Moss & Mist", "2. Pine Hollow", "3. Ember Watch",
      "4. Pale Moon", "5. Quiet Rain", "6. Dawn Clearing"
  };

  private final SharedPreferences prefs;
  private final Paint spritePaint = new Paint(), flashPaint = new Paint(), hurtSpritePaint = new Paint();
  private final Paint uiPaint = new Paint(Paint.ANTI_ALIAS_FLAG), shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Random random = new Random(7);

  private final Bitmap[] grassTiles = new Bitmap[6];
  private Bitmap pineTreeBmp, oakTreeBmp, stumpBmp, logBmp, rockBmp;
  private Bitmap pondFullBmp, pondDryBmp, berryBushRipeBmp, berryBushBareBmp, foodDropBmp;
  private Bitmap woodWallBmp, stoneWallBmp, gateClosedBmp, gateOpenBmp;
  private Bitmap[] campfireBmps = new Bitmap[2], playerRight = new Bitmap[2], playerLeft = new Bitmap[2];
  private Bitmap[][] zombieRight = new Bitmap[3][2], zombieLeft = new Bitmap[3][2];
  private Bitmap iconHeart, iconHunger, iconThirst, iconGear;

  private volatile int gameState = STATE_MENU;
  private float menuPanTime = 0f, px = 0f, py = 0f, cameraX = 0f, cameraY = 0f;
  private boolean facingRight = true;
  private float aimX = 1f, aimY = 0f, walkCycle = 0f, swingTimer = 0f, swingBaseAngle = 0f;
  private float playerHurtFlash = 0f, drinkCooldown = 0f, campfireHealTimer = 0f, shakeTimer = 0f, shakeIntensity = 0f, dayTime = 0.15f;

  private boolean hasMoved = false, hasAttacked = false, hintDismissed = false;
  private float hintFadeTimer = 1.0f;
  private boolean settingsOpen = false, craftOpen = false, buildMode = false;
  private int selectedStructure = STRUCT_WOOD_WALL, draggingSlider = 0;

  private final RectF playBtnRect = new RectF(), restartBtnRect = new RectF(), settingsBtnRect = new RectF();
  private final RectF buildBtnRect = new RectF(), craftBtnRect = new RectF(), minimapRect = new RectF(), hintRect = new RectF();
  private final Path minimapClip = new Path();
  private final RectF[] buildSlotRects = {new RectF(), new RectF(), new RectF(), new RectF()};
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
  private final ArrayList<FloatingText> floatingTexts = new ArrayList<>();
  private final HashMap<Long, Float> choppedTrees = new HashMap<>();
  private final HashMap<Long, Structure> structures = new HashMap<>();
  private final ArrayList<DrawItem> drawList = new ArrayList<>();
  private final Rect srcRect = new Rect();
  private final RectF dstRect = new RectF();

  private static final int BFS_RADIUS = 20, BFS_SPAN = BFS_RADIUS * 2 + 1;
  private final boolean[] bfsVisited = new boolean[BFS_SPAN * BFS_SPAN];
  private final int[] bfsQx = new int[BFS_SPAN * BFS_SPAN], bfsQy = new int[BFS_SPAN * BFS_SPAN];

  private static class Zombie {
    float x, y, vx, vy, speed, attackCooldown, hitFlash, animOffset;
    int variant, hp, damage;
    boolean alive = true, facingRight = true;
    Zombie(float x, float y, int variant, float animOffset) {
      this.x = x; this.y = y; this.variant = variant; this.animOffset = animOffset;
      if (variant == 1) { hp = 1; speed = 41f; damage = 6; }
      else if (variant == 2) { hp = 4; speed = 19f; damage = 13; }
      else { hp = 2; speed = 27f; damage = 8; }
    }
  }
  private static class Resource {
    float x, y; int type;
    Resource(float x, float y, int type) { this.x = x; this.y = y; this.type = type; }
  }
  private static class Pond {
    float x, y, refillTimer; int sipsLeft = 3;
    Pond(float x, float y) { this.x = x; this.y = y; }
  }
  private static class BerryBush {
    float x, y, regrowTimer; boolean ripe = true;
    BerryBush(float x, float y) { this.x = x; this.y = y; }
  }
  private static class FoodDrop {
    float x, y, life = 45f;
    FoodDrop(float x, float y) { this.x = x; this.y = y; }
  }
  private static class Structure {
    int gx, gy, type;
    Structure(int gx, int gy, int type) { this.gx = gx; this.gy = gy; this.type = type; }
  }
  private static class FloatingText {
    float x, y, timer = 0.95f; String text; int color;
    FloatingText(float x, float y, String text, int color) { this.x = x; this.y = y; this.text = text; this.color = color; }
  }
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
    hurtSpritePaint.setFilterBitmap(false); hurtSpritePaint.setColorFilter(new PorterDuffColorFilter(0xffff3b3b, PorterDuff.Mode.SRC_ATOP));
    shadowPaint.setColor(0x45000000);
    uiPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
    buildSprites();
    resetWorld();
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
    foodDrops.clear(); floatingTexts.clear(); choppedTrees.clear(); structures.clear();

    for (int i = 0; i < 24; i++) {
      float rx = random.nextInt(440) - 220, ry = random.nextInt(280) - 140;
      if (Math.hypot(rx, ry) < 28) rx += 40;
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
    double a = random.nextDouble() * Math.PI * 2.0;
    float d = minD + random.nextFloat() * (maxD - minD);
    ponds.add(new Pond(px + (float) Math.cos(a) * d, py + (float) Math.sin(a) * d));
  }

  private void spawnBushAtAngle(float minD, float maxD) {
    double a = random.nextDouble() * Math.PI * 2.0;
    float d = minD + random.nextFloat() * (maxD - minD);
    berryBushes.add(new BerryBush(px + (float) Math.cos(a) * d, py + (float) Math.sin(a) * d));
  }

  private void spawnZombieNearPlayer(float minD, float maxD) {
    for (int attempt = 0; attempt < 12; attempt++) {
      double a = random.nextDouble() * Math.PI * 2.0;
      float d = minD + random.nextFloat() * (maxD - minD);
      float zx = px + (float) (Math.cos(a) * d), zy = py + (float) (Math.sin(a) * d);
      int gx = (int) Math.floor(zx / GRID_SIZE), gy = (int) Math.floor(zy / GRID_SIZE);
      if (structures.containsKey(gridKey(gx, gy)) || isInsidePlayerEnclosure(gx, gy)) continue;
      float roll = random.nextFloat();
      int v = (kills >= 5 && roll < 0.22f) ? 1 : (kills >= 10 && roll > 0.84f ? 2 : 0);
      zombies.add(new Zombie(zx, zy, v, random.nextFloat() * 10f));
      return;
    }
  }

  private boolean isInsidePlayerEnclosure(int startGx, int startGy) {
    if (structures.isEmpty()) return false;
    int minX = startGx - BFS_RADIUS, minY = startGy - BFS_RADIUS;
    for (int i = 0; i < bfsVisited.length; i++) bfsVisited[i] = false;
    int head = 0, tail = 0;
    bfsVisited[BFS_RADIUS * BFS_SPAN + BFS_RADIUS] = true;
    bfsQx[tail] = startGx; bfsQy[tail++] = startGy;
    while (head < tail) {
      int cx = bfsQx[head], cy = bfsQy[head++];
      if (cx <= minX || cx >= minX + BFS_SPAN - 1 || cy <= minY || cy >= minY + BFS_SPAN - 1) return false;
      for (int d = 0; d < 4; d++) {
        int nx = cx + (d == 0 ? 1 : (d == 1 ? -1 : 0));
        int ny = cy + (d == 2 ? 1 : (d == 3 ? -1 : 0));
        int idx = (ny - minY) * BFS_SPAN + (nx - minX);
        if (bfsVisited[idx]) continue;
        Structure st = structures.get(gridKey(nx, ny));
        if (st != null && isSolidToZombies(st.type)) continue;
        bfsVisited[idx] = true;
        bfsQx[tail] = nx; bfsQy[tail++] = ny;
      }
    }
    return true;
  }

  private static boolean isSolidToZombies(int t) {
    return t == STRUCT_WOOD_WALL || t == STRUCT_STONE_WALL || t == STRUCT_GATE;
  }

  @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); viewVisible = (getVisibility() == VISIBLE); startAudioThread(); }
  @Override protected void onDetachedFromWindow() { stopAudioThread(); super.onDetachedFromWindow(); }
  @Override protected void onWindowVisibilityChanged(int v) { super.onWindowVisibilityChanged(v); viewVisible = (v == VISIBLE); }

  @Override protected void onDraw(Canvas c) {
    super.onDraw(c);
    int w = getWidth(), h = getHeight();
    if (w <= 0 || h <= 0) return;
    long nowNs = System.nanoTime();
    float dt = (lastFrameNs == 0L) ? 0.016f : (nowNs - lastFrameNs) / 1_000_000_000f;
    lastFrameNs = nowNs;
    if (dt > 0.05f) dt = 0.05f;

    float worldScale = h / VIRTUAL_HEIGHT, viewW = w / worldScale, viewH = VIRTUAL_HEIGHT;
    if (gameState == STATE_MENU) {
      menuPanTime += dt;
      cameraX = (float) Math.sin(menuPanTime * 0.25) * 90f - viewW / 2f;
      cameraY = (float) Math.cos(menuPanTime * 0.18) * 55f - viewH / 2f;
      c.drawColor(0xff678d44);
      c.save(); c.scale(worldScale, worldScale);
      drawGround(c, viewW, viewH); drawMenuScenery(c, viewW, viewH);
      c.restore();
      drawStartScreen(c, w, h);
      if (settingsOpen) drawSettingsModal(c, w, h);
    } else {
      if (!settingsOpen && !craftOpen) updateGame(dt);
      float sx = (shakeTimer > 0f) ? (random.nextFloat() * 2f - 1f) * shakeIntensity : 0f;
      float sy = (shakeTimer > 0f) ? (random.nextFloat() * 2f - 1f) * shakeIntensity : 0f;
      cameraX = px - viewW / 2f + sx; cameraY = py - viewH / 2f + sy;
      c.drawColor(0xff678d44);
      c.save(); c.scale(worldScale, worldScale);
      drawGround(c, viewW, viewH);
      prepareAndDrawEntities(c, viewW, viewH);
      if (buildMode && health > 0) drawBuildPreview(c);
      drawFloatingTexts(c);
      c.restore();
      drawDayNightOverlay(c, w, h, worldScale);
      if (playerHurtFlash > 0f) c.drawColor(((int) (Math.min(1f, playerHurtFlash / 0.25f) * 85f) << 24) | 0xff2222);
      drawHud(c, w, h); drawMinimap(c, w, h); drawBottomRightButtons(c, w, h);
      if (buildMode && health > 0) drawBuildToolbar(c, w, h);
      if (health <= 0) drawGameOverOverlay(c, w, h);
      else if (settingsOpen) drawSettingsModal(c, w, h);
      else if (craftOpen) drawCraftModal(c, w, h);
    }
    postInvalidateOnAnimation();
  }

  private void drawDayNightOverlay(Canvas c, int w, int h, float worldScale) {
    int tint = 0;
    if (dayTime >= 0.55f && dayTime < 0.68f) tint = ((int) (((dayTime - 0.55f) / 0.13f) * 42f) << 24) | 0xc86428;
    else if (dayTime >= 0.68f && dayTime < 0.88f) tint = ((int) (35f + Math.sin(((dayTime - 0.68f) / 0.20f) * Math.PI) * 48f) << 24) | 0x0b1738;
    else if (dayTime >= 0.88f) tint = ((int) ((1f - (dayTime - 0.88f) / 0.12f) * 35f) << 24) | 0x1a284a;
    if (tint != 0) c.drawColor(tint);
    if (dayTime >= 0.55f) {
      for (Structure st : structures.values()) {
        if (st.type != STRUCT_CAMPFIRE) continue;
        float cx = ((st.gx + 0.5f) * GRID_SIZE - cameraX) * worldScale;
        float cy = ((st.gy + 0.5f) * GRID_SIZE - cameraY) * worldScale;
        float r = 42f * worldScale;
        uiPaint.setColor(0x28ffb84d); c.drawCircle(cx, cy, r, uiPaint);
        uiPaint.setColor(0x22ff9233); c.drawCircle(cx, cy, r * 0.55f, uiPaint);
      }
    }
  }

  private void drawMenuScenery(Canvas c, float viewW, float viewH) {
    drawList.clear(); collectVisibleTrees(viewW, viewH); Collections.sort(drawList, ySorter);
    for (DrawItem it : drawList) {
      if (!it.drawShadow) continue;
      dstRect.set(it.shadowX - it.shadowRx, it.shadowY - it.shadowRy, it.shadowX + it.shadowRx, it.shadowY + it.shadowRy);
      c.drawOval(dstRect, shadowPaint);
    }
    for (DrawItem it : drawList) {
      srcRect.set(0, 0, it.bmp.getWidth(), it.bmp.getHeight());
      dstRect.set(it.drawX, it.drawY, it.drawX + it.drawW, it.drawY + it.drawH);
      c.drawBitmap(it.bmp, srcRect, dstRect, spritePaint);
    }
  }

  private void drawStartScreen(Canvas c, int w, int h) {
    float dp = getResources().getDisplayMetrics().density;
    uiPaint.setColor(0x7a0c120d); c.drawRect(0, 0, w, h, uiPaint);
    drawSettingsButton(c, dp, w - 48f * dp, 12f * dp, 36f * dp, 32f * dp);
    float cW = Math.min(w - 40f * dp, 440f * dp), cH = Math.min(h - 32f * dp, 265f * dp);
    float cL = (w - cW) / 2f, cT = (h - cH) / 2f;
    drawPanelBox(c, dp, new RectF(cL, cT, cL + cW, cT + cH), 0xe8242b36, 0xff4c586e, 9f);
    uiPaint.setTextAlign(Paint.Align.CENTER);
    uiPaint.setTextSize(27f * dp); drawShadowTextCol(c, "SURVIVALCRAFT", w / 2f, cT + 42f * dp, dp, 0xff8ce06c);
    uiPaint.setTextSize(12f * dp);
    drawShadowTextCol(c, bestKills > 0 ? "ZOMBIE SURVIVAL   •   BEST KILLS: " + bestKills : "ZOMBIE OUTBREAK EDITION",
        w / 2f, cT + 62f * dp, dp, 0xffe8c266);
    float sc = 2.9f * dp, sprY = cT + 74f * dp;
    Bitmap pB = playerRight[0], zB = zombieLeft[0][0];
    srcRect.set(0, 0, pB.getWidth(), pB.getHeight());
    dstRect.set(w / 2f - 48f * dp, sprY, w / 2f - 48f * dp + pB.getWidth() * sc, sprY + pB.getHeight() * sc);
    c.drawBitmap(pB, srcRect, dstRect, spritePaint);
    srcRect.set(0, 0, zB.getWidth(), zB.getHeight());
    dstRect.set(w / 2f + 8f * dp, sprY, w / 2f + 8f * dp + zB.getWidth() * sc, sprY + zB.getHeight() * sc);
    c.drawBitmap(zB, srcRect, dstRect, spritePaint);
    uiPaint.setTextSize(10.5f * dp);
    drawShadowTextCol(c, "Build walls, gates & campfires  •  Craft upgrades  •  Survive!", w / 2f, cT + 148f * dp, dp, 0xffd5dde8);
    float bW = 180f * dp, bH = 44f * dp;
    playBtnRect.set(w / 2f - bW / 2f, cT + cH - bH - 20f * dp, w / 2f + bW / 2f, cT + cH - 20f * dp);
    drawGreenButton(c, dp, playBtnRect, "PLAY", 18f);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private void drawGameOverOverlay(Canvas c, int w, int h) {
    float dp = getResources().getDisplayMetrics().density;
    uiPaint.setColor(0x9a0b0d12); c.drawRect(0, 0, w, h, uiPaint);
    float cW = Math.min(w - 48f * dp, 350f * dp), cH = Math.min(h - 32f * dp, 226f * dp);
    float cL = (w - cW) / 2f, cT = (h - cH) / 2f;
    drawPanelBox(c, dp, new RectF(cL, cT, cL + cW, cT + cH), 0xf0242a35, 0xff5e4348, 9f);
    uiPaint.setTextAlign(Paint.Align.CENTER);
    uiPaint.setTextSize(26f * dp); drawShadowTextCol(c, "GAME OVER", w / 2f, cT + 38f * dp, dp, 0xfff05b5b);
    int sec = (int) survivalSeconds;
    uiPaint.setTextSize(14f * dp);
    drawShadowTextCol(c, String.format(Locale.US, "Kills: %d    •    Survived: %d:%02d", kills, sec / 60, sec % 60),
        w / 2f, cT + 72f * dp, dp, 0xffffffff);
    uiPaint.setTextSize(12.5f * dp);
    drawShadowTextCol(c, newBestThisRun ? "NEW BEST KILLS: " + bestKills + "!" : "Best Kills: " + bestKills + "   •   Wood: " + wood + "  Stone: " + stone,
        w / 2f, cT + 96f * dp, dp, newBestThisRun ? 0xffffd859 : 0xffd2dae6);
    float bW = 185f * dp, bH = 44f * dp;
    restartBtnRect.set(w / 2f - bW / 2f, cT + cH - bH - 22f * dp, w / 2f + bW / 2f, cT + cH - 22f * dp);
    drawGreenButton(c, dp, restartBtnRect, "RESTART", 16.5f);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private void drawSettingsModal(Canvas c, int w, int h) {
    float dp = getResources().getDisplayMetrics().density;
    uiPaint.setColor(0x99080b10); c.drawRect(0, 0, w, h, uiPaint);
    float mW = Math.min(w - 36f * dp, 370f * dp), mH = Math.min(h - 24f * dp, 268f * dp);
    float mL = (w - mW) / 2f, mT = (h - mH) / 2f;
    modalRect.set(mL, mT, mL + mW, mT + mH);
    drawPanelBox(c, dp, modalRect, 0xf5232934, 0xff526078, 9f);
    uiPaint.setTextSize(17f * dp); drawShadowTextCol(c, "AUDIO & SETTINGS", mL + 16f * dp, mT + 28f * dp, dp, 0xffffffff);
    modalCloseRect.set(mL + mW - 36f * dp, mT + 10f * dp, mL + mW - 10f * dp, mT + 34f * dp);
    drawSmallButton(c, dp, modalCloseRect, "✕", 0xff4b3236, 13f);
    float rowX = mL + 16f * dp, sX = mL + 116f * dp, sW = mW - 196f * dp;
    uiPaint.setTextSize(12f * dp);
    drawShadowText(c, "Music Vol", rowX, mT + 66f * dp, dp);
    musicSliderRect.set(sX, mT + 54f * dp, sX + sW, mT + 70f * dp);
    drawSlider(c, dp, musicSliderRect, musicMuted ? 0f : musicVolume, 0xff4ea3f5);
    muteToggleRect.set(sX + sW + 10f * dp, mT + 50f * dp, mL + mW - 14f * dp, mT + 74f * dp);
    drawSmallButton(c, dp, muteToggleRect, musicMuted ? "MUTED" : "ON", musicMuted ? 0xff6e3236 : 0xff366e3d, 10.5f);
    drawShadowText(c, "SFX Vol", rowX, mT + 104f * dp, dp);
    sfxSliderRect.set(sX, mT + 92f * dp, mL + mW - 16f * dp, mT + 108f * dp);
    drawSlider(c, dp, sfxSliderRect, sfxVolume, 0xffe6a945);
    drawShadowTextCol(c, "Ambient Track", rowX, mT + 142f * dp, dp, 0xffb8c7db);
    trackPrevRect.set(rowX, mT + 150f * dp, rowX + 38f * dp, mT + 180f * dp);
    trackNextRect.set(mL + mW - 54f * dp, mT + 150f * dp, mL + mW - 16f * dp, mT + 180f * dp);
    drawSmallButton(c, dp, trackPrevRect, "◀", 0xff323b4a, 13f);
    drawSmallButton(c, dp, trackNextRect, "▶", 0xff323b4a, 13f);
    RectF tBox = new RectF(trackPrevRect.right + 8f * dp, mT + 150f * dp, trackNextRect.left - 8f * dp, mT + 180f * dp);
    drawPanelBox(c, dp, tBox, 0xff181d26, 0xff3e485c, 5f);
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(12.5f * dp);
    drawShadowTextCol(c, TRACK_NAMES[currentTrack], tBox.centerX(), tBox.centerY() + 4.5f * dp, dp, 0xff9be687);
    uiPaint.setTextAlign(Paint.Align.LEFT);
    autoCycleRect.set(rowX, mT + 194f * dp, mL + mW - 16f * dp, mT + 224f * dp);
    drawSmallButton(c, dp, autoCycleRect, "Auto-Cycle Tracks: " + (autoCycle ? "ON" : "OFF"), autoCycle ? 0xff2f593b : 0xff323a48, 12f);
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(10.5f * dp);
    drawShadowTextCol(c, "Active gameplay is paused while this menu is open", modalRect.centerX(), mT + mH - 14f * dp, dp, 0xff9aa7ba);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private void drawCraftModal(Canvas c, int w, int h) {
    float dp = getResources().getDisplayMetrics().density;
    uiPaint.setColor(0x99080b10); c.drawRect(0, 0, w, h, uiPaint);
    float mW = Math.min(w - 36f * dp, 385f * dp), mH = Math.min(h - 24f * dp, 268f * dp);
    float mL = (w - mW) / 2f, mT = (h - mH) / 2f;
    modalRect.set(mL, mT, mL + mW, mT + mH);
    drawPanelBox(c, dp, modalRect, 0xf5232934, 0xff526078, 9f);
    uiPaint.setTextSize(16.5f * dp); drawShadowTextCol(c, "CRAFT & UPGRADES", mL + 16f * dp, mT + 27f * dp, dp, 0xffe8c266);
    uiPaint.setTextSize(11.5f * dp); drawShadowTextCol(c, "Wood: " + wood + "   Stone: " + stone, mL + 16f * dp, mT + 44f * dp, dp, 0xffd5dde8);
    modalCloseRect.set(mL + mW - 36f * dp, mT + 10f * dp, mL + mW - 10f * dp, mT + 34f * dp);
    drawSmallButton(c, dp, modalCloseRect, "✕", 0xff4b3236, 13f);

    String[] titles = {
        "Reinforced Bat (Lv." + batLevel + (batLevel >= 4 ? " MAX)" : ")"),
        "Heavy Swing Reach (Lv." + reachLevel + (reachLevel >= 3 ? " MAX)" : ")"),
        "Herbal Medkit (+35 Health)", "Survival Ration (+35 Food & Water)"
    };
    String[] descs = {
        "+1 Attack Damage   |   Cost: 4 Wood, 2 Stone",
        "Wider Swing + Knockback   |   Cost: 3 Wood, 3 Stone",
        "Instant Heal   |   Cost: 2 Wood, 1 Stone",
        "Refill Hunger & Thirst   |   Cost: 2 Wood, 2 Stone"
    };
    boolean[] ok = {
        batLevel < 4 && wood >= 4 && stone >= 2, reachLevel < 3 && wood >= 3 && stone >= 3,
        health < 100 && wood >= 2 && stone >= 1, (hunger < 100 || thirst < 100) && wood >= 2 && stone >= 2
    };
    float itemH = 44f * dp;
    for (int i = 0; i < 4; i++) {
      float y = mT + 54f * dp + i * (itemH + 6f * dp);
      craftItemRects[i].set(mL + 14f * dp, y, mL + mW - 14f * dp, y + itemH);
      drawPanelBox(c, dp, craftItemRects[i], ok[i] ? 0xff2b4730 : 0xff1e242e, ok[i] ? 0xff62ab60 : 0xff3b4454, 6f);
      uiPaint.setTextSize(12.5f * dp); drawShadowTextCol(c, titles[i], mL + 24f * dp, y + 17f * dp, dp, ok[i] ? 0xffffffff : 0xff98a2b0);
      uiPaint.setTextSize(10f * dp); drawShadowTextCol(c, descs[i], mL + 24f * dp, y + 34f * dp, dp, ok[i] ? 0xffb9ebb4 : 0xff7b8494);
    }
  }

  private void drawSlider(Canvas c, float dp, RectF r, float val, int col) {
    float cy = r.centerY();
    uiPaint.setColor(0xff141820); c.drawRoundRect(new RectF(r.left, cy - 4f * dp, r.right, cy + 4f * dp), 4f * dp, 4f * dp, uiPaint);
    float fR = r.left + r.width() * clamp01(val);
    if (fR > r.left + 2f * dp) {
      uiPaint.setColor(col); c.drawRoundRect(new RectF(r.left, cy - 3.5f * dp, fR, cy + 3.5f * dp), 3.5f * dp, 3.5f * dp, uiPaint);
    }
    uiPaint.setColor(0xffffffff); c.drawCircle(fR, cy, 7.5f * dp, uiPaint);
    uiPaint.setColor(col); c.drawCircle(fR, cy, 4.5f * dp, uiPaint);
  }

  private void drawPanelBox(Canvas c, float dp, RectF r, int fill, int stroke, float rad) {
    uiPaint.setColor(0xff12161d);
    c.drawRoundRect(new RectF(r.left - 2f * dp, r.top - 2f * dp, r.right + 2f * dp, r.bottom + 2f * dp), (rad + 1f) * dp, (rad + 1f) * dp, uiPaint);
    uiPaint.setColor(fill); c.drawRoundRect(r, rad * dp, rad * dp, uiPaint);
    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.5f * dp); uiPaint.setColor(stroke);
    c.drawRoundRect(r, rad * dp, rad * dp, uiPaint); uiPaint.setStyle(Paint.Style.FILL);
  }

  private void drawGreenButton(Canvas c, float dp, RectF r, String label, float textDp) {
    uiPaint.setColor(0xff142611);
    c.drawRoundRect(new RectF(r.left - 2f * dp, r.top - 2f * dp, r.right + 2f * dp, r.bottom + 2f * dp), 8f * dp, 8f * dp, uiPaint);
    uiPaint.setColor(0xff42943b); c.drawRoundRect(r, 7f * dp, 7f * dp, uiPaint);
    uiPaint.setColor(0xff67c45a);
    c.drawRoundRect(new RectF(r.left + 3f * dp, r.top + 3f * dp, r.right - 3f * dp, r.top + 11f * dp), 4f * dp, 4f * dp, uiPaint);
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(textDp * dp);
    drawShadowText(c, label, r.centerX(), r.centerY() + (textDp * 0.36f) * dp, dp);
  }

  private void drawSmallButton(Canvas c, float dp, RectF r, String label, int bg, float textDp) {
    drawPanelBox(c, dp, r, bg, 0xff525f75, 5f);
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(textDp * dp);
    drawShadowText(c, label, r.centerX(), r.centerY() + (textDp * 0.36f) * dp, dp);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private void drawSettingsButton(Canvas c, float dp, float x, float y, float w, float h) {
    settingsBtnRect.set(x, y, x + w, y + h);
    drawPanelBox(c, dp, settingsBtnRect, 0xe629303d, 0xff4e596e, 5f);
    float sz = 16f * dp;
    srcRect.set(0, 0, iconGear.getWidth(), iconGear.getHeight());
    dstRect.set(settingsBtnRect.centerX() - sz / 2f, settingsBtnRect.centerY() - sz / 2f,
        settingsBtnRect.centerX() + sz / 2f, settingsBtnRect.centerY() + sz / 2f);
    c.drawBitmap(iconGear, srcRect, dstRect, spritePaint);
  }

  private void drawBottomRightButtons(Canvas c, int w, int h) {
    float dp = getResources().getDisplayMetrics().density, pad = 10f * dp, bH = 30f * dp, bW = 74f * dp, cW = 68f * dp, y = h - bH - pad;
    buildBtnRect.set(w - pad - bW, y, w - pad, y + bH);
    craftBtnRect.set(buildBtnRect.left - 8f * dp - cW, y, buildBtnRect.left - 8f * dp, y + bH);
    drawSmallButton(c, dp, craftBtnRect, "CRAFT", 0xe63b3324, 11.5f);
    drawSmallButton(c, dp, buildBtnRect, buildMode ? "BUILD: ON" : "BUILD", buildMode ? 0xe6367538 : 0xe629303d, 11.5f);
  }

  private void drawBuildToolbar(Canvas c, int w, int h) {
    float dp = getResources().getDisplayMetrics().density, pad = 10f * dp, availR = craftBtnRect.left - 8f * dp;
    float sW = Math.min(64f * dp, (availR - pad - 18f * dp) / 4f), sH = 48f * dp;
    float startX = Math.max(pad, (availR - (sW * 4f + 18f * dp)) / 2f), topY = h - sH - pad;
    Bitmap[] icons = {woodWallBmp, stoneWallBmp, gateClosedBmp, campfireBmps[0]};
    String[] costs = {"2W", "2S", "3W 1S", "4W 2S"}, labels = {"Wall", "Stone", "Gate", "Fire"};
    for (int i = 0; i < 4; i++) {
      float sx = startX + i * (sW + 6f * dp);
      buildSlotRects[i].set(sx, topY, sx + sW, topY + sH);
      boolean sel = (selectedStructure == i), afford = wood >= STRUCT_COST_WOOD[i] && stone >= STRUCT_COST_STONE[i];
      drawPanelBox(c, dp, buildSlotRects[i], sel ? 0xf0315233 : 0xe6222833,
          sel ? 0xff7ae070 : (afford ? 0xff4e596e : 0xff6e3838), 6f);
      float icSz = 18f * dp;
      srcRect.set(0, 0, icons[i].getWidth(), icons[i].getHeight());
      dstRect.set(buildSlotRects[i].centerX() - icSz / 2f, topY + 4f * dp,
          buildSlotRects[i].centerX() + icSz / 2f, topY + 4f * dp + icSz);
      c.drawBitmap(icons[i], srcRect, dstRect, spritePaint);
      uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(8.5f * dp);
      drawShadowText(c, labels[i], buildSlotRects[i].centerX(), topY + 32f * dp, dp);
      drawShadowTextCol(c, costs[i], buildSlotRects[i].centerX(), topY + 43f * dp, dp, afford ? 0xffb3f0a8 : 0xffff7a7a);
    }
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private int[] getPreviewGridTarget() {
    return new int[]{(int) Math.floor((px + aimX * 20f) / GRID_SIZE), (int) Math.floor((py + aimY * 20f) / GRID_SIZE)};
  }

  private boolean isPlacementValid(int gx, int gy) {
    if (structures.containsKey(gridKey(gx, gy))) return false;
    float cx = (gx + 0.5f) * GRID_SIZE, cy = (gy + 0.5f) * GRID_SIZE;
    if (Math.abs(px - cx) < 10f && Math.abs(py - cy) < 10f) return false;
    int cell = 48, ctx = (int) Math.floor(cx / cell), cty = (int) Math.floor(cy / cell);
    for (int tx = ctx - 1; tx <= ctx + 1; tx++) {
      for (int ty = cty - 1; ty <= cty + 1; ty++) {
        int hash = cellHash(tx, ty);
        if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.containsKey(gridKey(tx, ty))) continue;
        float trX = tx * cell + 12 + (hash % 24), trY = ty * cell + 12 + ((hash >> 5) % 24);
        if (Math.hypot(cx - trX, cy - trY) < 12f) return false;
      }
    }
    for (Pond p : ponds) if (Math.hypot(cx - p.x, cy - p.y) < 15f) return false;
    return true;
  }

  private void drawBuildPreview(Canvas c) {
    int[] t = getPreviewGridTarget();
    boolean ok = isPlacementValid(t[0], t[1]) && wood >= STRUCT_COST_WOOD[selectedStructure] && stone >= STRUCT_COST_STONE[selectedStructure];
    float sx = t[0] * GRID_SIZE - cameraX, sy = t[1] * GRID_SIZE - cameraY;
    uiPaint.setColor(ok ? 0x5544ff55 : 0x55ff4444); c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);
    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.2f);
    uiPaint.setColor(ok ? 0xff77ff77 : 0xffff6666); c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);
    uiPaint.setStyle(Paint.Style.FILL);
  }

  private void updateGame(float dt) {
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

    survivalSeconds += dt;
    dayTime = (dayTime + dt / 95f) % 1.0f;

    if (moving) {
      float oldX = px, oldY = py;
      px += joyX * 58f * dt; resolvePlayerCollisions();
      py += joyY * 58f * dt; resolvePlayerCollisions();
      if (Math.hypot(px - oldX, py - oldY) > 0.05f) hasMoved = true;
      if (Math.abs(joyX) > 0.08f) facingRight = joyX >= 0;
      float len = (float) Math.hypot(joyX, joyY);
      if (len > 0.15f) { aimX = joyX / len; aimY = joyY / len; }
      walkCycle += dt * 9f;
    } else walkCycle = 0f;

    if (swingTimer > 0f) swingTimer = Math.max(0f, swingTimer - dt);

    if (campfireHealTimer <= 0f) {
      for (Structure st : structures.values()) {
        if (st.type != STRUCT_CAMPFIRE) continue;
        if (Math.hypot(px - (st.gx + 0.5f) * GRID_SIZE, py - (st.gy + 0.5f) * GRID_SIZE) < 30f) {
          boolean h = false;
          if (health < 100) { health = Math.min(100, health + 3); h = true; }
          if (hunger < 100) { hunger = Math.min(100, hunger + 4); h = true; }
          if (thirst < 100) { thirst = Math.min(100, thirst + 4); h = true; }
          campfireHealTimer = 1.6f;
          if (h) floatingTexts.add(new FloatingText(px, py - 15f, "+Campfire", 0xffffc266));
          break;
        }
      }
    }

    Iterator<Map.Entry<Long, Float>> it = choppedTrees.entrySet().iterator();
    while (it.hasNext()) {
      Map.Entry<Long, Float> e = it.next();
      float l = e.getValue() - dt;
      if (l <= 0f) it.remove(); else e.setValue(l);
    }

    for (int i = resources.size() - 1; i >= 0; i--) {
      Resource r = resources.get(i);
      float d = (float) Math.hypot(r.x - px, r.y - py);
      if (d < 13f) {
        if (r.type == 0) { wood++; floatingTexts.add(new FloatingText(r.x, r.y - 8f, "+1 Wood", 0xffe6ba7a)); }
        else { stone++; floatingTexts.add(new FloatingText(r.x, r.y - 8f, "+1 Stone", 0xffcfd8e0)); }
        sfxFlags |= 8; resources.remove(i);
      } else if (d > 360f) resources.remove(i);
    }
    resourceRespawnTimer += dt;
    if (resources.size() < 26 && resourceRespawnTimer >= 3.0f) {
      resourceRespawnTimer = 0f;
      double a = random.nextDouble() * Math.PI * 2.0; float d = 120f + random.nextFloat() * 145f;
      resources.add(new Resource(px + (float) Math.cos(a) * d, py + (float) Math.sin(a) * d, random.nextInt(2)));
    }

    for (Pond p : ponds) {
      if (p.sipsLeft <= 0 && (p.refillTimer -= dt) <= 0f) p.sipsLeft = 3;
      float d = (float) Math.hypot(p.x - px, p.y - py);
      if (d > 380f) {
        double a = random.nextDouble() * Math.PI * 2.0; float nd = 170f + random.nextFloat() * 110f;
        p.x = px + (float) Math.cos(a) * nd; p.y = py + (float) Math.sin(a) * nd; p.sipsLeft = 3;
      } else if (d < 15f && p.sipsLeft > 0 && thirst < 98 && drinkCooldown <= 0f) {
        thirst = Math.min(100, thirst + 25); p.sipsLeft--;
        if (p.sipsLeft == 0) p.refillTimer = 22f;
        drinkCooldown = 0.85f; sfxFlags |= 8;
        floatingTexts.add(new FloatingText(px, py - 14f, "+25 Thirst", 0xff5ec2ff));
      }
    }

    for (BerryBush b : berryBushes) {
      if (!b.ripe && (b.regrowTimer -= dt) <= 0f) b.ripe = true;
      float d = (float) Math.hypot(b.x - px, b.y - py);
      if (d > 370f) {
        double a = random.nextDouble() * Math.PI * 2.0; float nd = 165f + random.nextFloat() * 115f;
        b.x = px + (float) Math.cos(a) * nd; b.y = py + (float) Math.sin(a) * nd; b.ripe = true;
      } else if (d < 13f && b.ripe && hunger < 98) {
        hunger = Math.min(100, hunger + 25); b.ripe = false; b.regrowTimer = 22f; sfxFlags |= 8;
        floatingTexts.add(new FloatingText(px, py - 14f, "+25 Hunger", 0xffffbe55));
      }
    }

    for (int i = foodDrops.size() - 1; i >= 0; i--) {
      FoodDrop fd = foodDrops.get(i);
      if ((fd.life -= dt) <= 0f) { foodDrops.remove(i); continue; }
      if (Math.hypot(fd.x - px, fd.y - py) < 13f && hunger < 100) {
        hunger = Math.min(100, hunger + 20); sfxFlags |= 8;
        floatingTexts.add(new FloatingText(fd.x, fd.y - 10f, "+20 Food", 0xffffbe55));
        foodDrops.remove(i);
      }
    }

    if ((hungerDrainTimer += dt) >= 4.5f) { hungerDrainTimer -= 4.5f; hunger = Math.max(0, hunger - 1); }
    if ((thirstDrainTimer += dt) >= 3.0f) { thirstDrainTimer -= 3.0f; thirst = Math.max(0, thirst - 1); }
    if (hunger == 0 || thirst == 0) {
      if ((starveDrainTimer += dt) >= 2.5f) { starveDrainTimer -= 2.5f; health = Math.max(0, health - 1); }
    } else starveDrainTimer = 0f;

    int aliveCount = 0;
    for (int i = zombies.size() - 1; i >= 0; i--) {
      Zombie z = zombies.get(i);
      if (!z.alive) { zombies.remove(i); continue; }
      aliveCount++;
      if (z.attackCooldown > 0f) z.attackCooldown -= dt;
      if (z.hitFlash > 0f) z.hitFlash -= dt;

      if (Math.abs(z.vx) > 0.5f || Math.abs(z.vy) > 0.5f) {
        z.x += z.vx * dt; resolveZombieCollision(z);
        z.y += z.vy * dt; resolveZombieCollision(z);
        float dec = (float) Math.pow(0.0015, dt); z.vx *= dec; z.vy *= dec;
      }

      float dx = px - z.x, dy = py - z.y, d = (float) Math.hypot(dx, dy);
      if (Math.abs(dx) > 1f) z.facingRight = dx >= 0;
      if (z.hitFlash <= 0f) {
        if (d > 11.5f) {
          float spd = (d < 175f) ? z.speed : 10f;
          z.x += (dx / d) * spd * dt; resolveZombieCollision(z);
          z.y += (dy / d) * spd * dt; resolveZombieCollision(z);
        } else if (z.attackCooldown <= 0f) {
          health = Math.max(0, health - z.damage); z.attackCooldown = 1.05f;
          playerHurtFlash = 0.25f; shakeTimer = 0.16f; shakeIntensity = 2.4f; sfxFlags |= 4;
          floatingTexts.add(new FloatingText(px, py - 15f, "-" + z.damage + " HP", 0xffff4f4f));
        }
      }
      if (d > 345f) z.alive = false;
    }

    if (aliveCount < 9 && (spawnTimer += dt) >= 2.3f) { spawnTimer = 0f; spawnZombieNearPlayer(135f, 210f); }
  }

  private void resolvePlayerCollisions() {
    int cell = 48, ptx = (int) Math.floor(px / cell), pty = (int) Math.floor(py / cell);
    for (int tx = ptx - 1; tx <= ptx + 1; tx++) {
      for (int ty = pty - 1; ty <= pty + 1; ty++) {
        int hash = cellHash(tx, ty);
        if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.containsKey(gridKey(tx, ty))) continue;
        float trX = tx * cell + 12 + (hash % 24), trY = ty * cell + 12 + ((hash >> 5) % 24);
        float dx = px - trX, dy = py - trY, d = (float) Math.hypot(dx, dy);
        if (d < 6.5f && d > 0.001f) { px = trX + (dx / d) * 6.5f; py = trY + (dy / d) * 6.5f; }
      }
    }
    int pgx = (int) Math.floor(px / GRID_SIZE), pgy = (int) Math.floor(py / GRID_SIZE);
    for (int gx = pgx - 1; gx <= pgx + 1; gx++) {
      for (int gy = pgy - 1; gy <= pgy + 1; gy++) {
        Structure st = structures.get(gridKey(gx, gy));
        if (st == null || (st.type != STRUCT_WOOD_WALL && st.type != STRUCT_STONE_WALL)) continue;
        float minX = gx * GRID_SIZE, maxX = (gx + 1) * GRID_SIZE, minY = gy * GRID_SIZE, maxY = (gy + 1) * GRID_SIZE;
        float cx = Math.max(minX, Math.min(px, maxX)), cy = Math.max(minY, Math.min(py, maxY));
        float dx = px - cx, dy = py - cy, d2 = dx * dx + dy * dy;
        if (d2 < 25f && d2 > 0.0001f) { float d = (float) Math.sqrt(d2); px = cx + (dx / d) * 5f; py = cy + (dy / d) * 5f; }
      }
    }
  }

  private void resolveZombieCollision(Zombie z) {
    float rad = (z.variant == 2) ? 6.2f : 5.2f;
    int zgx = (int) Math.floor(z.x / GRID_SIZE), zgy = (int) Math.floor(z.y / GRID_SIZE);
    for (int gx = zgx - 1; gx <= zgx + 1; gx++) {
      for (int gy = zgy - 1; gy <= zgy + 1; gy++) {
        Structure st = structures.get(gridKey(gx, gy));
        if (st == null || !isSolidToZombies(st.type)) continue;
        float minX = gx * GRID_SIZE, maxX = (gx + 1) * GRID_SIZE, minY = gy * GRID_SIZE, maxY = (gy + 1) * GRID_SIZE;
        float cx = Math.max(minX, Math.min(z.x, maxX)), cy = Math.max(minY, Math.min(z.y, maxY));
        float dx = z.x - cx, dy = z.y - cy, d2 = dx * dx + dy * dy;
        if (d2 < rad * rad) {
          if (d2 > 0.0001f) { float d = (float) Math.sqrt(d2); z.x = cx + (dx / d) * rad; z.y = cy + (dy / d) * rad; }
          else {
            float l = z.x - minX, r = maxX - z.x, t = z.y - minY, b = maxY - z.y;
            float m = Math.min(Math.min(l, r), Math.min(t, b));
            if (m == l) z.x = minX - rad; else if (m == r) z.x = maxX + rad; else if (m == t) z.y = minY - rad; else z.y = maxY + rad;
          }
        }
      }
    }
  }

  private static long gridKey(int gx, int gy) { return (((long) gx) << 32) | (gy & 0xffffffffL); }
  private static int cellHash(int tx, int ty) { return Math.abs((tx * 73856093) ^ (ty * 19349663) ^ 0x5bd1e995); }
  private static boolean hasTreeAtCell(int tx, int ty, int hash) { return (Math.abs(tx) > 1 || Math.abs(ty) > 1) && (hash % 9) == 0; }

  private void drawGround(Canvas c, float viewW, float viewH) {
    int tile = 16, sX = (int) Math.floor(cameraX / tile) - 1, eX = sX + (int) Math.ceil(viewW / tile) + 3;
    int sY = (int) Math.floor(cameraY / tile) - 1, eY = sY + (int) Math.ceil(viewH / tile) + 3;
    for (int tx = sX; tx < eX; tx++) {
      for (int ty = sY; ty < eY; ty++) {
        int m = cellHash(tx, ty) % 24;
        int v = (m < 10) ? 0 : (m < 16 ? 1 : (m < 20 ? 2 : (m < 22 ? 3 : (m == 22 ? 4 : 5))));
        Bitmap b = grassTiles[v];
        srcRect.set(0, 0, b.getWidth(), b.getHeight());
        dstRect.set(tx * tile - cameraX, ty * tile - cameraY, (tx + 1) * tile - cameraX, (ty + 1) * tile - cameraY);
        c.drawBitmap(b, srcRect, dstRect, spritePaint);
      }
    }
  }

  private void collectVisibleTrees(float viewW, float viewH) {
    int cell = 48;
    int sX = (int) Math.floor((cameraX - 32) / cell), eX = (int) Math.floor((cameraX + viewW + 32) / cell);
    int sY = (int) Math.floor((cameraY - 32) / cell), eY = (int) Math.floor((cameraY + viewH + 40) / cell);
    for (int tx = sX; tx <= eX; tx++) {
      for (int ty = sY; ty <= eY; ty++) {
        int hash = cellHash(tx, ty);
        if (!hasTreeAtCell(tx, ty, hash)) continue;
        float wX = tx * cell + 12 + (hash % 24), wY = ty * cell + 12 + ((hash >> 5) % 24);
        boolean chop = choppedTrees.containsKey(gridKey(tx, ty));
        Bitmap bmp = chop ? stumpBmp : (((hash >> 9) % 3) == 0 ? oakTreeBmp : pineTreeBmp);
        DrawItem it = new DrawItem();
        it.bmp = bmp; it.sortY = wY; it.drawW = bmp.getWidth(); it.drawH = bmp.getHeight();
        it.drawX = (wX - cameraX) - it.drawW / 2f; it.drawY = (wY - cameraY) - it.drawH + 2f;
        it.shadowX = wX - cameraX; it.shadowY = wY - cameraY + 1f;
        it.shadowRx = chop ? 4.5f : 6.5f; it.shadowRy = chop ? 1.8f : 2.5f;
        drawList.add(it);
      }
    }
  }

  private void prepareAndDrawEntities(Canvas c, float viewW, float viewH) {
    for (Pond p : ponds) {
      float sx = p.x - cameraX, sy = p.y - cameraY;
      if (sx < -30 || sx > viewW + 30 || sy < -30 || sy > viewH + 30) continue;
      Bitmap b = (p.sipsLeft > 0) ? pondFullBmp : pondDryBmp;
      srcRect.set(0, 0, b.getWidth(), b.getHeight());
      dstRect.set(sx - b.getWidth() / 2f, sy - b.getHeight() / 2f, sx + b.getWidth() / 2f, sy + b.getHeight() / 2f);
      c.drawBitmap(b, srcRect, dstRect, spritePaint);
    }
    drawList.clear();
    collectVisibleTrees(viewW, viewH);

    int fireFrame = ((int) (survivalSeconds * 7f)) % 2;
    for (Structure st : structures.values()) {
      float wX = (st.gx + 0.5f) * GRID_SIZE, wY = (st.gy + 1.0f) * GRID_SIZE;
      float sx = st.gx * GRID_SIZE - cameraX, sy = st.gy * GRID_SIZE - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      Bitmap b = (st.type == STRUCT_WOOD_WALL) ? woodWallBmp :
          (st.type == STRUCT_STONE_WALL ? stoneWallBmp :
              (st.type == STRUCT_GATE ? (Math.hypot(px - wX, py - (st.gy + 0.5f) * GRID_SIZE) < 22f ? gateOpenBmp : gateClosedBmp)
                  : campfireBmps[fireFrame]));
      DrawItem it = new DrawItem();
      it.bmp = b; it.sortY = wY; it.drawW = b.getWidth(); it.drawH = b.getHeight();
      it.drawX = sx; it.drawY = wY - b.getHeight() - cameraY;
      it.drawShadow = (st.type == STRUCT_CAMPFIRE);
      it.shadowX = wX - cameraX; it.shadowY = wY - 2f - cameraY; it.shadowRx = 6f; it.shadowRy = 2.5f;
      drawList.add(it);
    }

    for (BerryBush b : berryBushes) {
      float sx = b.x - cameraX, sy = b.y - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      addSpriteItem(b.ripe ? berryBushRipeBmp : berryBushBareBmp, b.x, b.y, sx, sy, 6f, 2.2f, false, false);
    }
    for (Resource r : resources) {
      float sx = r.x - cameraX, sy = r.y - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      addSpriteItem(r.type == 0 ? logBmp : rockBmp, r.x, r.y, sx, sy, r.type == 0 ? 4.5f : 5.5f, 2f, false, false);
    }
    for (FoodDrop fd : foodDrops) {
      float sx = fd.x - cameraX, sy = fd.y - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      addSpriteItem(foodDropBmp, fd.x, fd.y, sx, sy, 3.5f, 1.5f, false, false);
    }
    for (Zombie z : zombies) {
      if (!z.alive) continue;
      float sx = z.x - cameraX, sy = z.y - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      float spdM = (Math.hypot(px - z.x, py - z.y) < 175f) ? (z.variant == 1 ? 2.1f : 1.5f) : 0.7f;
      int fr = ((int) (survivalSeconds * 6f * spdM + z.animOffset)) % 2;
      addSpriteItem(z.facingRight ? zombieRight[z.variant][fr] : zombieLeft[z.variant][fr],
          z.x, z.y, sx, sy, z.variant == 2 ? 6f : 5f, 2f, z.hitFlash > 0f, false);
    }

    int pFr = moving ? (((int) walkCycle) % 2) : 0;
    DrawItem pIt = addSpriteItem(facingRight ? playerRight[pFr] : playerLeft[pFr],
        px, py, px - cameraX, py - cameraY, 5f, 2f, false, playerHurtFlash > 0f);
    pIt.isPlayer = true;

    Collections.sort(drawList, ySorter);
    for (DrawItem it : drawList) {
      if (!it.drawShadow) continue;
      dstRect.set(it.shadowX - it.shadowRx, it.shadowY - it.shadowRy, it.shadowX + it.shadowRx, it.shadowY + it.shadowRy);
      c.drawOval(dstRect, shadowPaint);
    }
    for (DrawItem it : drawList) {
      srcRect.set(0, 0, it.bmp.getWidth(), it.bmp.getHeight());
      dstRect.set(it.drawX, it.drawY, it.drawX + it.drawW, it.drawY + it.drawH);
      c.drawBitmap(it.bmp, srcRect, dstRect, it.flashWhite ? flashPaint : (it.flashRed ? hurtSpritePaint : spritePaint));
      if (it.isPlayer) drawPlayerBat(c, px - cameraX, py - cameraY - 6f);
    }
  }

  private DrawItem addSpriteItem(Bitmap bmp, float wx, float wy, float sx, float sy, float rX, float rY, boolean wF, boolean rF) {
    DrawItem it = new DrawItem();
    it.bmp = bmp; it.sortY = wy; it.drawW = bmp.getWidth(); it.drawH = bmp.getHeight();
    it.drawX = sx - it.drawW / 2f; it.drawY = sy - it.drawH + 2f;
    it.shadowX = sx; it.shadowY = sy + 1f; it.shadowRx = rX; it.shadowRy = rY;
    it.flashWhite = wF; it.flashRed = rF;
    drawList.add(it);
    return it;
  }

  private void drawFloatingTexts(Canvas c) {
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(6.5f);
    for (FloatingText ft : floatingTexts) {
      float sx = ft.x - cameraX, sy = ft.y - cameraY;
      int a = (int) (Math.min(1f, ft.timer / 0.45f) * 255f);
      uiPaint.setColor(a << 24); c.drawText(ft.text, sx + 0.5f, sy + 0.5f, uiPaint);
      uiPaint.setColor((a << 24) | (ft.color & 0x00ffffff)); c.drawText(ft.text, sx, sy, uiPaint);
    }
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private void drawPlayerBat(Canvas c, float hX, float hY) {
    if (swingTimer > 0f) {
      float prog = 1f - (swingTimer / SWING_DURATION), r = 13f + (reachLevel - 1) * 3f;
      uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(2.6f);
      uiPaint.setColor(((int) ((1f - prog) * 180f) << 24) | 0xfff5d4);
      c.drawArc(new RectF(hX - r, hY - r, hX + r, hY + r), facingRight ? -80f : 100f,
          (facingRight ? 155f : -155f) * Math.min(1f, prog * 1.4f), false, uiPaint);
      uiPaint.setStyle(Paint.Style.FILL);
    }
    c.save();
    float offX = facingRight ? 4.5f : -4.5f;
    float ang = (swingTimer > 0f)
        ? swingBaseAngle + (facingRight ? (-95f + (1f - swingTimer / SWING_DURATION) * 170f)
            : (275f - (1f - swingTimer / SWING_DURATION) * 170f))
        : (facingRight ? -35f : 215f);
    c.translate(hX + offX, hY); c.rotate(ang);
    uiPaint.setColor(0xff23160c); c.drawRoundRect(new RectF(-1.5f, -10.5f, 2.5f, 1.5f), 1.5f, 1.5f, uiPaint);
    uiPaint.setColor(batLevel >= 2 ? 0xff7e8a99 : 0xff9c6334); c.drawRoundRect(new RectF(-0.8f, -9.8f, 1.8f, 0.8f), 1f, 1f, uiPaint);
    uiPaint.setColor(batLevel >= 3 ? 0xffffd859 : 0xffc2844b); c.drawRect(-0.5f, -9f, 0.8f, -3f, uiPaint);
    c.restore();
  }

  private void drawHud(Canvas c, int w, int h) {
    float dp = getResources().getDisplayMetrics().density, pad = 10f * dp, pW = 198f * dp, pH = 80f * dp;
    drawPanelBox(c, dp, new RectF(pad, pad, pad + pW, pad + pH), 0xe629303d, 0xff495366, 5f);
    drawStatusBar(c, dp, "HEALTH", iconHeart, health, 0xffd84343, 0xffed6f6f, pad + 10f * dp, pad + 20f * dp);
    drawStatusBar(c, dp, "HUNGER", iconHunger, hunger, 0xffe0a332, 0xfff5c458, pad + 10f * dp, pad + 44f * dp);
    drawStatusBar(c, dp, "THIRST", iconThirst, thirst, 0xff3b8de5, 0xff6cb1f5, pad + 10f * dp, pad + 68f * dp);

    float tX = pad + pW + 14f * dp;
    uiPaint.setTextSize(13f * dp);
    drawShadowText(c, "Wood: " + wood + "   Stone: " + stone + "   Kills: " + kills
        + (bestKills > 0 ? "   (Best: " + bestKills + ")" : ""), tX, pad + 16f * dp, dp);

    if (hintFadeTimer > 0.02f) {
      int ha = (int) (hintFadeTimer * 255f);
      uiPaint.setTextSize(10f * dp);
      String txt = "Move: hold left side  •  Attack: tap right side  •  Collect: walk near resources  [✕]";
      hintRect.set(tX - 4f * dp, pad + 22f * dp, tX + uiPaint.measureText(txt) + 6f * dp, pad + 40f * dp);
      uiPaint.setColor((ha << 24) & 0xbb000000); c.drawText(txt, tX + 1f * dp, pad + 34f * dp, uiPaint);
      uiPaint.setColor((ha << 24) | 0x00eef3fa); c.drawText(txt, tX, pad + 33f * dp, uiPaint);
    } else hintRect.set(0, 0, 0, 0);
  }

  private void drawMinimap(Canvas c, int w, int h) {
    float dp = getResources().getDisplayMetrics().density, pad = 10f * dp, sz = 86f * dp, mL = w - sz - pad, mT = pad;
    minimapRect.set(mL, mT, mL + sz, mT + sz);
    drawPanelBox(c, dp, minimapRect, 0xeb20331e, 0xff495366, 5f);
    minimapClip.reset(); minimapClip.addRoundRect(minimapRect, 5f * dp, 5f * dp, Path.Direction.CW);
    c.save(); c.clipPath(minimapClip);

    float rng = 260f, cx = minimapRect.centerX(), cy = minimapRect.centerY(), sc = (sz / 2f) / rng;
    uiPaint.setColor(0x20ffffff);
    c.drawLine(cx, minimapRect.top, cx, minimapRect.bottom, uiPaint);
    c.drawLine(minimapRect.left, cy, minimapRect.right, cy, uiPaint);

    int cell = 48, sX = (int) Math.floor((px - rng) / cell), eX = (int) Math.floor((px + rng) / cell);
    int sY = (int) Math.floor((py - rng) / cell), eY = (int) Math.floor((py + rng) / cell);
    uiPaint.setColor(0xff4a8f43);
    for (int tx = sX; tx <= eX; tx++) for (int ty = sY; ty <= eY; ty++) {
      int hash = cellHash(tx, ty);
      if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.containsKey(gridKey(tx, ty))) continue;
      c.drawCircle(cx + (tx * cell + 12 + (hash % 24) - px) * sc, cy + (ty * cell + 12 + ((hash >> 5) % 24) - py) * sc, 1.7f * dp, uiPaint);
    }
    for (Structure st : structures.values()) {
      float dx = (st.gx + 0.5f) * GRID_SIZE - px, dy = (st.gy + 0.5f) * GRID_SIZE - py;
      if (Math.abs(dx) > rng || Math.abs(dy) > rng) continue;
      uiPaint.setColor(st.type == STRUCT_CAMPFIRE ? 0xffffd24d : (st.type == STRUCT_GATE ? 0xff80ffea : (st.type == STRUCT_STONE_WALL ? 0xffc9d2db : 0xffc78a4e)));
      float hs = 1.8f * dp;
      c.drawRect(cx + dx * sc - hs, cy + dy * sc - hs, cx + dx * sc + hs, cy + dy * sc + hs, uiPaint);
    }
    for (Pond p : ponds) {
      float dx = p.x - px, dy = p.y - py;
      if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) {
        uiPaint.setColor(p.sipsLeft > 0 ? 0xff38b6ff : 0xff6e624d);
        c.drawCircle(cx + dx * sc, cy + dy * sc, 2.6f * dp, uiPaint);
      }
    }
    uiPaint.setColor(0xffff9f43);
    for (BerryBush b : berryBushes) {
      if (!b.ripe) continue;
      float dx = b.x - px, dy = b.y - py;
      if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) c.drawCircle(cx + dx * sc, cy + dy * sc, 2.0f * dp, uiPaint);
    }
    for (FoodDrop fd : foodDrops) {
      float dx = fd.x - px, dy = fd.y - py;
      if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) c.drawCircle(cx + dx * sc, cy + dy * sc, 1.9f * dp, uiPaint);
    }
    for (Resource r : resources) {
      float dx = r.x - px, dy = r.y - py;
      if (Math.abs(dx) > rng || Math.abs(dy) > rng) continue;
      uiPaint.setColor(r.type == 0 ? 0xffd6a669 : 0xffb8c2cc);
      c.drawRect(cx + dx * sc - 1.3f * dp, cy + dy * sc - 1.3f * dp, cx + dx * sc + 1.3f * dp, cy + dy * sc + 1.3f * dp, uiPaint);
    }
    for (Zombie z : zombies) {
      if (!z.alive) continue;
      float dx = z.x - px, dy = z.y - py;
      if (Math.abs(dx) > rng || Math.abs(dy) > rng) continue;
      uiPaint.setColor(z.variant == 2 ? 0xffc832ff : (z.variant == 1 ? 0xffff8833 : 0xffff4242));
      c.drawCircle(cx + dx * sc, cy + dy * sc, (z.variant == 2 ? 2.7f : 2.1f) * dp, uiPaint);
    }
    uiPaint.setColor(0xffffffff); c.drawCircle(cx, cy, 3.0f * dp, uiPaint);
    uiPaint.setColor(0xff389bff); c.drawCircle(cx, cy, 2.0f * dp, uiPaint);
    c.restore();

    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.5f * dp); uiPaint.setColor(0xff495366);
    c.drawRoundRect(minimapRect, 5f * dp, 5f * dp, uiPaint); uiPaint.setStyle(Paint.Style.FILL);
    uiPaint.setTextSize(8f * dp); drawShadowText(c, "MAP", minimapRect.left + 4f * dp, minimapRect.top + 9.5f * dp, dp);
    drawSettingsButton(c, dp, mL + sz - 34f * dp, minimapRect.bottom + 6f * dp, 34f * dp, 26f * dp);
  }

  private void drawShadowText(Canvas c, String t, float x, float y, float dp) { drawShadowTextCol(c, t, x, y, dp, 0xffffffff); }
  private void drawShadowTextCol(Canvas c, String t, float x, float y, float dp, int col) {
    uiPaint.setColor(0xbb000000); c.drawText(t, x + 1.2f * dp, y + 1.2f * dp, uiPaint);
    uiPaint.setColor(col); c.drawText(t, x, y, uiPaint);
  }

  private void drawStatusBar(Canvas c, float dp, String lbl, Bitmap ic, int val, int col, int hi, float x, float y) {
    uiPaint.setTextSize(10f * dp); uiPaint.setColor(0xffffffff); c.drawText(lbl, x, y, uiPaint);
    float icSz = 12.5f * dp, icX = x + 50f * dp, icY = y - 10f * dp;
    srcRect.set(0, 0, ic.getWidth(), ic.getHeight());
    dstRect.set(icX, icY, icX + icSz, icY + icSz);
    c.drawBitmap(ic, srcRect, dstRect, spritePaint);
    float bX = icX + icSz + 5f * dp, bW = 108f * dp, bT = y - 9.5f * dp, bB = y + 1.5f * dp;
    uiPaint.setColor(0xff141820); c.drawRoundRect(new RectF(bX - 1f * dp, bT - 1f * dp, bX + bW + 1f * dp, bB + 1f * dp), 3f * dp, 3f * dp, uiPaint);
    uiPaint.setColor(0xff2c3340); c.drawRoundRect(new RectF(bX, bT, bX + bW, bB), 2.5f * dp, 2.5f * dp, uiPaint);
    float fW = bW * Math.max(0f, Math.min(100, val)) / 100f;
    if (fW > 1f) {
      uiPaint.setColor(col); c.drawRoundRect(new RectF(bX, bT, bX + fW, bB), 2.5f * dp, 2.5f * dp, uiPaint);
      uiPaint.setColor(hi); c.drawRoundRect(new RectF(bX + 1f * dp, bT + 1f * dp, bX + fW - 1f * dp, bT + 3.2f * dp), 1.5f * dp, 1.5f * dp, uiPaint);
    }
  }

  @Override public boolean onTouchEvent(MotionEvent e) {
    int action = e.getActionMasked(), idx = e.getActionIndex(), pid = e.getPointerId(idx);
    float tx = e.getX(idx), ty = e.getY(idx);

    if (settingsOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (musicSliderRect.contains(tx, ty)) { draggingSlider = 1; musicMuted = false; musicVolume = clamp01((tx - musicSliderRect.left) / musicSliderRect.width()); }
        else if (sfxSliderRect.contains(tx, ty)) { draggingSlider = 2; sfxVolume = clamp01((tx - sfxSliderRect.left) / sfxSliderRect.width()); }
        else if (muteToggleRect.contains(tx, ty)) musicMuted = !musicMuted;
        else if (trackPrevRect.contains(tx, ty)) currentTrack = (currentTrack + TRACK_NAMES.length - 1) % TRACK_NAMES.length;
        else if (trackNextRect.contains(tx, ty)) currentTrack = (currentTrack + 1) % TRACK_NAMES.length;
        else if (autoCycleRect.contains(tx, ty)) autoCycle = !autoCycle;
        else if (modalCloseRect.contains(tx, ty) || !modalRect.contains(tx, ty)) settingsOpen = false;
      } else if (action == MotionEvent.ACTION_MOVE) {
        if (draggingSlider == 1) musicVolume = clamp01((e.getX() - musicSliderRect.left) / musicSliderRect.width());
        else if (draggingSlider == 2) sfxVolume = clamp01((e.getX() - sfxSliderRect.left) / sfxSliderRect.width());
      } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) draggingSlider = 0;
      return true;
    }
    if (craftOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (modalCloseRect.contains(tx, ty) || !modalRect.contains(tx, ty)) { craftOpen = false; return true; }
        for (int i = 0; i < 4; i++) if (craftItemRects[i].contains(tx, ty)) { tryCraftUpgrade(i); return true; }
      }
      return true;
    }
    if (gameState == STATE_MENU) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (settingsBtnRect.contains(tx, ty)) settingsOpen = true;
        else if (playBtnRect.contains(tx, ty)) { resetWorld(); gameState = STATE_PLAYING; }
      }
      return true;
    }
    if (health <= 0) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (restartBtnRect.contains(tx, ty)) resetWorld();
        else if (settingsBtnRect.contains(tx, ty)) settingsOpen = true;
      }
      return true;
    }
    if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
      if (settingsBtnRect.contains(tx, ty)) { settingsOpen = true; moving = false; movePointerId = -1; return true; }
      if (craftBtnRect.contains(tx, ty)) { craftOpen = true; moving = false; movePointerId = -1; return true; }
      if (buildBtnRect.contains(tx, ty)) { buildMode = !buildMode; return true; }
      if (hintFadeTimer > 0f && hintRect.contains(tx, ty)) { hintDismissed = true; return true; }
      if (buildMode) for (int i = 0; i < 4; i++) if (buildSlotRects[i].contains(tx, ty)) { selectedStructure = i; return true; }
      if (tx < getWidth() * 0.45f) {
        if (movePointerId == -1) { movePointerId = pid; updateJoystick(tx, ty); moving = true; }
      } else {
        if (buildMode) handleBuildTap(tx, ty); else triggerAttack();
      }
      return true;
    }
    if (action == MotionEvent.ACTION_MOVE && movePointerId != -1) {
      int mIdx = e.findPointerIndex(movePointerId);
      if (mIdx >= 0) updateJoystick(e.getX(mIdx), e.getY(mIdx));
      return true;
    }
    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP || action == MotionEvent.ACTION_CANCEL) {
      if (pid == movePointerId || action == MotionEvent.ACTION_CANCEL) { movePointerId = -1; moving = false; joyX = joyY = 0f; }
    }
    return true;
  }

  private void tryCraftUpgrade(int i) {
    if (i == 0 && batLevel < 4 && wood >= 4 && stone >= 2) {
      wood -= 4; stone -= 2; batLevel++; batDamage++; sfxFlags |= 8;
      floatingTexts.add(new FloatingText(px, py - 15f, "Bat Lv." + batLevel + "!", 0xffffd859));
    } else if (i == 1 && reachLevel < 3 && wood >= 3 && stone >= 3) {
      wood -= 3; stone -= 3; reachLevel++; sfxFlags |= 8;
      floatingTexts.add(new FloatingText(px, py - 15f, "Reach Lv." + reachLevel + "!", 0xffffd859));
    } else if (i == 2 && health < 100 && wood >= 2 && stone >= 1) {
      wood -= 2; stone -= 1; health = Math.min(100, health + 35); sfxFlags |= 8;
      floatingTexts.add(new FloatingText(px, py - 15f, "+35 Health", 0xff7ae070));
    } else if (i == 3 && (hunger < 100 || thirst < 100) && wood >= 2 && stone >= 2) {
      wood -= 2; stone -= 2; hunger = Math.min(100, hunger + 35); thirst = Math.min(100, thirst + 35); sfxFlags |= 8;
      floatingTexts.add(new FloatingText(px, py - 15f, "+35 Food & Water", 0xff70d8ff));
    }
  }

  private void handleBuildTap(float sX, float sY) {
    float wS = getHeight() / VIRTUAL_HEIGHT, wX = cameraX + sX / wS, wY = cameraY + sY / wS;
    int tGx = (int) Math.floor(wX / GRID_SIZE), tGy = (int) Math.floor(wY / GRID_SIZE);
    long tKey = gridKey(tGx, tGy);
    Structure ex = structures.get(tKey);
    if (ex != null) {
      int rw = STRUCT_COST_WOOD[ex.type], rs = STRUCT_COST_STONE[ex.type];
      wood += rw; stone += rs; structures.remove(tKey); sfxFlags |= 8;
      floatingTexts.add(new FloatingText(wX, wY - 8f, "Refund +" + rw + "W +" + rs + "S", 0xffb3f0a8));
      return;
    }
    int[] tg = getPreviewGridTarget();
    int cw = STRUCT_COST_WOOD[selectedStructure], cs = STRUCT_COST_STONE[selectedStructure];
    if (!isPlacementValid(tg[0], tg[1])) { floatingTexts.add(new FloatingText(px, py - 15f, "Blocked!", 0xffff6666)); return; }
    if (wood < cw || stone < cs) { floatingTexts.add(new FloatingText(px, py - 15f, "Need " + cw + "W " + cs + "S", 0xffff6666)); return; }
    wood -= cw; stone -= cs; structures.put(gridKey(tg[0], tg[1]), new Structure(tg[0], tg[1], selectedStructure));
    sfxFlags |= 8; shakeTimer = 0.08f; shakeIntensity = 1.0f;
    floatingTexts.add(new FloatingText((tg[0] + 0.5f) * GRID_SIZE, tg[1] * GRID_SIZE - 4f, STRUCT_NAMES[selectedStructure], 0xff9ef58e));
  }

  private static float clamp01(float v) { return Math.max(0f, Math.min(1f, v)); }
  private void updateJoystick(float x, float y) {
    joyX = (x - getWidth() * 0.22f) / (getWidth() * 0.18f);
    joyY = (y - getHeight() * 0.55f) / (getHeight() * 0.35f);
    float len = (float) Math.hypot(joyX, joyY);
    if (len > 1f) { joyX /= len; joyY /= len; }
  }

  private void triggerAttack() {
    hasAttacked = true; swingTimer = SWING_DURATION; swingBaseAngle = 0f; sfxFlags |= 1;
    float rng = 32f + (reachLevel - 1) * 7f, kf = 135f + (reachLevel - 1) * 40f;
    int hits = 0;
    for (Zombie z : zombies) {
      if (!z.alive) continue;
      float dx = z.x - px, dy = z.y - py, d = (float) Math.hypot(dx, dy);
      if (d < rng) {
        hits++; z.hp -= batDamage; z.hitFlash = 0.16f;
        float nx = (d > 0.01f) ? dx / d : (facingRight ? 1f : -1f), ny = (d > 0.01f) ? dy / d : 0f;
        z.vx = nx * kf; z.vy = ny * kf;
        if (z.hp <= 0) {
          z.alive = false; kills++;
          if (kills > bestKills) { bestKills = kills; newBestThisRun = true; prefs.edit().putInt("best_kills", bestKills).apply(); }
          floatingTexts.add(new FloatingText(z.x, z.y - 14f, "KILL!", 0xffe8e878));
          if (z.variant == 2) { stone++; foodDrops.add(new FoodDrop(z.x, z.y)); }
          else if (random.nextFloat() < 0.40f) foodDrops.add(new FoodDrop(z.x, z.y));
        } else floatingTexts.add(new FloatingText(z.x, z.y - 14f, "-" + batDamage, 0xffffffff));
        if (hits >= 2) break;
      }
    }
    if (hits > 0) { sfxFlags |= 2; shakeTimer = 0.10f; shakeIntensity = 1.5f; return; }
    int cell = 48, ptx = (int) Math.floor(px / cell), pty = (int) Math.floor(py / cell);
    for (int tx = ptx - 1; tx <= ptx + 1; tx++) {
      for (int ty = pty - 1; ty <= pty + 1; ty++) {
        int hash = cellHash(tx, ty);
        if (!hasTreeAtCell(tx, ty, hash)) continue;
        long key = gridKey(tx, ty);
        if (choppedTrees.containsKey(key)) continue;
        float trX = tx * cell + 12 + (hash % 24), trY = ty * cell + 12 + ((hash >> 5) % 24);
        if (Math.hypot(trX - px, trY - py) < 25f) {
          choppedTrees.put(key, 25f); wood++; sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.1f;
          floatingTexts.add(new FloatingText(trX, trY - 12f, "+1 Wood", 0xffe6ba7a));
          return;
        }
      }
    }
  }

  private void startAudioThread() {
    if (audioRunning) return;
    audioRunning = true;
    audioThread = new Thread(new Runnable() { @Override public void run() { runMusicLoop(); } }, "SurvivalMusic");
    audioThread.start();
  }

  private void stopAudioThread() {
    audioRunning = false;
    if (audioThread != null) { try { audioThread.join(300); } catch (InterruptedException ignored) {} audioThread = null; }
  }

  private void runMusicLoop() {
    final int sr = 22050;
    final int bufBytes = Math.max(AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT), 4096);
    AudioTrack track;
    try {
      track = new AudioTrack.Builder()
          .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
          .setAudioFormat(new AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sr).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
          .setTransferMode(AudioTrack.MODE_STREAM).setBufferSizeInBytes(bufBytes).build();
      track.play();
    } catch (Throwable t) { return; }

    final int[][] bassBars = {{50,46,43,45},{53,50,46,48},{48,44,43,46},{45,41,43,40},{43,48,46,45},{52,48,50,47}};
    final int[][][] arpBars = {
        {{62,65,69,65},{58,62,65,62},{55,58,62,58},{57,60,64,60}},
        {{65,69,72,69},{62,65,69,65},{58,62,65,62},{60,64,67,64}},
        {{60,63,67,63},{56,60,63,60},{55,58,62,58},{58,62,65,62}},
        {{57,60,64,60},{53,57,60,57},{55,59,62,59},{52,55,59,55}},
        {{55,58,62,58},{60,63,67,63},{58,62,65,62},{57,62,66,62}},
        {{64,67,71,67},{60,64,67,64},{62,66,69,66},{59,62,66,62}}
    };
    final int[][] melodies = {
        {74,0,77,0,76,0,74,0,70,0,74,0,72,0,0,0,67,0,70,0,69,0,65,0,69,0,0,0,0,0,0,0},
        {77,0,76,0,72,0,0,0,74,0,72,0,69,0,0,0,70,0,74,0,72,0,67,0,69,0,0,0,0,0,0,0},
        {72,0,0,75,74,0,72,0,68,0,72,0,67,0,0,0,70,0,67,0,65,0,67,0,63,0,0,0,0,0,0,0},
        {76,0,72,0,69,0,0,0,72,0,69,0,65,0,0,0,71,0,67,0,64,0,0,0,69,0,0,0,0,0,0,0},
        {74,0,0,70,67,0,0,0,75,0,72,0,67,0,0,0,74,0,70,0,69,0,0,0,70,0,0,0,0,0,0,0},
        {76,0,79,0,78,0,74,0,72,0,76,0,74,0,0,0,74,0,78,0,79,0,76,0,74,0,0,0,0,0,0,0}
    };
    final int[] stepLens = {3600, 3400, 3900, 3700, 3500, 3300};
    final short[] buf = new short[1024];
    long sIdxTotal = 0, lastStepG = -1;
    int lastTrk = currentTrack, stepsSw = 0, sfxRem = 0, sfxTp = 0;
    double pB = 0, pA = 0, pL = 0, sfxP = 0;

    while (audioRunning) {
      if (!viewVisible) { sfxFlags = 0; try { Thread.sleep(60); } catch (InterruptedException ignored) {} continue; }
      int trk = currentTrack;
      if (trk != lastTrk) { lastTrk = trk; stepsSw = 0; }
      int trig = sfxFlags;
      if (trig != 0) {
        sfxFlags = 0;
        if ((trig & 4) != 0) { sfxTp = 4; sfxRem = 2400; }
        else if ((trig & 2) != 0) { sfxTp = 2; sfxRem = 1700; }
        else if ((trig & 8) != 0) { sfxTp = 8; sfxRem = 2100; }
        else if ((trig & 1) != 0) { sfxTp = 1; sfxRem = 1100; }
        sfxP = 0;
      }
      boolean menu = (gameState == STATE_MENU), alive = (health > 0) || menu;
      float mV = musicMuted ? 0f : musicVolume, sV = sfxVolume;
      int stepSam = stepLens[trk];

      for (int i = 0; i < buf.length; i++) {
        long sIdx = sIdxTotal++, gStep = sIdx / stepSam;
        if (gStep != lastStepG) {
          lastStepG = gStep; stepsSw++;
          if (autoCycle && stepsSw >= 192) { stepsSw = 0; currentTrack = (currentTrack + 1) % TRACK_NAMES.length; trk = currentTrack; lastTrk = trk; }
        }
        int step = (int) (gStep % 32), inStep = (int) (sIdx % stepSam), bar = step / 8;
        double tSt = (double) inStep / stepSam, mMix = 0.0;
        if (mV > 0.005f) {
          double env = Math.min(1.0, inStep / 140.0) * Math.exp(-tSt * 2.8);
          pB += 440.0 * Math.pow(2.0, (bassBars[trk][bar] - 69) / 12.0) / sr;
          if (pB >= 1.0) pB -= 1.0;
          double bassS = (Math.sin(pB * Math.PI * 2.0) * 0.7 + (1.0 - 4.0 * Math.abs(pB - 0.5)) * 0.3) * env * (menu ? 0.18 : 0.22);
          pA += 440.0 * Math.pow(2.0, (arpBars[trk][bar][step % 4] - 69) / 12.0) / sr;
          if (pA >= 1.0) pA -= 1.0;
          double arpS = Math.sin(pA * Math.PI * 2.0) * env * 0.14;
          double leadS = 0.0;
          int mel = melodies[trk][step];
          if (mel > 0 && alive) {
            pL += 440.0 * Math.pow(2.0, (mel - 69) / 12.0) / sr;
            if (pL >= 1.0) pL -= 1.0;
            leadS = (Math.sin(pL * Math.PI * 2.0) * 0.75 + Math.sin(pL * Math.PI * 4.0) * 0.25)
                * Math.min(1.0, inStep / 150.0) * Math.exp(-tSt * 2.1) * 0.15;
          }
          mMix = (bassS + arpS + leadS) * mV;
        }
        double sMix = 0.0;
        if (sfxRem > 0 && sV > 0.005f) {
          sfxRem--;
          double f = (sfxTp == 1) ? 320.0 - (1100 - sfxRem) * 0.15 : (sfxTp == 2 ? 160.0 + (sfxRem / 1700.0) * 140.0 : (sfxTp == 4 ? 130.0 : (sfxRem > 1050 ? 587.0 : 880.0)));
          double a = (sfxTp == 1) ? 0.12 * (sfxRem / 1100.0) : (sfxTp == 2 ? 0.26 * (sfxRem / 1700.0) : (sfxTp == 4 ? 0.28 * (sfxRem / 2400.0) : 0.18 * (sfxRem / 2100.0)));
          sfxP += f / sr; if (sfxP >= 1.0) sfxP -= 1.0;
          sMix = Math.sin(sfxP * Math.PI * 2.0) * a * sV;
        }
        buf[i] = (short) (Math.max(-0.95, Math.min(0.95, mMix + sMix)) * 32767.0);
      }
      try { track.write(buf, 0, buf.length); } catch (Throwable t) { break; }
    }
    try { track.stop(); track.release(); } catch (Throwable ignored) {}
  }

  private void buildSprites() {
    buildGrassTiles();
    pineTreeBmp = makeSprite(
        ".........kk........./........kGGk......../.......kGLLGk......./.......kGLLGk......./......kDGGGGDk....../" +
        "......kGGLLGGk....../.....kDGLLLLGDk...../.....kDGGGGGGDk...../....kDDGGGGGGDDk..../.....kGLLGGLLGk...../" +
        "....kDGLLGGLLGDk..../...kDDGGGGGGGGDDk.../....kDGGGGGGGGDk..../...kGGLLGGGGLLGGk.../..kDDGLLGGGGLLGDDk../" +
        "..kDDGGGGGGGGGGDDk../...kDDGGGGGGGGDDk.../..kGGGLLGGGGLLGGGk../.kDDGGLLGGGGLLGGDDk./.kDDDGGGGGGGGGGDDDk./" +
        "..kkDDDDDDDDDDDDkk../....kkkkkbbkkkkk..../........kbbk......../........kBbk......../........kBbk......../" +
        "........kBbk......../........kbbk......../........kkkk........",
        "kDLGbB", new int[]{0xff1c2d19, 0xff275229, 0xff4f8f45, 0xff376e36, 0xff5b3a22, 0xff7c4f2f});

    oakTreeBmp = makeSprite(
        "......kkkkkkkk....../....kkGGLLLLGGkk..../...kGGLLLLLLLLGGk.../..kGLLGGGGGGGGLLGk../.kGLLGGGGLLGGGGLLGk./" +
        ".kGGGGGGLLLLGGGGGGk./kDGGGGGGGGGGGGGGGGDk/kDGGLLGGGGGGGGLLGGDk/kDDGGGGGGGGGGGGGGDDk/kDDDGGGDDDDDDGGGDDDk/" +
        ".kDDDDDDDDDDDDDDDDk./.kDDGGGGDDDDDDGGDDk./..kkDDDDDDDDDDDDkk../....kkkkkbbkkkkk..../........kBbk......../" +
        ".......kBBbk......../........kBbk......../........kBbk......../........kbbk......../.......kBbbBk......./.......kkkkkk.......",
        "kDLGbB", new int[]{0xff1e2f18, 0xff2c5b2a, 0xff619c49, 0xff427b38, 0xff593922, 0xff7a4f2f});

    stumpBmp = makeSprite(
        "....kkkkkk..../...kCCCCCCk.../..kCCcCCCcCk../..kCCCCCCCCk../...kBBbbBBk.../...kBbbbbBk.../" +
        "...kBbbbbBk.../.kBBbbbbbbBBk./.kkkkkkkkkkkk.",
        "kbBCc", new int[]{0xff26170d, 0xff5e3820, 0xff875532, 0xffd6a669, 0xffb3834d});

    woodWallBmp = makeSprite(
        "kkkkkkkkkkkkkkkk/kLLLLLLLLLLLLLLk/kLLLLLLLLLLLLLLk/kBBBBBBBBBBBBBBk/kkkkkkkkkkkkkkkk/kBBBBkBBBBkBBBBk/" +
        "kBbbBkBbbBkBbbBk/kBBBBkBBBBkBBBBk/kbbbbkbbbbkbbbbk/kkkkkkkkkkkkkkkk/kBBkBBBBBBkBBBBk/kbbkBbbbbBkBbbBk/" +
        "kBBkBBBBBBkBBBBk/kbbkbbbbbbkbbbbk/kbbbbbbbbbbbbbbk/kddddddddddddddk/kddddddddddddddk/kkkkkkkkkkkkkkkk",
        "kLBbd", new int[]{0xff26170d, 0xffba834f, 0xff915c31, 0xff704322, 0xff543118});

    stoneWallBmp = makeSprite(
        "kkkkkkkkkkkkkkkk/kLLLLLLLLLLLLLLk/kLLLLLLLLLLLLLLk/kMMMMMMMMMMMMMMk/kkkkkkkkkkkkkkkk/kMMMMMkMMMkMMMMk/" +
        "kMLLLMkMLMkMLLMk/kMMMMMkMMMkMMMMk/kDDDDDkDDDkDDDDk/kkkkkkkkkkkkkkkk/kMMMkMMMMMMkMMMk/kMLMkMLLLLMkMLMk/" +
        "kMMMkMMMMMMkMMMk/kDDDkDDDDDDkDDDk/kDDDDDDDDDDDDDDk/kddddddddddddddk/kddddddddddddddk/kkkkkkkkkkkkkkkk",
        "kLMDd", new int[]{0xff1e2228, 0xffb4bec7, 0xff869099, 0xff626b73, 0xff495057});

    gateClosedBmp = makeSprite(
        "kkkk........kkkk/kBBk........kBBk/kBBkkkkkkkkkkBBk/kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/" +
        "kBBkkkkkkkkkkBBk/kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/kBBkkkkkkkkkkBBk/" +
        "kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kbbkIIkIIkIIkbbk/kbbkkkkkkkkkkbbk/kbbk........kbbk/kkkk........kkkk",
        "kBbI", new int[]{0xff20160d, 0xff9c6638, 0xff6b4322, 0xff7d8a96});

    gateOpenBmp = makeSprite(
        "kkkk........kkkk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/" +
        "kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/" +
        "kBBk........kBBk/kBBk........kBBk/kbbk........kbbk/kbbk........kbbk/kbbk........kbbk/kkkk........kkkk",
        "kBb", new int[]{0xff20160d, 0xff9c6638, 0xff6b4322});

    campfireBmps[0] = makeSprite(
        ".......kk......./......kYYk....../.....kOYYOk...../.....kROOYk...../....kRROYYOk..../....kRRROORk..../" +
        "...kkBBRRBBkk.../..kSSBBBBBBSSk../.kSMMSbbbbSMMSk./.kSMMSkBBkSMMSk./.kSSSSkbbkSSSSk./..kSSkSSSSkSSk../" +
        "...kSSSSSSSSk.../....kkkkkkkk....",
        "kYORBbSM", new int[]{0xff201816, 0xffffe666, 0xffff8824, 0xffe03b1f, 0xff85522d, 0xff59341c, 0xff78818a, 0xffa6b0ba});

    campfireBmps[1] = makeSprite(
        "........kk....../.......kYYk...../......kOYYOk..../....kkROOYOk..../....kOYOYYOk..../....kRROOORk..../" +
        "...kkBBRRBBkk.../..kSSBBBBBBSSk../.kSMMSbbbbSMMSk./.kSMMSkBBkSMMSk./.kSSSSkbbkSSSSk./..kSSkSSSSkSSk../" +
        "...kSSSSSSSSk.../....kkkkkkkk....",
        "kYORBbSM", new int[]{0xff201816, 0xffffe666, 0xffff8824, 0xffe03b1f, 0xff85522d, 0xff59341c, 0xff78818a, 0xffa6b0ba});

    pondFullBmp = makeSprite(
        "......kkkkkkkkkkkk....../....kkBBBBBBBBBBBBkk..../..kkBBWWWWWWWWWWWWBBkk../.kBWWWWWWWWWWWWWWWWWWBk./" +
        ".kBWWLLLLWWWWWWWWWWWWBk./kBWWLLWWWWWWWWLLWWWWWWBk/kBWWWWWWWWWWWLLLLWWWWWBk/kBWWWWWWDDDDWWWWWWWWWWBk/" +
        "kBWWWWDDDDDDDDWWWWWWWWBk/kBWWWWWDDDDDDWWWWLLWWWBk/.kBWWWWWWWWWWWWWWLLWWBk./.kBWWWWWWLLWWWWWWWWWWBk./" +
        "..kkBWWWWWWWWWWWWWWBkk../....kkBBBBBBBBBBBBkk..../......kkkkkkkkkkkk......",
        "kBWDL", new int[]{0xff2a3b1f, 0xff8c7d52, 0xff2c7ec9, 0xff205ea3, 0xff7fd0ff});

    pondDryBmp = makeSprite(
        "......kkkkkkkkkkkk....../....kkBBBBBBBBBBBBkk..../..kkBBMMMMMMMMMMMMBBkk../.kBMMMMMMMMMMMMMMMMMMBk./" +
        ".kBMMMMDDDDDDDDMMMMMMBk./kBMMMDDDDDDDDDDDDMMMMMBk/kBMMMDDDDWWDDDDDDMMMMMBk/kBMMMDDDWWWWDDDDDMMMMMBk/" +
        "kBMMMMDDDDDDDDDDDMMMMMBk/kBMMMMMDDDDDDDDDMMMMMMBk/.kBMMMMMMMMMMMMMMMMMMBk./.kBMMMMMMMMMMMMMMMMMMBk./" +
        "..kkBMMMMMMMMMMMMMMBkk../....kkBBBBBBBBBBBBkk..../......kkkkkkkkkkkk......",
        "kBMDW", new int[]{0xff2a3b1f, 0xff8c7d52, 0xff6e603d, 0xff54492e, 0xff3f6c8a});

    berryBushRipeBmp = makeSprite(
        "....kkkkkk..../..kkGGLLGGkk../.kGGRRGGLLGGk./kGLLRRGGGGLLGk/kGGGGGGRRGGGGk/kDDRRGRRRGGDDk/" +
        "kDDDDGGGGDDDDk/kDGRRGDDDRRGDk/.kDDGGGGDDDDk./..kkDDDDDDkk../....kkkkkk....",
        "kDLGR", new int[]{0xff1a2b17, 0xff254d24, 0xff589444, 0xff396e35, 0xffe0343e});

    berryBushBareBmp = makeSprite(
        "....kkkkkk..../..kkGGLLGGkk../.kGGGGGGLLGGk./kGLLGGGGGGLLGk/kGGGGGGGGGGGGk/kDDGGGGGGGGDDk/" +
        "kDDDDGGGGDDDDk/kDGGGGDDDDGGDk/.kDDGGGGDDDDk./..kkDDDDDDkk../....kkkkkk....",
        "kDLG", new int[]{0xff1a2b17, 0xff254d24, 0xff589444, 0xff396e35});

    foodDropBmp = makeSprite(
        "....kGk.../..kkkkkk../.kRRRRRRk./kRRHRRRRRk/kRRRRRRRRk/kRRRRddRRk/.kRRddddk./..kkkkkk..",
        "kGRHd", new int[]{0xff241111, 0xff549c3d, 0xffd93232, 0xffff8c8c, 0xff9c1e1e});

    logBmp = makeSprite(
        "....kkkk../...kCCCBk./..kCCBBbk./..kBBbbbk./.kBBbbbk../.kBbbbbk../kBBbbbk.../kBbbbk..../kBbbk...../kbbk....../.kk.......",
        "kbBC", new int[]{0xff26170d, 0xff643d22, 0xff8a5733, 0xffd6a669});

    rockBmp = makeSprite(
        "....kkkk..../..kkLLLLkk../.kLLMMMMMMk./kLLMMMMMMMMk/kLMMMMMMMMDk/kMMMMMMMMDDk/kMMMMDDDDDDk/.kDDDDDDDDk./..kkkkkkkk..",
        "kDML", new int[]{0xff23282e, 0xff5c646b, 0xff838c94, 0xffb3bcc4});

    int[] pPal = {0xff1c1816, 0xff7c4b2a, 0xff5b351c, 0xffe8b78f, 0xff1f1f24, 0xff326fc4, 0xff224e8f, 0xff2e3440, 0xff543622};
    playerRight[0] = makeSprite(
        "....kkkkkk..../...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../..kSSSSSSSSk../" +
        "...kkSSSSkk.../.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../...kPPPPPPk.../" +
        "...kPPkkPPk.../...kPP..PPk.../...kRR..RRk.../...kkk..kkk...", "kHhSKBbPR", pPal);
    playerRight[1] = makeSprite(
        "............../....kkkkkk..../...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../" +
        "..kSSSSSSSSk../...kkSSSSkk.../.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../" +
        "...kPPPPPPk.../..kPPk..kPPk../..kRRk..kRRk../..kkk....kkk..", "kHhSKBbPR", pPal);
    playerLeft[0] = flipHorizontal(playerRight[0]); playerLeft[1] = flipHorizontal(playerRight[1]);

    int[] z0Pal = {0xff1a1f18, 0xff88a67e, 0xff6b8763, 0xff1d231b, 0xff8a3638, 0xff612325, 0xff3e393d, 0xff2c2627};
    int[] z1Pal = {0xff1c1f14, 0xffa8bd6e, 0xff849950, 0xffcc2222, 0xffb3682e, 0xff82461b, 0xff3a3c42, 0xff282422};
    int[] z2Pal = {0xff15171c, 0xff5a7858, 0xff40573e, 0xffff3838, 0xff555066, 0xff3b3747, 0xff2c2f38, 0xff1f1d21};
    String zA = "....kkkkkk..../...kGGGGGGk.../..kGgGGGGGGk../..kGGKGGGGKk../..kGGGGGGGGk../...kkGGGGkk.../" +
        "..kRRRRRRRRk../..kRRrRRRRGGGk/..kRRrRRRGGGGk/..kRRRRRRkkkk./...kPPPPPPk.../...kPPkkPPk.../" +
        "...kPP..PPk.../...kdd..ddk.../...kkk..kkk...";
    String zB = "............../....kkkkkk..../...kGGGGGGk.../..kGgGGGGGGk../..kGGKGGGGKk../..kGGGGGGGGk../" +
        "...kkGGGGkk.../.kRRRRRRRRRRk./..kRRrRRRRGGGk/..kRRrRRRGGGGk/..kRRRRRRkkkk./...kPPPPPPk.../" +
        "..kPPk..kPPk../..kddk..kddk../..kkk....kkk..";
    zombieRight[0][0] = makeSprite(zA, "kGgKRrPd", z0Pal); zombieRight[0][1] = makeSprite(zB, "kGgKRrPd", z0Pal);
    zombieRight[1][0] = makeSprite(zA, "kGgKRrPd", z1Pal); zombieRight[1][1] = makeSprite(zB, "kGgKRrPd", z1Pal);
    zombieRight[2][0] = makeSprite(
        "....kkkkkkkk..../...kGGGGGGGGk../..kGgGGGGGGGGk./..kGGGKGGGGKGk./..kGGGGGGGGGGk./...kkGGGGGGkk.../" +
        ".kkRRRRRRRRRRkk./kRRRRrRRRRrRRGGG/kRRRRrRRRRrRRGGG/kRRRRRRRRRRRRkkk/..kRRRRRRRRRRk../" +
        "..kPPPPkkPPPPk../..kPPPP..PPPPk../..kPPPP..PPPPk../..kdddd..ddddk../..kkkkk..kkkkk..", "kGgKRrPd", z2Pal);
    zombieRight[2][1] = makeSprite(
        "................/....kkkkkkkk..../...kGGGGGGGGk../..kGgGGGGGGGGk./..kGGGKGGGGKGk./..kGGGGGGGGGGk./" +
        "...kkGGGGGGkk.../.kkRRRRRRRRRRkk./kRRRRrRRRRrRRGGG/kRRRRrRRRRrRRGGG/kRRRRRRRRRRRRkkk/..kRRRRRRRRRRk../" +
        "..kPPPPkkPPPPk../.kPPPPk..kPPPPk./.kddddk..kddddk./.kkkkk....kkkkk.", "kGgKRrPd", z2Pal);
    for (int v = 0; v < 3; v++) { zombieLeft[v][0] = flipHorizontal(zombieRight[v][0]); zombieLeft[v][1] = flipHorizontal(zombieRight[v][1]); }

    iconHeart = makeSprite(".kk...kk./kRRk.kRRk/kHRRkkRRk/kHRRRRRRk/kRRRRRRRk/.kRRRRRk./..kRRRk../...kRk.../....k....", "kRH", new int[]{0xff181014, 0xffd83b3b, 0xfff58080});
    iconHunger = makeSprite("....kkkk./...kMMMMk/..kMHMMMk/..kMMMMMk/.kkMMMMk./kBBkkk.../kBkk...../kkk......", "kMHB", new int[]{0xff20140a, 0xffc66f2b, 0xffe8964e, 0xffe8dec8});
    iconThirst = makeSprite("....k..../...kBk.../..kBBBk../.kBHBBBk./.kBHBBBk./kBBBBBBBk/kBBBBBBBk/.kBBBBBk./..kkkkk..", "kBH", new int[]{0xff101c2a, 0xff3b94e8, 0xff94d2ff});
    iconGear = makeSprite("....kkk..../.kk.kWk.kk./kWWkkWkkWWk/.kWWWWWkk../kkWWkkkWWkk/kWWk...kWWk/kkWWkkkWWkk/..kkWWWWk../kWWkkWkkWWk/.kk.kWk.kk./....kkk....", "kW", new int[]{0xff141820, 0xffd8e2f0});
  }

  private void buildGrassTiles() {
    for (int v = 0; v < grassTiles.length; v++) {
      Bitmap bmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
      int base = (v % 2 == 0) ? 0xff678d44 : 0xff6b9147;
      for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
        int h = Math.abs((x * 374761393) ^ (y * 668265263) ^ (v * 982451653));
        bmp.setPixel(x, y, (h % 11 == 0) ? 0xff60853f : (h % 13 == 0 ? 0xff72994c : base));
      }
      if (v == 1 || v == 2) { drawTuft(bmp, 3, 5); drawTuft(bmp, 10, 11); }
      else if (v == 3) drawTuft(bmp, 6, 8);
      else if (v == 4) {
        int[] dx = {5,6,7,8,4,5,6,7,8,9,5,6,7,8}, dy = {6,6,6,6,7,7,7,7,7,7,8,8,8,8};
        for (int i = 0; i < dx.length; i++) bmp.setPixel(dx[i], dy[i], (i % 3 == 0) ? 0xff7d7042 : 0xff8a7c4b);
      } else if (v == 5) { drawFlower(bmp, 4, 5); drawFlower(bmp, 11, 10); }
      grassTiles[v] = bmp;
    }
  }

  private static void drawTuft(Bitmap b, int x, int y) { b.setPixel(x, y, 0xff496c2e); b.setPixel(x + 2, y, 0xff496c2e); b.setPixel(x + 1, y + 1, 0xff496c2e); b.setPixel(x + 1, y, 0xff7fa756); }
  private static void drawFlower(Bitmap b, int x, int y) { b.setPixel(x, y - 1, 0xfff5f5e6); b.setPixel(x, y + 1, 0xfff5f5e6); b.setPixel(x - 1, y, 0xfff5f5e6); b.setPixel(x + 1, y, 0xfff5f5e6); b.setPixel(x, y, 0xffe8c547); }
  private static Bitmap flipHorizontal(Bitmap src) { Matrix m = new Matrix(); m.preScale(-1f, 1f); return Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, false); }

  private static Bitmap makeSprite(String packed, String keys, int[] colors) {
    String[] rows = packed.split("/");
    int h = rows.length, w = 0;
    for (String r : rows) if (r.length() > w) w = r.length();
    Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    for (int y = 0; y < h; y++) {
      String row = rows[y];
      for (int x = 0; x < row.length(); x++) {
        char ch = row.charAt(x);
        if (ch == '.') continue;
        int idx = keys.indexOf(ch);
        if (idx >= 0 && idx < colors.length) bmp.setPixel(x, y, colors[idx]);
      }
    }
    return bmp;
  }
}
