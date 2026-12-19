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
      new Settlement(SET_OAKHAVEN, "Oakhaven Junction", "Timber & Farm Co-Op", 5200f, -4800f, 248f, 208f),
      new Settlement(SET_RUSTWATER, "Rustwater Depot", "Mechanic & Scavenger Outpost", -15000f, 11000f, 248f, 208f),
      new Settlement(SET_BELLTOWER, "Belltower Sanctuary", "Clinic & Radio Archive", 28000f, 24000f, 248f, 208f)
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
    Settlement oak = SETTLEMENTS[SET_OAKHAVEN];
    Settlement rust = SETTLEMENTS[SET_RUSTWATER];
    Settlement bell = SETTLEMENTS[SET_BELLTOWER];

    // --- OAKHAVEN JUNCTION (6 People + Defense Guards) ---
    npcs.add(new Npc(
        0, SET_OAKHAVEN, ROLE_COMPANION, COMP_CALEB, 0,
        "Caleb Vance", "Ex-Park Ranger",
        "Blames himself for failing to evacuate campers when the sirens went off.",
        oak.cx - 58f, oak.cy - 18f, true, 2, GameView.ITEM_COOKED_FISH,
        "Keep your eyes on the treeline. Even quiet woods aren't empty anymore.",
        "Day 1, the state park radios jammed with emergency codes. By dusk, hikers started stumbling out of the fog.",
        "I've tracked migrations heading toward Rustwater Depot far to the southwest.",
        "I still carry the park lodge master key. Clear 8 dead with me and we'll hold this valley.",
        "Clear the Woods", "Defeat 8 zombies with Caleb following you.", null
    ));

    npcs.add(new Npc(
        1, SET_OAKHAVEN, ROLE_COMPANION, COMP_BRICKS, 1,
        "Bricks Miller", "Former Linebacker",
        "Kept an entire elementary school safe until their gym walls gave out.",
        oak.cx + 22f, oak.cy - 18f, false, 3, GameView.ITEM_COOKED_MEAT,
        "Hey! Good to see someone still standing. Need heavy lifting or a human shield?",
        "Started at the stadium game. First folks thought it was heatstroke—until someone bit a paramedic.",
        "Heard mechanics at Rustwater Depot keep sedans running if you haul them hot food.",
        "Stick with me through 8 fights and I'll carry anything you find.",
        "Hold the Line", "Survive 8 zombie kills with Bricks at your side.", null
    ));

    npcs.add(new Npc(
        2, SET_OAKHAVEN, ROLE_TRADER, -1, 2,
        "Martha Jenkins", "Co-Op Seed & Bounty Trader",
        "Runs Oakhaven's greenhouse and posts Wanted Bounties on raider camps.",
        oak.cx + 56f, oak.cy - 42f, false, 1, GameView.ITEM_WHEAT,
        "Welcome to Oakhaven Junction! Take a bounty contract or trade farm goods.",
        "We felled half the mill's pine logs on Day 3 and walled the road before the city fell.",
        "Check our Bounty Board trades for high-value contracts against Ironjaw and Blackwood camps.",
        "Every seed packet keeps another family fed through winter.",
        "", "",
        new TradeOffer[]{
            new TradeOffer(GameView.ITEM_WOOD, 3, GameView.ITEM_SEEDS, 4, "3 Wood -> 4 Wheat Seeds"),
            new TradeOffer(GameView.ITEM_RAW_FISH, 1, GameView.ITEM_CARROT, 3, "1 Raw Fish -> 3 Carrots"),
            new TradeOffer(GameView.ITEM_COOKED_MEAT, 1, GameView.ITEM_POTATO, 4, "1 Cooked Meat -> 4 Potatoes"),
            new TradeOffer(GameView.ITEM_SCRAP, 2, GameView.ITEM_HOE, 1, "2 Scrap -> 1 Wooden Hoe"),
            new TradeOffer(GameView.ITEM_CASH, 100, GameView.ITEM_GUN_BOLT, 1, "Bounty Contract: $100 -> Bolt Rifle"),
            new TradeOffer(GameView.ITEM_CASH, 180, GameView.ITEM_GUN_CARBINE, 1, "Bounty Contract: $180 -> Carbine")
        }
    ));

    npcs.add(new Npc(
        3, SET_OAKHAVEN, ROLE_TOWNSFOLK, -1, 3,
        "Old Man Boone", "Mill Foreman",
        "Built the timber barricades on Day 3 of the outbreak.",
        oak.cx - 88f, oak.cy - 22f, false, 2, GameView.ITEM_BREAD,
        "Logs are thick, gardens are growing, and our town guards keep the perimeter clear.",
        "Saw the highway gridlock from the mill roof before smoke rose over the skyline.",
        "Belltower Sanctuary way southeast still has real antibiotics if you can afford the barter.",
        "Check the Big Cabin out east—we stored extra supplies inside the rooms.",
        "", "", null
    ));

    npcs.add(new Npc(
        11, SET_OAKHAVEN, ROLE_TOWNSFOLK, -1, 6,
        "Hannah Cole", "Co-Op Gardener",
        "Tends the 24-plot wheat, carrot, and potato garden inside Oakhaven.",
        oak.cx + 75f, oak.cy + 94f, false, 1, GameView.ITEM_CARROT,
        "Our garden feeds everyone behind these walls. Help yourself to water from the rain barrels.",
        "We hauled topsoil in wheelbarrows before the bridges went out.",
        "Always mark settlements with a Waypoint on your map so you don't lose them in the dark.",
        "Keep a few spare seeds at base—five trees usually give you at least one sapling.",
        "", "", null
    ));

    npcs.add(new Npc(
        12, SET_OAKHAVEN, ROLE_TOWNSFOLK, -1, 5,
        "Deputy Wade", "Gate Guard",
        "Watches the south road and mans the defense turret.",
        oak.cx - 18f, oak.cy + 148f, true, 3, GameView.ITEM_RATION,
        "Gates hold against the dead. Our town guards shoot on sight if raiders test us.",
        "Ran out of squad cars by Day 4, so we salvaged two sedans right into the courtyard.",
        "Watch out for Raider camps out in the wilds—they're armed.",
        "Mark your base with a Bed before exploring far.",
        "", "", null
    ));

    // --- RUSTWATER DEPOT (5 People + Defense Guards) ---
    npcs.add(new Npc(
        4, SET_RUSTWATER, ROLE_COMPANION, COMP_MAYA, 4,
        "Maya Lin", "Grease Monkey",
        "Used to tune street cars; searching for her brother who drove east.",
        rust.cx - 58f, rust.cy + 14f, true, 2, GameView.ITEM_BATTERY,
        "Hands off the manifold unless you've got spare gas cans or a wrench.",
        "I was under a pickup lift when the sirens started. My brother took the east highway.",
        "Oakhaven Junction northeast has fresh crops and lumber.",
        "Help me take down 8 infected out on the roads.",
        "Road Warrior", "Eliminate 8 zombies with Maya riding or fighting alongside you.", null
    ));

    npcs.add(new Npc(
        5, SET_RUSTWATER, ROLE_TRADER, -1, 5,
        "Sal 'Sparky' Reyes", "Depot Mechanic & Trader",
        "Keeps the last working vehicles running in exchange for food and fresh water.",
        rust.cx + 30f, rust.cy - 18f, false, 1, GameView.ITEM_COOKED_MEAT,
        "Need gas cans, a storage box for your trunk, or a repair kit? Bring me hot food or scrap.",
        "Truckers rolled in on Day 2 with blown tires and empty tanks. We welded steel over the gate.",
        "Refill empty gas cans right here at our Gas Station pump—and keep spares in your trunk!",
        "Good steel beats luck every night of the week.",
        "", "",
        new TradeOffer[]{
            new TradeOffer(GameView.ITEM_COOKED_MEAT, 1, GameView.ITEM_BATTERY, 2, "1 Cooked Meat -> 2 Batteries"),
            new TradeOffer(GameView.ITEM_COOKED_FISH, 1, GameView.ITEM_AMMO, 8, "1 Cooked Fish -> 8 Ammo"),
            new TradeOffer(GameView.ITEM_BREAD, 2, GameView.ITEM_GAS_FULL, 1, "2 Fresh Bread -> 1 Full Gas Can"),
            new TradeOffer(GameView.ITEM_RAW_MEAT, 3, GameView.ITEM_REPAIRKIT, 1, "3 Raw Meat -> 1 Car Repair Kit"),
            new TradeOffer(GameView.ITEM_WHEAT, 3, GameView.ITEM_SCRAP, 3, "3 Wheat -> 3 Scrap Metal"),
            new TradeOffer(GameView.ITEM_WOOD, 4, GameView.ITEM_STORAGE_BOX, 1, "4 Wood -> 1 Storage Box")
        }
    ));

    npcs.add(new Npc(
        6, SET_RUSTWATER, ROLE_TOWNSFOLK, -1, 6,
        "Big Joe Kowalski", "Depot Perimeter Guard",
        "Watches the rail yard perimeter and tracks road bounties.",
        rust.cx - 8f, rust.cy + 148f, true, 3, GameView.ITEM_RATION,
        "Gate's open for traders. Our rail guards keep the raiders guessing.",
        "Lost half my rig crew at the county bridge. Only made it here because Maya hotwired a flatbed.",
        "There's a walled church clinic called Belltower Sanctuary far southeast.",
        "Install a Storage Box in your car to double its trunk space.",
        "", "", null
    ));

    npcs.add(new Npc(
        13, SET_RUSTWATER, ROLE_TOWNSFOLK, -1, 1,
        "Toby 'Wrench' Vance", "Salvage Runner",
        "Strips highway wrecks for spare headlights, spark plugs, and scrap.",
        rust.cx + 76f, rust.cy + 54f, false, 2, GameView.ITEM_SCRAP,
        "You drove all the way out here? Check our garage lot and Big Cabin—we keep cars fueled inside.",
        "We dragged three rusted frames behind these walls before the second wave hit.",
        "Keep a Car Trunk loaded with Full Gas Cans and Scrap Metal on long drives.",
        "Every mile matters when night falls.",
        "", "", null
    ));

    npcs.add(new Npc(
        14, SET_RUSTWATER, ROLE_TOWNSFOLK, -1, 2,
        "Nora Chen", "Quartermaster",
        "Manages Rustwater's courtyard vegetable patch and fuel drums.",
        rust.cx - 80f, rust.cy + 16f, false, 1, GameView.ITEM_POTATO,
        "Even mechanics gotta eat. We squeezed a potato patch behind the gas lot.",
        "Traded two alternators to Oakhaven for seed sacks last month.",
        "Don't forget to pin Rustwater on your map before heading out.",
        "Stay safe on the roads.",
        "", "", null
    ));

    // --- BELLTOWER SANCTUARY (5 People + Defense Guards) ---
    npcs.add(new Npc(
        7, SET_BELLTOWER, ROLE_COMPANION, COMP_HARROW, 7,
        "Doc Harrow", "Field Medic",
        "Worked the ER during the first 48 hours; knows dark secrets about the quarantine.",
        bell.cx - 56f, bell.cy + 22f, true, 2, GameView.ITEM_ALCOHOL,
        "Show me your hands—any bites or open cuts? Keep clean bandages close.",
        "The quarantine order wasn't containment. They locked the ER doors from the outside.",
        "Fresh cow's milk or antibiotics can stop an infection before it spreads.",
        "Help me clear 8 infected near the roads so we can recover more clinic supplies.",
        "Triage Run", "Kill 8 zombies while Doc Harrow travels with you.", null
    ));

    npcs.add(new Npc(
        8, SET_BELLTOWER, ROLE_COMPANION, COMP_ELENA, 8,
        "Sister Elena", "Radio Archivist",
        "Intercepted the final military broadcast before the grid went dark.",
        bell.cx + 58f, bell.cy - 18f, true, 2, GameView.ITEM_MILK,
        "Peace be with you. Even in the dark, there are still voices on the shortwave.",
        "The bells rang for three days straight when the city fell.",
        "My crossbow doesn't draw crowds like gunfire. Move quietly and the dead walk past.",
        "The final military convoy reported a downed chopper east of the ridge.",
        "Silent Watch", "Survive 8 zombie kills with Sister Elena.", null
    ));

    npcs.add(new Npc(
        9, SET_BELLTOWER, ROLE_TRADER, -1, 9,
        "Nurse Clara", "Sanctuary Doctor & Trader",
        "Led the evacuation of the town clinic and rations Belltower's medical supplies.",
        bell.cx - 8f, bell.cy - 18f, false, 1, GameView.ITEM_BREAD,
        "Are you hurt? We trade sterile meds and clean water for farm produce and cooked food.",
        "We hauled every crate of antibiotics out of the county hospital before the power died.",
        "Don't use dirty rags on a deep cut unless you wipe it with alcohol first.",
        "Oakhaven Junction grows the grain that keeps our patients alive.",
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
        "Collects pre-outbreak notes, weather logs, and encrypted frequencies.",
        bell.cx - 76f, bell.cy - 14f, false, 1, GameView.ITEM_COOKED_FISH,
        "Static on every channel tonight... except one repeating beacon every hour.",
        "We've archived 42 survivor tapes warning about staying outdoors after dusk.",
        "Rustwater Depot has spare batteries and gas cans if your car runs dry.",
        "Check our guest Big Cabin out east if you need rest or supplies.",
        "", "", null
    ));

    npcs.add(new Npc(
        15, SET_BELLTOWER, ROLE_TOWNSFOLK, -1, 0,
        "Brother Jude", "Sanctuary Guard & Driver",
        "Guards the sanctuary belltower and drives the medical ambulance.",
        bell.cx + 28f, bell.cy + 140f, true, 3, GameView.ITEM_WATER,
        "Long drive out here, friend. Our guards keep the sanctuary safe day and night.",
        "We blocked the highway off-ramp and walled the courtyard in stone.",
        "Sleep in a Wooden Bed if you want to wake up safe at dawn.",
        "Godspeed out on those roads.",
        "", "", null
    ));
  }

  public void populateSettlementBuildings(GameBuildings mgr) {
    Settlement oak = SETTLEMENTS[SET_OAKHAVEN];
    mgr.buildings.add(new GameBuildings.Building(oak.cx - 212f, oak.cy - 172f, 84f, 62f, GameBuildings.TYPE_HARDWARE, GameBuildings.BIOME_GRASS, "Oakhaven Mill"));
    mgr.buildings.add(new GameBuildings.Building(oak.cx - 118f, oak.cy - 172f, 80f, 62f, GameBuildings.TYPE_FAMILY_HOUSE, GameBuildings.BIOME_GRASS, "Co-Op Lodge"));
    mgr.buildings.add(new GameBuildings.Building(oak.cx - 212f, oak.cy - 102f, 114f, 68f, GameBuildings.TYPE_GAS_STATION, GameBuildings.BIOME_GRASS, "Oakhaven Gas"));
    mgr.buildings.add(new GameBuildings.Building(oak.cx + 46f,  oak.cy - 172f, 146f, 108f, GameBuildings.TYPE_CABIN, GameBuildings.BIOME_GRASS, "Oakhaven Big Cabin"));
    mgr.buildings.add(new GameBuildings.Building(oak.cx + 122f, oak.cy + 44f, 82f, 64f, GameBuildings.TYPE_DINER, GameBuildings.BIOME_GRASS, "Seed Barn"));

    Settlement rust = SETTLEMENTS[SET_RUSTWATER];
    mgr.buildings.add(new GameBuildings.Building(rust.cx - 212f, rust.cy - 172f, 88f, 62f, GameBuildings.TYPE_HARDWARE, GameBuildings.BIOME_CITY, "Rustwater Garage"));
    mgr.buildings.add(new GameBuildings.Building(rust.cx - 114f, rust.cy - 172f, 80f, 62f, GameBuildings.TYPE_DINER, GameBuildings.BIOME_CITY, "Rail Diner"));
    mgr.buildings.add(new GameBuildings.Building(rust.cx - 212f, rust.cy - 102f, 114f, 68f, GameBuildings.TYPE_GAS_STATION, GameBuildings.BIOME_CITY, "Rustwater Gas"));
    mgr.buildings.add(new GameBuildings.Building(rust.cx + 46f,  rust.cy - 172f, 146f, 108f, GameBuildings.TYPE_CABIN, GameBuildings.BIOME_GRASS, "Rustwater Big Cabin"));
    mgr.buildings.add(new GameBuildings.Building(rust.cx + 122f, rust.cy + 44f, 82f, 64f, GameBuildings.TYPE_FAMILY_HOUSE, GameBuildings.BIOME_CITY, "Bunkhouse"));

    Settlement bell = SETTLEMENTS[SET_BELLTOWER];
    mgr.buildings.add(new GameBuildings.Building(bell.cx - 212f, bell.cy - 172f, 84f, 64f, GameBuildings.TYPE_CLINIC, GameBuildings.BIOME_GRASS, "Belltower Clinic"));
    mgr.buildings.add(new GameBuildings.Building(bell.cx - 118f, bell.cy - 172f, 78f, 64f, GameBuildings.TYPE_PHARMACY, GameBuildings.BIOME_GRASS, "Old Sanctuary"));
    mgr.buildings.add(new GameBuildings.Building(bell.cx - 212f, bell.cy - 102f, 114f, 68f, GameBuildings.TYPE_GAS_STATION, GameBuildings.BIOME_GRASS, "Belltower Gas"));
    mgr.buildings.add(new GameBuildings.Building(bell.cx + 46f,  bell.cy - 172f, 146f, 108f, GameBuildings.TYPE_CABIN, GameBuildings.BIOME_GRASS, "Belltower Big Cabin"));
    mgr.buildings.add(new GameBuildings.Building(bell.cx + 122f, bell.cy + 44f, 82f, 64f, GameBuildings.TYPE_FAMILY_HOUSE, GameBuildings.BIOME_GRASS, "Radio Hall"));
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
      list.add(new int[]{midGx, midGy, 3});         // Campfire
      list.add(new int[]{midGx - 2, midGy, 7});     // Storage Chest
      list.add(new int[]{midGx - 4, midGy + 2, 6}); // Rain Collector
      list.add(new int[]{midGx + 6, midGy - 6, 5}); // Defense Watchtower Gate Guard 1
      list.add(new int[]{midGx - 6, midGy + 6, 5}); // Defense Watchtower Gate Guard 2
      if (s.id == SET_OAKHAVEN) {
        list.add(new int[]{midGx + 5, midGy + 4, 6});
      }
    }
    return list;
  }

  public ArrayList<int[]> getOakhavenFarmSpecs() {
    ArrayList<int[]> farms = new ArrayList<>();
    Settlement oak = SETTLEMENTS[SET_OAKHAVEN];
    int oakGx = (int) Math.floor(oak.cx / 16f) + 1;
    int oakGy = (int) Math.floor(oak.cy / 16f) + 1;
    for (int ox = 0; ox < 6; ox++) {
      for (int oy = 0; oy < 4; oy++) {
        farms.add(new int[]{oakGx + ox, oakGy + oy, (ox + oy) % 3});
      }
    }
    Settlement rust = SETTLEMENTS[SET_RUSTWATER];
    int rustGx = (int) Math.floor(rust.cx / 16f) - 6;
    int rustGy = (int) Math.floor(rust.cy / 16f) + 2;
    for (int ox = 0; ox < 3; ox++) {
      for (int oy = 0; oy < 2; oy++) {
        farms.add(new int[]{rustGx + ox, rustGy + oy, (ox % 2 == 0) ? 2 : 1});
      }
    }
    Settlement bell = SETTLEMENTS[SET_BELLTOWER];
    int bellGx = (int) Math.floor(bell.cx / 16f) + 2;
    int bellGy = (int) Math.floor(bell.cy / 16f) + 1;
    for (int ox = 0; ox < 4; ox++) {
      for (int oy = 0; oy < 2; oy++) {
        farms.add(new int[]{bellGx + ox, bellGy + oy, (ox + oy) % 3});
      }
    }
    return farms;
  }

  public ArrayList<float[]> getSettlementCarSpecs() {
    ArrayList<float[]> carList = new ArrayList<>();
    Settlement oak = SETTLEMENTS[SET_OAKHAVEN];
    carList.add(new float[]{oak.cx - 120f, oak.cy + 96f, 1f});
    carList.add(new float[]{oak.cx - 165f, oak.cy + 96f, 0f});

    Settlement rust = SETTLEMENTS[SET_RUSTWATER];
    carList.add(new float[]{rust.cx - 120f, rust.cy + 96f, 1f});
    carList.add(new float[]{rust.cx - 165f, rust.cy + 96f, 1f});
    carList.add(new float[]{rust.cx - 75f,  rust.cy + 132f, 0f});

    Settlement bell = SETTLEMENTS[SET_BELLTOWER];
    carList.add(new float[]{bell.cx - 120f, bell.cy + 96f, 1f});
    return carList;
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
