package com.survivalcraft.game;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class GameView extends View {

  private static final float VIRTUAL_HEIGHT = 270f;
  private static final int STATE_MENU = 0, STATE_PLAYING = 1;

  private final GameAssets assets = new GameAssets();
  private final GameHud hud = new GameHud();
  private final GameWorld world;
  private final Paint spritePaint = new Paint(), flashPaint = new Paint(), hurtPaint = new Paint();
  private final Paint uiPaint = new Paint(Paint.ANTI_ALIAS_FLAG), shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final ArrayList<DrawItem> drawList = new ArrayList<>();
  private final Rect srcRect = new Rect();
  private final RectF dstRect = new RectF();

  private volatile int gameState = STATE_MENU;
  private float menuPanTime = 0f, cameraX = 0f, cameraY = 0f;
  private boolean settingsOpen = false, craftOpen = false;
  private int draggingSlider = 0, movePointerId = -1;
  private float joyX = 0f, joyY = 0f;
  private boolean moving = false;
  private long lastFrameNs = 0L;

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
    world = new GameWorld(c.getSharedPreferences("survivalcraft_prefs", Context.MODE_PRIVATE));
    spritePaint.setFilterBitmap(false); spritePaint.setDither(false); spritePaint.setAntiAlias(false);
    flashPaint.setFilterBitmap(false); flashPaint.setColorFilter(new PorterDuffColorFilter(0xffffffff, PorterDuff.Mode.SRC_ATOP));
    hurtPaint.setFilterBitmap(false); hurtPaint.setColorFilter(new PorterDuffColorFilter(0xffff3b3b, PorterDuff.Mode.SRC_ATOP));
    shadowPaint.setColor(0x45000000);
    uiPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
    world.reset();
  }

  @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); assets.viewVisible = (getVisibility() == VISIBLE); assets.startAudio(); }
  @Override protected void onDetachedFromWindow() { assets.stopAudio(); super.onDetachedFromWindow(); }
  @Override protected void onWindowVisibilityChanged(int v) { super.onWindowVisibilityChanged(v); assets.viewVisible = (v == VISIBLE); }

  @Override protected void onDraw(Canvas c) {
    super.onDraw(c);
    int w = getWidth(), h = getHeight();
    if (w <= 0 || h <= 0) return;
    long nowNs = System.nanoTime();
    float dt = (lastFrameNs == 0L) ? 0.016f : (nowNs - lastFrameNs) / 1_000_000_000f;
    lastFrameNs = nowNs;
    if (dt > 0.05f) dt = 0.05f;

    float dp = getResources().getDisplayMetrics().density;
    float rSafe = hud.getRightSafeMargin(this, dp);
    float worldScale = h / VIRTUAL_HEIGHT, viewW = w / worldScale, viewH = VIRTUAL_HEIGHT;
    assets.inMenu = (gameState == STATE_MENU);
    assets.playerAlive = (world.health > 0);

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
      hud.drawStartScreen(c, w, h, dp, rSafe, assets, world.bestKills);
      if (settingsOpen) hud.drawSettingsModal(c, w, h, dp, assets);
    } else {
      if (!settingsOpen && !craftOpen) world.update(dt, moving, joyX, joyY, assets);
      float sx = (world.shakeTimer > 0f) ? (world.random.nextFloat() * 2f - 1f) * world.shakeIntensity : 0f;
      float sy = (world.shakeTimer > 0f) ? (world.random.nextFloat() * 2f - 1f) * world.shakeIntensity : 0f;
      cameraX = world.px - viewW / 2f + sx; cameraY = world.py - viewH / 2f + sy;

      c.drawColor(0xff678d44);
      c.save(); c.scale(worldScale, worldScale);
      drawGround(c, viewW, viewH);
      prepareAndDrawEntities(c, viewW, viewH);
      drawBolts(c);
      if (world.buildMode && world.health > 0) drawBuildPreview(c);
      drawFloatingTexts(c);
      c.restore();

      drawDayNightOverlay(c, worldScale, viewW, viewH);
      if (world.playerHurtFlash > 0f) c.drawColor(((int) (Math.min(1f, world.playerHurtFlash / 0.25f) * 85f) << 24) | 0xff2222);

      hud.drawHud(c, dp, assets, world.health, world.hunger, world.thirst, world.wood, world.stone, world.kills, world.bestKills, world.hintFadeTimer);
      hud.beginMinimap(c, w, dp, rSafe, assets);
      drawMinimapDots(c, dp);
      hud.endMinimap(c, dp);
      hud.drawBottomButtons(c, w, h, dp, rSafe, world.buildMode);
      if (world.buildMode && world.health > 0)
        hud.drawBuildToolbar(c, h, dp, assets, world.selectedStructure, world.wood, world.stone, GameWorld.COST_W, GameWorld.COST_S);

      if (world.health <= 0) hud.drawGameOver(c, w, h, dp, world.kills, world.bestKills, world.newBestThisRun, world.survivalSeconds, world.wood, world.stone);
      else if (settingsOpen) hud.drawSettingsModal(c, w, h, dp, assets);
      else if (craftOpen) hud.drawCraftModal(c, w, h, dp, world.wood, world.stone, world.batLevel, world.reachLevel, world.health, world.hunger, world.thirst);
    }
    postInvalidateOnAnimation();
  }

  private void drawGround(Canvas c, float viewW, float viewH) {
    int tile = 16, sX = (int) Math.floor(cameraX / tile) - 1, eX = sX + (int) Math.ceil(viewW / tile) + 3;
    int sY = (int) Math.floor(cameraY / tile) - 1, eY = sY + (int) Math.ceil(viewH / tile) + 3;
    for (int tx = sX; tx < eX; tx++) for (int ty = sY; ty < eY; ty++) {
      Bitmap b;
      if (GameCity.isCityTile(tx, ty)) {
        int lx = (tx + 8) & 15, ly = (ty + 8) & 15;
        if (GameCity.isCityRoad(lx, ly)) b = ((lx == 6 && ly % 2 == 0) || (ly == 7 && tx % 2 == 0)) ? assets.roadTiles[1] : assets.roadTiles[0];
        else if (GameCity.isCitySidewalk(lx, ly)) b = assets.sidewalkBmp;
        else b = assets.grassTiles[(GameCity.cellHash(tx, ty) % 3 == 0) ? 4 : 1];
      } else {
        int m = GameCity.cellHash(tx, ty) % 24;
        b = assets.grassTiles[(m < 10) ? 0 : (m < 16 ? 1 : (m < 20 ? 2 : (m < 22 ? 3 : (m == 22 ? 4 : 5))))];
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
      int hash = GameCity.cellHash(tx, ty);
      if (!GameCity.hasTreeAtCell(tx, ty, hash)) continue;
      float wX = tx * cell + 12 + (hash % 24), wY = ty * cell + 12 + ((hash >> 5) % 24);
      boolean chop = world.choppedTrees.containsKey(GameCity.gridKey(tx, ty));
      Bitmap bmp = chop ? assets.stumpBmp : (((hash >> 9) % 3) == 0 ? assets.oakTreeBmp : assets.pineTreeBmp);
      addSpriteItem(bmp, wY, wX - cameraX, wY - cameraY, chop ? 4.5f : 6.5f, chop ? 1.8f : 2.5f, false, false);
    }
  }

  private void collectVisibleCityProps(float viewW, float viewH) {
    float g = GameWorld.GRID_SIZE;
    int sX = (int) Math.floor((cameraX - 24) / g), eX = (int) Math.floor((cameraX + viewW + 24) / g);
    int sY = (int) Math.floor((cameraY - 24) / g), eY = (int) Math.floor((cameraY + viewH + 32) / g);
    for (int gx = sX; gx <= eX; gx++) for (int gy = sY; gy <= eY; gy++) {
      if (!GameCity.isCityTile(gx, gy)) continue;
      float sx = gx * g - cameraX, sy = gy * g - cameraY, wY = (gy + 1f) * g;
      if (GameCity.isCityBuildingTile(gx, gy)) {
        DrawItem it = new DrawItem();
        it.bmp = assets.ruinWallBmp; it.sortY = wY; it.drawW = it.bmp.getWidth(); it.drawH = it.bmp.getHeight();
        it.drawX = sx; it.drawY = wY - it.drawH - cameraY; it.drawShadow = false; drawList.add(it);
      } else if (GameCity.isWreckedCarTile(gx, gy)) addSpriteItem(assets.wreckedCarBmp, wY - 1f, sx + 8f, sy + 14f, 8f, 3f, false, false);
      else if (GameCity.isStreetlampTile(gx, gy)) addSpriteItem(assets.streetlampBmp, wY - 2f, sx + 8f, sy + 13f, 3f, 1.5f, false, false);
      else if (GameCity.isRubbleTile(gx, gy)) addSpriteItem(assets.rubbleBmp, wY - 2f, sx + 8f, sy + 13f, 6f, 2.2f, false, false);
    }
  }

  private void prepareAndDrawEntities(Canvas c, float viewW, float viewH) {
    float g = GameWorld.GRID_SIZE;
    for (GameWorld.Pond p : world.ponds) {
      float sx = p.x - cameraX, sy = p.y - cameraY;
      if (sx < -30 || sx > viewW + 30 || sy < -30 || sy > viewH + 30) continue;
      Bitmap b = (p.sipsLeft > 0) ? assets.pondFullBmp : assets.pondDryBmp;
      srcRect.set(0, 0, b.getWidth(), b.getHeight());
      dstRect.set(sx - b.getWidth() / 2f, sy - b.getHeight() / 2f, sx + b.getWidth() / 2f, sy + b.getHeight() / 2f);
      c.drawBitmap(b, srcRect, dstRect, spritePaint);
    }
    for (GameWorld.Structure st : world.structures.values()) {
      if (st.type != GameWorld.ST_SPIKE) continue;
      float sx = st.gx * g - cameraX, sy = st.gy * g - cameraY;
      if (sx < -20 || sx > viewW + 20 || sy < -20 || sy > viewH + 20) continue;
      srcRect.set(0, 0, assets.spikeTrapBmp.getWidth(), assets.spikeTrapBmp.getHeight());
      dstRect.set(sx, sy, sx + g, sy + g);
      c.drawBitmap(assets.spikeTrapBmp, srcRect, dstRect, spritePaint);
    }

    drawList.clear();
    collectVisibleTrees(viewW, viewH);
    collectVisibleCityProps(viewW, viewH);

    int fireFr = ((int) (world.survivalSeconds * 7f)) % 2;
    for (GameWorld.Structure st : world.structures.values()) {
      if (st.type == GameWorld.ST_SPIKE) continue;
      float wX = (st.gx + 0.5f) * g, wY = (st.gy + 1f) * g, sx = st.gx * g - cameraX;
      if (sx < -24 || sx > viewW + 24 || wY - cameraY < -24 || wY - cameraY > viewH + 40) continue;
      Bitmap b = (st.type == GameWorld.ST_WOOD) ? assets.woodWallBmp : (st.type == GameWorld.ST_STONE ? assets.stoneWallBmp :
          (st.type == GameWorld.ST_TOWER ? assets.towerBmp : (st.type == GameWorld.ST_GATE
              ? (Math.hypot(world.px - wX, world.py - (st.gy + 0.5f) * g) < 22f ? assets.gateOpenBmp : assets.gateClosedBmp)
              : assets.campfireBmps[fireFr])));
      DrawItem it = new DrawItem();
      it.bmp = b; it.sortY = wY; it.drawW = b.getWidth(); it.drawH = b.getHeight();
      it.drawX = sx; it.drawY = wY - b.getHeight() - cameraY;
      it.drawShadow = (st.type == GameWorld.ST_FIRE || st.type == GameWorld.ST_TOWER);
      it.shadowX = wX - cameraX; it.shadowY = wY - 2f - cameraY; it.shadowRx = 6f; it.shadowRy = 2.5f;
      drawList.add(it);
    }

    for (GameWorld.BerryBush b : world.berryBushes) {
      float sx = b.x - cameraX, sy = b.y - cameraY;
      if (sx >= -24 && sx <= viewW + 24 && sy >= -24 && sy <= viewH + 24)
        addSpriteItem(b.ripe ? assets.berryBushRipeBmp : assets.berryBushBareBmp, b.y, sx, sy, 6f, 2.2f, false, false);
    }
    for (GameWorld.Resource r : world.resources) {
      float sx = r.x - cameraX, sy = r.y - cameraY;
      if (sx >= -24 && sx <= viewW + 24 && sy >= -24 && sy <= viewH + 24)
        addSpriteItem(r.type == 0 ? assets.logBmp : assets.rockBmp, r.y, sx, sy, r.type == 0 ? 4.5f : 5.5f, 2f, false, false);
    }
    for (GameWorld.FoodDrop fd : world.foodDrops) {
      float sx = fd.x - cameraX, sy = fd.y - cameraY;
      if (sx >= -24 && sx <= viewW + 24 && sy >= -24 && sy <= viewH + 24)
        addSpriteItem(assets.foodDropBmp, fd.y, sx, sy, 3.5f, 1.5f, false, false);
    }
    for (GameWorld.Zombie z : world.zombies) {
      if (!z.alive) continue;
      float sx = z.x - cameraX, sy = z.y - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      float spdM = (Math.hypot(world.px - z.x, world.py - z.y) < 175f) ? (z.variant == 1 ? 2.1f : 1.5f) : 0.7f;
      int fr = ((int) (world.survivalSeconds * 6f * spdM + z.animOffset)) % 2;
      addSpriteItem(z.facingRight ? assets.zombieRight[z.variant][fr] : assets.zombieLeft[z.variant][fr],
          z.y, sx, sy, z.variant == 2 ? 6f : 5f, 2f, z.hitFlash > 0f, false);
    }

    int pFr = moving ? (((int) world.walkCycle) % 2) : 0;
    addSpriteItem(world.facingRight ? assets.playerRight[pFr] : assets.playerLeft[pFr],
        world.py, world.px - cameraX, world.py - cameraY, 5f, 2f, false, world.playerHurtFlash > 0f).isPlayer = true;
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
      c.drawBitmap(it.bmp, srcRect, dstRect, it.flashWhite ? flashPaint : (it.flashRed ? hurtPaint : spritePaint));
      if (it.isPlayer) drawPlayerBat(c, world.px - cameraX, world.py - cameraY - 6f);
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
    for (GameWorld.TowerBolt b : world.bolts) {
      float sx = b.x - cameraX, sy = b.y - cameraY;
      uiPaint.setColor(0xff20160c); c.drawCircle(sx, sy, 2.2f, uiPaint);
      uiPaint.setColor(0xffffe27a); c.drawCircle(sx, sy, 1.4f, uiPaint);
    }
  }

  private void drawBuildPreview(Canvas c) {
    int[] t = world.getPreviewGridTarget();
    float g = GameWorld.GRID_SIZE, sx = t[0] * g - cameraX, sy = t[1] * g - cameraY;
    boolean ok = world.isPlacementValid(t[0], t[1]) && world.wood >= GameWorld.COST_W[world.selectedStructure] && world.stone >= GameWorld.COST_S[world.selectedStructure];
    uiPaint.setColor(ok ? 0x5544ff55 : 0x55ff4444); c.drawRect(sx, sy, sx + g, sy + g, uiPaint);
    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.2f);
    uiPaint.setColor(ok ? 0xff77ff77 : 0xffff6666); c.drawRect(sx, sy, sx + g, sy + g, uiPaint);
    uiPaint.setStyle(Paint.Style.FILL);
  }

  private void drawFloatingTexts(Canvas c) {
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(6.5f);
    for (GameWorld.FloatingText ft : world.floatingTexts) {
      float sx = ft.x - cameraX, sy = ft.y - cameraY;
      int a = (int) (Math.min(1f, ft.timer / 0.45f) * 255f);
      uiPaint.setColor(a << 24); c.drawText(ft.text, sx + 0.5f, sy + 0.5f, uiPaint);
      uiPaint.setColor((a << 24) | (ft.color & 0x00ffffff)); c.drawText(ft.text, sx, sy, uiPaint);
    }
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private void drawPlayerBat(Canvas c, float hX, float hY) {
    if (world.swingTimer > 0f) {
      float prog = 1f - (world.swingTimer / GameWorld.SWING_DURATION), r = 13f + (world.reachLevel - 1) * 3f;
      uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(2.6f);
      uiPaint.setColor(((int) ((1f - prog) * 180f) << 24) | 0xfff5d4);
      c.drawArc(new RectF(hX - r, hY - r, hX + r, hY + r), world.facingRight ? -80f : 100f,
          (world.facingRight ? 155f : -155f) * Math.min(1f, prog * 1.4f), false, uiPaint);
      uiPaint.setStyle(Paint.Style.FILL);
    }
    c.save();
    float offX = world.facingRight ? 4.5f : -4.5f;
    float ang = (world.swingTimer > 0f)
        ? (world.facingRight ? (-95f + (1f - world.swingTimer / GameWorld.SWING_DURATION) * 170f)
            : (275f - (1f - world.swingTimer / GameWorld.SWING_DURATION) * 170f))
        : (world.facingRight ? -35f : 215f);
    c.translate(hX + offX, hY); c.rotate(ang);
    uiPaint.setColor(0xff23160c); c.drawRoundRect(new RectF(-1.5f, -10.5f, 2.5f, 1.5f), 1.5f, 1.5f, uiPaint);
    uiPaint.setColor(world.batLevel >= 2 ? 0xff7e8a99 : 0xff9c6334); c.drawRoundRect(new RectF(-0.8f, -9.8f, 1.8f, 0.8f), 1f, 1f, uiPaint);
    uiPaint.setColor(world.batLevel >= 3 ? 0xffffd859 : 0xffc2844b); c.drawRect(-0.5f, -9f, 0.8f, -3f, uiPaint);
    c.restore();
  }

  private void drawDayNightOverlay(Canvas c, float worldScale, float viewW, float viewH) {
    float dt = world.dayTime; int tint = 0;
    if (dt >= 0.55f && dt < 0.68f) tint = ((int) (((dt - 0.55f) / 0.13f) * 42f) << 24) | 0xc86428;
    else if (dt >= 0.68f && dt < 0.88f) tint = ((int) (35f + Math.sin(((dt - 0.68f) / 0.20f) * Math.PI) * 48f) << 24) | 0x0b1738;
    else if (dt >= 0.88f) tint = ((int) ((1f - (dt - 0.88f) / 0.12f) * 35f) << 24) | 0x1a284a;
    if (tint != 0) c.drawColor(tint);
    if (dt >= 0.55f) {
      float g = GameWorld.GRID_SIZE;
      for (GameWorld.Structure st : world.structures.values()) if (st.type == GameWorld.ST_FIRE) {
        float cx = ((st.gx + 0.5f) * g - cameraX) * worldScale, cy = ((st.gy + 0.5f) * g - cameraY) * worldScale;
        uiPaint.setColor(0x28ffb84d); c.drawCircle(cx, cy, 42f * worldScale, uiPaint);
      }
      int sX = (int) Math.floor(cameraX / g) - 1, eX = sX + (int) Math.ceil(viewW / g) + 3;
      int sY = (int) Math.floor(cameraY / g) - 1, eY = sY + (int) Math.ceil(viewH / g) + 3;
      for (int gx = sX; gx <= eX; gx++) for (int gy = sY; gy <= eY; gy++)
        if (GameCity.isStreetlampTile(gx, gy) && GameCity.cellHash(gx, gy) % 4 != 0) {
          uiPaint.setColor(0x20ffd980);
          c.drawCircle(((gx + 0.5f) * g - cameraX) * worldScale, (gy * g - cameraY) * worldScale, 26f * worldScale, uiPaint);
        }
    }
  }

  private void drawMinimapDots(Canvas c, float dp) {
    RectF r = hud.minimapRect;
    float rng = 260f, cx = r.centerX(), cy = r.centerY(), sc = (r.width() / 2f) / rng, g = GameWorld.GRID_SIZE;
    int gsX = (int) Math.floor((world.px - rng) / g), geX = (int) Math.floor((world.px + rng) / g);
    int gsY = (int) Math.floor((world.py - rng) / g), geY = (int) Math.floor((world.py + rng) / g);
    float gs = Math.max(1.2f * dp, g * sc);
    for (int gx = gsX; gx <= geX; gx++) for (int gy = gsY; gy <= geY; gy++) {
      if (!GameCity.isCityTile(gx, gy)) continue;
      int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
      if (!GameCity.isCityBuildingTile(gx, gy) && !GameCity.isCityRoad(lx, ly)) continue;
      uiPaint.setColor(GameCity.isCityBuildingTile(gx, gy) ? 0xff6b727d : 0xff3b4048);
      float mx = cx + ((gx + 0.5f) * g - world.px) * sc, my = cy + ((gy + 0.5f) * g - world.py) * sc;
      c.drawRect(mx - gs * 0.5f, my - gs * 0.5f, mx + gs * 0.5f, my + gs * 0.5f, uiPaint);
    }
    uiPaint.setColor(0x20ffffff); c.drawLine(cx, r.top, cx, r.bottom, uiPaint); c.drawLine(r.left, cy, r.right, cy, uiPaint);
    int cell = 48, sX = (int) Math.floor((world.px - rng) / cell), eX = (int) Math.floor((world.px + rng) / cell);
    int sY = (int) Math.floor((world.py - rng) / cell), eY = (int) Math.floor((world.py + rng) / cell);
    uiPaint.setColor(0xff4a8f43);
    for (int tx = sX; tx <= eX; tx++) for (int ty = sY; ty <= eY; ty++) {
      int hash = GameCity.cellHash(tx, ty);
      if (!GameCity.hasTreeAtCell(tx, ty, hash) || world.choppedTrees.containsKey(GameCity.gridKey(tx, ty))) continue;
      c.drawCircle(cx + (tx * cell + 12 + (hash % 24) - world.px) * sc, cy + (ty * cell + 12 + ((hash >> 5) % 24) - world.py) * sc, 1.6f * dp, uiPaint);
    }
    for (GameWorld.Structure st : world.structures.values()) {
      float dx = (st.gx + 0.5f) * g - world.px, dy = (st.gy + 0.5f) * g - world.py;
      if (Math.abs(dx) > rng || Math.abs(dy) > rng) continue;
      uiPaint.setColor(st.type == GameWorld.ST_FIRE ? 0xffffd24d : (st.type == GameWorld.ST_GATE ? 0xff80ffea : (st.type == GameWorld.ST_TOWER ? 0xffff77ff : 0xffc78a4e)));
      float hs = 1.7f * dp; c.drawRect(cx + dx * sc - hs, cy + dy * sc - hs, cx + dx * sc + hs, cy + dy * sc + hs, uiPaint);
    }
    for (GameWorld.Pond p : world.ponds) {
      float dx = p.x - world.px, dy = p.y - world.py;
      if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) { uiPaint.setColor(p.sipsLeft > 0 ? 0xff38b6ff : 0xff6e624d); c.drawCircle(cx + dx * sc, cy + dy * sc, 2.5f * dp, uiPaint); }
    }
    uiPaint.setColor(0xffff9f43);
    for (GameWorld.BerryBush b : world.berryBushes) if (b.ripe) { float dx = b.x - world.px, dy = b.y - world.py; if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) c.drawCircle(cx + dx * sc, cy + dy * sc, 1.9f * dp, uiPaint); }
    for (GameWorld.Resource res : world.resources) { float dx = res.x - world.px, dy = res.y - world.py; if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) { uiPaint.setColor(res.type == 0 ? 0xffd6a669 : 0xffb8c2cc); c.drawRect(cx + dx * sc - 1.2f * dp, cy + dy * sc - 1.2f * dp, cx + dx * sc + 1.2f * dp, cy + dy * sc + 1.2f * dp, uiPaint); } }
    for (GameWorld.Zombie z : world.zombies) if (z.alive) { float dx = z.x - world.px, dy = z.y - world.py; if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) { uiPaint.setColor(z.variant == 2 ? 0xffc832ff : (z.variant == 1 ? 0xffff8833 : 0xffff4242)); c.drawCircle(cx + dx * sc, cy + dy * sc, (z.variant == 2 ? 2.6f : 2.0f) * dp, uiPaint); } }
    uiPaint.setColor(0xffffffff); c.drawCircle(cx, cy, 3f * dp, uiPaint);
    uiPaint.setColor(0xff389bff); c.drawCircle(cx, cy, 2f * dp, uiPaint);
  }

  @Override public boolean onTouchEvent(MotionEvent e) {
    int action = e.getActionMasked(), idx = e.getActionIndex(), pid = e.getPointerId(idx);
    float tx = e.getX(idx), ty = e.getY(idx);
    if (settingsOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (hud.musicSliderRect.contains(tx, ty)) { draggingSlider = 1; assets.musicMuted = false; assets.musicVolume = clamp01((tx - hud.musicSliderRect.left) / hud.musicSliderRect.width()); }
        else if (hud.sfxSliderRect.contains(tx, ty)) { draggingSlider = 2; assets.sfxVolume = clamp01((tx - hud.sfxSliderRect.left) / hud.sfxSliderRect.width()); }
        else if (hud.muteToggleRect.contains(tx, ty)) assets.musicMuted = !assets.musicMuted;
        else if (hud.trackPrevRect.contains(tx, ty)) assets.currentTrack = (assets.currentTrack + GameAssets.TRACK_NAMES.length - 1) % GameAssets.TRACK_NAMES.length;
        else if (hud.trackNextRect.contains(tx, ty)) assets.currentTrack = (assets.currentTrack + 1) % GameAssets.TRACK_NAMES.length;
        else if (hud.autoCycleRect.contains(tx, ty)) assets.autoCycle = !assets.autoCycle;
        else if (hud.modalCloseRect.contains(tx, ty) || !hud.modalRect.contains(tx, ty)) settingsOpen = false;
      } else if (action == MotionEvent.ACTION_MOVE) {
        if (draggingSlider == 1) assets.musicVolume = clamp01((e.getX() - hud.musicSliderRect.left) / hud.musicSliderRect.width());
        else if (draggingSlider == 2) assets.sfxVolume = clamp01((e.getX() - hud.sfxSliderRect.left) / hud.sfxSliderRect.width());
      } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) draggingSlider = 0;
      return true;
    }
    if (craftOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (hud.modalCloseRect.contains(tx, ty) || !hud.modalRect.contains(tx, ty)) { craftOpen = false; return true; }
        for (int i = 0; i < 4; i++) if (hud.craftItemRects[i].contains(tx, ty)) { world.tryCraftUpgrade(i, assets); return true; }
      }
      return true;
    }
    if (gameState == STATE_MENU) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (hud.settingsBtnRect.contains(tx, ty)) settingsOpen = true;
        else if (hud.playBtnRect.contains(tx, ty)) { world.reset(); gameState = STATE_PLAYING; }
      }
      return true;
    }
    if (world.health <= 0) {
      if (action == MotionEvent.ACTION_DOWN) { if (hud.restartBtnRect.contains(tx, ty)) world.reset(); else if (hud.settingsBtnRect.contains(tx, ty)) settingsOpen = true; }
      return true;
    }
    if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
      if (hud.settingsBtnRect.contains(tx, ty)) { settingsOpen = true; moving = false; movePointerId = -1; return true; }
      if (hud.craftBtnRect.contains(tx, ty)) { craftOpen = true; moving = false; movePointerId = -1; return true; }
      if (hud.buildBtnRect.contains(tx, ty)) { world.buildMode = !world.buildMode; return true; }
      if (world.hintFadeTimer > 0f && hud.hintRect.contains(tx, ty)) { world.hintDismissed = true; return true; }
      if (world.buildMode) for (int i = 0; i < 6; i++) if (hud.buildSlotRects[i].contains(tx, ty)) { world.selectedStructure = i; return true; }
      if (tx < getWidth() * 0.45f) {
        if (movePointerId == -1) { movePointerId = pid; updateJoystick(tx, ty); moving = true; }
      } else if (world.buildMode) {
        float wS = getHeight() / VIRTUAL_HEIGHT; world.handleBuildTap(cameraX + tx / wS, cameraY + ty / wS, assets);
      } else world.triggerAttack(assets);
      return true;
    }
    if (action == MotionEvent.ACTION_MOVE && movePointerId != -1) {
      int mIdx = e.findPointerIndex(movePointerId);
      if (mIdx >= 0) updateJoystick(e.getX(mIdx), e.getY(mIdx));
      return true;
    }
    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP || action == MotionEvent.ACTION_CANCEL)
      if (pid == movePointerId || action == MotionEvent.ACTION_CANCEL) { movePointerId = -1; moving = false; joyX = joyY = 0f; }
    return true;
  }

  private static float clamp01(float v) { return Math.max(0f, Math.min(1f, v)); }
  private void updateJoystick(float x, float y) {
    joyX = (x - getWidth() * 0.22f) / (getWidth() * 0.18f);
    joyY = (y - getHeight() * 0.55f) / (getHeight() * 0.35f);
    float len = (float) Math.hypot(joyX, joyY);
    if (len > 1f) { joyX /= len; joyY /= len; }
  }
}
