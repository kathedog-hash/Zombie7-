package com.survivalcraft.game;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import java.util.Locale;

public class GameHud {

  public final Paint spritePaint = new Paint();
  public final Paint uiPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
  public final Rect srcRect = new Rect();
  public final RectF dstRect = new RectF();

  public final RectF playBtnRect = new RectF(), restartBtnRect = new RectF(), settingsBtnRect = new RectF();
  public final RectF buildBtnRect = new RectF(), craftBtnRect = new RectF(), minimapRect = new RectF(), hintRect = new RectF();
  public final Path minimapClip = new Path();
  public final RectF[] buildSlotRects = {new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
  public final RectF modalRect = new RectF(), modalCloseRect = new RectF();
  public final RectF musicSliderRect = new RectF(), sfxSliderRect = new RectF(), muteToggleRect = new RectF();
  public final RectF trackPrevRect = new RectF(), trackNextRect = new RectF(), autoCycleRect = new RectF();
  public final RectF[] craftItemRects = {new RectF(), new RectF(), new RectF(), new RectF()};

  public GameHud() {
    spritePaint.setFilterBitmap(false);
    spritePaint.setDither(false);
    spritePaint.setAntiAlias(false);
    uiPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
  }

  public float getRightSafeMargin(View v, float dp) {
    float insetR = 0f;
    if (Build.VERSION.SDK_INT >= 23) {
      WindowInsets wi = v.getRootWindowInsets();
      if (wi != null) insetR = wi.getSystemWindowInsetRight();
    }
    return Math.max(58f * dp, insetR + 12f * dp);
  }

  public void drawStartScreen(Canvas c, int w, int h, float dp, float rSafe, GameAssets a, int bestKills) {
    uiPaint.setColor(0x7a0c120d); c.drawRect(0, 0, w, h, uiPaint);
    drawSettingsButton(c, dp, a, w - rSafe - 36f * dp, 12f * dp, 36f * dp, 32f * dp);
    float cW = Math.min(w - rSafe - 40f * dp, 430f * dp), cH = Math.min(h - 32f * dp, 265f * dp);
    float cL = (w - rSafe * 0.4f - cW) / 2f, cT = (h - cH) / 2f;
    drawPanelBox(c, dp, new RectF(cL, cT, cL + cW, cT + cH), 0xe8242b36, 0xff4c586e, 9f);
    uiPaint.setTextAlign(Paint.Align.CENTER);
    float midX = cL + cW / 2f;
    uiPaint.setTextSize(26f * dp); drawShadowTextCol(c, "SURVIVALCRAFT", midX, cT + 42f * dp, dp, 0xff8ce06c);
    uiPaint.setTextSize(11.5f * dp);
    drawShadowTextCol(c, bestKills > 0 ? "RUINED CITY UPDATE   •   BEST KILLS: " + bestKills : "RUINED CITY & BASE DEFENSE",
        midX, cT + 62f * dp, dp, 0xffe8c266);
    float sc = 2.9f * dp, sprY = cT + 74f * dp;
    Bitmap pB = a.playerRight[0], zB = a.zombieLeft[0][0];
    srcRect.set(0, 0, pB.getWidth(), pB.getHeight());
    dstRect.set(midX - 48f * dp, sprY, midX - 48f * dp + pB.getWidth() * sc, sprY + pB.getHeight() * sc);
    c.drawBitmap(pB, srcRect, dstRect, spritePaint);
    srcRect.set(0, 0, zB.getWidth(), zB.getHeight());
    dstRect.set(midX + 8f * dp, sprY, midX + 8f * dp + zB.getWidth() * sc, sprY + zB.getHeight() * sc);
    c.drawBitmap(zB, srcRect, dstRect, spritePaint);
    uiPaint.setTextSize(10f * dp);
    drawShadowTextCol(c, "Explore overgrown ruins  •  Build spikes & watchtowers  •  Survive!", midX, cT + 148f * dp, dp, 0xffd5dde8);
    float bW = 180f * dp, bH = 44f * dp;
    playBtnRect.set(midX - bW / 2f, cT + cH - bH - 20f * dp, midX + bW / 2f, cT + cH - 20f * dp);
    drawGreenButton(c, dp, playBtnRect, "PLAY", 18f);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  public void drawGameOver(Canvas c, int w, int h, float dp, int kills, int bestKills, boolean newBest, float sec, int wood, int stone) {
    uiPaint.setColor(0x9a0b0d12); c.drawRect(0, 0, w, h, uiPaint);
    float cW = Math.min(w - 64f * dp, 350f * dp), cH = Math.min(h - 32f * dp, 226f * dp);
    float cL = (w - cW) / 2f, cT = (h - cH) / 2f;
    drawPanelBox(c, dp, new RectF(cL, cT, cL + cW, cT + cH), 0xf0242a35, 0xff5e4348, 9f);
    uiPaint.setTextAlign(Paint.Align.CENTER);
    uiPaint.setTextSize(26f * dp); drawShadowTextCol(c, "GAME OVER", w / 2f, cT + 38f * dp, dp, 0xfff05b5b);
    int s = (int) sec;
    uiPaint.setTextSize(14f * dp);
    drawShadowTextCol(c, String.format(Locale.US, "Kills: %d    •    Survived: %d:%02d", kills, s / 60, s % 60),
        w / 2f, cT + 72f * dp, dp, 0xffffffff);
    uiPaint.setTextSize(12.5f * dp);
    drawShadowTextCol(c, newBest ? "NEW BEST KILLS: " + bestKills + "!" : "Best Kills: " + bestKills + "   •   Wood: " + wood + "  Stone: " + stone,
        w / 2f, cT + 96f * dp, dp, newBest ? 0xffffd859 : 0xffd2dae6);
    float bW = 185f * dp, bH = 44f * dp;
    restartBtnRect.set(w / 2f - bW / 2f, cT + cH - bH - 22f * dp, w / 2f + bW / 2f, cT + cH - 22f * dp);
    drawGreenButton(c, dp, restartBtnRect, "RESTART", 16.5f);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  public void drawSettingsModal(Canvas c, int w, int h, float dp, GameAssets a) {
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
    drawSlider(c, dp, musicSliderRect, a.musicMuted ? 0f : a.musicVolume, 0xff4ea3f5);
    muteToggleRect.set(sX + sW + 10f * dp, mT + 50f * dp, mL + mW - 14f * dp, mT + 74f * dp);
    drawSmallButton(c, dp, muteToggleRect, a.musicMuted ? "MUTED" : "ON", a.musicMuted ? 0xff6e3236 : 0xff366e3d, 10.5f);
    drawShadowText(c, "SFX Vol", rowX, mT + 104f * dp, dp);
    sfxSliderRect.set(sX, mT + 92f * dp, mL + mW - 16f * dp, mT + 108f * dp);
    drawSlider(c, dp, sfxSliderRect, a.sfxVolume, 0xffe6a945);
    drawShadowTextCol(c, "Soft Lo-Fi Track", rowX, mT + 142f * dp, dp, 0xffb8c7db);
    trackPrevRect.set(rowX, mT + 150f * dp, rowX + 38f * dp, mT + 180f * dp);
    trackNextRect.set(mL + mW - 54f * dp, mT + 150f * dp, mL + mW - 16f * dp, mT + 180f * dp);
    drawSmallButton(c, dp, trackPrevRect, "◀", 0xff323b4a, 13f);
    drawSmallButton(c, dp, trackNextRect, "▶", 0xff323b4a, 13f);
    RectF tBox = new RectF(trackPrevRect.right + 8f * dp, mT + 150f * dp, trackNextRect.left - 8f * dp, mT + 180f * dp);
    drawPanelBox(c, dp, tBox, 0xff181d26, 0xff3e485c, 5f);
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(12.5f * dp);
    drawShadowTextCol(c, GameAssets.TRACK_NAMES[a.currentTrack], tBox.centerX(), tBox.centerY() + 4.5f * dp, dp, 0xff9be687);
    uiPaint.setTextAlign(Paint.Align.LEFT);
    autoCycleRect.set(rowX, mT + 194f * dp, mL + mW - 16f * dp, mT + 224f * dp);
    drawSmallButton(c, dp, autoCycleRect, "Auto-Cycle Tracks: " + (a.autoCycle ? "ON" : "OFF"),
        a.autoCycle ? 0xff2f593b : 0xff323a48, 12f);
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(10.5f * dp);
    drawShadowTextCol(c, "Active gameplay is paused while this menu is open", modalRect.centerX(), mT + mH - 14f * dp, dp, 0xff9aa7ba);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  public void drawCraftModal(Canvas c, int w, int h, float dp, int wood, int stone, int batLv, int reachLv, int hp, int hunger, int thirst) {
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
        "Reinforced Bat (Lv." + batLv + (batLv >= 4 ? " MAX)" : ")"),
        "Heavy Swing Reach (Lv." + reachLv + (reachLv >= 3 ? " MAX)" : ")"),
        "Herbal Medkit (+35 Health)", "Survival Ration (+35 Food & Water)"
    };
    String[] descs = {
        "+1 Attack Damage   |   Cost: 4 Wood, 2 Stone",
        "Wider Swing + Knockback   |   Cost: 3 Wood, 3 Stone",
        "Instant Heal   |   Cost: 2 Wood, 1 Stone",
        "Refill Hunger & Thirst   |   Cost: 2 Wood, 2 Stone"
    };
    boolean[] ok = {
        batLv < 4 && wood >= 4 && stone >= 2, reachLv < 3 && wood >= 3 && stone >= 3,
        hp < 100 && wood >= 2 && stone >= 1, (hunger < 100 || thirst < 100) && wood >= 2 && stone >= 2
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

  public void drawHud(Canvas c, float dp, GameAssets a, int hp, int hunger, int thirst, int wood, int stone, int kills, int bestKills, float hintFade) {
    float pad = 10f * dp, pW = 198f * dp, pH = 80f * dp;
    drawPanelBox(c, dp, new RectF(pad, pad, pad + pW, pad + pH), 0xe629303d, 0xff495366, 5f);
    drawStatusBar(c, dp, "HEALTH", a.iconHeart, hp, 0xffd84343, 0xffed6f6f, pad + 10f * dp, pad + 20f * dp);
    drawStatusBar(c, dp, "HUNGER", a.iconHunger, hunger, 0xffe0a332, 0xfff5c458, pad + 10f * dp, pad + 44f * dp);
    drawStatusBar(c, dp, "THIRST", a.iconThirst, thirst, 0xff3b8de5, 0xff6cb1f5, pad + 10f * dp, pad + 68f * dp);

    float tX = pad + pW + 14f * dp;
    uiPaint.setTextSize(13f * dp);
    drawShadowText(c, "Wood: " + wood + "   Stone: " + stone + "   Kills: " + kills
        + (bestKills > 0 ? "   (Best: " + bestKills + ")" : ""), tX, pad + 16f * dp, dp);

    if (hintFade > 0.02f) {
      int ha = (int) (hintFade * 255f);
      uiPaint.setTextSize(9.5f * dp);
      String txt = "Hold left: Move  •  Tap right: Attack  •  Walk near logs/ponds  [✕]";
      hintRect.set(tX - 4f * dp, pad + 22f * dp, tX + uiPaint.measureText(txt) + 6f * dp, pad + 40f * dp);
      uiPaint.setColor((ha << 24) & 0xbb000000); c.drawText(txt, tX + 1f * dp, pad + 34f * dp, uiPaint);
      uiPaint.setColor((ha << 24) | 0x00eef3fa); c.drawText(txt, tX, pad + 33f * dp, uiPaint);
    } else hintRect.set(0, 0, 0, 0);
  }

  public void beginMinimap(Canvas c, int w, float dp, float rSafe, GameAssets a) {
    float sz = 82f * dp, mL = w - sz - rSafe, mT = 10f * dp;
    minimapRect.set(mL, mT, mL + sz, mT + sz);
    drawPanelBox(c, dp, minimapRect, 0xeb20331e, 0xff495366, 5f);
    // Settings gear sits cleanly to the LEFT of the minimap away from phone back/nav buttons
    drawSettingsButton(c, dp, a, mL - 36f * dp, mT, 30f * dp, 28f * dp);
    minimapClip.reset(); minimapClip.addRoundRect(minimapRect, 5f * dp, 5f * dp, Path.Direction.CW);
    c.save(); c.clipPath(minimapClip);
  }

  public void endMinimap(Canvas c, float dp) {
    c.restore();
    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.5f * dp); uiPaint.setColor(0xff495366);
    c.drawRoundRect(minimapRect, 5f * dp, 5f * dp, uiPaint); uiPaint.setStyle(Paint.Style.FILL);
    uiPaint.setTextSize(8f * dp); drawShadowText(c, "MAP", minimapRect.left + 4f * dp, minimapRect.top + 9.5f * dp, dp);
  }

  public void drawBottomButtons(Canvas c, int w, int h, float dp, float rSafe, boolean buildMode) {
    float padB = 10f * dp, bH = 30f * dp, bW = 72f * dp, cW = 64f * dp, y = h - bH - padB;
    buildBtnRect.set(w - rSafe - bW, y, w - rSafe, y + bH);
    craftBtnRect.set(buildBtnRect.left - 8f * dp - cW, y, buildBtnRect.left - 8f * dp, y + bH);
    drawSmallButton(c, dp, craftBtnRect, "CRAFT", 0xe63b3324, 11f);
    drawSmallButton(c, dp, buildBtnRect, buildMode ? "BUILD: ON" : "BUILD", buildMode ? 0xe6367538 : 0xe629303d, 11f);
  }

  public void drawBuildToolbar(Canvas c, int h, float dp, GameAssets a, int selStruct, int wood, int stone, int[] costW, int[] costS) {
    float pad = 10f * dp, availR = craftBtnRect.left - 8f * dp;
    float sW = Math.min(50f * dp, (availR - pad - 20f * dp) / 6f), sH = 46f * dp;
    float startX = Math.max(pad, (availR - (sW * 6f + 20f * dp)) / 2f), topY = h - sH - pad;
    Bitmap[] icons = {a.woodWallBmp, a.stoneWallBmp, a.gateClosedBmp, a.campfireBmps[0], a.spikeTrapBmp, a.towerBmp};
    String[] costs = {"2W", "2S", "3W1S", "4W2S", "2W1S", "8W6S"}, labels = {"Wall", "Stone", "Gate", "Fire", "Spike", "Tower"};
    for (int i = 0; i < 6; i++) {
      float sx = startX + i * (sW + 4f * dp);
      buildSlotRects[i].set(sx, topY, sx + sW, topY + sH);
      boolean sel = (selStruct == i), afford = wood >= costW[i] && stone >= costS[i];
      drawPanelBox(c, dp, buildSlotRects[i], sel ? 0xf0315233 : 0xe6222833,
          sel ? 0xff7ae070 : (afford ? 0xff4e596e : 0xff6e3838), 5f);
      float icSz = 16f * dp;
      srcRect.set(0, 0, icons[i].getWidth(), icons[i].getHeight());
      dstRect.set(buildSlotRects[i].centerX() - icSz / 2f, topY + 4f * dp,
          buildSlotRects[i].centerX() + icSz / 2f, topY + 4f * dp + icSz);
      c.drawBitmap(icons[i], srcRect, dstRect, spritePaint);
      uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(8f * dp);
      drawShadowText(c, labels[i], buildSlotRects[i].centerX(), topY + 30f * dp, dp);
      drawShadowTextCol(c, costs[i], buildSlotRects[i].centerX(), topY + 41f * dp, dp, afford ? 0xffb3f0a8 : 0xffff7a7a);
    }
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  public void drawSlider(Canvas c, float dp, RectF r, float val, int col) {
    float cy = r.centerY();
    uiPaint.setColor(0xff141820); c.drawRoundRect(new RectF(r.left, cy - 4f * dp, r.right, cy + 4f * dp), 4f * dp, 4f * dp, uiPaint);
    float fR = r.left + r.width() * Math.max(0f, Math.min(1f, val));
    if (fR > r.left + 2f * dp) {
      uiPaint.setColor(col); c.drawRoundRect(new RectF(r.left, cy - 3.5f * dp, fR, cy + 3.5f * dp), 3.5f * dp, 3.5f * dp, uiPaint);
    }
    uiPaint.setColor(0xffffffff); c.drawCircle(fR, cy, 7.5f * dp, uiPaint);
    uiPaint.setColor(col); c.drawCircle(fR, cy, 4.5f * dp, uiPaint);
  }

  public void drawPanelBox(Canvas c, float dp, RectF r, int fill, int stroke, float rad) {
    uiPaint.setColor(0xff12161d);
    c.drawRoundRect(new RectF(r.left - 2f * dp, r.top - 2f * dp, r.right + 2f * dp, r.bottom + 2f * dp), (rad + 1f) * dp, (rad + 1f) * dp, uiPaint);
    uiPaint.setColor(fill); c.drawRoundRect(r, rad * dp, rad * dp, uiPaint);
    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.5f * dp); uiPaint.setColor(stroke);
    c.drawRoundRect(r, rad * dp, rad * dp, uiPaint); uiPaint.setStyle(Paint.Style.FILL);
  }

  public void drawGreenButton(Canvas c, float dp, RectF r, String label, float textDp) {
    uiPaint.setColor(0xff142611);
    c.drawRoundRect(new RectF(r.left - 2f * dp, r.top - 2f * dp, r.right + 2f * dp, r.bottom + 2f * dp), 8f * dp, 8f * dp, uiPaint);
    uiPaint.setColor(0xff42943b); c.drawRoundRect(r, 7f * dp, 7f * dp, uiPaint);
    uiPaint.setColor(0xff67c45a);
    c.drawRoundRect(new RectF(r.left + 3f * dp, r.top + 3f * dp, r.right - 3f * dp, r.top + 11f * dp), 4f * dp, 4f * dp, uiPaint);
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(textDp * dp);
    drawShadowText(c, label, r.centerX(), r.centerY() + (textDp * 0.36f) * dp, dp);
  }

  public void drawSmallButton(Canvas c, float dp, RectF r, String label, int bg, float textDp) {
    drawPanelBox(c, dp, r, bg, 0xff525f75, 5f);
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(textDp * dp);
    drawShadowText(c, label, r.centerX(), r.centerY() + (textDp * 0.36f) * dp, dp);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  public void drawSettingsButton(Canvas c, float dp, GameAssets a, float x, float y, float w, float h) {
    settingsBtnRect.set(x, y, x + w, y + h);
    drawPanelBox(c, dp, settingsBtnRect, 0xe629303d, 0xff4e596e, 5f);
    float sz = 16f * dp;
    srcRect.set(0, 0, a.iconGear.getWidth(), a.iconGear.getHeight());
    dstRect.set(settingsBtnRect.centerX() - sz / 2f, settingsBtnRect.centerY() - sz / 2f,
        settingsBtnRect.centerX() + sz / 2f, settingsBtnRect.centerY() + sz / 2f);
    c.drawBitmap(a.iconGear, srcRect, dstRect, spritePaint);
  }

  public void drawShadowText(Canvas c, String t, float x, float y, float dp) { drawShadowTextCol(c, t, x, y, dp, 0xffffffff); }
  public void drawShadowTextCol(Canvas c, String t, float x, float y, float dp, int col) {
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
}
