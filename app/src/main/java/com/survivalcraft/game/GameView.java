} else if (i == 4 && getItemCount(ITEM_PISTOL) == 0 && scrap >= 4 && wood >= 2) {
      consumeItem(ITEM_SCRAP, 4); consumeItem(ITEM_WOOD, 2);
      giveOrDropItem(ITEM_PISTOL, 1, px, py, "+Pistol [G]", 0xffffd859);
      currentWeapon = WEP_PISTOL;
    } else if (i == 5 && scrap >= 1 && stone >= 1) {
      consumeItem(ITEM_SCRAP, 1); consumeItem(ITEM_STONE, 1);
      giveOrDropItem(ITEM_AMMO, 8, px, py, "+8 Ammo", 0xffd2dae6);
    } else if (i == 6 && getItemCount(ITEM_FLASHLIGHT) == 0 && scrap >= 2 && getItemCount(ITEM_BATTERY) >= 1) {
      consumeItem(ITEM_SCRAP, 2); consumeItem(ITEM_BATTERY, 1);
      giveOrDropItem(ITEM_FLASHLIGHT, 1, px, py, "+Flashlight [L]", 0xffffe27a);
      hasFlashlight = true; flashlightOn = true;
    } else if (i == 7 && scrap >= 5 && getItemCount(ITEM_BATTERY) >= 2) {
      consumeItem(ITEM_SCRAP, 5); consumeItem(ITEM_BATTERY, 2);
      giveOrDropItem(ITEM_REPAIRKIT, 1, px, py, "+Repair Kit", 0xff7ae070);
    } else if (i == 8 && getItemCount(ITEM_RAGS) >= 3 && wood >= 2) {
      consumeItem(ITEM_RAGS, 3); consumeItem(ITEM_WOOD, 2);
      maxWeight += 8f; sfxFlags |= 8;
      floatingTexts.add(new FloatingText(px, py - 15f, "Max Weight " + (int) maxWeight + "kg!", 0xff7ae070));
    } else if (i == 9 && wood >= 1) {
      consumeItem(ITEM_WOOD, 1); giveOrDropItem(ITEM_RAGS, 2, px, py, "+2 Rags", 0xfff0e6d2);
    } else if (i == 10 && getItemCount(ITEM_RAGS) >= 1 && getItemCount(ITEM_ALCOHOL) >= 1) {
      consumeItem(ITEM_RAGS, 1); consumeItem(ITEM_ALCOHOL, 1); giveOrDropItem(ITEM_BANDAGE, 1, px, py, "+1 Sterile Bandage", 0xff7ae070);
    } else if (i == 11 && wood >= 1 && stone >= 1) {
      consumeItem(ITEM_WOOD, 1); consumeItem(ITEM_STONE, 1); giveOrDropItem(ITEM_ALCOHOL, 2, px, py, "+2 Alcohol Wipes", 0xff8ce0ff);
    } else if (i == 12 && wood >= 2 && stone >= 2) {
      consumeItem(ITEM_WOOD, 2); consumeItem(ITEM_STONE, 2); giveOrDropItem(ITEM_ANTIBIOTICS, 1, px, py, "+1 Antibiotics", 0xffffd859);
    } else if (i == 13 && wood >= 2) {
      consumeItem(ITEM_WOOD, 2); giveOrDropItem(ITEM_SPLINT, 1, px, py, "+1 Wooden Splint", 0xffe8c266);
    } else if (i == 14 && wood >= 4) {
      selectedStructure = ST_CHEST;
      buildMode = true; craftOpen = false;
      floatingTexts.add(new FloatingText(px, py - 15f, "Place Storage Chest", 0xffffc44d));
    }
  }

  private void handleCarInteract() {
    if (drivenCar != null) {
      drivenCar.x = px; drivenCar.y = py;
      drivenCar = null;
      floatingTexts.add(new FloatingText(px, py - 15f, "Exited Car", 0xffd5dde8));
      return;
    }

    Structure chest = getNearbyChest(px, py, 26f);
    if (chest != null) {
      openChestStructure = chest;
      chestOpen = true;
      chestLastFocusedChest = true;
      clearInputState();
      return;
    }

    Car c = getNearbyCar(px, py, 28f);
    if (c != null) {
      if (c.working) {
        drivenCar = c;
        px = c.x; py = c.y;
        floatingTexts.add(new FloatingText(px, py - 15f, "Driving Car!", 0xff5eff82));
      } else {
        if (consumeItem(ITEM_REPAIRKIT, 1)) {
          c.working = true;
          c.fuel = 100f;
          sfxFlags |= 8;
          floatingTexts.add(new FloatingText(c.x, c.y - 15f, "Car Repaired!", 0xff5eff82));
        } else {
          floatingTexts.add(new FloatingText(c.x, c.y - 15f, "Need Car Repair Kit!", 0xffff7a7a));
        }
      }
      return;
    }

    TrashCan tc = getNearbyTrashCan(px, py, 24f);
    if (tc != null) {
      checkTrashCanLoot(tc.x, tc.y);
    }
  }

  private void transferToChest(boolean all) {
    if (openChestStructure == null || openChestStructure.chestSlots == null) return;
    if (selectedInvSlot < 0 || selectedInvSlot >= INV_SLOTS) return;
    InvSlot s = inventory[selectedInvSlot];
    if (s.isEmpty()) return;

    int type = s.type;
    int amt = all ? s.count : 1;
    if (addItemToChest(openChestStructure, type, amt)) {
      s.count -= amt;
      if (s.count <= 0) s.clear();
      syncResources();
      sfxFlags |= 8;
    } else {
      floatingTexts.add(new FloatingText(px, py - 15f, "Chest Full!", 0xffff7a7a));
    }
  }

  private void transferFromChest(boolean all) {
    if (openChestStructure == null || openChestStructure.chestSlots == null) return;
    if (selectedChestSlot < 0 || selectedChestSlot >= INV_SLOTS) return;
    InvSlot cs = openChestStructure.chestSlots[selectedChestSlot];
    if (cs.isEmpty()) return;

    int type = cs.type;
    int amt = all ? cs.count : 1;
    if (addItem(type, amt)) {
      cs.count -= amt;
      if (cs.count <= 0) cs.clear();
      syncResources();
      sfxFlags |= 8;
    } else {
      floatingTexts.add(new FloatingText(px, py - 15f, "Bag Full!", 0xffff7a7a));
    }
  }

  private void quickStackToChest() {
    if (openChestStructure == null || openChestStructure.chestSlots == null) return;
    HashSet<Integer> present = new HashSet<>();
    for (InvSlot cs : openChestStructure.chestSlots) {
      if (!cs.isEmpty()) present.add(cs.type);
    }
    int moved = 0;
    for (InvSlot s : inventory) {
      if (!s.isEmpty() && present.contains(s.type)) {
        int amt = s.count;
        if (addItemToChest(openChestStructure, s.type, amt)) {
          s.clear();
          moved += amt;
        }
      }
    }
    if (moved > 0) {
      syncResources();
      sfxFlags |= 8;
      floatingTexts.add(new FloatingText(px, py - 15f, "Quick-Stacked!", 0xff7ae070));
    } else {
      floatingTexts.add(new FloatingText(px, py - 15f, "No Matching Items", 0xffd5dde8));
    }
  }

  private void triggerAttack() {
    hasAttacked = true;

    if (drivenCar != null) return;

    checkTrashCanLoot(px + aimX * 18f, py + aimY * 18f);

    if (currentWeapon == WEP_PISTOL) {
      if (gunShootCooldown > 0f) return;
      if (consumeItem(ITEM_AMMO, 1)) {
        gunShootCooldown = 0.25f;
        sfxFlags |= 1;
        shakeTimer = 0.08f; shakeIntensity = 1.3f;
        float bSpeed = 280f;
        bullets.add(new Bullet(px + aimX * 6f, py - 5f + aimY * 6f, aimX * bSpeed, aimY * bSpeed));
      } else {
        floatingTexts.add(new FloatingText(px, py - 15f, "Out of Ammo!", 0xffff7a7a));
      }
      return;
    }

    swingTimer = SWING_DURATION; sfxFlags |= 1;

    int dmg = batDamage;
    float rng = 32f + (reachLevel - 1) * 7f;
    float kf = 135f + (reachLevel - 1) * 40f;
    float stamDrain = 6f;

    if (currentWeapon == WEP_SPEAR) {
      rng = 46f; dmg = batDamage + 1; kf = 110f; stamDrain = 4.5f;
    } else if (currentWeapon == WEP_SLEDGE) {
      rng = 30f; dmg = batDamage + 3; kf = 210f; stamDrain = 11f;
    }

    stamina = Math.max(0f, stamina - stamDrain);

    int hits = 0;
    for (Zombie z : zombies) {
      if (!z.alive) continue;
      float dx = z.x - px, dy = z.y - py, d = (float) Math.hypot(dx, dy);
      if (d < rng) {
        hits++;
        float nx = (d > 0.01f) ? dx / d : (facingRight ? 1f : -1f), ny = (d > 0.01f) ? dy / d : 0f;
        damageZombie(z, dmg, nx * kf, ny * kf);
        if (hits >= (currentWeapon == WEP_SLEDGE ? 3 : 2)) break;
      }
    }
    if (hits > 0) { sfxFlags |= 2; shakeTimer = 0.10f; shakeIntensity = (currentWeapon == WEP_SLEDGE ? 2.5f : 1.5f); return; }

    for (Animal a : animals) {
      if (!a.alive) continue;
      float dx = a.x - px, dy = a.y - py, d = (float) Math.hypot(dx, dy);
      if (d < rng) {
        float nx = (d > 0.01f) ? dx / d : (facingRight ? 1f : -1f), ny = (d > 0.01f) ? dy / d : 0f;
        a.hp -= dmg; a.hitFlash = 0.15f; a.fleeing = true; a.stateTimer = 2.0f;
        a.dirX = nx; a.dirY = ny; a.vx = nx * kf * 0.8f; a.vy = ny * kf * 0.8f;
        sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.2f;
        if (a.hp <= 0) {
          a.alive = false;
          itemDrops.add(new ItemDrop(a.x, a.y, ITEM_RATION, 1, 0f));
          floatingTexts.add(new FloatingText(a.x, a.y - 12f, "+Food!", 0xffffbe55));
        } else {
          floatingTexts.add(new FloatingText(a.x, a.y - 12f, "-" + dmg, 0xffffffff));
        }
        return;
      }
    }

    for (int i = resources.size() - 1; i >= 0; i--) {
      Resource r = resources.get(i);
      if (r.type == 1 && Math.hypot(r.x - px, r.y - py) < 22f) {
        giveOrDropItem(ITEM_STONE, 2, r.x, r.y, "+2 Stone", 0xffcfd8e0);
        resources.remove(i);
        sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.2f;
        return;
      }
    }

    int ptx = (int) Math.floor(px / TREE_CELL), pty = (int) Math.floor(py / TREE_CELL);
    for (int tx = ptx - 1; tx <= ptx + 1; tx++) for (int ty = pty - 1; ty <= pty + 1; ty++) {
      int hash = cellHash(tx, ty);
      if (!hasTreeAtCell(tx, ty, hash)) continue;
      long key = gridKey(tx, ty);
      if (choppedTrees.contains(key)) continue;
      float trX = treeWorldX(tx, hash), trY = treeWorldY(ty, hash);
      if (overlapsBuilding(trX, trY, 22f)) continue;
      if (Math.hypot(trX - px, trY - py) < 25f) {
        choppedTrees.add(key); sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.1f;
        giveOrDropItem(ITEM_WOOD, 1, trX, trY, "+1 Wood", 0xffe6ba7a);
        return;
      }
    }
  }

  private void toggleFlashlight() {
    if (!hasFlashlight) {
      floatingTexts.add(new FloatingText(px, py - 15f, "Craft a Flashlight first!", 0xffff7a7a));
      return;
    }
    if (battery <= 0f) {
      flashlightOn = false;
      floatingTexts.add(new FloatingText(px, py - 15f, "No Battery!", 0xffff7a7a));
    } else {
      flashlightOn = !flashlightOn;
      sfxFlags |= 8;
    }
  }

  @Override public boolean onHoverEvent(MotionEvent e) {
    int action = e.getActionMasked();
    if (action == MotionEvent.ACTION_HOVER_ENTER || action == MotionEvent.ACTION_HOVER_MOVE) {
      mouseScreenX = e.getX(); mouseScreenY = e.getY();
      usedKeyboardOrMouse = true;
      if (gameState == STATE_PLAYING && !settingsOpen && !craftOpen && !bagOpen && !chestOpen && !mapOpen && health > 0) mouseAiming = true;
      return true;
    }
    return super.onHoverEvent(e);
  }

  @Override public boolean onGenericMotionEvent(MotionEvent e) {
    if ((e.getSource() & InputDevice.SOURCE_CLASS_POINTER) != 0 && e.getActionMasked() == MotionEvent.ACTION_SCROLL) {
      float v = e.getAxisValue(MotionEvent.AXIS_VSCROLL);
      if (v != 0f && gameState == STATE_PLAYING && !settingsOpen && !craftOpen && !bagOpen && !chestOpen && !mapOpen && health > 0 && buildMode) {
        selectedStructure = (selectedStructure + (v < 0f ? 1 : 7)) % 8;
        return true;
      }
    }
    return super.getPointerCount() > 0 ? super.onGenericMotionEvent(e) : true;
  }

  @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
    usedKeyboardOrMouse = true;
    if (keyCode == KeyEvent.KEYCODE_W || keyCode == KeyEvent.KEYCODE_DPAD_UP) { kbUp = true; return true; }
    if (keyCode == KeyEvent.KEYCODE_S || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) { kbDown = true; return true; }
    if (keyCode == KeyEvent.KEYCODE_A || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) { kbLeft = true; return true; }
    if (keyCode == KeyEvent.KEYCODE_D || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { kbRight = true; return true; }
    if (keyCode == KeyEvent.KEYCODE_SHIFT_LEFT || keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT) { kbShift = true; return true; }

    if (event.getRepeatCount() > 0) return true;

    if (keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_P) {
      if (settingsOpen) settingsOpen = false;
      else if (mapOpen) mapOpen = false;
      else if (craftOpen) craftOpen = false;
      else if (chestOpen) chestOpen = false;
      else if (bagOpen) bagOpen = false;
      else if (gameState == STATE_PLAYING && health > 0) {
        if (buildMode) buildMode = false;
        else { settingsOpen = true; clearInputState(); }
      } else if (gameState == STATE_MENU) settingsOpen = !settingsOpen;
      return true;
    }

    if (settingsOpen || mapOpen || chestOpen || bagOpen || craftOpen) return super.onKeyDown(keyCode, event);

    if (gameState == STATE_MENU) {
      if (keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER) {
        if (hasSavedRun) loadGameState();
        else resetWorld();
        gameState = STATE_PLAYING;
        return true;
      }
      return super.onKeyDown(keyCode, event);
    }

    if (health <= 0) {
      if (keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_R) { resetWorld(); return true; }
      return super.onKeyDown(keyCode, event);
    }

    if (keyCode == KeyEvent.KEYCODE_E) {
      if (buildMode) {
        int[] tg = getPreviewGridTarget();
        handleBuildTap((tg[0] + 0.5f) * GRID_SIZE, (tg[1] + 0.5f) * GRID_SIZE);
      } else {
        handleCarInteract();
      }
      return true;
    }

    if (keyCode == KeyEvent.KEYCODE_G) { cycleNextWeapon(); return true; }
    if (keyCode == KeyEvent.KEYCODE_H) { tryQuickHeal(); return true; }
    if (keyCode == KeyEvent.KEYCODE_M) { mapOpen = !mapOpen; return true; }
    if (keyCode == KeyEvent.KEYCODE_B) { buildMode = !buildMode; if (!buildMode) demolishMode = false; return true; }
    if (keyCode == KeyEvent.KEYCODE_C) { craftOpen = true; clearInputState(); return true; }
    if (keyCode == KeyEvent.KEYCODE_I || keyCode == KeyEvent.KEYCODE_TAB) { bagOpen = true; clearInputState(); return true; }
    if (keyCode == KeyEvent.KEYCODE_L) { toggleFlashlight(); return true; }

    if (keyCode >= KeyEvent.KEYCODE_1 && keyCode <= KeyEvent.KEYCODE_8) {
      selectedStructure = keyCode - KeyEvent.KEYCODE_1;
      buildMode = true; demolishMode = false;
      return true;
    }

    if (keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_F) {
      if (buildMode) {
        int[] tg = getPreviewGridTarget();
        handleBuildTap((tg[0] + 0.5f) * GRID_SIZE, (tg[1] + 0.5f) * GRID_SIZE);
      } else {
        triggerAttack();
      }
      return true;
    }

    return super.onKeyDown(keyCode, event);
  }

  @Override public boolean onKeyUp(int keyCode, KeyEvent event) {
    if (keyCode == KeyEvent.KEYCODE_W || keyCode == KeyEvent.KEYCODE_DPAD_UP) { kbUp = false; return true; }
    if (keyCode == KeyEvent.KEYCODE_S || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) { kbDown = false; return true; }
    if (keyCode == KeyEvent.KEYCODE_A || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) { kbLeft = false; return true; }
    if (keyCode == KeyEvent.KEYCODE_D || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { kbRight = false; return true; }
    if (keyCode == KeyEvent.KEYCODE_SHIFT_LEFT || keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT) { kbShift = false; return true; }
    return super.onKeyUp(keyCode, event);
  }

  @Override public boolean onTouchEvent(MotionEvent e) {
    if (!hasFocus()) requestFocus();
    int action = e.getActionMasked(), idx = e.getActionIndex(), pid = e.getPointerId(idx);
    float tx = e.getX(idx), ty = e.getY(idx);
    boolean isMouse = e.isFromSource(InputDevice.SOURCE_MOUSE)
        || (idx >= 0 && idx < e.getPointerCount() && e.getToolType(idx) == MotionEvent.TOOL_TYPE_MOUSE);
    if (isMouse) {
      mouseScreenX = tx; mouseScreenY = ty; usedKeyboardOrMouse = true;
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
        else if (modalCloseRect.contains(tx, ty) || !modalRect.contains(tx, ty)) {
          settingsOpen = false;
          saveSettingsPrefs();
        }
      } else if (action == MotionEvent.ACTION_MOVE) {
        if (draggingSlider == 1) musicVolume = clamp01((e.getX() - musicSliderRect.left) / musicSliderRect.width());
        else if (draggingSlider == 2) sfxVolume = clamp01((e.getX() - sfxSliderRect.left) / sfxSliderRect.width());
      } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
        draggingSlider = 0;
        saveSettingsPrefs();
      }
      return true;
    }

    if (mapOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (modalCloseRect.contains(tx, ty) || !modalRect.contains(tx, ty)) mapOpen = false;
      }
      return true;
    }

    if (chestOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (modalCloseRect.contains(tx, ty) || !modalRect.contains(tx, ty)) { chestOpen = false; return true; }
        long now = System.currentTimeMillis();
        for (int i = 0; i < INV_SLOTS; i++) {
          if (chestSlotRects[i].contains(tx, ty)) {
            selectedChestSlot = i; chestLastFocusedChest = true;
            if (lastSlotTapIdx == i && lastSlotTapWasChest && (now - lastSlotTapTime) < 320L) {
              transferFromChest(true);
            }
            lastSlotTapIdx = i; lastSlotTapWasChest = true; lastSlotTapTime = now;
            return true;
          }
          if (invSlotRects[i].contains(tx, ty)) {
            selectedInvSlot = i; chestLastFocusedChest = false;
            if (lastSlotTapIdx == i && !lastSlotTapWasChest && (now - lastSlotTapTime) < 320L) {
              transferToChest(true);
            }
            lastSlotTapIdx = i; lastSlotTapWasChest = false; lastSlotTapTime = now;
            return true;
          }
        }
        if (chestTakeOneRect.contains(tx, ty)) { transferFromChest(false); return true; }
        if (chestTakeAllRect.contains(tx, ty)) { transferFromChest(true); return true; }
        if (chestStoreOneRect.contains(tx, ty)) { transferToChest(false); return true; }
        if (chestStoreAllRect.contains(tx, ty)) { transferToChest(true); return true; }
        if (chestQuickStackRect.contains(tx, ty)) { quickStackToChest(); return true; }
        if (chestSortRect.contains(tx, ty)) {
          if (openChestStructure != null) sortAndMergeSlots(openChestStructure.chestSlots);
          sortAndMergeSlots(inventory);
          return true;
        }
      }
      return true;
    }

    if (bagOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (modalCloseRect.contains(tx, ty) || !modalRect.contains(tx, ty)) { bagOpen = false; return true; }
        long now = System.currentTimeMillis();
        for (int i = 0; i < INV_SLOTS; i++) {
          if (invSlotRects[i].contains(tx, ty)) {
            selectedInvSlot = i;
            if (lastSlotTapIdx == i && !lastSlotTapWasChest && (now - lastSlotTapTime) < 320L) {
              useInventorySlot(selectedInvSlot);
            }
            lastSlotTapIdx = i; lastSlotTapWasChest = false; lastSlotTapTime = now;
            return true;
          }
        }
        if (invUseRect.contains(tx, ty)) { useInventorySlot(selectedInvSlot); return true; }
        if (invDropOneRect.contains(tx, ty)) { dropInventorySlot(selectedInvSlot, false); return true; }
        if (invDropAllRect.contains(tx, ty)) { dropInventorySlot(selectedInvSlot, true); return true; }
        if (invSortRect.contains(tx, ty)) { sortAndMergeSlots(inventory); return true; }
      }
      return true;
    }

    if (craftOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (modalCloseRect.contains(tx, ty) || !modalRect.contains(tx, ty)) { craftOpen = false; return true; }
        for (int i = 0; i < 15; i++) if (craftItemRects[i].contains(tx, ty)) { tryCraftUpgrade(i); return true; }
      }
      return true;
    }

    if (gameState == STATE_MENU) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (settingsBtnRect.contains(tx, ty)) settingsOpen = true;
        else if (continueBtnRect.contains(tx, ty) && hasSavedRun) {
          if (loadGameState()) gameState = STATE_PLAYING;
          else { resetWorld(); gameState = STATE_PLAYING; }
        } else if (playBtnRect.contains(tx, ty)) {
          clearSavedRun();
          resetWorld();
          gameState = STATE_PLAYING;
        }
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
      if (settingsBtnRect.contains(tx, ty)) { settingsOpen = true; clearInputState(); return true; }
      if (minimapRect.contains(tx, ty)) { mapOpen = true; clearInputState(); return true; }
      if (lightBtnRect.contains(tx, ty)) { toggleFlashlight(); return true; }
      if (quickHealRect.contains(tx, ty)) { tryQuickHeal(); return true; }
      if (quickEatRect.contains(tx, ty)) { tryQuickEat(); return true; }
      if (quickDrinkRect.contains(tx, ty)) { tryQuickDrink(); return true; }
      if (carBtnRect.contains(tx, ty)) { handleCarInteract(); return true; }
      if (gunBtnRect.contains(tx, ty)) { cycleNextWeapon(); return true; }
      if (bagBtnRect.contains(tx, ty)) { bagOpen = true; clearInputState(); return true; }
      if (craftBtnRect.contains(tx, ty)) { craftOpen = true; clearInputState(); return true; }
      if (demolishBtnRect.contains(tx, ty)) { demolishMode = !demolishMode; return true; }
      if (buildBtnRect.contains(tx, ty)) {
        buildMode = !buildMode;
        if (!buildMode) demolishMode = false;
        return true;
      }
      if (hintFadeTimer > 0f && hintRect.contains(tx, ty)) { hintDismissed = true; saveSettingsPrefs(); return true; }
      if (buildMode) {
        for (int i = 0; i < 8; i++) {
          if (buildSlotRects[i].contains(tx, ty)) {
            selectedStructure = i; demolishMode = false; return true;
          }
        }
      }

      float wS = getHeight() / VIRTUAL_HEIGHT;
      float wX = cameraX + tx / wS, wY = cameraY + ty / wS;

      if (isMouse) {
        if ((e.getButtonState() & MotionEvent.BUTTON_SECONDARY) != 0) {
          buildMode = !buildMode;
          if (!buildMode) demolishMode = false;
          return true;
        }
        mouseAiming = true;
        updateAimTowardWorld(wX, wY);
        if (buildMode) handleBuildTap(wX, wY);
        else triggerAttack();
        return true;
      }

      if (tx < getWidth() * 0.45f) {
        if (movePointerId == -1) {
          movePointerId = pid;
          joyOriginX = tx; joyOriginY = ty;
          joyX = 0f; joyY = 0f;
          touchMoving = true;
        }
      } else {
        updateAimTowardWorld(wX, wY);
        if (buildMode) handleBuildTap(wX, wY);
        else triggerAttack();
      }
      return true;
    }

    if (action == MotionEvent.ACTION_MOVE) {
      if (isMouse) { mouseAiming = true; return true; }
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
    float dp = getResources().getDisplayMetrics().density;
    float maxR = 46f * dp;
    float dx = x - joyOriginX, dy = y - joyOriginY;
    float len = (float) Math.hypot(dx, dy);
    if (len < 1f) { joyX = 0f; joyY = 0f; return; }
    joyX = dx / Math.max(maxR, len);
    joyY = dy / Math.max(maxR, len);
    float l = (float) Math.hypot(joyX, joyY);
    if (l > 1f) { joyX /= l; joyY /= l; }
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
      float mV = musicMuted ? 0f : musicVolume, sV = sfxVolume, rInt = menu ? 0f : rainIntensity;
      int sLen = lens[trk];
      for (int i = 0; i < buf.length; i++) {
        long sIdx = sTot++, gSt = sIdx / sLen;
        if (gSt != lastG) {
          lastG = gSt;
          if (autoCycle && ++sw >= 192) { sw = 0; currentTrack = (currentTrack + 1) % 4; trk = currentTrack; lastT = trk; }
        }
        int step = (int) (gSt % 32), inS = (int) (sIdx % sLen), bar = step / 8;
        double tSt = (double) inS / sLen, mMix = 0.0;
        rSeed = rSeed * 1664525 + 1013904223;
        rLp = rLp * 0.92 + (((rSeed >> 16) & 0xff) / 128.0 - 1.0) * 0.08;
        if (mV > 0.005f) {
          double env = Math.min(1.0, inS / 160.0) * Math.exp(-tSt * 2.6);
          pB += 440.0 * Math.pow(2.0, (bass[trk][bar] - 69) / 12.0) / sr; if (pB >= 1.0) pB -= 1.0;
          pA += 440.0 * Math.pow(2.0, (arp[trk][bar][step % 4] - 69) / 12.0) / sr; if (pA >= 1.0) pA -= 1.0;
          double leadS = 0.0;
          if (mel[trk][step] > 0 && alive) {
            pL += 440.0 * Math.pow(2.0, (mel[trk][step] - 69) / 12.0) / sr; if (pL >= 1.0) pL -= 1.0;
            leadS = (Math.sin(pL * 6.28318) * 0.8 + Math.sin(pL * 12.56637) * 0.2) * Math.min(1.0, inS / 180.0) * Math.exp(-tSt * 2.0) * 0.14;
          }
          mMix = (Math.sin(pB * 6.28318) * env * (menu ? 0.18 : 0.22) + Math.sin(pA * 6.28318) * env * 0.13 + leadS + rLp * (trk == 1 ? 0.045 : 0.015)) * mV;
        }
        double rainMix = rLp * rInt * 0.12 * sV;
        double sMix = 0.0;
        if (sfxR > 0 && sV > 0.005f) {
          sfxR--;
          double f = (sfxT == 1) ? 320.0 - (1100 - sfxR) * 0.15 : (sfxT == 2 ? 160.0 + (sfxR / 1700.0) * 140.0 : (sfxT == 4 ? 130.0 : (sfxR > 1050 ? 587.0 : 880.0)));
          double amp = (sfxT == 1) ? 0.12 * (sfxR / 1100.0) : (sfxT == 2 ? 0.26 * (sfxR / 1700.0) : (sfxT == 4 ? 0.28 * (sfxR / 2400.0) : 0.18 * (sfxR / 2100.0)));
          sfxP += f / sr; if (sfxP >= 1.0) sfxP -= 1.0;
          sMix = Math.sin(sfxP * 6.28318) * amp * sV;
        }
        buf[i] = (short) (Math.max(-0.95, Math.min(0.95, mMix + sMix + rainMix)) * 32767.0);
      }
      try { track.write(buf, 0, buf.length); } catch (Throwable t) { break; }
    }
    try { track.stop(); track.release(); } catch (Throwable ignored) {}
  }

  private void buildLightingBitmaps() {
    radialGlowBmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
    float rcx = 64f, rcy = 64f, rad = 62f;
    for (int y = 0; y < 128; y++) {
      for (int x = 0; x < 128; x++) {
        float d = (float) Math.hypot(x - rcx, y - rcy) / rad;
        if (d >= 1f) {
          radialGlowBmp.setPixel(x, y, 0x00ffffff);
        } else {
          float a = (float) Math.pow(1f - d, 1.45);
          int alpha = (int) (a * 255f);
          radialGlowBmp.setPixel(x, y, (alpha << 24) | 0x00ffffff);
        }
      }
    }

    coneGlowBmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
    for (int y = 0; y < 128; y++) {
      float ny = (y - 64f) / 64f;
      for (int x = 0; x < 128; x++) {
        float nx = x / 127f;
        if (nx <= 0.02f) {
          coneGlowBmp.setPixel(x, y, 0x00ffffff);
          continue;
        }
        float allowedHalfY = nx * 0.95f;
        if (Math.abs(ny) > allowedHalfY) {
          coneGlowBmp.setPixel(x, y, 0x00ffffff);
        } else {
          float dCenter = Math.abs(ny) / allowedHalfY;
          float fadeX = 1f - nx;
          float fadeY = 1f - dCenter * dCenter;
          float a = Math.max(0f, fadeX * fadeY);
          int alpha = (int) (Math.pow(a, 1.15) * 255f);
          coneGlowBmp.setPixel(x, y, (alpha << 24) | 0x00ffffff);
        }
      }
    }
  }

  private void buildTiles() {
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
          if ((mask & 1) != 0) { float d = 2.4f + 1.3f * (float) Math.sin(x * 0.75 + 0.4) + (h % 2); if (y < d) { inGrass = true; if (y >= d - 1.0f) onRim = true; } }
          if ((mask & 4) != 0) { float d = 2.4f + 1.3f * (float) Math.cos(x * 0.7 + 1.1) + (h % 2); if (15 - y < d) { inGrass = true; if (15 - y >= d - 1.0f) onRim = true; } }
          if ((mask & 8) != 0) { float d = 2.4f + 1.3f * (float) Math.sin(y * 0.75 + 1.8) + (h % 2); if (x < d) { inGrass = true; if (x >= d - 1.0f) onRim = true; } }
          if ((mask & 2) != 0) { float d = 2.4f + 1.3f * (float) Math.cos(y * 0.7 + 0.6) + (h % 2); if (15 - x < d) { inGrass = true; if (15 - x >= d - 1.0f) onRim = true; } }
          if (inGrass) b.setPixel(x, y, onRim ? 0xff285210 : ((h % 5 == 0) ? 0xff4e9123 : (h % 3 == 0 ? 0xff366b16 : 0xff3f7a1b)));
          else b.setPixel(x, y, dirt);
        }
        pathTiles[mask][v] = b;
      }
    }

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

    int[] deerPal = p(0xff2b190d, 0xffa86a38, 0xffd1965e, 0xfff0e2c8, 0xff241610);
    animalRight[AN_DEER][0] = s("..........k..k../.........kCCkCCk/.........kBBBBk./........kBBEBBk./..kkkkkkBBBBk.../kCBBBBBBBBk...../kBBBBBBBBBk...../.kBBBCCBBBk...../.kBBk..kBBk...../.kBBk..kBBk...../.kWWk..kWWk...../.kkkk..kkkk.....", "kBCEW", deerPal);
    animalRight[AN_DEER][1] = s("..........k..k../.........kCCkCCk/.........kBBBBk./........kBBEBBk./..kkkkkkBBBBk.../kCBBBBBBBBk...../kBBBBBBBBBk...../.kBBBCCBBBk...../kBBk    kBBk    /kBBk     kBBk   .../.kWWk     kWWk../..kkk     kkk...", "kBCEW", deerPal);
    int[] rabPal = p(0xff2b2520, 0xfff2ebe1, 0xffc9b69c, 0xffe896a4, 0xff1c1614);
    animalRight[AN_RABBIT][0] = s("....kk.kk./....kPkPk./...kWWWWk./..kWWWEWPk/.kWWWWWWk./kWWTTWWk../kWWTTWWk../.kWWkWWk../.kkk.kkk..", "kWTPE", rabPal);
    animalRight[AN_RABBIT][1] = s(".....kk.kk/.....kPkPk/....kWWWWk/..kkWWWEWP/kWWWWWWWk./kWWTTTWWk./.kWWkkWWk./kWWk  kWWk/kkk    kkk", "kWTPE", rabPal);
    int[] foxPal = p(0xff2b170e, 0xffdb5e1d, 0xfff58438, 0xfff7f5ed, 0xff29201e);
    animalRight[AN_FOX][0] = s("........k..k../.......kOOkOk./..kkk..kOODODk/kWWOOkOOOOOk../kWWOOOOOOOOOk./.kOOOOOOOOOk../..kOOWWOOOk.../..kDDk.kDDk.../..kDDk.kDDk.../..kkkk.kkkk...", "kODW", foxPal);
    animalRight[AN_FOX][1] = s("........k..k../.......kOOkOk./.kkk...kOODODk/kWWOOkOOOOOk../kWWOOOOOOOOOk./.kOOOOOOOOOk../..kOOWWOOOk.../..kDDk  kDDk../.kDDk    kDDk./.kkk     kkk..", "kODW", foxPal);
    int[] chkPal = p(0xff26201a, 0xfff7f4ea, 0xffd4cbb8, 0xffdb342c, 0xfff0b435);
    animalRight[AN_CHICKEN][0] = s("....kk..../....kRRk../...kWWWWk./..kWWkWWYk/kWWWWWWk../kWWSSWWk../.kWWWWk.../..kYYk..../..kYYk..../..kkkk....", "kWSRY", chkPal);
    animalRight[AN_CHICKEN][1] = s("....kk..../....kRRk../...kWWWWk./..kWWkWWYk/kWWWWWWk../kWWSSWWk../.kWWWWk.../..kYkkYk../.kYk  kYk./.kkk  kkk.", "kWSRY", chkPal);
    for (int a = 0; a < 4; a++) { animalLeft[a][0] = flip(animalRight[a][0]); animalLeft[a][1] = flip(animalRight[a][1]); }

    ruinWallBmp = s("kkkkkGkkkkGkkkkk/kLLLLGgLLGgLLLLk/kLLMMGGMMGGMMLLk/kMMMMMMMMMMMMMMk/kkkkkkkkkkkkkkkk/kMMk  kMMk  kMMk/kMMk  kMMk  kMMk/kDDk  kDDk  kDDk/kkkkkkkkkkkkkkkk/kMMMMGMkkMGMMMMk/kDDMMGGMMGGMMDDk/kDDDDGGGGGGDDDDk/kDDDDDDGGDDDDDDk/kddddddddddddddk/kddddddddddddddk/kkkkkkkkkkkkkkkk", "kMDLGg", p(0xff22252b, 0xff6e747d, 0xff4f545c, 0xff9198a3, 0xff3b6932, 0xff579144));
    rubbleBmp = s("....kkkk....../..kkLLLLkk..../.kLLMMBBMMkk../kLMMMMBBMMMMk./kMMMDDDDDDMMDk/kDDDDDDDDDDDDk/.kkkkkkkkkkkk.", "kDMLB", p(0xff23262b, 0xff5a6068, 0xff818994, 0xffabb3bd, 0xff7a4939));

    wreckedCarBmp = s("....kkkkkkkkkkkkkk..../..kkGGGGGGGGGGGGGGkk../.kGGWWWWWWWWWWWWWWGGk./kRRRRRRRRRRRRRRRRRRRRk/kRRRRRRRRRRRRRRRRRRRRk/kDDDDDDDDDDDDDDDDDDDDk/kDDkkDDDDDDDDDDDDkkDDk/kDkDDkDDDDDDDDDDkDDkDk/.kkkk  kkkkkkkk  kkkk.", "kRDrGW", p(0xff1c1917, 0xff7d462b, 0xff59311e, 0xffa66544, 0xff4c6775, 0xff262a2e));
    workingCarBmp = s("....kkkkkkkkkkkkkk..../..kkBBBBBBBBBBBBBBkk../.kBBWWWWWWWWWWWWWWBBk./kGGGGGGGGGGGGGGGGGGGGk/kGGGGGGGGGGGGGGGGGGGGk/kDDDDDDDDDDDDDDDDDDDDk/kDDkkDDDDDDDDDDDDkkDDk/kDkDDkDDDDDDDDDDkDDkDk/.kkkk  kkkkkkkk  kkkk.", "kGDbBW", p(0xff1c1917, 0xff3b82f6, 0xff243447, 0xff1e40af, 0xff93c5fd, 0xff262a2e));

    trashCanBmp = s(".kkkkkkkk./kLLLLLLLLk/kMMMMMMMMk/kLLkLLkLLk/kMMkMMkMMk/kLLkLLkLLk/kMMMMMMMMk/.kkkkkkkk.", "kLM", p(0xff1a1d21, 0xff7a828e, 0xff545a63));
    streetlampBmp = s("..kkkkk../.kYYYYYk./kYYLYYYk./.kkkkkkk./...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../...kMk.../..kMMMk../..kkkkk..", "kMLY", p(0xff1c1f24, 0xff4f565e, 0xff77808a, 0xffffe380));
    spikeTrapBmp = s("kBkkkkkkkkkkkkBk/kBBSSSSSSSSSSBBk/kBSSMkkkkkkMSSBk/kBSkSSSSSSSSkSBk/kBSkSMkSSkMSkSBk/kBSkSSSSSSSSkSBk/kBSMkSSSSSSkMSBk/kBSSMkkkkkkMSSBk/kBSkSSSSSSSSkSBk/kBSkSMkSSkMSkSBk/kBSSSSSSSSSSSSBk/kbbSSSSSSSSSSbbk/kbbbbbbbbbbbbbbk/kkkkkkkkkkkkkkkk", "kBbMS", p(0xff241810, 0xff85542d, 0xff5c381c, 0xff8a949e, 0xffd2dce6));
    towerBmp = s("kkkkkkkkkkkkkkkk/kLLLLLLLLLLLLLLk/kLkkLLLLLLLLkkLk/kBBBBBBBBBBBBBBk/kkkkkkkkkkkkkkkk/.kBBBBMMMMBBBBk./.kBbbBMMMMBbbBk./.kBBBBDDDDbbbbk./.kkkkkkkkkkkkkk./.kBBkMMMMMMkBBk./.kbbkMLLLLMkbbk./.kBBkMMMMMMkBBk./.kbbkDDDDDDkbbk./..kBBkDDDDkBBk../..kbbkDDDDkbbk../..kbbkddddkbbk../..kkkkkkkkkkkk..", "kBbMD", p(0xff1f160f, 0xff9e6838, 0xff6b4423, 0xff87919b, 0xff5a626b));
    snowRockBmp = s("....kkkk....../..kkWWWWkk../.kWWLLLLWWk./kWLLMMMMLLWk/kWLMMMMMMMLWk/kLMMMMMMMMMLk/kMMMMDDDDMMDk/.kDDDDDDDDk./..kkkkkkkk..", "kLMWD", p(0xff23282e, 0xff737d87, 0xff9aa4b0, 0xffd4e2f0, 0xff5c646b));
    cactusBmp = s("....kGGk..../....kGGk..../....kGGk..../..kGGGGk..../..kGGGGk..../.kGGkGk..../.kGGk.Gk    /kGG   Gk..../kGG   Gk..../..kGGGGGk...", "kG", p(0xff24471f, 0xff488c3f));
    woodWallBmp = s("kkkkkkkkkkkkkkkk/kLLLLLLLLLLLLLLk/kLLLLLLLLLLLLLLk/kBBBBBBBBBBBBBBk/kkkkkkkkkkkkkkkk/kBBBBkBBBBkBBBBk/kBbbBkBbbBkBbbBk/kBBBBkBBBBkBBBBk/kbbbbkbbbbkbbbbk/kkkkkkkkkkkkkkkk/kBBkBBBBBBkBBBBk/kbbkBbbbbBkBbbBk/kBBkBBBBBBkBBBBk/kbbkbbbbbbkbbbbk/kbbbbbbbbbbbbbbk/kddddddddddddddk/kddddddddddddddk/kkkkkkkkkkkkkkkk", "kLBbd", p(0xff26170d, 0xffba834f, 0xff915c31, 0xff704322, 0xff543118));
    stoneWallBmp = s("kkkkkkkkkkkkkkkk/kLLLLLLLLLLLLLLk/kLLLLLLLLLLLLLLk/kMMMMMMMMMMMMMMk/kkkkkkkkkkkkkkkk/kMMMMMkMMMkMMMMk/kMLLLMkMLMkMLLMk/kMMMMMkMMMkMMMMk/kDDDDDkDDDkDDDDk/kkkkkkkkkkkkkkkk/kMMMkMMMMMMkMMMk/kMLMkMLLLLMkMLMk/kMMMkMMMMMMkMMMk/kDDDkDDDDDDkDDDk/kDDDDDDDDDDDDDDk/kddddddddddddddk/kddddddddddddddk/kkkkkkkkkkkkkkkk", "kLMDd", p(0xff1e2228, 0xffb4bec7, 0xff869099, 0xff626b73, 0xff495057));
    gateClosedBmp = s("kkkk        kkkk/kBBk        kBBk/kBBkkkkkkkkkkBBk/kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/kBBkkkkkkkkkkBBk/kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/kBBkIIkIIkIIkBBk/kBBkkkkkkkkkkBBk/kBBkBBBBBBBBkBBk/kBBkIIkIIkIIkBBk/kbbkIIkIIkIIkbbk/kbbkkkkkkkkkkbbk/kbbk        kbbk/kkkk        kkkk", "kBbI", p(0xff20160d, 0xff9c6638, 0xff6b4322, 0xff7d8a96));
    gateOpenBmp = s("kkkk        kkkk/kBBk        kBBk/kBBk        kBBk/kBBk        kBBk/kBBk        kBBk/kBBk        kBBk/kBBk        kBBk/kBBk        kBBk/kBBk        kBBk/kBBk        kBBk/kBBk        kBBk/kBBk        kBBk/kBBk        kBBk/kbbk        kbbk/kbbk        kbbk/kbbk        kbbk/kkkk        kkkk", "kBb", p(0xff20160d, 0xff9c6638, 0xff6b4322));

    chestBmp = s("...kkkkkkkkkk.../..kBBBBBBBBBBk../.kBBBBBBBBBBBBk./kBBSSSSSSSSSSBBk/kBBSSMkkkkMSSBBk/kBBSSSSSSSSSSBBk/kBBbbbbbbbbbbBBk/kBBbbbbbbbbbbBBk/kBBbbbbbbbbbbBBk/.kBBBBBBBBBBBBk./..kkkkkkkkkkkk..", "kBSbM", p(0xff211409, 0xff8a572a, 0xffe6b35a, 0xff5e3b1c, 0xffcfd8e3));

    int[] colPal = p(0xff1c140e, 0xff8c582e, 0xff633b1d, 0xff707985, 0xff3b94e8, 0xff8fd0ff);
    collectorBmps[0] = s("...kkkkkkkkkk.../..kBBBBBBBBBBk../.kBBddddddddBBk./kBBddddddddddBBk/kMMMMMMMMMMMMMMk/kBBBBBBBBBBBBBBk/kBBbbbbbbbbbbBBk/kMMMMMMMMMMMMMMk/kBBbbbbbbbbbbBBk/kBBbbbbbbbbbbBBk/kMMMMMMMMMMMMMMk/.kBBBBBBBBBBBBk./..kkkkkkkkkkkk..", "kBdMWL", colPal);
    collectorBmps[1] = s("...kkkkkkkkkk.../..kBBBBBBBBBBk../.kBBWWLLLLWWBBk./kBBWWWWWWWWWWBBk/kMMMMMMMMMMMMMMk/kBBBBBBBBBBBBBBk/kBBbbbbbbbbbbBBk/kMMMMMMMMMMMMMMk/kBBbbbbbbbbbbBBk/kBBbbbbbbbbbbBBk/kMMMMMMMMMMMMMMk/.kBBBBBBBBBBBBk./..kkkkkkkkkkkk..", "kBdMWL", colPal);
    collectorBmps[2] = s("...kkkkkkkkkk.../..kBWLLWWLLWWk../.kBWWWWWWWWWWBk./kBBWWWWWWWWWWBBk/kMMMMMMMMMMMMMMk/kBBBBBBBBBBBBBBk/kBBbbbbbbbbbbBBk/kMMMMMMMMMMMMMMk/kBBbbbbbbbbbbBBk/kBBbbbbbbbbbbBBk/kMMMMMMMMMMMMMMk/.kBBBBBBBBBBBBk./..kkkkkkkkkkkk..", "kBdMWL", colPal);

    int[] fPal = p(0xff201816, 0xffffe666, 0xffff8824, 0xffe03b1f, 0xff85522d, 0xff59341c, 0xff78818a, 0xffa6b0ba);
    campfireBmps[0] = s(".......kk......./......kYYk    /.....kOYYOk     /.....kROOYk     /    kRROYYOk    /    kRRROORk    /...kkBBRRBBkk.../..kSSBBBBBBSSk../.kSMMSbbbbSMMSk./.kSMMSkBBkSMMSk./.kSSSSkbbkSSSSk./..kSSkSSSSkSSk../...kSSSSSSSSk.../    kkkkkkkk    ", "kYORBbSM", fPal);
    campfireBmps[1] = s("        kk      /       kYYk     /      kOYYOk    /    kkROOYOk    /    kOYOYYOk    /    kRROOORk    /...kkBBRRBBkk.../..kSSBBBBBBSSk../.kSMMSbbbbSMMSk./.kSMMSkBBkSMMSk./.kSSSSkbbkSSSSk./..kSSkSSSSkSSk../...kSSSSSSSSk.../    kkkkkkkk    ", "kYORBbSM", fPal);

    pondFullBmp = s("......kkkkkkkkkkkk....../    kkBBBBBBBBBBBBkk    /..kkBBWWWWWWWWWWWWBBkk../.kBWWWWWWWWWWWWWWWWWWBk./.kBWWLLLLWWWWWWWWWWWWBk./kBWWLLWWWWWWWWLLWWWWWWBk/kBWWWWWWWWWWWLLLLGWWWWBk/kBWWWWWWDDDDWWWWGGWWWWBk/kBWWWWDDDDDDDDWWWWWWWWBk/kBWWWWWDDDDDDWWWWLLWWWBk/.kBWWWWWWWWWWWWWWLLWWBk./.kBWWWWWWLLWWWWWWWWWWBk./..kkBWWWWWWWWWWWWWWBkk../    kkBBBBBBBBBBBBkk    /      kkkkkkkkkkkk      ", "kBWDLG", p(0xff28381d, 0xff786643, 0xff2876bf, 0xff1c5799, 0xff7fd0ff, 0xff499432));
    pondDryBmp = s("......kkkkkkkkkkkk....../    kkBBBBBBBBBBBBkk    /..kkBBMMMMMMMMMMMMBBkk../.kBMMMMMMMMMMMMMMMMMMBk./.kBMMMMDDDDDDDDMMMMMMBk./kBMMMDDDDDDDDDDDDMMMMMBk/kBMMMDDDDWWDDDDDDMMMMMBk/kBMMMDDDWWWWDDDDDMMMMMBk/kBMMMMDDDDDDDDDDDMMMMMBk/kBMMMMMDDDDDDDDDMMMMMMBk/.kBMMMMMMMMMMMMMMMMMMBk./.kBMMMMMMMMMMMMMMMMMMBk./..kkBMMMMMMMMMMMMMMBkk../    kkBBBBBBBBBBBBkk    /      kkkkkkkkkkkk      ", "kBMDW", p(0xff2a3b1f, 0xff8c7d52, 0xff6e603d, 0xff54492e, 0xff3f6c8a));
    berryBushRipeBmp = buildBushSprite(18, 15, true);
    berryBushBareBmp = buildBushSprite(18, 15, false);
    logBmp = s("    kkkk  /...kCCCBk./..kCCBBbk./..kBBbbbk./.kBBbbbk../.kBbbbbk./kBBbbbk   /kBbbbk    /kBbbk     /kbbk     /.kk       ", "kbBC", p(0xff26170d, 0xff643d22, 0xff8a5733, 0xffd6a669));
    rockBmp = s("     kkkkkk     /...kkGGLLLLkk../..kGGGGLLMMMMkk./.kGGGMMMMMMLLLLk/kLLMMMMMMMMMMMMk/kMMMMMMMMDDDDMMk/kMMMMDDDDDDDDDDk./.kDDDDDDDDDDDDk./  kkkkkkkkkkkk  ", "kDMLG", p(0xff2e241d, 0xff594538, 0xff7d624f, 0xffa1846e, 0xff4c8f29));

    itemIcons[ITEM_WOOD] = logBmp;
    itemIcons[ITEM_STONE] = rockBmp;
    itemIcons[ITEM_RAGS] = s("..kkkkkk../.kWWWWWWk./kWWSSWWSSk/kWWkWWkWWk/kSSkSSkSSk/.kWW  SSk./  kk  kk  ", "kWS", p(0xff241f1a, 0xffe8dec8, 0xffbfa98c));
    itemIcons[ITEM_BANDAGE] = s("..kkkkkk../.kWWWWWWk./kWWWRRWWk./kWWRRRRWWk/kWWWRRWWk./.kWWWWWWk./  kkkkkk  ", "kWR", p(0xff1e242b, 0xfff5f7fa, 0xffd93838));
    itemIcons[ITEM_ALCOHOL] = s(".kkkkkkkk./kBBBBBBBBk/kBBWWWWBBk/kBWBBBBWBk/kBBWWWWBBk/kBBBBBBBBk/.kkkkkkkk.", "kBW", p(0xff1a222e, 0xff4596e6, 0xfff0f6fc));
    itemIcons[ITEM_ANTIBIOTICS] = s("..kkkkkk../..kWWWWk../..kkkkkk../.kOOOOOOk./kOOOWWOOOk/kOOOWWOOOk./.kOOOOOOk./  kkkkkk  ", "kWO", p(0xff241812, 0xfff2f5f7, 0xffe87a24));
    itemIcons[ITEM_SPLINT] = s("     kkk  /    kBBk../...kWWk.../..kBBk    /.kWWk     /kBBk     /kk       ", "kBW", p(0xff24160d, 0xff9c6334, 0xffe8dec8));
    itemIcons[ITEM_BERRIES] = s("...kGGk.../..kRRRRk./.kRRHRRRk./kRRRRRRRRk/.kRRddRRk./  kkkkkk  ", "kGRHd", p(0xff241111, 0xff4ba338, 0xffd92b2b, 0xffff8080, 0xff8f1d1d));
    itemIcons[ITEM_RATION] = s(".kkkkkkkk./kGGGGGGGGk/kGYYYYYYGk/kGGGGGGGGk/kGddddddGk/.kkkkkkkk.", "kGYd", p(0xff1a2117, 0xff4c7838, 0xffd4b550, 0xff365428));
    itemIcons[ITEM_WATER] = s("    kkkk  /..kBBBBk../.kBBBBBBk./kBBWWWWBBk/kBBBBBBBBk/kBBLLLLBBk/.kBBBBBBk./  kkkkkk  ", "kBWL", p(0xff141e2b, 0xff2e86de, 0xffd9f0ff, 0xff1b5a9e));
    itemIcons[ITEM_BATTERY] = s("    kkkk  /..kMMMMk../.kYYYYYYk./.kYYYYYYk./.kBBBBBBk./.kBBBBBBk./  kkkkkk  ", "kMYB", p(0xff1c1c20, 0xff9aa4b0, 0xfff5c438, 0xff2c3038));
    itemIcons[ITEM_SCRAP] = s("   kkkkk   /..kMMMMk../.kMMMMMMk./kMMddMMMMk/kMddddMMMk/.kMMMMMMk./  kkkkkk  ", "kMd", p(0xff1c1f24, 0xff8c96a3, 0xff5a626d));
    itemIcons[ITEM_FLASHLIGHT] = s("..kkkkkk../.kYYMMMMk./kYYYMMMMMk/.kYYMMMMk./  kkkkkk  ", "kYM", p(0xff1c1f24, 0xffffe366, 0xff545a63));
    itemIcons[ITEM_SPEAR] = s("       kk/      kSk/     kSk./    kGk  /...kGk   /..kGk    /.kGk     /kk      ", "kSG", p(0xff1b140d, 0xffcfdce8, 0xff875932));
    itemIcons[ITEM_SLEDGE] = s("    kkkk  /..kMMMMk../.kMMMMMMk./..kMMMMk  /...kGk   /...kGk   /...kGk   /...kkk    ", "kMG", p(0xff161a21, 0xff798394, 0xff59381d));
    itemIcons[ITEM_PISTOL] = s("..kkkkkkkk../.kMMMMMMMMk/kMMMMMMMMk./..kMMMMk   /..kBBBBk   /..kBBBBk   /  kkkkkk  ", "kMB", p(0xff1a1d21, 0xff666d78, 0xff6e4627));
    itemIcons[ITEM_AMMO] = s("    kkkk  /..kYYYYk../..kYYYYk../..kMMMMk../..kMMMMk../  kkkkkk  ", "kYM", p(0xff1c1f24, 0xffffd452, 0xffa88432));
    itemIcons[ITEM_REPAIRKIT] = s(".kkkkkkkkkk./kRRRRRRRRRRk/kRRWWWWWWk/kRRWkkWkkk/kRRWWWWWWk/kRRRRRRRRRRk/.kkkkkkkkkk.", "kRW", p(0xff1c1917, 0xffc43535, 0xffd5dde8));
    itemIcons[ITEM_BACKPACK] = s("..kkkkkk../.kGGGGGGk./kGGSSGGSSk/kGGGGGGGGk/kGSSSSSSGk/kGGGGGGGGk/.kkkkkkkk.", "kGS", p(0xff192116, 0xff4f6e3b, 0xffa8915b));

    int[] pPal = p(0xff1c1816, 0xff7c4b2a, 0xff5b351c, 0xffe8b78f, 0xff1f1f24, 0xff326fc4, 0xff224e8f, 0xff2e3440, 0xff543622);
    playerRight[0] = s("    kkkkkk    /...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../..kSSSSSSSSk.../  kkSSSSkk   /.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../...kPPPPPPk.../...kPPkkPPk.../...kPP  PPk.../...kRR  RRk.../  kkk  kkk...", "kHhSKBbPR", pPal);
    playerRight[1] = s("              /    kkkkkk    /...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../..kSSSSSSSSk.../  kkSSSSkk   /.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../...kPPPPPPk.../..kPPk  kPPk../..kRRk  kRRk../..kkk    kkk..", "kHhSKBbPR", pPal);
    playerLeft[0] = flip(playerRight[0]); playerLeft[1] = flip(playerRight[1]);

    int[] z0 = p(0xff1a1f18, 0xff88a67e, 0xff6b8763, 0xff1d231b, 0xff8a3638, 0xff612325, 0xff3e393d, 0xff2c2627);
    int[] z1 = p(0xff1c1f14, 0xffa8bd6e, 0xff849950, 0xffcc2222, 0xffb3682e, 0xff82461b, 0xff3a3c42, 0xff282422);
    int[] z2 = p(0xff15171c, 0xff5a7858, 0xff40573e, 0xffff3838, 0xff555066, 0xff3b3747, 0xff2c2f38, 0xff1f1d21);
    String zA = "    kkkkkk    /...kGGGGGGk.../..kGgGGGGGGk../..kGGKGGGGKk../..kGGGGGGGGk../   kkGGGGkk   /.kRRRRRRRRRRk./..kRRrRRRRGGGk/..kRRrRRRGGGGk/..kRRRRRRkkkk./...kPPPPPPk.../...kPPkkPPk.../...kPP  PPk.../...kdd  ddk.../  kkk  kkk...";
    String zB = "              /    kkkkkk    /...kGGGGGGk.../..kGgGGGGGGk../..kGGKGGGGKk../..kGGGGGGGGk../   kkGGGGkk   /.kRRRRRRRRRRk./..kRRrRRRRGGGk/..kRRrRRRGGGGk/..kRRRRRRkkkk./...kPPPPPPk.../.kPPk  kPPk../..kddk  kddk../..kkk    kkk..";
    zombieRight[0][0] = s(zA, "kGgKRrPd", z0); zombieRight[0][1] = s(zB, "kGgKRrPd", z0);
    zombieRight[1][0] = s(zA, "kGgKRrPd", z1); zombieRight[1][1] = s(zB, "kGgKRrPd", z1);
    zombieRight[2][0] = s("    kkkkkkkk    /...kGGGGGGGGk../..kGgGGGGGGGGk./..kGGGKGGGGKGk./..kGGGGGGGGGGk../   kkGGGGGGkk   /.kkRRRRRRRRRRkk./kRRRRrRRRRrRRGGG/kRRRRrRRRRrRRGGG/kRRRRRRRRRRRRkkk/..kRRRRRRRRRRk../..kPPPPkkPPPPk../..kPPPP  PPPPk../..kPPPP  PPPPk../..kdddd  ddddk../  kkkkk  kkkkk  ", "kGgKRrPd", z2);
    zombieRight[2][1] = s("                /    kkkkkkkk    /...kGGGGGGGGk../..kGgGGGGGGGGk./..kGGGKGGGGKGk./..kGGGGGGGGGGk../   kkGGGGGGkk   /.kkRRRRRRRRRRkk./kRRRRrRRRRrRRGGG/kRRRRrRRRRrRRGGG/kRRRRRRRRRRRRkkk/..kRRRRRRRRRRk../..kPPPPkkPPPPk../.kPPPPk  kPPPPk./.kddddk  kddddk./.kkkkk    kkkkk.", "kGgKRrPd", z2);
    for (int v = 0; v < 3; v++) { zombieLeft[v][0] = flip(zombieRight[v][0]); zombieLeft[v][1] = flip(zombieRight[v][1]); }

    iconHeart = s(".kk   kk./kRRk kRRk/kHRRkkRRk/kHRRRRRRk/kRRRRRRRk/.kRRRRRk./..kRRRk../...kRk.../    k    ", "kRH", p(0xff181014, 0xffd83b3b, 0xfff58080));
    iconHunger = s("    kkkk./...kMMMMk/..kMHMMMk/..kMMMMMk/.kkMMMMk./kBBkkk   /kBkk     /kkk      ", "kMHB", p(0xff20140a, 0xffc66f2b, 0xffe8964e, 0xffe8dec8));
    iconThirst = s("    k    /...kBk   /..kBBBk  /.kBHBBBk./.kBHBBBk./kBBBBBBBk/kBBBBBBBk/.kBBBBBk./  kkkkk  ", "kBH", p(0xff101c2a, 0xff3b94e8, 0xff94d2ff));
    iconStamina = s("     kkk./    kYYk./...kYYk../..kYYYYk./.kYYYYk../...kYYk../..kYYk.../..kYk    /  kk     ", "kY", p(0xff122414, 0xff7ae08e));
    iconGear = s("    kkk    /.kk kWk kk./kWWkkWkkWWk/.kWWWWWkk  /kkWWkkkWWkk/kWWk   kWWk/kkWWkkkWWkk/  kkWWWWk../kWWkkWkkWWk/.kk kWk kk./    kkk    ", "kW", p(0xff141820, 0xffd8e2f0));

    moodleBleed = s("    k    /...kRk   /.kRRRRk../kRRHRRRk./kRRRRRRk./kRRRRRRk./.kRRRRk../  kkkk   ", "kRH", p(0xff290a0d, 0xffe62e2e, 0xffff8f8f));
    moodleInfect = s("  kkkkk  /.kGGGGCk./kGGkGkGGk/kGGGGGGGk/.kGkGkGk./..kGGGk../  k k k  ", "kGC", p(0xff122410, 0xff62d945, 0xffb8ff9e));
    moodleExhaust = s("  kkkkk  /.kYYYYYk./kYkYYYkYk/kYYYYYYYk/kYYkkkYYk/.kYYYYYk./  kkkkk  ", "kY", p(0xff261b08, 0xffffc44d));
    moodleCold = s("    k    /.k kBk k./..kBBBk../kBBBBBBBk/..kBBBk../.k kBk k./    k    ", "kB", p(0xff0d2238, 0xff7ad2ff));
    moodleFracture = s(".kk  kk../kWWkkWWk./.kWWWWk../..kWWk.../..kRRk.../.kWWWWk./kWWkkWWk./.kk  kk..", "kWR", p(0xff24140a, 0xfff2ece1, 0xffff5e3a));
    moodleEncumb = s("   kkk   /..kMMMk../.kMMMMMk./kMMYYMMMk/kMMMMMMMk/kMMMMMMMk/.kkkkkkk.", "kMY", p(0xff241010, 0xffa66544, 0xffffc44d));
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
