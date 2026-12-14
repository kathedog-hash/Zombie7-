```java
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

    private static final float VIRTUAL_HEIGHT = 270f;
    private static final float SWING_DURATION = 0.22f;
    private static final float GRID_SIZE = 16f;
    private static final int STATE_MENU = 0;
    private static final int STATE_PLAYING = 1;

    private static final int STRUCT_WOOD_WALL = 0;
    private static final int STRUCT_STONE_WALL = 1;
    private static final int STRUCT_GATE = 2;
    private static final int STRUCT_CAMPFIRE = 3;

    private static final int[] STRUCT_COST_WOOD = {2, 0, 3, 4};
    private static final int[] STRUCT_COST_STONE = {0, 2, 1, 2};
    private static final String[] STRUCT_NAMES = {"Wood Wall", "Stone Wall", "Player Gate", "Campfire"};

    private static final String[] TRACK_NAMES = {
            "1. Moss & Mist",
            "2. Pine Hollow",
            "3. Ember Watch",
            "4. Pale Moon",
            "5. Quiet Rain",
            "6. Dawn Clearing"
    };

    private final SharedPreferences prefs;
    private final Paint spritePaint = new Paint();
    private final Paint flashPaint = new Paint();
    private final Paint hurtSpritePaint = new Paint();
    private final Paint uiPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random(7);

    // Pixel art bitmaps
    private final Bitmap[] grassTiles = new Bitmap[6];
    private Bitmap pineTreeBmp, oakTreeBmp, stumpBmp, logBmp, rockBmp;
    private Bitmap pondFullBmp, pondDryBmp, berryBushRipeBmp, berryBushBareBmp, foodDropBmp;
    private Bitmap woodWallBmp, stoneWallBmp, gateClosedBmp, gateOpenBmp;
    private Bitmap[] campfireBmps = new Bitmap[2];
    private Bitmap[] playerRight = new Bitmap[2];
    private Bitmap[] playerLeft = new Bitmap[2];
    private Bitmap[][] zombieRight = new Bitmap[3][2];
    private Bitmap[][] zombieLeft = new Bitmap[3][2];
    private Bitmap iconHeart, iconHunger, iconThirst, iconGear;

    // Game state & camera
    private volatile int gameState = STATE_MENU;
    private float menuPanTime = 0f;
    private float px = 0f, py = 0f;
    private float cameraX = 0f, cameraY = 0f;
    private boolean facingRight = true;
    private float aimX = 1f, aimY = 0f;
    private float walkCycle = 0f;
    private float swingTimer = 0f;
    private float swingBaseAngle = 0f;
    private float playerHurtFlash = 0f;
    private float drinkCooldown = 0f;
    private float campfireHealTimer = 0f;
    private float shakeTimer = 0f;
    private float shakeIntensity = 0f;
    private float dayTime = 0.15f;

    // Smart controls hint
    private boolean hasMoved = false;
    private boolean hasAttacked = false;
    private float hintFadeTimer = 1.0f;
    private boolean hintDismissed = false;

    // Mode & modals
    private boolean settingsOpen = false;
    private boolean craftOpen = false;
    private boolean buildMode = false;
    private int selectedStructure = STRUCT_WOOD_WALL;
    private int draggingSlider = 0;

    // Touch regions
    private final RectF playBtnRect = new RectF();
    private final RectF restartBtnRect = new RectF();
    private final RectF settingsBtnRect = new RectF();
    private final RectF buildBtnRect = new RectF();
    private final RectF craftBtnRect = new RectF();
    private final RectF minimapRect = new RectF();
    private final Path minimapClip = new Path();
    private final RectF hintRect = new RectF();
    private final RectF[] buildSlotRects = {new RectF(), new RectF(), new RectF(), new RectF()};
    private final RectF modalRect = new RectF();
    private final RectF modalCloseRect = new RectF();
    private final RectF musicSliderRect = new RectF();
    private final RectF sfxSliderRect = new RectF();
    private final RectF muteToggleRect = new RectF();
    private final RectF trackPrevRect = new RectF();
    private final RectF trackNextRect = new RectF();
    private final RectF autoCycleRect = new RectF();
    private final RectF[] craftItemRects = {new RectF(), new RectF(), new RectF(), new RectF()};

    // Controls (multi-touch safe)
    private int movePointerId = -1;
    private float joyX = 0f, joyY = 0f;
    private boolean moving = false;

    // Survival stats & upgrades
    private volatile int health = 100;
    private int hunger = 100, thirst = 100;
    private int wood = 0, stone = 0, kills = 0, bestKills = 0;
    private boolean newBestThisRun = false;
    private int batDamage = 1;
    private int batLevel = 1;
    private int reachLevel = 1;
    private float hungerDrainTimer = 0f;
    private float thirstDrainTimer = 0f;
    private float starveDrainTimer = 0f;
    private float survivalSeconds = 0f;
    private float spawnTimer = 0f;
    private float resourceRespawnTimer = 0f;
    private long lastFrameNs = 0L;

    // Audio synthesizer controls
    private volatile boolean musicMuted = false;
    private volatile float musicVolume = 0.70f;
    private volatile float sfxVolume = 0.80f;
    private volatile int currentTrack = 0;
    private volatile boolean autoCycle = true;
    private volatile boolean viewVisible = true;
    private volatile boolean audioRunning = false;
    private volatile int sfxFlags = 0;
    private Thread audioThread;

    // World entities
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

    // Reusable BFS grid buffers for anti-interior zombie spawning
    private static final int BFS_RADIUS = 20;
    private static final int BFS_SPAN = BFS_RADIUS * 2 + 1;
    private final boolean[] bfsVisited = new boolean[BFS_SPAN * BFS_SPAN];
    private final int[] bfsQx = new int[BFS_SPAN * BFS_SPAN];
    private final int[] bfsQy = new int[BFS_SPAN * BFS_SPAN];

    private static class Zombie {
        float x, y;
        float vx = 0f, vy = 0f;
        int variant;
        int hp;
        float speed;
        int damage;
        boolean alive = true;
        boolean facingRight = true;
        float attackCooldown = 0f;
        float hitFlash = 0f;
        float animOffset;

        Zombie(float x, float y, int variant, float animOffset) {
            this.x = x;
            this.y = y;
            this.variant = variant;
            this.animOffset = animOffset;
            if (variant == 1) {
                this.hp = 1;
                this.speed = 41f;
                this.damage = 6;
            } else if (variant == 2) {
                this.hp = 4;
                this.speed = 19f;
                this.damage = 13;
            } else {
                this.hp = 2;
                this.speed = 27f;
                this.damage = 8;
            }
        }
    }

    private static class Resource {
        float x, y;
        int type;

        Resource(float x, float y, int type) {
            this.x = x;
            this.y = y;
            this.type = type;
        }
    }

    private static class Pond {
        float x, y;
        int sipsLeft = 3;
        float refillTimer = 0f;

        Pond(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    private static class BerryBush {
        float x, y;
        boolean ripe = true;
        float regrowTimer = 0f;

        BerryBush(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    private static class FoodDrop {
        float x, y;
        float life = 45f;

        FoodDrop(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    private static class Structure {
        int gx, gy;
        int type;

        Structure(int gx, int gy, int type) {
            this.gx = gx;
            this.gy = gy;
            this.type = type;
        }
    }

    private static class FloatingText {
        float x, y;
        String text;
        int color;
        float timer = 0.95f;

        FloatingText(float x, float y, String text, int color) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.color = color;
        }
    }

    private static class DrawItem {
        float sortY;
        float drawX, drawY, drawW, drawH;
        float shadowX, shadowY, shadowRx, shadowRy;
        boolean drawShadow = true;
        Bitmap bmp;
        boolean isPlayer;
        boolean flashWhite;
        boolean flashRed;
    }

    private final Comparator<DrawItem> ySorter = new Comparator<DrawItem>() {
        @Override
        public int compare(DrawItem a, DrawItem b) {
            return Float.compare(a.sortY, b.sortY);
        }
    };

    public GameView(Context c) {
        super(c);
        setFocusable(true);
        prefs = c.getSharedPreferences("survivalcraft_prefs", Context.MODE_PRIVATE);
        bestKills = prefs.getInt("best_kills", 0);

        spritePaint.setFilterBitmap(false);
        spritePaint.setDither(false);
        spritePaint.setAntiAlias(false);

        flashPaint.setFilterBitmap(false);
        flashPaint.setColorFilter(new PorterDuffColorFilter(0xffffffff, PorterDuff.Mode.SRC_ATOP));

        hurtSpritePaint.setFilterBitmap(false);
        hurtSpritePaint.setColorFilter(new PorterDuffColorFilter(0xffff3b3b, PorterDuff.Mode.SRC_ATOP));

        shadowPaint.setColor(0x45000000);
        uiPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));

        buildSprites();
        resetWorld();
    }

    private void resetWorld() {
        px = 0f;
        py = 0f;
        health = 100;
        hunger = 100;
        thirst = 100;
        wood = 0;
        stone = 0;
        kills = 0;
        newBestThisRun = false;
        batDamage = 1;
        batLevel = 1;
        reachLevel = 1;
        facingRight = true;
        aimX = 1f;
        aimY = 0f;
        moving = false;
        movePointerId = -1;
        joyX = joyY = 0f;
        swingTimer = 0f;
        playerHurtFlash = 0f;
        drinkCooldown = 0f;
        campfireHealTimer = 0f;
        shakeTimer = 0f;
        dayTime = 0.15f;
        hungerDrainTimer = 0f;
        thirstDrainTimer = 0f;
        starveDrainTimer = 0f;
        survivalSeconds = 0f;
        spawnTimer = 0f;
        resourceRespawnTimer = 0f;
        buildMode = false;
        settingsOpen = false;
        craftOpen = false;
        hasMoved = false;
        hasAttacked = false;
        hintFadeTimer = 1.0f;
        hintDismissed = false;

        zombies.clear();
        resources.clear();
        ponds.clear();
        berryBushes.clear();
        foodDrops.clear();
        floatingTexts.clear();
        choppedTrees.clear();
        structures.clear();

        for (int i = 0; i < 24; i++) {
            float rx = random.nextInt(440) - 220;
            float ry = random.nextInt(280) - 140;
            if (Math.hypot(rx, ry) < 28) rx += 40;
            resources.add(new Resource(rx, ry, i % 2));
        }

        spawnPondAtAngle(85f, 115f);
        for (int i = 0; i < 5; i++) {
            spawnPondAtAngle(135f, 290f);
        }

        spawnBushAtAngle(65f, 115f);
        spawnBushAtAngle(90f, 145f);
        for (int i = 0; i < 6; i++) {
            spawnBushAtAngle(140f, 290f);
        }

        for (int i = 0; i < 6; i++) {
            spawnZombieNearPlayer(78f, 175f);
        }
    }

    private void spawnPondAtAngle(float minDist, float maxDist) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        float dist = minDist + random.nextFloat() * (maxDist - minDist);
        ponds.add(new Pond(px + (float) Math.cos(angle) * dist,
                py + (float) Math.sin(angle) * dist));
    }

    private void spawnBushAtAngle(float minDist, float maxDist) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        float dist = minDist + random.nextFloat() * (maxDist - minDist);
        berryBushes.add(new BerryBush(px + (float) Math.cos(angle) * dist,
                py + (float) Math.sin(angle) * dist));
    }

    private void spawnZombieNearPlayer(float minDist, float maxDist) {
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            float dist = minDist + random.nextFloat() * (maxDist - minDist);
            float zx = px + (float) (Math.cos(angle) * dist);
            float zy = py + (float) (Math.sin(angle) * dist);

            int gx = (int) Math.floor(zx / GRID_SIZE);
            int gy = (int) Math.floor(zy / GRID_SIZE);
            if (structures.containsKey(gridKey(gx, gy))) continue;
            if (isInsidePlayerEnclosure(gx, gy)) continue;

            float roll = random.nextFloat();
            int variant = 0;
            if (kills >= 5 && roll < 0.22f) variant = 1;
            else if (kills >= 10 && roll > 0.84f) variant = 2;
            zombies.add(new Zombie(zx, zy, variant, random.nextFloat() * 10f));
            return;
        }
    }

    private boolean isInsidePlayerEnclosure(int startGx, int startGy) {
        if (structures.isEmpty()) return false;
        int minX = startGx - BFS_RADIUS;
        int minY = startGy - BFS_RADIUS;
        for (int i = 0; i < bfsVisited.length; i++) bfsVisited[i] = false;

        int head = 0, tail = 0;
        bfsVisited[BFS_RADIUS * BFS_SPAN + BFS_RADIUS] = true;
        bfsQx[tail] = startGx;
        bfsQy[tail] = startGy;
        tail++;

        while (head < tail) {
            int cx = bfsQx[head];
            int cy = bfsQy[head];
            head++;

            if (cx <= minX || cx >= minX + BFS_SPAN - 1 || cy <= minY || cy >= minY + BFS_SPAN - 1) {
                return false;
            }

            for (int d = 0; d < 4; d++) {
                int nx = cx + (d == 0 ? 1 : (d == 1 ? -1 : 0));
                int ny = cy + (d == 2 ? 1 : (d == 3 ? -1 : 0));
                int lx = nx - minX;
                int ly = ny - minY;
                int idx = ly * BFS_SPAN + lx;
                if (bfsVisited[idx]) continue;

                Structure st = structures.get(gridKey(nx, ny));
                if (st != null && isSolidToZombies(st.type)) continue;

                bfsVisited[idx] = true;
                bfsQx[tail] = nx;
                bfsQy[tail] = ny;
                tail++;
            }
        }
        return true;
    }

    private static boolean isSolidToZombies(int structType) {
        return structType == STRUCT_WOOD_WALL || structType == STRUCT_STONE_WALL || structType == STRUCT_GATE;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        viewVisible = (getVisibility() == VISIBLE);
        startAudioThread();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopAudioThread();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        viewVisible = (visibility == VISIBLE);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        long nowNs = System.nanoTime();
        float dt = (lastFrameNs == 0L) ? 0.016f : (nowNs - lastFrameNs) / 1_000_000_000f;
        lastFrameNs = nowNs;
        if (dt > 0.05f) dt = 0.05f;

        float worldScale = h / VIRTUAL_HEIGHT;
        float viewW = w / worldScale;
        float viewH = VIRTUAL_HEIGHT;

        if (gameState == STATE_MENU) {
            menuPanTime += dt;
            float camFocusX = (float) Math.sin(menuPanTime * 0.25) * 90f;
            float camFocusY = (float) Math.cos(menuPanTime * 0.18) * 55f;
            cameraX = camFocusX - viewW / 2f;
            cameraY = camFocusY - viewH / 2f;

            c.drawColor(0xff678d44);
            c.save();
            c.scale(worldScale, worldScale);
            drawGround(c, viewW, viewH);
            drawMenuScenery(c, viewW, viewH);
            c.restore();

            drawStartScreen(c, w, h);
            if (settingsOpen) drawSettingsModal(c, w, h);
        } else {
            if (!settingsOpen && !craftOpen) {
                updateGame(dt);
            }

            float shakeX = 0f, shakeY = 0f;
            if (shakeTimer > 0f) {
                shakeX = (random.nextFloat() * 2f - 1f) * shakeIntensity;
                shakeY = (random.nextFloat() * 2f - 1f) * shakeIntensity;
            }
            cameraX = px - viewW / 2f + shakeX;
            cameraY = py - viewH / 2f + shakeY;

            c.drawColor(0xff678d44);
            c.save();
            c.scale(worldScale, worldScale);
            drawGround(c, viewW, viewH);
            prepareAndDrawEntities(c, viewW, viewH);
            if (buildMode && health > 0) {
                drawBuildPreview(c);
            }
            drawFloatingTexts(c);
            c.restore();

            drawDayNightOverlay(c, w, h, worldScale);

            if (playerHurtFlash > 0f) {
                int alpha = (int) (Math.min(1f, playerHurtFlash / 0.25f) * 85f);
                c.drawColor((alpha << 24) | 0xff2222);
            }

            drawHud(c, w, h);
            drawMinimap(c, w, h);
            drawBottomRightButtons(c, w, h);
            if (buildMode && health > 0) {
                drawBuildToolbar(c, w, h);
            }

            if (health <= 0) {
                drawGameOverOverlay(c, w, h);
            } else if (settingsOpen) {
                drawSettingsModal(c, w, h);
            } else if (craftOpen) {
                drawCraftModal(c, w, h);
            }
        }

        postInvalidateOnAnimation();
    }

    private void drawDayNightOverlay(Canvas c, int w, int h, float worldScale) {
        int tintColor = 0;
        if (dayTime >= 0.55f && dayTime < 0.68f) {
            float t = (dayTime - 0.55f) / 0.13f;
            int a = (int) (t * 42f);
            tintColor = (a << 24) | 0xc86428;
        } else if (dayTime >= 0.68f && dayTime < 0.88f) {
            float mid = (float) Math.sin(((dayTime - 0.68f) / 0.20f) * Math.PI);
            int a = (int) (35f + mid * 48f);
            tintColor = (a << 24) | 0x0b1738;
        } else if (dayTime >= 0.88f) {
            float t = 1f - (dayTime - 0.88f) / 0.12f;
            int a = (int) (t * 35f);
            tintColor = (a << 24) | 0x1a284a;
        }
        if (tintColor != 0) {
            c.drawColor(tintColor);
        }

        if (dayTime >= 0.55f) {
            for (Structure st : structures.values()) {
                if (st.type != STRUCT_CAMPFIRE) continue;
                float cx = ((st.gx + 0.5f) * GRID_SIZE - c
