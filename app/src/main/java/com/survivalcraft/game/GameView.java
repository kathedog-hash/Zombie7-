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
        addSpriteItem(b.ripe ? berryBushRipeBmp : berryBushBareBmp, b.y, sx, sy, 6f, 2.2f, false, false);
    }
    for (Resource r : resources) {
      float sx = r.x - cameraX, sy = r.y - cameraY;
      if (sx >= -24 && sx <= viewW + 24 && sy >= -24 && sy <= viewH + 24)
        addSpriteItem(r.type == 0 ? logBmp : rockBmp, r.y, sx, sy, r.type == 0 ? 4.5f : 5.5f, 2f, false, false);
    }
    for (FoodDrop fd : foodDrops) {
      float sx = fd.x - cameraX, sy = fd.y - cameraY;
      if (sx >= -24 && sx <= viewW + 24 && sy >= -24 && sy <= viewH + 24)
        addSpriteItem(foodDropBmp, fd.y, sx, sy, 3.5f, 1.5f, false, false);
    }
    for (Zombie z : zombies) {
      if (!z.alive) continue;
      float sx = z.x - cameraX, sy = z.y - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      float spdM = (Math.hypot(px - z.x, py - z.y) < 175f) ? (z.variant == 1 ? 2.1f : 1.5f) : 0.7f;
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
      c.drawBitmap(it.bmp, srcRect, dstRect, it.flashWhite ? flashPaint : (it.flashRed ? hurtPaint : spritePaint));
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
    float ang = (swingTimer > 0f)
        ? (facingRight ? (-95f + (1f - swingTimer / SWING_DURATION) * 170f)
            : (275f - (1f - swingTimer / SWING_DURATION) * 170f))
        : (facingRight ? -35f : 215f);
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
      String txt = "Hold left: Move  •  Tap right: Attack  •  Walk near logs/ponds  [✕]";
      hintRect.set(tX - 4f * dp, pad + 22f * dp, tX + uiPaint.measureText(txt) + 6f * dp, pad + 40f * dp);
      uiPaint.setColor((ha << 24) & 0xbb000000); c.drawText(txt, tX + 1f * dp, pad + 34f * dp, uiPaint);
      uiPaint.setColor((ha << 24) | 0x00eef3fa); c.drawText(txt, tX, pad + 33f * dp, uiPaint);
    } else hintRect.set(0, 0, 0, 0);
  }

  private void drawMinimap(Canvas c, int w, float dp, float rSafe) {
    float sz = 82f * dp, mL = w - sz - rSafe, mT = 10f * dp;
    minimapRect.set(mL, mT, mL + sz, mT + sz);
    drawPanelBox(c, dp, minimapRect, 0xeb20331e, 0xff495366, 5f);
    drawSettingsButton(c, dp, mL - 36f * dp, mT, 30f * dp, 28f * dp);

    minimapClip.reset(); minimapClip.addRoundRect(minimapRect, 5f * dp, 5f * dp, Path.Direction.CW);
    c.save(); c.clipPath(minimapClip);

    float rng = 260f, cx = minimapRect.centerX(), cy = minimapRect.centerY(), sc = (sz / 2f) / rng;
    int gsX = (int) Math.floor((px - rng) / GRID_SIZE), geX = (int) Math.floor((px + rng) / GRID_SIZE);
    int gsY = (int) Math.floor((py - rng) / GRID_SIZE), geY = (int) Math.floor((py + rng) / GRID_SIZE);
    float gs = Math.max(1.2f * dp, GRID_SIZE * sc);
    for (int gx = gsX; gx <= geX; gx++) for (int gy = gsY; gy <= geY; gy++) {
      if (!isCityTile(gx, gy)) continue;
      int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
      if (!isCityBuildingTile(gx, gy) && !isCityRoad(lx, ly)) continue;
      uiPaint.setColor(isCityBuildingTile(gx, gy) ? 0xff6b727d : 0xff3b4048);
      float mx = cx + ((gx + 0.5f) * GRID_SIZE - px) * sc, my = cy + ((gy + 0.5f) * GRID_SIZE - py) * sc;
      c.drawRect(mx - gs * 0.5f, my - gs * 0.5f, mx + gs * 0.5f, my + gs * 0.5f, uiPaint);
    }
    uiPaint.setColor(0x20ffffff); c.drawLine(cx, minimapRect.top, cx, minimapRect.bottom, uiPaint); c.drawLine(minimapRect.left, cy, minimapRect.right, cy, uiPaint);

    int cell = 48, sX = (int) Math.floor((px - rng) / cell), eX = (int) Math.floor((px + rng) / cell);
    int sY = (int) Math.floor((py - rng) / cell), eY = (int) Math.floor((py + rng) / cell);
    uiPaint.setColor(0xff4a8f43);
    for (int tx = sX; tx <= eX; tx++) for (int ty = sY; ty <= eY; ty++) {
      int hash = cellHash(tx, ty);
      if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.containsKey(gridKey(tx, ty))) continue;
      c.drawCircle(cx + (tx * cell + 12 + (hash % 24) - px) * sc, cy + (ty * cell + 12 + ((hash >> 5) % 24) - py) * sc, 1.6f * dp, uiPaint);
    }
    for (Structure st : structures.values()) {
      float dx = (st.gx + 0.5f) * GRID_SIZE - px, dy = (st.gy + 0.5f) * GRID_SIZE - py;
      if (Math.abs(dx) > rng || Math.abs(dy) > rng) continue;
      uiPaint.setColor(st.type == ST_FIRE ? 0xffffd24d : (st.type == ST_GATE ? 0xff80ffea : (st.type == ST_TOWER ? 0xffff77ff : 0xffc78a4e)));
      float hs = 1.7f * dp; c.drawRect(cx + dx * sc - hs, cy + dy * sc - hs, cx + dx * sc + hs, cy + dy * sc + hs, uiPaint);
    }
    for (Pond p : ponds) {
      float dx = p.x - px, dy = p.y - py;
      if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) { uiPaint.setColor(p.sipsLeft > 0 ? 0xff38b6ff : 0xff6e624d); c.drawCircle(cx + dx * sc, cy + dy * sc, 2.5f * dp, uiPaint); }
    }
    uiPaint.setColor(0xffff9f43);
    for (BerryBush b : berryBushes) if (b.ripe) { float dx = b.x - px, dy = b.y - py; if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) c.drawCircle(cx + dx * sc, cy + dy * sc, 1.9f * dp, uiPaint); }
    for (Resource res : resources) { float dx = res.x - px, dy = res.y - py; if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) { uiPaint.setColor(res.type == 0 ? 0xffd6a669 : 0xffb8c2cc); c.drawRect(cx + dx * sc - 1.2f * dp, cy + dy * sc - 1.2f * dp, cx + dx * sc + 1.2f * dp, cy + dy * sc + 1.2f * dp, uiPaint); } }
    for (Zombie z : zombies) if (z.alive) { float dx = z.x - px, dy = z.y - py; if (Math.abs(dx) <= rng && Math.abs(dy) <= rng) { uiPaint.setColor(z.variant == 2 ? 0xffc832ff : (z.variant == 1 ? 0xffff8833 : 0xffff4242)); c.drawCircle(cx + dx * sc, cy + dy * sc, (z.variant == 2 ? 2.6f : 2.0f) * dp, uiPaint); } }
    uiPaint.setColor(0xffffffff); c.drawCircle(cx, cy, 3f * dp, uiPaint);
    uiPaint.setColor(0xff389bff); c.drawCircle(cx, cy, 2f * dp, uiPaint);
    c.restore();

    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.5f * dp); uiPaint.setColor(0xff495366);
    c.drawRoundRect(minimapRect, 5f * dp, 5f * dp, uiPaint); uiPaint.setStyle(Paint.Style.FILL);
    uiPaint.setTextSize(8f * dp); drawShadowText(c, "MAP", minimapRect.left + 4f * dp, minimapRect.top + 9.5f * dp, dp);
  }

  private void drawBottomButtons(Canvas c, int w, int h, float dp, float rSafe) {
    float padB = 10f * dp, bH = 30f * dp, bW = 72f * dp, cW = 64f * dp, y = h - bH - padB;
    buildBtnRect.set(w - rSafe - bW, y, w - rSafe, y + bH);
    craftBtnRect.set(buildBtnRect.left - 8f * dp - cW, y, buildBtnRect.left - 8f * dp, y + bH);
    drawSmallButton(c, dp, craftBtnRect, "CRAFT", 0xe63b3324, 11f);
    drawSmallButton(c, dp, buildBtnRect, buildMode ? "BUILD: ON" : "BUILD", buildMode ? 0xe6367538 : 0xe629303d, 11f);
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
    drawShadowTextCol(c, bestKills > 0 ? "RUINED CITY UPDATE   •   BEST KILLS: " + bestKills : "RUINED CITY & BASE DEFENSE", midX, cT + 62f * dp, dp, 0xffe8c266);
    float sc = 2.9f * dp, sprY = cT + 74f * dp;
    Bitmap pB = playerRight[0], zB = zombieLeft[0][0];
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
      uiPaint.setTextSize(12.5f * dp); drawShadowTextCol(c, titles[i], mL + 24f * dp, y + 17f * dp, dp, ok[i] ? 0xffffffff : 0xff98a2b0);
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

  private void buildTiles() {
    for (int v = 0; v < 6; v++) {
      Bitmap b = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
      int base = (v % 2 == 0) ? 0xff678d44 : 0xff6b9147;
      for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
        int h = Math.abs((x * 374761393) ^ (y * 668265263) ^ (v * 982451653));
        b.setPixel(x, y, (h % 11 == 0) ? 0xff60853f : (h % 13 == 0 ? 0xff72994c : base));
      }
      if (v == 1 || v == 2) { tuft(b, 3, 5); tuft(b, 10, 11); }
      else if (v == 3) tuft(b, 6, 8);
      else if (v == 4) { int[] dx = {5,6,7,8,4,5,6,7,8,9,5,6,7,8}, dy = {6,6,6,6,7,7,7,7,7,7,8,8,8,8}; for (int i = 0; i < 14; i++) b.setPixel(dx[i], dy[i], (i % 3 == 0) ? 0xff7d7042 : 0xff8a7c4b); }
      else if (v == 5) { flower(b, 4, 5); flower(b, 11, 10); }
      grassTiles[v] = b;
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

  private void buildSprites() {
    ruinWallBmp = s("kkkkkGkkkkGkkkkk/kLLLLGgLLGgLLLLk/kLLMMGGMMGGMMLLk/kMMMMMMMMMMMMMMk/kkkkkkkkkkkkkkkk/kMMk..kMMk..kMMk/kMMk..kMMk..kMMk/kDDk..kDDk..kDDk/kkkkkkkkkkkkkkkk/kMMMMGMkkMGMMMMk/kDDMMGGMMGGMMDDk/kDDDDGGGGGGDDDDk/kDDDDDDGGDDDDDDk/kddddddddddddddk/kddddddddddddddk/kkkkkkkkkkkkkkkk", "kMDLGg", p(0xff22252b, 0xff6e747d, 0xff4f545c, 0xff9198a3, 0xff3b6932, 0xff579144));
    rubbleBmp = s("....kkkk....../..kkLLLLkk..../.kLLMMBBMMkk../kLMMMMBBMMMMk./kMMMDDDDDDMMDk/kDDDDDDDDDDDDk/.kkkkkkkkkkkk.", "kDMLB", p(0xff23262b, 0xff5a6068, 0xff818994, 0xffabb3bd, 0xff7a4939));
    wreckedCarBmp = s("...kkkkkkkkkk.../..kGGGGGGGGGGk../.kGGWWWWWWWWGGk./kRRRRRRRRRRRRRRk/kRRRRRRRRRRRRRRk/kDDDDDDDDDDDDDDk/kDDkkDDDDDDkkDDk/kDkDDkDDDDkDDkDk/.kkkk..kk..kkkk.", "kRDrGW", p(0xff1c1917, 0xff7d462b, 0xff59311e, 0xffa66544, 0xff4c6775, 0xff262a2e));
    streetlampBmp = s("..kkkkk../.kYYYYYk./kYYLYYYk./.kkkkkkk./...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../..kMMMk../..kkkkk..", "kMLY", p(0xff1c1f24, 0xff4f565e, 0xff77808a, 0xffffe380));
    spikeTrapBmp = s("kBkkkkkkkkkkkkBk/kBBSSSSSSSSSSBBk/kBSSMkkkkkkMSSBk/kBSkSSSSSSSSkSBk/kBSkSMkSSkMSkSBk/kBSkSSSSSSSSkSBk/kBSMkSSSSSSkMSBk/kBSSMkkkkkkMSSBk/kBSkSSSSSSSSkSBk/kBSkSMkSSkMSkSBk/kBSSSSSSSSSSSSBk/kbbSSSSSSSSSSbbk/kbbbbbbbbbbbbbbk/kkkkkkkkkkkkkkkk", "kBbMS", p(0xff241810, 0xff85542d, 0xff5c381c, 0xff8a949e, 0xffd2dce6));
    towerBmp = s("kkkkkkkkkkkkkkkk/kLLLLLLLLLLLLLLk/kLkkLLLLLLLLkkLk/kBBBBBBBBBBBBBBk/kkkkkkkkkkkkkkkk/.kBBBBMMMMBBBBk./.kBbbBMMMMBbbBk./.kBBBBDDDDbbbbk./.kkkkkkkkkkkkkk./.kBBkMMMMMMkBBk./.kbbkMLLLLMkbbk./.kBBkMMMMMMkBBk./.kbbkDDDDDDkbbk./..kBBkDDDDkBBk../..kbbkDDDDkbbk../..kbbkddddkbbk../..kkkkkkkkkkkk..", "kBbMD", p(0xff1f160f, 0xff9e6838, 0xff6b4423, 0xff87919b, 0xff5a626b));
    pineTreeBmp = s(".........kk........./........kGGk......../.......kGLLGk......./.......kGLLGk......./......kDGGGGDk....../......kGGLLGGk....../.....kDGLLLLGDk...../.....kDGGGGGGDk...../....kDDGGGGGGDDk..../.....kGLLGGLLGk...../....kDGLLGGLLGDk..../...kDDGGGGGGGGDDk.../....kDGGGGGGGGDk..../...kGGLLGGGGLLGGk.../..kDDGLLGGGGLLGDDk../..kDDGGGGGGGGGGDDk../...kDDGGGGGGGGDDk.../..kGGGLLGGGGLLGGGk../.kDDGGLLGGGGLLGGDDk./.kDDDGGGGGGGGGGDDDk./..kkDDDDDDDDDDDDkk../....kkkkkbbkkkkk..../........kbbk......../........kBbk......../........kBbk......../........kBbk......../........kbbk......../........kkkk........", "kDLGbB", p(0xff1c2d19, 0xff275229, 0xff4f8f45, 0xff376e36, 0xff5b3a22, 0xff7c4f2f));
    oakTreeBmp = s("......kkkkkkkk....../....kkGGLLLLGGkk..../...kGGLLLLLLLLGGk.../..kGLLGGGGGGGGLLGk../.kGLLGGGGLLGGGGLLGk./.kGGGGGGLLLLGGGGGGk./kDGGGGGGGGGGGGGGGGDk/kDGGLLGGGGGGGGLLGGDk/kDDGGGGGGGGGGGGGGDDk/kDDDGGGDDDDDDGGGDDDk/.kDDDDDDDDDDDDDDDDk./.kDDGGGGDDDDDDGGDDk./..kkDDDDDDDDDDDDkk../....kkkkkbbkkkkk..../........kBbk......../.......kBBbk......../........kBbk......../........kBbk......../........kbbk......../.......kBbbBk......./.......kkkkkk.......", "kDLGbB", p(0xff1e2f18, 0xff2c5b2a, 0xff619c49, 0xff427b38, 0xff593922, 0xff7a4f2f));
    stumpBmp = s("....kkkkkk..../...kCCCCCCk.../..kCCcCCCcCk../..kCCCCCCCCk../...kBBbbBBk.../...kBbbbbBk.../...kBbbbbBk.../.kBBbbbbbbBBk./.kkkkkkkkkkkk.", "kbBCc", p(0xff26170d, 0xff5e3820, 0xff875532, 0xffd6a669, 0xffb3834d));
    woodWallBmp = s("kkkkkkkkkkkkkkkk/kLLLLLLLLLLLLLLk/kLLLLLLLLLLLLLLk/kBBBBBBBBBBBBBBk/kkkkkkkkkkkkkkkk/kBBBBkBBBBkBBBBk/kBbbBkBbbBkBbbBk/kBBBBkBBBBkBBBBk/kbbbbkbbbbkbbbbk/kkkkkkkkkkkkkkkk/kBBkBBBBBBkBBBBk/kbbkBbbbbBkBbbBk/kBBkBBBBBBkBBBBk/kbbkbbbbbbkbbbbk/kbbbbbbbbbbbbbbk/kddddddddddddddk/kddddddddddddddk/kkkkkkkkkkkkkkkk", "kLBbd", p(0xff26170d, 0xffba834f, 0xff915c31, 0xff704322, 0xff543118));
    stoneWallBmp = s("kkkkkkkkkkkkkkkk/kLLLLLLLLLLLLLLk/kLLLLLLLLLLLLLLk/kMMMMMMMMMMMMMMk/kkkkkkkkkkkkkkkk/kMMMMMkMMMkMMMMk/kMLLLMkMLMkMLLMk/kMMMMMkMMMkMMMMk/kDDDDDkDDDkDDDDk/kkkkkkkkkkkkkkkk/kMMMkMMMMMMkMMMk/kMLMkMLLLLMkMLMk/kMMMkMMMMMMkMMMk/kDDDkDDDDDDkDDDk/kDDDDDDDDDDDDDDk/kddddddddddddddk/kddddddddddddddk/kkkkkkkkkkkkkkkk", "kLMDd", p(0xff1e2228, 0xffb4bec7, 0xff869099, 0xff626b73, 0xff495057));
    gateClosedBmp = s("kkkk........kkkk/kBBk........kBBk/kBBkkkkkkkkkkBBk/kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/kBBkkkkkkkkkkBBk/kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/kBBkkkkkkkkkkBBk/kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kbbkIIkIIkIIkbbk/kbbkkkkkkkkkkbbk/kbbk........kbbk/kkkk........kkkk", "kBbI", p(0xff20160d, 0xff9c6638, 0xff6b4322, 0xff7d8a96));
    gateOpenBmp = s("kkkk........kkkk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kBBk........kBBk/kbbk........kbbk/kbbk........kbbk/kbbk........kbbk/kkkk........kkkk", "kBb", p(0xff20160d, 0xff9c6638, 0xff6b4322));
    int[] fPal = p(0xff201816, 0xffffe666, 0xffff8824, 0xffe03b1f, 0xff85522d, 0xff59341c, 0xff78818a, 0xffa6b0ba);
    campfireBmps[0] = s(".......kk......./......kYYk....../.....kOYYOk...../.....kROOYk...../....kRROYYOk..../....kRRROORk..../...kkBBRRBBkk.../..kSSBBBBBBSSk../.kSMMSbbbbSMMSk./.kSMMSkBBkSMMSk./.kSSSSkbbkSSSSk./..kSSkSSSSkSSk../...kSSSSSSSSk.../....kkkkkkkk....", "kYORBbSM", fPal);
    campfireBmps[1] = s("........kk....../.......kYYk...../......kOYYOk..../....kkROOYOk..../....kOYOYYOk..../....kRROOORk..../...kkBBRRBBkk.../..kSSBBBBBBSSk../.kSMMSbbbbSMMSk./.kSMMSkBBkSMMSk./.kSSSSkbbkSSSSk./..kSSkSSSSkSSk../...kSSSSSSSSk.../....kkkkkkkk....", "kYORBbSM", fPal);
    pondFullBmp = s("......kkkkkkkkkkkk....../....kkBBBBBBBBBBBBkk..../..kkBBWWWWWWWWWWWWBBkk../.kBWWWWWWWWWWWWWWWWWWBk./.kBWWLLLLWWWWWWWWWWWWBk./kBWWLLWWWWWWWWLLWWWWWWBk/kBWWWWWWWWWWWLLLLWWWWWBk/kBWWWWWWDDDDWWWWWWWWWWBk/kBWWWWDDDDDDDDWWWWWWWWBk/kBWWWWWDDDDDDWWWWLLWWWBk/.kBWWWWWWWWWWWWWWLLWWBk./.kBWWWWWWLLWWWWWWWWWWBk./..kkBWWWWWWWWWWWWWWBkk../....kkBBBBBBBBBBBBkk..../......kkkkkkkkkkkk......", "kBWDL", p(0xff2a3b1f, 0xff8c7d52, 0xff2c7ec9, 0xff205ea3, 0xff7fd0ff));
    pondDryBmp = s("......kkkkkkkkkkkk....../....kkBBBBBBBBBBBBkk..../..kkBBMMMMMMMMMMMMBBkk../.kBMMMMMMMMMMMMMMMMMMBk./.kBMMMMDDDDDDDDMMMMMMBk./kBMMMDDDDDDDDDDDDMMMMMBk/kBMMMDDDDWWDDDDDDMMMMMBk/kBMMMDDDWWWWDDDDDMMMMMBk/kBMMMMDDDDDDDDDDDMMMMMBk/kBMMMMMDDDDDDDDDMMMMMMBk/.kBMMMMMMMMMMMMMMMMMMBk./.kBMMMMMMMMMMMMMMMMMMBk./..kkBMMMMMMMMMMMMMMBkk../....kkBBBBBBBBBBBBkk..../......kkkkkkkkkkkk......", "kBMDW", p(0xff2a3b1f, 0xff8c7d52, 0xff6e603d, 0xff54492e, 0xff3f6c8a));
    berryBushRipeBmp = s("....kkkkkk..../..kkGGLLGGkk../.kGGRRGGLLGGk./kGLLRRGGGGLLGk/kGGGGGGRRGGGGk/kDDRRGRRRGGDDk/kDDDDGGGGDDDDk/kDGRRGDDDRRGDk/.kDDGGGGDDDDk./..kkDDDDDDkk../....kkkkkk....", "kDLGR", p(0xff1a2b17, 0xff254d24, 0xff589444, 0xff396e35, 0xffe0343e));
    berryBushBareBmp = s("....kkkkkk..../..kkGGLLGGkk../.kGGGGGGLLGGk./kGLLGGGGGGLLGk/kGGGGGGGGGGGGk/kDDGGGGGGGGDDk/kDDDDGGGGDDDDk/kDGGGGDDDDGGDk/.kDDGGGGDDDDk./..kkDDDDDDkk../....kkkkkk....", "kDLG", p(0xff1a2b17, 0xff254d24, 0xff589444, 0xff396e35));
    foodDropBmp = s("....kGk.../..kkkkkk../.kRRRRRRk./kRRHRRRRRk/kRRRRRRRRk/kRRRRddRRk/.kRRddddk./..kkkkkk..", "kGRHd", p(0xff241111, 0xff549c3d, 0xffd93232, 0xffff8c8c, 0xff9c1e1e));
    logBmp = s("....kkkk../...kCCCBk./..kCCBBbk./..kBBbbbk./.kBBbbbk../.kBbbbbk../kBBbbbk.../kBbbbk..../kBbbk...../kbbk....../.kk.......", "kbBC", p(0xff26170d, 0xff643d22, 0xff8a5733, 0xffd6a669));
    rockBmp = s("....kkkk..../..kkLLLLkk../.kLLMMMMMMk./kLLMMMMMMMMk/kLMMMMMMMMDk/kMMMMMMMMDDk/kMMMMDDDDDDk/.kDDDDDDDDk./..kkkkkkkk..", "kDML", p(0xff23282e, 0xff5c646b, 0xff838c94, 0xffb3bcc4));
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

  private static int[] p(int... c) { return c; }
  private static void tuft(Bitmap b, int x, int y) { b.setPixel(x, y, 0xff496c2e); b.setPixel(x + 2, y, 0xff496c2e); b.setPixel(x + 1, y + 1, 0xff496c2e); b.setPixel(x + 1, y, 0xff7fa756); }
  private static void flower(Bitmap b, int x, int y) { b.setPixel(x, y - 1, 0xfff5f5e6); b.setPixel(x, y + 1, 0xfff5f5e6); b.setPixel(x - 1, y, 0xfff5f5e6); b.setPixel(x + 1, y, 0xfff5f5e6); b.setPixel(x, y, 0xffe8c547); }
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