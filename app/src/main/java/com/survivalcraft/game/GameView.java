

package com.survivalcraft.game;

import android.content.Context;

import android.content.SharedPreferences;

import android.content.res.Configuration;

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

import android.view.InputDevice;

import android.view.KeyEvent;

import android.view.MotionEvent;

import android.view.View;

import android.view.WindowInsets;

import java.util.ArrayList;

import java.util.Collections;

import java.util.Comparator;

import java.util.HashMap;

import java.util.HashSet;

import java.util.Iterator;

import java.util.Locale;

import java.util.Map;

import java.util.Random;

public class GameView extends View {

  private static final float VIRTUAL_HEIGHT = 270f, SWING_DURATION = 0.22f, GRID_SIZE = 16f;

  private static final int TREE_CELL = 28;

  private static final int STATE_MENU = 0, STATE_PLAYING = 1;

  private static final int ST_WOOD = 0, ST_STONE = 1, ST_GATE = 2, ST_FIRE = 3, ST_SPIKE = 4, ST_TOWER = 5;

  private static final int AN_DEER = 0, AN_RABBIT = 1, AN_FOX = 2, AN_CHICKEN = 3;

  private static final int[] COST_W = {2, 0, 3, 4, 2, 8}, COST_S = {0, 2, 1, 2, 1, 6};

  private static final String[] ST_NAMES = {"Wood Wall", "Stone Wall", "Player Gate", "Campfire", "Spike Trap", "Watchtower"};

  private static final String[] TRACK_NAMES = {"1. Forest Dawn", "2. Snowfall", "3. Desert Wind", "4. Ruined Echo"};

  private final SharedPreferences prefs;

  private final GameBuildings buildingManager = new GameBuildings();

  private final HashSet<Long> generatedSectors = new HashSet<>();

  private final Paint spritePaint = new Paint(), fadePaint = new Paint(), flashPaint = new Paint(), hurtPaint = new Paint();

  private final Paint uiPaint = new Paint(Paint.ANTI_ALIAS_FLAG), shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

  private final Random random = new Random(7);

  private final Bitmap[] grassTiles = new Bitmap[8], snowTiles = new Bitmap[3], sandTiles = new Bitmap[3], roadTiles = new Bitmap[2], campfireBmps = new Bitmap[2];

  private final Bitmap[][] pathTiles = new Bitmap[16][2], lakeTiles = new Bitmap[16][2], snowLakeTiles = new Bitmap[16][2];

  private final Bitmap[] pathCorners = new Bitmap[4], lakeCorners = new Bitmap[4], snowLakeCorners = new Bitmap[4];

  private final Bitmap[] forestTrees = new Bitmap[6], fernBmps = new Bitmap[2], mushroomBmps = new Bitmap[3], flowerPatchBmps = new Bitmap[3];

  private final Bitmap[] playerRight = new Bitmap[2], playerLeft = new Bitmap[2];

  private final Bitmap[][] zombieRight = new Bitmap[3][2], zombieLeft = new Bitmap[3][2];

  private final Bitmap[][] animalRight = new Bitmap[4][2], animalLeft = new Bitmap[4][2];

  private Bitmap sidewalkBmp, ruinWallBmp, rubbleBmp, wreckedCarBmp, streetlampBmp, pebblePatchBmp, lilyPadBmp;

  private Bitmap pineTreeBmp, oakTreeBmp, snowPineBmp, stumpBmp, logBmp, rockBmp, snowRockBmp, cactusBmp;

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

  private boolean touchMoving = false, moving = false;

  // Chromebook keyboard & mouse/trackpad state

  private final boolean isChromebook;

  private boolean usedKeyboardOrMouse = false;

  private boolean kbUp = false, kbDown = false, kbLeft = false, kbRight = false;

  private boolean mouseAiming = false;

  private float mouseScreenX = 0f, mouseScreenY = 0f;

  private volatile int health = 100;

  private int hunger = 100, thirst = 100, wood = 0, stone = 0, kills = 0, bestKills = 0;

  private boolean newBestThisRun = false;

  private int batDamage = 1, batLevel = 1, reachLevel = 1;

  private float hungerDrainTimer = 0f, thirstDrainTimer = 0f, starveDrainTimer = 0f;

  private float survivalSeconds = 0f, spawnTimer = 0f, animalSpawnTimer = 0f, resourceRespawnTimer = 0f;

  private long lastFrameNs = 0L;

  private volatile boolean musicMuted = false, autoCycle = true, viewVisible = true, audioRunning = false;

  private volatile float musicVolume = 0.70f, sfxVolume = 0.80f;

  private volatile int currentTrack = 0, sfxFlags = 0;

  private Thread audioThread;

  private final ArrayList<Zombie> zombies = new ArrayList<>();

  private final ArrayList<Animal> animals = new ArrayList<>();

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

    float x, y, vx, vy, speed, attackCooldown, spikeCooldown, hitFlash, animOffset, wanderTimer, wx, wy;

    int variant, hp, damage;

    boolean alive = true, facingRight = true, alert = false;

    Zombie(float x, float y, int v, float anim) {

      this.x = x; this.y = y; this.variant = v; this.animOffset = anim;

      if (v == 1) { hp = 1; speed = 38f; damage = 6; }

      else if (v == 2) { hp = 4; speed = 17f; damage = 13; }

      else { hp = 2; speed = 24f; damage = 8; }

    }

  }

  private static class Animal {

    float x, y, vx, vy, speed, animOffset, stateTimer, dirX, dirY, hopPhase, hitFlash;

    int type, hp;

    boolean alive = true, facingRight = true, fleeing = false, movingNow = false;

    Animal(float x, float y, int t, float anim) {

      this.x = x; this.y = y; this.type = t; this.animOffset = anim;

      if (t == AN_DEER) { hp = 2; speed = 46f; }

      else if (t == AN_RABBIT) { hp = 1; speed = 50f; }

      else if (t == AN_FOX) { hp = 2; speed = 47f; }

      else { hp = 1; speed = 36f; }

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

    int alpha = 255;

    Bitmap bmp;

  }

  private final Comparator<DrawItem> ySorter = new Comparator<DrawItem>() {

    @Override public int compare(DrawItem a, DrawItem b) { return Float.compare(a.sortY, b.sortY); }

  };

  public GameView(Context c) {

    super(c);

    setFocusable(true);

    setFocusableInTouchMode(true);

    isChromebook = c.getPackageManager().hasSystemFeature("android.hardware.type.pc")

        || c.getResources().getConfiguration().keyboard == Configuration.KEYBOARD_QWERTY;

    usedKeyboardOrMouse = isChromebook;

    prefs = c.getSharedPreferences("survivalcraft_prefs", Context.MODE_PRIVATE);

    bestKills = prefs.getInt("best_kills", 0);

    spritePaint.setFilterBitmap(false); spritePaint.setDither(false); spritePaint.setAntiAlias(false);

    fadePaint.setFilterBitmap(false); fadePaint.setDither(false); fadePaint.setAntiAlias(false);

    flashPaint.setFilterBitmap(false); flashPaint.setColorFilter(new PorterDuffColorFilter(0xffffffff, PorterDuff.Mode.SRC_ATOP));

    hurtPaint.setFilterBitmap(false); hurtPaint.setColorFilter(new PorterDuffColorFilter(0xffff3b3b, PorterDuff.Mode.SRC_ATOP));

    shadowPaint.setColor(0x4a0b1c08);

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

    float base = isChromebook ? 16f * dp : 62f * dp;

    return Math.max(base, insetR + 12f * dp);

  }

  private void clearInputState() {

    kbUp = kbDown = kbLeft = kbRight = false;

    touchMoving = false;

    moving = false;

    movePointerId = -1;

    joyX = joyY = 0f;

    draggingSlider = 0;

  }

  private void updateAimTowardWorld(float wX, float wY) {

    float dx = wX - px, dy = wY - py;

    float d = (float) Math.hypot(dx, dy);

    if (d > 1f) {

      aimX = dx / d;

      aimY = dy / d;

      if (Math.abs(dx) > 1f) facingRight = dx >= 0f;

    }

  }

  private boolean overlapsBuilding(float x, float y, float pad) {

    for (GameBuildings.Building b : buildingManager.buildings) {

      if (x >= b.x - pad && x <= b.x + b.w + pad && y >= b.y - pad && y <= b.y + b.h + pad) return true;

    }

    return false;

  }

  private static boolean overlapsLakeRect(float x, float y, float w, float h) {

    for (float sx = x - 8f; sx <= x + w + 8f; sx += 16f) {

      for (float sy = y - 8f; sy <= y + h + 8f; sy += 16f) {

        if (isLakeAt(sx, sy)) return true;

      }

    }

    return false;

  }

  private void checkProceduralSpawns() {

    int csx = ((int) Math.floor(px / GRID_SIZE) + 8) >> 4;

    int csy = ((int) Math.floor(py / GRID_SIZE) + 8) >> 4;

    for (int sx = csx - 3; sx <= csx + 3; sx++) {

      for (int sy = csy - 3; sy <= csy + 3; sy++) {

        long key = (((long) sx) << 32) | (sy & 0xffffffffL);

        if (generatedSectors.add(key)) {

          spawnSectorBuildings(sx, sy);

        }

      }

    }

  }

  private void addBuildingIfDry(float bx, float by, float bw, float bh, int type, int bBiome, String name) {

    if (!overlapsLakeRect(bx, by, bw, bh)) {

      buildingManager.buildings.add(new GameBuildings.Building(bx, by, bw, bh, type, bBiome, name));

    }

  }

  private void spawnSectorBuildings(int sx, int sy) {

    float cx = sx * 256f, cy = sy * 256f;

    int bType = getBiome(cx, cy);

    int bBiome = GameBuildings.BIOME_GRASS;

    if (bType == BIOME_DESERT) bBiome = GameBuildings.BIOME_DESERT;

    else if (bType == BIOME_SNOW) bBiome = GameBuildings.BIOME_SNOW;

    else if (bType == BIOME_CITY) bBiome = GameBuildings.BIOME_CITY;

    float bw = 96f, bh = 74f;

    int h = cellHash(sx, sy);

    if (sx == 0 && sy == 0) {

      // Keep spawn open for trees, lakes, and animals while placing 2 nearby safe shelters

      addBuildingIfDry(120f, -110f, bw, bh, GameBuildings.TYPE_FAMILY_HOUSE, bBiome, "Cottage");

      addBuildingIfDry(-155f, -120f, bw, bh, GameBuildings.TYPE_HARDWARE, bBiome, "Workshop");

    } else if (isCitySector(sx, sy)) {

      addBuildingIfDry(cx - 125f, cy - 105f, bw, bh, GameBuildings.TYPE_FAMILY_HOUSE, bBiome, "Cottage");

      addBuildingIfDry(cx + 25f,  cy - 105f, bw, bh, GameBuildings.TYPE_PHARMACY,     bBiome, "Market");

      addBuildingIfDry(cx - 125f, cy + 25f,  bw, bh, GameBuildings.TYPE_CLINIC,       bBiome, "Clinic");

      addBuildingIfDry(cx + 25f,  cy + 25f,  bw, bh, GameBuildings.TYPE_HARDWARE,     bBiome, "Workshop");

      if ((h % 5) == 0) {

        addBuildingIfDry(cx - 40f, cy - 30f, bw, bh, GameBuildings.TYPE_DINER, bBiome, "Roadside Haven");

      }

    } else if ((h % 4) == 0) {

      float offX = ((h % 7) - 3) * 20f, offY = (((h >> 4) % 7) - 3) * 20f;

      addBuildingIfDry(cx + offX - 48f, cy + offY - 37f, bw, bh, GameBuildings.TYPE_FAMILY_HOUSE, bBiome, "Cabin");

    }

  }

  private void resetWorld() {

    px = 0f; py = 0f;

    health = 100; hunger = 100; thirst = 100;

    wood = 0; stone = 0; kills = 0; newBestThisRun = false;

    batDamage = 1; batLevel = 1; reachLevel = 1;

    facingRight = true; aimX = 1f; aimY = 0f;

    touchMoving = false; moving = false; movePointerId = -1; joyX = joyY = 0f;

    mouseAiming = false;

    swingTimer = 0f; playerHurtFlash = 0f; drinkCooldown = 0f; campfireHealTimer = 0f;

    shakeTimer = 0f; dayTime = 0.15f;

    hungerDrainTimer = 0f; thirstDrainTimer = 0f; starveDrainTimer = 0f;

    survivalSeconds = 0f; spawnTimer = 0f; animalSpawnTimer = 0f; resourceRespawnTimer = 0f;

    buildMode = false; settingsOpen = false; craftOpen = false;

    hasMoved = false; hasAttacked = false; hintFadeTimer = 1.0f; hintDismissed = false;

    zombies.clear(); animals.clear(); resources.clear(); ponds.clear(); berryBushes.clear();

    foodDrops.clear(); bolts.clear(); floatingTexts.clear(); choppedTrees.clear(); structures.clear();

    buildingManager.buildings.clear();

    generatedSectors.clear();

    checkProceduralSpawns();

    for (int i = 0; i < 28; i++) {

      float rx = random.nextInt(440) - 220, ry = random.nextInt(280) - 140;

      if (Math.hypot(rx, ry) < 28) rx += 40;

      if (!isSolidImpassable((int) Math.floor(rx / GRID_SIZE), (int) Math.floor(ry / GRID_SIZE)) && !overlapsBuilding(rx, ry, 18f))

        resources.add(new Resource(rx, ry, i % 2));

    }

    for (int i = 0; i < 3; i++) spawnPondAtAngle(125f, 270f);

    spawnBushAtAngle(55f, 110f);

    spawnBushAtAngle(85f, 145f);

    for (int i = 0; i < 7; i++) spawnBushAtAngle(140f, 290f);

    for (int i = 0; i < 6; i++) spawnZombieNearPlayer(105f, 195f);

    for (int i = 0; i < 10; i++) spawnAnimalNearPlayer(45f, 185f);

  }

  private void spawnPondAtAngle(float minD, float maxD) {

    for (int t = 0; t < 12; t++) {

      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);

      float x = px + (float) Math.cos(a) * d, y = py + (float) Math.sin(a) * d;

      if (getBiome(x, y) != BIOME_CITY && !isLakeAt(x, y) && !overlapsBuilding(x, y, 30f)) { ponds.add(new Pond(x, y)); return; }

    }

  }

  private void spawnBushAtAngle(float minD, float maxD) {

    for (int t = 0; t < 12; t++) {

      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);

      float x = px + (float) Math.cos(a) * d, y = py + (float) Math.sin(a) * d;

      if (!isSolidImpassable((int) Math.floor(x / GRID_SIZE), (int) Math.floor(y / GRID_SIZE)) && !overlapsBuilding(x, y, 16f)) { berryBushes.add(new BerryBush(x, y)); return; }

    }

  }

  private void spawnZombieNearPlayer(float minD, float maxD) {

    for (int attempt = 0; attempt < 14; attempt++) {

      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);

      float zx = px + (float) Math.cos(a) * d, zy = py + (float) Math.sin(a) * d;

      int gx = (int) Math.floor(zx / GRID_SIZE), gy = (int) Math.floor(zy / GRID_SIZE);

      if (isSolidImpassable(gx, gy) || structures.containsKey(gridKey(gx, gy)) || overlapsBuilding(zx, zy, 8f)) continue;

      float roll = random.nextFloat();

      int v = (kills >= 5 && roll < 0.22f) ? 1 : (kills >= 10 && roll > 0.84f ? 2 : 0);

      zombies.add(new Zombie(zx, zy, v, random.nextFloat() * 10f));

      return;

    }

  }

  private void spawnAnimalNearPlayer(float minD, float maxD) {

    for (int attempt = 0; attempt < 14; attempt++) {

      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);

      float ax = px + (float) Math.cos(a) * d, ay = py + (float) Math.sin(a) * d;

      int gx = (int) Math.floor(ax / GRID_SIZE), gy = (int) Math.floor(ay / GRID_SIZE);

      if (isSolidImpassable(gx, gy) || structures.containsKey(gridKey(gx, gy)) || overlapsBuilding(ax, ay, 8f)) continue;

      int biome = getBiome(ax, ay);

      int type;

      float r = random.nextFloat();

      if (biome == BIOME_SNOW) type = (r < 0.55f) ? AN_FOX : AN_RABBIT;

      else if (biome == BIOME_DESERT) type = (r < 0.65f) ? AN_RABBIT : AN_CHICKEN;

      else {

        if (r < 0.30f) type = AN_DEER;

        else if (r < 0.62f) type = AN_RABBIT;

        else if (r < 0.82f) type = AN_FOX;

        else type = AN_CHICKEN;

      }

      animals.add(new Animal(ax, ay, type, random.nextFloat() * 10f));

      return;

    }

  }

  private static float hash2D(int ix, int iy) {

    int h = (ix * 374761393) ^ (iy * 668265263) ^ 0x5bd1e995;

    h = (h ^ (h >> 13)) * 1274126177;

    return ((h ^ (h >> 16)) & 0x7fffffff) / (float) 0x7fffffff;

  }

  private static float smoothNoise(float x, float y) {

    int ix = (int) Math.floor(x), iy = (int) Math.floor(y);

    float fx = x - ix, fy = y - iy;

    float ux = fx * fx * (3f - 2f * fx), uy = fy * fy * (3f - 2f * fy);

    float a = hash2D(ix, iy), b = hash2D(ix + 1, iy);

    float c = hash2D(ix, iy + 1), d = hash2D(ix + 1, iy + 1);

    return a + (b - a) * ux + (c - a) * uy + (a - b - c + d) * ux * uy;

  }

  private static float fbmNoise(float x, float y) {

    return smoothNoise(x, y) * 0.65f + smoothNoise(x * 2.03f + 17.1f, y * 2.03f - 9.4f) * 0.35f;

  }

  private static final int BIOME_FOREST = 0, BIOME_SNOW = 1, BIOME_DESERT = 2, BIOME_CITY = 3;

  private static int getBiome(float wx, float wy) {

    int gx = (int) Math.floor(wx / GRID_SIZE), gy = (int) Math.floor(wy / GRID_SIZE);

    if (isCitySector((gx + 8) >> 4, (gy + 8) >> 4)) return BIOME_CITY;

    if (Math.hypot(wx, wy) < 150f) return BIOME_FOREST;

    float temp = fbmNoise(wx * 0.0014f + 3.1f, wy * 0.0014f - 2.7f);

    if (temp < 0.30f) return BIOME_SNOW;

    if (temp > 0.72f) return BIOME_DESERT;

    return BIOME_FOREST;

  }

  private static long gridKey(int gx, int gy) { return (((long) gx) << 32) | (gy & 0xffffffffL); }

  private static int cellHash(int tx, int ty) { return ((tx * 73856093) ^ (ty * 19349663) ^ 0x5bd1e995) & 0x7fffffff; }

  private static boolean isLakeAt(float wx, float wy) {

    if (Math.hypot(wx, wy) < 34f) return false;

    int gx = (int) Math.floor(wx / GRID_SIZE), gy = (int) Math.floor(wy / GRID_SIZE);

    if (isCityTile(gx, gy)) return false;

    // Guaranteed big scenic lake near spawn

    float dx = wx + 108f, dy = wy - 64f;

    float dSpawnLake = (float) Math.hypot(dx * 0.92f, dy * 1.12f);

    float warp = (fbmNoise(wx * 0.025f, wy * 0.025f) - 0.5f) * 26f;

    if (dSpawnLake + warp < 46f) return true;

    int biome = getBiome(wx, wy);

    float lv = fbmNoise(wx * 0.0062f - 4.2f, wy * 0.0062f + 7.9f);

    if (biome == BIOME_DESERT) return lv > 0.75f;

    return lv > 0.655f;

  }

  private static boolean isLakeTile(int tx, int ty) {

    return isLakeAt(tx * 16f + 8f, ty * 16f + 8f);

  }

  private static boolean isForestPath(float wx, float wy) {

    if (getBiome(wx, wy) != BIOME_FOREST || isLakeAt(wx, wy)) return false;

    if (Math.hypot(wx, wy) < 22f) return true;

    float hTrail = (float) (Math.sin(wx * 0.017) * 34.0 + Math.cos(wx * 0.007) * 20.0);

    if (Math.abs(wy - hTrail) < 12f) return true;

    float vTrail = (float) (Math.cos(wy * 0.016) * 36.0 + Math.sin(wy * 0.008) * 18.0);

    if (Math.abs(wx - vTrail) < 12f) return true;

    return false;

  }

  private static boolean isForestPathTile(int tx, int ty) {

    if (isCityTile(tx, ty) || isLakeTile(tx, ty)) return false;

    return isForestPath(tx * 16f + 8f, ty * 16f + 8f);

  }

  private static boolean isCitySector(int sx, int sy) {

    if (Math.abs(sx) <= 1 && Math.abs(sy) <= 1) return false;

    return (cellHash(sx, sy) % 7) == 0;

  }

  private static boolean isCityTile(int gx, int gy) {

    return isCitySector((gx + 8) >> 4, (gy + 8) >> 4);

  }

  private static boolean isCityRoad(int lx, int ly) { return lx == 6 || lx == 7 || ly == 7 || ly == 8; }

  private static boolean isCitySidewalk(int lx, int ly) { return !isCityRoad(lx, ly) && (lx == 5 || lx == 8 || ly == 6 || ly == 9); }

  private static boolean isCityBuildingTile(int gx, int gy) { return false; }

  private boolean isWreckedCarTile(int gx, int gy) {

    if (!isCityTile(gx, gy)) return false;

    float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;

    if (overlapsBuilding(wx, wy, 16f)) return false;

    int sx = (gx + 8) >> 4, sy = (gy + 8) >> 4, lx = (gx + 8) & 15, ly = (gy + 8) & 15, h = cellHash(sx, sy);

    return (lx == 6 && ly == (2 + (h % 3))) || (ly == 7 && lx == (11 + ((h >> 3) % 3)));

  }

  private boolean isStreetlampTile(int gx, int gy) {

    if (!isCityTile(gx, gy)) return false;

    float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;

    if (overlapsBuilding(wx, wy, 16f)) return false;

    int lx = (gx + 8) & 15, ly = (gy + 8) & 15;

    return (lx == 5 && ly == 6) || (lx == 8 && ly == 9) || (lx == 5 && ly == 13) || (lx == 8 && ly == 2);

  }

  private boolean isRubbleTile(int gx, int gy) {

    if (!isCityTile(gx, gy)) return false;

    float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;

    if (overlapsBuilding(wx, wy, 18f)) return false;

    int lx = (gx + 8) & 15, ly = (gy + 8) & 15;

    if (isCityBuildingTile(gx, gy) || isWreckedCarTile(gx, gy) || isStreetlampTile(gx, gy) || isCityRoad(lx, ly)) return false;

    return (cellHash(gx, gy) % 13) == 0;

  }

  private boolean isSolidImpassable(int gx, int gy) {

    if (isLakeTile(gx, gy)) return true;

    float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;

    int biome = getBiome(wx, wy);

    if (biome == BIOME_CITY || isCityTile(gx, gy)) {

      if (isCityBuildingTile(gx, gy) || isWreckedCarTile(gx, gy) || isRubbleTile(gx, gy)) return true;

    }

    for (GameBuildings.Building b : buildingManager.buildings) {

      if (wx >= b.x && wx <= b.x + b.w && wy >= b.y && wy <= b.y + b.h) {

        float wallT = 6f, doorW = 34f;

        float doorL = b.x + (b.w - doorW) / 2f, doorR = doorL + doorW;

        if (wy <= b.y + wallT) return true;

        if (wx <= b.x + wallT) return true;

        if (wx >= b.x + b.w - wallT) return true;

        if (wy >= b.y + b.h - wallT) {

          if (wx >= doorL && wx <= doorR) return false;

          return true;

        }

        return false;

      }

    }

    return false;

  }

  private static boolean isSolidToZombies(int t) { return t == ST_WOOD || t == ST_STONE || t == ST_GATE || t == ST_TOWER; }

  private static boolean isSolidToPlayer(int t) { return t == ST_WOOD || t == ST_STONE || t == ST_TOWER; }

  private static float treeWorldX(int tx, int hash) { return tx * TREE_CELL + 7 + (hash % 14); }

  private static float treeWorldY(int ty, int hash) { return ty * TREE_CELL + 7 + ((hash >> 5) % 14); }

  private static boolean hasTreeAtCell(int tx, int ty, int hash) {

    float wx = treeWorldX(tx, hash), wy = treeWorldY(ty, hash);

    if (Math.hypot(wx, wy) < 26f) return false;

    if (isLakeAt(wx, wy) || isLakeAt(wx - 10f, wy) || isLakeAt(wx + 10f, wy)

        || isLakeAt(wx, wy - 10f) || isLakeAt(wx, wy + 10f)) return false;

    int biome = getBiome(wx, wy);

    int gx = (int) Math.floor(wx / GRID_SIZE), gy = (int) Math.floor(wy / GRID_SIZE);

    if (biome == BIOME_CITY || isCityTile(gx, gy)) return false;

    if (biome == BIOME_FOREST) {

      if (isForestPath(wx, wy) || isForestPath(wx - 7f, wy) || isForestPath(wx + 7f, wy)

          || isForestPath(wx, wy - 7f) || isForestPath(wx, wy + 7f)) return false;

      float density = fbmNoise(wx * 0.0055f + 11.3f, wy * 0.0055f + 4.7f);

      if (density > 0.45f) return (hash % 2) == 0;

      if (density > 0.28f) return (hash % 3) == 0;

      return (hash % 7) == 0;

    }

    if (biome == BIOME_SNOW) {

      float density = fbmNoise(wx * 0.005f - 6.1f, wy * 0.005f + 3.2f);

      return (hash % (density > 0.45f ? 3 : 5)) == 0;

    }

    return (hash % 8) == 0;

  }

  @Override protected void onAttachedToWindow() {

    super.onAttachedToWindow();

    requestFocus();

    viewVisible = (getVisibility() == VISIBLE);

    startAudio();

  }

  @Override protected void onDetachedFromWindow() { stopAudio(); super.onDetachedFromWindow(); }

  @Override protected void onWindowVisibilityChanged(int v) { super.onWindowVisibilityChanged(v); viewVisible = (v == VISIBLE); }

  @Override public void onWindowFocusChanged(boolean hasWindowFocus) {

    super.onWindowFocusChanged(hasWindowFocus);

    if (!hasWindowFocus) clearInputState();

  }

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

      c.drawColor(0xff3f7a1b);

      c.save(); c.scale(worldScale, worldScale);

      drawGround(c, viewW, viewH);

      drawForestGroundScatter(c, viewW, viewH);

      buildingManager.updateAndRender(c, cameraX, cameraY, px, py);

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

      c.drawColor(0xff3f7a1b);

      c.save(); c.scale(worldScale, worldScale);

      drawGround(c, viewW, viewH);

      drawForestGroundScatter(c, viewW, viewH);

      buildingManager.updateAndRender(c, cameraX, cameraY, px, py);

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

    int rippleStep = (int) (survivalSeconds * 2.5f + menuPanTime * 2.5f);

    for (int tx = sX; tx < eX; tx++) for (int ty = sY; ty < eY; ty++) {

      float wx = tx * tile + 8f, wy = ty * tile + 8f;

      int biome = getBiome(wx, wy);

      Bitmap b;

      Bitmap[] cornerSet = null;

      int edgeMask = 0;

      boolean isWater = false;

      if (isLakeTile(tx, ty)) {

        isWater = true;

        if (!isLakeTile(tx, ty - 1)) edgeMask |= 1;

        if (!isLakeTile(tx + 1, ty)) edgeMask |= 2;

        if (!isLakeTile(tx, ty + 1)) edgeMask |= 4;

        if (!isLakeTile(tx - 1, ty)) edgeMask |= 8;

        int var = (cellHash(tx, ty) + ((edgeMask == 0) ? (rippleStep / 3) : 0)) & 1;

        if (biome == BIOME_SNOW) {

          b = snowLakeTiles[edgeMask][var];

          cornerSet = snowLakeCorners;

        } else {

          b = lakeTiles[edgeMask][var];

          cornerSet = lakeCorners;

        }

      } else if (biome == BIOME_CITY || isCityTile(tx, ty)) {

        int lx = (tx + 8) & 15, ly = (ty + 8) & 15;

        if (isCityRoad(lx, ly)) b = ((lx == 6 && ly % 2 == 0) || (ly == 7 && tx % 2 == 0)) ? roadTiles[1] : roadTiles[0];

        else if (isCitySidewalk(lx, ly)) b = sidewalkBmp;

        else b = grassTiles[cellHash(tx, ty) % 5];

      } else if (biome == BIOME_SNOW) {

        int m = cellHash(tx, ty) % 24;

        b = snowTiles[(m < 12) ? 0 : (m < 18 ? 1 : 2)];

      } else if (biome == BIOME_DESERT) {

        int m = cellHash(tx, ty) % 24;

        b = sandTiles[(m < 12) ? 0 : (m < 18 ? 1 : 2)];

      } else if (isForestPathTile(tx, ty)) {

        if (!isForestPathTile(tx, ty - 1)) edgeMask |= 1;

        if (!isForestPathTile(tx + 1, ty)) edgeMask |= 2;

        if (!isForestPathTile(tx, ty + 1)) edgeMask |= 4;

        if (!isForestPathTile(tx - 1, ty)) edgeMask |= 8;

        b = pathTiles[edgeMask][cellHash(tx, ty) % 2];

        cornerSet = pathCorners;

      } else {

        int m = cellHash(tx, ty) % 32;

        int idx = (m < 10) ? 0 : (m < 16 ? 1 : (m < 21 ? 2 : (m < 25 ? 3 : (m < 28 ? 4 : (m < 30 ? 5 : (m == 30 ? 6 : 7))))));

        b = grassTiles[idx];

      }

      float dx = tx * tile - cameraX, dy = ty * tile - cameraY;

      srcRect.set(0, 0, b.getWidth(), b.getHeight());

      dstRect.set(dx, dy, dx + tile, dy + tile);

      c.drawBitmap(b, srcRect, dstRect, spritePaint);

      if (cornerSet != null) {

        if (isWater) {

          if ((edgeMask & (1 | 8)) == 0 && !isLakeTile(tx - 1, ty - 1)) drawCornerOverlay(c, cornerSet[0], dx, dy);

          if ((edgeMask & (1 | 2)) == 0 && !isLakeTile(tx + 1, ty - 1)) drawCornerOverlay(c, cornerSet[1], dx + 11f, dy);

          if ((edgeMask & (4 | 2)) == 0 && !isLakeTile(tx + 1, ty + 1)) drawCornerOverlay(c, cornerSet[2], dx + 11f, dy + 11f);

          if ((edgeMask & (4 | 8)) == 0 && !isLakeTile(tx - 1, ty + 1)) drawCornerOverlay(c, cornerSet[3], dx, dy + 11f);

          if (edgeMask == 0 && biome != BIOME_SNOW && (cellHash(tx, ty) % 11) == 0) {

            srcRect.set(0, 0, lilyPadBmp.getWidth(), lilyPadBmp.getHeight());

            dstRect.set(dx + 3f, dy + 4f, dx + 3f + lilyPadBmp.getWidth(), dy + 4f + lilyPadBmp.getHeight());

            c.drawBitmap(lilyPadBmp, srcRect, dstRect, spritePaint);

          }

        } else {

          if ((edgeMask & (1 | 8)) == 0 && !isForestPathTile(tx - 1, ty - 1)) drawCornerOverlay(c, cornerSet[0], dx, dy);

          if ((edgeMask & (1 | 2)) == 0 && !isForestPathTile(tx + 1, ty - 1)) drawCornerOverlay(c, cornerSet[1], dx + 11f, dy);

          if ((edgeMask & (4 | 2)) == 0 && !isForestPathTile(tx + 1, ty + 1)) drawCornerOverlay(c, cornerSet[2], dx + 11f, dy + 11f);

          if ((edgeMask & (4 | 8)) == 0 && !isForestPathTile(tx - 1, ty + 1)) drawCornerOverlay(c, cornerSet[3], dx, dy + 11f);

        }

      }

    }

  }

  private void drawCornerOverlay(Canvas c, Bitmap corner, float dx, float dy) {

    srcRect.set(0, 0, corner.getWidth(), corner.getHeight());

    dstRect.set(dx, dy, dx + corner.getWidth(), dy + corner.getHeight());

    c.drawBitmap(corner, srcRect, dstRect, spritePaint);

  }

  private void drawForestGroundScatter(Canvas c, float viewW, float viewH) {

    int cell = 24;

    int sX = (int) Math.floor((cameraX - 16) / cell), eX = (int) Math.floor((cameraX + viewW + 16) / cell);

    int sY = (int) Math.floor((cameraY - 16) / cell), eY = (int) Math.floor((cameraY + viewH + 16) / cell);

    for (int fx = sX; fx <= eX; fx++) for (int fy = sY; fy <= eY; fy++) {

      int h = cellHash(fx, fy ^ 0x9e3779b9);

      int mod = h % 15;

      if (mod > 4) continue;

      float wx = fx * cell + 4f + (h % 16), wy = fy * cell + 4f + ((h >> 4) % 16);

      if (getBiome(wx, wy) != BIOME_FOREST || isLakeAt(wx, wy)) continue;

      int gx = (int) Math.floor(wx / GRID_SIZE), gy = (int) Math.floor(wy / GRID_SIZE);

      if (isCityTile(gx, gy) || isForestPath(wx, wy) || overlapsBuilding(wx, wy, 10f)) continue;

      Bitmap b;

      if (mod <= 1) b = flowerPatchBmps[(h >> 8) % flowerPatchBmps.length];

      else if (mod <= 3) b = mushroomBmps[(h >> 8) % mushroomBmps.length];

      else b = pebblePatchBmp;

      float sx = wx - cameraX - b.getWidth() / 2f, sy = wy - cameraY - b.getHeight() / 2f;

      srcRect.set(0, 0, b.getWidth(), b.getHeight());

      dstRect.set(sx, sy, sx + b.getWidth(), sy + b.getHeight());

      c.drawBitmap(b, srcRect, dstRect, spritePaint);

    }

  }

  private void collectVisibleTrees(float viewW, float viewH) {

    int sX = (int) Math.floor((cameraX - 48) / TREE_CELL), eX = (int) Math.floor((cameraX + viewW + 48) / TREE_CELL);

    int sY = (int) Math.floor((cameraY - 36) / TREE_CELL), eY = (int) Math.floor((cameraY + viewH + 64) / TREE_CELL);

    for (int tx = sX; tx <= eX; tx++) for (int ty = sY; ty <= eY; ty++) {

      int hash = cellHash(tx, ty);

      float wX = treeWorldX(tx, hash), wY = treeWorldY(ty, hash);

      if (overlapsBuilding(wX, wY, 22f)) continue;

      if (!hasTreeAtCell(tx, ty, hash)) {

        if ((hash % 9) == 4 && getBiome(wX, wY) == BIOME_FOREST && !isLakeAt(wX, wY) && !isForestPath(wX, wY) && Math.hypot(wX, wY) > 26f) {

          Bitmap fb = fernBmps[(hash >> 8) % fernBmps.length];

          addSpriteItem(fb, wY, wX - cameraX, wY - cameraY, 5f, 2f, false, false);

        }

        continue;

      }

      boolean chop = choppedTrees.containsKey(gridKey(tx, ty));

      int biome = getBiome(wX, wY);

      Bitmap bmp;

      if (chop) {

        bmp = stumpBmp;

      } else if (biome == BIOME_SNOW) {

        bmp = snowPineBmp;

      } else if (biome == BIOME_DESERT) {

        bmp = cactusBmp;

      } else {

        float grove = fbmNoise(wX * 0.004f - 3.2f, wY * 0.004f + 8.5f);

        int roll = (hash >> 9) % 12;

        if (grove > 0.62f && roll < 5) bmp = forestTrees[3];      // Autumn grove accent

        else if (grove < 0.36f && roll < 4) bmp = forestTrees[2]; // Golden-olive grove

        else if (roll < 4) bmp = forestTrees[0];                  // Lush emerald oak

        else if (roll == 4) bmp = forestTrees[1];                 // Blossom canopy oak

        else if (roll < 8) bmp = forestTrees[2];                  // Golden-olive oak

        else if (roll == 8) bmp = forestTrees[3];                 // Warm autumn amber tree

        else if (roll < 11) bmp = forestTrees[4];                 // Young sapling

        else bmp = forestTrees[5];                                // Tall forest pine

      }

      DrawItem it = addSpriteItem(bmp, wY, wX - cameraX, wY - cameraY, chop ? 6f : 13f, chop ? 2.2f : 5f, false, false);

      if (!chop && biome != BIOME_DESERT) {

        it.shadowX += 2f;

        it.shadowY += 1f;

        if (gameState == STATE_PLAYING && py < wY && Math.abs(px - wX) < bmp.getWidth() * 0.42f && (wY - py) < bmp.getHeight() * 0.88f) {

          it.alpha = 140;

        }

      }

    }

  }

  private void collectVisibleCityProps(float viewW, float viewH) {

    int sX = (int) Math.floor((cameraX - 24) / GRID_SIZE), eX = (int) Math.floor((cameraX + viewW + 24) / GRID_SIZE);

    int sY = (int) Math.floor((cameraY - 24) / GRID_SIZE), eY = (int) Math.floor((cameraY + viewH + 32) / GRID_SIZE);

    for (int gx = sX; gx <= eX; gx++) for (int gy = sY; gy <= eY; gy++) {

      float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;

      if (getBiome(wx, wy) != BIOME_CITY && !isCityTile(gx, gy)) continue;

      if (overlapsBuilding(wx, wy, 16f)) continue;

      float sx = gx * GRID_SIZE - cameraX, sy = gy * GRID_SIZE - cameraY, wY = (gy + 1f) * GRID_SIZE;

      if (isWreckedCarTile(gx, gy)) addSpriteItem(wreckedCarBmp, wY - 1f, sx + 8f, sy + 14f, 8f, 3f, false, false);

      else if (isStreetlampTile(gx, gy)) addSpriteItem(streetlampBmp, wY - 2f, sx + 8f, sy + 13f, 3f, 1.5f, false, false);

      else if (isRubbleTile(gx, gy)) addSpriteItem(rubbleBmp, wY - 2f, sx + 8f, sy + 13f, 6f, 2.2f, false, false);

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

    for (Structure st : structures.values()) {

      if (st.type != ST_SPIKE) continue;

      float sx = st.gx * GRID_SIZE - cameraX, sy = st.gy * GRID_SIZE - cameraY;

      if (sx < -20 || sx > viewW + 20 || sy < -20 || sy > viewH + 20) continue;

      srcRect.set(0, 0, spikeTrapBmp.getWidth(), spikeTrapBmp.getHeight());

      dstRect.set(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE);

      c.drawBitmap(spikeTrapBmp, srcRect, dstRect, spritePaint);

    }

    drawList.clear();

    collectVisibleTrees(viewW, viewH);

    collectVisibleCityProps(viewW, viewH);

    int fireFr = ((int) (survivalSeconds * 7f)) % 2;

    for (Structure st : structures.values()) {

      if (st.type == ST_SPIKE) continue;

      float wX = (st.gx + 0.5f) * GRID_SIZE, wY = (st.gy + 1f) * GRID_SIZE, sx = st.gx * GRID_SIZE - cameraX;

      if (sx < -24 || sx > viewW + 24 || wY - cameraY < -24 || wY - cameraY > viewH + 40) continue;

      Bitmap b = (st.type == ST_WOOD) ? woodWallBmp : (st.type == ST_STONE ? stoneWallBmp :

          (st.type == ST_TOWER ? towerBmp : (st.type == ST_GATE ? (Math.hypot(px - wX, py - (st.gy + 0.5f) * GRID_SIZE) < 22f ? gateOpenBmp : gateClosedBmp) : campfireBmps[fireFr])));

      DrawItem it = new DrawItem();

      it.bmp = b; it.sortY = wY; it.drawW = b.getWidth(); it.drawH = b.getHeight();

      it.drawX = sx; it.drawY = wY - b.getHeight() - cameraY;

      it.drawShadow = (st.type == ST_FIRE || st.type == ST_TOWER);

      it.shadowX = wX - cameraX; it.shadowY = wY - 2f - cameraY; it.shadowRx = 6f; it.shadowRy = 2.5f;

      drawList.add(it);

    }

    for (BerryBush b : berryBushes) {

      float sx = b.x - cameraX, sy = b.y - cameraY;

      if (sx >= -24 && sx <= viewW + 24 && sy >= -24 && sy <= viewH + 24)

        addSpriteItem(b.ripe ? berryBushRipeBmp : berryBushBareBmp, b.y, sx, sy, 7.5f, 2.8f, false, false);

    }

    for (Resource r : resources) {

      float sx = r.x - cameraX, sy = r.y - cameraY;

      if (sx >= -24 && sx <= viewW + 24 && sy >= -24 && sy <= viewH + 24) {

        int biome = getBiome(r.x, r.y);

        Bitmap resBmp = (r.type == 0) ? logBmp : (biome == BIOME_SNOW ? snowRockBmp : rockBmp);

        addSpriteItem(resBmp, r.y, sx, sy, r.type == 0 ? 5.5f : 7f, 2.5f, false, false);

      }

    }

    for (FoodDrop fd : foodDrops) {

      float sx = fd.x - cameraX, sy = fd.y - cameraY;

      if (sx >= -24 && sx <= viewW + 24 && sy >= -24 && sy <= viewH + 24)

        addSpriteItem(foodDropBmp, fd.y, sx, sy, 3.5f, 1.5f, false, false);

    }

    for (Animal a : animals) {

      if (!a.alive) continue;

      float sx = a.x - cameraX, sy = a.y - cameraY;

      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;

      int fr = a.movingNow ? (((int) (survivalSeconds * (a.fleeing ? 10f : 5.5f) + a.animOffset)) % 2) : 0;

      float hopY = (a.type == AN_RABBIT && a.movingNow) ? (float) Math.abs(Math.sin(a.hopPhase)) * 3.5f : 0f;

      Bitmap bmp = a.facingRight ? animalRight[a.type][fr] : animalLeft[a.type][fr];

      DrawItem it = addSpriteItem(bmp, a.y, sx, sy - hopY, a.type == AN_DEER ? 5.5f : 3.5f, 1.8f, a.hitFlash > 0f, false);

      it.shadowY = sy + 1f;

    }

    for (Zombie z : zombies) {

      if (!z.alive) continue;

      float sx = z.x - cameraX, sy = z.y - cameraY;

      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;

      float spdM = z.alert ? (z.variant == 1 ? 2.1f : 1.5f) : 0.65f;

      int fr = ((int) (survivalSeconds * 6f * spdM + z.animOffset)) % 2;

      addSpriteItem(z.facingRight ? zombieRight[z.variant][fr] : zombieLeft[z.variant][fr],

          z.y, sx, sy, z.variant == 2 ? 6f : 5f, 2f, z.hitFlash > 0f, false);

    }

    int pFr = moving ? (((int) walkCycle) % 2) : 0;

    addSpriteItem(facingRight ? playerRight[pFr] : playerLeft[pFr],

        py, px - cameraX, py - cameraY, 5f, 2f, false, playerHurtFlash > 0f).isPlayer = true;

    drawSortedEntities(c);

  }

  private void drawSortedEntities(Canvas c) {

    Collections.sort(drawList, ySorter);

    for (DrawItem it : drawList) {

      if (!it.drawShadow) continue;

      dstRect.set(it.shadowX - it.shadowRx, it.shadowY - it.shadowRy, it.shadowX + it.shadowRx, it.shadowY + it.shadowRy);

      c.drawOval(dstRect, shadowPaint);

    }

    for (DrawItem it : drawList) {

      srcRect.set(0, 0, it.bmp.getWidth(), it.bmp.getHeight());

      dstRect.set(it.drawX, it.drawY, it.drawX + it.drawW, it.drawY + it.drawH);

      Paint p = it.flashWhite ? flashPaint : (it.flashRed ? hurtPaint : spritePaint);

      if (it.alpha < 255 && !it.flashWhite && !it.flashRed) {

        fadePaint.setAlpha(it.alpha);

        p = fadePaint;

      }

      c.drawBitmap(it.bmp, srcRect, dstRect, p);

      if (it.isPlayer) drawPlayerBat(c, px - cameraX, py - cameraY - 6f);

    }

  }

  private DrawItem addSpriteItem(Bitmap bmp, float sortY, float sx, float sy, float rX, float rY, boolean wF, boolean rF) {

    DrawItem it = new DrawItem();

    it.bmp = bmp; it.sortY = sortY; it.drawW = bmp.getWidth(); it.drawH = bmp.getHeight();

    it.drawX = sx - it.drawW / 2f; it.drawY = sy - it.drawH + 2f;

    it.shadowX = sx; it.shadowY = sy + 1f; it.shadowRx = rX; it.shadowRy = rY;

    it.flashWhite = wF; it.flashRed = rF; drawList.add(it);

    return it;

  }

  private void drawBolts(Canvas c) {

    for (TowerBolt b : bolts) {

      float sx = b.x - cameraX, sy = b.y - cameraY;

      uiPaint.setColor(0xff20160c); c.drawCircle(sx, sy, 2.2f, uiPaint);

      uiPaint.setColor(0xffffe27a); c.drawCircle(sx, sy, 1.4f, uiPaint);

    }

  }

  private void drawBuildPreview(Canvas c) {

    int[] t = getPreviewGridTarget();

    float sx = t[0] * GRID_SIZE - cameraX, sy = t[1] * GRID_SIZE - cameraY;

    boolean ok = isPlacementValid(t[0], t[1]) && wood >= COST_W[selectedStructure] && stone >= COST_S[selectedStructure];

    uiPaint.setColor(ok ? 0x5544ff55 : 0x55ff4444); c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);

    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.2f);

    uiPaint.setColor(ok ? 0xff77ff77 : 0xffff6666); c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);

    uiPaint.setStyle(Paint.Style.FILL);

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

    float ang = (swingTimer > 0f) ? (facingRight ? (-95f + (1f - swingTimer / SWING_DURATION) * 170f) : (275f - (1f - swingTimer / SWING_DURATION) * 170f)) : (facingRight ? -35f : 215f);

    c.translate(hX + offX, hY); c.rotate(ang);

    uiPaint.setColor(0xff23160c); c.drawRoundRect(new RectF(-1.5f, -10.5f, 2.5f, 1.5f), 1.5f, 1.5f, uiPaint);

    uiPaint.setColor(batLevel >= 2 ? 0xff7e8a99 : 0xff9c6334); c.drawRoundRect(new RectF(-0.8f, -9.8f, 1.8f, 0.8f), 1f, 1f, uiPaint);

    uiPaint.setColor(batLevel >= 3 ? 0xffffd859 : 0xffc2844b); c.drawRect(-0.5f, -9f, 0.8f, -3f, uiPaint);

    c.restore();

  }

  private void drawDayNightOverlay(Canvas c, float worldScale, float viewW, float viewH) {

    int tint = 0;

    if (dayTime >= 0.55f && dayTime < 0.68f) tint = ((int) (((dayTime - 0.55f) / 0.13f) * 42f) << 24) | 0xc86428;

    else if (dayTime >= 0.68f && dayTime < 0.88f) tint = ((int) (35f + Math.sin(((dayTime - 0.68f) / 0.20f) * Math.PI) * 48f) << 24) | 0x0b1738;

    else if (dayTime >= 0.88f) tint = ((int) ((1f - (dayTime - 0.88f) / 0.12f) * 35f) << 24) | 0x1a284a;

    if (tint != 0) c.drawColor(tint);

    if (dayTime >= 0.55f) {

      for (Structure st : structures.values()) if (st.type == ST_FIRE) {

        float cx = ((st.gx + 0.5f) * GRID_SIZE - cameraX) * worldScale, cy = ((st.gy + 0.5f) * GRID_SIZE - cameraY) * worldScale;

        uiPaint.setColor(0x28ffb84d); c.drawCircle(cx, cy, 42f * worldScale, uiPaint);

      }

      int sX = (int) Math.floor(cameraX / GRID_SIZE) - 1, eX = sX + (int) Math.ceil(viewW / GRID_SIZE) + 3;

      int sY = (int) Math.floor(cameraY / GRID_SIZE) - 1, eY = sY + (int) Math.ceil(viewH / GRID_SIZE) + 3;

      for (int gx = sX; gx <= eX; gx++) for (int gy = sY; gy <= eY; gy++)

        if (isStreetlampTile(gx, gy) && cellHash(gx, gy) % 4 != 0) {

          uiPaint.setColor(0x20ffd980);

          c.drawCircle(((gx + 0.5f) * GRID_SIZE - cameraX) * worldScale, (gy * GRID_SIZE - cameraY) * worldScale, 26f * worldScale, uiPaint);

        }

    }

  }

  private void drawHud(Canvas c, float dp) {

    float pad = 10f * dp, pW = 198f * dp, pH = 80f * dp;

    drawPanelBox(c, dp, new RectF(pad, pad, pad + pW, pad + pH), 0xe629303d, 0xff495366, 5f);

    drawStatusBar(c, dp, "HEALTH", iconHeart, health, 0xffd84343, 0xffed6f6f, pad + 10f * dp, pad + 20f * dp);

    drawStatusBar(c, dp, "HUNGER", iconHunger, hunger, 0xffe0a332, 0xfff5c458, pad + 10f * dp, pad + 44f * dp);

    drawStatusBar(c, dp, "THIRST", iconThirst, thirst, 0xff3b8de5, 0xff6cb1f5, pad + 10f * dp, pad + 68f * dp);

    float tX = pad + pW + 14f * dp;

    uiPaint.setTextSize(13f * dp);

    drawShadowText(c, "Wood: " + wood + "   Stone: " + stone + "   Kills: " + kills + (bestKills > 0 ? "   (Best: " + bestKills + ")" : ""), tX, pad + 16f * dp, dp);

    if (hintFadeTimer > 0.02f) {

      int ha = (int) (hintFadeTimer * 255f);

      uiPaint.setTextSize(9.5f * dp);

      String txt = usedKeyboardOrMouse

          ? "WASD/Arrows: Move • Click/Space: Attack • B/RightClick: Build • C: Craft • [✕]"

          : "Zombies have sight range! Sneak or fight  •  [✕]";

      hintRect.set(tX - 4f * dp, pad + 22f * dp, tX + uiPaint.measureText(txt) + 6f * dp, pad + 40f * dp);

      uiPaint.setColor((ha << 24) & 0xbb000000); c.drawText(txt, tX + 1f * dp, pad + 34f * dp, uiPaint);

      uiPaint.setColor((ha << 24) | 0x00eef3fa); c.drawText(txt, tX, pad + 33f * dp, uiPaint);

    } else hintRect.set(0, 0, 0, 0);

  }

  private void drawMinimap(Canvas c, int w, float dp, float rSafe) {

    float sz = 82f * dp, mL = w - sz - rSafe, mT = 10f * dp;

    minimapRect.set(mL, mT, mL + sz, mT + sz);

    drawPanelBox(c, dp, minimapRect, 0xeb1b3016, 0xff495366, 5f);

    drawSettingsButton(c, dp, mL - 36f * dp, mT, 30f * dp, 28f * dp);

    minimapClip.reset(); minimapClip.addRoundRect(minimapRect, 5f * dp, 5f * dp, Path.Direction.CW);

    c.save(); c.clipPath(minimapClip);

    float rng = 260f, cx = minimapRect.centerX(), cy = minimapRect.centerY(), sc = (sz / 2f) / rng;

    int gsX = (int) Math.floor((px - rng) / GRID_SIZE), geX = (int) Math.floor((px + rng) / GRID_SIZE);

    int gsY = (int) Math.floor((py - rng) / GRID_SIZE), geY = (int) Math.floor((py + rng) / GRID_SIZE);

    float gs = Math.max(1.2f * dp, GRID_SIZE * sc);

    for (int gx = gsX; gx <= geX; gx++) for (int gy = gsY; gy <= geY; gy++) {

      float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;

      int biome = getBiome(wx, wy);

      if (isLakeTile(gx, gy)) {

        uiPaint.setColor(biome == BIOME_SNOW ? 0xff70a5cc : 0xff2876bf);

        float mx = cx + (wx - px) * sc, my = cy + (wy - py) * sc;

        c.drawRect(mx - gs * 0.55f, my - gs * 0.55f, mx + gs * 0.55f, my + gs * 0.55f, uiPaint);

      } else if (biome == BIOME_CITY || isCityTile(gx, gy)) {

        int lx = (gx + 8) & 15, ly = (gy + 8) & 15;

        if (isCityBuildingTile(gx, gy) || isCityRoad(lx, ly)) {

          uiPaint.setColor(isCityBuildingTile(gx, gy) ? 0xff6b727d : 0xff3b4048);

          float mx = cx + (wx - px) * sc, my = cy + (wy - py) * sc;

          c.drawRect(mx - gs * 0.5f, my - gs * 0.5f, mx + gs * 0.5f, my + gs * 0.5f, uiPaint);

        }

      } else if (isForestPathTile(gx, gy)) {

        uiPaint.setColor(0xff5e482e);

        float mx = cx + (wx - px) * sc, my = cy + (wy - py) * sc;

        c.drawRect(mx - gs * 0.5f, my - gs * 0.5f, mx + gs * 0.5f, my + gs * 0.5f, uiPaint);

      }

    }

    uiPaint.setColor(0x20ffffff); c.drawLine(cx, minimapRect.top, cx, minimapRect.bottom, uiPaint); c.drawLine(minimapRect.left, cy, minimapRect.right, cy, uiPaint);

    for (GameBuildings.Building b : buildingManager.buildings) {

      float dx = (b.x + b.w / 2f) - px, dy = (b.y + b.h / 2f) - py;

      if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) {

        uiPaint.setColor(b.biome == GameBuildings.BIOME_DESERT ? 0xffc86a3d : (b.biome == GameBuildings.BIOME_SNOW ? 0xff4d6d8f : 0xffa83232));

        float bwSc = Math.max(2.5f * dp, (b.w / 2f) * sc);

        float bhSc = Math.max(2f * dp, (b.h / 2f) * sc);

        c.drawRect(cx + dx * sc - bwSc, cy + dy * sc - bhSc, cx + dx * sc + bwSc, cy + dy * sc + bhSc, uiPaint);

      }

    }

    int sX = (int) Math.floor((px - rng) / TREE_CELL), eX = (int) Math.floor((px + rng) / TREE_CELL);

    int sY = (int) Math.floor((py - rng) / TREE_CELL), eY = (int) Math.floor((py + rng) / TREE_CELL);

    uiPaint.setColor(0xff3e8234);

    for (int tx = sX; tx <= eX; tx++) for (int ty = sY; ty <= eY; ty++) {

      int hash = cellHash(tx, ty);

      if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.containsKey(gridKey(tx, ty))) continue;

      float wx = treeWorldX(tx, hash), wy = treeWorldY(ty, hash);

      if (overlapsBuilding(wx, wy, 22f)) continue;

      c.drawCircle(cx + (wx - px) * sc, cy + (wy - py) * sc, 1.3f * dp, uiPaint);

    }

    for (Structure st : structures.values()) {

      float dx = (st.gx + 0.5f) * GRID_SIZE - px, dy = (st.gy + 0.5f) * GRID_SIZE - py;

      if (Math.abs(dx) > rng || Math.abs(dy) > rng) continue;

      uiPaint.setColor(st.type == ST_FIRE ? 0xffffd24d : (st.type == ST_GATE ? 0xff80ffea : (st.type == ST_TOWER ? 0xffff77ff : 0xffc78a4e)));

      float hs = 1.7f * dp; c.drawRect(cx + dx * sc - hs, cy + dy * sc - hs, cx + dx * sc + hs, cy + dy * sc + hs, uiPaint);

    }

    for (Pond p : ponds) {

      float dx = p.x - px, dy = p.y - py;

      if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) { uiPaint.setColor(p.sipsLeft > 0 ? 0xff38b6ff : 0xff6e624d); c.drawCircle(cx + dx * sc, cy + dy * sc, 2.3f * dp, uiPaint); }

    }

    uiPaint.setColor(0xffff9f43);

    for (BerryBush b : berryBushes) if (b.ripe) { float dx = b.x - px, dy = b.y - py; if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) c.drawCircle(cx + dx * sc, cy + dy * sc, 1.8f * dp, uiPaint); }

    for (Resource res : resources) { float dx = res.x - px, dy = res.y - py; if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) { uiPaint.setColor(res.type == 0 ? 0xffd6a669 : 0xffb8c2cc); c.drawRect(cx + dx * sc - 1.2f * dp, cy + dy * sc - 1.2f * dp, cx + dx * sc + 1.2f * dp, cy + dy * sc + 1.2f * dp, uiPaint); } }

    uiPaint.setColor(0xfff0dfbe);

    for (Animal a : animals) if (a.alive) { float dx = a.x - px, dy = a.y - py; if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) c.drawCircle(cx + dx * sc, cy + dy * sc, 1.4f * dp, uiPaint); }

    for (Zombie z : zombies) if (z.alive) { float dx = z.x - px, dy = z.y - py; if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) { uiPaint.setColor(z.alert ? 0xffff4242 : 0xff997788); c.drawCircle(cx + dx * sc, cy + dy * sc, 2.0f * dp, uiPaint); } }

    uiPaint.setColor(0xffffffff); c.drawCircle(cx, cy, 3f * dp, uiPaint);

    uiPaint.setColor(0xff389bff); c.drawCircle(cx, cy, 2f * dp, uiPaint);

    c.restore();

    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.5f * dp); uiPaint.setColor(0xff495366);

    c.drawRoundRect(minimapRect, 5f * dp, 5f * dp, uiPaint); uiPaint.setStyle(Paint.Style.FILL);

    uiPaint.setTextSize(8f * dp); drawShadowText(c, "MAP", minimapRect.left + 4f * dp, minimapRect.top + 9.5f * dp, dp);

  }

  private void drawBottomButtons(Canvas c, int w, int h, float dp, float rSafe) {

    float padB = 10f * dp, bH = 30f * dp, y = h - bH - padB;

    float bW = usedKeyboardOrMouse ? 86f * dp : 72f * dp;

    float cW = usedKeyboardOrMouse ? 76f * dp : 64f * dp;

    buildBtnRect.set(w - rSafe - bW, y, w - rSafe, y + bH);

    craftBtnRect.set(buildBtnRect.left - 8f * dp - cW, y, buildBtnRect.left - 8f * dp, y + bH);

    drawSmallButton(c, dp, craftBtnRect, usedKeyboardOrMouse ? "CRAFT [C]" : "CRAFT", 0xe63b3324, 11f);

    drawSmallButton(c, dp, buildBtnRect, buildMode ? "BUILD: ON" : (usedKeyboardOrMouse ? "BUILD [B]" : "BUILD"), buildMode ? 0xe6367538 : 0xe629303d, 11f);

  }

  private void drawBuildToolbar(Canvas c, int h, float dp) {

    float pad = 10f * dp, availR = craftBtnRect.left - 8f * dp;

    float sW = Math.min(50f * dp, (availR - pad - 20f * dp) / 6f), sH = 46f * dp;

    float startX = Math.max(pad, (availR - (sW * 6f + 20f * dp)) / 2f), topY = h - sH - pad;

    Bitmap[] icons = {woodWallBmp, stoneWallBmp, gateClosedBmp, campfireBmps[0], spikeTrapBmp, towerBmp};

    String[] costs = {"2W", "2S", "3W1S", "4W2S", "2W1S", "8W6S"}, labels = {"Wall", "Stone", "Gate", "Fire", "Spike", "Tower"};

    for (int i = 0; i < 6; i++) {

      float sx = startX + i * (sW + 4f * dp);

      buildSlotRects[i].set(sx, topY, sx + sW, topY + sH);

      boolean sel = (selectedStructure == i), afford = wood >= COST_W[i] && stone >= COST_S[i];

      drawPanelBox(c, dp, buildSlotRects[i], sel ? 0xf0315233 : 0xe6222833, sel ? 0xff7ae070 : (afford ? 0xff4e596e : 0xff6e3838), 5f);

      float icSz = 16f * dp;

      srcRect.set(0, 0, icons[i].getWidth(), icons[i].getHeight());

      dstRect.set(buildSlotRects[i].centerX() - icSz / 2f, topY + 4f * dp, buildSlotRects[i].centerX() + icSz / 2f, topY + 4f * dp + icSz);

      c.drawBitmap(icons[i], srcRect, dstRect, spritePaint);

      if (usedKeyboardOrMouse) {

        uiPaint.setTextAlign(Paint.Align.LEFT); uiPaint.setTextSize(7f * dp);

        drawShadowTextCol(c, String.valueOf(i + 1), sx + 3f * dp, topY + 10f * dp, dp, 0xff9fb0c7);

      }

      uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(8f * dp);

      drawShadowText(c, labels[i], buildSlotRects[i].centerX(), topY + 30f * dp, dp);

      drawShadowTextCol(c, costs[i], buildSlotRects[i].centerX(), topY + 41f * dp, dp, afford ? 0xffb3f0a8 : 0xffff7a7a);

    }

    uiPaint.setTextAlign(Paint.Align.LEFT);

  }

  private void drawStartScreen(Canvas c, int w, int h, float dp, float rSafe) {

    uiPaint.setColor(0x7a0c120d); c.drawRect(0, 0, w, h, uiPaint);

    drawSettingsButton(c, dp, w - rSafe - 36f * dp, 12f * dp, 36f * dp, 32f * dp);

    float cW = Math.min(w - rSafe - 40f * dp, 430f * dp), cH = Math.min(h - 32f * dp, 265f * dp);

    float cL = (w - rSafe * 0.4f - cW) / 2f, cT = (h - cH) / 2f;

    drawPanelBox(c, dp, new RectF(cL, cT, cL + cW, cT + cH), 0xe8242b36, 0xff4c586e, 9f);

    uiPaint.setTextAlign(Paint.Align.CENTER);

    float midX = cL + cW / 2f;

    uiPaint.setTextSize(26f * dp); drawShadowTextCol(c, "SURVIVALCRAFT", midX, cT + 42f * dp, dp, 0xff8ce06c);

    uiPaint.setTextSize(11.5f * dp);

    drawShadowTextCol(c, bestKills > 0 ? "STEALTH & SHELTER UPDATE   •   BEST KILLS: " + bestKills : "STEALTH & SHELTER UPDATE", midX, cT + 62f * dp, dp, 0xffe8c266);

    float sc = 2.9f * dp, sprY = cT + 74f * dp;

    Bitmap pB = playerRight[0], zB = zombieLeft[0][0];

    srcRect.set(0, 0, pB.getWidth(), pB.getHeight());

    dstRect.set(midX - 48f * dp, sprY, midX - 48f * dp + pB.getWidth() * sc, sprY + pB.getHeight() * sc);

    c.drawBitmap(pB, srcRect, dstRect, spritePaint);

    srcRect.set(0, 0, zB.getWidth(), zB.getHeight());

    dstRect.set(midX + 8f * dp, sprY, midX + 8f * dp + zB.getWidth() * sc, sprY + zB.getHeight() * sc);

    c.drawBitmap(zB, srcRect, dstRect, spritePaint);

    uiPaint.setTextSize(10f * dp);

    drawShadowTextCol(c,

        usedKeyboardOrMouse

            ? "WASD / Arrows: Move  •  Click / Space: Attack  •  B: Build  •  C: Craft"

            : "Zombies have sight range  •  Enter buildings for safe shelter!",

        midX, cT + 148f * dp, dp, 0xffd5dde8);

    float bW = 180f * dp, bH = 44f * dp;

    playBtnRect.set(midX - bW / 2f, cT + cH - bH - 20f * dp, midX + bW / 2f, cT + cH - 20f * dp);

    drawGreenButton(c, dp, playBtnRect, "PLAY", 18f);

    uiPaint.setTextAlign(Paint.Align.LEFT);

  }

  private void drawGameOverOverlay(Canvas c, int w, int h, float dp) {

    uiPaint.setColor(0x9a0b0d12); c.drawRect(0, 0, w, h, uiPaint);

    float cW = Math.min(w - 64f * dp, 350f * dp), cH = Math.min(h - 32f * dp, 226f * dp);

    float cL = (w - cW) / 2f, cT = (h - cH) / 2f;

    drawPanelBox(c, dp, new RectF(cL, cT, cL + cW, cT + cH), 0xf0242a35, 0xff5e4348, 9f);

    uiPaint.setTextAlign(Paint.Align.CENTER);

    uiPaint.setTextSize(26f * dp); drawShadowTextCol(c, "GAME OVER", w / 2f, cT + 38f * dp, dp, 0xfff05b5b);

    int s = (int) survivalSeconds;

    uiPaint.setTextSize(14f * dp);

    drawShadowTextCol(c, String.format(Locale.US, "Kills: %d    •    Survived: %d:%02d", kills, s / 60, s % 60), w / 2f, cT + 72f * dp, dp, 0xffffffff);

    uiPaint.setTextSize(12.5f * dp);

    drawShadowTextCol(c, newBestThisRun ? "NEW BEST KILLS: " + bestKills + "!" : "Best Kills: " + bestKills + "   •   Wood: " + wood + "  Stone: " + stone,

        w / 2f, cT + 96f * dp, dp, newBestThisRun ? 0xffffd859 : 0xffd2dae6);

    float bW = 185f * dp, bH = 44f * dp;

    restartBtnRect.set(w / 2f - bW / 2f, cT + cH - bH - 22f * dp, w / 2f + bW / 2f, cT + cH - 22f * dp);

    drawGreenButton(c, dp, restartBtnRect, "RESTART", 16.5f);

    uiPaint.setTextAlign(Paint.Align.LEFT);

  }

  private void drawSettingsModal(Canvas c, int w, int h, float dp) {

    uiPaint.setColor(0x99080b10); c.drawRect(0, 0, w, h, uiPaint);

    float mW = Math.min(w - 64f * dp, 370f * dp), mH = Math.min(h - 24f * dp, 268f * dp);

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

    drawShadowTextCol(c, "Soft Lo-Fi Track", rowX, mT + 142f * dp, dp, 0xffb8c7db);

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

  private void drawCraftModal(Canvas c, int w, int h, float dp) {

    uiPaint.setColor(0x99080b10); c.drawRect(0, 0, w, h, uiPaint);

    float mW = Math.min(w - 64f * dp, 385f * dp), mH = Math.min(h - 24f * dp, 268f * dp);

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

      uiPaint.setTextSize(12.5f * dp); drawShadowTextCol(c, (usedKeyboardOrMouse ? "[" + (i + 1) + "] " : "") + titles[i], mL + 24f * dp, y + 17f * dp, dp, ok[i] ? 0xffffffff : 0xff98a2b0);

      uiPaint.setTextSize(10f * dp); drawShadowTextCol(c, descs[i], mL + 24f * dp, y + 34f * dp, dp, ok[i] ? 0xffb9ebb4 : 0xff7b8494);

    }

  }

  private void drawSlider(Canvas c, float dp, RectF r, float val, int col) {

    float cy = r.centerY();

    uiPaint.setColor(0xff141820); c.drawRoundRect(new RectF(r.left, cy - 4f * dp, r.right, cy + 4f * dp), 4f * dp, 4f * dp, uiPaint);

    float fR = r.left + r.width() * Math.max(0f, Math.min(1f, val));

    if (fR > r.left + 2f * dp) { uiPaint.setColor(col); c.drawRoundRect(new RectF(r.left, cy - 3.5f * dp, fR, cy + 3.5f * dp), 3.5f * dp, 3.5f * dp, uiPaint); }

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

  private boolean isNearLake(float wx, float wy) {

    int pgx = (int) Math.floor(wx / GRID_SIZE), pgy = (int) Math.floor(wy / GRID_SIZE);

    for (int gx = pgx - 1; gx <= pgx + 1; gx++) for (int gy = pgy - 1; gy <= pgy + 1; gy++) {

      if (isLakeTile(gx, gy)) {

        float cx = (gx + 0.5f) * GRID_SIZE, cy = (gy + 0.5f) * GRID_SIZE;

        if (Math.hypot(wx - cx, wy - cy) < 20f) return true;

      }

    }

    return false;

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

    survivalSeconds += dt; dayTime = (dayTime + dt / 95f) % 1.0f;

    checkProceduralSpawns();

    float kbX = (kbRight ? 1f : 0f) - (kbLeft ? 1f : 0f);

    float kbY = (kbDown ? 1f : 0f) - (kbUp ? 1f : 0f);

    boolean kbMoving = (kbX != 0f || kbY != 0f);

    float moveX = 0f, moveY = 0f;

    if (kbMoving) {

      float kLen = (float) Math.hypot(kbX, kbY);

      moveX = kbX / kLen;

      moveY = kbY / kLen;

    } else if (touchMoving) {

      moveX = joyX;

      moveY = joyY;

    }

    moving = kbMoving || touchMoving;

    if (moving) {

      float ox = px, oy = py;

      px += moveX * 58f * dt; resolvePlayerCollisions();

      py += moveY * 58f * dt; resolvePlayerCollisions();

      if (Math.hypot(px - ox, py - oy) > 0.05f) hasMoved = true;

      walkCycle += dt * 9f;

    } else walkCycle = 0f;

    if (mouseAiming && getHeight() > 0) {

      float wS = getHeight() / VIRTUAL_HEIGHT;

      updateAimTowardWorld(cameraX + mouseScreenX / wS, cameraY + mouseScreenY / wS);

    } else if (moving) {

      if (Math.abs(moveX) > 0.08f) facingRight = moveX >= 0;

      float len = (float) Math.hypot(moveX, moveY);

      if (len > 0.15f) { aimX = moveX / len; aimY = moveY / len; }

    }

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

            sfxFlags |= 1;

          } else st.fireTimer = 0.25f;

        }

      }

    }

    for (int i = bolts.size() - 1; i >= 0; i--) {

      TowerBolt b = bolts.get(i); b.x += b.vx * dt; b.y += b.vy * dt; b.life -= dt;

      if (b.life <= 0f) { bolts.remove(i); continue; }

      for (Zombie z : zombies) if (z.alive && Math.hypot(z.x - b.x, (z.y - 6f) - b.y) < 9f) {

        damageZombie(z, 1, b.vx * 0.28f, b.vy * 0.28f); sfxFlags |= 2; bolts.remove(i); break;

      }

    }

    Iterator<Map.Entry<Long, Float>> it = choppedTrees.entrySet().iterator();

    while (it.hasNext()) { Map.Entry<Long, Float> e = it.next(); float l = e.getValue() - dt; if (l <= 0f) it.remove(); else e.setValue(l); }

    for (int i = resources.size() - 1; i >= 0; i--) {

      Resource r = resources.get(i); float d = (float) Math.hypot(r.x - px, r.y - py);

      if (d < 13f) {

        if (r.type == 0) { wood++; floatingTexts.add(new FloatingText(r.x, r.y - 8f, "+1 Wood", 0xffe6ba7a)); }

        else { stone++; floatingTexts.add(new FloatingText(r.x, r.y - 8f, "+1 Stone", 0xffcfd8e0)); }

        sfxFlags |= 8; resources.remove(i);

      } else if (d > 360f) resources.remove(i);

    }

    if (resources.size() < 28 && (resourceRespawnTimer += dt) >= 3f) {

      resourceRespawnTimer = 0f; double a = random.nextDouble() * Math.PI * 2.0; float d = 120f + random.nextFloat() * 145f;

      float rx = px + (float) Math.cos(a) * d, ry = py + (float) Math.sin(a) * d;

      if (!isSolidImpassable((int) Math.floor(rx / GRID_SIZE), (int) Math.floor(ry / GRID_SIZE)) && !overlapsBuilding(rx, ry, 18f))

        resources.add(new Resource(rx, ry, random.nextInt(2)));

    }

    // Drink from big lakes when standing along the shoreline

    if (thirst < 98 && drinkCooldown <= 0f && isNearLake(px, py)) {

      thirst = Math.min(100, thirst + 25);

      drinkCooldown = 0.85f; sfxFlags |= 8;

      floatingTexts.add(new FloatingText(px, py - 14f, "+25 Thirst", 0xff5ec2ff));

    }

    for (Pond p : ponds) {

      if (p.sipsLeft <= 0 && (p.refillTimer -= dt) <= 0f) p.sipsLeft = 3;

      float d = (float) Math.hypot(p.x - px, p.y - py);

      if (d > 380f) {

        double a = random.nextDouble() * Math.PI * 2.0; float nd = 170f + random.nextFloat() * 110f;

        float nx = px + (float) Math.cos(a) * nd, ny = py + (float) Math.sin(a) * nd;

        if (getBiome(nx, ny) != BIOME_CITY && !isLakeAt(nx, ny) && !overlapsBuilding(nx, ny, 30f)) { p.x = nx; p.y = ny; p.sipsLeft = 3; }

      } else if (d < 15f && p.sipsLeft > 0 && thirst < 98 && drinkCooldown <= 0f) {

        thirst = Math.min(100, thirst + 25); p.sipsLeft--; if (p.sipsLeft == 0) p.refillTimer = 22f;

        drinkCooldown = 0.85f; sfxFlags |= 8; floatingTexts.add(new FloatingText(px, py - 14f, "+25 Thirst", 0xff5ec2ff));

      }

    }

    for (BerryBush b : berryBushes) {

      if (!b.ripe && (b.regrowTimer -= dt) <= 0f) b.ripe = true;

      float d = (float) Math.hypot(b.x - px, b.y - py);

      if (d > 370f) {

        double a = random.nextDouble() * Math.PI * 2.0; float nd = 165f + random.nextFloat() * 115f;

        float nx = px + (float) Math.cos(a) * nd, ny = py + (float) Math.sin(a) * nd;

        if (!isSolidImpassable((int) Math.floor(nx / GRID_SIZE), (int) Math.floor(ny / GRID_SIZE)) && !overlapsBuilding(nx, ny, 16f)) { b.x = nx; b.y = ny; b.ripe = true; }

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

        floatingTexts.add(new FloatingText(fd.x, fd.y - 10f, "+20 Food", 0xffffbe55)); foodDrops.remove(i);

      }

    }

    if ((hungerDrainTimer += dt) >= 4.5f) { hungerDrainTimer -= 4.5f; hunger = Math.max(0, hunger - 1); }

    if ((thirstDrainTimer += dt) >= 3.0f) { thirstDrainTimer -= 3.0f; thirst = Math.max(0, thirst - 1); }

    if (hunger == 0 || thirst == 0) { if ((starveDrainTimer += dt) >= 2.5f) { starveDrainTimer -= 2.5f; health = Math.max(0, health - 1); } }

    else starveDrainTimer = 0f;

    updateAnimals(dt);

    int aliveCount = 0;

    for (int i = zombies.size() - 1; i >= 0; i--) {

      Zombie z = zombies.get(i);

      if (!z.alive) { zombies.remove(i); continue; }

      aliveCount++;

      if (z.attackCooldown > 0f) z.attackCooldown -= dt;

      if (z.spikeCooldown > 0f) z.spikeCooldown -= dt;

      if (z.hitFlash > 0f) z.hitFlash -= dt;

      float distToPlayer = (float) Math.hypot(px - z.x, py - z.y);

      if (!z.alert) {

        if (distToPlayer < 110f || (swingTimer > 0f && distToPlayer < 160f)) z.alert = true;

      } else {

        if (distToPlayer > 240f) z.alert = false;

      }

      if (Math.abs(z.vx) > 0.5f || Math.abs(z.vy) > 0.5f) {

        z.x += z.vx * dt; resolveZombieCollision(z); z.y += z.vy * dt; resolveZombieCollision(z);

        float dec = (float) Math.pow(0.0015, dt); z.vx *= dec; z.vy *= dec;

      }

      Structure under = structures.get(gridKey((int) Math.floor(z.x / GRID_SIZE), (int) Math.floor(z.y / GRID_SIZE)));

      boolean onSpikes = (under != null && under.type == ST_SPIKE);

      if (onSpikes && z.spikeCooldown <= 0f) { z.spikeCooldown = 0.65f; damageZombie(z, 1, 0f, 0f); if (!z.alive) continue; }

      if (z.alert) {

        float dx = px - z.x, dy = py - z.y, d = Math.max(1f, distToPlayer);

        if (Math.abs(dx) > 1f) z.facingRight = dx >= 0;

        if (z.hitFlash <= 0f) {

          if (d > 11.5f) {

            float spd = ((d < 175f) ? z.speed : 10f) * (onSpikes ? 0.5f : 1f);

            z.x += (dx / d) * spd * dt; resolveZombieCollision(z); z.y += (dy / d) * spd * dt; resolveZombieCollision(z);

          } else if (z.attackCooldown <= 0f) {

            health = Math.max(0, health - z.damage); z.attackCooldown = 1.05f;

            playerHurtFlash = 0.25f; shakeTimer = 0.16f; shakeIntensity = 2.4f; sfxFlags |= 4;

            floatingTexts.add(new FloatingText(px, py - 15f, "-" + z.damage + " HP", 0xffff4f4f));

          }

        }

      } else {

        z.wanderTimer -= dt;

        if (z.wanderTimer <= 0f) {

          z.wanderTimer = 3f + random.nextFloat() * 4f;

          double ang = random.nextDouble() * Math.PI * 2.0;

          z.wx = z.x + (float) Math.cos(ang) * 35f; z.wy = z.y + (float) Math.sin(ang) * 35f;

        }

        float wdx = z.wx - z.x, wdy = z.wy - z.y, wd = (float) Math.hypot(wdx, wdy);

        if (wd > 4f) {

          if (Math.abs(wdx) > 1f) z.facingRight = wdx >= 0;

          z.x += (wdx / wd) * (z.speed * 0.35f) * dt; resolveZombieCollision(z);

          z.y += (wdy / wd) * (z.speed * 0.35f) * dt; resolveZombieCollision(z);

        }

      }

      if (distToPlayer > 360f) z.alive = false;

    }

    if (aliveCount < 9 && (spawnTimer += dt) >= 2.3f) { spawnTimer = 0f; spawnZombieNearPlayer(135f, 210f); }

  }

  private void updateAnimals(float dt) {

    int aliveAnimals = 0;

    for (int i = animals.size() - 1; i >= 0; i--) {

      Animal a = animals.get(i);

      if (!a.alive) { animals.remove(i); continue; }

      float dP = (float) Math.hypot(a.x - px, a.y - py);

      if (dP > 360f) { animals.remove(i); continue; }

      aliveAnimals++;

      if (a.hitFlash > 0f) a.hitFlash -= dt;

      if (Math.abs(a.vx) > 0.5f || Math.abs(a.vy) > 0.5f) {

        a.x += a.vx * dt; resolveAnimalCollision(a); a.y += a.vy * dt; resolveAnimalCollision(a);

        float dec = (float) Math.pow(0.002, dt); a.vx *= dec; a.vy *= dec;

      }

      // Check threats (player or nearby zombie)

      float threatX = px, threatY = py, threatD = dP;

      boolean scared = (dP < 48f) || (swingTimer > 0f && dP < 82f);

      if (!scared) {

        for (Zombie z : zombies) if (z.alive) {

          float dz = (float) Math.hypot(a.x - z.x, a.y - z.y);

          if (dz < 45f && dz < threatD) { threatD = dz; threatX = z.x; threatY = z.y; scared = true; }

        }

      }

      if (scared) {

        a.fleeing = true;

        a.stateTimer = 1.4f;

        float dx = a.x - threatX, dy = a.y - threatY, d = Math.max(1f, (float) Math.hypot(dx, dy));

        a.dirX = dx / d; a.dirY = dy / d;

      }

      a.stateTimer -= dt;

      if (a.stateTimer <= 0f) {

        a.fleeing = false;

        if (a.movingNow) {

          a.movingNow = false;

          a.stateTimer = 1.2f + random.nextFloat() * 2.4f;

        } else {

          a.movingNow = true;

          a.stateTimer = 1.2f + random.nextFloat() * 2.0f;

          double ang = random.nextDouble() * Math.PI * 2.0;

          a.dirX = (float) Math.cos(ang);

          a.dirY = (float) Math.sin(ang);

        }

      }

      if (a.fleeing) a.movingNow = true;

      if (a.movingNow) {

        float spd = a.fleeing ? a.speed : (a.speed * 0.38f);

        if (Math.abs(a.dirX) > 0.08f) a.facingRight = a.dirX >= 0;

        float ox = a.x, oy = a.y;

        a.x += a.dirX * spd * dt; resolveAnimalCollision(a);

        a.y += a.dirY * spd * dt; resolveAnimalCollision(a);

        if (Math.hypot(a.x - ox, a.y - oy) < 0.08f) {

          double ang = random.nextDouble() * Math.PI * 2.0;

          a.dirX = (float) Math.cos(ang); a.dirY = (float) Math.sin(ang);

        }

        a.hopPhase += dt * (a.fleeing ? 15f : 9f);

      }

    }

    if (aliveAnimals < 14 && (animalSpawnTimer += dt) >= 2.0f) {

      animalSpawnTimer = 0f;

      spawnAnimalNearPlayer(95f, 225f);

    }

  }

  private void resolveAnimalCollision(Animal a) {

    int atx = (int) Math.floor(a.x / TREE_CELL), aty = (int) Math.floor(a.y / TREE_CELL);

    for (int tx = atx - 1; tx <= atx + 1; tx++) for (int ty = aty - 1; ty <= aty + 1; ty++) {

      int hash = cellHash(tx, ty);

      if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.containsKey(gridKey(tx, ty))) continue;

      float trX = treeWorldX(tx, hash), trY = treeWorldY(ty, hash);

      float dx = a.x - trX, dy = a.y - trY, d = (float) Math.hypot(dx, dy);

      if (d < 6f && d > 0.001f) { a.x = trX + (dx / d) * 6f; a.y = trY + (dy / d) * 6f; }

    }

    int agx = (int) Math.floor(a.x / GRID_SIZE), agy = (int) Math.floor(a.y / GRID_SIZE);

    for (int gx = agx - 1; gx <= agx + 1; gx++) for (int gy = agy - 1; gy <= agy + 1; gy++) {

      Structure st = structures.get(gridKey(gx, gy));

      if ((st != null && isSolidToZombies(st.type)) || isSolidImpassable(gx, gy)) {

        float minX = gx * GRID_SIZE, maxX = (gx + 1) * GRID_SIZE, minY = gy * GRID_SIZE, maxY = (gy + 1) * GRID_SIZE;

        float cx = Math.max(minX, Math.min(a.x, maxX)), cy = Math.max(minY, Math.min(a.y, maxY));

        float dx = a.x - cx, dy = a.y - cy, d2 = dx * dx + dy * dy, rad = 5.5f;

        if (d2 < rad * rad) {

          if (d2 > 0.0001f) { float d = (float) Math.sqrt(d2); a.x = cx + (dx / d) * rad; a.y = cy + (dy / d) * rad; }

        }

      }

    }

  }

  private void damageZombie(Zombie z, int dmg, float kx, float ky) {

    z.alert = true; z.hp -= dmg; z.hitFlash = 0.15f; z.vx = kx; z.vy = ky;

    if (z.hp <= 0) {

      z.alive = false; kills++;

      if (kills > bestKills) { bestKills = kills; newBestThisRun = true; prefs.edit().putInt("best_kills", bestKills).apply(); }

      floatingTexts.add(new FloatingText(z.x, z.y - 14f, "KILL!", 0xffe8e878));

      if (z.variant == 2) { stone++; foodDrops.add(new FoodDrop(z.x, z.y)); }

      else if (random.nextFloat() < 0.40f) foodDrops.add(new FoodDrop(z.x, z.y));

    } else floatingTexts.add(new FloatingText(z.x, z.y - 14f, "-" + dmg, 0xffffffff));

  }

  private void resolvePlayerCollisions() {

    int ptx = (int) Math.floor(px / TREE_CELL), pty = (int) Math.floor(py / TREE_CELL);

    for (int tx = ptx - 1; tx <= ptx + 1; tx++) for (int ty = pty - 1; ty <= pty + 1; ty++) {

      int hash = cellHash(tx, ty);

      if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.containsKey(gridKey(tx, ty))) continue;

      float trX = treeWorldX(tx, hash), trY = treeWorldY(ty, hash);

      if (overlapsBuilding(trX, trY, 22f)) continue;

      float dx = px - trX, dy = py - trY, d = (float) Math.hypot(dx, dy);

      if (d < 5.2f && d > 0.001f) { px = trX + (dx / d) * 5.2f; py = trY + (dy / d) * 5.2f; }

    }

    int pgx = (int) Math.floor(px / GRID_SIZE), pgy = (int) Math.floor(py / GRID_SIZE);

    for (int gx = pgx - 1; gx <= pgx + 1; gx++) for (int gy = pgy - 1; gy <= pgy + 1; gy++) {

      Structure st = structures.get(gridKey(gx, gy));

      if ((st != null && isSolidToPlayer(st.type)) || isSolidImpassable(gx, gy)) pushPoint(true, null, gx, gy, 5.5f);

    }

  }

  private void resolveZombieCollision(Zombie z) {

    float rad = (z.variant == 2) ? 8.2f : 7.2f;

    int zgx = (int) Math.floor(z.x / GRID_SIZE), zgy = (int) Math.floor(z.y / GRID_SIZE);

    for (int gx = zgx - 1; gx <= zgx + 1; gx++) for (int gy = zgy - 1; gy <= zgy + 1; gy++) {

      Structure st = structures.get(gridKey(gx, gy));

      boolean buildingBlocked = buildingManager.isBlockedForZombies(z.x, z.y);

      if ((st != null && isSolidToZombies(st.type)) || isSolidImpassable(gx, gy) || buildingBlocked) {

        pushPoint(false, z, gx, gy, rad);

      }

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

  private int[] getPreviewGridTarget() {

    if (mouseAiming && getHeight() > 0) {

      float wS = getHeight() / VIRTUAL_HEIGHT;

      float mwx = cameraX + mouseScreenX / wS;

      float mwy = cameraY + mouseScreenY / wS;

      float dx = mwx - px, dy = mwy - py;

      float dist = (float) Math.hypot(dx, dy);

      float maxRange = 36f;

      if (dist > maxRange && dist > 0.001f) {

        mwx = px + (dx / dist) * maxRange;

        mwy = py + (dy / dist) * maxRange;

      }

      return new int[]{(int) Math.floor(mwx / GRID_SIZE), (int) Math.floor(mwy / GRID_SIZE)};

    }

    return new int[]{(int) Math.floor((px + aimX * 20f) / GRID_SIZE), (int) Math.floor((py + aimY * 20f) / GRID_SIZE)};

  }

  private boolean isPlacementValid(int gx, int gy) {

    if (structures.containsKey(gridKey(gx, gy)) || isSolidImpassable(gx, gy)) return false;

    float cx = (gx + 0.5f) * GRID_SIZE, cy = (gy + 0.5f) * GRID_SIZE;

    if (Math.abs(px - cx) < 10f && Math.abs(py - cy) < 10f) return false;

    int ctx = (int) Math.floor(cx / TREE_CELL), cty = (int) Math.floor(cy / TREE_CELL);

    for (int tx = ctx - 1; tx <= ctx + 1; tx++) for (int ty = cty - 1; ty <= cty + 1; ty++) {

      int hash = cellHash(tx, ty);

      if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.containsKey(gridKey(tx, ty))) continue;

      float trX = treeWorldX(tx, hash), trY = treeWorldY(ty, hash);

      if (overlapsBuilding(trX, trY, 22f)) continue;

      if (Math.hypot(cx - trX, cy - trY) < 12f) return false;

    }

    for (Pond p : ponds) if (Math.hypot(cx - p.x, cy - p.y) < 15f) return false;

    return true;

  }

  private void handleBuildTap(float wX, float wY) {

    int tGx = (int) Math.floor(wX / GRID_SIZE), tGy = (int) Math.floor(wY / GRID_SIZE);

    long tKey = gridKey(tGx, tGy);

    Structure ex = structures.get(tKey);

    if (ex != null) {

      int rw = COST_W[ex.type], rs = COST_S[ex.type]; wood += rw; stone += rs; structures.remove(tKey); sfxFlags |= 8;

      floatingTexts.add(new FloatingText(wX, wY - 8f, "Refund +" + rw + "W +" + rs + "S", 0xffb3f0a8));

      return;

    }

    int[] tg = getPreviewGridTarget();

    int cw = COST_W[selectedStructure], cs = COST_S[selectedStructure];

    if (!isPlacementValid(tg[0], tg[1])) { floatingTexts.add(new FloatingText(px, py - 15f, "Blocked!", 0xffff6666)); return; }

    if (wood < cw || stone < cs) { floatingTexts.add(new FloatingText(px, py - 15f, "Need " + cw + "W " + cs + "S", 0xffff6666)); return; }

    wood -= cw; stone -= cs; structures.put(gridKey(tg[0], tg[1]), new Structure(tg[0], tg[1], selectedStructure));

    sfxFlags |= 8; shakeTimer = 0.08f; shakeIntensity = 1.0f;

    floatingTexts.add(new FloatingText((tg[0] + 0.5f) * GRID_SIZE, tg[1] * GRID_SIZE - 4f, ST_NAMES[selectedStructure], 0xff9ef58e));

  }

  private void tryCraftUpgrade(int i) {

    if (i == 0 && batLevel < 4 && wood >= 4 && stone >= 2) { wood -= 4; stone -= 2; batLevel++; batDamage++; sfxFlags |= 8; floatingTexts.add(new FloatingText(px, py - 15f, "Bat Lv." + batLevel + "!", 0xffffd859)); }

    else if (i == 1 && reachLevel < 3 && wood >= 3 && stone >= 3) { wood -= 3; stone -= 3; reachLevel++; sfxFlags |= 8; floatingTexts.add(new FloatingText(px, py - 15f, "Reach Lv." + reachLevel + "!", 0xffffd859)); }

    else if (i == 2 && health < 100 && wood >= 2 && stone >= 1) { wood -= 2; stone -= 1; health = Math.min(100, health + 35); sfxFlags |= 8; floatingTexts.add(new FloatingText(px, py - 15f, "+35 Health", 0xff7ae070)); }

    else if (i == 3 && (hunger < 100 || thirst < 100) && wood >= 2 && stone >= 2) { wood -= 2; stone -= 2; hunger = Math.min(100, hunger + 35); thirst = Math.min(100, thirst + 35); sfxFlags |= 8; floatingTexts.add(new FloatingText(px, py - 15f, "+35 Food & Water", 0xff70d8ff)); }

  }

  private void triggerAttack() {

    hasAttacked = true; swingTimer = SWING_DURATION; sfxFlags |= 1;

    float rng = 32f + (reachLevel - 1) * 7f, kf = 135f + (reachLevel - 1) * 40f;

    int hits = 0;

    for (Zombie z : zombies) {

      if (!z.alive) continue;

      float dx = z.x - px, dy = z.y - py, d = (float) Math.hypot(dx, dy);

      if (d < rng) {

        hits++;

        float nx = (d > 0.01f) ? dx / d : (facingRight ? 1f : -1f), ny = (d > 0.01f) ? dy / d : 0f;

        damageZombie(z, batDamage, nx * kf, ny * kf);

        if (hits >= 2) break;

      }

    }

    if (hits > 0) { sfxFlags |= 2; shakeTimer = 0.10f; shakeIntensity = 1.5f; return; }

    for (Animal a : animals) {

      if (!a.alive) continue;

      float dx = a.x - px, dy = a.y - py, d = (float) Math.hypot(dx, dy);

      if (d < rng) {

        float nx = (d > 0.01f) ? dx / d : (facingRight ? 1f : -1f), ny = (d > 0.01f) ? dy / d : 0f;

        a.hp -= batDamage; a.hitFlash = 0.15f; a.fleeing = true; a.stateTimer = 2.0f;

        a.dirX = nx; a.dirY = ny; a.vx = nx * kf * 0.8f; a.vy = ny * kf * 0.8f;

        sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.2f;

        if (a.hp <= 0) {

          a.alive = false;

          foodDrops.add(new FoodDrop(a.x, a.y));

          floatingTexts.add(new FloatingText(a.x, a.y - 12f, "+Food!", 0xffffbe55));

        } else {

          floatingTexts.add(new FloatingText(a.x, a.y - 12f, "-" + batDamage, 0xffffffff));

        }

        return;

      }

    }

    int ptx = (int) Math.floor(px / TREE_CELL), pty = (int) Math.floor(py / TREE_CELL);

    for (int tx = ptx - 1; tx <= ptx + 1; tx++) for (int ty = pty - 1; ty <= pty + 1; ty++) {

      int hash = cellHash(tx, ty);

      if (!hasTreeAtCell(tx, ty, hash)) continue;

      long key = gridKey(tx, ty);

      if (choppedTrees.containsKey(key)) continue;

      float trX = treeWorldX(tx, hash), trY = treeWorldY(ty, hash);

      if (overlapsBuilding(trX, trY, 22f)) continue;

      if (Math.hypot(trX - px, trY - py) < 25f) {

        choppedTrees.put(key, 25f); wood++; sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.1f;

        floatingTexts.add(new FloatingText(trX, trY - 12f, "+1 Wood", 0xffe6ba7a)); return;

      }

    }

  }

  @Override public boolean onHoverEvent(MotionEvent e) {

    int action = e.getActionMasked();

    if (action == MotionEvent.ACTION_HOVER_ENTER || action == MotionEvent.ACTION_HOVER_MOVE) {

      mouseScreenX = e.getX();

      mouseScreenY = e.getY();

      usedKeyboardOrMouse = true;

      if (gameState == STATE_PLAYING && !settingsOpen && !craftOpen && health > 0) {

        mouseAiming = true;

      }

      return true;

    }

    return super.onHoverEvent(e);

  }

  @Override public boolean onGenericMotionEvent(MotionEvent e) {

    if ((e.getSource() & InputDevice.SOURCE_CLASS_POINTER) != 0 && e.getActionMasked() == MotionEvent.ACTION_SCROLL) {

      float v = e.getAxisValue(MotionEvent.AXIS_VSCROLL);

      if (v != 0f && gameState == STATE_PLAYING && !settingsOpen && !craftOpen && health > 0 && buildMode) {

        selectedStructure = (selectedStructure + (v < 0f ? 1 : 5)) % 6;

        return true;

      }

    }

    return super.onGenericMotionEvent(e);

  }

  @Override public boolean onKeyDown(int keyCode, KeyEvent event) {

    usedKeyboardOrMouse = true;

    if (keyCode == KeyEvent.KEYCODE_W || keyCode == KeyEvent.KEYCODE_DPAD_UP) { kbUp = true; return true; }

    if (keyCode == KeyEvent.KEYCODE_S || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) { kbDown = true; return true; }

    if (keyCode == KeyEvent.KEYCODE_A || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) { kbLeft = true; return true; }

    if (keyCode == KeyEvent.KEYCODE_D || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { kbRight = true; return true; }

    if (event.getRepeatCount() > 0) {

      if (keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_ESCAPE

          || keyCode == KeyEvent.KEYCODE_P || keyCode == KeyEvent.KEYCODE_B || keyCode == KeyEvent.KEYCODE_C

          || keyCode == KeyEvent.KEYCODE_E || keyCode == KeyEvent.KEYCODE_F || keyCode == KeyEvent.KEYCODE_J) {

        return true;

      }

      return super.onKeyDown(keyCode, event);

    }

    if (keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_P) {

      if (settingsOpen) settingsOpen = false;

      else if (craftOpen) craftOpen = false;

      else if (gameState == STATE_PLAYING && health > 0) {

        if (buildMode) buildMode = false;

        else { settingsOpen = true; clearInputState(); }

      } else if (gameState == STATE_MENU) {

        settingsOpen = !settingsOpen;

      }

      return true;

    }

    if (settingsOpen) return super.onKeyDown(keyCode, event);

    if (craftOpen) {

      if (keyCode == KeyEvent.KEYCODE_C) { craftOpen = false; return true; }

      if (keyCode >= KeyEvent.KEYCODE_1 && keyCode <= KeyEvent.KEYCODE_4) {

        tryCraftUpgrade(keyCode - KeyEvent.KEYCODE_1);

        return true;

      }

      return super.onKeyDown(keyCode, event);

    }

    if (gameState == STATE_MENU) {

      if (keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER) {

        resetWorld();

        gameState = STATE_PLAYING;

        return true;

      }

      return super.onKeyDown(keyCode, event);

    }

    if (health <= 0) {

      if (keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_R) {

        resetWorld();

        return true;

      }

      return super.onKeyDown(keyCode, event);

    }

    if (keyCode == KeyEvent.KEYCODE_B) { buildMode = !buildMode; return true; }

    if (keyCode == KeyEvent.KEYCODE_C) { craftOpen = true; clearInputState(); return true; }

    if (keyCode == KeyEvent.KEYCODE_H) { hintDismissed = true; return true; }

    if (keyCode >= KeyEvent.KEYCODE_1 && keyCode <= KeyEvent.KEYCODE_6) {

      selectedStructure = keyCode - KeyEvent.KEYCODE_1;

      buildMode = true;

      return true;

    }

    if (keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_E) {

      if (buildMode) {

        int[] tg = getPreviewGridTarget();

        handleBuildTap((tg[0] + 0.5f) * GRID_SIZE, (tg[1] + 0.5f) * GRID_SIZE);

      } else {

        triggerAttack();

      }

      return true;

    }

    if (keyCode == KeyEvent.KEYCODE_F || keyCode == KeyEvent.KEYCODE_J) {

      triggerAttack();

      return true;

    }

    return super.onKeyDown(keyCode, event);

  }

  @Override public boolean onKeyUp(int keyCode, KeyEvent event) {

    if (keyCode == KeyEvent.KEYCODE_W || keyCode == KeyEvent.KEYCODE_DPAD_UP) { kbUp = false; return true; }

    if (keyCode == KeyEvent.KEYCODE_S || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) { kbDown = false; return true; }

    if (keyCode == KeyEvent.KEYCODE_A || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) { kbLeft = false; return true; }

    if (keyCode == KeyEvent.KEYCODE_D || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { kbRight = false; return true; }

    return super.onKeyUp(keyCode, event);

  }

  @Override public boolean onTouchEvent(MotionEvent e) {

    if (!hasFocus()) requestFocus();

    int action = e.getActionMasked(), idx = e.getActionIndex(), pid = e.getPointerId(idx);

    float tx = e.getX(idx), ty = e.getY(idx);

    boolean isMouse = e.isFromSource(InputDevice.SOURCE_MOUSE)

        || (idx >= 0 && idx < e.getPointerCount() && e.getToolType(idx) == MotionEvent.TOOL_TYPE_MOUSE);

    if (isMouse) {

      mouseScreenX = tx;

      mouseScreenY = ty;

      usedKeyboardOrMouse = true;

    } else if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {

      mouseAiming = false;

    }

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

      if (action == MotionEvent.ACTION_DOWN) { if (restartBtnRect.contains(tx, ty)) resetWorld(); else if (settingsBtnRect.contains(tx, ty)) settingsOpen = true; }

      return true;

    }

    if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {

      if (settingsBtnRect.contains(tx, ty)) { settingsOpen = true; touchMoving = false; movePointerId = -1; return true; }

      if (craftBtnRect.contains(tx, ty)) { craftOpen = true; touchMoving = false; movePointerId = -1; return true; }

      if (buildBtnRect.contains(tx, ty)) { buildMode = !buildMode; return true; }

      if (hintFadeTimer > 0f && hintRect.contains(tx, ty)) { hintDismissed = true; return true; }

      if (buildMode) for (int i = 0; i < 6; i++) if (buildSlotRects[i].contains(tx, ty)) { selectedStructure = i; return true; }

      if (isMouse) {

        if ((e.getButtonState() & MotionEvent.BUTTON_SECONDARY) != 0) {

          buildMode = !buildMode;

          return true;

        }

        mouseAiming = true;

        float wS = getHeight() / VIRTUAL_HEIGHT;

        float wX = cameraX + tx / wS, wY = cameraY + ty / wS;

        updateAimTowardWorld(wX, wY);

        if (buildMode) handleBuildTap(wX, wY);

        else triggerAttack();

        return true;

      }

      if (tx < getWidth() * 0.45f) {

        if (movePointerId == -1) { movePointerId = pid; updateJoystick(tx, ty); touchMoving = true; }

      } else if (buildMode) {

        float wS = getHeight() / VIRTUAL_HEIGHT; handleBuildTap(cameraX + tx / wS, cameraY + ty / wS);

      } else triggerAttack();

      return true;

    }

    if (action == MotionEvent.ACTION_MOVE) {

      if (isMouse) {

        mouseAiming = true;

        return true;

      }

      if (movePointerId != -1) {

        int mIdx = e.findPointerIndex(movePointerId);

        if (mIdx >= 0) updateJoystick(e.getX(mIdx), e.getY(mIdx));

        return true;

      }

    }

    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP || action == MotionEvent.ACTION_CANCEL) {

      if (!isMouse && (pid == movePointerId || action == MotionEvent.ACTION_CANCEL)) {

        movePointerId = -1; touchMoving = false; joyX = joyY = 0f;

      }

    }

    return true;

  }

  private static float clamp01(float v) { return Math.max(0f, Math.min(1f, v)); }

  private void updateJoystick(float x, float y) {

    joyX = (x - getWidth() * 0.22f) / (getWidth() * 0.18f);

    joyY = (y - getHeight() * 0.55f) / (getHeight() * 0.35f);

    float len = (float) Math.hypot(joyX, joyY);

    if (len > 1f) { joyX /= len; joyY /= len; }

  }

  private void startAudio() {

    if (audioRunning) return;

    audioRunning = true;

    audioThread = new Thread(new Runnable() { @Override public void run() { runMusicLoop(); } }, "SurvivalMusic");

    audioThread.start();

  }

  private void stopAudio() {

    audioRunning = false;

    if (audioThread != null) { try { audioThread.join(300); } catch (InterruptedException ignored) {} audioThread = null; }

  }

  private void runMusicLoop() {

    final int sr = 22050, bufB = Math.max(AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT), 4096);

    AudioTrack track;

    try {

      track = new AudioTrack.Builder()

          .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())

          .setAudioFormat(new AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sr).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())

          .setTransferMode(AudioTrack.MODE_STREAM).setBufferSizeInBytes(bufB).build();

      track.play();

    } catch (Throwable t) { return; }

    final int[][] bass = {{50,46,43,45},{53,50,46,48},{48,44,43,46},{45,41,43,40}};

    final int[][][] arp = {

      {{62,65,69,65},{58,62,65,62},{55,58,62,58},{57,60,64,60}},

      {{65,69,72,69},{62,65,69,65},{58,62,65,62},{60,64,67,64}},

      {{60,63,67,63},{56,60,63,60},{55,58,62,58},{58,62,65,62}},

      {{57,60,64,60},{53,57,60,57},{55,59,62,59},{52,55,59,55}}

    };

    final int[][] mel = {

      {74,0,77,0,76,0,74,0,70,0,74,0,72,0,0,0,67,0,70,0,69,0,65,0,69,0,0,0,0,0,0,0},

      {77,0,76,0,72,0,0,0,74,0,72,0,69,0,0,0,70,0,74,0,72,0,67,0,69,0,0,0,0,0,0,0},

      {72,0,0,75,74,0,72,0,68,0,72,0,67,0,0,0,70,0,67,0,65,0,67,0,63,0,0,0,0,0,0,0},

      {76,0,72,0,69,0,0,0,72,0,69,0,65,0,0,0,71,0,67,0,64,0,0,0,69,0,0,0,0,0,0,0}

    };

    final int[] lens = {3800, 3600, 4000, 3700};

    final short[] buf = new short[1024];

    long sTot = 0, lastG = -1;

    int lastT = currentTrack, sw = 0, sfxR = 0, sfxT = 0, rSeed = 9187;

    double pB = 0, pA = 0, pL = 0, sfxP = 0, rLp = 0;

    while (audioRunning) {

      if (!viewVisible) { sfxFlags = 0; try { Thread.sleep(60); } catch (InterruptedException ignored) {} continue; }

      int trk = currentTrack % 4;

      if (trk != lastT) { lastT = trk; sw = 0; }

      int trig = sfxFlags;

      if (trig != 0) {

        sfxFlags = 0;

        if ((trig & 4) != 0) { sfxT = 4; sfxR = 2400; } else if ((trig & 2) != 0) { sfxT = 2; sfxR = 1700; }

        else if ((trig & 8) != 0) { sfxT = 8; sfxR = 2100; } else if ((trig & 1) != 0) { sfxT = 1; sfxR = 1100; }

        sfxP = 0;

      }

      boolean menu = (gameState == STATE_MENU), alive = (health > 0) || menu;

      float mV = musicMuted ? 0f : musicVolume, sV = sfxVolume;

      int sLen = lens[trk];

      for (int i = 0; i < buf.length; i++) {

        long sIdx = sTot++, gSt = sIdx / sLen;

        if (gSt != lastG) {

          lastG = gSt;

          if (autoCycle && ++sw >= 192) { sw = 0; currentTrack = (currentTrack + 1) % 4; trk = currentTrack; lastT = trk; }

        }

        int step = (int) (gSt % 32), inS = (int) (sIdx % sLen), bar = step / 8;

        double tSt = (double) inS / sLen, mMix = 0.0;

        if (mV > 0.005f) {

          double env = Math.min(1.0, inS / 160.0) * Math.exp(-tSt * 2.6);

          pB += 440.0 * Math.pow(2.0, (bass[trk][bar] - 69) / 12.0) / sr; if (pB >= 1.0) pB -= 1.0;

          pA += 440.0 * Math.pow(2.0, (arp[trk][bar][step % 4] - 69) / 12.0) / sr; if (pA >= 1.0) pA -= 1.0;

          double leadS = 0.0;

          if (mel[trk][step] > 0 && alive) {

            pL += 440.0 * Math.pow(2.0, (mel[trk][step] - 69) / 12.0) / sr; if (pL >= 1.0) pL -= 1.0;

            leadS = (Math.sin(pL * 6.28318) * 0.8 + Math.sin(pL * 12.56637) * 0.2) * Math.min(1.0, inS / 180.0) * Math.exp(-tSt * 2.0) * 0.14;

          }

          rSeed = rSeed * 1664525 + 1013904223;

          rLp = rLp * 0.92 + (((rSeed >> 16) & 0xff) / 128.0 - 1.0) * 0.08;

          mMix = (Math.sin(pB * 6.28318) * env * (menu ? 0.18 : 0.22) + Math.sin(pA * 6.28318) * env * 0.13 + leadS + rLp * (trk == 1 ? 0.045 : 0.015)) * mV;

        }

        double sMix = 0.0;

        if (sfxR > 0 && sV > 0.005f) {

          sfxR--;

          double f = (sfxT == 1) ? 320.0 - (1100 - sfxR) * 0.15 : (sfxT == 2 ? 160.0 + (sfxR / 1700.0) * 140.0 : (sfxT == 4 ? 130.0 : (sfxR > 1050 ? 587.0 : 880.0)));

          double amp = (sfxT == 1) ? 0.12 * (sfxR / 1100.0) : (sfxT == 2 ? 0.26 * (sfxR / 1700.0) : (sfxT == 4 ? 0.28 * (sfxR / 2400.0) : 0.18 * (sfxR / 2100.0)));

          sfxP += f / sr; if (sfxP >= 1.0) sfxP -= 1.0;

          sMix = Math.sin(sfxP * 6.28318) * amp * sV;

        }

        buf[i] = (short) (Math.max(-0.95, Math.min(0.95, mMix + sMix)) * 32767.0);

      }

      try { track.write(buf, 0, buf.length); } catch (Throwable t) { break; }

    }

    try { track.stop(); track.release(); } catch (Throwable ignored) {}

  }

  private void buildTiles() {

    // Rich emerald-forest grass variants

    for (int v = 0; v < 8; v++) {

      Bitmap b = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);

      int base = (v % 2 == 0) ? 0xff3f7a1b : 0xff43801e;

      for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {

        int h = Math.abs((x * 374761393) ^ (y * 668265263) ^ (v * 982451653));

        double wave = Math.sin(x * 0.55 + v) * Math.cos(y * 0.55 - v * 0.7);

        int col = base;

        if (wave < -0.35 || h % 13 == 0) col = 0xff366b16;

        else if (wave > 0.45 || h % 15 == 0) col = 0xff4c8f22;

        b.setPixel(x, y, col);

      }

      if (v == 1) { bladeTuft(b, 3, 6); bladeTuft(b, 11, 12); }

      else if (v == 2) { bladeTuft(b, 8, 4); bladeTuft(b, 4, 13); }

      else if (v == 3) { bladeTuft(b, 6, 9); }

      else if (v == 4) { cloverPatch(b, 4, 6); cloverPatch(b, 11, 11); }

      else if (v == 5) { cloverPatch(b, 8, 8); bladeTuft(b, 2, 12); }

      else if (v == 6) { tinyDaisy(b, 4, 5, 0xfff5f8e6); tinyDaisy(b, 11, 11, 0xffe8c648); }

      else if (v == 7) {

        for (int y = 3; y < 12; y++) for (int x = 3; x < 12; x++) {

          if ((x - 7) * (x - 7) + (y - 7) * (y - 7) <= 16) b.setPixel(x, y, ((x + y) % 3 == 0) ? 0xff599e28 : 0xff4e9123);

        }

        bladeTuft(b, 7, 7);

      }

      grassTiles[v] = b;

    }

    // 16-state organic dirt path autotiles (N=1, E=2, S=4, W=8 grass neighbors)

    for (int mask = 0; mask < 16; mask++) {

      for (int v = 0; v < 2; v++) {

        Bitmap b = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);

        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {

          int h = Math.abs((x * 19349663) ^ (y * 73856093) ^ (v * 45293) ^ (mask * 83492791));

          double patch = Math.sin(x * 0.45 + v * 1.3) + Math.cos(y * 0.45 - v);

          int dirt = (patch < -0.5) ? 0xff734d2b : (patch > 0.65 ? 0xff9a6e42 : 0xff855c35);

          if (h % 37 == 0) dirt = 0xff684d37;

          else if (h % 43 == 0) dirt = 0xffa67a4d;

          boolean inGrass = false, onRim = false;

          if ((mask & 1) != 0) {

            float d = 2.4f + 1.3f * (float) Math.sin(x * 0.75 + 0.4) + (h % 2);

            if (y < d) { inGrass = true; if (y >= d - 1.0f) onRim = true; }

          }

          if ((mask & 4) != 0) {

            float d = 2.4f + 1.3f * (float) Math.cos(x * 0.7 + 1.1) + (h % 2);

            if (15 - y < d) { inGrass = true; if (15 - y >= d - 1.0f) onRim = true; }

          }

          if ((mask & 8) != 0) {

            float d = 2.4f + 1.3f * (float) Math.sin(y * 0.75 + 1.8) + (h % 2);

            if (x < d) { inGrass = true; if (x >= d - 1.0f) onRim = true; }

          }

          if ((mask & 2) != 0) {

            float d = 2.4f + 1.3f * (float) Math.cos(y * 0.7 + 0.6) + (h % 2);

            if (15 - x < d) { inGrass = true; if (15 - x >= d - 1.0f) onRim = true; }

          }

          if (inGrass) {

            if (onRim) b.setPixel(x, y, 0xff285210);

            else b.setPixel(x, y, (h % 5 == 0) ? 0xff4e9123 : (h % 3 == 0 ? 0xff366b16 : 0xff3f7a1b));

          } else {

            b.setPixel(x, y, dirt);

          }

        }

        pathTiles[mask][v] = b;

      }

    }

    // 4 small inner-corner grass overlays for curved dirt paths

    for (int cIdx = 0; cIdx < 4; cIdx++) {

      Bitmap cb = Bitmap.createBitmap(5, 5, Bitmap.Config.ARGB_8888);

      for (int y = 0; y < 5; y++) for (int x = 0; x < 5; x++) {

        int cx = (cIdx == 1 || cIdx == 2) ? 4 - x : x;

        int cy = (cIdx == 2 || cIdx == 3) ? 4 - y : y;

        float dist = cx + cy * 0.9f;

        if (dist <= 3.2f) cb.setPixel(x, y, (dist >= 2.2f) ? 0xff285210 : (((x + y) % 2 == 0) ? 0xff3f7a1b : 0xff4b8c22));

      }

      pathCorners[cIdx] = cb;

    }

    // 16-state big lake autotiles (normal & snowy shorelines)

    buildLakeTileSet(lakeTiles, lakeCorners, false);

    buildLakeTileSet(snowLakeTiles, snowLakeCorners, true);

    for (int v = 0; v < 3; v++) {

      Bitmap b = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);

      int base = (v == 0) ? 0xffe6f0fa : (v == 1 ? 0xffd2e0f0 : 0xffbdd0e6);

      for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {

        int h = Math.abs((x * 19349663) ^ (y * 73856093) ^ (v * 45293));

        b.setPixel(x, y, h % 11 == 0 ? 0xffc4d6ec : (h % 17 == 0 ? 0xffa8c2e2 : base));

      }

      snowTiles[v] = b;

    }

    for (int v = 0; v < 3; v++) {

      Bitmap b = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);

      int base = (v == 0) ? 0xffd9c382 : (v == 1 ? 0xffccb470 : 0xffbe9f5c);

      for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {

        int h = Math.abs((x * 83492791) ^ (y * 374761393) ^ (v * 98245));

        b.setPixel(x, y, h % 11 == 0 ? 0xffc7ad66 : (h % 17 == 0 ? 0xffb59550 : base));

      }

      sandTiles[v] = b;

    }

    for (int v = 0; v < 2; v++) {

      Bitmap b = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);

      for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {

        int h = Math.abs((x * 73856093) ^ (y * 19349663) ^ (v * 83492791));

        b.setPixel(x, y, h % 9 == 0 ? 0xff30343b : (h % 13 == 0 ? 0xff4a4f59 : (h % 29 == 0 ? 0xff4c6b36 : 0xff3d4149)));

      }

      b.setPixel(3, 4, 0xff26292e); b.setPixel(11, 11, 0xff26292e); b.setPixel(12, 10, 0xff4c6b36);

      if (v == 1) for (int i = 2; i < 14; i++) { b.setPixel(i, 7, (i % 3 == 0) ? 0xff857034 : 0xffbfa047); b.setPixel(i, 8, 0xff9e833a); }

      roadTiles[v] = b;

    }

    sidewalkBmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);

    for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {

      int h = Math.abs((x * 19349663) ^ (y * 83492791));

      sidewalkBmp.setPixel(x, y, (x == 0 || y == 0 || x == 8 || y == 8) ? 0xff545961 : (h % 19 == 0 ? 0xff4e6e38 : (h % 7 == 0 ? 0xff6c727a : 0xff7b828c)));

    }

  }

  private void buildLakeTileSet(Bitmap[][] tiles, Bitmap[] corners, boolean snowy) {

    int landCol = snowy ? 0xffdbe8f5 : 0xff3f7a1b;

    int landDark = snowy ? 0xffb8cfe6 : 0xff2b5712;

    int shoreSand = snowy ? 0xff9cbcd9 : 0xffb3965b;

    int shallowCol = snowy ? 0xff4684b8 : 0xff388ec9;

    int deepCol = snowy ? 0xff275a8a : 0xff226eb3;

    int rippleCol = snowy ? 0xff85bae6 : 0xff63b8f2;

    for (int mask = 0; mask < 16; mask++) {

      for (int v = 0; v < 2; v++) {

        Bitmap b = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);

        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {

          int h = Math.abs((x * 19349663) ^ (y * 73856093) ^ (v * 45293) ^ (mask * 374761393));

          float minEdge = 99f;

          if ((mask & 1) != 0) minEdge = Math.min(minEdge, y + 0.6f * (float) Math.sin(x * 0.7));

          if ((mask & 4) != 0) minEdge = Math.min(minEdge, (15 - y) + 0.6f * (float) Math.cos(x * 0.7));

          if ((mask & 8) != 0) minEdge = Math.min(minEdge, x + 0.6f * (float) Math.sin(y * 0.7));

          if ((mask & 2) != 0) minEdge = Math.min(minEdge, (15 - x) + 0.6f * (float) Math.cos(y * 0.7));

          if (minEdge < 1.6f) b.setPixel(x, y, (h % 4 == 0) ? landDark : landCol);

          else if (minEdge < 3.2f) b.setPixel(x, y, shoreSand);

          else if (minEdge < 5.0f) b.setPixel(x, y, (minEdge < 3.9f && (x + y) % 3 == 0) ? rippleCol : shallowCol);

          else {

            boolean rip = (v == 0 && y % 6 == 2 && (x % 7 >= 1 && x % 7 <= 3))

                || (v == 1 && y % 6 == 4 && ((x + 3) % 7 >= 1 && (x + 3) % 7 <= 3));

            b.setPixel(x, y, rip ? rippleCol : (h % 9 == 0 ? shallowCol : deepCol));

          }

        }

        tiles[mask][v] = b;

      }

    }

    for (int cIdx = 0; cIdx < 4; cIdx++) {

      Bitmap cb = Bitmap.createBitmap(5, 5, Bitmap.Config.ARGB_8888);

      for (int y = 0; y < 5; y++) for (int x = 0; x < 5; x++) {

        int cx = (cIdx == 1 || cIdx == 2) ? 4 - x : x;

        int cy = (cIdx == 2 || cIdx == 3) ? 4 - y : y;

        float dist = (float) Math.hypot(cx, cy);

        if (dist <= 2.2f) cb.setPixel(x, y, landCol);

        else if (dist <= 3.6f) cb.setPixel(x, y, shoreSand);

        else if (dist <= 4.7f) cb.setPixel(x, y, shallowCol);

      }

      corners[cIdx] = cb;

    }

  }

  private void buildSprites() {

    int[] emeraldPal = p(0xff143810, 0xff245c18, 0xff3c8a22, 0xff5eb32f, 0xff8ad647);

    int[] blossomPal = p(0xff123315, 0xff1f5221, 0xff31782e, 0xff4ca33d, 0xff75c752);

    int[] olivePal   = p(0xff334210, 0xff526e18, 0xff789c22, 0xff9ec232, 0xffc7de4e);

    int[] autumnPal  = p(0xff4a210c, 0xff7a3b14, 0xffab571c, 0xffd47928, 0xffeba542);

    int[] saplingPal = p(0xff194214, 0xff2b691c, 0xff479928, 0xff6ec23a, 0xff9be055);

    int[] pinePal    = p(0xff123318, 0xff1f5425, 0xff307834, 0xff479c43, 0xff6ec25b);

    int[] snowPal    = p(0xff1c3638, 0xff2c5657, 0xff457878, 0xffa8c7d9, 0xffeaf4fc);

    forestTrees[0] = buildTreeSprite(38, 46, emeraldPal, false, 101L);

    forestTrees[1] = buildTreeSprite(42, 48, blossomPal, true,  202L);

    forestTrees[2] = buildTreeSprite(38, 46, olivePal,   false, 303L);

    forestTrees[3] = buildTreeSprite(36, 44, autumnPal,  false, 404L);

    forestTrees[4] = buildTreeSprite(26, 33, saplingPal, false, 505L);

    forestTrees[5] = buildPineSprite(32, 48, pinePal,    606L);

    snowPineBmp    = buildPineSprite(32, 48, snowPal,    707L);

    oakTreeBmp     = forestTrees[0];

    pineTreeBmp    = forestTrees[5];

    fernBmps[0] = buildFernSprite(14, 12, false);

    fernBmps[1] = buildFernSprite(14, 12, true);

    mushroomBmps[0] = s("...rrrr.../..rWrrWrr./.rrrrrrrrr/.rrrrrrrrr/..kkkkkkk./...kWWk.../...kWWk.../...kkkk...", "rkW", p(0xff2b1b10, 0xffd9362b, 0xfff5f0e1));

    mushroomBmps[1] = s("..oooo..../.oOOooo.../oooooooo../.kkOOkk.../..kYYk..../..kYYk..oo/.oOOo..oOo/.kYYk..kkk/..kk......", "koOY", p(0xff382210, 0xffd96b1f, 0xfff7a63b, 0xfff2cc79));

    mushroomBmps[2] = s("...bbbb.../..bBBbbb../.bbbbbbbb./..kkbbkk../...kcck.../...kcck.../...kkkk...", "kbBc", p(0xff1a2233, 0xff3d7de0, 0xff7fc4ff, 0xffc7dcf0));

    flowerPatchBmps[0] = s("..W...W.../W.Y.W...W./..W..W.Y.W/....W...W./..g..g.g../.g.g..g...", "WYg", p(0xfff7fae8, 0xffe8c245, 0xff316918));

    flowerPatchBmps[1] = s(".O...O..../OYYO..O.../.OO..OYYO./..g...OO../.g.g..g.../...g.g....", "OYg", p(0xffe86e25, 0xffffc445, 0xff316918));

    flowerPatchBmps[2] = s("..P....P../.PWP..PWP./..P....P../.g.g..g.g./..g....g..", "PWg", p(0xff8c5ce6, 0xfff5e88c, 0xff316918));

    pebblePatchBmp = s("...kkk..../..kLLMk.../..kMMDk.../...kkk..kk/.......kMk/.......kDk/........kk", "kLMD", p(0xff2e302c, 0xff91968e, 0xff6e736b, 0xff525750));

    lilyPadBmp = s("..kkkkk../.kGGGGGk./kGGLLPGk./kGGLPPGGk/kGGGGGGGk/.kGGkGGk./..kk.kk..", "kGLP", p(0xff173b14, 0xff398229, 0xff63b53f, 0xfff59bc0));

    // Wildlife sprites (Deer, Rabbit, Fox, Chicken - 2 animation frames each + flipped left)

    int[] deerPal = p(0xff2b190d, 0xffa86a38, 0xffd1965e, 0xfff0e2c8, 0xff241610);

    animalRight[AN_DEER][0] = s("..........k..k../.........kCCkCCk/.........kBBBBk./........kBBEBBk./..kkkkkkBBBBk.../kCBBBBBBBBk...../kBBBBBBBBBk...../.kBBBCCBBBk...../.kBBk..kBBk...../.kBBk..kBBk...../.kWWk..kWWk...../.kkkk..kkkk.....", "kBCEW", deerPal);

    animalRight[AN_DEER][1] = s("..........k..k../.........kCCkCCk/.........kBBBBk./........kBBEBBk./..kkkkkkBBBBk.../kCBBBBBBBBk...../kBBBBBBBBBk...../.kBBBCCBBBk...../kBBk....kBBk..../kBBk.....kBBk.../.kWWk.....kWWk../..kkk.....kkk...", "kBCEW", deerPal);

    int[] rabPal = p(0xff2b2520, 0xfff2ebe1, 0xffc9b69c, 0xffe896a4, 0xff1c1614);

    animalRight[AN_RABBIT][0] = s("....kk.kk./....kPkPk./...kWWWWk./..kWWWEWPk/.kWWWWWWk./kWWTTWWk../kWWTTWWk../.kWWkWWk../.kkk.kkk..", "kWTPE", rabPal);

    animalRight[AN_RABBIT][1] = s(".....kk.kk/.....kPkPk/....kWWWWk/..kkWWWEWP/kWWWWWWWk./kWWTTTWWk./.kWWkkWWk./kWWk..kWWk/kkk....kkk", "kWTPE", rabPal);

    int[] foxPal = p(0xff2b170e, 0xffdb5e1d, 0xfff58438, 0xfff7f5ed, 0xff29201e);

    animalRight[AN_FOX][0] = s("........k..k../.......kOOkOk./..kkk..kOODODk/kWWOOkOOOOOk../kWWOOOOOOOOOk./.kOOOOOOOOOk../..kOOWWOOOk.../..kDDk.kDDk.../..kDDk.kDDk.../..kkkk.kkkk...", "kODW", foxPal);

    animalRight[AN_FOX][1] = s("........k..k../.......kOOkOk./.kkk...kOODODk/kWWOOkOOOOOk../kWWOOOOOOOOOk./.kOOOOOOOOOk../..kOOWWOOOk.../..kDDk..kDDk../.kDDk....kDDk./.kkk.....kkk..", "kODW", foxPal);

    int[] chkPal = p(0xff26201a, 0xfff7f4ea, 0xffd4cbb8, 0xffdb342c, 0xfff0b435);

    animalRight[AN_CHICKEN][0] = s("....kk..../....kRRk../...kWWWWk./..kWWkWWYk/kWWWWWWk../kWWSSWWk../.kWWWWk.../..kYYk..../..kYYk..../..kkkk....", "kWSRY", chkPal);

    animalRight[AN_CHICKEN][1] = s("....kk..../....kRRk../...kWWWWk./..kWWkWWYk/kWWWWWWk../kWWSSWWk../.kWWWWk.../..kYkkYk../.kYk..kYk./.kkk..kkk.", "kWSRY", chkPal);

    for (int a = 0; a < 4; a++) {

      animalLeft[a][0] = flip(animalRight[a][0]);

      animalLeft[a][1] = flip(animalRight[a][1]);

    }

    ruinWallBmp = s("kkkkkGkkkkGkkkkk/kLLLLGgLLGgLLLLk/kLLMMGGMMGGMMLLk/kMMMMMMMMMMMMMMk/kkkkkkkkkkkkkkkk/kMMk..kMMk..kMMk/kMMk..kMMk..kMMk/kDDk..kDDk..kDDk/kkkkkkkkkkkkkkkk/kMMMMGMkkMGMMMMk/kDDMMGGMMGGMMDDk/kDDDDGGGGGGDDDDk/kDDDDDDGGDDDDDDk/kddddddddddddddk/kddddddddddddddk/kkkkkkkkkkkkkkkk", "kMDLGg", p(0xff22252b, 0xff6e747d, 0xff4f545c, 0xff9198a3, 0xff3b6932, 0xff579144));

    rubbleBmp = s("....kkkk....../..kkLLLLkk..../.kLLMMBBMMkk../kLMMMMBBMMMMk./kMMMDDDDDDMMDk/kDDDDDDDDDDDDk/.kkkkkkkkkkkk.", "kDMLB", p(0xff23262b, 0xff5a6068, 0xff818994, 0xffabb3bd, 0xff7a4939));

    wreckedCarBmp = s("...kkkkkkkkkk.../..kGGGGGGGGGGk../.kGGWWWWWWWWGGk./kRRRRRRRRRRRRRRk/kRRRRRRRRRRRRRRk/kDDDDDDDDDDDDDDk/kDDkkDDDDDDkkDDk/kDkDDkDDDDkDDkDk/.kkkk..kk..kkkk.", "kRDrGW", p(0xff1c1917, 0xff7d462b, 0xff59311e, 0xffa66544, 0xff4c6775, 0xff262a2e));

    streetlampBmp = s("..kkkkk../.kYYYYYk./kYYLYYYk./.kkkkkkk./...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../..kMMMk../..kkkkk..", "kMLY", p(0xff1c1f24, 0xff4f565e, 0xff77808a, 0xffffe380));

    spikeTrapBmp = s("kBkkkkkkkkkkkkBk/kBBSSSSSSSSSSBBk/kBSSMkkkkkkMSSBk/kBSkSSSSSSSSkSBk/kBSkSMkSSkMSkSBk/kBSkSSSSSSSSkSBk/kBSMkSSSSSSkMSBk/kBSSMkkkkkkMSSBk/kBSkSSSSSSSSkSBk/kBSkSMkSSkMSkSBk/kBSSSSSSSSSSSSBk/kbbSSSSSSSSSSbbk/kbbbbbbbbbbbbbbk/kkkkkkkkkkkkkkkk", "kBbMS", p(0xff241810, 0xff85542d, 0xff5c381c, 0xff8a949e, 0xffd2dce6));

    towerBmp = s("kkkkkkkkkkkkkkkk/kLLLLLLLLLLLLLLk/kLkkLLLLLLLLkkLk/kBBBBBBBBBBBBBBk/kkkkkkkkkkkkkkkk/.kBBBBMMMMBBBBk./.kBbbBMMMMBbbBk./.kBBBBDDDDbbbbk./.kkkkkkkkkkkkkk./.kBBkMMMMMMkBBk./.kbbkMLLLLMkbbk./.kBBkMMMMMMkBBk./.kbbkDDDDDDkbbk./..kBBkDDDDkBBk../..kbbkDDDDkbbk../..kbbkddddkbbk../..kkkkkkkkkkkk..", "kBbMD", p(0xff1f160f, 0xff9e6838, 0xff6b4423, 0xff87919b, 0xff5a626b));

    stumpBmp = s(".....kkkkkk...../...kkCCCCCCkk.../..kCCcCCCCCcCCk../..kCCcCcCCcCcCCk../...kCCCCCCCCCCk.../...kBbbBBBBbbBk.../...kBbbBbbBbbBk.../..kBBbbBbbBbbBBk../.kBbbbbBbbBbbbbBk./kBBbbbbbbbbbbbbBBk/.kkkkkkkkkkkkkkkk.", "kbBCc", p(0xff2b190d, 0xff59351e, 0xff804e2c, 0xffe0b475, 0xffbd8d52));

    snowRockBmp = s("....kkkk....../..kkWWWWkk../.kWWLLLLWWk./kWLLMMMMLLWk/kWLMMMMMMMLWk/kLMMMMMMMMMLk/kMMMMDDDDMMDk/.kDDDDDDDDk./..kkkkkkkk..", "kLMWD", p(0xff23282e, 0xff737d87, 0xff9aa4b0, 0xffd4e2f0, 0xff5c646b));

    cactusBmp = s("....kGGk..../....kGGk..../....kGGk..../..kGGGGk..../..kGGGGk..../.kGGkGk..../.kGGk.Gk..../kGGk..Gk..../kGG...Gk..../kGG...Gk..../..kGGGGGk...", "kG", p(0xff24471f, 0xff488c3f));

    woodWallBmp = s("kkkkkkkkkkkkkkkk/kLLLLLLLLLLLLLLk/kLLLLLLLLLLLLLLk/kBBBBBBBBBBBBBBk/kkkkkkkkkkkkkkkk/kBBBBkBBBBkBBBBk/kBbbBkBbbBkBbbBk/kBBBBkBBBBkBBBBk/kbbbbkbbbbkbbbbk/kkkkkkkkkkkkkkkk/kBBkBBBBBBkBBBBk/kbbkBbbbbBkBbbBk/kBBkBBBBBBkBBBBk/kbbkbbbbbbkbbbbk/kbbbbbbbbbbbbbbk/kddddddddddddddk/kddddddddddddddk/kkkkkkkkkkkkkkkk", "kLBbd", p(0xff26170d, 0xffba834f, 0xff915c31, 0xff704322, 0xff543118));

    stoneWallBmp = s("kkkkkkkkkkkkkkkk/kLLLLLLLLLLLLLLk/kLLLLLLLLLLLLLLk/kMMMMMMMMMMMMMMk/kkkkkkkkkkkkkkkk/kMMMMMkMMMkMMMMk/kMLLLMkMLMkMLLMk/kMMMMMkMMMkMMMMk/kDDDDDkDDDkDDDDk/kkkkkkkkkkkkkkkk/kMMMkMMMMMMkMMMk/kMLMkMLLLLMkMLMk/kMMMkMMMMMMkMMMk/kDDDkDDDDDDkDDDk/kDDDDDDDDDDDDDDk/kddddddddddddddk/kddddddddddddddk/kkkkkkkkkkkkkkkk", "kLMDd", p(0xff1e2228, 0xffb4bec7, 0xff869099, 0xff626b73, 0xff495057));

    gateClosedBmp = s("kkkk........kkkk/kBBk........kBBk/kBBkkkkkkkkkkBBk/kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/kBBkkkkkkkkkkBBk/kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/kBBkkkkkkkkkkBBk/kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kbbkIIkIIkIIkbbk/kbbkkkkkkkkkkbbk/kbbk........kbbk/kkkk........kkkk", "kBbI", p(0xff20160d, 0xff9c6638, 0xff6b4322, 0xff7d8a96));

    gateOpenBmp = s("kkkk........kkkk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kbbk........kbbk/kbbk........kbbk/kbbk........kbbk/kkkk........kkkk", "kBb", p(0xff20160d, 0xff9c6638, 0xff6b4322));

    int[] fPal = p(0xff201816, 0xffffe666, 0xffff8824, 0xffe03b1f, 0xff85522d, 0xff59341c, 0xff78818a, 0xffa6b0ba);

    campfireBmps[0] = s(".......kk......./......kYYk....../.....kOYYOk...../.....kROOYk...../....kRROYYOk..../....kRRROORk..../...kkBBRRBBkk.../..kSSBBBBBBSSk../.kSMMSbbbbSMMSk./.kSMMSkBBkSMMSk./.kSSSSkbbkSSSSk./..kSSkSSSSkSSk../...kSSSSSSSSk.../....kkkkkkkk....", "kYORBbSM", fPal);

    campfireBmps[1] = s("........kk....../.......kYYk...../......kOYYOk..../....kkROOYOk..../....kOYOYYOk..../....kRROOORk..../...kkBBRRBBkk.../..kSSBBBBBBSSk../.kSMMSbbbbSMMSk./.kSMMSkBBkSMMSk./.kSSSSkbbkSSSSk./..kSSkSSSSkSSk../...kSSSSSSSSk.../....kkkkkkkk....", "kYORBbSM", fPal);

    pondFullBmp = s("......kkkkkkkkkkkk....../....kkBBBBBBBBBBBBkk..../..kkBBWWWWWWWWWWWWBBkk../.kBWWWWWWWWWWWWWWWWWWBk./.kBWWLLLLWWWWWWWWWWWWBk./kBWWLLWWWWWWWWLLWWWWWWBk/kBWWWWWWWWWWWLLLLGWWWWBk/kBWWWWWWDDDDWWWWGGWWWWBk/kBWWWWDDDDDDDDWWWWWWWWBk/kBWWWWWDDDDDDWWWWLLWWWBk/.kBWWWWWWWWWWWWWWLLWWBk./.kBWWWWWWLLWWWWWWWWWWBk./..kkBWWWWWWWWWWWWWWBkk../....kkBBBBBBBBBBBBkk..../......kkkkkkkkkkkk......", "kBWDLG", p(0xff28381d, 0xff786643, 0xff2876bf, 0xff1c5799, 0xff7fd0ff, 0xff499432));

    pondDryBmp = s("......kkkkkkkkkkkk....../....kkBBBBBBBBBBBBkk..../..kkBBMMMMMMMMMMMMBBkk../.kBMMMMMMMMMMMMMMMMMMBk./.kBMMMMDDDDDDDDMMMMMMBk./kBMMMDDDDDDDDDDDDMMMMMBk/kBMMMDDDDWWDDDDDDMMMMMBk/kBMMMDDDWWWWDDDDDMMMMMBk/kBMMMMDDDDDDDDDDDMMMMMBk/kBMMMMMDDDDDDDDDMMMMMMBk/.kBMMMMMMMMMMMMMMMMMMBk./.kBMMMMMMMMMMMMMMMMMMBk./..kkBMMMMMMMMMMMMMMBkk../....kkBBBBBBBBBBBBkk..../......kkkkkkkkkkkk......", "kBMDW", p(0xff2a3b1f, 0xff8c7d52, 0xff6e603d, 0xff54492e, 0xff3f6c8a));

    berryBushRipeBmp = buildBushSprite(18, 15, true);

    berryBushBareBmp = buildBushSprite(18, 15, false);

    foodDropBmp = s("....kGk.../..kkkkkk../.kRRRRRRk./kRRHRRRRRk/kRRRRRRRRk/kRRRRddRRk/.kRRddddk./..kkkkkk..", "kGRHd", p(0xff241111, 0xff549c3d, 0xffd93232, 0xffff8c8c, 0xff9c1e1e));

    logBmp = s("....kkkk../...kCCCBk./..kCCBBbk./..kBBbbbk./.kBBbbbk../.kBbbbbk./kBBbbbk.../kBbbbk..../kBbbk...../kbbk....../.kk.......", "kbBC", p(0xff26170d, 0xff643d22, 0xff8a5733, 0xffd6a669));

    rockBmp = s(".....kkkkkk...../...kkGGLLLLkk../..kGGGGLLMMMMkk./.kGGGMMMMMMLLLLk/kLLMMMMMMMMMMMMk/kMMMMMMMMDDDDMMk/kMMMMDDDDDDDDDDk/.kDDDDDDDDDDDDk./..kkkkkkkkkkkk..", "kDMLG", p(0xff2e241d, 0xff594538, 0xff7d624f, 0xffa1846e, 0xff4c8f29));

    int[] pPal = p(0xff1c1816, 0xff7c4b2a, 0xff5b351c, 0xffe8b78f, 0xff1f1f24, 0xff326fc4, 0xff224e8f, 0xff2e3440, 0xff543622);

    playerRight[0] = s("....kkkkkk..../...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../..kSSSSSSSSk../...kkSSSSkk.../.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../...kPPPPPPk.../...kPPkkPPk.../...kPP..PPk.../...kRR..RRk.../...kkk..kkk...", "kHhSKBbPR", pPal);

    playerRight[1] = s("............../....kkkkkk..../...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../..kSSSSSSSSk../...kkSSSSkk.../.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../...kPPPPPPk.../..kPPk..kPPk../..kRRk..kRRk../..kkk....kkk..", "kHhSKBbPR", pPal);

    playerLeft[0] = flip(playerRight[0]); playerLeft[1] = flip(playerRight[1]);

    int[] z0 = p(0xff1a1f18, 0xff88a67e, 0xff6b8763, 0xff1d231b, 0xff8a3638, 0xff612325, 0xff3e393d, 0xff2c2627);

    int[] z1 = p(0xff1c1f14, 0xffa8bd6e, 0xff849950, 0xffcc2222, 0xffb3682e, 0xff82461b, 0xff3a3c42, 0xff282422);

    int[] z2 = p(0xff15171c, 0xff5a7858, 0xff40573e, 0xffff3838, 0xff555066, 0xff3b3747, 0xff2c2f38, 0xff1f1d21);

    String zA = "....kkkkkk..../...kGGGGGGk.../..kGgGGGGGGk../..kGGKGGGGKk../..kGGGGGGGGk../...kkGGGGkk.../.kRRRRRRRRRRk./..kRRrRRRRGGGk/..kRRrRRRGGGGk/..kRRRRRRkkkk./...kPPPPPPk.../...kPPkkPPk.../...kPP..PPk.../...kdd..ddk.../...kkk..kkk...";

    String zB = "............../....kkkkkk..../...kGGGGGGk.../..kGgGGGGGGk../..kGGKGGGGKk../..kGGGGGGGGk../...kkGGGGkk.../.kRRRRRRRRRRk./..kRRrRRRRGGGk/..kRRrRRRGGGGk/..kRRRRRRkkkk./...kPPPPPPk.../.kPPk..kPPk../..kddk..kddk../..kkk....kkk..";

    zombieRight[0][0] = s(zA, "kGgKRrPd", z0); zombieRight[0][1] = s(zB, "kGgKRrPd", z0);

    zombieRight[1][0] = s(zA, "kGgKRrPd", z1); zombieRight[1][1] = s(zB, "kGgKRrPd", z1);

    zombieRight[2][0] = s("....kkkkkkkk..../...kGGGGGGGGk../..kGgGGGGGGGGk./..kGGGKGGGGKGk./..kGGGGGGGGGGk./...kkGGGGGGkk.../.kkRRRRRRRRRRkk./kRRRRrRRRRrRRGGG/kRRRRrRRRRrRRGGG/kRRRRRRRRRRRRkkk/..kRRRRRRRRRRk../..kPPPPkkPPPPk../..kPPPP..PPPPk../..kPPPP..PPPPk../..kdddd..ddddk../..kkkkk..kkkkk..", "kGgKRrPd", z2);

    zombieRight[2][1] = s("................/....kkkkkkkk..../...kGGGGGGGGk../..kGgGGGGGGGGk./..kGGGKGGGGKGk./..kGGGGGGGGGGk./...kkGGGGGGkk.../.kkRRRRRRRRRRkk./kRRRRrRRRRrRRGGG/kRRRRrRRRRrRRGGG/kRRRRRRRRRRRRkkk/..kRRRRRRRRRRk../..kPPPPkkPPPPk../.kPPPPk..kPPPPk./.kddddk..kddddk./.kkkkk....kkkkk.", "kGgKRrPd", z2);

    for (int v = 0; v < 3; v++) { zombieLeft[v][0] = flip(zombieRight[v][0]); zombieLeft[v][1] = flip(zombieRight[v][1]); }

    iconHeart = s(".kk...kk./kRRk.kRRk/kHRRkkRRk/kHRRRRRRk/kRRRRRRRk/.kRRRRRk./..kRRRk../...kRk.../....k....", "kRH", p(0xff181014, 0xffd83b3b, 0xfff58080));

    iconHunger = s("....kkkk./...kMMMMk/..kMHMMMk/..kMMMMMk/.kkMMMMk./kBBkkk.../kBkk...../kkk......", "kMHB", p(0xff20140a, 0xffc66f2b, 0xffe8964e, 0xffe8dec8));

    iconThirst = s("....k..../...kBk.../..kBBBk../.kBHBBBk./.kBHBBBk./kBBBBBBBk/kBBBBBBBk/.kBBBBBk./..kkkkk..", "kBH", p(0xff101c2a, 0xff3b94e8, 0xff94d2ff));

    iconGear = s("....kkk..../.kk.kWk.kk./kWWkkWkkWWk/.kWWWWWkk../kkWWkkkWWkk/kWWk...kWWk/kkWWkkkWWkk/..kkWWWWk../kWWkkWkkWWk/.kk.kWk.kk./....kkk....", "kW", p(0xff141820, 0xffd8e2f0));

  }

  private Bitmap buildTreeSprite(int w, int h, int[] pal, boolean blossoms, long seed) {

    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);

    float cx = w / 2f;

    int baseY = h - 2, canopyTopY = (int) (h * 0.42f);

    drawTrunkAndRoots(b, cx, baseY, canopyTopY, w < 30 ? 2.2f : 3.4f);

    int[] backPal = {pal[0], pal[0], pal[1], pal[1], pal[2]};

    if (w < 30) {

      drawLeafBlob(b, cx, h * 0.48f, 9.5f, 8f, backPal, false, seed + 1);

      drawLeafBlob(b, cx - 3.5f, h * 0.42f, 7f, 6.5f, pal, false, seed + 2);

      drawLeafBlob(b, cx + 3.5f, h * 0.43f, 6.8f, 6f, pal, false, seed + 3);

      drawLeafBlob(b, cx - 1f, h * 0.28f, 7.5f, 6.8f, pal, false, seed + 4);

    } else {

      drawLeafBlob(b, cx - 7f, h * 0.54f, 10f, 8f, backPal, blossoms, seed + 1);

      drawLeafBlob(b, cx + 7f, h * 0.54f, 10f, 8f, backPal, blossoms, seed + 2);

      drawLeafBlob(b, cx - 9f, h * 0.43f, 9.5f, 8.5f, pal, blossoms, seed + 3);

      drawLeafBlob(b, cx + 9f, h * 0.44f, 9.5f, 8.5f, pal, blossoms, seed + 4);

      drawLeafBlob(b, cx, h * 0.42f, 11.5f, 9.5f, pal, blossoms, seed + 5);

      drawLeafBlob(b, cx - 5f, h * 0.28f, 9.5f, 8f, pal, blossoms, seed + 6);

      drawLeafBlob(b, cx + 4.5f, h * 0.29f, 8.5f, 7.5f, pal, blossoms, seed + 7);

      drawLeafBlob(b, cx - 1f, h * 0.20f, 9f, 7f, pal, blossoms, seed + 8);

    }

    return b;

  }

  private Bitmap buildPineSprite(int w, int h, int[] pal, long seed) {

    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);

    float cx = w / 2f;

    int baseY = h - 2;

    drawTrunkAndRoots(b, cx, baseY, (int) (h * 0.58f), 2.8f);

    float[] tierY = {h * 0.65f, h * 0.49f, h * 0.34f, h * 0.20f};

    float[] tierRx = {13.5f, 11.5f, 9f, 6f};

    float[] tierRy = {7.5f, 7f, 6.5f, 6f};

    for (int t = 0; t < 4; t++) {

      drawLeafBlob(b, cx - 1.5f, tierY[t], tierRx[t], tierRy[t], pal, false, seed + t * 17L);

      drawLeafBlob(b, cx + 2f, tierY[t] + 0.5f, tierRx[t] * 0.85f, tierRy[t] * 0.9f, pal, false, seed + t * 31L);

    }

    return b;

  }

  private Bitmap buildBushSprite(int w, int h, boolean ripe) {

    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);

    int[] pal = p(0xff153812, 0xff245c19, 0xff3b8724, 0xff59ad31, 0xff80cc47);

    drawLeafBlob(b, w * 0.33f, h * 0.55f, 5.2f, 4.5f, pal, false, 11L);

    drawLeafBlob(b, w * 0.67f, h * 0.55f, 5.2f, 4.5f, pal, false, 22L);

    drawLeafBlob(b, w * 0.50f, h * 0.42f, 5.8f, 4.8f, pal, false, 33L);

    if (ripe) {

      int[] bx = {5, 8, 12, 6, 10, 13}, by = {5, 4, 6, 9, 8, 10};

      for (int i = 0; i < bx.length; i++) {

        setPx(b, bx[i], by[i], 0xffe02d26);

        setPx(b, bx[i] - 1, by[i], 0xffff7d54);

      }

    }

    return b;

  }

  private Bitmap buildFernSprite(int w, int h, boolean golden) {

    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);

    int dark = golden ? 0xff285414 : 0xff1e4714;

    int mid  = golden ? 0xff498c24 : 0xff367521;

    int hi   = golden ? 0xff73bd38 : 0xff57a332;

    int cx = w / 2, cy = h - 3;

    int[][] dirs = {{-4, -3}, {-5, 0}, {-3, -5}, {0, -6}, {3, -5}, {5, 0}, {4, -3}};

    for (int[] d : dirs) {

      for (int s = 1; s <= 4; s++) {

        int px = cx + Math.round(d[0] * (s / 4f));

        int py = cy + Math.round(d[1] * (s / 4f));

        setPx(b, px, py + 1, dark);

        setPx(b, px, py, s >= 3 ? hi : mid);

      }

    }

    setPx(b, cx, cy, dark);

    return b;

  }

  private void drawTrunkAndRoots(Bitmap b, float cx, int baseY, int topY, float halfW) {

    for (int y = topY; y <= baseY; y++) {

      float t = (float) (y - topY) / Math.max(1f, baseY - topY);

      float wAtY = halfW * (0.72f + 0.35f * t);

      if (y >= baseY - 3) wAtY += (y - (baseY - 4)) * 0.75f;

      int x0 = (int) Math.floor(cx - wAtY), x1 = (int) Math.ceil(cx + wAtY);

      for (int x = x0; x <= x1; x++) {

        int ph = Math.abs((x * 19349663) ^ (y * 73856093));

        int col;

        if (x == x0 || x == x1 || y == baseY) col = 0xff2b170b;

        else if (y < topY + 5) col = (x < cx) ? 0xff422614 : 0xff2b170b;

        else if (x < cx - 0.5f) col = (ph % 4 == 0) ? 0xff9e6b46 : 0xff805233;

        else if (x < cx + 1.0f) col = (ph % 5 == 0) ? 0xff472916 : 0xff613b22;

        else col = 0xff452715;

        setPx(b, x, y, col);

      }

    }

    setPx(b, (int) (cx - halfW - 2), baseY, 0xff2b170b);

    setPx(b, (int) (cx - halfW - 1), baseY - 1, 0xff613b22);

    setPx(b, (int) (cx + halfW + 2), baseY, 0xff2b170b);

    setPx(b, (int) (cx + halfW + 1), baseY - 1, 0xff452715);

  }

  private void drawLeafBlob(Bitmap b, float cx, float cy, float rx, float ry, int[] pal, boolean blossoms, long seed) {

    int y0 = (int) Math.floor(cy - ry - 2), y1 = (int) Math.ceil(cy + ry + 2);

    int x0 = (int) Math.floor(cx - rx - 2), x1 = (int) Math.ceil(cx + rx + 2);

    for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {

      float nx = (x - cx) / rx, ny = (y - cy) / ry;

      double ang = Math.atan2(ny, nx);

      float wobble = 0.88f + 0.13f * (float) Math.sin(ang * 5.0 + seed * 0.7) + 0.07f * (float) Math.cos(ang * 8.0 - seed * 0.4);

      float dist = (float) Math.hypot(nx, ny) / wobble;

      if (dist > 1.0f) continue;

      int ph = Math.abs((x * 374761393) ^ (y * 668265263) ^ (int) seed);

      float tuft = (float) (Math.sin(x * 0.85 + y * 0.45 + seed) * Math.cos(y * 0.9 - x * 0.35));

      float light = (-0.65f * nx - 0.75f * ny) * 0.65f + tuft * 0.28f + ((ph % 5) - 2) * 0.05f;

      int col;

      if (dist > 0.87f) {

        col = (light > 0.30f) ? pal[1] : pal[0];

      } else if (light < -0.22f) col = pal[0];

      else if (light < 0.04f) col = pal[1];

      else if (light < 0.28f) col = pal[2];

      else if (light < 0.50f) col = pal[3];

      else col = pal[4];

      setPx(b, x, y, col);

      if (blossoms && dist < 0.80f && light > 0.08f && (ph % 29) == 0) {

        setPx(b, x, y, 0xfff5f8ea);

        setPx(b, x + 1, y, 0xffd9ecc4);

      }

    }

  }

  private static void setPx(Bitmap b, int x, int y, int c) {

    if (x >= 0 && y >= 0 && x < b.getWidth() && y < b.getHeight()) b.setPixel(x, y, c);

  }

  private static int[] p(int... c) { return c; }

  private static void bladeTuft(Bitmap b, int x, int y) {

    setPx(b, x, y + 1, 0xff2b5411); setPx(b, x + 2, y + 1, 0xff2b5411);

    setPx(b, x, y, 0xff549c26); setPx(b, x + 1, y, 0xff6cb836); setPx(b, x + 2, y, 0xff4c9122);

    setPx(b, x + 1, y - 1, 0xff78c43e);

  }

  private static void cloverPatch(Bitmap b, int x, int y) {

    setPx(b, x, y, 0xff2e5c13); setPx(b, x - 1, y, 0xff4f9624); setPx(b, x + 1, y, 0xff4f9624); setPx(b, x, y - 1, 0xff62ab2e);

  }

  private static void tinyDaisy(Bitmap b, int x, int y, int petal) {
    setPx(b, x, y - 1, petal); setPx(b, x, y + 1, petal); setPx(b, x - 1, y, petal); setPx(b, x + 1, y, petal); setPx(b, x, y, 0xffe8b835);
  }
  private static Bitmap flip(Bitmap src) { Matrix m = new Matrix(); m.preScale(-1f, 1f); return Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, false); }
  private static Bitmap s(String packed, String keys, int[] colors) {
    String[] rows = packed.split("/"); int h = rows.length, w = 0;
    for (String r : rows) if (r.length() > w) w = r.length();
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    for (int y = 0; y < h; y++) {
      String row = rows[y];
      for (int x = 0; x < row.length(); x++) {
        char ch = row.charAt(x);
        if (ch != '.') {
          int idx = keys.indexOf(ch);
          if (idx >= 0 && idx < colors.length) b.setPixel(x, y, colors[idx]);
        }
      }
    }
    return b;
  }
}
