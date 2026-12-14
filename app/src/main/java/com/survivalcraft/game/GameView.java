package com.survivalcraft.game;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Random;

public class GameView extends View {

    private static final float VIRTUAL_HEIGHT = 270f;
    private static final float SWING_DURATION = 0.22f;

    private final Paint spritePaint = new Paint();
    private final Paint uiPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random(7);

    // Pixel art bitmaps
    private final Bitmap[] grassTiles = new Bitmap[6];
    private Bitmap pineTreeBmp, oakTreeBmp, logBmp, rockBmp;
    private Bitmap[] playerRight = new Bitmap[2];
    private Bitmap[] playerLeft = new Bitmap[2];
    private Bitmap[] zombieRight = new Bitmap[2];
    private Bitmap[] zombieLeft = new Bitmap[2];
    private Bitmap iconHeart, iconHunger, iconThirst;

    // Player & camera state (in virtual world pixels)
    private float px = 0f, py = 0f;
    private float cameraX = 0f, cameraY = 0f;
    private boolean facingRight = true;
    private float walkCycle = 0f;
    private float swingTimer = 0f;
    private float swingBaseAngle = 0f;

    // Controls (multi-touch safe)
    private int movePointerId = -1;
    private float joyX = 0f, joyY = 0f;
    private boolean moving = false;

    // Survival stats
    private int health = 100, hunger = 100, thirst = 100;
    private int wood = 0, stone = 0, kills = 0;
    private float survivalTimer = 0f;
    private float spawnTimer = 0f;
    private long lastFrameNs = 0L;

    private final ArrayList<Zombie> zombies = new ArrayList<>();
    private final ArrayList<Resource> resources = new ArrayList<>();
    private final ArrayList<DrawItem> drawList = new ArrayList<>();
    private final Rect srcRect = new Rect();
    private final RectF dstRect = new RectF();

    private static class Zombie {
        float x, y;
        boolean alive = true;
        boolean facingRight = true;
        float hitCooldown = 0f;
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

    private static class DrawItem {
        float sortY;
        float drawX, drawY, drawW, drawH;
        float shadowX, shadowY, shadowRx, shadowRy;
        Bitmap bmp;
        boolean isPlayer;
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

        // Crisp nearest-neighbor scaling for pixel art
        spritePaint.setFilterBitmap(false);
        spritePaint.setDither(false);
        spritePaint.setAntiAlias(false);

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
        zombies.clear();
        resources.clear();

        for (int i = 0; i < 24; i++) {
            float rx = random.nextInt(440) - 220;
            float ry = random.nextInt(280) - 140;
            if (Math.hypot(rx, ry) < 28) rx += 40;
            resources.add(new Resource(rx, ry, i % 2));
        }
        for (int i = 0; i < 6; i++) {
            spawnZombieNearPlayer(70f, 170f);
        }
    }

    private void spawnZombieNearPlayer(float minDist, float maxDist) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        float dist = minDist + random.nextFloat() * (maxDist - minDist);
        float zx = px + (float) (Math.cos(angle) * dist);
        float zy = py + (float) (Math.sin(angle) * dist);
        zombies.add(new Zombie(zx, zy, random.nextFloat() * 10f));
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

        updateGame(dt);

        float worldScale = h / VIRTUAL_HEIGHT;
        float viewW = w / worldScale;
        float viewH = VIRTUAL_HEIGHT;
        cameraX = px - viewW / 2f;
        cameraY = py - viewH / 2f;

        c.drawColor(0xff678d44);

        c.save();
        c.scale(worldScale, worldScale);

        drawGround(c, viewW, viewH);
        prepareAndDrawEntities(c, viewW, viewH);

        c.restore();

        drawHud(c, w, h);

        postInvalidateOnAnimation();
    }

    private void updateGame(float dt) {
        if (health <= 0) return;

        // Player movement
        if (moving) {
            float moveX = joyX * 58f * dt;
            float moveY = joyY * 58f * dt;
            px += moveX;
            py += moveY;
            if (Math.abs(joyX) > 0.08f) facingRight = joyX >= 0;
            walkCycle += dt * 9f;
            resolveTreeCollisions();
        } else {
            walkCycle = 0f;
        }

        if (swingTimer > 0f) {
            swingTimer = Math.max(0f, swingTimer - dt);
        }

        // Collect resources
        for (int i = resources.size() - 1; i >= 0; i--) {
            Resource r = resources.get(i);
            if (Math.hypot(r.x - px, r.y - py) < 13f) {
                if (r.type == 0) wood++;
                else stone++;
                resources.remove(i);
            }
        }

        // Keep resources stocked nearby
        if (resources.size() < 22) {
            double ang = random.nextDouble() * Math.PI * 2.0;
            float dist = 120f + random.nextFloat() * 140f;
            resources.add(new Resource(
                    px + (float) Math.cos(ang) * dist,
                    py + (float) Math.sin(ang) * dist,
                    random.nextInt(2)
            ));
        }

        // Survival drain
        survivalTimer += dt;
        if (survivalTimer >= 1.0f) {
            survivalTimer -= 1.0f;
            hunger = Math.max(0, hunger - 1);
            thirst = Math.max(0, thirst - 2);
            if (hunger == 0 || thirst == 0) {
                health = Math.max(0, health - 1);
            }
        }

        // Zombies chase player
        int aliveCount = 0;
        for (int i = zombies.size() - 1; i >= 0; i--) {
            Zombie z = zombies.get(i);
            if (!z.alive) {
                zombies.remove(i);
                continue;
            }
            aliveCount++;
            if (z.hitCooldown > 0f) z.hitCooldown -= dt;

            float dx = px - z.x;
            float dy = py - z.y;
            float d = (float) Math.hypot(dx, dy);
            if (Math.abs(dx) > 1f) z.facingRight = dx >= 0;

            if (d > 11f) {
                z.x += (dx / d) * 20f * dt;
                z.y += (dy / d) * 20f * dt;
            } else if (z.hitCooldown <= 0f) {
                health = Math.max(0, health - 5);
                z.hitCooldown = 0.85f;
            }

            // Despawn far-away zombies so active ones stay near the player
            if (d > 340f) {
                z.alive = false;
            }
        }

        spawnTimer += dt;
        if (aliveCount < 9 && spawnTimer >= 2.2f) {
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

    private static int cellHash(int tx, int ty) {
        return Math.abs((tx * 73856093) ^ (ty * 19349663) ^ 0x5bd1e995);
    }

    private static boolean hasTreeAtCell(int tx, int ty, int hash) {
        if (Math.abs(tx) <= 1 && Math.abs(ty) <= 1) return false; // keep spawn clear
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
                else if (mod == 22) variant = 4; // dirt patch
                else variant = 5; // wildflowers

                Bitmap tileBmp = grassTiles[variant];
                srcRect.set(0, 0, tileBmp.getWidth(), tileBmp.getHeight());
                float x = tx * tile - cameraX;
                float y = ty * tile - cameraY;
                dstRect.set(x, y, x + tile, y + tile);
                c.drawBitmap(tileBmp, srcRect, dstRect, spritePaint);
            }
        }
    }

    private void prepareAndDrawEntities(Canvas c, float viewW, float viewH) {
        drawList.clear();

        // 1. Procedural forest trees visible on screen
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
                boolean isOak = ((hash >> 9) % 3) == 0;
                Bitmap bmp = isOak ? oakTreeBmp : pineTreeBmp;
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
                item.shadowRx = 6.5f;
                item.shadowRy = 2.5f;
                drawList.add(item);
            }
        }

        // 2. Collectible logs and rocks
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

        // 3. Zombies
        for (Zombie z : zombies) {
            if (!z.alive) continue;
            float sx = z.x - cameraX;
            float sy = z.y - cameraY;
            if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
            int frame = ((int) (walkCycle + z.animOffset)) % 2;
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
            drawList.add(item);
        }

        // 4. Player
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
        drawList.add(pItem);

        // Sort everything top-to-bottom by foot Y
        Collections.sort(drawList, ySorter);

        // Pass 1: ground shadows
        for (DrawItem item : drawList) {
            dstRect.set(
                    item.shadowX - item.shadowRx,
                    item.shadowY - item.shadowRy,
                    item.shadowX + item.shadowRx,
                    item.shadowY + item.shadowRy
            );
            c.drawOval(dstRect, shadowPaint);
        }

        // Pass 2: sprites (plus player's baseball bat)
        for (DrawItem item : drawList) {
            srcRect.set(0, 0, item.bmp.getWidth(), item.bmp.getHeight());
            dstRect.set(item.drawX, item.drawY, item.drawX + item.drawW, item.drawY + item.drawH);
            c.drawBitmap(item.bmp, srcRect, dstRect, spritePaint);

            if (item.isPlayer) {
                drawPlayerBat(c, px - cameraX, py - cameraY - 6f);
            }
        }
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

        // Wooden baseball bat with dark pixel outline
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

        // Outer border + dark slate HUD panel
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

        // Top resource counters & instructions with drop shadow
        float textX = pad + panelW + 14f * dp;
        uiPaint.setTextSize(13f * dp);
        drawShadowText(c, "Wood: " + wood + "   Stone: " + stone + "   Kills: " + kills, textX, pad + 16f * dp, dp);

        uiPaint.setTextSize(11.5f * dp);
        drawShadowText(c, "Move: hold left side   Attack: tap right side   Collect: walk near resources",
                textX, pad + 35f * dp, dp);

        if (health <= 0) {
            uiPaint.setColor(0x99000000);
            c.drawRect(0, 0, w, h, uiPaint);
            uiPaint.setTextSize(28f * dp);
            uiPaint.setTextAlign(Paint.Align.CENTER);
            drawShadowText(c, "YOU DIED", w / 2f, h / 2f - 10f * dp, dp);
            uiPaint.setTextSize(15f * dp);
            drawShadowText(c, "Tap anywhere to restart", w / 2f, h / 2f + 20f * dp, dp);
            uiPaint.setTextAlign(Paint.Align.LEFT);
        }
    }

    private void drawShadowText(Canvas c, String text, float x, float y, float dp) {
        uiPaint.setColor(0xbb000000);
        c.drawText(text, x + 1.2f * dp, y + 1.2f * dp, uiPaint);
        uiPaint.setColor(0xffffffff);
        c.drawText(text, x, y, uiPaint);
    }

    private void drawStatusBar(Canvas c, float dp, String label, Bitmap icon, int value, int color, int highlight, float x, float y) {
        uiPaint.setTextSize(10.5f * dp);
        uiPaint.setColor(0xffffffff);
        c.drawText(label, x, y, uiPaint);

        // Pixel icon
        float iconSize = 13f * dp;
        float iconX = x + 52f * dp;
        float iconY = y - 10.5f * dp;
        srcRect.set(0, 0, icon.getWidth(), icon.getHeight());
        dstRect.set(iconX, iconY, iconX + iconSize, iconY + iconSize);
        c.drawBitmap(icon, srcRect, dstRect, spritePaint);

        // Bar track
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

        if (health <= 0) {
            if (action == MotionEvent.ACTION_DOWN) {
                resetWorld();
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

        Zombie closest = null;
        float bestDist = 30f;
        for (Zombie z : zombies) {
            if (!z.alive) continue;
            float d = (float) Math.hypot(z.x - px, z.y - py);
            if (d < bestDist) {
                bestDist = d;
                closest = z;
            }
        }
        if (closest != null) {
            closest.alive = false;
            kills++;
        }
    }

    // -------------------------------------------------------------------------
    // Procedural Pixel-Art Sprite Builder
    // -------------------------------------------------------------------------

    private void buildSprites() {
        buildGrassTiles();

        // Pine tree (20x28)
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
                0xff1c2d19, // k dark outline
                0xff275229, // D deep shadow green
                0xff4f8f45, // L highlight green
                0xff376e36, // G mid green
                0xff5b3a22, // b dark bark
                0xff7c4f2f  // B light bark
        });

        // Oak / leafy tree (20x24)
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

        // Wood log (10x12)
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
                0xff26170d, // outline
                0xff643d22, // dark bark
                0xff8a5733, // mid bark
                0xffd6a669  // cut wood end
        });

        // Stone boulder (12x10)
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
                0xff23282e, // outline
                0xff5c646b, // shadow stone
                0xff838c94, // mid stone
                0xffb3bcc4  // highlight stone
        });

        // Player right walk frames (14x18)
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
                0xff1c1816, // k outline
                0xff7c4b2a, // H hair
                0xff5b351c, // h dark hair
                0xffe8b78f, // S skin
                0xff1f1f24, // K eye
                0xff326fc4, // B blue shirt
                0xff224e8f, // b shirt shadow
                0xff2e3440, // P pants
                0xff543622  // R boots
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

        // Zombie right walk frames (14x18)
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
                0xff1a1f18, // k outline
                0xff88a67e, // G zombie skin
                0xff6b8763, // g skin shadow
                0xff1d231b, // K eyes
                0xff8a3638, // R tattered red outfit
                0xff612325, // r outfit shadow
                0xff3e393d, // P dark pants
                0xff2c2627  // d boots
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

        // HUD Icons (9x9)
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
                // Grass tufts
                drawTuft(bmp, 3, 5);
                drawTuft(bmp, 10, 11);
            } else if (v == 3) {
                drawTuft(bmp, 6, 8);
            } else if (v == 4) {
                // Subtle dirt patch
                int[] dx = {5, 6, 7, 8, 4, 5, 6, 7, 8, 9, 5, 6, 7, 8};
                int[] dy = {6, 6, 6, 6, 7, 7, 7, 7, 7, 7, 8, 8, 8, 8};
                for (int i = 0; i < dx.length; i++) {
                    bmp.setPixel(dx[i], dy[i], (i % 3 == 0) ? 0xff7d7042 : 0xff8a7c4b);
                }
            } else if (v == 5) {
                // Tiny wildflowers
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
