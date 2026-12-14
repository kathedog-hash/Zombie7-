package com.survivalcraft.game;

import android.content.Context;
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
    private static final int STATE_MENU = 0;
    private static final int STATE_PLAYING = 1;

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
    private Bitmap[] playerRight = new Bitmap[2];
    private Bitmap[] playerLeft = new Bitmap[2];
    private Bitmap[] zombieRight = new Bitmap[2];
    private Bitmap[] zombieLeft = new Bitmap[2];
    private Bitmap iconHeart, iconHunger, iconThirst;

    // Game state & camera
    private volatile int gameState = STATE_MENU;
    private float menuPanTime = 0f;
    private float px = 0f, py = 0f;
    private float cameraX = 0f, cameraY = 0f;
    private boolean facingRight = true;
    private float walkCycle = 0f;
    private float swingTimer = 0f;
    private float swingBaseAngle = 0f;
    private float playerHurtFlash = 0f;
    private float drinkCooldown = 0f;

    // Touch regions
    private final RectF playBtnRect = new RectF();
    private final RectF restartBtnRect = new RectF();
    private final RectF muteBtnRect = new RectF();
    private final RectF minimapRect = new RectF();
    private final Path minimapClip = new Path();

    // Controls (multi-touch safe)
    private int movePointerId = -1;
    private float joyX = 0f, joyY = 0f;
    private boolean moving = false;

    // Survival stats & timers
    private volatile int health = 100;
    private int hunger = 100, thirst = 100;
    private int wood = 0, stone = 0, kills = 0;
    private float hungerDrainTimer = 0f;
    private float thirstDrainTimer = 0f;
    private float starveDrainTimer = 0f;
    private float survivalSeconds = 0f;
    private float spawnTimer = 0f;
    private float resourceRespawnTimer = 0f;
    private long lastFrameNs = 0L;

    // Audio synthesizer & SFX triggers
    private volatile boolean musicEnabled = true;
    private volatile boolean viewVisible = true;
    private volatile boolean audioRunning = false;
    private volatile int sfxFlags = 0; // bit 1=swing, 2=hit, 4=hurt, 8=pickup
    private Thread audioThread;

    private final ArrayList<Zombie> zombies = new ArrayList<>();
    private final ArrayList<Resource> resources = new ArrayList<>();
    private final ArrayList<Pond> ponds = new ArrayList<>();
    private final ArrayList<BerryBush> berryBushes = new ArrayList<>();
    private final ArrayList<FoodDrop> foodDrops = new ArrayList<>();
    private final ArrayList<FloatingText> floatingTexts = new ArrayList<>();
    private final HashMap<Long, Float> choppedTrees = new HashMap<>();
    private final ArrayList<DrawItem> drawList = new ArrayList<>();
    private final Rect srcRect = new Rect();
    private final RectF dstRect = new RectF();

    private static class Zombie {
        float x, y;
        float vx = 0f, vy = 0f;
        int hp = 2;
        boolean alive = true;
        boolean facingRight = true;
        float attackCooldown = 0f;
        float hitFlash = 0f;
        float animOffset;

        Zombie(float x, float y, float animOffset) {
            this.x = x;
            this.y = y;
            this.animOffset = animOffset;
        }
    }

    private static class Resource {
        float x, y;
        int type; // 0 = wood log, 1 = stone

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
        moving = false;
        movePointerId = -1;
        joyX = joyY = 0f;
        swingTimer = 0f;
        playerHurtFlash = 0f;
        drinkCooldown = 0f;
        hungerDrainTimer = 0f;
        thirstDrainTimer = 0f;
        starveDrainTimer = 0f;
        survivalSeconds = 0f;
        spawnTimer = 0f;
        resourceRespawnTimer = 0f;

        zombies.clear();
        resources.clear();
        ponds.clear();
        berryBushes.clear();
        foodDrops.clear();
        floatingTexts.clear();
        choppedTrees.clear();

        for (int i = 0; i < 24; i++) {
            float rx = random.nextInt(440) - 220;
            float ry = random.nextInt(280) - 140;
            if (Math.hypot(rx, ry) < 28) rx += 40;
            resources.add(new Resource(rx, ry, i % 2));
        }

        // Spawn water ponds (1 nearby so players find water early)
        spawnPondAtAngle(85f, 115f);
        for (int i = 0; i < 5; i++) {
            spawnPondAtAngle(135f, 290f);
        }

        // Spawn berry bushes (2 nearby, more scattered around)
        spawnBushAtAngle(65f, 115f);
        spawnBushAtAngle(90f, 145f);
        for (int i = 0; i < 6; i++) {
            spawnBushAtAngle(140f, 290f);
        }

        for (int i = 0; i < 6; i++) {
            spawnZombieNearPlayer(75f, 175f);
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
        double angle = random.nextDouble() * Math.PI * 2.0;
        float dist = minDist + random.nextFloat() * (maxDist - minDist);
        float zx = px + (float) (Math.cos(angle) * dist);
        float zy = py + (float) (Math.sin(angle) * dist);
        zombies.add(new Zombie(zx, zy, random.nextFloat() * 10f));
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
        } else {
            updateGame(dt);
            cameraX = px - viewW / 2f;
            cameraY = py - viewH / 2f;

            c.drawColor(0xff678d44);
            c.save();
            c.scale(worldScale, worldScale);
            drawGround(c, viewW, viewH);
            prepareAndDrawEntities(c, viewW, viewH);
            drawFloatingTexts(c);
            c.restore();

            if (playerHurtFlash > 0f) {
                int alpha = (int) (Math.min(1f, playerHurtFlash / 0.25f) * 85f);
                c.drawColor((alpha << 24) | 0xff2222);
            }

            drawHud(c, w, h);
            drawMinimap(c, w, h);

            if (health <= 0) {
                drawGameOverOverlay(c, w, h);
            }
        }

        postInvalidateOnAnimation();
    }

    private void drawMenuScenery(Canvas c, float viewW, float viewH) {
        drawList.clear();
        collectVisibleTrees(viewW, viewH);
        Collections.sort(drawList, ySorter);
        for (DrawItem item : drawList) {
            if (!item.drawShadow) continue;
            dstRect.set(item.shadowX - item.shadowRx, item.shadowY - item.shadowRy,
                    item.shadowX + item.shadowRx, item.shadowY + item.shadowRy);
            c.drawOval(dstRect, shadowPaint);
        }
        for (DrawItem item : drawList) {
            srcRect.set(0, 0, item.bmp.getWidth(), item.bmp.getHeight());
            dstRect.set(item.drawX, item.drawY, item.drawX + item.drawW, item.drawY + item.drawH);
            c.drawBitmap(item.bmp, srcRect, dstRect, spritePaint);
        }
    }

    private void drawStartScreen(Canvas c, int w, int h) {
        float dp = getResources().getDisplayMetrics().density;

        uiPaint.setColor(0x7a0c120d);
        c.drawRect(0, 0, w, h, uiPaint);

        drawMuteButton(c, dp, w - 96f * dp, 12f * dp, 84f * dp, 30f * dp);

        float cardW = Math.min(w - 40f * dp, 440f * dp);
        float cardH = Math.min(h - 36f * dp, 260f * dp);
        float cardL = (w - cardW) / 2f;
        float cardT = (h - cardH) / 2f;
        RectF card = new RectF(cardL, cardT, cardL + cardW, cardT + cardH);

        uiPaint.setColor(0xff141820);
        c.drawRoundRect(new RectF(card.left - 3f * dp, card.top - 3f * dp,
                card.right + 3f * dp, card.bottom + 3f * dp), 10f * dp, 10f * dp, uiPaint);
        uiPaint.setColor(0xe8242b36);
        c.drawRoundRect(card, 9f * dp, 9f * dp, uiPaint);
        uiPaint.setStyle(Paint.Style.STROKE);
        uiPaint.setStrokeWidth(2f * dp);
        uiPaint.setColor(0xff4c586e);
        c.drawRoundRect(card, 9f * dp, 9f * dp, uiPaint);
        uiPaint.setStyle(Paint.Style.FILL);

        uiPaint.setTextAlign(Paint.Align.CENTER);
        uiPaint.setTextSize(28f * dp);
        drawShadowTextColored(c, "SURVIVALCRAFT", w / 2f, cardT + 44f * dp, dp, 0xff8ce06c);

        uiPaint.setTextSize(12.5f * dp);
        drawShadowTextColored(c, "ZOMBIE OUTBREAK EDITION", w / 2f, cardT + 65f * dp, dp, 0xffe8c266);

        float spriteScale = 3.0f * dp;
        float sprY = cardT + 78f * dp;
        Bitmap pBmp = playerRight[0];
        srcRect.set(0, 0, pBmp.getWidth(), pBmp.getHeight());
        dstRect.set(w / 2f - 48f * dp, sprY, w / 2f - 48f * dp + pBmp.getWidth() * spriteScale,
                sprY + pBmp.getHeight() * spriteScale);
        c.drawBitmap(pBmp, srcRect, dstRect, spritePaint);

        Bitmap zBmp = zombieLeft[0];
        srcRect.set(0, 0, zBmp.getWidth(), zBmp.getHeight());
        dstRect.set(w / 2f + 8f * dp, sprY, w / 2f + 8f * dp + zBmp.getWidth() * spriteScale,
                sprY + zBmp.getHeight() * spriteScale);
        c.drawBitmap(zBmp, srcRect, dstRect, spritePaint);

        uiPaint.setTextSize(10.5f * dp);
        drawShadowTextColored(c, "Hold left: Move  •  Tap right: Attack / Chop  •  Visit ponds & berries!",
                w / 2f, cardT + 150f * dp, dp, 0xffd5dde8);

        float btnW = 180f * dp;
        float btnH = 44f * dp;
        playBtnRect.set(w / 2f - btnW / 2f, cardT + cardH - btnH - 20f * dp,
                w / 2f + btnW / 2f, cardT + cardH - 20f * dp);

        uiPaint.setColor(0xff142611);
        c.drawRoundRect(new RectF(playBtnRect.left - 2f * dp, playBtnRect.top - 2f * dp,
                playBtnRect.right + 2f * dp, playBtnRect.bottom + 2f * dp), 8f * dp, 8f * dp, uiPaint);
        uiPaint.setColor(0xff42943b);
        c.drawRoundRect(playBtnRect, 7f * dp, 7f * dp, uiPaint);
        uiPaint.setColor(0xff67c45a);
        c.drawRoundRect(new RectF(playBtnRect.left + 3f * dp, playBtnRect.top + 3f * dp,
                playBtnRect.right - 3f * dp, playBtnRect.top + 11f * dp), 4f * dp, 4f * dp, uiPaint);

        uiPaint.setTextSize(18f * dp);
        drawShadowText(c, "PLAY", w / 2f, playBtnRect.centerY() + 6.5f * dp, dp);

        uiPaint.setTextAlign(Paint.Align.LEFT);
    }

    private void drawGameOverOverlay(Canvas c, int w, int h) {
        float dp = getResources().getDisplayMetrics().density;

        uiPaint.setColor(0x9a0b0d12);
        c.drawRect(0, 0, w, h, uiPaint);

        float cardW = Math.min(w - 48f * dp, 340f * dp);
        float cardH = Math.min(h - 36f * dp, 215f * dp);
        float cardL = (w - cardW) / 2f;
        float cardT = (h - cardH) / 2f;
        RectF card = new RectF(cardL, cardT, cardL + cardW, cardT + cardH);

        uiPaint.setColor(0xff141820);
        c.drawRoundRect(new RectF(card.left - 3f * dp, card.top - 3f * dp,
                card.right + 3f * dp, card.bottom + 3f * dp), 10f * dp, 10f * dp, uiPaint);
        uiPaint.setColor(0xf0242a35);
        c.drawRoundRect(card, 9f * dp, 9f * dp, uiPaint);
        uiPaint.setStyle(Paint.Style.STROKE);
        uiPaint.setStrokeWidth(2f * dp);
        uiPaint.setColor(0xff5e4348);
        c.drawRoundRect(card, 9f * dp, 9f * dp, uiPaint);
        uiPaint.setStyle(Paint.Style.FILL);

        uiPaint.setTextAlign(Paint.Align.CENTER);
        uiPaint.setTextSize(26f * dp);
        drawShadowTextColored(c, "GAME OVER", w / 2f, cardT + 40f * dp, dp, 0xfff05b5b);

        int totalSec = (int) survivalSeconds;
        String timeStr = String.format(Locale.US, "%d:%02d", totalSec / 60, totalSec % 60);

        uiPaint.setTextSize(14f * dp);
        drawShadowTextColored(c, "Kills: " + kills + "    •    Survived: " + timeStr,
                w / 2f, cardT + 74f * dp, dp, 0xffffffff);

        uiPaint.setTextSize(12.5f * dp);
        drawShadowTextColored(c, "Wood: " + wood + "    •    Stone: " + stone,
                w / 2f, cardT + 98f * dp, dp, 0xffd2dae6);

        float btnW = 185f * dp;
        float btnH = 44f * dp;
        restartBtnRect.set(w / 2f - btnW / 2f, cardT + cardH - btnH - 22f * dp,
                w / 2f + btnW / 2f, cardT + cardH - 22f * dp);

        uiPaint.setColor(0xff142611);
        c.drawRoundRect(new RectF(restartBtnRect.left - 2f * dp, restartBtnRect.top - 2f * dp,
                restartBtnRect.right + 2f * dp, restartBtnRect.bottom + 2f * dp), 8f * dp, 8f * dp, uiPaint);
        uiPaint.setColor(0xff42943b);
        c.drawRoundRect(restartBtnRect, 7f * dp, 7f * dp, uiPaint);
        uiPaint.setColor(0xff67c45a);
        c.drawRoundRect(new RectF(restartBtnRect.left + 3f * dp, restartBtnRect.top + 3f * dp,
                restartBtnRect.right - 3f * dp, restartBtnRect.top + 11f * dp), 4f * dp, 4f * dp, uiPaint);

        uiPaint.setTextSize(16.5f * dp);
        drawShadowText(c, "RESTART", w / 2f, restartBtnRect.centerY() + 6f * dp, dp);
        uiPaint.setTextAlign(Paint.Align.LEFT);
    }

    private void drawMuteButton(Canvas c, float dp, float x, float y, float w, float h) {
        muteBtnRect.set(x, y, x + w, y + h);
        uiPaint.setColor(0xff141820);
        c.drawRoundRect(new RectF(x - 1.5f * dp, y - 1.5f * dp, x + w + 1.5f * dp, y + h + 1.5f * dp),
                5f * dp, 5f * dp, uiPaint);
        uiPaint.setColor(musicEnabled ? 0xe629303d : 0xe63b2528);
        c.drawRoundRect(muteBtnRect, 4.5f * dp, 4.5f * dp, uiPaint);
        uiPaint.setStyle(Paint.Style.STROKE);
        uiPaint.setStrokeWidth(1.2f * dp);
        uiPaint.setColor(0xff4e596e);
        c.drawRoundRect(muteBtnRect, 4.5f * dp, 4.5f * dp, uiPaint);
        uiPaint.setStyle(Paint.Style.FILL);

        uiPaint.setTextAlign(Paint.Align.CENTER);
        uiPaint.setTextSize(10.5f * dp);
        drawShadowText(c, musicEnabled ? "♪ MUSIC ON" : "♪ MUTED", muteBtnRect.centerX(),
                muteBtnRect.centerY() + 3.8f * dp, dp);
        uiPaint.setTextAlign(Paint.Align.LEFT);
    }

    private void updateGame(float dt) {
        if (playerHurtFlash > 0f) playerHurtFlash = Math.max(0f, playerHurtFlash - dt);
        if (drinkCooldown > 0f) drinkCooldown = Math.max(0f, drinkCooldown - dt);

        // Update floating text popups even briefly after death
        for (int i = floatingTexts.size() - 1; i >= 0; i--) {
            FloatingText ft = floatingTexts.get(i);
            ft.y -= 14f * dt;
            ft.timer -= dt;
            if (ft.timer <= 0f) floatingTexts.remove(i);
        }

        if (health <= 0) return;

        survivalSeconds += dt;

        // Player movement
        if (moving) {
            px += joyX * 58f * dt;
            py += joyY * 58f * dt;
            if (Math.abs(joyX) > 0.08f) facingRight = joyX >= 0;
            walkCycle += dt * 9f;
            resolveTreeCollisions();
        } else {
            walkCycle = 0f;
        }

        if (swingTimer > 0f) {
            swingTimer = Math.max(0f, swingTimer - dt);
        }

        // Regrow chopped trees
        Iterator<Map.Entry<Long, Float>> treeIt = choppedTrees.entrySet().iterator();
        while (treeIt.hasNext()) {
            Map.Entry<Long, Float> entry = treeIt.next();
            float left = entry.getValue() - dt;
            if (left <= 0f) treeIt.remove();
            else entry.setValue(left);
        }

        // Collect ground wood & stone
        for (int i = resources.size() - 1; i >= 0; i--) {
            Resource r = resources.get(i);
            if (Math.hypot(r.x - px, r.y - py) < 13f) {
                if (r.type == 0) {
                    wood++;
                    floatingTexts.add(new FloatingText(r.x, r.y - 8f, "+1 Wood", 0xffe6ba7a));
                } else {
                    stone++;
                    floatingTexts.add(new FloatingText(r.x, r.y - 8f, "+1 Stone", 0xffcfd8e0));
                }
                sfxFlags |= 8;
                resources.remove(i);
            }
        }

        // Gradual resource respawns & recycling far-away nodes
        for (int i = resources.size() - 1; i >= 0; i--) {
            if (Math.hypot(resources.get(i).x - px, resources.get(i).y - py) > 360f) {
                resources.remove(i);
            }
        }
        resourceRespawnTimer += dt;
        if (resources.size() < 26 && resourceRespawnTimer >= 3.0f) {
            resourceRespawnTimer = 0f;
            double ang = random.nextDouble() * Math.PI * 2.0;
            float dist = 120f + random.nextFloat() * 145f;
            resources.add(new Resource(
                    px + (float) Math.cos(ang) * dist,
                    py + (float) Math.sin(ang) * dist,
                    random.nextInt(2)
            ));
        }

        // Water ponds: drink & refill/relocate
        for (Pond p : ponds) {
            if (p.sipsLeft <= 0) {
                p.refillTimer -= dt;
                if (p.refillTimer <= 0f) {
                    p.sipsLeft = 3;
                }
            }
            float dist = (float) Math.hypot(p.x - px, p.y - py);
            if (dist > 380f) {
                double ang = random.nextDouble() * Math.PI * 2.0;
                float d = 170f + random.nextFloat() * 110f;
                p.x = px + (float) Math.cos(ang) * d;
                p.y = py + (float) Math.sin(ang) * d;
                p.sipsLeft = 3;
            } else if (dist < 15f && p.sipsLeft > 0 && thirst < 98 && drinkCooldown <= 0f) {
                thirst = Math.min(100, thirst + 25);
                p.sipsLeft--;
                if (p.sipsLeft == 0) p.refillTimer = 22f;
                drinkCooldown = 0.85f;
                sfxFlags |= 8;
                floatingTexts.add(new FloatingText(px, py - 14f, "+25 Thirst", 0xff5ec2ff));
            }
        }

        // Berry bushes: eat & regrow/relocate
        for (BerryBush b : berryBushes) {
            if (!b.ripe) {
                b.regrowTimer -= dt;
                if (b.regrowTimer <= 0f) {
                    b.ripe = true;
                }
            }
            float dist = (float) Math.hypot(b.x - px, b.y - py);
            if (dist > 370f) {
                double ang = random.nextDouble() * Math.PI * 2.0;
                float d = 165f + random.nextFloat() * 115f;
                b.x = px + (float) Math.cos(ang) * d;
                b.y = py + (float) Math.sin(ang) * d;
                b.ripe = true;
            } else if (dist < 13f && b.ripe && hunger < 98) {
                hunger = Math.min(100, hunger + 25);
                b.ripe = false;
                b.regrowTimer = 22f;
                sfxFlags |= 8;
                floatingTexts.add(new FloatingText(px, py - 14f, "+25 Hunger", 0xffffbe55));
            }
        }

        // Zombie food drops
        for (int i = foodDrops.size() - 1; i >= 0; i--) {
            FoodDrop fd = foodDrops.get(i);
            fd.life -= dt;
            if (fd.life <= 0f) {
                foodDrops.remove(i);
                continue;
            }
            if (Math.hypot(fd.x - px, fd.y - py) < 13f && hunger < 100) {
                hunger = Math.min(100, hunger + 20);
                sfxFlags |= 8;
                floatingTexts.add(new FloatingText(fd.x, fd.y - 10f, "+20 Food", 0xffffbe55));
                foodDrops.remove(i);
            }
        }

        // Slower, well-paced survival meter drain
        hungerDrainTimer += dt;
        if (hungerDrainTimer >= 4.5f) {
            hungerDrainTimer -= 4.5f;
            hunger = Math.max(0, hunger - 1);
        }

        thirstDrainTimer += dt;
        if (thirstDrainTimer >= 3.0f) {
            thirstDrainTimer -= 3.0f;
            thirst = Math.max(0, thirst - 1);
        }

        if (hunger == 0 || thirst == 0) {
            starveDrainTimer += dt;
            if (starveDrainTimer >= 2.5f) {
                starveDrainTimer -= 2.5f;
                health = Math.max(0, health - 1);
            }
        } else {
            starveDrainTimer = 0f;
        }

        // Zombie chase, knockback, hit flash & melee cooldown
        int aliveCount = 0;
        for (int i = zombies.size() - 1; i >= 0; i--) {
            Zombie z = zombies.get(i);
            if (!z.alive) {
                zombies.remove(i);
                continue;
            }
            aliveCount++;
            if (z.attackCooldown > 0f) z.attackCooldown -= dt;
            if (z.hitFlash > 0f) z.hitFlash -= dt;

            // Apply knockback decay
            if (Math.abs(z.vx) > 0.5f || Math.abs(z.vy) > 0.5f) {
                z.x += z.vx * dt;
                z.y += z.vy * dt;
                float decay = (float) Math.pow(0.0015, dt);
                z.vx *= decay;
                z.vy *= decay;
            }

            float dx = px - z.x;
            float dy = py - z.y;
            float d = (float) Math.hypot(dx, dy);
            if (Math.abs(dx) > 1f) z.facingRight = dx >= 0;

            if (z.hitFlash <= 0f) {
                if (d > 11.5f) {
                    // Active chase when within aggro range, slow shamble when far
                    float speed = (d < 165f) ? (d < 65f ? 31f : 27f) : 10f;
                    z.x += (dx / d) * speed * dt;
                    z.y += (dy / d) * speed * dt;
                } else if (z.attackCooldown <= 0f) {
                    health = Math.max(0, health - 8);
                    z.attackCooldown = 1.05f;
                    playerHurtFlash = 0.25f;
                    sfxFlags |= 4;
                    floatingTexts.add(new FloatingText(px, py - 15f, "-8 HP", 0xffff4f4f));
                }
            }

            if (d > 345f) {
                z.alive = false;
            }
        }

        spawnTimer += dt;
        if (aliveCount < 9 && spawnTimer >= 2.3f) {
            spawnTimer = 0f;
            spawnZombieNearPlayer(135f, 210f);
        }
    }

    private void resolveTreeCollisions() {
        int cell = 48;
        int ptx = (int) Math.floor(px / cell);
        int pty = (int) Math.floor(py / cell);
        for (int tx = ptx - 1; tx <= ptx + 1; tx++) {
            for (int ty = pty - 1; ty <= pty + 1; ty++) {
                int hash = cellHash(tx, ty);
                if (!hasTreeAtCell(tx, ty, hash)) continue;
                if (choppedTrees.containsKey(treeKey(tx, ty))) continue;
                float treeX = tx * cell + 12 + (hash % 24);
                float treeY = ty * cell + 12 + ((hash >> 5) % 24);
                float dx = px - treeX;
                float dy = py - treeY;
                float d = (float) Math.hypot(dx, dy);
                float minDist = 6.5f;
                if (d < minDist && d > 0.001f) {
                    px = treeX + (dx / d) * minDist;
                    py = treeY + (dy / d) * minDist;
                }
            }
        }
    }

    private static long treeKey(int tx, int ty) {
        return (((long) tx) << 32) | (ty & 0xffffffffL);
    }

    private static int cellHash(int tx, int ty) {
        return Math.abs((tx * 73856093) ^ (ty * 19349663) ^ 0x5bd1e995);
    }

    private static boolean hasTreeAtCell(int tx, int ty, int hash) {
        if (Math.abs(tx) <= 1 && Math.abs(ty) <= 1) return false;
        return (hash % 9) == 0;
    }

    private void drawGround(Canvas c, float viewW, float viewH) {
        int tile = 16;
        int startX = (int) Math.floor(cameraX / tile) - 1;
        int endX = startX + (int) Math.ceil(viewW / tile) + 3;
        int startY = (int) Math.floor(cameraY / tile) - 1;
        int endY = startY + (int) Math.ceil(viewH / tile) + 3;

        for (int tx = startX; tx < endX; tx++) {
            for (int ty = startY; ty < endY; ty++) {
                int hash = cellHash(tx, ty);
                int variant;
                int mod = hash % 24;
                if (mod < 10) variant = 0;
                else if (mod < 16) variant = 1;
                else if (mod < 20) variant = 2;
                else if (mod < 22) variant = 3;
                else if (mod == 22) variant = 4;
                else variant = 5;

                Bitmap tileBmp = grassTiles[variant];
                srcRect.set(0, 0, tileBmp.getWidth(), tileBmp.getHeight());
                float x = tx * tile - cameraX;
                float y = ty * tile - cameraY;
                dstRect.set(x, y, x + tile, y + tile);
                c.drawBitmap(tileBmp, srcRect, dstRect, spritePaint);
            }
        }
    }

    private void collectVisibleTrees(float viewW, float viewH) {
        int cell = 48;
        int startX = (int) Math.floor((cameraX - 32) / cell);
        int endX = (int) Math.floor((cameraX + viewW + 32) / cell);
        int startY = (int) Math.floor((cameraY - 32) / cell);
        int endY = (int) Math.floor((cameraY + viewH + 40) / cell);

        for (int tx = startX; tx <= endX; tx++) {
            for (int ty = startY; ty <= endY; ty++) {
                int hash = cellHash(tx, ty);
                if (!hasTreeAtCell(tx, ty, hash)) continue;
                float worldX = tx * cell + 12 + (hash % 24);
                float worldY = ty * cell + 12 + ((hash >> 5) % 24);

                boolean isChopped = choppedTrees.containsKey(treeKey(tx, ty));
                Bitmap bmp;
                if (isChopped) {
                    bmp = stumpBmp;
                } else {
                    boolean isOak = ((hash >> 9) % 3) == 0;
                    bmp = isOak ? oakTreeBmp : pineTreeBmp;
                }
                float bw = bmp.getWidth();
                float bh = bmp.getHeight();

                DrawItem item = new DrawItem();
                item.bmp = bmp;
                item.sortY = worldY;
                item.drawW = bw;
                item.drawH = bh;
                item.drawX = (worldX - cameraX) - bw / 2f;
                item.drawY = (worldY - cameraY) - bh + 2f;
                item.shadowX = worldX - cameraX;
                item.shadowY = worldY - cameraY + 1f;
                item.shadowRx = isChopped ? 4.5f : 6.5f;
                item.shadowRy = isChopped ? 1.8f : 2.5f;
                drawList.add(item);
            }
        }
    }

    private void prepareAndDrawEntities(Canvas c, float viewW, float viewH) {
        // Draw flat ground ponds first (underneath characters and trees)
        for (Pond p : ponds) {
            float sx = p.x - cameraX;
            float sy = p.y - cameraY;
            if (sx < -30 || sx > viewW + 30 || sy < -30 || sy > viewH + 30) continue;
            Bitmap bmp = (p.sipsLeft > 0) ? pondFullBmp : pondDryBmp;
            srcRect.set(0, 0, bmp.getWidth(), bmp.getHeight());
            dstRect.set(sx - bmp.getWidth() / 2f, sy - bmp.getHeight() / 2f,
                    sx + bmp.getWidth() / 2f, sy + bmp.getHeight() / 2f);
            c.drawBitmap(bmp, srcRect, dstRect, spritePaint);
        }

        drawList.clear();

        collectVisibleTrees(viewW, viewH);

        for (BerryBush b : berryBushes) {
            float sx = b.x - cameraX;
            float sy = b.y - cameraY;
            if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
            Bitmap bmp = b.ripe ? berryBushRipeBmp : berryBushBareBmp;
            DrawItem item = new DrawItem();
            item.bmp = bmp;
            item.sortY = b.y;
            item.drawW = bmp.getWidth();
            item.drawH = bmp.getHeight();
            item.drawX = sx - item.drawW / 2f;
            item.drawY = sy - item.drawH + 2f;
            item.shadowX = sx;
            item.shadowY = sy + 1f;
            item.shadowRx = 6f;
            item.shadowRy = 2.2f;
            drawList.add(item);
        }

        for (Resource r : resources) {
            float sx = r.x - cameraX;
            float sy = r.y - cameraY;
            if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
            Bitmap bmp = (r.type == 0) ? logBmp : rockBmp;
            DrawItem item = new DrawItem();
            item.bmp = bmp;
            item.sortY = r.y;
            item.drawW = bmp.getWidth();
            item.drawH = bmp.getHeight();
            item.drawX = sx - item.drawW / 2f;
            item.drawY = sy - item.drawH + 2f;
            item.shadowX = sx;
            item.shadowY = sy + 1f;
            item.shadowRx = (r.type == 0) ? 4.5f : 5.5f;
            item.shadowRy = 2.0f;
            drawList.add(item);
        }

        for (FoodDrop fd : foodDrops) {
            float sx = fd.x - cameraX;
            float sy = fd.y - cameraY;
            if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
            DrawItem item = new DrawItem();
            item.bmp = foodDropBmp;
            item.sortY = fd.y;
            item.drawW = foodDropBmp.getWidth();
            item.drawH = foodDropBmp.getHeight();
            item.drawX = sx - item.drawW / 2f;
            item.drawY = sy - item.drawH + 2f;
            item.shadowX = sx;
            item.shadowY = sy + 1f;
            item.shadowRx = 3.5f;
            item.shadowRy = 1.5f;
            drawList.add(item);
        }

        for (Zombie z : zombies) {
            if (!z.alive) continue;
            float sx = z.x - cameraX;
            float sy = z.y - cameraY;
            if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
            float dist = (float) Math.hypot(px - z.x, py - z.y);
            float speedMul = (dist < 165f) ? 1.5f : 0.7f;
            int frame = ((int) (survivalSeconds * 6f * speedMul + z.animOffset)) % 2;
            Bitmap bmp = z.facingRight ? zombieRight[frame] : zombieLeft[frame];
            DrawItem item = new DrawItem();
            item.bmp = bmp;
            item.sortY = z.y;
            item.drawW = bmp.getWidth();
            item.drawH = bmp.getHeight();
            item.drawX = sx - item.drawW / 2f;
            item.drawY = sy - item.drawH + 2f;
            item.shadowX = sx;
            item.shadowY = sy + 1f;
            item.shadowRx = 5f;
            item.shadowRy = 2f;
            item.flashWhite = (z.hitFlash > 0f);
            drawList.add(item);
        }

        int pFrame = moving ? (((int) walkCycle) % 2) : 0;
        Bitmap pBmp = facingRight ? playerRight[pFrame] : playerLeft[pFrame];
        DrawItem pItem = new DrawItem();
        pItem.isPlayer = true;
        pItem.bmp = pBmp;
        pItem.sortY = py;
        pItem.drawW = pBmp.getWidth();
        pItem.drawH = pBmp.getHeight();
        pItem.drawX = (px - cameraX) - pItem.drawW / 2f;
        pItem.drawY = (py - cameraY) - pItem.drawH + 2f;
        pItem.shadowX = px - cameraX;
        pItem.shadowY = py - cameraY + 1f;
        pItem.shadowRx = 5f;
        pItem.shadowRy = 2f;
        pItem.flashRed = (playerHurtFlash > 0f);
        drawList.add(pItem);

        Collections.sort(drawList, ySorter);

        for (DrawItem item : drawList) {
            if (!item.drawShadow) continue;
            dstRect.set(
                    item.shadowX - item.shadowRx,
                    item.shadowY - item.shadowRy,
                    item.shadowX + item.shadowRx,
                    item.shadowY + item.shadowRy
            );
            c.drawOval(dstRect, shadowPaint);
        }

        for (DrawItem item : drawList) {
            srcRect.set(0, 0, item.bmp.getWidth(), item.bmp.getHeight());
            dstRect.set(item.drawX, item.drawY, item.drawX + item.drawW, item.drawY + item.drawH);
            Paint p = item.flashWhite ? flashPaint : (item.flashRed ? hurtSpritePaint : spritePaint);
            c.drawBitmap(item.bmp, srcRect, dstRect, p);

            if (item.isPlayer) {
                drawPlayerBat(c, px - cameraX, py - cameraY - 6f);
            }
        }
    }

    private void drawFloatingTexts(Canvas c) {
        uiPaint.setTextAlign(Paint.Align.CENTER);
        uiPaint.setTextSize(6.5f);
        for (FloatingText ft : floatingTexts) {
            float sx = ft.x - cameraX;
            float sy = ft.y - cameraY;
            int alpha = (int) (Math.min(1f, ft.timer / 0.45f) * 255f);
            uiPaint.setColor((alpha << 24));
            c.drawText(ft.text, sx + 0.5f, sy + 0.5f, uiPaint);
            uiPaint.setColor((alpha << 24) | (ft.color & 0x00ffffff));
            c.drawText(ft.text, sx, sy, uiPaint);
        }
        uiPaint.setTextAlign(Paint.Align.LEFT);
    }

    private void drawPlayerBat(Canvas c, float handX, float handY) {
        c.save();
        float offsetX = facingRight ? 4.5f : -4.5f;
        float restAngle = facingRight ? -35f : 215f;
        float angle = restAngle;

        if (swingTimer > 0f) {
            float progress = 1f - (swingTimer / SWING_DURATION);
            float sweep = facingRight ? (-95f + progress * 170f) : (275f - progress * 170f);
            angle = swingBaseAngle + sweep;
        }

        c.translate(handX + offsetX, handY);
        c.rotate(angle);

        uiPaint.setColor(0xff23160c);
        c.drawRoundRect(new RectF(-1.5f, -10.5f, 2.5f, 1.5f), 1.5f, 1.5f, uiPaint);
        uiPaint.setColor(0xff9c6334);
        c.drawRoundRect(new RectF(-0.8f, -9.8f, 1.8f, 0.8f), 1f, 1f, uiPaint);
        uiPaint.setColor(0xffc2844b);
        c.drawRect(-0.5f, -9f, 0.8f, -3f, uiPaint);

        c.restore();
    }

    private void drawHud(Canvas c, int w, int h) {
        float dp = getResources().getDisplayMetrics().density;
        float pad = 10f * dp;
        float panelW = 205f * dp;
        float panelH = 82f * dp;

        RectF panelRect = new RectF(pad, pad, pad + panelW, pad + panelH);
        uiPaint.setColor(0xff141820);
        c.drawRoundRect(new RectF(panelRect.left - 2f * dp, panelRect.top - 2f * dp,
                panelRect.right + 2f * dp, panelRect.bottom + 2f * dp), 6f * dp, 6f * dp, uiPaint);

        uiPaint.setColor(0xe629303d);
        c.drawRoundRect(panelRect, 5f * dp, 5f * dp, uiPaint);

        uiPaint.setStyle(Paint.Style.STROKE);
        uiPaint.setStrokeWidth(1.5f * dp);
        uiPaint.setColor(0xff495366);
        c.drawRoundRect(panelRect, 5f * dp, 5f * dp, uiPaint);
        uiPaint.setStyle(Paint.Style.FILL);

        drawStatusBar(c, dp, "HEALTH", iconHeart, health, 0xffd84343, 0xffed6f6f, pad + 10f * dp, pad + 21f * dp);
        drawStatusBar(c, dp, "HUNGER", iconHunger, hunger, 0xffe0a332, 0xfff5c458, pad + 10f * dp, pad + 45f * dp);
        drawStatusBar(c, dp, "THIRST", iconThirst, thirst, 0xff3b8de5, 0xff6cb1f5, pad + 10f * dp, pad + 69f * dp);

        float textX = pad + panelW + 14f * dp;
        uiPaint.setTextSize(13f * dp);
        drawShadowText(c, "Wood: " + wood + "   Stone: " + stone + "   Kills: " + kills, textX, pad + 16f * dp, dp);

        uiPaint.setTextSize(10.5f * dp);
        drawShadowText(c, "Hold left: Move  •  Tap right: Attack / Chop trees", textX, pad + 33f * dp, dp);
        drawShadowText(c, "Blue dots: Water Ponds  •  Orange dots: Berries", textX, pad + 47f * dp, dp);
    }

    private void drawMinimap(Canvas c, int w, int h) {
        float dp = getResources().getDisplayMetrics().density;
        float pad = 10f * dp;
        float mapSize = 96f * dp;
        float mapL = w - mapSize - pad;
        float mapT = pad;

        minimapRect.set(mapL, mapT, mapL + mapSize, mapT + mapSize);

        uiPaint.setColor(0xff141820);
        c.drawRoundRect(new RectF(minimapRect.left - 2f * dp, minimapRect.top - 2f * dp,
                minimapRect.right + 2f * dp, minimapRect.bottom + 2f * dp), 6f * dp, 6f * dp, uiPaint);

        uiPaint.setColor(0xeb20331e);
        c.drawRoundRect(minimapRect, 5f * dp, 5f * dp, uiPaint);

        minimapClip.reset();
        minimapClip.addRoundRect(minimapRect, 5f * dp, 5f * dp, Path.Direction.CW);
        c.save();
        c.clipPath(minimapClip);

        float radarRange = 260f;
        float cx = minimapRect.centerX();
        float cy = minimapRect.centerY();
        float scale = (mapSize / 2f) / radarRange;

        uiPaint.setColor(0x20ffffff);
        c.drawLine(cx, minimapRect.top, cx, minimapRect.bottom, uiPaint);
        c.drawLine(minimapRect.left, cy, minimapRect.right, cy, uiPaint);

        // Trees on minimap
        int cell = 48;
        int startX = (int) Math.floor((px - radarRange) / cell);
        int endX = (int) Math.floor((px + radarRange) / cell);
        int startY = (int) Math.floor((py - radarRange) / cell);
        int endY = (int) Math.floor((py + radarRange) / cell);

        uiPaint.setColor(0xff4a8f43);
        for (int tx = startX; tx <= endX; tx++) {
            for (int ty = startY; ty <= endY; ty++) {
                int hash = cellHash(tx, ty);
                if (!hasTreeAtCell(tx, ty, hash)) continue;
                if (choppedTrees.containsKey(treeKey(tx, ty))) continue;
                float treeX = tx * cell + 12 + (hash % 24);
                float treeY = ty * cell + 12 + ((hash >> 5) % 24);
                c.drawCircle(cx + (treeX - px) * scale, cy + (treeY - py) * scale, 1.8f * dp, uiPaint);
            }
        }

        // Water ponds on minimap (cyan-blue circles)
        for (Pond p : ponds) {
            float dx = p.x - px;
            float dy = p.y - py;
            if (Math.abs(dx) > radarRange || Math.abs(dy) > radarRange) continue;
            uiPaint.setColor(p.sipsLeft > 0 ? 0xff38b6ff : 0xff6e624d);
            c.drawCircle(cx + dx * scale, cy + dy * scale, 2.8f * dp, uiPaint);
        }

        // Berry bushes & food drops on minimap (orange dots)
        uiPaint.setColor(0xffff9f43);
        for (BerryBush b : berryBushes) {
            if (!b.ripe) continue;
            float dx = b.x - px;
            float dy = b.y - py;
            if (Math.abs(dx) > radarRange || Math.abs(dy) > radarRange) continue;
            c.drawCircle(cx + dx * scale, cy + dy * scale, 2.1f * dp, uiPaint);
        }
        for (FoodDrop fd : foodDrops) {
            float dx = fd.x - px;
            float dy = fd.y - py;
            if (Math.abs(dx) > radarRange || Math.abs(dy) > radarRange) continue;
            c.drawCircle(cx + dx * scale, cy + dy * scale, 2.0f * dp, uiPaint);
        }

        // Wood & stone resources on minimap
        for (Resource r : resources) {
            float dx = r.x - px;
            float dy = r.y - py;
            if (Math.abs(dx) > radarRange || Math.abs(dy) > radarRange) continue;
            uiPaint.setColor(r.type == 0 ? 0xffd6a669 : 0xffb8c2cc);
            c.drawRect(cx + dx * scale - 1.4f * dp, cy + dy * scale - 1.4f * dp,
                    cx + dx * scale + 1.4f * dp, cy + dy * scale + 1.4f * dp, uiPaint);
        }

        // Zombies on minimap (bright red dots)
        uiPaint.setColor(0xffff4242);
        for (Zombie z : zombies) {
            if (!z.alive) continue;
            float dx = z.x - px;
            float dy = z.y - py;
            if (Math.abs(dx) > radarRange || Math.abs(dy) > radarRange) continue;
            c.drawCircle(cx + dx * scale, cy + dy * scale, 2.3f * dp, uiPaint);
        }

        // Player dot at center
        uiPaint.setColor(0xffffffff);
        c.drawCircle(cx, cy, 3.2f * dp, uiPaint);
        uiPaint.setColor(0xff389bff);
        c.drawCircle(cx, cy, 2.1f * dp, uiPaint);

        c.restore();

        uiPaint.setStyle(Paint.Style.STROKE);
        uiPaint.setStrokeWidth(1.5f * dp);
        uiPaint.setColor(0xff495366);
        c.drawRoundRect(minimapRect, 5f * dp, 5f * dp, uiPaint);
        uiPaint.setStyle(Paint.Style.FILL);

        uiPaint.setTextSize(8.5f * dp);
        drawShadowText(c, "MAP", minimapRect.left + 4f * dp, minimapRect.top + 10f * dp, dp);

        drawMuteButton(c, dp, mapL, minimapRect.bottom + 6f * dp, mapSize, 24f * dp);
    }

    private void drawShadowText(Canvas c, String text, float x, float y, float dp) {
        drawShadowTextColored(c, text, x, y, dp, 0xffffffff);
    }

    private void drawShadowTextColored(Canvas c, String text, float x, float y, float dp, int color) {
        uiPaint.setColor(0xbb000000);
        c.drawText(text, x + 1.2f * dp, y + 1.2f * dp, uiPaint);
        uiPaint.setColor(color);
        c.drawText(text, x, y, uiPaint);
    }

    private void drawStatusBar(Canvas c, float dp, String label, Bitmap icon, int value, int color, int highlight, float x, float y) {
        uiPaint.setTextSize(10.5f * dp);
        uiPaint.setColor(0xffffffff);
        c.drawText(label, x, y, uiPaint);

        float iconSize = 13f * dp;
        float iconX = x + 52f * dp;
        float iconY = y - 10.5f * dp;
        srcRect.set(0, 0, icon.getWidth(), icon.getHeight());
        dstRect.set(iconX, iconY, iconX + iconSize, iconY + iconSize);
        c.drawBitmap(icon, srcRect, dstRect, spritePaint);

        float barX = iconX + iconSize + 6f * dp;
        float barW = 112f * dp;
        float barTop = y - 10f * dp;
        float barBot = y + 1.5f * dp;

        uiPaint.setColor(0xff141820);
        c.drawRoundRect(new RectF(barX - 1f * dp, barTop - 1f * dp, barX + barW + 1f * dp, barBot + 1f * dp), 3f * dp, 3f * dp, uiPaint);
        uiPaint.setColor(0xff2c3340);
        c.drawRoundRect(new RectF(barX, barTop, barX + barW, barBot), 2.5f * dp, 2.5f * dp, uiPaint);

        float fillW = barW * Math.max(0f, Math.min(100, value)) / 100f;
        if (fillW > 1f) {
            uiPaint.setColor(color);
            c.drawRoundRect(new RectF(barX, barTop, barX + fillW, barBot), 2.5f * dp, 2.5f * dp, uiPaint);
            uiPaint.setColor(highlight);
            c.drawRoundRect(new RectF(barX + 1f * dp, barTop + 1f * dp, barX + fillW - 1f * dp, barTop + 3.2f * dp), 1.5f * dp, 1.5f * dp, uiPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        int idx = e.getActionIndex();
        int pid = e.getPointerId(idx);

        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            float tx = e.getX(idx);
            float ty = e.getY(idx);
            if (muteBtnRect.contains(tx, ty)) {
                musicEnabled = !musicEnabled;
                return true;
            }
        }

        if (gameState == STATE_MENU) {
            if (action == MotionEvent.ACTION_DOWN) {
                if (playBtnRect.contains(e.getX(), e.getY())) {
                    resetWorld();
                    gameState = STATE_PLAYING;
                }
            }
            return true;
        }

        if (health <= 0) {
            if (action == MotionEvent.ACTION_DOWN) {
                if (restartBtnRect.contains(e.getX(), e.getY())) {
                    resetWorld();
                }
            }
            return true;
        }

        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            float x = e.getX(idx);
            float y = e.getY(idx);
            if (x < getWidth() * 0.45f) {
                if (movePointerId == -1) {
                    movePointerId = pid;
                    updateJoystick(x, y);
                    moving = true;
                }
            } else {
                triggerAttack();
            }
            return true;
        }

        if (action == MotionEvent.ACTION_MOVE) {
            if (movePointerId != -1) {
                int mIdx = e.findPointerIndex(movePointerId);
                if (mIdx >= 0) {
                    updateJoystick(e.getX(mIdx), e.getY(mIdx));
                }
            }
            return true;
        }

        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP || action == MotionEvent.ACTION_CANCEL) {
            if (pid == movePointerId || action == MotionEvent.ACTION_CANCEL) {
                movePointerId = -1;
                moving = false;
                joyX = 0f;
                joyY = 0f;
            }
            return true;
        }
        return true;
    }

    private void updateJoystick(float x, float y) {
        joyX = (x - getWidth() * 0.22f) / (getWidth() * 0.18f);
        joyY = (y - getHeight() * 0.55f) / (getHeight() * 0.35f);
        float len = (float) Math.hypot(joyX, joyY);
        if (len > 1f) {
            joyX /= len;
            joyY /= len;
        }
    }

    private void triggerAttack() {
        swingTimer = SWING_DURATION;
        swingBaseAngle = 0f;
        sfxFlags |= 1;

        int hits = 0;
        for (Zombie z : zombies) {
            if (!z.alive) continue;
            float dx = z.x - px;
            float dy = z.y - py;
            float d = (float) Math.hypot(dx, dy);
            if (d < 32f) {
                hits++;
                z.hp--;
                z.hitFlash = 0.16f;
                float nx = (d > 0.01f) ? (dx / d) : (facingRight ? 1f : -1f);
                float ny = (d > 0.01f) ? (dy / d) : 0f;
                z.vx = nx * 135f;
                z.vy = ny * 135f;

                if (z.hp <= 0) {
                    z.alive = false;
                    kills++;
                    floatingTexts.add(new FloatingText(z.x, z.y - 14f, "KILL!", 0xffe8e878));
                    if (random.nextFloat() < 0.40f) {
                        foodDrops.add(new FoodDrop(z.x, z.y));
                    }
                } else {
                    floatingTexts.add(new FloatingText(z.x, z.y - 14f, "HIT!", 0xffffffff));
                }
                if (hits >= 2) break;
            }
        }

        if (hits > 0) {
            sfxFlags |= 2;
            return;
        }

        // Chop nearby standing tree for Wood if no zombie was hit
        int cell = 48;
        int ptx = (int) Math.floor(px / cell);
        int pty = (int) Math.floor(py / cell);
        for (int tx = ptx - 1; tx <= ptx + 1; tx++) {
            for (int ty = pty - 1; ty <= pty + 1; ty++) {
                int hash = cellHash(tx, ty);
                if (!hasTreeAtCell(tx, ty, hash)) continue;
                long key = treeKey(tx, ty);
                if (choppedTrees.containsKey(key)) continue;
                float treeX = tx * cell + 12 + (hash % 24);
                float treeY = ty * cell + 12 + ((hash >> 5) % 24);
                if (Math.hypot(treeX - px, treeY - py) < 25f) {
                    choppedTrees.put(key, 25f);
                    wood++;
                    sfxFlags |= 2;
                    floatingTexts.add(new FloatingText(treeX, treeY - 12f, "+1 Wood", 0xffe6ba7a));
                    return;
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Procedural Chiptune Survival Music + SFX Synthesizer
    // -------------------------------------------------------------------------

    private void startAudioThread() {
        if (audioRunning) return;
        audioRunning = true;
        audioThread = new Thread(new Runnable() {
            @Override
            public void run() {
                runMusicLoop();
            }
        }, "SurvivalMusic");
        audioThread.start();
    }

    private void stopAudioThread() {
        audioRunning = false;
        if (audioThread != null) {
            try {
                audioThread.join(300);
            } catch (InterruptedException ignored) {
            }
            audioThread = null;
        }
    }

    private void runMusicLoop() {
        final int sampleRate = 22050;
        final int minBuf = AudioTrack.getMinBufferSize(sampleRate,
                AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
        final int bufBytes = Math.max(minBuf, 4096);

        AudioTrack track;
        try {
            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(bufBytes)
                    .build();
            track.play();
        } catch (Throwable t) {
            return;
        }

        final int[] bassBars = {50, 46, 43, 45};
        final int[][] arpBars = {
                {62, 65, 69, 65},
                {58, 62, 65, 62},
                {55, 58, 62, 58},
                {57, 60, 64, 60}
        };
        final int[] melody = {
                74, 0, 0, 77, 76, 0, 74, 0, 72, 0, 74, 0, 69, 0, 0, 0,
                70, 0, 0, 74, 72, 0, 70, 0, 69, 0, 65, 0, 69, 0, 0, 0,
                67, 0, 0, 70, 69, 0, 67, 0, 65, 0, 67, 0, 70, 0, 69, 0,
                69, 0, 72, 0, 76, 0, 74, 0, 72, 0, 69, 0, 0, 0, 0, 0
        };

        final int stepSamples = 3200;
        final short[] buffer = new short[1024];
        long sampleIndex = 0;
        double phaseBass = 0, phaseArp = 0, phaseLead = 0;
        int noiseSeed = 1337;

        int sfxRemaining = 0;
        int sfxType = 0;
        double sfxPhase = 0;

        while (audioRunning) {
            if (!musicEnabled || !viewVisible) {
                sfxFlags = 0;
                try {
                    Thread.sleep(60);
                } catch (InterruptedException ignored) {
                }
                continue;
            }

            int triggered = sfxFlags;
            if (triggered != 0) {
                sfxFlags = 0;
                if ((triggered & 4) != 0) {
                    sfxType = 4; // hurt
                    sfxRemaining = 2400;
                } else if ((triggered & 2) != 0) {
                    sfxType = 2; // hit
                    sfxRemaining = 1700;
                } else if ((triggered & 8) != 0) {
                    sfxType = 8; // pickup
                    sfxRemaining = 2100;
                } else if ((triggered & 1) != 0) {
                    sfxType = 1; // swing
                    sfxRemaining = 1100;
                }
                sfxPhase = 0;
            }

            boolean menu = (gameState == STATE_MENU);
            boolean alive = (health > 0) || menu;

            for (int i = 0; i < buffer.length; i++) {
                long sIdx = sampleIndex++;
                int step = (int) ((sIdx / stepSamples) % 64);
                int inStep = (int) (sIdx % stepSamples);
                double tStep = (double) inStep / stepSamples;

                int bar = step / 16;
                int stepInBar = step % 16;

                double env = Math.min(1.0, inStep / 90.0) * Math.exp(-tStep * 3.6);

                int bassMidi = bassBars[bar];
                double fBass = 440.0 * Math.pow(2.0, (bassMidi - 69) / 12.0);
                phaseBass += fBass / sampleRate;
                if (phaseBass >= 1.0) phaseBass -= 1.0;
                double triBass = 1.0 - 4.0 * Math.abs(phaseBass - 0.5);
                double bassEnv = (stepInBar % 4 == 0 || stepInBar % 4 == 2) ? env : env * 0.45;
                double bassSample = triBass * bassEnv * (menu ? 0.15 : 0.22);

                int arpMidi = arpBars[bar][step % 4];
                double fArp = 440.0 * Math.pow(2.0, (arpMidi - 69) / 12.0);
                phaseArp += fArp / sampleRate;
                if (phaseArp >= 1.0) phaseArp -= 1.0;
                double arpSample = Math.sin(phaseArp * Math.PI * 2.0) * env * (menu ? 0.12 : 0.09);

                double leadSample = 0.0;
                int melMidi = melody[step];
                if (melMidi > 0 && alive) {
                    double fLead = 440.0 * Math.pow(2.0, (melMidi - 69) / 12.0);
                    phaseLead += fLead / sampleRate;
                    if (phaseLead >= 1.0) phaseLead -= 1.0;
                    double pulse = (phaseLead < 0.28) ? 0.7 : -0.7;
                    double smoothLead = 0.5 * pulse + 0.5 * Math.sin(phaseLead * Math.PI * 2.0);
                    double melEnv = Math.min(1.0, inStep / 110.0) * Math.exp(-tStep * 2.4);
                    leadSample = smoothLead * melEnv * (menu ? 0.11 : 0.13);
                }

                double percSample = 0.0;
                if (!menu && alive && (step % 2 == 1) && inStep < 420) {
                    noiseSeed = noiseSeed * 1664525 + 1013904223;
                    double n = ((noiseSeed >> 16) & 0xff) / 128.0 - 1.0;
                    double pEnv = 1.0 - (inStep / 420.0);
                    percSample = n * pEnv * 0.04;
                }

                double sfxSample = 0.0;
                if (sfxRemaining > 0) {
                    sfxRemaining--;
                    double freq = 220.0;
                    double amp = 0.20;
                    if (sfxType == 1) { // whoosh/swing
                        freq = 320.0 - (1100 - sfxRemaining) * 0.15;
                        amp = 0.10 * (sfxRemaining / 1100.0);
                    } else if (sfxType == 2) { // thwack hit
                        freq = 160.0 + (sfxRemaining / 1700.0) * 140.0;
                        amp = 0.24 * (sfxRemaining / 1700.0);
                    } else if (sfxType == 4) { // hurt
                        freq = 130.0;
                        amp = 0.26 * (sfxRemaining / 2400.0);
                    } else if (sfxType == 8) { // chime pickup
                        freq = (sfxRemaining > 1050) ? 587.0 : 880.0;
                        amp = 0.16 * (sfxRemaining / 2100.0);
                    }
                    sfxPhase += freq / sampleRate;
                    if (sfxPhase >= 1.0) sfxPhase -= 1.0;
                    sfxSample = Math.sin(sfxPhase * Math.PI * 2.0) * amp;
                }

                double mix = bassSample + arpSample + leadSample + percSample + sfxSample;
                int pcm = (int) (Math.max(-0.95, Math.min(0.95, mix)) * 32767.0);
                buffer[i] = (short) pcm;
            }

            try {
                track.write(buffer, 0, buffer.length);
            } catch (Throwable t) {
                break;
            }
        }

        try {
            track.stop();
            track.release();
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Procedural Pixel-Art Sprite Builder
    // -------------------------------------------------------------------------

    private void buildSprites() {
        buildGrassTiles();

        pineTreeBmp = makeSprite(new String[]{
                ".........kk.........",
                "........kGGk........",
                ".......kGLLGk.......",
                ".......kGLLGk.......",
                "......kDGGGGDk......",
                "......kGGLLGGk......",
                ".....kDGLLLLGDk.....",
                ".....kDGGGGGGDk.....",
                "....kDDGGGGGGDDk....",
                ".....kGLLGGLLGk.....",
                "....kDGLLGGLLGDk....",
                "...kDDGGGGGGGGDDk...",
                "....kDGGGGGGGGDk....",
                "...kGGLLGGGGLLGGk...",
                "..kDDGLLGGGGLLGDDk..",
                "..kDDGGGGGGGGGGDDk..",
                "...kDDGGGGGGGGDDk...",
                "..kGGGLLGGGGLLGGGk..",
                ".kDDGGLLGGGGLLGGDDk.",
                ".kDDDGGGGGGGGGGDDDk.",
                "..kkDDDDDDDDDDDDkk..",
                "....kkkkkbbkkkkk....",
                "........kbbk........",
                "........kBbk........",
                "........kBbk........",
                "........kBbk........",
                "........kbbk........",
                "........kkkk........"
        }, "kDLGbB", new int[]{
                0xff1c2d19,
                0xff275229,
                0xff4f8f45,
                0xff376e36,
                0xff5b3a22,
                0xff7c4f2f
        });

        oakTreeBmp = makeSprite(new String[]{
                "......kkkkkkkk......",
                "....kkGGLLLLGGkk....",
                "...kGGLLLLLLLLGGk...",
                "..kGLLGGGGGGGGLLGk..",
                ".kGLLGGGGLLGGGGLLGk.",
                ".kGGGGGGLLLLGGGGGGk.",
                "kDGGGGGGGGGGGGGGGGDk",
                "kDGGLLGGGGGGGGLLGGDk",
                "kDDGGGGGGGGGGGGGGDDk",
                "kDDDGGGDDDDDDGGGDDDk",
                ".kDDDDDDDDDDDDDDDDk.",
                ".kDDGGGGDDDDDDGGDDk.",
                "..kkDDDDDDDDDDDDkk..",
                "....kkkkkbbkkkkk....",
                "........kBbk........",
                ".......kBBbk........",
                "........kBbk........",
                "........kBbk........",
                "........kbbk........",
                ".......kBbbBk.......",
                ".......kkkkkk.......",
                "....................",
                "....................",
                "...................."
        }, "kDLGbB", new int[]{
                0xff1e2f18,
                0xff2c5b2a,
                0xff619c49,
                0xff427b38,
                0xff593922,
                0xff7a4f2f
        });

        // Tree stump (14x12)
        stumpBmp = makeSprite(new String[]{
                "....kkkkkk....",
                "...kCCCCCCk...",
                "..kCCcCCCcCk..",
                "..kCCCCCCCCk..",
                "...kBBbbBBk...",
                "...kBbbbbBk...",
                "...kBbbbbBk...",
                "..kBBbbbbBBk..",
                ".kBBbbbbbbBBk.",
                ".kkkkkkkkkkkk.",
                "..............",
                ".............."
        }, "kbBCc", new int[]{
                0xff26170d,
                0xff5e3820,
                0xff875532,
                0xffd6a669,
                0xffb3834d
        });

        // Water pond full (24x18)
        pondFullBmp = makeSprite(new String[]{
                "......kkkkkkkkkkkk......",
                "....kkBBBBBBBBBBBBkk....",
                "..kkBBWWWWWWWWWWWWBBkk..",
                ".kBWWWWWWWWWWWWWWWWWWBk.",
                ".kBWWLLLLWWWWWWWWWWWWBk.",
                "kBWWLLWWWWWWWWLLWWWWWWBk",
                "kBWWWWWWWWWWWLLLLWWWWWBk",
                "kBWWWWWWDDDDWWWWWWWWWWBk",
                "kBWWWWDDDDDDDDWWWWWWWWBk",
                "kBWWWWWDDDDDDWWWWLLWWWBk",
                ".kBWWWWWWWWWWWWWWLLWWBk.",
                ".kBWWWWWWLLWWWWWWWWWWBk.",
                "..kkBWWWWWWWWWWWWWWBkk..",
                "....kkBBBBBBBBBBBBkk....",
                "......kkkkkkkkkkkk......",
                "........................",
                "........................",
                "........................"
        }, "kBWDL", new int[]{
                0xff2a3b1f, // bank outline
                0xff8c7d52, // sandy/earth rim
                0xff2c7ec9, // water mid
                0xff205ea3, // deep water
                0xff7fd0ff  // water shimmer
        });

        // Water pond dried while refilling (24x18)
        pondDryBmp = makeSprite(new String[]{
                "......kkkkkkkkkkkk......",
                "....kkBBBBBBBBBBBBkk....",
                "..kkBBMMMMMMMMMMMMBBkk..",
                ".kBMMMMMMMMMMMMMMMMMMBk.",
                ".kBMMMMDDDDDDDDMMMMMMBk.",
                "kBMMMDDDDDDDDDDDDMMMMMBk",
                "kBMMMDDDDWWDDDDDDMMMMMBk",
                "kBMMMDDDWWWWDDDDDMMMMMBk",
                "kBMMMMDDDDDDDDDDDMMMMMBk",
                "kBMMMMMDDDDDDDDDMMMMMMBk",
                ".kBMMMMMMMMMMMMMMMMMMBk.",
                ".kBMMMMMMMMMMMMMMMMMMBk.",
                "..kkBMMMMMMMMMMMMMMBkk..",
                "....kkBBBBBBBBBBBBkk....",
                "......kkkkkkkkkkkk......",
                "........................",
                "........................",
                "........................"
        }, "kBMDW", new int[]{
                0xff2a3b1f,
                0xff8c7d52,
                0xff6e603d,
                0xff54492e,
                0xff3f6c8a
        });

        // Ripe berry bush (14x13)
        berryBushRipeBmp = makeSprite(new String[]{
                "....kkkkkk....",
                "..kkGGLLGGkk..",
                ".kGGRRGGLLGGk.",
                "kGLLRRGGGGLLGk",
                "kGGGGGGRRGGGGk",
                "kDDRRGRRRGGDDk",
                "kDDDDGGGGDDDDk",
                "kDGRRGDDDRRGDk",
                ".kDDGGGGDDDDk.",
                "..kkDDDDDDkk..",
                "....kkkkkk....",
                "..............",
                ".............."
        }, "kDLGR", new int[]{
                0xff1a2b17,
                0xff254d24,
                0xff589444,
                0xff396e35,
                0xffe0343e
        });

        // Bare berry bush while regrowing (14x13)
        berryBushBareBmp = makeSprite(new String[]{
                "....kkkkkk....",
                "..kkGGLLGGkk..",
                ".kGGGGGGLLGGk.",
                "kGLLGGGGGGLLGk",
                "kGGGGGGGGGGGGk",
                "kDDGGGGGGGGDDk",
                "kDDDDGGGGDDDDk",
                "kDGGGGDDDDGGDk",
                ".kDDGGGGDDDDk.",
                "..kkDDDDDDkk..",
                "....kkkkkk....",
                "..............",
                ".............."
        }, "kDLG", new int[]{
                0xff1a2b17,
                0xff254d24,
                0xff589444,
                0xff396e35
        });

        // Food drop apple (10x10)
        foodDropBmp = makeSprite(new String[]{
                "....kGk...",
                "...kGGk...",
                "..kkkkkk..",
                ".kRRRRRRk.",
                "kRRHRRRRRk",
                "kRRRRRRRRk",
                "kRRRRddRRk",
                ".kRRddddk.",
                "..kkkkkk..",
                ".........."
        }, "kGRHd", new int[]{
                0xff241111,
                0xff549c3d,
                0xffd93232,
                0xffff8c8c,
                0xff9c1e1e
        });

        logBmp = makeSprite(new String[]{
                "....kkkk..",
                "...kCCCBk.",
                "..kCCBBbk.",
                "..kBBbbbk.",
                ".kBBbbbk..",
                ".kBbbbbk..",
                "kBBbbbk...",
                "kBbbbk....",
                "kBbbk.....",
                "kbbk......",
                ".kk.......",
                ".........."
        }, "kbBC", new int[]{
                0xff26170d,
                0xff643d22,
                0xff8a5733,
                0xffd6a669
        });

        rockBmp = makeSprite(new String[]{
                "....kkkk....",
                "..kkLLLLkk..",
                ".kLLMMMMMMk.",
                "kLLMMMMMMMMk",
                "kLMMMMMMMMDk",
                "kMMMMMMMMDDk",
                "kMMMMDDDDDDk",
                ".kDDDDDDDDk.",
                "..kkkkkkkk..",
                "............"
        }, "kDML", new int[]{
                0xff23282e,
                0xff5c646b,
                0xff838c94,
                0xffb3bcc4
        });

        playerRight[0] = makeSprite(new String[]{
                "....kkkkkk....",
                "...kHHHHHHk...",
                "..kHhhHHHHHk..",
                "..khhSSSShhk..",
                "..kSSSKSSSKk..",
                "..kSSSSSSSSk..",
                "...kkSSSSkk...",
                "..kBBBBBBBBk..",
                ".kSSBBbBBBSSk.",
                ".kSSBBbBBBSSk.",
                "..kkBBBBBBkk..",
                "...kPPPPPPk...",
                "...kPPkkPPk...",
                "...kPP..PPk...",
                "...kRR..RRk...",
                "...kkk..kkk...",
                "..............",
                ".............."
        }, "kHhSKBbPR", new int[]{
                0xff1c1816,
                0xff7c4b2a,
                0xff5b351c,
                0xffe8b78f,
                0xff1f1f24,
                0xff326fc4,
                0xff224e8f,
                0xff2e3440,
                0xff543622
        });

        playerRight[1] = makeSprite(new String[]{
                "..............",
                "....kkkkkk....",
                "...kHHHHHHk...",
                "..kHhhHHHHHk..",
                "..khhSSSShhk..",
                "..kSSSKSSSKk..",
                "..kSSSSSSSSk..",
                "...kkSSSSkk...",
                "..kBBBBBBBBk..",
                ".kSSBBbBBBSSk.",
                ".kSSBBbBBBSSk.",
                "..kkBBBBBBkk..",
                "...kPPPPPPk...",
                "..kPPk..kPPk..",
                "..kRRk..kRRk..",
                "..kkk....kkk..",
                "..............",
                ".............."
        }, "kHhSKBbPR", new int[]{
                0xff1c1816,
                0xff7c4b2a,
                0xff5b351c,
                0xffe8b78f,
                0xff1f1f24,
                0xff326fc4,
                0xff224e8f,
                0xff2e3440,
                0xff543622
        });

        playerLeft[0] = flipHorizontal(playerRight[0]);
        playerLeft[1] = flipHorizontal(playerRight[1]);

        zombieRight[0] = makeSprite(new String[]{
                "....kkkkkk....",
                "...kGGGGGGk...",
                "..kGgGGGGGGk..",
                "..kGGKGGGGKk..",
                "..kGGGGGGGGk..",
                "...kkGGGGkk...",
                "..kRRRRRRRRk..",
                "..kRRrRRRRGGGk",
                "..kRRrRRRGGGGk",
                "..kRRRRRRkkkk.",
                "...kPPPPPPk...",
                "...kPPkkPPk...",
                "...kPP..PPk...",
                "...kdd..ddk...",
                "...kkk..kkk...",
                "..............",
                "..............",
                ".............."
        }, "kGgKRrPd", new int[]{
                0xff1a1f18,
                0xff88a67e,
                0xff6b8763,
                0xff1d231b,
                0xff8a3638,
                0xff612325,
                0xff3e393d,
                0xff2c2627
        });

        zombieRight[1] = makeSprite(new String[]{
                "..............",
                "....kkkkkk....",
                "...kGGGGGGk...",
                "..kGgGGGGGGk..",
                "..kGGKGGGGKk..",
                "..kGGGGGGGGk..",
                "...kkGGGGkk...",
                "..kRRRRRRRRk..",
                "..kRRrRRRRGGGk",
                "..kRRrRRRGGGGk",
                "..kRRRRRRkkkk.",
                "...kPPPPPPk...",
                "..kPPk..kPPk..",
                "..kddk..kddk..",
                "..kkk....kkk..",
                "..............",
                "..............",
                ".............."
        }, "kGgKRrPd", new int[]{
                0xff1a1f18,
                0xff88a67e,
                0xff6b8763,
                0xff1d231b,
                0xff8a3638,
                0xff612325,
                0xff3e393d,
                0xff2c2627
        });

        zombieLeft[0] = flipHorizontal(zombieRight[0]);
        zombieLeft[1] = flipHorizontal(zombieRight[1]);

        iconHeart = makeSprite(new String[]{
                ".kk...kk.",
                "kRRk.kRRk",
                "kHRRkkRRk",
                "kHRRRRRRk",
                "kRRRRRRRk",
                ".kRRRRRk.",
                "..kRRRk..",
                "...kRk...",
                "....k...."
        }, "kRH", new int[]{0xff181014, 0xffd83b3b, 0xfff58080});

        iconHunger = makeSprite(new String[]{
                "....kkkk.",
                "...kMMMMk",
                "..kMHMMMk",
                "..kMMMMMk",
                ".kkMMMMk.",
                "kBBkkk...",
                "kBkk.....",
                "kkk......",
                "........."
        }, "kMHB", new int[]{0xff20140a, 0xffc66f2b, 0xffe8964e, 0xffe8dec8});

        iconThirst = makeSprite(new String[]{
                "....k....",
                "...kBk...",
                "..kBBBk..",
                ".kBHBBBk.",
                ".kBHBBBk.",
                "kBBBBBBBk",
                "kBBBBBBBk",
                ".kBBBBBk.",
                "..kkkkk.."
        }, "kBH", new int[]{0xff101c2a, 0xff3b94e8, 0xff94d2ff});
    }

    private void buildGrassTiles() {
        for (int v = 0; v < grassTiles.length; v++) {
            Bitmap bmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
            int base = (v % 2 == 0) ? 0xff678d44 : 0xff6b9147;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    int pxHash = Math.abs((x * 374761393) ^ (y * 668265263) ^ (v * 982451653));
                    int col = base;
                    if (pxHash % 11 == 0) col = 0xff60853f;
                    else if (pxHash % 13 == 0) col = 0xff72994c;
                    bmp.setPixel(x, y, col);
                }
            }

            if (v == 1 || v == 2) {
                drawTuft(bmp, 3, 5);
                drawTuft(bmp, 10, 11);
            } else if (v == 3) {
                drawTuft(bmp, 6, 8);
            } else if (v == 4) {
                int[] dx = {5, 6, 7, 8, 4, 5, 6, 7, 8, 9, 5, 6, 7, 8};
                int[] dy = {6, 6, 6, 6, 7, 7, 7, 7, 7, 7, 8, 8, 8, 8};
                for (int i = 0; i < dx.length; i++) {
                    bmp.setPixel(dx[i], dy[i], (i % 3 == 0) ? 0xff7d7042 : 0xff8a7c4b);
                }
            } else if (v == 5) {
                drawFlower(bmp, 4, 5);
                drawFlower(bmp, 11, 10);
            }
            grassTiles[v] = bmp;
        }
    }

    private static void drawTuft(Bitmap bmp, int x, int y) {
        bmp.setPixel(x, y, 0xff496c2e);
        bmp.setPixel(x + 2, y, 0xff496c2e);
        bmp.setPixel(x + 1, y + 1, 0xff496c2e);
        bmp.setPixel(x + 1, y, 0xff7fa756);
    }

    private static void drawFlower(Bitmap bmp, int x, int y) {
        bmp.setPixel(x, y - 1, 0xfff5f5e6);
        bmp.setPixel(x, y + 1, 0xfff5f5e6);
        bmp.setPixel(x - 1, y, 0xfff5f5e6);
        bmp.setPixel(x + 1, y, 0xfff5f5e6);
        bmp.setPixel(x, y, 0xffe8c547);
    }

    private static Bitmap flipHorizontal(Bitmap src) {
        Matrix m = new Matrix();
        m.preScale(-1f, 1f);
        return Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, false);
    }

    private static Bitmap makeSprite(String[] rows, String keys, int[] colors) {
        int h = rows.length;
        int w = rows[0].length();
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        for (int y = 0; y < h; y++) {
            String row = rows[y];
            for (int x = 0; x < w && x < row.length(); x++) {
                char ch = row.charAt(x);
                if (ch == '.') continue;
                int idx = keys.indexOf(ch);
                if (idx >= 0 && idx < colors.length) {
                    bmp.setPixel(x, y, colors[idx]);
                }
            }
        }
        return bmp;
    }
}
