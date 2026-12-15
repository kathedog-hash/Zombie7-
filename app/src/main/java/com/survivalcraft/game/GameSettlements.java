package com.survivalcraft.game;

import java.util.ArrayList;

public class GameSettlements {
  public static final int SET_OAKHAVEN = 0;
  public static final int SET_RUSTWATER = 1;
  public static final int SET_BELLTOWER = 2;

  public static final int COMP_CALEB = 0;
  public static final int COMP_MAYA = 1;
  public static final int COMP_HARROW = 2;
  public static final int COMP_BRICKS = 3;
  public static final int COMP_ELENA = 4;

  public static final int ROLE_COMPANION = 0;
  public static final int ROLE_TRADER = 1;
  public static final int ROLE_TOWNSFOLK = 2;

  public static class Settlement {
    public final int id;
    public final String name;
    public final String subtitle;
    public final float cx, cy, halfW, halfH;

    public Settlement(int id, String name, String subtitle, float cx, float cy, float halfW, float halfH) {
      this.id = id;
      this.name = name;
      this.subtitle = subtitle;
      this.cx = cx;
      this.cy = cy;
      this.halfW = halfW;
      this.halfH = halfH;
    }
  }

  public static final Settlement[] SETTLEMENTS = {
      new Settlement(SET_OAKHAVEN, "Oakhaven Junction", "Timber & Farm Co-Op", 320f, -280f, 108f, 92f),
      new Settlement(SET_RUSTWATER, "Rustwater Depot", "Mechanic & Scavenger Outpost", -360f, 240f, 108f, 92f),
      new Settlement(SET_BELLTOWER, "Belltower Sanctuary", "Clinic & Radio Archive", 380f, 320f, 108f, 92f)
  };

  public static class TradeOffer {
    public final int giveItem, giveCount, getItem, getCount;
    public final String label;

    public TradeOffer(int giveItem, int giveCount, int getItem, int getCount, String label) {
      this.giveItem = giveItem;
      this.giveCount = giveCount;
      this.getItem = getItem;
      this.getCount = getCount;
      this.label = label;
    }
  }

  public static class Npc {
    public final int id, settlementId, roleType, companionId, spriteStyle;
    public final String name, role, bio;
    public final float homeX, homeY;
    public final boolean ranged;
    public final int baseDamage;
    public final int favFoodItem;
    public final String greeting, outbreakLore, rumorLore, secretLore, questTitle, questDesc;
    public final TradeOffer[] trades;

    public float x, y, vx, vy, attackCooldown, hitFlash, wanderTimer, wx, wy;
    public int hp = 100, maxHp = 100;
    public boolean facingRight = true, moving = false;

    public boolean recruited = false, waiting = false, atBase = false, downed = false;
    public int affinity = 0, questKills = 0;
    public boolean questComplete = false;
    public float downedTimer = 0f;
    public int equippedWeapon = -1;
    public final GameView.InvSlot[] packSlots = new GameView.InvSlot[20];

    public Npc(int id, int settlementId, int roleType, int companionId, int spriteStyle,
               String name, String role, String bio, float homeX, float homeY,
               boolean ranged, int baseDamage, int favFoodItem,
               String greeting, String outbreakLore, String rumorLore, String secretLore,
               String questTitle, String questDesc, TradeOffer[] trades) {
      this.id = id;
      this.settlementId = settlementId;
      this.roleType = roleType;
      this.companionId = companionId;
      this.spriteStyle = spriteStyle;
      this.name = name;
      this.role = role;
      this.bio = bio;
      this.homeX = homeX;
      this.homeY = homeY;
      this.x = homeX;
      this.y = homeY;
      this.wx = homeX;
      this.wy = homeY;
      this.ranged = ranged;
      this.baseDamage = baseDamage;
      this.favFoodItem = favFoodItem;
      this.greeting = greeting;
      this.outbreakLore = outbreakLore;
      this.rumorLore = rumorLore;
      this.secretLore = secretLore;
      this.questTitle = questTitle;
      this.questDesc = questDesc;
      this.trades = trades;
      for (int i = 0; i < packSlots.length; i++) packSlots[i] = new GameView.InvSlot();
    }
  }

  public final ArrayList<Npc> npcs = new ArrayList<>();

  public static boolean isInsideAnySettlement(float wx, float wy, float pad) {
    for (Settlement s : SETTLEMENTS) {
      if (wx >= s.cx - s.halfW - pad && wx <= s.cx + s.halfW + pad
          && wy >= s.cy - s.halfH - pad && wy <= s.cy + s.halfH + pad) {
        return true;
      }
    }
    return false;
  }

  public static Settlement getSettlementAt(float wx, float wy) {
    for (Settlement s : SETTLEMENTS) {
      if (wx >= s.cx - s.halfW && wx <= s.cx + s.halfW
          && wy >= s.cy - s.halfH && wy <= s.cy + s.halfH) {
        return s;
      }
    }
    return null;
  }

  public Npc getActiveCompanion() {
    for (Npc n : npcs) {
      if (n.companionId >= 0 && n.recruited && !n.atBase) return n;
    }
    return null;
  }

  public static String getPerkName(int compId) {
    switch (compId) {
      case COMP_CALEB: return "Tracker";
      case COMP_MAYA: return "Tinkerer";
      case COMP_HARROW: return "Field Surgeon";
      case COMP_BRICKS: return "Pack Mule";
      case COMP_ELENA: return "Ghost Step";
      default: return "";
    }
  }

  public static String getPerkDesc(int compId) {
    switch (compId) {
      case COMP_CALEB: return "Reveals zombies & animals further on Minimap";
      case COMP_MAYA: return "Cars use 25% less fuel & hit harder";
      case COMP_HARROW: return "Auto-bandages Bleed & slows Infection below 60% HP";
      case COMP_BRICKS: return "+10kg carry weight, +20 pack slots & draws aggro";
      case COMP_ELENA: return "30% smaller zombie detection radius (Stealth)";
      default: return "";
    }
  }

  public void resetNpcs() {
    npcs.clear();

    npcs.add(new Npc(
        0, SET_OAKHAVEN, ROLE_COMPANION, COMP_CALEB, 0,
        "Caleb Vance", "Ex-Park Ranger",
        "Blames himself for failing to evacuate campers when the sirens went off.",
        290f, -265f, true, 2, GameView.ITEM_COOKED_FISH,
        "Keep your eyes on the treeline. Even quiet woods aren't empty anymore.",
        "Day 1, the state park radios jammed with emergency codes. By dusk, hikers started stumbling out of the fog.",
        "I've tracked migrations heading toward Rustwater Depot to the southwest. Keep your map open.",
        "I still carry the park lodge master key. If we clear 8 dead together, I'll know we can hold this valley.",
        "Clear the Woods", "Defeat 8 zombies with Caleb following you.",
        null
    ));

    npcs.add(new Npc(
        1, SET_OAKHAVEN, ROLE_COMPANION, COMP_BRICKS, 1,
        "Bricks Miller", "Former Linebacker",
        "Kept an entire elementary school safe until their gym walls gave out.",
        348f, -260f, false, 3, GameView.ITEM_COOKED_MEAT,
        "Hey! Good to see someone still standing. Need heavy lifting or a human shield?",
        "Started at the stadium game. First folks thought it was heatstroke—until someone bit a paramedic.",
        "Heard mechanics at Rustwater Depot (-360, 240) still keep blue sedans running for food.",
        "Those kids trusted me to hold the line. Stick with me through 8 fights and I'll carry anything you find.",
        "Hold the Line", "Survive 8 zombie kills with Bricks at your side.",
        null
    ));

    npcs.add(new Npc(
        2, SET_OAKHAVEN, ROLE_TRADER, -1, 2,
        "Martha Jenkins", "Co-Op Seed Trader",
        "Runs Oakhaven's greenhouse and livestock pens.",
        318f, -298f, false, 1, GameView.ITEM_WHEAT,
        "Welcome to Oakhaven Junction! Bring fish, meat, or grain and I'll set your farm up right.",
        "We felled half the mill's pine logs on Day 3 and walled the road before the city fell.",
        "Plant crops near lakes or rain barrels—they grow twice as fast. Belltower Sanctuary is southeast (380, 320).",
        "Every seed packet keeps another family fed through winter.",
        "", "",
        new TradeOffer[]{
            new TradeOffer(GameView.ITEM_WOOD, 3, GameView.ITEM_SEEDS, 4, "3 Wood -> 4 Wheat Seeds"),
            new TradeOffer(GameView.ITEM_RAW_FISH, 1, GameView.ITEM_CARROT, 3, "1 Raw Fish -> 3 Carrots"),
            new TradeOffer(GameView.ITEM_COOKED_MEAT, 1, GameView.ITEM_POTATO, 4, "1 Cooked Meat -> 4 Potatoes"),
            new TradeOffer(GameView.ITEM_WHEAT, 2, GameView.ITEM_SAPLING, 3, "2 Wheat -> 3 Saplings"),
            new TradeOffer(GameView.ITEM_SCRAP, 2, GameView.ITEM_HOE, 1, "2 Scrap -> 1 Wooden Hoe"),
            new TradeOffer(GameView.ITEM_WHEAT, 3, GameView.ITEM_RATION, 1, "3 Wheat -> 1 Field Ration")
        }
    ));

    npcs.add(new Npc(
        3, SET_OAKHAVEN, ROLE_TOWNSFOLK, -1, 3,
        "Old Man Boone", "Mill Foreman",
        "Built the timber barricades on Day 3 of the outbreak.",
        278f, -295f, false, 2, GameView.ITEM_BREAD,
        "Logs are thick, watchtowers are loaded. Catch your breath by our fire, traveler.",
        "Saw the highway gridlock from the mill roof. Nobody believed the radio till smoke rose over the skyline.",
        "Belltower Sanctuary southeast of here (380, 320) still has real antibiotics—if you can afford the barter.",
        "Don't waste daylight. Chop trees, replant saplings, and wall your camp before nightfall.",
        "", "", null
    ));

    npcs.add(new Npc(
        4, SET_RUSTWATER, ROLE_COMPANION, COMP_MAYA, 4,
        "Maya Lin", "Grease Monkey",
        "Used to tune street cars; searching for her brother who drove east toward the military checkpoint.",
        -388f, 252f, true, 2, GameView.ITEM_BATTERY,
        "Hands off the manifold unless you've got spare batteries or a wrench.",
        "I was under a pickup lift when the sirens started. My brother took the east highway and never called back.",
        "Oakhaven Junction (320, -280) has fresh fish and lumber. Good spot if you're building up a base.",
        "Help me take down 8 infected out on the roads. Maybe one of them dropped my brother's dog tags.",
        "Road Warrior", "Eliminate 8 zombies with Maya riding or fighting alongside you.",
        null
    ));

    npcs.add(new Npc(
        5, SET_RUSTWATER, ROLE_TRADER, -1, 5,
        "Sal 'Sparky' Reyes", "Depot Mechanic & Trader",
        "Keeps the last working vehicles running in exchange for food and fresh water.",
        -335f, 224f, false, 1, GameView.ITEM_COOKED_MEAT,
        "Need juice for a dead sedan, bullets, or a bucket? Bring me hot food or scrap.",
        "Truckers rolled in on Day 2 with blown tires and empty tanks. We welded steel plates over the rail yard gate.",
        "Batteries recharge both flashlights and car engines—press [R] or tap FUEL+ near a working car.",
        "Good steel beats luck every night of the week.",
        "", "",
        new TradeOffer[]{
            new TradeOffer(GameView.ITEM_COOKED_MEAT, 1, GameView.ITEM_BATTERY, 2, "1 Cooked Meat -> 2 Batteries"),
            new TradeOffer(GameView.ITEM_COOKED_FISH, 1, GameView.ITEM_AMMO, 8, "1 Cooked Fish -> 8 Ammo"),
            new TradeOffer(GameView.ITEM_WHEAT, 3, GameView.ITEM_SCRAP, 3, "3 Wheat -> 3 Scrap Metal"),
            new TradeOffer(GameView.ITEM_RAW_MEAT, 3, GameView.ITEM_REPAIRKIT, 1, "3 Raw Meat -> 1 Car Repair Kit"),
            new TradeOffer(GameView.ITEM_BREAD, 2, GameView.ITEM_BUCKET, 1, "2 Fresh Bread -> 1 Metal Bucket"),
            new TradeOffer(GameView.ITEM_WOOD, 4, GameView.ITEM_ROD, 1, "4 Wood -> 1 Fishing Rod")
        }
    ));

    npcs.add(new Npc(
        6, SET_RUSTWATER, ROLE_TOWNSFOLK, -1, 6,
        "Big Joe Kowalski", "Depot Gate Guard",
        "Watches the rail yard perimeter and tracks road bounties.",
        -358f, 272f, true, 2, GameView.ITEM_RATION,
        "Gate's open for traders. Keep your weapon holstered unless a runner gets through the wire.",
        "Lost half my rig crew at the county bridge. Only made it here because Maya hotwired an old flatbed.",
        "There's a walled church clinic called Belltower Sanctuary way east at (380, 320). Watch the dark woods.",
        "If you fix a wrecked car with a Repair Kit, your companion hops right in with you.",
        "", "", null
    ));

    npcs.add(new Npc(
        7, SET_BELLTOWER, ROLE_COMPANION, COMP_HARROW, 7,
        "Doc Harrow", "Field Medic",
        "Worked the ER during the first 48 hours; knows dark secrets about the early quarantine orders.",
        352f, 336f, true, 2, GameView.ITEM_ALCOHOL,
        "Show me your hands—any bites or open cuts? Keep clean bandages close.",
        "The quarantine order wasn't containment. They locked the ER doors from the outside before anyone tested positive.",
        "If you're bitten or bleeding, fresh cow's milk or antibiotics can stop an infection before it spreads.",
        "Help me clear 8 infected near the roads so we can recover more clinic supplies.",
        "Triage Run", "Kill 8 zombies while Doc Harrow travels with you.",
        null
    ));

    npcs.add(new Npc(
        8, SET_BELLTOWER, ROLE_COMPANION, COMP_ELENA, 8,
        "Sister Elena", "Radio Archivist",
        "Intercepted the final military broadcast before the grid went dark—and knows where the crash site is.",
        408f, 336f, true, 2, GameView.ITEM_MILK,
        "Peace be with you. Even in the dark, there are still voices on the shortwave.",
        "The bells rang for three days straight when the city fell. We brought the wounded inside and stacked stone.",
        "My crossbow doesn't draw crowds like gunfire. Move quietly and the dead walk right past.",
        "On Band 4, the final military convoy reported a downed chopper east of the ridge before static took them.",
        "Silent Watch", "Survive 8 zombie kills with Sister Elena.",
        null
    ));

    npcs.add(new Npc(
        9, SET_BELLTOWER, ROLE_TRADER, -1, 9,
        "Nurse Clara", "Sanctuary Doctor & Trader",
        "Led the evacuation of the town clinic and rations Belltower's medical supplies.",
        378f, 298f, false, 1, GameView.ITEM_BREAD,
        "Are you hurt? We trade sterile meds and clean water for farm produce and cooked food.",
        "We hauled every crate of antibiotics out of the county hospital before the power died.",
        "Don't use dirty rags on a deep cut unless you wipe it with alcohol first—otherwise infection sets in fast.",
        "Oakhaven Junction (320, -280) grows the grain that keeps our patients alive.",
        "", "",
        new TradeOffer[]{
            new TradeOffer(GameView.ITEM_WHEAT, 2, GameView.ITEM_BANDAGE, 2, "2 Wheat -> 2 Sterile Bandages"),
            new TradeOffer(GameView.ITEM_COOKED_FISH, 1, GameView.ITEM_ALCOHOL, 2, "1 Cooked Fish -> 2 Alcohol Wipes"),
            new TradeOffer(GameView.ITEM_COOKED_MEAT, 1, GameView.ITEM_ANTIBIOTICS, 1, "1 Cooked Meat -> 1 Antibiotics"),
            new TradeOffer(GameView.ITEM_EGG, 2, GameView.ITEM_SPLINT, 1, "2 Eggs -> 1 Wooden Splint"),
            new TradeOffer(GameView.ITEM_CARROT, 2, GameView.ITEM_WATER, 2, "2 Carrots -> 2 Clean Water"),
            new TradeOffer(GameView.ITEM_SCRAP, 3, GameView.ITEM_BANDAGE, 3, "3 Scrap -> 3 Sterile Bandages")
        }
    ));

    npcs.add(new Npc(
        10, SET_BELLTOWER, ROLE_TOWNSFOLK, -1, 10,
        "Archivist Thomas", "Retired Radio Operator",
        "Collects pre-outbreak notes, weather logs, and encrypted military frequencies.",
        348f, 304f, false, 1, GameView.ITEM_COOKED_FISH,
        "Static on every channel tonight... except one repeating beacon every hour.",
        "We've archived 42 survivor tapes. Nearly all of them warn about staying outdoors after dusk.",
        "Rustwater Depot (-360, 240) has spare batteries if your flashlight or radio runs dry.",
        "Record what you see out there. Someone has to remember how the world looked before.",
        "", "", null
    ));
  }

  public void populateSettlementBuildings(GameBuildings mgr) {
    mgr.buildings.add(new GameBuildings.Building(244f, -356f, 88f, 62f, GameBuildings.TYPE_HARDWARE, GameBuildings.BIOME_GRASS, "Oakhaven Mill"));
    mgr.buildings.add(new GameBuildings.Building(338f, -356f, 76f, 62f, GameBuildings.TYPE_FAMILY_HOUSE, GameBuildings.BIOME_GRASS, "Co-Op Lodge"));

    mgr.buildings.add(new GameBuildings.Building(-442f, 162f, 88f, 62f, GameBuildings.TYPE_HARDWARE, GameBuildings.BIOME_CITY, "Rustwater Garage"));
    mgr.buildings.add(new GameBuildings.Building(-336f, 162f, 80f, 62f, GameBuildings.TYPE_DINER, GameBuildings.BIOME_CITY, "Rail Diner"));

    mgr.buildings.add(new GameBuildings.Building(302f, 242f, 84f, 64f, GameBuildings.TYPE_CLINIC, GameBuildings.BIOME_GRASS, "Belltower Clinic"));
    mgr.buildings.add(new GameBuildings.Building(396f, 242f, 78f, 64f, GameBuildings.TYPE_PHARMACY, GameBuildings.BIOME_GRASS, "Old Sanctuary"));
  }

  public ArrayList<int[]> getSettlementStructureSpecs() {
    ArrayList<int[]> list = new ArrayList<>();
    for (Settlement s : SETTLEMENTS) {
      int minGx = (int) Math.floor((s.cx - s.halfW) / 16f);
      int maxGx = (int) Math.floor((s.cx + s.halfW) / 16f);
      int minGy = (int) Math.floor((s.cy - s.halfH) / 16f);
      int maxGy = (int) Math.floor((s.cy + s.halfH) / 16f);
      int midGx = (minGx + maxGx) / 2;
      int midGy = (minGy + maxGy) / 2;
      int wallType = (s.id == SET_OAKHAVEN) ? 0 : 1;

      for (int gx = minGx; gx <= maxGx; gx++) {
        for (int gy = minGy; gy <= maxGy; gy++) {
          boolean onPerimeter = (gx == minGx || gx == maxGx || gy == minGy || gy == maxGy);
          if (!onPerimeter) continue;
          boolean isCorner = (gx == minGx || gx == maxGx) && (gy == minGy || gy == maxGy);
          boolean isGate = (Math.abs(gx - midGx) <= 1 && (gy == maxGy || gy == minGy))
              || (Math.abs(gy - midGy) <= 1 && (gx == minGx || gx == maxGx));
          int type = isCorner ? 5 : (isGate ? 2 : wallType);
          list.add(new int[]{gx, gy, type});
        }
      }
      list.add(new int[]{midGx, midGy, 3});
      if (s.id == SET_OAKHAVEN) {
        list.add(new int[]{midGx - 3, midGy + 2, 6});
      }
    }
    return list;
  }

  public ArrayList<int[]> getOakhavenFarmSpecs() {
    ArrayList<int[]> farms = new ArrayList<>();
    int baseGx = (int) Math.floor(320f / 16f) + 2;
    int baseGy = (int) Math.floor(-280f / 16f) + 1;
    for (int ox = 0; ox < 3; ox++) {
      for (int oy = 0; oy < 2; oy++) {
        farms.add(new int[]{baseGx + ox, baseGy + oy, (ox + oy) % 3});
      }
    }
    return farms;
  }

  public String getDialogueBody(Npc npc, int branch, float dayTime, boolean raining) {
    if (branch == 1) return npc.outbreakLore;
    if (branch == 2) return npc.rumorLore;
    if (branch == 3) {
      if (npc.companionId >= 0) {
        if (npc.questComplete) {
          return npc.secretLore + " [Quest Complete! Affinity Bonus Active]";
        }
        return npc.secretLore + " (Quest: " + npc.questDesc + " [" + npc.questKills + "/8])";
      }
      return npc.secretLore;
    }
    boolean isNight = (dayTime >= 0.65f || dayTime < 0.08f);
    if (npc.companionId >= 0 && npc.recruited) {
      if (raining) return "Stay dry out here—rain masks footsteps, so watch the treeline.";
      if (isNight) return "Nightfall already. Keep your flashlight ready and stay close to cover.";
      return npc.greeting + " (Affinity: " + npc.affinity + " | Perk: " + getPerkName(npc.companionId) + ")";
    }
    return npc.greeting;
  }
}
