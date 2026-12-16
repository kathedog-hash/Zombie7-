package com.survivalcraft.game;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Build;
import android.text.InputFilter;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.widget.EditText;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONObject;

public class GameView extends View {
  private static final float VIRTUAL_HEIGHT = 240f;
  private static final float GRID_SIZE = 16f;
  private static final float SWING_DURATION = 0.22f;

  private static final String[] ZOMBIE_MODES = {"Peaceful (Ignore)", "Slow Classic", "Night Threat"};
  public static boolean ZOMBIE_IGNORE_PLAYER = true;
  public static float ZOMBIE_WANDER_SPEED  = 5.0f;
  public static float ZOMBIE_SHAMBLE_SPEED = 11.0f;
  public static float ZOMBIE_SPRINT_SPEED  = 18.0f;
  public static float ZOMBIE_SHAMBLE_RANGE = 0f;
  public static float ZOMBIE_SPRINT_RANGE  = 0f;
  public static float ZOMBIE_LUNGE_TIME    = 1.2f;
  public static float ZOMBIE_RECOVERY_TIME = 2.5f;
  private static final int TREE_CELL = 28;
  private static final int STATE_MENU = 0, STATE_PLAYING = 1;
  private static final int ST_WOOD = 0, ST_STONE = 1, ST_GATE = 2, ST_FIRE = 3, ST_SPIKE = 4, ST_TOWER = 5, ST_COLLECTOR = 6, ST_CHEST = 7, ST_BED = 8, ST_FLOODLIGHT = 9;
  private static final int AN_DEER = 0, AN_RABBIT = 1, AN_FOX = 2, AN_CHICKEN = 3, AN_COW = 4, AN_PIG = 5;
  private static final int ANIMAL_TYPE_COUNT = 6;
  private static final int[] COST_W = {2, 0, 3, 4, 2, 8, 3, 4, 6, 0};
  private static final int[] COST_S = {0, 2, 1, 2, 1, 6, 2, 0, 0, 0};
  private static final String[] ST_NAMES = {"Wood Wall", "Stone Wall", "Player Gate", "Campfire", "Spike Trap", "Watchtower", "Rain Collector", "Storage Chest", "Wooden Bed", "Floodlight"};
  private static final String[] TRACK_NAMES = {"1. Soft Campfire", "2. Hollow Wind", "3. Quiet Rain", "4. Dead Signal"};
  private static final int[] WAYPOINT_COLORS = {0xffffd859, 0xff5eff82, 0xff5cb5ff, 0xffff66aa, 0xffff8844, 0xffb47aff};

  private static final int INV_COLS = 5, INV_ROWS = 4, INV_SLOTS = INV_COLS * INV_ROWS;
  private static final int TRUNK_MAX_SLOTS = INV_SLOTS * 2;
  public static final int ITEM_WOOD = 0, ITEM_STONE = 1, ITEM_RAGS = 2, ITEM_BANDAGE = 3, ITEM_ALCOHOL = 4;
  public static final int ITEM_ANTIBIOTICS = 5, ITEM_SPLINT = 6, ITEM_BERRIES = 7, ITEM_RATION = 8, ITEM_WATER = 9;
  public static final int ITEM_BATTERY = 10, ITEM_SCRAP = 11, ITEM_FLASHLIGHT = 12, ITEM_SPEAR = 13, ITEM_SLEDGE = 14;
  public static final int ITEM_PISTOL = 15, ITEM_AMMO = 16, ITEM_REPAIRKIT = 17, ITEM_BACKPACK = 18;
  public static final int ITEM_SAPLING = 19, ITEM_ROD = 20, ITEM_RAW_FISH = 21, ITEM_COOKED_FISH = 22;
  public static final int ITEM_HOE = 23, ITEM_SEEDS = 24, ITEM_WHEAT = 25, ITEM_BREAD = 26;
  public static final int ITEM_CARROT = 27, ITEM_POTATO = 28, ITEM_BAKED_POTATO = 29;
  public static final int ITEM_BUCKET = 30, ITEM_MILK = 31, ITEM_EGG = 32, ITEM_RAW_MEAT = 33, ITEM_COOKED_MEAT = 34;
  public static final int ITEM_GAS_FULL = 35, ITEM_GAS_EMPTY = 36, ITEM_STORAGE_BOX = 37, ITEM_FLOODLIGHT = 38, ITEM_SCANNER = 39;
  public static final int ITEM_COUNT = 40;

  private static final String[] ITEM_NAMES = {
      "Wood", "Stone", "Ripped Rags", "Sterile Bandage", "Alcohol Wipes",
      "Antibiotics", "Wooden Splint", "Wild Berries", "Field Ration", "Clean Water",
      "Battery", "Scrap Metal", "Flashlight", "Wooden Spear", "Heavy Sledge",
      "Handmade Pistol", "9mm Ammo", "Car Repair Kit", "Canvas Pack",
      "Tree Sapling", "Fishing Rod", "Raw Fish", "Cooked Fish",
      "Wooden Hoe", "Wheat Seeds", "Wheat", "Fresh Bread",
      "Carrot", "Potato", "Baked Potato",
      "Metal Bucket", "Fresh Milk", "Chicken Egg", "Raw Meat", "Cooked Meat",
      "Full Gas Can", "Empty Gas Can", "Storage Box", "Base Floodlight", "Radio Scanner"
  };
  private static final String[] ITEM_DESCS = {
      "Building & crafting material", "Sturdy building material",
      "Stops bleeding. 45% infection risk!", "Safely stops bleeding & heals",
      "Disinfects wounds & cures early infection", "Cures advanced infection",
      "Fixes broken leg & restores run speed", "Restores +18 Hunger, +5 Thirst",
      "Restores +35 Hunger, +20 Thirst", "Restores +40 Thirst",
      "Powers Flashlight, Floodlight & Radio Scanner", "Salvaged metal & minor car repairs",
      "Equippable light source [L]", "Long-reach wooden poke weapon",
      "Slow, high-damage stone crusher", "Ranged firearm. Press [G] to switch",
      "Ammunition for pistol", "Fully repairs broken or damaged cars", "Increases max carry weight by +10kg",
      "Hold & tap/Space on grass to grow a tree", "Hold near lake & cast to catch fish",
      "Cook at Campfire for +40 Hunger", "Restores +40 Hunger & +8 HP",
      "Hold & tap/Space on grass to till farmland", "Hold to lure Chickens or plant farmland",
      "Hold to lure Cows/Deer, or bake Bread", "Restores +38 Hunger",
      "Eat (+16 Hunger), plant, or lure Pigs", "Plant on farmland or bake at Campfire",
      "Restores +35 Hunger", "Hold & use on a Cow to collect Milk",
      "Restores +30 Thirst, +10 Hunger & cures Inf", "Restores +18 Hunger",
      "Cook at Campfire for +55 Hunger", "Restores +55 Hunger & +10 HP",
      "Refuels car (+60%) & turns empty. Stores in Trunk", "Refill at Abandoned Gas Stations [E]",
      "USE near Car to double Trunk (40) or place Chest", "USE to place bright Battery Floodlight",
      "USE with Battery power to ping Gas Stations/Towns"
  };
  private static final float[] ITEM_WEIGHTS = {
      0.70f, 1.00f, 0.15f, 0.20f, 0.15f,
      0.10f, 0.50f, 0.20f, 0.45f, 0.50f,
      0.25f, 0.55f, 0.40f, 1.20f, 2.50f,
      1.30f, 0.25f, 2.00f, 0.50f,
      0.25f, 0.80f, 0.45f, 0.40f,
      0.85f, 0.05f, 0.15f, 0.30f,
      0.20f, 0.20f, 0.20f,
      0.70f, 0.60f, 0.15f, 0.50f, 0.45f,
      2.00f, 0.45f, 1.50f, 1.40f, 0.60f
  };
  private static final int[] ITEM_MAX_STACK = {
      15, 15, 10, 10, 10, 10, 5, 10, 8, 5, 6, 20, 1, 1, 1, 1, 30, 2, 2,
      10, 1, 8, 8, 1, 20, 15, 8, 12, 12, 8, 1, 4, 12, 8, 8,
      4, 4, 4, 2, 1
  };

  private static final int WEP_BAT = 0, WEP_SPEAR = 1, WEP_SLEDGE = 2, WEP_PISTOL = 3;
  private static final int WEP_ROD = 4, WEP_HOE = 5, WEP_BUCKET = 6;
  private static final int WEP_SAPLING = 7, WEP_SEEDS = 8, WEP_WHEAT = 9, WEP_CARROT = 10, WEP_POTATO = 11;
  private int currentWeapon = WEP_BAT;

  private final SharedPreferences prefs;
  private final GameBuildings buildingManager = new GameBuildings();
  private final GameSettlements settlementManager = new GameSettlements();
  private final GameFactions factionManager = new GameFactions();
  private final HashSet<Long> generatedSectors = new HashSet<>();
  private final HashSet<GameBuildings.Building> lootedBuildings = new HashSet<>();
  private final HashSet<String> lootedBuildingKeys = new HashSet<>();
  private final HashMap<String, Float> savedStationFuel = new HashMap<>();
  private final HashSet<String> savedStationDiscovered = new HashSet<>();
  private final Paint spritePaint = new Paint(), fadePaint = new Paint(), flashPaint = new Paint(), hurtPaint = new Paint();
  private final Paint uiPaint = new Paint(Paint.ANTI_ALIAS_FLAG), shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint lightPunchPaint = new Paint(Paint.ANTI_ALIAS_FLAG), lightDrawPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint lightGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Random random = new Random(7);

  private final Bitmap[] grassTiles = new Bitmap[8], snowTiles = new Bitmap[3], sandTiles = new Bitmap[3], roadTiles = new Bitmap[2], campfireBmps = new Bitmap[2];
  private final Bitmap[][] pathTiles = new Bitmap[16][2], lakeTiles = new Bitmap[16][2], snowLakeTiles = new Bitmap[16][2];
  private final Bitmap[] pathCorners = new Bitmap[4], lakeCorners = new Bitmap[4], snowLakeCorners = new Bitmap[4];
  private final Bitmap[] forestTrees = new Bitmap[6], fernBmps = new Bitmap[2], mushroomBmps = new Bitmap[3], flowerPatchBmps = new Bitmap[3];
  private final Bitmap[] playerRight = new Bitmap[2], playerLeft = new Bitmap[2];
  private final Bitmap[][] npcRight = new Bitmap[11][2], npcLeft = new Bitmap[11][2];
  private final Bitmap[][] zombieRight = new Bitmap[3][2], zombieLeft = new Bitmap[3][2];
  private final Bitmap[][] animalRight = new Bitmap[ANIMAL_TYPE_COUNT][2], animalLeft = new Bitmap[ANIMAL_TYPE_COUNT][2];
  private final Bitmap[] itemIcons = new Bitmap[ITEM_COUNT], collectorBmps = new Bitmap[3];
  private final Bitmap[][] cropBmps = new Bitmap[3][4];
  private Bitmap farmlandDryBmp, farmlandWetBmp, bobberBmp;

  private Bitmap sidewalkBmp, ruinWallBmp, rubbleBmp, wreckedCarBmp, workingCarBmp, trashCanBmp, streetlampBmp, pebblePatchBmp, lilyPadBmp;
  private Bitmap pineTreeBmp, oakTreeBmp, snowPineBmp, logBmp, rockBmp, snowRockBmp, cactusBmp, chestBmp, bedBmp, floodlightBmp;
  private Bitmap pondFullBmp, pondDryBmp, berryBushRipeBmp, berryBushBareBmp;
  private Bitmap woodWallBmp, stoneWallBmp, gateClosedBmp, gateOpenBmp, spikeTrapBmp, towerBmp;
  private Bitmap iconHeart, iconHunger, iconThirst, iconStamina, iconGear;
  private Bitmap moodleBleed, moodleInfect, moodleExhaust, moodleCold, moodleFracture, moodleEncumb;

  private Bitmap lightBmp, radialGlowBmp, coneGlowBmp;
  private Canvas lightCanvas;
  private int lightBmpW = 0, lightBmpH = 0;

  private volatile int gameState = STATE_MENU;
  private float menuPanTime = 0f, px = 0f, py = 0f, cameraX = 0f, cameraY = 0f;
  private boolean facingRight = true;
  private float aimX = 1f, aimY = 0f, walkCycle = 0f, swingTimer = 0f;
  private float playerHurtFlash = 0f, drinkCooldown = 0f, campfireHealTimer = 0f, shakeTimer = 0f, shakeIntensity = 0f;

  private float dayTime = 0.20f;
  private int dayCount = 1;
  private boolean hasMoved = false, hasAttacked = false, hintDismissed = false;
  private float hintFadeTimer = 1.0f;

  private boolean settingsOpen = false, craftOpen = false, bagOpen = false, chestOpen = false, mapOpen = false;
  private boolean dialogueOpen = false, tradeOpen = false;
  private GameSettlements.Npc activeTalkNpc = null, openCompanionPack = null;
  private int dialogueBranch = 0;
  private boolean buildMode = false, demolishMode = false;
  private int selectedStructure = ST_WOOD, draggingSlider = 0, selectedInvSlot = 0, selectedChestSlot = 0;
  private int craftPage = 0, trunkPage = 0;
  private boolean chestLastFocusedChest = true;
  private Structure openChestStructure = null;
  private Car openTrunkCar = null;
  private boolean hasSavedRun = false;

  private String playerName = "Survivor";
  private float bedSpawnX = 0f, bedSpawnY = 0f;
  private boolean hasBedSpawn = false;
  private int treesChoppedForSapling = 0;

  private float radioPingX = 0f, radioPingY = 0f, radioPingTimer = 0f;
  private String radioPingLabel = "";

  private float mapCamX = 0f, mapCamY = 0f, mapRange = 950f;
  private boolean mapDragging = false;
  private float mapDragLastX = 0f, mapDragLastY = 0f;

  private final RectF playBtnRect = new RectF(), continueBtnRect = new RectF(), restartBtnRect = new RectF(), respawnBedBtnRect = new RectF(), settingsBtnRect = new RectF();
  private final RectF lightBtnRect = new RectF(), bagBtnRect = new RectF(), buildBtnRect = new RectF(), demolishBtnRect = new RectF(), craftBtnRect = new RectF();
  private final RectF gunBtnRect = new RectF(), carBtnRect = new RectF(), trunkBtnRect = new RectF(), chargeCarBtnRect = new RectF(), repairCarBtnRect = new RectF(), minimapRect = new RectF(), hintRect = new RectF();
  private final RectF quickHealRect = new RectF(), quickEatRect = new RectF(), quickDrinkRect = new RectF();
  private final RectF compFollowRect = new RectF(), compGearRect = new RectF(), compTalkRect = new RectF();
  private final RectF mapCenterRect = new RectF(), mapZoomInRect = new RectF(), mapZoomOutRect = new RectF();
  private final RectF mapAddWpHereRect = new RectF(), mapAddWpPinRect = new RectF(), mapDelWpRect = new RectF();
  private final RectF trunkPageRect = new RectF();
  private final RectF[] dlgBtnRects = {new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
  private final RectF[] tradeOfferRects = {new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
  private final Path minimapClip = new Path();
  private final RectF[] buildSlotRects = {new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
  private final RectF modalRect = new RectF(), modalCloseRect = new RectF();
  private final RectF craftPrevRect = new RectF(), craftNextRect = new RectF();
  private final RectF musicSliderRect = new RectF(), sfxSliderRect = new RectF(), muteToggleRect = new RectF();
  private final RectF trackPrevRect = new RectF(), trackNextRect = new RectF(), autoCycleRect = new RectF(), zombieModeRect = new RectF();
  private final RectF[] craftItemRects = new RectF[24];
  private final RectF[] invSlotRects = new RectF[INV_SLOTS];
  private final RectF[] chestSlotRects = new RectF[INV_SLOTS];
  private final RectF invUseRect = new RectF(), invHoldRect = new RectF(), invDropOneRect = new RectF(), invDropAllRect = new RectF(), invSortRect = new RectF();
  private final RectF chestTakeOneRect = new RectF(), chestTakeAllRect = new RectF(), chestStoreOneRect = new RectF();
  private final RectF chestStoreAllRect = new RectF(), chestQuickStackRect = new RectF(), chestSortRect = new RectF();

  private final RectF tmpR1 = new RectF(), tmpR2 = new RectF(), tmpR3 = new RectF(), arcRect = new RectF();
  private final Rect srcGlowRect = new Rect(0, 0, 128, 128), srcConeRect = new Rect(0, 0, 128, 128);

  private int movePointerId = -1;
  private float joyX = 0f, joyY = 0f, joyOriginX = 0f, joyOriginY = 0f;
  private boolean touchMoving = false, moving = false;

  private final boolean isChromebook;
  private boolean usedKeyboardOrMouse = false;
  private boolean kbUp = false, kbDown = false, kbLeft = false, kbRight = false, kbShift = false;
  private boolean mouseAiming = false;
  private float mouseScreenX = 0f, mouseScreenY = 0f;

  private long lastSlotTapTime = 0L;
  private int lastSlotTapIdx = -1;
  private boolean lastSlotTapWasChest = false;

  private volatile int health = 100;
  private int hunger = 100, thirst = 100, wood = 0, stone = 0, scrap = 0, kills = 0, bestKills = 0;
  private float stamina = 100f;
  private boolean newBestThisRun = false;
  private int batDamage = 1, batLevel = 1, reachLevel = 1, packLevel = 1;
  private float maxWeight = 35.0f;

  private float baseCoreX = 0f, baseCoreY = 0f;
  private boolean hasBasePlaced = false;

  private boolean bleeding = false, infected = false, fractured = false;
  private float bleedTickTimer = 0f, infectionProgress = 0f, infectTickTimer = 0f;
  private float disinfectedTimer = 0f, antibioticImmunityTimer = 0f, healingRegenTimer = 0f, healingTickTimer = 0f;
  private float wetness = 0f, coldLevel = 0f, coldTickTimer = 0f;
  private float docHarrowHealCd = 0f;

  private boolean hasFlashlight = false, flashlightOn = false;
  private float battery = 100f;
  private float gunShootCooldown = 0f;

  private boolean isFishing = false, fishBite = false;
  private float bobberX = 0f, bobberY = 0f, fishWaitTimer = 0f, fishBiteWindow = 0f;

  private Car drivenCar = null;
  private float lowFuelMsgCooldown = 0f;

  private volatile boolean raining = false;
  private volatile float rainIntensity = 0f;
  private float weatherTimer = 220f;
  private final float[] rainX = new float[90], rainY = new float[90], rainLen = new float[90];
  private final float[] snowX = new float[70], snowY = new float[70], snowSpeed = new float[70];

  private float hungerDrainTimer = 0f, thirstDrainTimer = 0f, starveDrainTimer = 0f;
  private float survivalSeconds = 0f, spawnTimer = 0f, animalSpawnTimer = 0f, resourceRespawnTimer = 0f, autoSaveTimer = 0f, factionSpawnTimer = 8f;
  private long lastFrameNs = 0L;

  private volatile boolean musicMuted = false, autoCycle = true, viewVisible = true, audioRunning = false;
  private volatile float musicVolume = 0.70f, sfxVolume = 0.80f;
  private volatile int currentTrack = 0, zombieMode = 0, sfxFlags = 0;
  private Thread audioThread;

  private final InvSlot[] inventory = new InvSlot[INV_SLOTS];
  private final ArrayList<Zombie> zombies = new ArrayList<>();
  private final ArrayList<Animal> animals = new ArrayList<>();
  private final ArrayList<Resource> resources = new ArrayList<>();
  private final ArrayList<TrashCan> trashCans = new ArrayList<>();
  private final ArrayList<Car> cars = new ArrayList<>();
  private final ArrayList<ItemDrop> itemDrops = new ArrayList<>();
  private final ArrayList<Bullet> bullets = new ArrayList<>();
  private final ArrayList<Pond> ponds = new ArrayList<>();
  private final ArrayList<BerryBush> berryBushes = new ArrayList<>();
  private final ArrayList<TowerBolt> bolts = new ArrayList<>();
  private final ArrayList<FloatingText> floatingTexts = new ArrayList<>();
  private final ArrayList<PlantedTree> plantedTrees = new ArrayList<>();
  private final ArrayList<Waypoint> waypoints = new ArrayList<>();
  private final HashSet<Long> choppedTrees = new HashSet<>();
  private final HashMap<Long, Float> choppedTreeTimers = new HashMap<>();
  private final HashMap<Long, FarmCrop> farmCrops = new HashMap<>();
  private final HashMap<Long, Structure> structures = new HashMap<>();
  private final ArrayList<DrawItem> drawList = new ArrayList<>();
  private final Rect srcRect = new Rect();
  private final RectF dstRect = new RectF();

  public static class InvSlot {
    public int type = -1, count = 0;
    public boolean isEmpty() { return type < 0 || count <= 0; }
    public void clear() { type = -1; count = 0; }
  }

  private static class Waypoint {
    float x, y;
    String name;
    int color;
    Waypoint(float x, float y, String name, int color) {
      this.x = x; this.y = y; this.name = name; this.color = color;
    }
  }

  private static class PlantedTree {
    float x, y, growthTimer;
    boolean grown;
    int variant;
    PlantedTree(float x, float y, float gt, boolean grown, int v) {
      this.x = x; this.y = y; this.growthTimer = gt; this.grown = grown; this.variant = v;
    }
  }

  private static class FarmCrop {
    int gx, gy, cropType, stage;
    float growthTimer;
    boolean watered;
    FarmCrop(int gx, int gy, int cropType, int stage, float growthTimer) {
      this.gx = gx; this.gy = gy; this.cropType = cropType; this.stage = stage; this.growthTimer = growthTimer;
    }
  }

  private static class Car {
    float x, y, speed = 0f, fuel = 100f, hp = 100f;
    boolean working, hasStorageBox = false;
    InvSlot[] trunkSlots = new InvSlot[TRUNK_MAX_SLOTS];
    Car(float x, float y, boolean working) {
      this.x = x; this.y = y; this.working = working;
      this.hp = working ? 100f : 0f;
      for (int i = 0; i < TRUNK_MAX_SLOTS; i++) trunkSlots[i] = new InvSlot();
    }
    int getActiveSlotCount() { return hasStorageBox ? TRUNK_MAX_SLOTS : INV_SLOTS; }
  }

  private static class TrashCan {
    float x, y;
    boolean searched = false;
    TrashCan(float x, float y) { this.x = x; this.y = y; }
  }

  private static class Bullet {
    float x, y, vx, vy, life = 0.55f;
    Bullet(float x, float y, float vx, float vy) { this.x = x; this.y = y; this.vx = vx; this.vy = vy; }
  }

  private static class Zombie {
    float x, y, vx, vy, speed, attackCooldown, spikeCooldown, hitFlash, animOffset, wanderTimer, wx, wy;
    float lungeTimer = 0f, recoveryTimer = 0f;
    boolean isSprinting = false;
    int variant, hp, damage;
    boolean alive = true, facingRight = true;
    Zombie(float x, float y, int v, float anim) {
      this.x = x; this.y = y; this.variant = v; this.animOffset = anim;
      this.wx = x; this.wy = y; this.wanderTimer = 2f + (v * 0.5f);
      if (v == 1) { hp = 1; speed = 0.85f; damage = 6; }
      else if (v == 2) { hp = 4; speed = 0.65f; damage = 13; }
      else { hp = 2; speed = 0.75f; damage = 8; }
    }
  }

  private static class Animal {
    float x, y, vx, vy, speed, animOffset, stateTimer, dirX, dirY, hopPhase, hitFlash;
    float growTimer = 0f, loveTimer = 0f, breedCooldown = 0f, eggTimer = 45f, milkCooldown = 0f;
    int type, hp;
    boolean alive = true, facingRight = true, fleeing = false, movingNow = false;
    boolean tamed = false, isBaby = false;
    Animal(float x, float y, int t, float anim) {
      this.x = x; this.y = y; this.type = t; this.animOffset = anim;
      this.eggTimer = 35f + (anim * 3f);
      if (t == AN_DEER) { hp = 2; speed = 46f; }
      else if (t == AN_RABBIT) { hp = 1; speed = 50f; }
      else if (t == AN_FOX) { hp = 2; speed = 47f; }
      else if (t == AN_COW) { hp = 4; speed = 34f; }
      else if (t == AN_PIG) { hp = 3; speed = 38f; }
      else { hp = 1; speed = 36f; }
    }
  }

  private static class Resource { float x, y; int type; Resource(float x, float y, int t) { this.x = x; this.y = y; this.type = t; } }
  private static class ItemDrop {
    float x, y, life = 90f, pickupDelay;
    int type, count;
    ItemDrop(float x, float y, int t, int c, float delay) { this.x = x; this.y = y; this.type = t; this.count = c; this.pickupDelay = delay; }
  }
  private static class Pond { float x, y, refillTimer; int sipsLeft = 3; Pond(float x, float y) { this.x = x; this.y = y; } }
  private static class BerryBush { float x, y, regrowTimer; boolean ripe = true; BerryBush(float x, float y) { this.x = x; this.y = y; } }
  private static class TowerBolt { float x, y, vx, vy, life = 0.8f; TowerBolt(float x, float y, float vx, float vy) { this.x = x; this.y = y; this.vx = vx; this.vy = vy; } }
  private static class Structure {
    int gx, gy, type;
    float fireTimer = 0.5f, waterLevel = 0f, batteryLevel = 100f;
    boolean lightOn = true;
    InvSlot[] chestSlots = null;
    Structure(int gx, int gy, int t) {
      this.gx = gx; this.gy = gy; this.type = t;
      if (t == ST_CHEST) {
        chestSlots = new InvSlot[INV_SLOTS];
        for (int i = 0; i < INV_SLOTS; i++) chestSlots[i] = new InvSlot();
      }
    }
  }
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
    loadSettingsPrefs();

    for (int i = 0; i < INV_SLOTS; i++) {
      inventory[i] = new InvSlot();
      invSlotRects[i] = new RectF();
      chestSlotRects[i] = new RectF();
    }
    for (int i = 0; i < craftItemRects.length; i++) craftItemRects[i] = new RectF();
    for (int i = 0; i < rainX.length; i++) {
      rainX[i] = random.nextFloat();
      rainY[i] = random.nextFloat();
      rainLen[i] = 8f + random.nextFloat() * 10f;
    }
    for (int i = 0; i < snowX.length; i++) {
      snowX[i] = random.nextFloat();
      snowY[i] = random.nextFloat();
      snowSpeed[i] = 12f + random.nextFloat() * 18f;
    }

    spritePaint.setFilterBitmap(false); spritePaint.setDither(false); spritePaint.setAntiAlias(false);
    fadePaint.setFilterBitmap(false); fadePaint.setDither(false); fadePaint.setAntiAlias(false);
    flashPaint.setFilterBitmap(false); flashPaint.setColorFilter(new PorterDuffColorFilter(0xffffffff, PorterDuff.Mode.SRC_ATOP));
    hurtPaint.setFilterBitmap(false); hurtPaint.setColorFilter(new PorterDuffColorFilter(0xffff3b3b, PorterDuff.Mode.SRC_ATOP));
    lightPunchPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
    lightPunchPaint.setFilterBitmap(true);
    lightDrawPaint.setFilterBitmap(true);
    shadowPaint.setColor(0x4a0b1c08);
    uiPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));

    buildTiles();
    buildSprites();
    buildLightingBitmaps();
    resetWorld();
    hasSavedRun = prefs.contains("saved_run_v1");
  }

  private void loadSettingsPrefs() {
    bestKills = prefs.getInt("best_kills", 0);
    musicVolume = prefs.getFloat("music_vol", 0.70f);
    sfxVolume = prefs.getFloat("sfx_vol", 0.80f);
    musicMuted = prefs.getBoolean("music_muted", false);
    currentTrack = prefs.getInt("current_track", 0) % TRACK_NAMES.length;
    autoCycle = prefs.getBoolean("auto_cycle", true);
    zombieMode = Math.max(0, prefs.getInt("zombie_mode", 0)) % ZOMBIE_MODES.length;
    ZOMBIE_IGNORE_PLAYER = (zombieMode == 0);
    hintDismissed = prefs.getBoolean("hint_dismissed", false);
    if (hintDismissed) hintFadeTimer = 0f;
  }

  private void saveSettingsPrefs() {
    prefs.edit()
        .putFloat("music_vol", musicVolume)
        .putFloat("sfx_vol", sfxVolume)
        .putBoolean("music_muted", musicMuted)
        .putInt("current_track", currentTrack)
        .putBoolean("auto_cycle", autoCycle)
        .putInt("zombie_mode", zombieMode)
        .putBoolean("hint_dismissed", hintDismissed)
        .apply();
  }

  private float getEffectiveMaxWeight() {
    GameSettlements.Npc comp = settlementManager.getActiveCompanion();
    if (comp != null && comp.companionId == GameSettlements.COMP_BRICKS) {
      return maxWeight + 10.0f;
    }
    return maxWeight;
  }

  private static boolean isInsideAnySafeZone(float wx, float wy, float pad) {
    if (GameSettlements.isInsideAnySettlement(wx, wy, pad)) return true;
    for (GameDirector.MegaSettlement ms : GameDirector.MEGA_SETTLEMENTS) {
      if (wx >= ms.cx - ms.halfW - pad && wx <= ms.cx + ms.halfW + pad
          && wy >= ms.cy - ms.halfH - pad && wy <= ms.cy + ms.halfH + pad) {
        return true;
      }
    }
    return false;
  }

  private void saveGameState() {
    if (gameState != STATE_PLAYING) return;
    if (health <= 0) return;
    try {
      JSONObject root = new JSONObject();
      root.put("playerName", playerName);
      root.put("bedSpawnX", bedSpawnX);
      root.put("bedSpawnY", bedSpawnY);
      root.put("hasBedSpawn", hasBedSpawn);
      root.put("treesChoppedForSapling", treesChoppedForSapling);
      root.put("px", px); root.put("py", py);
      root.put("health", health); root.put("hunger", hunger); root.put("thirst", thirst);
      root.put("stamina", stamina); root.put("kills", kills);
      root.put("batDamage", batDamage); root.put("batLevel", batLevel);
      root.put("reachLevel", reachLevel); root.put("packLevel", packLevel);
      root.put("maxWeight", maxWeight);
      root.put("baseCoreX", baseCoreX); root.put("baseCoreY", baseCoreY);
      root.put("hasBasePlaced", hasBasePlaced);
      root.put("bleeding", bleeding); root.put("infected", infected); root.put("fractured", fractured);
      root.put("infectionProgress", infectionProgress);
      root.put("disinfectedTimer", disinfectedTimer);
      root.put("antibioticImmunityTimer", antibioticImmunityTimer);
      root.put("healingRegenTimer", healingRegenTimer);
      root.put("wetness", wetness); root.put("coldLevel", coldLevel);
      root.put("hasFlashlight", hasFlashlight); root.put("flashlightOn", flashlightOn);
      root.put("battery", battery); root.put("currentWeapon", currentWeapon);
      root.put("dayTime", dayTime); root.put("dayCount", dayCount);
      root.put("survivalSeconds", survivalSeconds);
      root.put("raining", raining); root.put("rainIntensity", rainIntensity);
      root.put("weatherTimer", weatherTimer);

      JSONArray invArr = new JSONArray();
      for (int i = 0; i < INV_SLOTS; i++) {
        JSONObject s = new JSONObject();
        s.put("t", inventory[i].type); s.put("c", inventory[i].count);
        invArr.put(s);
      }
      root.put("inv", invArr);

      JSONArray wpArr = new JSONArray();
      for (Waypoint wp : waypoints) {
        JSONObject o = new JSONObject();
        o.put("x", wp.x); o.put("y", wp.y); o.put("n", wp.name); o.put("c", wp.color);
        wpArr.put(o);
      }
      root.put("waypoints", wpArr);

      JSONArray campArr = new JSONArray();
      for (GameFactions.FactionCamp fc : factionManager.camps) {
        JSONObject o = new JSONObject();
        o.put("d", fc.discovered); o.put("p", fc.populated);
        campArr.put(o);
      }
      root.put("camps", campArr);

      JSONArray gsArr = new JSONArray();
      for (GameBuildings.Building b : buildingManager.buildings) {
        if (b.type == GameBuildings.TYPE_GAS_STATION) {
          JSONObject o = new JSONObject();
          o.put("k", buildingKey(b)); o.put("f", b.fuelReserve); o.put("d", b.discovered);
          gsArr.put(o);
        }
      }
      root.put("gasStations", gsArr);

      JSONArray stArr = new JSONArray();
      for (Structure st : structures.values()) {
        JSONObject o = new JSONObject();
        o.put("gx", st.gx); o.put("gy", st.gy); o.put("type", st.type);
        o.put("wl", st.waterLevel);
        o.put("bl", st.batteryLevel);
        o.put("lon", st.lightOn);
        if (st.type == ST_CHEST && st.chestSlots != null) {
          JSONArray csArr = new JSONArray();
          for (int i = 0; i < INV_SLOTS; i++) {
            JSONObject cs = new JSONObject();
            cs.put("t", st.chestSlots[i].type); cs.put("c", st.chestSlots[i].count);
            csArr.put(cs);
          }
          o.put("chest", csArr);
        }
        stArr.put(o);
      }
      root.put("structures", stArr);

      JSONArray ptArr = new JSONArray();
      for (PlantedTree pt : plantedTrees) {
        JSONObject o = new JSONObject();
        o.put("x", pt.x); o.put("y", pt.y); o.put("gt", pt.growthTimer);
        o.put("g", pt.grown); o.put("v", pt.variant);
        ptArr.put(o);
      }
      root.put("plantedTrees", ptArr);

      JSONArray fcArr = new JSONArray();
      for (FarmCrop fc : farmCrops.values()) {
        JSONObject o = new JSONObject();
        o.put("gx", fc.gx); o.put("gy", fc.gy); o.put("ct", fc.cropType);
        o.put("st", fc.stage); o.put("gt", fc.growthTimer);
        fcArr.put(o);
      }
      root.put("farmCrops", fcArr);

      JSONArray tamedArr = new JSONArray();
      for (Animal a : animals) {
        if (a.alive && a.tamed) {
          JSONObject o = new JSONObject();
          o.put("x", a.x); o.put("y", a.y); o.put("t", a.type);
          o.put("b", a.isBaby); o.put("gt", a.growTimer);
          o.put("mc", a.milkCooldown); o.put("et", a.eggTimer);
          tamedArr.put(o);
        }
      }
      root.put("tamedAnimals", tamedArr);

      JSONArray npcArr = new JSONArray();
      for (GameSettlements.Npc n : settlementManager.npcs) {
        JSONObject o = new JSONObject();
        o.put("id", n.id); o.put("x", n.x); o.put("y", n.y); o.put("hp", n.hp);
        o.put("rec", n.recruited); o.put("wait", n.waiting); o.put("base", n.atBase);
        o.put("down", n.downed); o.put("aff", n.affinity); o.put("qk", n.questKills);
        o.put("qc", n.questComplete); o.put("eq", n.equippedWeapon);
        JSONArray pk = new JSONArray();
        for (int i = 0; i < INV_SLOTS; i++) {
          JSONObject ps = new JSONObject();
          ps.put("t", n.packSlots[i].type); ps.put("c", n.packSlots[i].count);
          pk.put(ps);
        }
        o.put("pack", pk);
        npcArr.put(o);
      }
      root.put("npcs", npcArr);

      JSONArray facArr = new JSONArray();
      for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
        if (!fn.alive) continue;
        JSONObject o = new JSONObject();
        o.put("x", fn.x); o.put("y", fn.y); o.put("t", fn.type);
        o.put("hp", fn.hp); o.put("help", fn.helped);
        o.put("dlg", fn.dialogue); o.put("ri", fn.rewardItem); o.put("rc", fn.rewardCount);
        facArr.put(o);
      }
      root.put("factions", facArr);

      JSONArray carArr = new JSONArray();
      for (Car c : cars) {
        JSONObject o = new JSONObject();
        o.put("x", c.x); o.put("y", c.y); o.put("w", c.working); o.put("f", c.fuel);
        o.put("hp", c.hp); o.put("box", c.hasStorageBox);
        if (c.trunkSlots != null) {
          JSONArray trArr = new JSONArray();
          for (int i = 0; i < TRUNK_MAX_SLOTS; i++) {
            JSONObject cs = new JSONObject();
            cs.put("t", c.trunkSlots[i].type); cs.put("c", c.trunkSlots[i].count);
            trArr.put(cs);
          }
          o.put("trunk", trArr);
        }
        carArr.put(o);
      }
      root.put("cars", carArr);

      JSONArray lbArr = new JSONArray();
      for (String k : lootedBuildingKeys) lbArr.put(k);
      root.put("looted", lbArr);

      JSONArray chopArr = new JSONArray();
      for (Long key : choppedTrees) chopArr.put(key);
      root.put("chopped", chopArr);

      prefs.edit().putString("saved_run_v1", root.toString()).apply();
      hasSavedRun = true;
    } catch (Throwable ignored) {}
  }

  private boolean loadGameState() {
    String raw = prefs.getString("saved_run_v1", null);
    if (raw == null) return false;
    try {
      JSONObject root = new JSONObject(raw);
      resetWorld();
      playerName = root.optString("playerName", "Survivor");
      bedSpawnX = (float) root.optDouble("bedSpawnX", 0.0);
      bedSpawnY = (float) root.optDouble("bedSpawnY", 0.0);
      hasBedSpawn = root.optBoolean("hasBedSpawn", false);
      treesChoppedForSapling = root.optInt("treesChoppedForSapling", 0);
      px = (float) root.optDouble("px", 0.0);
      py = (float) root.optDouble("py", 0.0);
      health = root.optInt("health", 100);
      hunger = root.optInt("hunger", 100);
      thirst = root.optInt("thirst", 100);
      stamina = (float) root.optDouble("stamina", 100.0);
      kills = root.optInt("kills", 0);
      batDamage = root.optInt("batDamage", 1);
      batLevel = root.optInt("batLevel", 1);
      reachLevel = root.optInt("reachLevel", 1);
      packLevel = root.optInt("packLevel", 1);
      maxWeight = (float) root.optDouble("maxWeight", 35.0);
      baseCoreX = (float) root.optDouble("baseCoreX", 0.0);
      baseCoreY = (float) root.optDouble("baseCoreY", 0.0);
      hasBasePlaced = root.optBoolean("hasBasePlaced", false);
      bleeding = root.optBoolean("bleeding", false);
      infected = root.optBoolean("infected", false);
      fractured = root.optBoolean("fractured", false);
      infectionProgress = (float) root.optDouble("infectionProgress", 0.0);
      disinfectedTimer = (float) root.optDouble("disinfectedTimer", 0.0);
      antibioticImmunityTimer = (float) root.optDouble("antibioticImmunityTimer", 0.0);
      healingRegenTimer = (float) root.optDouble("healingRegenTimer", 0.0);
      wetness = (float) root.optDouble("wetness", 0.0);
      coldLevel = (float) root.optDouble("coldLevel", 0.0);
      hasFlashlight = root.optBoolean("hasFlashlight", false);
      flashlightOn = root.optBoolean("flashlightOn", false);
      battery = (float) root.optDouble("battery", 100.0);
      currentWeapon = root.optInt("currentWeapon", WEP_BAT);
      dayTime = (float) root.optDouble("dayTime", 0.20);
      dayCount = root.optInt("dayCount", 1);
      survivalSeconds = (float) root.optDouble("survivalSeconds", 0.0);
      raining = root.optBoolean("raining", false);
      rainIntensity = (float) root.optDouble("rainIntensity", 0.0);
      weatherTimer = (float) root.optDouble("weatherTimer", 220.0);

      JSONArray invArr = root.optJSONArray("inv");
      if (invArr != null) {
        for (int i = 0; i < INV_SLOTS && i < invArr.length(); i++) {
          JSONObject s = invArr.getJSONObject(i);
          inventory[i].type = s.optInt("t", -1);
          inventory[i].count = s.optInt("c", 0);
        }
      }
      syncResources();

      waypoints.clear();
      JSONArray wpArr = root.optJSONArray("waypoints");
      if (wpArr != null) {
        for (int i = 0; i < wpArr.length(); i++) {
          JSONObject o = wpArr.getJSONObject(i);
          waypoints.add(new Waypoint((float) o.getDouble("x"), (float) o.getDouble("y"),
              o.optString("n", "Waypoint"), o.optInt("c", WAYPOINT_COLORS[0])));
        }
      }

      JSONArray campArr = root.optJSONArray("camps");
      if (campArr != null) {
        for (int i = 0; i < campArr.length() && i < factionManager.camps.size(); i++) {
          JSONObject o = campArr.getJSONObject(i);
          factionManager.camps.get(i).discovered = o.optBoolean("d", false);
          factionManager.camps.get(i).populated = o.optBoolean("p", false);
        }
      }

      savedStationFuel.clear();
      savedStationDiscovered.clear();
      JSONArray gsArr = root.optJSONArray("gasStations");
      if (gsArr != null) {
        for (int i = 0; i < gsArr.length(); i++) {
          JSONObject o = gsArr.getJSONObject(i);
          String k = o.optString("k", "");
          if (!k.isEmpty()) {
            savedStationFuel.put(k, (float) o.optDouble("f", 280.0));
            if (o.optBoolean("d", false)) savedStationDiscovered.add(k);
          }
        }
      }

      structures.clear();
      JSONArray stArr = root.optJSONArray("structures");
      if (stArr != null) {
        for (int i = 0; i < stArr.length(); i++) {
          JSONObject o = stArr.getJSONObject(i);
          Structure st = new Structure(o.getInt("gx"), o.getInt("gy"), o.getInt("type"));
          st.waterLevel = (float) o.optDouble("wl", 0.0);
          st.batteryLevel = (float) o.optDouble("bl", 100.0);
          st.lightOn = o.optBoolean("lon", true);
          if (st.type == ST_CHEST && st.chestSlots != null) {
            JSONArray csArr = o.optJSONArray("chest");
            if (csArr != null) {
              for (int j = 0; j < INV_SLOTS && j < csArr.length(); j++) {
                JSONObject cs = csArr.getJSONObject(j);
                st.chestSlots[j].type = cs.optInt("t", -1);
                st.chestSlots[j].count = cs.optInt("c", 0);
              }
            }
          }
          structures.put(gridKey(st.gx, st.gy), st);
        }
      }

      plantedTrees.clear();
      JSONArray ptArr = root.optJSONArray("plantedTrees");
      if (ptArr != null) {
        for (int i = 0; i < ptArr.length(); i++) {
          JSONObject o = ptArr.getJSONObject(i);
          plantedTrees.add(new PlantedTree(
              (float) o.getDouble("x"), (float) o.getDouble("y"),
              (float) o.optDouble("gt", 0.0), o.optBoolean("g", false), o.optInt("v", 0)));
        }
      }

      farmCrops.clear();
      JSONArray fcArr = root.optJSONArray("farmCrops");
      if (fcArr != null) {
        for (int i = 0; i < fcArr.length(); i++) {
          JSONObject o = fcArr.getJSONObject(i);
          FarmCrop fc = new FarmCrop(o.getInt("gx"), o.getInt("gy"), o.optInt("ct", -1), o.optInt("st", 0), (float) o.optDouble("gt", 0.0));
          farmCrops.put(gridKey(fc.gx, fc.gy), fc);
        }
      }

      JSONArray tamedArr = root.optJSONArray("tamedAnimals");
      if (tamedArr != null) {
        for (int i = 0; i < tamedArr.length(); i++) {
          JSONObject o = tamedArr.getJSONObject(i);
          Animal a = new Animal((float) o.getDouble("x"), (float) o.getDouble("y"), o.optInt("t", AN_COW), random.nextFloat() * 10f);
          a.tamed = true;
          a.isBaby = o.optBoolean("b", false);
          a.growTimer = (float) o.optDouble("gt", 0.0);
          a.milkCooldown = (float) o.optDouble("mc", 0.0);
          a.eggTimer = (float) o.optDouble("et", 45.0);
          animals.add(a);
        }
      }

      JSONArray npcArr = root.optJSONArray("npcs");
      if (npcArr != null) {
        for (int i = 0; i < npcArr.length(); i++) {
          JSONObject o = npcArr.getJSONObject(i);
          int nid = o.optInt("id", -1);
          for (GameSettlements.Npc n : settlementManager.npcs) {
            if (n.id == nid) {
              n.x = (float) o.optDouble("x", n.homeX);
              n.y = (float) o.optDouble("y", n.homeY);
              n.hp = o.optInt("hp", 100);
              n.recruited = o.optBoolean("rec", false);
              n.waiting = o.optBoolean("wait", false);
              n.atBase = o.optBoolean("base", false);
              n.downed = o.optBoolean("down", false);
              n.affinity = o.optInt("aff", 0);
              n.questKills = o.optInt("qk", 0);
              n.questComplete = o.optBoolean("qc", false);
              n.equippedWeapon = o.optInt("eq", -1);
              JSONArray pk = o.optJSONArray("pack");
              if (pk != null) {
                for (int j = 0; j < INV_SLOTS && j < pk.length(); j++) {
                  JSONObject ps = pk.getJSONObject(j);
                  n.packSlots[j].type = ps.optInt("t", -1);
                  n.packSlots[j].count = ps.optInt("c", 0);
                }
              }
              break;
            }
          }
        }
      }

      factionManager.factionNpcs.clear();
      JSONArray facArr = root.optJSONArray("factions");
      if (facArr != null) {
        for (int i = 0; i < facArr.length(); i++) {
          JSONObject o = facArr.getJSONObject(i);
          GameFactions.FactionNpc fn = new GameFactions.FactionNpc(
              (float) o.optDouble("x", px), (float) o.optDouble("y", py),
              o.optInt("t", GameFactions.TYPE_RAIDER), random);
          fn.hp = o.optInt("hp", fn.maxHp);
          fn.helped = o.optBoolean("help", false);
          if (o.has("dlg")) fn.dialogue = o.optString("dlg", fn.dialogue);
          fn.rewardItem = o.optInt("ri", fn.rewardItem);
          fn.rewardCount = o.optInt("rc", fn.rewardCount);
          factionManager.factionNpcs.add(fn);
        }
      }

      JSONArray lbArr = root.optJSONArray("looted");
      lootedBuildingKeys.clear();
      if (lbArr != null) {
        for (int i = 0; i < lbArr.length(); i++) lootedBuildingKeys.add(lbArr.getString(i));
      }

      JSONArray chopArr = root.optJSONArray("chopped");
      choppedTrees.clear();
      choppedTreeTimers.clear();
      if (chopArr != null) {
        for (int i = 0; i < chopArr.length(); i++) {
          long key = chopArr.getLong(i);
          choppedTrees.add(key);
          choppedTreeTimers.put(key, 150f);
        }
      }

      checkProceduralSpawns();
      for (GameBuildings.Building b : buildingManager.buildings) {
        String bk = buildingKey(b);
        if (lootedBuildingKeys.contains(bk)) lootedBuildings.add(b);
        if (b.type == GameBuildings.TYPE_GAS_STATION) {
          if (savedStationFuel.containsKey(bk)) b.fuelReserve = savedStationFuel.get(bk);
          if (savedStationDiscovered.contains(bk)) b.discovered = true;
        }
      }

      JSONArray carArr = root.optJSONArray("cars");
      if (carArr != null && carArr.length() > 0) {
        cars.clear();
        for (int i = 0; i < carArr.length(); i++) {
          JSONObject o = carArr.getJSONObject(i);
          Car c = new Car((float) o.getDouble("x"), (float) o.getDouble("y"), o.optBoolean("w", false));
          c.fuel = (float) o.optDouble("f", 100.0);
          c.hp = (float) o.optDouble("hp", c.working ? 100.0 : 0.0);
          c.hasStorageBox = o.optBoolean("box", false);
          JSONArray trArr = o.optJSONArray("trunk");
          if (trArr != null && c.trunkSlots != null) {
            for (int j = 0; j < TRUNK_MAX_SLOTS && j < trArr.length(); j++) {
              JSONObject cs = trArr.getJSONObject(j);
              c.trunkSlots[j].type = cs.optInt("t", -1);
              c.trunkSlots[j].count = cs.optInt("c", 0);
            }
          }
          cars.add(c);
        }
      }

      if (health <= 0) respawnPlayerAtBed();
      return true;
    } catch (Throwable t) {
      return false;
    }
  }

  private void clearSavedRun() {
    prefs.edit().remove("saved_run_v1").apply();
    hasSavedRun = false;
  }

  private static String buildingKey(GameBuildings.Building b) {
    return ((int) Math.round(b.x)) + "_" + ((int) Math.round(b.y));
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
    kbUp = kbDown = kbLeft = kbRight = kbShift = false;
    touchMoving = false;
    moving = false;
    movePointerId = -1;
    joyX = joyY = 0f;
    draggingSlider = 0;
    mapDragging = false;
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
      float extraBtm = (b.type == GameBuildings.TYPE_GAS_STATION) ? 26f : 0f;
      if (x >= b.x - pad && x <= b.x + b.w + pad && y >= b.y - pad && y <= b.y + b.h + extraBtm + pad) return true;
    }
    return false;
  }

  private boolean isPlayerIndoors() {
    for (GameBuildings.Building b : buildingManager.buildings) {
      if (px >= b.x + 5f && px <= b.x + b.w - 5f && py >= b.y + 5f && py <= b.y + b.h - 5f) return true;
    }
    return false;
  }

  private boolean isNearCampfire(float x, float y, float radius) {
    for (Structure st : structures.values()) {
      if (st.type == ST_FIRE) {
        float cx = (st.gx + 0.5f) * GRID_SIZE, cy = (st.gy + 0.5f) * GRID_SIZE;
        if (Math.hypot(x - cx, y - cy) < radius) return true;
      }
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
    if (isInsideAnySafeZone(bx + bw / 2f, by + bh / 2f, 54f)) return;
    if (isHighwayAt(bx + bw / 2f, by + bh / 2f) || isHighwayAt(bx + bw / 2f, by + bh + 18f)) return;
    float checkH = (type == GameBuildings.TYPE_GAS_STATION) ? (bh + 28f) : bh;
    if (!overlapsLakeRect(bx, by, bw, checkH)) {
      GameBuildings.Building b = new GameBuildings.Building(bx, by, bw, bh, type, bBiome, name);
      String bk = buildingKey(b);
      if (lootedBuildingKeys.contains(bk)) lootedBuildings.add(b);
      if (type == GameBuildings.TYPE_GAS_STATION) {
        if (savedStationFuel.containsKey(bk)) b.fuelReserve = savedStationFuel.get(bk);
        if (savedStationDiscovered.contains(bk)) b.discovered = true;
      }
      buildingManager.buildings.add(b);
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
    boolean farFromStart = (Math.abs(sx) + Math.abs(sy)) >= 3;
    boolean nearHighway = isHighwayNear(cx, cy, 170f);

    if (sx == 0 && sy == 0) {
      addBuildingIfDry(120f, -110f, bw, bh, GameBuildings.TYPE_FAMILY_HOUSE, bBiome, "Cottage");
      addBuildingIfDry(-155f, -120f, bw, bh, GameBuildings.TYPE_HARDWARE, bBiome, "Workshop");
      trashCans.add(new TrashCan(65f, -65f));
      trashCans.add(new TrashCan(-75f, -65f));
    } else if (farFromStart && ((nearHighway && (Math.abs(sx) + Math.abs(sy)) % 5 == 0 && (h % 3) == 0) || (!nearHighway && (h % 37) == 0))) {
      float gx = cx - 44f, gy = cy - 68f;
      if (!isHighwayAt(gx + 44f, gy + 32f) && !overlapsLakeRect(gx, gy, 88f, 92f) && !isInsideAnySafeZone(gx + 44f, gy + 32f, 60f)) {
        addBuildingIfDry(gx, gy, 88f, 60f, GameBuildings.TYPE_GAS_STATION, bBiome, "Abandoned Gas Station");
        if (cars.size() < 36 && (h % 2) == 0) {
          cars.add(new Car(gx + 108f, gy + 66f, (h % 4) == 0));
        }
      }
    } else if (isCitySector(sx, sy)) {
      addBuildingIfDry(cx - 125f, cy - 105f, bw, bh, GameBuildings.TYPE_FAMILY_HOUSE, bBiome, "Cottage");
      addBuildingIfDry(cx + 25f,  cy - 105f, bw, bh, GameBuildings.TYPE_PHARMACY,     bBiome, "Market");
      addBuildingIfDry(cx - 125f, cy + 25f,  bw, bh, GameBuildings.TYPE_CLINIC,       bBiome, "Clinic");
      addBuildingIfDry(cx + 25f,  cy + 25f,  bw, bh, GameBuildings.TYPE_HARDWARE,     bBiome, "Workshop");

      for (int lx = 0; lx < 16; lx++) {
        for (int ly = 0; ly < 16; ly++) {
          if (isCitySidewalk(lx, ly)) {
            float wx = (sx * 16 + lx - 8) * GRID_SIZE + 8f;
            float wy = (sy * 16 + ly - 8) * GRID_SIZE + 8f;
            if (!overlapsBuilding(wx, wy, 14f) && !isInsideAnySafeZone(wx, wy, 20f)
                && (cellHash(lx ^ sx, ly ^ sy) % 19 == 0)) {
              trashCans.add(new TrashCan(wx, wy));
            }
          }
        }
      }
      if (!isInsideAnySafeZone(cx + 50f, cy + 18f, 20f) && cars.size() < 36) {
        cars.add(new Car(cx + 50f, cy + 18f, false));
      }
      if ((h % 5) == 0) {
        addBuildingIfDry(cx - 40f, cy - 30f, bw, bh, GameBuildings.TYPE_DINER, bBiome, "Roadside Haven");
      }
    } else if ((h % 4) == 0) {
      float offX = ((h % 7) - 3) * 20f, offY = (((h >> 4) % 7) - 3) * 20f;
      addBuildingIfDry(cx + offX - 48f, cy + offY - 37f, bw, bh, GameBuildings.TYPE_FAMILY_HOUSE, bBiome, "Cabin");
    }
  }

  private void syncResources() {
    wood = getItemCount(ITEM_WOOD);
    stone = getItemCount(ITEM_STONE);
    scrap = getItemCount(ITEM_SCRAP);
    hasFlashlight = getItemCount(ITEM_FLASHLIGHT) > 0;
  }

  private int getItemCount(int type) {
    int total = 0;
    for (InvSlot s : inventory) if (!s.isEmpty() && s.type == type) total += s.count;
    return total;
  }

  private int getAccessibleItemCount(int type) {
    int total = getItemCount(type);
    for (Structure st : structures.values()) {
      if (st.type == ST_CHEST && st.chestSlots != null) {
        float cx = (st.gx + 0.5f) * GRID_SIZE, cy = (st.gy + 0.5f) * GRID_SIZE;
        if (Math.hypot(px - cx, py - cy) <= 46f) {
          for (InvSlot s : st.chestSlots) if (!s.isEmpty() && s.type == type) total += s.count;
        }
      }
    }
    for (Car c : cars) {
      if (c == drivenCar || Math.hypot(px - c.x, py - c.y) <= 46f) {
        int lim = c.getActiveSlotCount();
        for (int i = 0; i < lim; i++) {
          InvSlot s = c.trunkSlots[i];
          if (!s.isEmpty() && s.type == type) total += s.count;
        }
      }
    }
    return total;
  }

  private boolean consumeAccessibleItem(int type, int amount) {
    if (getAccessibleItemCount(type) < amount) return false;
    int rem = amount;
    for (int i = inventory.length - 1; i >= 0 && rem > 0; i--) {
      InvSlot s = inventory[i];
      if (!s.isEmpty() && s.type == type) {
        int take = Math.min(rem, s.count);
        s.count -= take; rem -= take;
        if (s.count <= 0) s.clear();
      }
    }
    for (Structure st : structures.values()) {
      if (rem <= 0) break;
      if (st.type == ST_CHEST && st.chestSlots != null) {
        float cx = (st.gx + 0.5f) * GRID_SIZE, cy = (st.gy + 0.5f) * GRID_SIZE;
        if (Math.hypot(px - cx, py - cy) <= 46f) {
          for (int i = st.chestSlots.length - 1; i >= 0 && rem > 0; i--) {
            InvSlot s = st.chestSlots[i];
            if (!s.isEmpty() && s.type == type) {
              int take = Math.min(rem, s.count);
              s.count -= take; rem -= take;
              if (s.count <= 0) s.clear();
            }
          }
        }
      }
    }
    for (Car c : cars) {
      if (rem <= 0) break;
      if (c == drivenCar || Math.hypot(px - c.x, py - c.y) <= 46f) {
        int lim = c.getActiveSlotCount();
        for (int i = lim - 1; i >= 0 && rem > 0; i--) {
          InvSlot s = c.trunkSlots[i];
          if (!s.isEmpty() && s.type == type) {
            int take = Math.min(rem, s.count);
            s.count -= take; rem -= take;
            if (s.count <= 0) s.clear();
          }
        }
      }
    }
    syncResources();
    return rem <= 0;
  }

  private int getAvailWood() { return getAccessibleItemCount(ITEM_WOOD); }
  private int getAvailStone() { return getAccessibleItemCount(ITEM_STONE); }
  private int getAvailScrap() { return getAccessibleItemCount(ITEM_SCRAP); }

  private float getTotalWeight() {
    float w = 0f;
    for (InvSlot s : inventory) if (!s.isEmpty()) w += s.count * ITEM_WEIGHTS[s.type];
    return w;
  }

  private boolean isOverencumbered() { return getTotalWeight() > getEffectiveMaxWeight() + 0.001f; }

  private boolean addItem(int type, int amount) {
    int rem = amount;
    int maxS = ITEM_MAX_STACK[type];
    for (InvSlot s : inventory) {
      if (!s.isEmpty() && s.type == type && s.count < maxS) {
        int add = Math.min(rem, maxS - s.count);
        s.count += add;
        rem -= add;
        if (rem <= 0) { syncResources(); return true; }
      }
    }
    for (InvSlot s : inventory) {
      if (s.isEmpty()) {
        int add = Math.min(rem, maxS);
        s.type = type;
        s.count = add;
        rem -= add;
        if (rem <= 0) { syncResources(); return true; }
      }
    }
    syncResources();
    return rem < amount;
  }

  private boolean addItemToSlots(InvSlot[] slots, int limit, int type, int amount) {
    if (slots == null) return false;
    int cap = Math.min(slots.length, limit);
    int rem = amount;
    int maxS = ITEM_MAX_STACK[type];
    for (int i = 0; i < cap; i++) {
      InvSlot s = slots[i];
      if (!s.isEmpty() && s.type == type && s.count < maxS) {
        int add = Math.min(rem, maxS - s.count);
        s.count += add; rem -= add;
        if (rem <= 0) return true;
      }
    }
    for (int i = 0; i < cap; i++) {
      InvSlot s = slots[i];
      if (s.isEmpty()) {
        int add = Math.min(rem, maxS);
        s.type = type; s.count = add; rem -= add;
        if (rem <= 0) return true;
      }
    }
    return rem < amount;
  }

  private InvSlot[] getOpenContainerSlots() {
    if (openCompanionPack != null) return openCompanionPack.packSlots;
    if (openChestStructure != null) return openChestStructure.chestSlots;
    if (openTrunkCar != null) return openTrunkCar.trunkSlots;
    return null;
  }

  private int getOpenContainerActiveCount() {
    if (openTrunkCar != null) return openTrunkCar.getActiveSlotCount();
    return INV_SLOTS;
  }

  private int getOpenContainerPageOffset() {
    if (openTrunkCar != null && openTrunkCar.hasStorageBox && trunkPage == 1) return INV_SLOTS;
    return 0;
  }

  private boolean consumeItem(int type, int amount) {
    if (getItemCount(type) < amount) return false;
    int rem = amount;
    for (int i = inventory.length - 1; i >= 0 && rem > 0; i--) {
      InvSlot s = inventory[i];
      if (!s.isEmpty() && s.type == type) {
        int take = Math.min(rem, s.count);
        s.count -= take;
        rem -= take;
        if (s.count <= 0) s.clear();
      }
    }
    syncResources();
    return true;
  }

  private void sortAndMergeSlots(InvSlot[] slots, int limit) {
    if (slots == null) return;
    int cap = Math.min(slots.length, limit);
    int[] counts = new int[ITEM_COUNT];
    for (int i = 0; i < cap; i++) {
      InvSlot s = slots[i];
      if (!s.isEmpty() && s.type >= 0 && s.type < ITEM_COUNT) counts[s.type] += s.count;
      s.clear();
    }
    int idx = 0;
    for (int t = 0; t < ITEM_COUNT && idx < cap; t++) {
      int rem = counts[t];
      while (rem > 0 && idx < cap) {
        int put = Math.min(rem, ITEM_MAX_STACK[t]);
        slots[idx].type = t;
        slots[idx].count = put;
        rem -= put;
        idx++;
      }
    }
    syncResources();
    sfxFlags |= 8;
  }

  private void giveOrDropItem(int type, int count, float wx, float wy, String popup, int col) {
    if (addItem(type, count)) {
      sfxFlags |= 8;
      if (popup != null) floatingTexts.add(new FloatingText(wx, wy - 10f, popup, col));
    } else {
      itemDrops.add(new ItemDrop(wx, wy, type, count, 0.5f));
      floatingTexts.add(new FloatingText(wx, wy - 12f, "Bag Full!", 0xffff7a7a));
    }
  }

  private int findFirstItemSlot(int type) {
    for (int i = 0; i < INV_SLOTS; i++) if (!inventory[i].isEmpty() && inventory[i].type == type) return i;
    return -1;
  }

  private void tryQuickHeal() {
    if (health <= 0) return;
    if (fractured) {
      int idx = findFirstItemSlot(ITEM_SPLINT);
      if (idx >= 0) { useInventorySlot(idx); return; }
    }
    if (bleeding) {
      int idx = findFirstItemSlot(ITEM_BANDAGE);
      if (idx < 0) idx = findFirstItemSlot(ITEM_RAGS);
      if (idx >= 0) { useInventorySlot(idx); return; }
    }
    if (infected) {
      int milkIdx = findFirstItemSlot(ITEM_MILK);
      if (milkIdx >= 0) { useInventorySlot(milkIdx); return; }
      if (infectionProgress < 45f) {
        int idx = findFirstItemSlot(ITEM_ALCOHOL);
        if (idx >= 0) { useInventorySlot(idx); return; }
      }
      int idx = findFirstItemSlot(ITEM_ANTIBIOTICS);
      if (idx >= 0) { useInventorySlot(idx); return; }
      int alc = findFirstItemSlot(ITEM_ALCOHOL);
      if (alc >= 0) { useInventorySlot(alc); return; }
    }
    if (health < 95) {
      int idx = findFirstItemSlot(ITEM_BANDAGE);
      if (idx >= 0) { useInventorySlot(idx); return; }
    }
    floatingTexts.add(new FloatingText(px, py - 16f, "No Needed Meds!", 0xffffa0a0));
  }

  private void tryQuickEat() {
    if (health <= 0) return;
    if (hunger >= 98) { floatingTexts.add(new FloatingText(px, py - 16f, "Not Hungry!", 0xffd5dde8)); return; }
    int[] order = {ITEM_COOKED_MEAT, ITEM_COOKED_FISH, ITEM_BREAD, ITEM_RATION, ITEM_BAKED_POTATO, ITEM_BERRIES, ITEM_EGG, ITEM_CARROT, ITEM_MILK};
    for (int t : order) {
      int idx = findFirstItemSlot(t);
      if (idx >= 0) { useInventorySlot(idx); return; }
    }
    floatingTexts.add(new FloatingText(px, py - 16f, "No Food!", 0xffffa0a0));
  }

  private void tryQuickDrink() {
    if (health <= 0) return;
    if (thirst >= 98) { floatingTexts.add(new FloatingText(px, py - 16f, "Not Thirsty!", 0xffd5dde8)); return; }
    int wIdx = findFirstItemSlot(ITEM_WATER);
    if (wIdx < 0) wIdx = findFirstItemSlot(ITEM_MILK);
    if (wIdx >= 0) useInventorySlot(wIdx);
    else floatingTexts.add(new FloatingText(px, py - 16f, "No Water!", 0xffffa0a0));
  }

  private void holdInventorySlot(int idx) {
    if (idx < 0 || idx >= INV_SLOTS) return;
    InvSlot s = inventory[idx];
    if (s.isEmpty()) return;
    int t = s.type;
    if (t == ITEM_SPEAR) { currentWeapon = WEP_SPEAR; floatingTexts.add(new FloatingText(px, py - 16f, "Equipped Spear", 0xffffd859)); }
    else if (t == ITEM_SLEDGE) { currentWeapon = WEP_SLEDGE; floatingTexts.add(new FloatingText(px, py - 16f, "Equipped Heavy Sledge", 0xffffd859)); }
    else if (t == ITEM_PISTOL) { currentWeapon = WEP_PISTOL; floatingTexts.add(new FloatingText(px, py - 16f, "Equipped Pistol", 0xffffd859)); }
    else if (t == ITEM_ROD) { currentWeapon = WEP_ROD; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Equipped Fishing Rod", 0xff7ad2ff)); }
    else if (t == ITEM_HOE) { currentWeapon = WEP_HOE; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Equipped Wooden Hoe", 0xffa8f59c)); }
    else if (t == ITEM_BUCKET) { currentWeapon = WEP_BUCKET; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Bucket (Use on Cow)", 0xffd5dde8)); }
    else if (t == ITEM_SAPLING) { currentWeapon = WEP_SAPLING; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Sapling (Tap/Space to Plant)", 0xff8ce06c)); }
    else if (t == ITEM_SEEDS) { currentWeapon = WEP_SEEDS; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Seeds (Lure/Breed Chickens & Plant)", 0xffe8c266)); }
    else if (t == ITEM_WHEAT) { currentWeapon = WEP_WHEAT; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Wheat (Lure/Breed Cows & Deer)", 0xffe8c266)); }
    else if (t == ITEM_CARROT) { currentWeapon = WEP_CARROT; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Carrot (Lure Pigs & Plant)", 0xffff9e4d)); }
    else if (t == ITEM_POTATO) { currentWeapon = WEP_POTATO; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Potato (Lure Pigs & Plant)", 0xffd6a669)); }
    else { useInventorySlot(idx); return; }
    sfxFlags |= 8;
  }

  private static boolean isHoldableItem(int t) {
    return t == ITEM_SPEAR || t == ITEM_SLEDGE || t == ITEM_PISTOL || t == ITEM_ROD || t == ITEM_HOE
        || t == ITEM_BUCKET || t == ITEM_SAPLING || t == ITEM_SEEDS || t == ITEM_WHEAT
        || t == ITEM_CARROT || t == ITEM_POTATO;
  }

  private void useInventorySlot(int idx) {
    if (idx < 0 || idx >= INV_SLOTS) return;
    InvSlot s = inventory[idx];
    if (s.isEmpty()) return;
    int t = s.type;
    boolean used = false;

    if (t == ITEM_RAGS) {
      if (!bleeding) { floatingTexts.add(new FloatingText(px, py - 16f, "Not Bleeding!", 0xffffa0a0)); return; }
      bleeding = false;
      if (disinfectedTimer <= 0f && antibioticImmunityTimer <= 0f && random.nextFloat() < 0.45f) {
        infected = true;
        infectionProgress = Math.max(infectionProgress, 20f);
        floatingTexts.add(new FloatingText(px, py - 16f, "Bleed Stopped - Infected!", 0xff94e864));
      } else {
        floatingTexts.add(new FloatingText(px, py - 16f, "Bleed Stopped", 0xffa8f59c));
      }
      used = true;
    } else if (t == ITEM_BANDAGE) {
      if (!bleeding && health >= 100) { floatingTexts.add(new FloatingText(px, py - 16f, "Healthy!", 0xffd5dde8)); return; }
      bleeding = false;
      healingRegenTimer = Math.max(healingRegenTimer, 14f);
      floatingTexts.add(new FloatingText(px, py - 16f, "Bandaged (+Regen)", 0xff7ae070));
      used = true;
    } else if (t == ITEM_ALCOHOL) {
      disinfectedTimer = 30f;
      if (infected) {
        if (infectionProgress < 45f) {
          infected = false; infectionProgress = 0f;
          floatingTexts.add(new FloatingText(px, py - 16f, "Early Infection Cleared!", 0xff8ce0ff));
        } else {
          infectionProgress = Math.max(25f, infectionProgress - 25f);
          floatingTexts.add(new FloatingText(px, py - 16f, "Disinfected (Need Meds)", 0xff8ce0ff));
        }
      } else {
        floatingTexts.add(new FloatingText(px, py - 16f, "Disinfected (30s)", 0xff8ce0ff));
      }
      used = true;
    } else if (t == ITEM_ANTIBIOTICS) {
      if (!infected && infectionProgress <= 1f) { floatingTexts.add(new FloatingText(px, py - 16f, "Not Infected!", 0xffd5dde8)); return; }
      infected = false; infectionProgress = 0f; antibioticImmunityTimer = 25f;
      floatingTexts.add(new FloatingText(px, py - 16f, "Infection Cured!", 0xff8ce06c));
      used = true;
    } else if (t == ITEM_SPLINT) {
      if (!fractured) { floatingTexts.add(new FloatingText(px, py - 16f, "No Fracture!", 0xffd5dde8)); return; }
      fractured = false;
      floatingTexts.add(new FloatingText(px, py - 16f, "Fracture Splinted!", 0xffe8c266));
      used = true;
    } else if (t == ITEM_BERRIES) {
      if (hunger >= 100 && thirst >= 100) return;
      hunger = Math.min(100, hunger + 18); thirst = Math.min(100, thirst + 5);
      floatingTexts.add(new FloatingText(px, py - 16f, "+18 Food", 0xffffbe55));
      used = true;
    } else if (t == ITEM_RATION) {
      if (hunger >= 100 && thirst >= 100) return;
      hunger = Math.min(100, hunger + 35); thirst = Math.min(100, thirst + 20);
      floatingTexts.add(new FloatingText(px, py - 16f, "+35 Food +20 Water", 0xffffd859));
      used = true;
    } else if (t == ITEM_WATER) {
      if (thirst >= 100) return;
      thirst = Math.min(100, thirst + 40);
      floatingTexts.add(new FloatingText(px, py - 16f, "+40 Thirst", 0xff5ec2ff));
      used = true;
    } else if (t == ITEM_COOKED_FISH) {
      if (hunger >= 100 && health >= 100) return;
      hunger = Math.min(100, hunger + 40); health = Math.min(100, health + 8);
      floatingTexts.add(new FloatingText(px, py - 16f, "+40 Food +8 HP", 0xff7ae070));
      used = true;
    } else if (t == ITEM_COOKED_MEAT) {
      if (hunger >= 100 && health >= 100) return;
      hunger = Math.min(100, hunger + 55); health = Math.min(100, health + 10);
      floatingTexts.add(new FloatingText(px, py - 16f, "+55 Food +10 HP", 0xff7ae070));
      used = true;
    } else if (t == ITEM_BREAD) {
      if (hunger >= 100) return;
      hunger = Math.min(100, hunger + 38);
      floatingTexts.add(new FloatingText(px, py - 16f, "+38 Food", 0xffffd859));
      used = true;
    } else if (t == ITEM_BAKED_POTATO) {
      if (hunger >= 100) return;
      hunger = Math.min(100, hunger + 35);
      floatingTexts.add(new FloatingText(px, py - 16f, "+35 Food", 0xffffd859));
      used = true;
    } else if (t == ITEM_CARROT) {
      if (hunger >= 100) { holdInventorySlot(idx); return; }
      hunger = Math.min(100, hunger + 16);
      floatingTexts.add(new FloatingText(px, py - 16f, "+16 Food", 0xffff9e4d));
      used = true;
    } else if (t == ITEM_EGG) {
      if (hunger >= 100) return;
      hunger = Math.min(100, hunger + 18);
      floatingTexts.add(new FloatingText(px, py - 16f, "+18 Food", 0xfff5e6b3));
      used = true;
    } else if (t == ITEM_MILK) {
      if (thirst >= 100 && hunger >= 100 && !infected) return;
      thirst = Math.min(100, thirst + 30); hunger = Math.min(100, hunger + 10);
      if (infected) {
        infected = false; infectionProgress = 0f;
        floatingTexts.add(new FloatingText(px, py - 16f, "Milk Cured Infection!", 0xff8ce0ff));
      } else {
        floatingTexts.add(new FloatingText(px, py - 16f, "+30 Thirst +10 Food", 0xffffffff));
      }
      used = true;
    } else if (t == ITEM_RAW_FISH || t == ITEM_RAW_MEAT) {
      floatingTexts.add(new FloatingText(px, py - 16f, "Cook at Campfire [E]!", 0xffffa666));
    } else if (t == ITEM_GAS_FULL) {
      Car targetCar = (drivenCar != null) ? drivenCar : getNearbyCar(px, py, 34f);
      if (targetCar == null || !targetCar.working) {
        floatingTexts.add(new FloatingText(px, py - 16f, "Stand near Working Car!", 0xffffa0a0));
        return;
      }
      if (targetCar.fuel >= 99f) {
        floatingTexts.add(new FloatingText(px, py - 16f, "Car Tank Full!", 0xffd5dde8));
        return;
      }
      targetCar.fuel = Math.min(100f, targetCar.fuel + 60f);
      s.count--;
      if (s.count <= 0) s.clear();
      giveOrDropItem(ITEM_GAS_EMPTY, 1, px, py, "Car +60% Fuel!", 0xff5eff82);
      syncResources();
      sfxFlags |= 8;
      return;
    } else if (t == ITEM_GAS_EMPTY) {
      floatingTexts.add(new FloatingText(px, py - 16f, "Refill at Abandoned Gas Station [E]!", 0xffffd859));
    } else if (t == ITEM_STORAGE_BOX) {
      Car targetCar = (drivenCar != null) ? drivenCar : getNearbyCar(px, py, 34f);
      if (targetCar != null && !targetCar.hasStorageBox) {
        targetCar.hasStorageBox = true;
        floatingTexts.add(new FloatingText(px, py - 16f, "Car Trunk Upgraded to 40 Slots!", 0xff5eff82));
        used = true;
      } else {
        int[] tg = getPreviewGridTarget();
        if (isPlacementValid(tg[0], tg[1])) {
          structures.put(gridKey(tg[0], tg[1]), new Structure(tg[0], tg[1], ST_CHEST));
          baseCoreX = (tg[0] + 0.5f) * GRID_SIZE;
          baseCoreY = (tg[1] + 0.5f) * GRID_SIZE;
          hasBasePlaced = true;
          bagOpen = false;
          floatingTexts.add(new FloatingText(baseCoreX, tg[1] * GRID_SIZE - 4f, "Placed Storage Box!", 0xffffc44d));
          used = true;
        } else {
          floatingTexts.add(new FloatingText(px, py - 16f, "Move to Open Ground or Car!", 0xffff7a7a));
          return;
        }
      }
    } else if (t == ITEM_FLOODLIGHT) {
      int[] tg = getPreviewGridTarget();
      if (isPlacementValid(tg[0], tg[1])) {
        structures.put(gridKey(tg[0], tg[1]), new Structure(tg[0], tg[1], ST_FLOODLIGHT));
        bagOpen = false;
        floatingTexts.add(new FloatingText((tg[0] + 0.5f) * GRID_SIZE, tg[1] * GRID_SIZE - 4f, "Floodlight Placed!", 0xffffe27a));
        used = true;
      } else {
        floatingTexts.add(new FloatingText(px, py - 16f, "Spot Blocked!", 0xffff7a7a));
        return;
      }
    } else if (t == ITEM_SCANNER) {
      triggerRadioScanner();
      return;
    } else if (t == ITEM_BATTERY) {
      Structure fl = getNearbyFloodlight(px, py, 28f);
      if (fl != null && fl.batteryLevel < 99f) {
        fl.batteryLevel = 100f;
        fl.lightOn = true;
        floatingTexts.add(new FloatingText(px, py - 16f, "Floodlight Recharged!", 0xffffe27a));
        used = true;
      } else {
        if (battery >= 99f) { floatingTexts.add(new FloatingText(px, py - 16f, "Battery Full!", 0xffd5dde8)); return; }
        battery = Math.min(100f, battery + 55f);
        floatingTexts.add(new FloatingText(px, py - 16f, "+55% Battery", 0xffffe27a));
        used = true;
      }
    } else if (t == ITEM_FLASHLIGHT) {
      toggleFlashlight();
    } else if (isHoldableItem(t)) {
      holdInventorySlot(idx);
    } else if (t == ITEM_BACKPACK) {
      maxWeight += 10f;
      floatingTexts.add(new FloatingText(px, py - 16f, "Capacity Expanded to " + (int) maxWeight + "kg!", 0xff7ae070));
      used = true;
    }

    if (used) {
      sfxFlags |= 8;
      s.count--;
      if (s.count <= 0) s.clear();
      syncResources();
    }
  }

  private void dropInventorySlot(int idx, boolean all) {
    if (idx < 0 || idx >= INV_SLOTS) return;
    InvSlot s = inventory[idx];
    if (s.isEmpty()) return;
    int dropAmt = all ? s.count : 1;
    int type = s.type;
    s.count -= dropAmt;
    if (s.count <= 0) s.clear();
    syncResources();
    itemDrops.add(new ItemDrop(px + (facingRight ? 8f : -8f), py + 6f, type, dropAmt, 0.5f));
    sfxFlags |= 8;
  }
  private void resetWorld() {
    px = 0f; py = 0f;
    health = 100; hunger = 100; thirst = 100; stamina = 100f;
    kills = 0; newBestThisRun = false;
    batDamage = 1; batLevel = 1; reachLevel = 1; packLevel = 1; maxWeight = 35.0f;
    baseCoreX = 0f; baseCoreY = 0f; hasBasePlaced = false;
    bedSpawnX = 0f; bedSpawnY = 0f; hasBedSpawn = false;
    treesChoppedForSapling = 0;
    radioPingTimer = 0f; radioPingLabel = "";

    bleeding = false; infected = false; fractured = false;
    bleedTickTimer = 0f; infectionProgress = 0f; infectTickTimer = 0f;
    disinfectedTimer = 0f; antibioticImmunityTimer = 0f; healingRegenTimer = 0f; healingTickTimer = 0f;
    wetness = 0f; coldLevel = 0f; coldTickTimer = 0f; docHarrowHealCd = 0f;

    hasFlashlight = false; flashlightOn = false; battery = 100f;
    currentWeapon = WEP_BAT; gunShootCooldown = 0f; drivenCar = null; lowFuelMsgCooldown = 0f;
    isFishing = false; fishBite = false; fishWaitTimer = 0f; fishBiteWindow = 0f;
    openChestStructure = null; openTrunkCar = null; openCompanionPack = null;
    activeTalkNpc = null; dialogueOpen = false; tradeOpen = false;

    dayTime = 0.20f; dayCount = 1;
    raining = false; rainIntensity = 0f; weatherTimer = 220f;
    mapCamX = 0f; mapCamY = 0f; mapRange = 950f; mapDragging = false; trunkPage = 0;

    for (InvSlot s : inventory) s.clear();
    selectedInvSlot = 0; selectedChestSlot = 0; craftPage = 0;
    addItem(ITEM_RAGS, 2);
    addItem(ITEM_ALCOHOL, 1);
    addItem(ITEM_WATER, 1);
    addItem(ITEM_GAS_EMPTY, 1);
    syncResources();

    facingRight = true; aimX = 1f; aimY = 0f;
    touchMoving = false; moving = false; movePointerId = -1; joyX = joyY = 0f;
    mouseAiming = false;
    swingTimer = 0f; playerHurtFlash = 0f; drinkCooldown = 0f; campfireHealTimer = 0f;
    shakeTimer = 0f;
    hungerDrainTimer = 0f; thirstDrainTimer = 0f; starveDrainTimer = 0f;
    survivalSeconds = 0f; spawnTimer = 0f; animalSpawnTimer = 0f; resourceRespawnTimer = 0f; autoSaveTimer = 0f; factionSpawnTimer = 8f;
    buildMode = false; demolishMode = false; settingsOpen = false; craftOpen = false; bagOpen = false; chestOpen = false; mapOpen = false;
    hasMoved = false; hasAttacked = false;
    hintFadeTimer = hintDismissed ? 0f : 1.0f;

    zombies.clear(); animals.clear(); resources.clear(); trashCans.clear(); cars.clear();
    itemDrops.clear(); bullets.clear(); ponds.clear(); berryBushes.clear(); bolts.clear(); floatingTexts.clear();
    plantedTrees.clear(); waypoints.clear(); farmCrops.clear(); choppedTrees.clear(); choppedTreeTimers.clear(); structures.clear();
    factionManager.factionNpcs.clear();
    factionManager.initCamps();
    buildingManager.buildings.clear();
    generatedSectors.clear();
    lootedBuildings.clear();
    lootedBuildingKeys.clear();
    savedStationFuel.clear();
    savedStationDiscovered.clear();

    settlementManager.resetNpcs();
    settlementManager.populateSettlementBuildings(buildingManager);
    for (GameBuildings.Building b : buildingManager.buildings) {
      lootedBuildings.add(b);
    }
    for (int[] sp : settlementManager.getSettlementStructureSpecs()) {
      structures.put(gridKey(sp[0], sp[1]), new Structure(sp[0], sp[1], sp[2]));
    }
    for (int[] fm : settlementManager.getOakhavenFarmSpecs()) {
      farmCrops.put(gridKey(fm[0], fm[1]), new FarmCrop(fm[0], fm[1], fm[2], 2, 42f));
    }

    checkProceduralSpawns();

    Car starterCar = new Car(35f, 25f, true);
    starterCar.trunkSlots[0].type = ITEM_GAS_FULL;
    starterCar.trunkSlots[0].count = 1;
    cars.add(starterCar);
    for (float[] cs : settlementManager.getSettlementCarSpecs()) {
      cars.add(new Car(cs[0], cs[1], cs[2] > 0.5f));
    }

    for (int i = 0; i < 28; i++) {
      float rx = random.nextInt(440) - 220, ry = random.nextInt(280) - 140;
      if (Math.hypot(rx, ry) < 28) rx += 40;
      if (!isSolidImpassable((int) Math.floor(rx / GRID_SIZE), (int) Math.floor(ry / GRID_SIZE))
          && !overlapsBuilding(rx, ry, 18f) && !isInsideAnySafeZone(rx, ry, 12f))
        resources.add(new Resource(rx, ry, i % 2));
    }
    for (int i = 0; i < 3; i++) spawnPondAtAngle(125f, 270f);
    spawnBushAtAngle(55f, 110f);
    spawnBushAtAngle(85f, 145f);
    for (int i = 0; i < 7; i++) spawnBushAtAngle(140f, 290f);
    for (int i = 0; i < 5; i++) spawnZombieNearPlayer(260f, 440f);
    for (int i = 0; i < 12; i++) spawnAnimalNearPlayer(45f, 185f);
  }

  private void spawnPondAtAngle(float minD, float maxD) {
    for (int t = 0; t < 12; t++) {
      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);
      float x = px + (float) Math.cos(a) * d, y = py + (float) Math.sin(a) * d;
      if (getBiome(x, y) != BIOME_CITY && !isLakeAt(x, y) && !overlapsBuilding(x, y, 30f)
          && !isInsideAnySafeZone(x, y, 25f)) { ponds.add(new Pond(x, y)); return; }
    }
  }

  private void spawnBushAtAngle(float minD, float maxD) {
    for (int t = 0; t < 12; t++) {
      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);
      float x = px + (float) Math.cos(a) * d, y = py + (float) Math.sin(a) * d;
      if (!isSolidImpassable((int) Math.floor(x / GRID_SIZE), (int) Math.floor(y / GRID_SIZE))
          && !overlapsBuilding(x, y, 16f) && !isInsideAnySafeZone(x, y, 12f)) { berryBushes.add(new BerryBush(x, y)); return; }
    }
  }

  private void spawnZombieNearPlayer(float minD, float maxD) {
    for (int attempt = 0; attempt < 20; attempt++) {
      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);
      float zx = px + (float) Math.cos(a) * d, zy = py + (float) Math.sin(a) * d;
      if (isInsideAnySafeZone(zx, zy, 36f)) continue;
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
      if (isInsideAnySafeZone(ax, ay, 16f)) continue;
      int gx = (int) Math.floor(ax / GRID_SIZE), gy = (int) Math.floor(ay / GRID_SIZE);
      if (isSolidImpassable(gx, gy) || structures.containsKey(gridKey(gx, gy)) || overlapsBuilding(ax, ay, 8f)) continue;
      int biome = getBiome(ax, ay);
      int type;
      float r = random.nextFloat();
      if (biome == BIOME_SNOW) type = (r < 0.55f) ? AN_FOX : AN_RABBIT;
      else if (biome == BIOME_DESERT) type = (r < 0.65f) ? AN_RABBIT : AN_CHICKEN;
      else {
        if (r < 0.20f) type = AN_COW;
        else if (r < 0.38f) type = AN_PIG;
        else if (r < 0.58f) type = AN_CHICKEN;
        else if (r < 0.74f) type = AN_DEER;
        else if (r < 0.88f) type = AN_RABBIT;
        else type = AN_FOX;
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

  private static float distToSegment(float px, float py, float ax, float ay, float bx, float by) {
    float vx = bx - ax, vy = by - ay;
    float wx = px - ax, wy = py - ay;
    float len2 = vx * vx + vy * vy;
    float t = (len2 > 0.001f) ? Math.max(0f, Math.min(1f, (wx * vx + wy * vy) / len2)) : 0f;
    float dx = px - (ax + t * vx), dy = py - (ay + t * vy);
    return (float) Math.hypot(dx, dy);
  }

  private static boolean isHighwayNear(float wx, float wy, float halfWidth) {
    if (Math.hypot(wx, wy) < 40f) return false;
    for (GameSettlements.Settlement s : GameSettlements.SETTLEMENTS) {
      if (distToSegment(wx, wy, 0f, 0f, s.cx, s.cy) <= halfWidth) return true;
    }
    return false;
  }

  private static boolean isHighwayAt(float wx, float wy) {
    return isHighwayNear(wx, wy, 17f);
  }

  private static int getBiome(float wx, float wy) {
    if (isInsideAnySafeZone(wx, wy, 12f)) return BIOME_FOREST;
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
    if (isInsideAnySafeZone(wx, wy, 20f)) return false;
    if (isHighwayAt(wx, wy)) return false;
    int gx = (int) Math.floor(wx / GRID_SIZE), gy = (int) Math.floor(wy / GRID_SIZE);
    if (isCityTile(gx, gy)) return false;
    float dx = wx + 108f, dy = wy - 64f;
    float dSpawnLake = (float) Math.hypot(dx * 0.92f, dy * 1.12f);
    float warp = (fbmNoise(wx * 0.025f, wy * 0.025f) - 0.5f) * 26f;
    if (dSpawnLake + warp < 46f) return true;
    int biome = getBiome(wx, wy);
    float lv = fbmNoise(wx * 0.0062f - 4.2f, wy * 0.0062f + 7.9f);
    if (biome == BIOME_DESERT) return lv > 0.75f;
    return lv > 0.655f;
  }

  private static boolean isLakeTile(int tx, int ty) { return isLakeAt(tx * 16f + 8f, ty * 16f + 8f); }

  private static boolean isForestPath(float wx, float wy) {
    if (isLakeAt(wx, wy)) return false;
    if (isHighwayAt(wx, wy)) return true;
    if (getBiome(wx, wy) != BIOME_FOREST) return false;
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

  private static boolean isCityTile(int gx, int gy) { return isCitySector((gx + 8) >> 4, (gy + 8) >> 4); }
  private static boolean isCityRoad(int lx, int ly) { return lx == 6 || lx == 7 || ly == 7 || ly == 8; }
  private static boolean isCitySidewalk(int lx, int ly) { return !isCityRoad(lx, ly) && (lx == 5 || lx == 8 || ly == 6 || ly == 9); }
  private static boolean isCityBuildingTile(int gx, int gy) { return false; }

  private boolean isStreetlampTile(int gx, int gy) {
    if (!isCityTile(gx, gy)) return false;
    float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;
    if (overlapsBuilding(wx, wy, 16f) || isInsideAnySafeZone(wx, wy, 16f)) return false;
    int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
    return (lx == 5 && ly == 6) || (lx == 8 && ly == 9) || (lx == 5 && ly == 13) || (lx == 8 && ly == 2);
  }

  private boolean isRubbleTile(int gx, int gy) {
    if (!isCityTile(gx, gy)) return false;
    float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;
    if (overlapsBuilding(wx, wy, 18f) || isInsideAnySafeZone(wx, wy, 16f)) return false;
    int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
    if (isCityBuildingTile(gx, gy) || isStreetlampTile(gx, gy) || isCityRoad(lx, ly)) return false;
    return (cellHash(gx, gy) % 13) == 0;
  }

  private boolean isSolidImpassable(int gx, int gy) {
    if (isLakeTile(gx, gy)) return true;
    float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;
    int biome = getBiome(wx, wy);
    if (biome == BIOME_CITY || isCityTile(gx, gy)) {
      if (isCityBuildingTile(gx, gy) || isRubbleTile(gx, gy)) return true;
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

  private static boolean isSolidToZombies(int t) { return t == ST_WOOD || t == ST_STONE || t == ST_GATE || t == ST_TOWER || t == ST_COLLECTOR || t == ST_CHEST || t == ST_FLOODLIGHT; }
  private static boolean isSolidToPlayer(int t) { return t == ST_WOOD || t == ST_STONE || t == ST_TOWER || t == ST_COLLECTOR || t == ST_CHEST || t == ST_FLOODLIGHT; }
  private boolean isGateOpen(Structure st) {
    float cx = (st.gx + 0.5f) * GRID_SIZE, cy = (st.gy + 0.5f) * GRID_SIZE;
    return Math.hypot(px - cx, py - cy) < 22f;
  }
  private static float treeWorldX(int tx, int hash) { return tx * TREE_CELL + 7 + (hash % 14); }
  private static float treeWorldY(int ty, int hash) { return ty * TREE_CELL + 7 + ((hash >> 5) % 14); }

  private static boolean hasTreeAtCell(int tx, int ty, int hash) {
    float wx = treeWorldX(tx, hash), wy = treeWorldY(ty, hash);
    if (Math.hypot(wx, wy) < 26f) return false;
    if (isInsideAnySafeZone(wx, wy, 14f)) return false;
    if (isHighwayNear(wx, wy, 24f)) return false;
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

  @Override protected void onDetachedFromWindow() {
    saveGameState();
    saveSettingsPrefs();
    stopAudio();
    super.onDetachedFromWindow();
  }

  @Override protected void onWindowVisibilityChanged(int v) {
    super.onWindowVisibilityChanged(v);
    viewVisible = (v == VISIBLE);
    if (!viewVisible) {
      saveGameState();
      saveSettingsPrefs();
    }
  }

  @Override public void onWindowFocusChanged(boolean hasWindowFocus) {
    super.onWindowFocusChanged(hasWindowFocus);
    if (!hasWindowFocus) {
      clearInputState();
      saveGameState();
    }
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
      if (!settingsOpen && !craftOpen && !bagOpen && !chestOpen && !mapOpen && !dialogueOpen && !tradeOpen) updateGame(dt);

      float sx = (shakeTimer > 0f) ? (random.nextFloat() * 2f - 1f) * shakeIntensity : 0f;
      float sy = (shakeTimer > 0f) ? (random.nextFloat() * 2f - 1f) * shakeIntensity : 0f;
      cameraX = px - viewW / 2f + sx; cameraY = py - viewH / 2f + sy;

      c.drawColor(0xff3f7a1b);
      c.save(); c.scale(worldScale, worldScale);
      drawGround(c, viewW, viewH);
      drawForestGroundScatter(c, viewW, viewH);
      drawFarmPlots(c, viewW, viewH);
      buildingManager.updateAndRender(c, cameraX, cameraY, px, py);
      prepareAndDrawEntities(c, viewW, viewH);
      drawFishingLineAndBobber(c);
      drawBullets(c);
      drawBolts(c);
      if (buildMode && health > 0) drawBuildPreview(c);
      if (!buildMode && health > 0 && (currentWeapon == WEP_HOE || currentWeapon == WEP_SEEDS || currentWeapon == WEP_CARROT || currentWeapon == WEP_POTATO)) {
        drawFarmingPreview(c);
      }
      drawWorldPrompts(c);
      drawFloatingTexts(c);
      c.restore();

      if (rainIntensity > 0.01f || getBiome(px, py) == BIOME_SNOW) drawWeatherParticles(c, w, h, dp);
      drawDayNightOverlay(c, w, h, worldScale, viewW, viewH);

      if (playerHurtFlash > 0f) c.drawColor(((int) (Math.min(1f, playerHurtFlash / 0.25f) * 85f) << 24) | 0xff2222);

      drawHud(c, dp);
      drawBaseCompassIndicator(c, w, h, dp);
      drawMinimap(c, w, dp, rSafe);
      drawBottomButtons(c, w, h, dp, rSafe);
      if (buildMode && health > 0) drawBuildToolbar(c, h, dp);
      if (touchMoving && health > 0) drawJoystick(c, dp);

      if (health <= 0) drawGameOverOverlay(c, w, h, dp);
      else if (settingsOpen) drawSettingsModal(c, w, h, dp);
      else if (mapOpen) drawFullMapModal(c, w, h, dp);
      else if (dialogueOpen) drawDialogueModal(c, w, h, dp);
      else if (tradeOpen) drawTradeModal(c, w, h, dp);
      else if (craftOpen) drawCraftModal(c, w, h, dp);
      else if (chestOpen) drawChestModal(c, w, h, dp);
      else if (bagOpen) drawBackpackModal(c, w, h, dp);
    }
    postInvalidateOnAnimation();
  }

  private void drawCompassArrow(Canvas c, int w, int h, float dp, float targetX, float targetY, String label, int col, float radiusFrac) {
    float dx = targetX - px, dy = targetY - py;
    float dist = (float) Math.hypot(dx, dy);
    if (dist < 45f) return;

    float rad = Math.min(w, h) * radiusFrac;
    float cx = w / 2f, cy = h / 2f;
    float ang = (float) Math.atan2(dy, dx);
    float ix = cx + (float) Math.cos(ang) * rad;
    float iy = cy + (float) Math.sin(ang) * rad;

    c.save();
    c.translate(ix, iy);
    c.rotate((float) Math.toDegrees(ang));

    Path arrow = new Path();
    arrow.moveTo(9f * dp, 0f);
    arrow.lineTo(-5f * dp, -5f * dp);
    arrow.lineTo(-2f * dp, 0f);
    arrow.lineTo(-5f * dp, 5f * dp);
    arrow.close();

    uiPaint.setColor(0xdd121a24);
    c.drawPath(arrow, uiPaint);
    uiPaint.setColor(col);
    uiPaint.setStyle(Paint.Style.STROKE);
    uiPaint.setStrokeWidth(1.2f * dp);
    c.drawPath(arrow, uiPaint);
    uiPaint.setStyle(Paint.Style.FILL);
    c.restore();

    uiPaint.setTextAlign(Paint.Align.CENTER);
    uiPaint.setTextSize(7.5f * dp);
    String dStr = (label != null && !label.isEmpty()) ? (label + " " + (int) dist + "m") : ((int) dist + "m");
    drawShadowTextCol(c, dStr, ix, iy + (float) Math.sin(ang) * 10f * dp + 3f * dp, dp, col);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private void drawBaseCompassIndicator(Canvas c, int w, int h, float dp) {
    if (hasBedSpawn) {
      drawCompassArrow(c, w, h, dp, bedSpawnX, bedSpawnY, "BED", 0xff5eff82, 0.40f);
    } else if (hasBasePlaced) {
      drawCompassArrow(c, w, h, dp, baseCoreX, baseCoreY, "BASE", 0xff5eff82, 0.40f);
    }
    if (radioPingTimer > 0f && !radioPingLabel.isEmpty()) {
      drawCompassArrow(c, w, h, dp, radioPingX, radioPingY, radioPingLabel, 0xffffe24d, 0.37f);
    }
    for (int i = 0; i < waypoints.size(); i++) {
      Waypoint wp = waypoints.get(i);
      drawCompassArrow(c, w, h, dp, wp.x, wp.y, wp.name, wp.color, 0.34f);
    }
  }

  private void drawWeatherParticles(Canvas c, int w, int h, float dp) {
    boolean inSnow = (getBiome(px, py) == BIOME_SNOW);
    if (rainIntensity > 0.01f) {
      uiPaint.setColor(((int) (rainIntensity * 34f) << 24) | 0x0b1628);
      c.drawRect(0, 0, w, h, uiPaint);

      int count = Math.min(rainX.length, (int) (rainX.length * rainIntensity));
      uiPaint.setStrokeWidth(1.2f * dp);
      uiPaint.setColor(((int) (rainIntensity * 145f) << 24) | 0x9ec8f5);
      for (int i = 0; i < count; i++) {
        float rx = rainX[i] * w;
        float ry = rainY[i] * h;
        float len = rainLen[i] * dp;
        c.drawLine(rx, ry, rx - len * 0.25f, ry + len, uiPaint);
      }
      uiPaint.setStrokeWidth(1f);
    }

    if (inSnow) {
      uiPaint.setColor(0xddf0f6fc);
      for (int i = 0; i < snowX.length; i++) {
        float sx = snowX[i] * w;
        float sy = snowY[i] * h;
        c.drawCircle(sx, sy, 2f * dp, uiPaint);
      }
    }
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
        if (biome == BIOME_SNOW) { b = snowLakeTiles[edgeMask][var]; cornerSet = snowLakeCorners; }
        else { b = lakeTiles[edgeMask][var]; cornerSet = lakeCorners; }
      } else if (biome == BIOME_CITY || isCityTile(tx, ty)) {
        int lx = (tx + 8) & 15, ly = (ty + 8) & 15;
        if (isCityRoad(lx, ly)) b = ((lx == 6 && ly % 2 == 0) || (ly == 7 && tx % 2 == 0)) ? roadTiles[1] : roadTiles[0];
        else if (isCitySidewalk(lx, ly)) b = sidewalkBmp;
        else b = grassTiles[cellHash(tx, ty) % 5];
      } else if (biome == BIOME_SNOW && !isHighwayAt(wx, wy)) {
        int m = cellHash(tx, ty) % 24;
        b = snowTiles[(m < 12) ? 0 : (m < 18 ? 1 : 2)];
      } else if (biome == BIOME_DESERT && !isHighwayAt(wx, wy)) {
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

  private void drawFarmPlots(Canvas c, float viewW, float viewH) {
    for (FarmCrop fc : farmCrops.values()) {
      float sx = fc.gx * GRID_SIZE - cameraX, sy = fc.gy * GRID_SIZE - cameraY;
      if (sx < -20 || sx > viewW + 20 || sy < -20 || sy > viewH + 20) continue;
      Bitmap soil = fc.watered ? farmlandWetBmp : farmlandDryBmp;
      srcRect.set(0, 0, soil.getWidth(), soil.getHeight());
      dstRect.set(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE);
      c.drawBitmap(soil, srcRect, dstRect, spritePaint);
      if (fc.cropType >= 0 && fc.cropType < 3) {
        int st = Math.max(0, Math.min(3, fc.stage));
        Bitmap cb = cropBmps[fc.cropType][st];
        srcRect.set(0, 0, cb.getWidth(), cb.getHeight());
        dstRect.set(sx, sy - 2f, sx + GRID_SIZE, sy + GRID_SIZE - 2f);
        c.drawBitmap(cb, srcRect, dstRect, spritePaint);
      }
    }
  }

  private void drawFarmingPreview(Canvas c) {
    int[] t = getPreviewGridTarget();
    float sx = t[0] * GRID_SIZE - cameraX, sy = t[1] * GRID_SIZE - cameraY;
    FarmCrop fc = farmCrops.get(gridKey(t[0], t[1]));
    boolean canTill = (currentWeapon == WEP_HOE && fc == null && isTillableTile(t[0], t[1]));
    boolean canPlant = (fc != null && fc.cropType == -1);
    boolean canHarvest = (fc != null && fc.cropType >= 0 && fc.stage >= 3);
    int col = canHarvest ? 0x66ffd859 : ((canTill || canPlant) ? 0x557ae070 : 0x33ffffff);
    uiPaint.setColor(col);
    c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);
    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1f);
    uiPaint.setColor(canHarvest ? 0xffffd859 : ((canTill || canPlant) ? 0xff9ef58e : 0x77ffffff));
    c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);
    uiPaint.setStyle(Paint.Style.FILL);
  }

  private void drawFishingLineAndBobber(Canvas c) {
    if (!isFishing) return;
    float pHx = px - cameraX + (facingRight ? 6f : -6f);
    float pHy = py - cameraY - 8f;
    float bob = (float) Math.sin(survivalSeconds * (fishBite ? 18f : 4f)) * (fishBite ? 1.8f : 0.7f);
    float bx = bobberX - cameraX, by = bobberY - cameraY + bob;

    uiPaint.setColor(0xbbd5dde8);
    uiPaint.setStrokeWidth(0.7f);
    c.drawLine(pHx, pHy, bx, by, uiPaint);
    uiPaint.setStrokeWidth(1f);

    if (fishBite) {
      uiPaint.setStyle(Paint.Style.STROKE);
      uiPaint.setStrokeWidth(0.9f);
      uiPaint.setColor(0xdde6f6ff);
      float r = 4f + ((survivalSeconds * 12f) % 5f);
      c.drawCircle(bx, by + 1f, r, uiPaint);
      uiPaint.setStyle(Paint.Style.FILL);
    }

    srcRect.set(0, 0, bobberBmp.getWidth(), bobberBmp.getHeight());
    dstRect.set(bx - 3f, by - 3f, bx + 3f, by + 3f);
    c.drawBitmap(bobberBmp, srcRect, dstRect, spritePaint);

    if (fishBite) {
      uiPaint.setTextAlign(Paint.Align.CENTER);
      uiPaint.setTextSize(8.5f);
      uiPaint.setColor(0xffffe24d);
      c.drawText("!", bx, by - 6f, uiPaint);
      uiPaint.setTextAlign(Paint.Align.LEFT);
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
      if (getBiome(wx, wy) != BIOME_FOREST || isLakeAt(wx, wy) || isInsideAnySafeZone(wx, wy, 8f)) continue;
      int gx = (int) Math.floor(wx / GRID_SIZE), gy = (int) Math.floor(wy / GRID_SIZE);
      if (isCityTile(gx, gy) || isForestPath(wx, wy) || overlapsBuilding(wx, wy, 10f)) continue;
      if (farmCrops.containsKey(gridKey(gx, gy))) continue;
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
      if (overlapsBuilding(wX, wY, 22f) || isInsideAnySafeZone(wX, wY, 14f)) continue;
      if (!hasTreeAtCell(tx, ty, hash)) {
        if ((hash % 9) == 4 && getBiome(wX, wY) == BIOME_FOREST && !isLakeAt(wX, wY) && !isForestPath(wX, wY) && Math.hypot(wX, wY) > 26f) {
          int gx = (int) Math.floor(wX / GRID_SIZE), gy = (int) Math.floor(wY / GRID_SIZE);
          if (!farmCrops.containsKey(gridKey(gx, gy))) {
            Bitmap fb = fernBmps[(hash >> 8) % fernBmps.length];
            addSpriteItem(fb, wY, wX - cameraX, wY - cameraY, 5f, 2f, false, false);
          }
        }
        continue;
      }
      if (choppedTrees.contains(gridKey(tx, ty))) continue;
      int biome = getBiome(wX, wY);
      Bitmap bmp;
      if (biome == BIOME_SNOW) bmp = snowPineBmp;
      else if (biome == BIOME_DESERT) bmp = cactusBmp;
      else {
        float grove = fbmNoise(wX * 0.004f - 3.2f, wY * 0.004f + 8.5f);
        int roll = (hash >> 9) % 12;
        if (grove > 0.62f && roll < 5) bmp = forestTrees[3];
        else if (grove < 0.36f && roll < 4) bmp = forestTrees[2];
        else if (roll < 4) bmp = forestTrees[0];
        else if (roll == 4) bmp = forestTrees[1];
        else if (roll < 8) bmp = forestTrees[2];
        else if (roll == 8) bmp = forestTrees[3];
        else if (roll < 11) bmp = forestTrees[4];
        else bmp = forestTrees[5];
      }
      DrawItem it = addSpriteItem(bmp, wY, wX - cameraX, wY - cameraY, 13f, 5f, false, false);
      if (biome != BIOME_DESERT) {
        it.shadowX += 2f;
        it.shadowY += 1f;
        if (gameState == STATE_PLAYING && py < wY && Math.abs(px - wX) < bmp.getWidth() * 0.42f && (wY - py) < bmp.getHeight() * 0.88f) {
          it.alpha = 140;
        }
      }
    }

    for (PlantedTree pt : plantedTrees) {
      float sx = pt.x - cameraX, sy = pt.y - cameraY;
      if (sx < -48 || sx > viewW + 48 || sy < -48 || sy > viewH + 64) continue;
      Bitmap bmp;
      if (!pt.grown) {
        bmp = forestTrees[4];
        float scale = 0.65f + 0.35f * Math.min(1f, pt.growthTimer / 75f);
        DrawItem it = addSpriteItem(bmp, pt.y, sx, sy, 7f * scale, 3f * scale, false, false);
        it.drawW = bmp.getWidth() * scale;
        it.drawH = bmp.getHeight() * scale;
        it.drawX = sx - it.drawW / 2f;
        it.drawY = sy - it.drawH + 2f;
      } else {
        bmp = (getBiome(pt.x, pt.y) == BIOME_SNOW) ? snowPineBmp : forestTrees[pt.variant % 4];
        DrawItem it = addSpriteItem(bmp, pt.y, sx, sy, 13f, 5f, false, false);
        if (gameState == STATE_PLAYING && py < pt.y && Math.abs(px - pt.x) < bmp.getWidth() * 0.42f && (pt.y - py) < bmp.getHeight() * 0.88f) {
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
      if (overlapsBuilding(wx, wy, 16f) || isInsideAnySafeZone(wx, wy, 16f)) continue;
      float sx = gx * GRID_SIZE - cameraX, sy = gy * GRID_SIZE - cameraY, wY = (gy + 1f) * GRID_SIZE;
      if (isStreetlampTile(gx, gy)) addSpriteItem(streetlampBmp, wY - 2f, sx + 8f, sy + 13f, 3f, 1.5f, false, false);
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

    for (TrashCan tc : trashCans) {
      float sx = tc.x - cameraX, sy = tc.y - cameraY;
      if (sx >= -24 && sx <= viewW + 24 && sy >= -24 && sy <= viewH + 24) {
        DrawItem it = addSpriteItem(trashCanBmp, tc.y, sx, sy, 4.5f, 1.8f, false, false);
        if (tc.searched) it.alpha = 165;
      }
    }

    for (Car car : cars) {
      if (car == drivenCar) continue;
      float sx = car.x - cameraX, sy = car.y - cameraY;
      if (sx >= -50 && sx <= viewW + 50 && sy >= -50 && sy <= viewH + 50) {
        addSpriteItem(car.working ? workingCarBmp : wreckedCarBmp, car.y, sx, sy, 14f, 5.5f, false, false);
      }
    }

    int fireFr = ((int) (survivalSeconds * 7f)) % 2;
    for (Structure st : structures.values()) {
      if (st.type == ST_SPIKE) continue;
      float wX = (st.gx + 0.5f) * GRID_SIZE, wY = (st.gy + 1f) * GRID_SIZE, sx = st.gx * GRID_SIZE - cameraX;
      if (sx < -24 || sx > viewW + 24 || wY - cameraY < -24 || wY - cameraY > viewH + 40) continue;
      Bitmap b;
      if (st.type == ST_WOOD) b = woodWallBmp;
      else if (st.type == ST_STONE) b = stoneWallBmp;
      else if (st.type == ST_TOWER) b = towerBmp;
      else if (st.type == ST_COLLECTOR) b = collectorBmps[st.waterLevel >= 66f ? 2 : (st.waterLevel >= 25f ? 1 : 0)];
      else if (st.type == ST_CHEST) b = chestBmp;
      else if (st.type == ST_BED) b = bedBmp;
      else if (st.type == ST_FLOODLIGHT) b = floodlightBmp;
      else if (st.type == ST_GATE) b = isGateOpen(st) ? gateOpenBmp : gateClosedBmp;
      else b = campfireBmps[fireFr];

      DrawItem it = new DrawItem();
      it.bmp = b; it.sortY = (st.type == ST_BED) ? (wY - 10f) : wY; it.drawW = b.getWidth(); it.drawH = b.getHeight();
      it.drawX = sx; it.drawY = wY - b.getHeight() - cameraY;
      it.drawShadow = (st.type == ST_FIRE || st.type == ST_TOWER || st.type == ST_COLLECTOR || st.type == ST_CHEST || st.type == ST_BED || st.type == ST_FLOODLIGHT);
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

    for (ItemDrop fd : itemDrops) {
      float sx = fd.x - cameraX, sy = fd.y - cameraY;
      if (sx >= -24 && sx <= viewW + 24 && sy >= -24 && sy <= viewH + 24)
        addSpriteItem(itemIcons[fd.type], fd.y, sx, sy, 3.8f, 1.6f, false, false);
    }

    for (Animal a : animals) {
      if (!a.alive) continue;
      float sx = a.x - cameraX, sy = a.y - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      int fr = a.movingNow ? (((int) (survivalSeconds * (a.fleeing ? 10f : 5.5f) + a.animOffset)) % 2) : 0;
      float hopY = (a.type == AN_RABBIT && a.movingNow) ? (float) Math.abs(Math.sin(a.hopPhase)) * 3.5f : 0f;
      Bitmap bmp = a.facingRight ? animalRight[a.type][fr] : animalLeft[a.type][fr];
      float sc = a.isBaby ? 0.65f : 1.0f;
      DrawItem it = addSpriteItem(bmp, a.y, sx, sy - hopY, (a.type == AN_DEER || a.type == AN_COW ? 5.5f : 3.5f) * sc, 1.8f * sc, a.hitFlash > 0f, false);
      if (a.isBaby) {
        it.drawW = bmp.getWidth() * sc;
        it.drawH = bmp.getHeight() * sc;
        it.drawX = sx - it.drawW / 2f;
        it.drawY = (sy - hopY) - it.drawH + 2f;
      }
      it.shadowY = sy + 1f;
    }

    for (GameSettlements.Npc npc : settlementManager.npcs) {
      if (npc.recruited && drivenCar != null && !npc.waiting) continue;
      float sx = npc.x - cameraX, sy = npc.y - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      int fr = npc.moving ? (((int) (survivalSeconds * 8f)) % 2) : 0;
      int style = Math.max(0, Math.min(npcRight.length - 1, npc.spriteStyle));
      Bitmap bmp = npc.facingRight ? npcRight[style][fr] : npcLeft[style][fr];
      DrawItem it = addSpriteItem(bmp, npc.y, sx, sy, 5f, 2f, npc.hitFlash > 0f, false);
      if (npc.downed) it.alpha = 150;
    }

    for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
      if (!fn.alive) continue;
      float sx = fn.x - cameraX, sy = fn.y - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      int fr = (fn.type == GameFactions.TYPE_RAIDER) ? (((int) (survivalSeconds * 8f)) % 2) : 0;
      int style = (fn.type == GameFactions.TYPE_RAIDER) ? 1 : 9;
      Bitmap bmp = fn.facingRight ? npcRight[style][fr] : npcLeft[style][fr];
      addSpriteItem(bmp, fn.y, sx, sy, 5f, 2f, fn.hitFlash > 0f, false);
    }

    for (Zombie z : zombies) {
      if (!z.alive) continue;
      float sx = z.x - cameraX, sy = z.y - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      float spdM = (z.isSprinting ? 2.4f : (z.variant == 1 ? 1.8f : 1.3f));
      int fr = ((int) (survivalSeconds * 6f * spdM + z.animOffset)) % 2;
      addSpriteItem(z.facingRight ? zombieRight[z.variant][fr] : zombieLeft[z.variant][fr],
          z.y, sx, sy, z.variant == 2 ? 6f : 5f, 2f, z.hitFlash > 0f, false);
    }

    if (drivenCar != null) {
      addSpriteItem(workingCarBmp, py + 2f, px - cameraX, py - cameraY, 15f, 6f, false, false);
    } else {
      int pFr = moving ? (((int) walkCycle) % 2) : 0;
      addSpriteItem(facingRight ? playerRight[pFr] : playerLeft[pFr],
          py, px - cameraX, py - cameraY, 5f, 2f, false, playerHurtFlash > 0f).isPlayer = true;
    }
    drawSortedEntities(c);

    if (health > 0 && playerName != null && !playerName.isEmpty()) {
      float nx = px - cameraX, ny = py - cameraY - (drivenCar != null ? 15f : 19f);
      uiPaint.setTextAlign(Paint.Align.CENTER);
      uiPaint.setTextSize(5.5f);
      float nw = uiPaint.measureText(playerName);
      tmpR1.set(nx - nw / 2f - 2.5f, ny - 5.5f, nx + nw / 2f + 2.5f, ny + 1.5f);
      uiPaint.setColor(0xaa10151c);
      c.drawRoundRect(tmpR1, 2f, 2f, uiPaint);
      uiPaint.setColor(0xffffffff);
      c.drawText(playerName, nx, ny, uiPaint);
      uiPaint.setTextAlign(Paint.Align.LEFT);
    }

    for (Animal a : animals) {
      if (!a.alive || a.loveTimer <= 0f) continue;
      float sx = a.x - cameraX, sy = a.y - cameraY - 16f - (float) Math.sin(survivalSeconds * 5f + a.animOffset) * 2f;
      if (sx >= -20 && sx <= viewW + 20 && sy >= -20 && sy <= viewH + 20) {
        uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(6.5f); uiPaint.setColor(0xffff5577);
        c.drawText("♥", sx, sy, uiPaint);
        uiPaint.setTextAlign(Paint.Align.LEFT);
      }
    }

    for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
      if (!fn.alive) continue;
      float sx = fn.x - cameraX, sy = fn.y - cameraY;
      if (sx < -24 || sx > viewW + 24 || sy < -24 || sy > viewH + 24) continue;
      if (fn.type == GameFactions.TYPE_RAIDER) {
        if (fn.hp < fn.maxHp) {
          float bw = 12f, ratio = Math.max(0f, Math.min(1f, fn.hp / (float) fn.maxHp));
          uiPaint.setColor(0xcc1a1012);
          c.drawRect(sx - bw / 2f, sy - 18f, sx + bw / 2f, sy - 16f, uiPaint);
          uiPaint.setColor(0xffff4d4d);
          c.drawRect(sx - bw / 2f, sy - 18f, sx - bw / 2f + bw * ratio, sy - 16f, uiPaint);
        }
      } else if (!fn.helped) {
        uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(6.5f);
        uiPaint.setColor(0xffffe24d);
        c.drawText("!", sx, sy - 16f - (float) Math.abs(Math.sin(survivalSeconds * 4f)) * 1.5f, uiPaint);
        uiPaint.setTextAlign(Paint.Align.LEFT);
      }
    }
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
      if (it.isPlayer && drivenCar == null) {
        drawEquippedWeapon(c, px - cameraX, py - cameraY - 6f);
      }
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

  private void drawBullets(Canvas c) {
    uiPaint.setColor(0xffffe875);
    for (Bullet b : bullets) {
      float sx = b.x - cameraX, sy = b.y - cameraY;
      c.drawCircle(sx, sy, 1.4f, uiPaint);
    }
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
    if (demolishMode) {
      boolean hasSt = structures.containsKey(gridKey(t[0], t[1]));
      uiPaint.setColor(hasSt ? 0x66ffaa33 : 0x33ff4444); c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);
      uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.2f);
      uiPaint.setColor(hasSt ? 0xffffcc44 : 0xffff6666); c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);
      uiPaint.setStyle(Paint.Style.FILL);
      return;
    }
    boolean ok = isPlacementValid(t[0], t[1]) && getAvailWood() >= COST_W[selectedStructure] && getAvailStone() >= COST_S[selectedStructure];
    uiPaint.setColor(ok ? 0x5544ff55 : 0x55ff4444); c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);
    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.2f);
    uiPaint.setColor(ok ? 0xff77ff77 : 0xffff6666); c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);
    uiPaint.setStyle(Paint.Style.FILL);
  }
  private void updateGame(float dt) {
    if (playerHurtFlash > 0f) playerHurtFlash = Math.max(0f, playerHurtFlash - dt);
    if (drinkCooldown > 0f) drinkCooldown = Math.max(0f, drinkCooldown - dt);
    if (campfireHealTimer > 0f) campfireHealTimer = Math.max(0f, campfireHealTimer - dt);
    if (shakeTimer > 0f) shakeTimer = Math.max(0f, shakeTimer - dt);
    if (gunShootCooldown > 0f) gunShootCooldown = Math.max(0f, gunShootCooldown - dt);
    if (lowFuelMsgCooldown > 0f) lowFuelMsgCooldown = Math.max(0f, lowFuelMsgCooldown - dt);
    if (docHarrowHealCd > 0f) docHarrowHealCd = Math.max(0f, docHarrowHealCd - dt);
    if (radioPingTimer > 0f) radioPingTimer = Math.max(0f, radioPingTimer - dt);
    if ((hintDismissed || (hasMoved && hasAttacked)) && hintFadeTimer > 0f) hintFadeTimer = Math.max(0f, hintFadeTimer - dt * 0.7f);

    if ((autoSaveTimer += dt) >= 20.0f) {
      autoSaveTimer = 0f;
      saveGameState();
    }

    for (int i = floatingTexts.size() - 1; i >= 0; i--) {
      FloatingText ft = floatingTexts.get(i); ft.y -= 14f * dt; ft.timer -= dt;
      if (ft.timer <= 0f) floatingTexts.remove(i);
    }

    if (health <= 0) {
      if (drivenCar != null) drivenCar = null;
      isFishing = false;
      return;
    }

    survivalSeconds += dt;
    float oldDayTime = dayTime;
    dayTime = (dayTime + dt / 260f) % 1.0f;
    if (dayTime < oldDayTime) dayCount++;

    checkProceduralSpawns();
    checkBuildingScavenge();

    for (GameBuildings.Building b : buildingManager.buildings) {
      if (b.type == GameBuildings.TYPE_GAS_STATION && !b.discovered
          && Math.hypot(px - b.getPumpX(), py - b.getPumpY()) < 160f) {
        b.discovered = true;
        floatingTexts.add(new FloatingText(b.getPumpX(), b.getPumpY() - 18f, "Found Abandoned Gas Station!", 0xffffd859));
      }
    }

    for (PlantedTree pt : plantedTrees) {
      if (!pt.grown) {
        pt.growthTimer += dt * (raining ? 1.5f : 1.0f);
        if (pt.growthTimer >= 75f) {
          pt.grown = true;
          floatingTexts.add(new FloatingText(pt.x, pt.y - 16f, "Sapling Grew!", 0xff8ce06c));
        }
      }
    }
    if (!choppedTreeTimers.isEmpty()) {
      Iterator<Map.Entry<Long, Float>> it = choppedTreeTimers.entrySet().iterator();
      while (it.hasNext()) {
        Map.Entry<Long, Float> ent = it.next();
        float rem = ent.getValue() - dt * (raining ? 1.4f : 1.0f);
        if (rem <= 0f) {
          long key = ent.getKey();
          int tx = (int) (key >> 32), ty = (int) (key & 0xffffffffL);
          int hash = cellHash(tx, ty);
          float trX = treeWorldX(tx, hash), trY = treeWorldY(ty, hash);
          if (Math.hypot(px - trX, py - trY) > 18f && !structures.containsKey(gridKey((int) Math.floor(trX / GRID_SIZE), (int) Math.floor(trY / GRID_SIZE)))) {
            choppedTrees.remove(key);
            it.remove();
          } else {
            ent.setValue(15f);
          }
        } else {
          ent.setValue(rem);
        }
      }
    }

    for (FarmCrop fc : farmCrops.values()) {
      fc.watered = isNearWaterForCrop(fc.gx, fc.gy);
      if (fc.cropType >= 0 && fc.stage < 3) {
        fc.growthTimer += dt * (fc.watered ? 2.2f : 1.0f);
        int newStage = Math.min(3, (int) (fc.growthTimer / 20f));
        if (newStage > fc.stage) fc.stage = newStage;
      }
    }

    if (isFishing) {
      if (currentWeapon != WEP_ROD || drivenCar != null || Math.hypot(px - bobberX, py - bobberY) > 52f) {
        isFishing = false; fishBite = false;
      } else if (!fishBite) {
        fishWaitTimer -= dt;
        if (fishWaitTimer <= 0f) {
          fishBite = true;
          fishBiteWindow = 2.8f;
          sfxFlags |= 8;
          floatingTexts.add(new FloatingText(bobberX, bobberY - 10f, "! BITE !", 0xffffe24d));
        }
      } else {
        fishBiteWindow -= dt;
        if (fishBiteWindow <= 0f) {
          isFishing = false; fishBite = false;
          floatingTexts.add(new FloatingText(bobberX, bobberY - 10f, "Fish Got Away!", 0xffff7a7a));
        }
      }
    }

    weatherTimer -= dt;
    if (weatherTimer <= 0f) {
      raining = !raining;
      weatherTimer = raining ? (32f + random.nextFloat() * 20f) : (180f + random.nextFloat() * 120f);
      if (raining) floatingTexts.add(new FloatingText(px, py - 18f, "Rainstorm Starting!", 0xff7cc4ff));
    }
    if (raining) rainIntensity = Math.min(1f, rainIntensity + dt * 0.35f);
    else rainIntensity = Math.max(0f, rainIntensity - dt * 0.35f);

    if (rainIntensity > 0.01f) {
      int count = Math.min(rainX.length, (int) (rainX.length * rainIntensity));
      for (int i = 0; i < count; i++) {
        rainX[i] -= 0.22f * dt;
        rainY[i] += 1.45f * dt;
        if (rainY[i] > 1f) { rainY[i] -= 1f; rainX[i] = random.nextFloat(); }
        if (rainX[i] < 0f) rainX[i] += 1f;
      }
    }

    for (int i = 0; i < snowX.length; i++) {
      snowY[i] += snowSpeed[i] * dt / VIRTUAL_HEIGHT;
      if (snowY[i] > 1f) { snowY[i] -= 1f; snowX[i] = random.nextFloat(); }
    }

    if (hasFlashlight && flashlightOn) {
      battery = Math.max(0f, battery - 0.75f * dt);
      if (battery <= 0f) {
        flashlightOn = false;
        floatingTexts.add(new FloatingText(px, py - 16f, "Flashlight Dead!", 0xffff7a7a));
      }
    }

    float totW = getTotalWeight();
    boolean over = totW > getEffectiveMaxWeight() + 0.001f;
    float kbX = (kbRight ? 1f : 0f) - (kbLeft ? 1f : 0f);
    float kbY = (kbDown ? 1f : 0f) - (kbUp ? 1f : 0f);
    boolean kbMoving = (kbX != 0f || kbY != 0f);
    float moveX = 0f, moveY = 0f;
    if (kbMoving) {
      float kLen = (float) Math.hypot(kbX, kbY);
      moveX = kbX / kLen; moveY = kbY / kLen;
    } else if (touchMoving) {
      moveX = joyX; moveY = joyY;
    }

    moving = kbMoving || touchMoving;

    GameSettlements.Npc activeComp = settlementManager.getActiveCompanion();

    if (drivenCar != null) {
      float carSpeed = 128f;
      if (moving && drivenCar.fuel > 0f && drivenCar.working) {
        float fuelRate = 0.21f;
        if (activeComp != null && activeComp.companionId == GameSettlements.COMP_MAYA) fuelRate *= 0.75f;
        drivenCar.fuel = Math.max(0f, drivenCar.fuel - fuelRate * dt);
        if (hasFlashlight && battery < 100f) battery = Math.min(100f, battery + 1.8f * dt);

        px += moveX * carSpeed * dt; resolvePlayerCollisions();
        py += moveY * carSpeed * dt; resolvePlayerCollisions();
        drivenCar.x = px; drivenCar.y = py;
        hasMoved = true;
        aimX = moveX; aimY = moveY;
        facingRight = moveX >= 0f;

        if (activeComp != null && !activeComp.waiting) {
          activeComp.x = px; activeComp.y = py;
          activeComp.moving = true;
        }

        int ramDmg = (activeComp != null && activeComp.companionId == GameSettlements.COMP_MAYA) ? 6 : 4;
        float hpLoss = (activeComp != null && activeComp.companionId == GameSettlements.COMP_MAYA) ? 1.2f : 3.0f;
        for (Zombie z : zombies) {
          if (z.alive && Math.hypot(z.x - px, z.y - py) < 18f) {
            damageZombie(z, ramDmg, moveX * 220f, moveY * 220f);
            drivenCar.hp = Math.max(0f, drivenCar.hp - hpLoss);
            sfxFlags |= 2;
          }
        }
        for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
          if (fn.alive && fn.type == GameFactions.TYPE_RAIDER && Math.hypot(fn.x - px, fn.y - py) < 18f) {
            damageRaider(fn, ramDmg * 3, moveX * 200f, moveY * 200f);
            drivenCar.hp = Math.max(0f, drivenCar.hp - hpLoss * 1.4f);
            sfxFlags |= 2;
          }
        }
        if (drivenCar.hp <= 0f) {
          drivenCar.hp = 0f;
          drivenCar.working = false;
          drivenCar = null;
          shakeTimer = 0.2f; shakeIntensity = 2.6f;
          floatingTexts.add(new FloatingText(px, py - 18f, "Car Broken Down! Needs Repair", 0xffff4f4f));
        }
      } else {
        if (moving && drivenCar.fuel <= 0f && lowFuelMsgCooldown <= 0f) {
          lowFuelMsgCooldown = 2.0f;
          floatingTexts.add(new FloatingText(px, py - 18f,
              hasFullGasCanAccessible(drivenCar) ? "Out of Gas! Tap GAS+ [R]" : "Out of Gas! Need Gas Can", 0xffff7a7a));
        }
        drivenCar.x = px; drivenCar.y = py;
        if (activeComp != null && !activeComp.waiting) {
          activeComp.x = px; activeComp.y = py;
          activeComp.moving = false;
        }
      }
    } else {
      boolean sprinting = moving && !over && !fractured && stamina > 6f
          && (kbShift || (touchMoving && Math.hypot(joyX, joyY) > 0.90f));

      if (moving) {
        float speed = 58f;
        if (over) {
          float ratio = totW / getEffectiveMaxWeight();
          speed *= (ratio > 1.4f ? 0.45f : 0.62f);
          stamina = Math.max(0f, stamina - (8.5f * ratio) * dt);
        } else if (sprinting) {
          speed = 82f;
          stamina = Math.max(0f, stamina - 15f * dt);
        } else {
          float regen = (wetness >= 30f || coldLevel >= 35f || infected) ? 3.5f : 7f;
          stamina = Math.min(100f, stamina + regen * dt);
        }
        if (fractured) speed *= 0.65f;
        if (stamina < 25f) speed *= 0.80f;

        float ox = px, oy = py;
        px += moveX * speed * dt; resolvePlayerCollisions();
        py += moveY * speed * dt; resolvePlayerCollisions();
        if (Math.hypot(px - ox, py - oy) > 0.05f) hasMoved = true;
        walkCycle += dt * (sprinting ? 12.5f : (over ? 6f : 9f));
      } else {
        walkCycle = 0f;
        float regen = (wetness >= 30f || coldLevel >= 35f || infected || over) ? 9f : 18f;
        stamina = Math.min(100f, stamina + regen * dt);
      }
    }

    if (mouseAiming && getHeight() > 0) {
      float wS = getHeight() / VIRTUAL_HEIGHT;
      updateAimTowardWorld(cameraX + mouseScreenX / wS, cameraY + mouseScreenY / wS);
    } else if (moving) {
      if (Math.abs(moveX) > 0.08f) facingRight = moveX >= 0;
      float len = (float) Math.hypot(moveX, moveY);
      if (len > 0.15f) { aimX = moveX / len; aimY = moveY / len; }
    }

    if (swingTimer > 0f) swingTimer = Math.max(0f, swingTimer - dt);

    for (int i = bullets.size() - 1; i >= 0; i--) {
      Bullet b = bullets.get(i);
      b.x += b.vx * dt; b.y += b.vy * dt; b.life -= dt;
      if (b.life <= 0f) { bullets.remove(i); continue; }
      boolean hit = false;
      for (Zombie z : zombies) {
        if (z.alive && Math.hypot(z.x - b.x, (z.y - 6f) - b.y) < 11f) {
          damageZombie(z, 3, b.vx * 0.18f, b.vy * 0.18f);
          bullets.remove(i); hit = true; break;
        }
      }
      if (!hit) {
        for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
          if (fn.alive && fn.type == GameFactions.TYPE_RAIDER && Math.hypot(fn.x - b.x, (fn.y - 6f) - b.y) < 11f) {
            damageRaider(fn, 15, b.vx * 0.18f, b.vy * 0.18f);
            bullets.remove(i); hit = true; break;
          }
        }
      }
      if (!hit) {
        for (Animal a : animals) {
          if (a.alive && Math.hypot(a.x - b.x, (a.y - 4f) - b.y) < 10f) {
            damageAnimal(a, 3, b.vx * 0.12f, b.vy * 0.12f);
            bullets.remove(i); break;
          }
        }
      }
    }

    boolean indoors = isPlayerIndoors();
    boolean nearFire = isNearCampfire(px, py, 36f);
    if ((rainIntensity > 0.25f || getBiome(px, py) == BIOME_SNOW) && !indoors && !nearFire && drivenCar == null) {
      wetness = Math.min(100f, wetness + 6.5f * (rainIntensity > 0.25f ? rainIntensity : 0.8f) * dt);
    } else {
      wetness = Math.max(0f, wetness - (nearFire ? 18f : (indoors || drivenCar != null ? 8f : 3.5f)) * dt);
    }
    int pBiome = getBiome(px, py);
    boolean isNight = (dayTime >= 0.65f || dayTime < 0.08f);
    float targetCold = (wetness * 0.65f) + (pBiome == BIOME_SNOW ? 45f : 0f) + (isNight ? 20f : 0f);
    if (nearFire || drivenCar != null) targetCold = 0f;
    else if (indoors) targetCold *= 0.25f;

    if (coldLevel < targetCold) coldLevel = Math.min(targetCold, coldLevel + 6.5f * dt);
    else coldLevel = Math.max(targetCold, coldLevel - (nearFire ? 22f : 9f) * dt);

    if (coldLevel >= 78f) {
      if ((coldTickTimer += dt) >= 4.0f) {
        coldTickTimer = 0f;
        health = Math.max(0, health - 1);
        floatingTexts.add(new FloatingText(px, py - 15f, "-1 Cold", 0xff6bc7ff));
      }
    } else coldTickTimer = 0f;

    if (disinfectedTimer > 0f) disinfectedTimer = Math.max(0f, disinfectedTimer - dt);
    if (antibioticImmunityTimer > 0f) antibioticImmunityTimer = Math.max(0f, antibioticImmunityTimer - dt);

    if (activeComp != null && activeComp.companionId == GameSettlements.COMP_HARROW && !activeComp.downed && docHarrowHealCd <= 0f) {
      if (bleeding) {
        bleeding = false;
        docHarrowHealCd = 12f;
        healingRegenTimer = Math.max(healingRegenTimer, 8f);
        floatingTexts.add(new FloatingText(px, py - 18f, "Doc: Bandaged Bleed!", 0xff7ae070));
      } else if (infected && infectionProgress > 25f) {
        infectionProgress = Math.max(10f, infectionProgress - 20f);
        docHarrowHealCd = 18f;
        floatingTexts.add(new FloatingText(px, py - 18f, "Doc: Slowed Infection", 0xff8ce0ff));
      } else if (health < 45) {
        health = Math.min(100, health + 15);
        docHarrowHealCd = 20f;
        floatingTexts.add(new FloatingText(px, py - 18f, "Doc: Field Triage +15 HP", 0xff7ae070));
      }
    }

    if (bleeding) {
      if ((bleedTickTimer += dt) >= (moving ? 1.8f : 2.5f)) {
        bleedTickTimer = 0f;
        health = Math.max(0, health - 1);
        floatingTexts.add(new FloatingText(px, py - 15f, "-1 Bleed", 0xffff4f4f));
      }
      if (!infected && disinfectedTimer <= 0f && antibioticImmunityTimer <= 0f) {
        infectionProgress += 1.5f * dt;
        if (infectionProgress >= 20f) {
          infected = true;
          floatingTexts.add(new FloatingText(px, py - 18f, "Infection Started!", 0xff7ee85a));
        }
      }
    } else bleedTickTimer = 0f;

    if (infected) {
      infectionProgress = Math.min(100f, infectionProgress + 1.1f * dt);
      float interval = (infectionProgress > 60f) ? 2.6f : 3.8f;
      if ((infectTickTimer += dt) >= interval) {
        infectTickTimer = 0f;
        health = Math.max(0, health - 1);
        floatingTexts.add(new FloatingText(px, py - 15f, "-1 Infection", 0xff7ee85a));
      }
    } else infectTickTimer = 0f;

    if (healingRegenTimer > 0f && !bleeding) {
      healingRegenTimer = Math.max(0f, healingRegenTimer - dt);
      if ((healingTickTimer += dt) >= 0.85f) {
        healingTickTimer = 0f;
        if (health < 100) health++;
      }
    }

    for (Structure st : structures.values()) {
      float cx = (st.gx + 0.5f) * GRID_SIZE, cy = (st.gy + 0.5f) * GRID_SIZE;
      if (st.type == ST_FIRE && campfireHealTimer <= 0f && Math.hypot(px - cx, py - cy) < 30f) {
        boolean h = false;
        if (!bleeding && !infected && health < 100) { health = Math.min(100, health + 2); h = true; }
        if (wetness > 5f || coldLevel > 5f) h = true;
        campfireHealTimer = 1.8f;
        if (h) floatingTexts.add(new FloatingText(px, py - 15f, "Campfire Restored", 0xffffc266));
      } else if (st.type == ST_FLOODLIGHT && st.lightOn && st.batteryLevel > 0f) {
        if (dayTime >= 0.48f || dayTime < 0.10f) {
          st.batteryLevel = Math.max(0f, st.batteryLevel - 0.35f * dt);
          if (st.batteryLevel <= 0f) st.lightOn = false;
        }
      } else if (st.type == ST_TOWER) {
        st.fireTimer -= dt;
        if (st.fireTimer <= 0f) {
          float bestX = 0f, bestY = 0f, bestD = 122f;
          boolean foundTarget = false;
          for (Zombie z : zombies) if (z.alive) {
            float d = (float) Math.hypot(z.x - cx, z.y - cy);
            if (d < bestD) { bestD = d; bestX = z.x; bestY = z.y; foundTarget = true; }
          }
          for (GameFactions.FactionNpc fn : factionManager.factionNpcs) if (fn.alive && fn.type == GameFactions.TYPE_RAIDER) {
            float d = (float) Math.hypot(fn.x - cx, fn.y - cy);
            if (d < bestD) { bestD = d; bestX = fn.x; bestY = fn.y; foundTarget = true; }
          }
          if (foundTarget) {
            st.fireTimer = 1.05f; float d = Math.max(1f, bestD);
            bolts.add(new TowerBolt(cx, cy - 10f, ((bestX - cx) / d) * 215f, ((bestY - cy) / d) * 215f));
            sfxFlags |= 1;
          } else st.fireTimer = 0.25f;
        }
      } else if (st.type == ST_COLLECTOR) {
        if (rainIntensity > 0.1f) {
          st.waterLevel = Math.min(100f, st.waterLevel + 12f * rainIntensity * dt);
        }
        if (st.waterLevel >= 33f && drinkCooldown <= 0f && Math.hypot(px - cx, py - cy) < 19f) {
          if (thirst < 96) {
            thirst = Math.min(100, thirst + 25);
            st.waterLevel = Math.max(0f, st.waterLevel - 33f);
            drinkCooldown = 0.85f; sfxFlags |= 8;
            floatingTexts.add(new FloatingText(px, py - 14f, "+25 Thirst", 0xff5ec2ff));
          } else if (st.waterLevel >= 50f && addItem(ITEM_WATER, 1)) {
            st.waterLevel -= 50f;
            drinkCooldown = 0.9f; sfxFlags |= 8;
            floatingTexts.add(new FloatingText(px, py - 14f, "+1 Clean Water", 0xff5ec2ff));
          }
        }
      }
    }

    for (int i = bolts.size() - 1; i >= 0; i--) {
      TowerBolt b = bolts.get(i); b.x += b.vx * dt; b.y += b.vy * dt; b.life -= dt;
      if (b.life <= 0f) { bolts.remove(i); continue; }
      boolean hit = false;
      for (Zombie z : zombies) if (z.alive && Math.hypot(z.x - b.x, (z.y - 6f) - b.y) < 9f) {
        damageZombie(z, 1, b.vx * 0.28f, b.vy * 0.28f); sfxFlags |= 2; bolts.remove(i); hit = true; break;
      }
      if (!hit) {
        for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
          if (fn.alive && fn.type == GameFactions.TYPE_RAIDER && Math.hypot(fn.x - b.x, (fn.y - 6f) - b.y) < 9f) {
            damageRaider(fn, 8, b.vx * 0.22f, b.vy * 0.22f); sfxFlags |= 2; bolts.remove(i); break;
          }
        }
      }
    }

    for (int i = resources.size() - 1; i >= 0; i--) {
      Resource r = resources.get(i);
      if (Math.hypot(r.x - px, r.y - py) > 380f) resources.remove(i);
    }

    if (resources.size() < 28 && (resourceRespawnTimer += dt) >= 3f) {
      resourceRespawnTimer = 0f; double a = random.nextDouble() * Math.PI * 2.0; float d = 120f + random.nextFloat() * 145f;
      float rx = px + (float) Math.cos(a) * d, ry = py + (float) Math.sin(a) * d;
      if (!isSolidImpassable((int) Math.floor(rx / GRID_SIZE), (int) Math.floor(ry / GRID_SIZE))
          && !overlapsBuilding(rx, ry, 18f) && !isInsideAnySafeZone(rx, ry, 12f))
        resources.add(new Resource(rx, ry, random.nextInt(2)));
    }

    if (thirst < 98 && drinkCooldown <= 0f && isNearLake(px, py)) {
      thirst = Math.min(100, thirst + 25);
      drinkCooldown = 0.85f; sfxFlags |= 8;
      floatingTexts.add(new FloatingText(px, py - 14f, "+25 Thirst", 0xff5ec2ff));
    }

    for (Pond p : ponds) {
      if (p.sipsLeft <= 0 && (p.refillTimer -= dt) <= 0f) p.sipsLeft = 3;
      if (raining && p.sipsLeft < 3 && random.nextFloat() < 0.08f * rainIntensity * dt) p.sipsLeft++;
      float d = (float) Math.hypot(p.x - px, p.y - py);
      if (d > 380f) {
        double a = random.nextDouble() * Math.PI * 2.0; float nd = 170f + random.nextFloat() * 110f;
        float nx = px + (float) Math.cos(a) * nd, ny = py + (float) Math.sin(a) * nd;
        if (getBiome(nx, ny) != BIOME_CITY && !isLakeAt(nx, ny) && !overlapsBuilding(nx, ny, 30f)
            && !isInsideAnySafeZone(nx, ny, 25f)) { p.x = nx; p.y = ny; p.sipsLeft = 3; }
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
        if (!isSolidImpassable((int) Math.floor(nx / GRID_SIZE), (int) Math.floor(ny / GRID_SIZE))
            && !overlapsBuilding(nx, ny, 16f) && !isInsideAnySafeZone(nx, ny, 12f)) { b.x = nx; b.y = ny; b.ripe = true; }
      } else if (d < 13f && b.ripe) {
        b.ripe = false; b.regrowTimer = 22f;
        if (hunger < 72 || !addItem(ITEM_BERRIES, 1)) {
          hunger = Math.min(100, hunger + 18); thirst = Math.min(100, thirst + 5); sfxFlags |= 8;
          floatingTexts.add(new FloatingText(px, py - 14f, "+18 Food", 0xffffbe55));
        } else {
          sfxFlags |= 8;
          floatingTexts.add(new FloatingText(px, py - 14f, "+1 Berries", 0xffff9f43));
        }
        float seedRoll = random.nextFloat();
        if (seedRoll < 0.45f) giveOrDropItem(ITEM_SEEDS, 1, b.x, b.y - 4f, "+1 Seeds", 0xffe8c266);
        else if (seedRoll < 0.62f) giveOrDropItem(ITEM_CARROT, 1, b.x, b.y - 4f, "+1 Carrot", 0xffff9e4d);
        else if (seedRoll < 0.75f) giveOrDropItem(ITEM_POTATO, 1, b.x, b.y - 4f, "+1 Potato", 0xffd6a669);
      }
    }

    for (int i = itemDrops.size() - 1; i >= 0; i--) {
      ItemDrop fd = itemDrops.get(i);
      if (fd.pickupDelay > 0f) fd.pickupDelay -= dt;
      if ((fd.life -= dt) <= 0f) itemDrops.remove(i);
    }

    float hRate = (coldLevel >= 35f || wetness >= 30f || infected) ? 3.1f : 4.5f;
    if ((hungerDrainTimer += dt) >= hRate) { hungerDrainTimer -= hRate; hunger = Math.max(0, hunger - 1); }
    if ((thirstDrainTimer += dt) >= (infected ? 2.3f : 3.0f)) { thirstDrainTimer -= (infected ? 2.3f : 3.0f); thirst = Math.max(0, thirst - 1); }
    if (hunger == 0 || thirst == 0) { if ((starveDrainTimer += dt) >= 2.5f) { starveDrainTimer -= 2.5f; health = Math.max(0, health - 1); } }
    else starveDrainTimer = 0f;

    updateAnimals(dt);
    updateNpcs(dt);

    if (!isInsideAnySafeZone(px, py, 16f) && (factionSpawnTimer -= dt) <= 0f) {
      factionSpawnTimer = 18f + random.nextFloat() * 12f;
      factionManager.spawnFactionEvent(px, py, random);
    }

    for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
      if (!fn.alive) continue;
      if (Math.abs(fn.vx) > 0.5f || Math.abs(fn.vy) > 0.5f) {
        fn.x += fn.vx * dt; resolveFactionNpcCollision(fn);
        fn.y += fn.vy * dt; resolveFactionNpcCollision(fn);
        float dec = (float) Math.pow(0.0015, dt); fn.vx *= dec; fn.vy *= dec;
      }
      if (fn.type == GameFactions.TYPE_RAIDER) {
        Structure under = structures.get(gridKey((int) Math.floor(fn.x / GRID_SIZE), (int) Math.floor(fn.y / GRID_SIZE)));
        if (under != null && under.type == ST_SPIKE && fn.attackCooldown <= 0f) {
          damageRaider(fn, 6, 0f, 0f);
        }
        float dP = (float) Math.hypot(px - fn.x, py - fn.y);
        if (fn.alive && fn.hitFlash <= 0f && dP <= 18f && fn.attackCooldown <= 0f && !isInsideAnySafeZone(px, py, 0f)) {
          int dmg = (drivenCar != null) ? 3 : 7;
          health = Math.max(0, health - dmg);
          playerHurtFlash = 0.25f; shakeTimer = 0.16f; shakeIntensity = 2.2f; sfxFlags |= 4;
          floatingTexts.add(new FloatingText(px, py - 15f, "-" + dmg + " HP (Raider)", 0xffff4f4f));
          if (drivenCar == null && random.nextFloat() < 0.25f) {
            if (!bleeding) floatingTexts.add(new FloatingText(px, py - 24f, "BLEEDING!", 0xffff3838));
            bleeding = true;
          }
        }
      }
    }
    factionManager.updateFactions(dt, px, py, random);
    for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
      if (fn.alive) resolveFactionNpcCollision(fn);
    }

    float activeShambleRange = 0f;
    float activeSprintRange = 0f;
    float activeShambleSpeed = ZOMBIE_SHAMBLE_SPEED;
    float activeSprintSpeed = ZOMBIE_SPRINT_SPEED;

    if (zombieMode == 1) {
      activeShambleRange = 90f;
      activeSprintRange = 36f;
    } else if (zombieMode == 2 && isNight) {
      activeShambleRange = 135f;
      activeSprintRange = 48f;
      activeShambleSpeed = 16.0f;
      activeSprintSpeed = 30.0f;
    }

    if (activeComp != null && activeComp.companionId == GameSettlements.COMP_ELENA && !activeComp.downed) {
      activeShambleRange *= 0.70f;
      activeSprintRange *= 0.70f;
    }

    int aliveCount = 0;
    for (int i = zombies.size() - 1; i >= 0; i--) {
      Zombie z = zombies.get(i);
      if (!z.alive) { zombies.remove(i); continue; }
      aliveCount++;
      if (z.attackCooldown > 0f) z.attackCooldown -= dt;
      if (z.spikeCooldown > 0f) z.spikeCooldown -= dt;
      if (z.hitFlash > 0f) z.hitFlash -= dt;

      float distToPlayer = (float) Math.hypot(px - z.x, py - z.y);
      float targetX = px, targetY = py, targetDist = distToPlayer;

      if (activeComp != null && !activeComp.downed && activeComp.companionId == GameSettlements.COMP_BRICKS) {
        float dComp = (float) Math.hypot(activeComp.x - z.x, activeComp.y - z.y);
        if (dComp < distToPlayer + 40f) {
          targetX = activeComp.x; targetY = activeComp.y; targetDist = dComp;
        }
      }

      if (Math.abs(z.vx) > 0.5f || Math.abs(z.vy) > 0.5f) {
        z.x += z.vx * dt; resolveZombieCollision(z); z.y += z.vy * dt; resolveZombieCollision(z);
        float dec = (float) Math.pow(0.0015, dt); z.vx *= dec; z.vy *= dec;
      }

      Structure under = structures.get(gridKey((int) Math.floor(z.x / GRID_SIZE), (int) Math.floor(z.y / GRID_SIZE)));
      boolean onSpikes = (under != null && under.type == ST_SPIKE);
      if (onSpikes && z.spikeCooldown <= 0f) { z.spikeCooldown = 0.65f; damageZombie(z, 1, 0f, 0f); if (!z.alive) continue; }

      if (activeShambleRange > 0f && targetDist <= activeShambleRange) {
        float dx = targetX - z.x, dy = targetY - z.y, d = Math.max(1f, targetDist);
        if (Math.abs(dx) > 1f) z.facingRight = dx >= 0;

        if (z.hitFlash <= 0f) {
          if (d > 11.5f) {
            if (z.recoveryTimer > 0f) {
              z.recoveryTimer -= dt;
            }

            if (z.isSprinting) {
              z.lungeTimer -= dt;
              if (z.lungeTimer <= 0f) {
                z.isSprinting = false;
                z.recoveryTimer = ZOMBIE_RECOVERY_TIME;
              }
            } else if (targetDist <= activeSprintRange && z.recoveryTimer <= 0f) {
              z.isSprinting = true;
              z.lungeTimer = ZOMBIE_LUNGE_TIME;
            }

            float currentMoveSpeed = z.isSprinting ? activeSprintSpeed : activeShambleSpeed;
            currentMoveSpeed *= z.speed;
            if (onSpikes) currentMoveSpeed *= 0.5f;

            z.x += (dx / d) * currentMoveSpeed * dt; resolveZombieCollision(z);
            z.y += (dy / d) * currentMoveSpeed * dt; resolveZombieCollision(z);
          } else if (z.attackCooldown <= 0f) {
            if (targetX == px && targetY == py) {
              int dmg = (drivenCar != null) ? Math.max(1, z.damage / 2) : z.damage;
              health = Math.max(0, health - dmg); z.attackCooldown = 1.05f;
              playerHurtFlash = 0.25f; shakeTimer = 0.16f; shakeIntensity = 2.4f; sfxFlags |= 4;
              floatingTexts.add(new FloatingText(px, py - 15f, "-" + dmg + " HP", 0xffff4f4f));
              if (drivenCar == null) {
                if (random.nextFloat() < (z.variant == 2 ? 0.65f : 0.42f)) {
                  if (!bleeding) floatingTexts.add(new FloatingText(px, py - 24f, "BLEEDING!", 0xffff3838));
                  bleeding = true;
                }
                if (random.nextFloat() < (z.variant == 2 ? 0.28f : 0.10f)) {
                  if (!fractured) floatingTexts.add(new FloatingText(px, py - 32f, "FRACTURE!", 0xfff59d56));
                  fractured = true;
                }
              }
            } else if (activeComp != null) {
              activeComp.hp = Math.max(0, activeComp.hp - z.damage);
              activeComp.hitFlash = 0.18f;
              z.attackCooldown = 1.05f;
              floatingTexts.add(new FloatingText(activeComp.x, activeComp.y - 14f, "-" + z.damage + " HP", 0xffff6666));
              if (activeComp.hp <= 0 && !activeComp.downed) {
                activeComp.downed = true;
                activeComp.downedTimer = 18f;
                floatingTexts.add(new FloatingText(activeComp.x, activeComp.y - 20f, activeComp.name + " Downed!", 0xffff3838));
              }
            }
          }
        }
      } else {
        z.isSprinting = false;
        z.lungeTimer = 0f;
        z.recoveryTimer = 0f;
        z.wanderTimer -= dt;
        if (z.wanderTimer <= 0f) {
          z.wanderTimer = 3f + random.nextFloat() * 4f;
          double ang = random.nextDouble() * Math.PI * 2.0;
          z.wx = z.x + (float) Math.cos(ang) * 35f; z.wy = z.y + (float) Math.sin(ang) * 35f;
        }
        float wdx = z.wx - z.x, wdy = z.wy - z.y, wd = (float) Math.hypot(wdx, wdy);
        if (wd > 4f) {
          if (Math.abs(wdx) > 1f) z.facingRight = wdx >= 0;
          float wanderSpeed = ZOMBIE_WANDER_SPEED * z.speed;
          if (onSpikes) wanderSpeed *= 0.5f;
          z.x += (wdx / wd) * wanderSpeed * dt; resolveZombieCollision(z);
          z.y += (wdy / wd) * wanderSpeed * dt; resolveZombieCollision(z);
        }
      }
      if (distToPlayer > 520f) z.alive = false;
    }
    if (aliveCount < 6 && (spawnTimer += dt) >= 4.0f) {
      spawnTimer = 0f;
      spawnZombieNearPlayer(260f, 440f);
    }
  }

  private void updateNpcs(float dt) {
    for (GameSettlements.Npc npc : settlementManager.npcs) {
      if (npc.hitFlash > 0f) npc.hitFlash -= dt;
      if (npc.attackCooldown > 0f) npc.attackCooldown -= dt;

      if (npc.downed) {
        npc.downedTimer -= dt;
        if (npc.downedTimer <= 0f) {
          npc.downed = false;
          npc.hp = 25;
          floatingTexts.add(new FloatingText(npc.x, npc.y - 14f, npc.name + " Got Up!", 0xffa8f59c));
        }
        continue;
      }

      if (npc.recruited && !npc.atBase) {
        if (drivenCar != null) {
          npc.x = px; npc.y = py;
          npc.moving = false;
        } else if (!npc.waiting) {
          float dP = (float) Math.hypot(px - npc.x, py - npc.y);
          if (dP > 28f) {
            float dx = px - npc.x, dy = py - npc.y, d = Math.max(1f, dP);
            npc.moving = true;
            npc.facingRight = dx >= 0f;
            float spd = (dP > 80f) ? 82f : 55f;
            npc.x += (dx / d) * spd * dt; resolvePlayerCollisions();
            npc.y += (dy / d) * spd * dt; resolvePlayerCollisions();
          } else {
            npc.moving = false;
          }
        } else {
          npc.moving = false;
        }
      } else {
        npc.wanderTimer -= dt;
        if (npc.wanderTimer <= 0f) {
          npc.wanderTimer = 3f + random.nextFloat() * 5f;
          double ang = random.nextDouble() * Math.PI * 2.0;
          float r = random.nextFloat() * 22f;
          npc.wx = npc.homeX + (float) Math.cos(ang) * r;
          npc.wy = npc.homeY + (float) Math.sin(ang) * r;
        }
        float wdx = npc.wx - npc.x, wdy = npc.wy - npc.y, wd = (float) Math.hypot(wdx, wdy);
        if (wd > 2.5f) {
          npc.moving = true;
          npc.facingRight = wdx >= 0f;
          npc.x += (wdx / wd) * 20f * dt;
          npc.y += (wdy / wd) * 20f * dt;
        } else {
          npc.moving = false;
        }
      }

      if (npc.attackCooldown <= 0f && (npc.recruited || isInsideAnySafeZone(npc.x, npc.y, 40f))) {
        Zombie bestZ = null;
        GameFactions.FactionNpc bestR = null;
        float bestD = npc.ranged ? 95f : 24f;
        for (Zombie z : zombies) {
          if (!z.alive) continue;
          float d = (float) Math.hypot(z.x - npc.x, z.y - npc.y);
          if (d < bestD) { bestD = d; bestZ = z; }
        }
        for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
          if (!fn.alive || fn.type != GameFactions.TYPE_RAIDER) continue;
          float d = (float) Math.hypot(fn.x - npc.x, fn.y - npc.y);
          if (d < bestD) { bestD = d; bestR = fn; bestZ = null; }
        }
        if (bestZ != null || bestR != null) {
          float tx = (bestZ != null) ? bestZ.x : bestR.x;
          float ty = (bestZ != null) ? bestZ.y : bestR.y;
          npc.attackCooldown = npc.ranged ? 1.25f : 0.75f;
          npc.facingRight = (tx >= npc.x);
          if (npc.ranged) {
            float d = Math.max(1f, bestD);
            float vx = ((tx - npc.x) / d) * 260f;
            float vy = ((ty - npc.y) / d) * 260f;
            bullets.add(new Bullet(npc.x, npc.y - 5f, vx, vy));
            sfxFlags |= 1;
          } else if (bestZ != null) {
            damageZombie(bestZ, npc.baseDamage, npc.facingRight ? 120f : -120f, 0f);
            sfxFlags |= 2;
          } else {
            damageRaider(bestR, npc.baseDamage * 5, npc.facingRight ? 120f : -120f, 0f);
            sfxFlags |= 2;
          }
        }
      }
    }
  }

  private void updateAnimals(float dt) {
    int wildCount = 0;
    ArrayList<Animal> babiesToAdd = null;

    for (int i = animals.size() - 1; i >= 0; i--) {
      Animal a = animals.get(i);
      if (!a.alive) { animals.remove(i); continue; }

      boolean nearBase = isNearPlayerStructure(a.x, a.y, 72f);
      float dP = (float) Math.hypot(a.x - px, a.y - py);
      if (dP > 360f && !a.tamed && !nearBase) { animals.remove(i); continue; }
      if (!a.tamed) wildCount++;

      if (a.hitFlash > 0f) a.hitFlash -= dt;
      if (a.loveTimer > 0f) a.loveTimer = Math.max(0f, a.loveTimer - dt);
      if (a.breedCooldown > 0f) a.breedCooldown = Math.max(0f, a.breedCooldown - dt);
      if (a.milkCooldown > 0f) a.milkCooldown = Math.max(0f, a.milkCooldown - dt);

      if (a.isBaby) {
        a.growTimer -= dt;
        if (a.growTimer <= 0f) {
          a.isBaby = false;
          floatingTexts.add(new FloatingText(a.x, a.y - 12f, "Grew Up!", 0xff9ef58e));
        }
      }

      if (a.type == AN_CHICKEN && !a.isBaby) {
        a.eggTimer -= dt;
        if (a.eggTimer <= 0f) {
          a.eggTimer = 45f + random.nextFloat() * 35f;
          if (a.tamed || nearBase || dP < 180f) {
            itemDrops.add(new ItemDrop(a.x, a.y + 3f, ITEM_EGG, 1, 0.5f));
          }
        }
      }

      if (a.loveTimer > 0f && !a.isBaby && animals.size() < 45) {
        for (int j = i - 1; j >= 0; j--) {
          Animal b = animals.get(j);
          if (b.alive && !b.isBaby && b.type == a.type && b.loveTimer > 0f && Math.hypot(a.x - b.x, a.y - b.y) < 28f) {
            a.loveTimer = 0f; b.loveTimer = 0f;
            a.breedCooldown = 45f; b.breedCooldown = 45f;
            Animal baby = new Animal((a.x + b.x) / 2f, (a.y + b.y) / 2f, a.type, random.nextFloat() * 10f);
            baby.tamed = true; baby.isBaby = true; baby.growTimer = 60f;
            if (babiesToAdd == null) babiesToAdd = new ArrayList<>();
            babiesToAdd.add(baby);
            sfxFlags |= 8;
            floatingTexts.add(new FloatingText(baby.x, baby.y - 14f, "♥ Baby Born!", 0xffff88aa));
            break;
          }
        }
      }

      if (Math.abs(a.vx) > 0.5f || Math.abs(a.vy) > 0.5f) {
        a.x += a.vx * dt; resolveAnimalCollision(a); a.y += a.vy * dt; resolveAnimalCollision(a);
        float dec = (float) Math.pow(0.002, dt); a.vx *= dec; a.vy *= dec;
      }

      boolean lured = (drivenCar == null && dP < 125f && matchesFavoriteFood(a.type, currentWeapon));
      if (lured) {
        a.fleeing = false;
        if (dP > 16f) {
          float dx = px - a.x, dy = py - a.y, d = Math.max(1f, dP);
          a.dirX = dx / d; a.dirY = dy / d;
          a.movingNow = true;
          a.stateTimer = 0.5f;
        } else {
          a.movingNow = false;
        }
      } else {
        float threatX = px, threatY = py, threatD = dP;
        boolean scared = (!a.tamed && dP < 48f) || (swingTimer > 0f && dP < 82f);
        if (!scared) {
          for (Zombie z : zombies) if (z.alive) {
            float dz = (float) Math.hypot(a.x - z.x, a.y - z.y);
            if (dz < 45f && dz < threatD) { threatD = dz; threatX = z.x; threatY = z.y; scared = true; }
          }
        }
        if (scared) {
          a.fleeing = true; a.stateTimer = 1.4f;
          float dx = a.x - threatX, dy = a.y - threatY, d = Math.max(1f, (float) Math.hypot(dx, dy));
          a.dirX = dx / d; a.dirY = dy / d;
        }
        a.stateTimer -= dt;
        if (a.stateTimer <= 0f) {
          a.fleeing = false;
          if (a.movingNow) { a.movingNow = false; a.stateTimer = 1.2f + random.nextFloat() * 2.4f; }
          else {
            a.movingNow = true; a.stateTimer = 1.2f + random.nextFloat() * 2.0f;
            double ang = random.nextDouble() * Math.PI * 2.0;
            a.dirX = (float) Math.cos(ang); a.dirY = (float) Math.sin(ang);
          }
        }
        if (a.fleeing) a.movingNow = true;
      }

      if (a.movingNow) {
        float spd = a.fleeing ? a.speed : (lured ? a.speed * 0.72f : (a.speed * 0.38f));
        if (Math.abs(a.dirX) > 0.08f) a.facingRight = a.dirX >= 0;
        float ox = a.x, oy = a.y;
        a.x += a.dirX * spd * dt; resolveAnimalCollision(a);
        a.y += a.dirY * spd * dt; resolveAnimalCollision(a);
        if (!lured && Math.hypot(a.x - ox, a.y - oy) < 0.08f) {
          double ang = random.nextDouble() * Math.PI * 2.0;
          a.dirX = (float) Math.cos(ang); a.dirY = (float) Math.sin(ang);
        }
        a.hopPhase += dt * (a.fleeing ? 15f : 9f);
      }
    }

    if (babiesToAdd != null) animals.addAll(babiesToAdd);

    if (wildCount < 14 && (animalSpawnTimer += dt) >= 2.0f) {
      animalSpawnTimer = 0f;
      spawnAnimalNearPlayer(95f, 225f);
    }
  }

  private void resolveAnimalCollision(Animal a) {
    int atx = (int) Math.floor(a.x / TREE_CELL), aty = (int) Math.floor(a.y / TREE_CELL);
    for (int tx = atx - 1; tx <= atx + 1; tx++) for (int ty = aty - 1; ty <= aty + 1; ty++) {
      int hash = cellHash(tx, ty);
      if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.contains(gridKey(tx, ty))) continue;
      float trX = treeWorldX(tx, hash), trY = treeWorldY(ty, hash);
      float dx = a.x - trX, dy = a.y - trY, d = (float) Math.hypot(dx, dy);
      if (d < 6f && d > 0.001f) { a.x = trX + (dx / d) * 6f; a.y = trY + (dy / d) * 6f; }
    }
    for (PlantedTree pt : plantedTrees) {
      if (!pt.grown) continue;
      float dx = a.x - pt.x, dy = a.y - pt.y, d = (float) Math.hypot(dx, dy);
      if (d < 6f && d > 0.001f) { a.x = pt.x + (dx / d) * 6f; a.y = pt.y + (dy / d) * 6f; }
    }
    int agx = (int) Math.floor(a.x / GRID_SIZE), agy = (int) Math.floor(a.y / GRID_SIZE);
    for (int gx = agx - 1; gx <= agx + 1; gx++) for (int gy = agy - 1; gy <= agy + 1; gy++) {
      Structure st = structures.get(gridKey(gx, gy));
      boolean solidStruct = (st != null && isSolidToZombies(st.type) && !(st.type == ST_GATE && isGateOpen(st)));
      if (solidStruct || isSolidImpassable(gx, gy)) {
        float minX = gx * GRID_SIZE, maxX = (gx + 1) * GRID_SIZE, minY = gy * GRID_SIZE, maxY = (gy + 1) * GRID_SIZE;
        float cx = Math.max(minX, Math.min(a.x, maxX)), cy = Math.max(minY, Math.min(a.y, maxY));
        float dx = a.x - cx, dy = a.y - cy, d2 = dx * dx + dy * dy, rad = 5.5f;
        if (d2 < rad * rad && d2 > 0.0001f) { float d = (float) Math.sqrt(d2); a.x = cx + (dx / d) * rad; a.y = cy + (dy / d) * rad; }
      }
    }
  }

  private void resolveFactionNpcCollision(GameFactions.FactionNpc fn) {
    float rad = 6.0f;
    int fgx = (int) Math.floor(fn.x / GRID_SIZE), fgy = (int) Math.floor(fn.y / GRID_SIZE);
    for (int gx = fgx - 1; gx <= fgx + 1; gx++) for (int gy = fgy - 1; gy <= fgy + 1; gy++) {
      Structure st = structures.get(gridKey(gx, gy));
      boolean solidStruct = (st != null && isSolidToZombies(st.type) && !(st.type == ST_GATE && isGateOpen(st)));
      if (solidStruct || isSolidImpassable(gx, gy)) {
        float minX = gx * GRID_SIZE, maxX = (gx + 1) * GRID_SIZE, minY = gy * GRID_SIZE, maxY = (gy + 1) * GRID_SIZE;
        float cx = Math.max(minX, Math.min(fn.x, maxX)), cy = Math.max(minY, Math.min(fn.y, maxY));
        float dx = fn.x - cx, dy = fn.y - cy, d2 = dx * dx + dy * dy;
        if (d2 < rad * rad && d2 > 0.0001f) {
          float d = (float) Math.sqrt(d2);
          fn.x = cx + (dx / d) * rad;
          fn.y = cy + (dy / d) * rad;
        }
      }
    }
  }

  private void damageRaider(GameFactions.FactionNpc fn, int dmg, float kx, float ky) {
    if (!fn.alive) return;
    factionManager.damageFactionNpc(fn, dmg, kx, ky);
    if (!fn.alive) {
      kills++;
      if (kills > bestKills) { bestKills = kills; newBestThisRun = true; prefs.edit().putInt("best_kills", bestKills).apply(); }
      floatingTexts.add(new FloatingText(fn.x, fn.y - 14f, "RAIDER DOWN!", 0xffffd859));
      float r = random.nextFloat();
      if (r < 0.40f) itemDrops.add(new ItemDrop(fn.x, fn.y, ITEM_AMMO, 5, 0f));
      else if (r < 0.65f) itemDrops.add(new ItemDrop(fn.x, fn.y, ITEM_SCRAP, 2, 0f));
      else if (r < 0.85f) itemDrops.add(new ItemDrop(fn.x, fn.y, ITEM_GAS_EMPTY, 1, 0f));
      else itemDrops.add(new ItemDrop(fn.x, fn.y, ITEM_RATION, 1, 0f));
      if (random.nextFloat() < 0.35f) itemDrops.add(new ItemDrop(fn.x + 4f, fn.y, ITEM_BANDAGE, 1, 0f));
    } else {
      floatingTexts.add(new FloatingText(fn.x, fn.y - 14f, "-" + dmg, 0xffff8866));
    }
  }

  private void interactWithSurvivor(GameFactions.FactionNpc fn) {
    if (fn == null || fn.helped) return;
    String dl = fn.dialogue;
    if (dl.contains("Water")) {
      if (!consumeAccessibleItem(ITEM_WATER, 1)) {
        floatingTexts.add(new FloatingText(fn.x, fn.y - 16f, "Need Clean Water!", 0xff7ad2ff));
        return;
      }
    } else if (dl.contains("Bandages")) {
      if (!consumeAccessibleItem(ITEM_BANDAGE, 1) && !consumeAccessibleItem(ITEM_RAGS, 1)) {
        floatingTexts.add(new FloatingText(fn.x, fn.y - 16f, "Need Bandage or Rags!", 0xffff7a7a));
        return;
      }
    } else {
      for (Zombie z : zombies) {
        if (z.alive && Math.hypot(z.x - fn.x, z.y - fn.y) < 105f) {
          floatingTexts.add(new FloatingText(fn.x, fn.y - 16f, "Clear nearby Zombies first!", 0xffffa666));
          return;
        }
      }
    }
    fn.helped = true;
    sfxFlags |= 8;
    floatingTexts.add(new FloatingText(fn.x, fn.y - 20f, "Thank you! Take this!", 0xff8ce06c));
    if (fn.rewardItem >= 0 && fn.rewardItem < ITEM_COUNT) {
      giveOrDropItem(fn.rewardItem, fn.rewardCount, fn.x, fn.y,
          "+" + fn.rewardCount + " " + ITEM_NAMES[fn.rewardItem], 0xffffd859);
    }
  }

  private void damageAnimal(Animal a, int dmg, float kx, float ky) {
    a.hp -= dmg; a.hitFlash = 0.15f; a.fleeing = true; a.stateTimer = 2.0f;
    a.vx = kx; a.vy = ky;
    if (a.hp <= 0) {
      a.alive = false;
      int meatCount = (a.type == AN_COW) ? 2 : 1;
      itemDrops.add(new ItemDrop(a.x, a.y, ITEM_RAW_MEAT, meatCount, 0f));
      if (a.type == AN_CHICKEN && random.nextFloat() < 0.45f) {
        itemDrops.add(new ItemDrop(a.x + 3f, a.y, ITEM_EGG, 1, 0f));
      }
      floatingTexts.add(new FloatingText(a.x, a.y - 12f, "+" + meatCount + " Raw Meat", 0xffffbe55));
    } else {
      floatingTexts.add(new FloatingText(a.x, a.y - 12f, "-" + dmg, 0xffffffff));
    }
  }

  private void damageZombie(Zombie z, int dmg, float kx, float ky) {
    z.hp -= dmg; z.hitFlash = 0.15f; z.vx = kx; z.vy = ky;
    if (z.hp <= 0) {
      z.alive = false; kills++;
      if (kills > bestKills) { bestKills = kills; newBestThisRun = true; prefs.edit().putInt("best_kills", bestKills).apply(); }
      floatingTexts.add(new FloatingText(z.x, z.y - 14f, "KILL!", 0xffe8e878));

      GameSettlements.Npc comp = settlementManager.getActiveCompanion();
      if (comp != null) {
        comp.affinity = Math.min(100, comp.affinity + 1);
        if (!comp.questComplete) {
          comp.questKills++;
          if (comp.questKills >= 8) {
            comp.questComplete = true;
            comp.affinity = Math.min(100, comp.affinity + 25);
            floatingTexts.add(new FloatingText(comp.x, comp.y - 22f, comp.questTitle + " COMPLETE!", 0xffffd859));
          }
        }
      }

      float roll = random.nextFloat();
      if (z.variant == 2) {
        itemDrops.add(new ItemDrop(z.x - 4f, z.y, ITEM_STONE, 1, 0f));
        itemDrops.add(new ItemDrop(z.x + 4f, z.y, roll < 0.5f ? ITEM_BANDAGE : ITEM_ANTIBIOTICS, 1, 0f));
      } else if (roll < 0.25f) {
        itemDrops.add(new ItemDrop(z.x, z.y, ITEM_RAGS, 1, 0f));
      } else if (roll < 0.42f) {
        itemDrops.add(new ItemDrop(z.x, z.y, ITEM_RATION, 1, 0f));
      } else if (roll < 0.50f) {
        itemDrops.add(new ItemDrop(z.x, z.y, ITEM_ALCOHOL, 1, 0f));
      } else if (roll < 0.65f) {
        itemDrops.add(new ItemDrop(z.x, z.y, ITEM_SCRAP, 1, 0f));
      } else if (roll < 0.75f) {
        itemDrops.add(new ItemDrop(z.x, z.y, ITEM_AMMO, 4, 0f));
      }
    } else floatingTexts.add(new FloatingText(z.x, z.y - 14f, "-" + dmg, 0xffffffff));
  }

  private void resolvePlayerCollisions() {
    int ptx = (int) Math.floor(px / TREE_CELL), pty = (int) Math.floor(py / TREE_CELL);
    for (int tx = ptx - 1; tx <= ptx + 1; tx++) for (int ty = pty - 1; ty <= pty + 1; ty++) {
      int hash = cellHash(tx, ty);
      if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.contains(gridKey(tx, ty))) continue;
      float trX = treeWorldX(tx, hash), trY = treeWorldY(ty, hash);
      if (overlapsBuilding(trX, trY, 22f)) continue;
      float dx = px - trX, dy = py - trY, d = (float) Math.hypot(dx, dy);
      if (d < 5.2f && d > 0.001f) { px = trX + (dx / d) * 5.2f; py = trY + (dy / d) * 5.2f; }
    }
    for (PlantedTree pt : plantedTrees) {
      if (!pt.grown) continue;
      float dx = px - pt.x, dy = py - pt.y, d = (float) Math.hypot(dx, dy);
      if (d < 5.2f && d > 0.001f) { px = pt.x + (dx / d) * 5.2f; py = pt.y + (dy / d) * 5.2f; }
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
      float mwx = cameraX + mouseScreenX / wS, mwy = cameraY + mouseScreenY / wS;
      float dx = mwx - px, dy = mwy - py, dist = (float) Math.hypot(dx, dy);
      if (dist > 36f && dist > 0.001f) { mwx = px + (dx / dist) * 36f; mwy = py + (dy / dist) * 36f; }
      return new int[]{(int) Math.floor(mwx / GRID_SIZE), (int) Math.floor(mwy / GRID_SIZE)};
    }
    return new int[]{(int) Math.floor((px + aimX * 20f) / GRID_SIZE), (int) Math.floor((py + aimY * 20f) / GRID_SIZE)};
  }

  private boolean isPlacementValid(int gx, int gy) {
    if (structures.containsKey(gridKey(gx, gy)) || isSolidImpassable(gx, gy)) return false;
    float cx = (gx + 0.5f) * GRID_SIZE, cy = (gy + 0.5f) * GRID_SIZE;
    if (Math.abs(px - cx) < 10f && Math.abs(py - cy) < 10f) return false;
    if (isInsideAnySafeZone(cx, cy, 10f)) return false;
    int ctx = (int) Math.floor(cx / TREE_CELL), cty = (int) Math.floor(cy / TREE_CELL);
    for (int tx = ctx - 1; tx <= ctx + 1; tx++) for (int ty = cty - 1; ty <= cty + 1; ty++) {
      int hash = cellHash(tx, ty);
      if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.contains(gridKey(tx, ty))) continue;
      float trX = treeWorldX(tx, hash), trY = treeWorldY(ty, hash);
      if (overlapsBuilding(trX, trY, 22f)) continue;
      if (Math.hypot(cx - trX, cy - trY) < 12f) return false;
    }
    for (PlantedTree pt : plantedTrees) {
      if (Math.hypot(cx - pt.x, cy - pt.y) < 12f) return false;
    }
    for (Pond p : ponds) if (Math.hypot(cx - p.x, cy - p.y) < 15f) return false;
    return true;
  }

  private void handleBuildTap(float wX, float wY) {
    int tGx = (int) Math.floor(wX / GRID_SIZE), tGy = (int) Math.floor(wY / GRID_SIZE);
    long tKey = gridKey(tGx, tGy);
    Structure ex = structures.get(tKey);

    if (demolishMode) {
      if (ex != null) {
        int rw = COST_W[ex.type], rs = COST_S[ex.type];
        if (rw > 0) giveOrDropItem(ITEM_WOOD, rw, wX, wY, null, 0);
        if (rs > 0) giveOrDropItem(ITEM_STONE, rs, wX, wY, null, 0);
        if (ex.type == ST_CHEST && ex.chestSlots != null) {
          for (InvSlot cs : ex.chestSlots) {
            if (!cs.isEmpty()) itemDrops.add(new ItemDrop(wX, wY, cs.type, cs.count, 0f));
          }
        }
        boolean wasBed = (ex.type == ST_BED);
        structures.remove(tKey); sfxFlags |= 8;
        if (wasBed) {
          boolean anyBed = false;
          for (Structure st : structures.values()) {
            if (st.type == ST_BED) {
              anyBed = true;
              bedSpawnX = (st.gx + 0.5f) * GRID_SIZE;
              bedSpawnY = (st.gy + 0.5f) * GRID_SIZE;
              break;
            }
          }
          hasBedSpawn = anyBed;
        }
        floatingTexts.add(new FloatingText(wX, wY - 8f, "Salvaged +" + rw + "W +" + rs + "S", 0xffb3f0a8));
      } else {
        floatingTexts.add(new FloatingText(wX, wY - 8f, "No Structure Here", 0xffffa0a0));
      }
      return;
    }

    int targetGx = tGx, targetGy = tGy;
    float distTap = (float) Math.hypot((targetGx + 0.5f) * GRID_SIZE - px, (targetGy + 0.5f) * GRID_SIZE - py);
    if (distTap > 40f) {
      int[] tg = getPreviewGridTarget();
      targetGx = tg[0]; targetGy = tg[1];
    }

    if (structures.containsKey(gridKey(targetGx, targetGy))) {
      floatingTexts.add(new FloatingText(px, py - 15f, "Toggle Salvage to Remove", 0xffffbb55));
      return;
    }

    int cw = COST_W[selectedStructure], cs = COST_S[selectedStructure];
    if (!isPlacementValid(targetGx, targetGy)) { floatingTexts.add(new FloatingText(px, py - 15f, "Blocked!", 0xffff6666)); return; }
    if (getAvailWood() < cw || getAvailStone() < cs) { floatingTexts.add(new FloatingText(px, py - 15f, "Need " + cw + "W " + cs + "S", 0xffff6666)); return; }
    if (cw > 0) consumeAccessibleItem(ITEM_WOOD, cw);
    if (cs > 0) consumeAccessibleItem(ITEM_STONE, cs);

    farmCrops.remove(gridKey(targetGx, targetGy));
    structures.put(gridKey(targetGx, targetGy), new Structure(targetGx, targetGy, selectedStructure));
    if (!hasBasePlaced || selectedStructure == ST_FIRE || selectedStructure == ST_CHEST || selectedStructure == ST_BED || selectedStructure == ST_FLOODLIGHT) {
      baseCoreX = (targetGx + 0.5f) * GRID_SIZE;
      baseCoreY = (targetGy + 0.5f) * GRID_SIZE;
      hasBasePlaced = true;
    }
    if (selectedStructure == ST_BED) {
      bedSpawnX = (targetGx + 0.5f) * GRID_SIZE;
      bedSpawnY = (targetGy + 0.5f) * GRID_SIZE;
      hasBedSpawn = true;
      saveGameState();
      floatingTexts.add(new FloatingText(bedSpawnX, targetGy * GRID_SIZE - 4f, "Bed Placed & Spawn Set!", 0xff9ef58e));
    } else {
      floatingTexts.add(new FloatingText((targetGx + 0.5f) * GRID_SIZE, targetGy * GRID_SIZE - 4f, ST_NAMES[selectedStructure], 0xff9ef58e));
    }
    sfxFlags |= 8; shakeTimer = 0.08f; shakeIntensity = 1.0f;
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

    final int[][] bass = {
        {45, 41, 38, 40},
        {40, 39, 37, 36},
        {43, 38, 41, 36},
        {36, 37, 35, 36}
    };
    final int[][][] arp = {
        {{57, 60, 64, 60}, {53, 57, 60, 57}, {50, 53, 57, 53}, {52, 55, 59, 55}},
        {{52, 55, 58, 55}, {51, 54, 57, 54}, {49, 52, 55, 52}, {48, 51, 54, 51}},
        {{55, 58, 62, 58}, {50, 53, 57, 53}, {53, 57, 60, 57}, {48, 51, 55, 51}},
        {{48, 54, 49, 55}, {49, 55, 48, 54}, {47, 53, 48, 54}, {48, 54, 49, 55}}
    };
    final int[][] mel = {
        {69, 0, 72, 0, 71, 0, 67, 0, 65, 0, 69, 0, 67, 0, 0, 0, 64, 0, 67, 0, 65, 0, 62, 0, 64, 0, 0, 0, 0, 0, 0, 0},
        {64, 0, 0, 0, 63, 0, 0, 0, 61, 0, 0, 0, 60, 0, 0, 0, 58, 0, 0, 0, 61, 0, 0, 0, 59, 0, 0, 0, 0, 0, 0, 0},
        {67, 0, 65, 0, 62, 0, 0, 0, 65, 0, 62, 0, 58, 0, 0, 0, 60, 0, 63, 0, 62, 0, 57, 0, 58, 0, 0, 0, 0, 0, 0, 0},
        {60, 0, 0, 0, 66, 0, 0, 0, 59, 0, 0, 0, 65, 0, 0, 0, 58, 0, 0, 0, 64, 0, 0, 0, 60, 0, 0, 0, 0, 0, 0, 0}
    };
    final int[] lens = {4400, 5200, 4800, 5600};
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
        rLp = rLp * 0.94 + (((rSeed >> 16) & 0xff) / 128.0 - 1.0) * 0.06;
        if (mV > 0.005f) {
          double env = Math.min(1.0, inS / 220.0) * Math.exp(-tSt * (trk == 3 ? 1.6 : 2.2));
          pB += 440.0 * Math.pow(2.0, (bass[trk][bar] - 69) / 12.0) / sr; if (pB >= 1.0) pB -= 1.0;
          pA += 440.0 * Math.pow(2.0, (arp[trk][bar][step % 4] - 69) / 12.0) / sr; if (pA >= 1.0) pA -= 1.0;
          double leadS = 0.0;
          if (mel[trk][step] > 0 && alive) {
            pL += 440.0 * Math.pow(2.0, (mel[trk][step] - 69) / 12.0) / sr; if (pL >= 1.0) pL -= 1.0;
            leadS = (Math.sin(pL * 6.28318) * 0.75 + Math.sin(pL * 12.56637) * 0.15) * Math.min(1.0, inS / 240.0) * Math.exp(-tSt * 1.8) * 0.13;
          }
          double drone = (trk == 1 || trk == 3) ? (Math.sin(pB * 3.14159) * 0.05) : 0.0;
          mMix = (Math.sin(pB * 6.28318) * env * (menu ? 0.16 : 0.20) + Math.sin(pA * 6.28318) * env * 0.11 + leadS + drone + rLp * (trk == 1 ? 0.05 : 0.02)) * mV;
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

    farmlandDryBmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
    farmlandWetBmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
    for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
      boolean furrow = (y % 4 == 1);
      boolean border = (x == 0 || y == 0 || x == 15 || y == 15);
      farmlandDryBmp.setPixel(x, y, border ? 0xff4d321b : (furrow ? 0xff5e3e22 : 0xff78512f));
      farmlandWetBmp.setPixel(x, y, border ? 0xff26170b : (furrow ? 0xff301d0e : 0xff452a16));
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
    int[] cowPal = p(0xff1f1916, 0xfff2f0ea, 0xff363438, 0xffe8a2b0, 0xffbfa980);
    animalRight[AN_COW][0] = s("..........kk.kk./.........kHHkHHk/.........kWWWWk./........kWBWWkBk/.kkkkkkkWWWWPPP./kBWWWWWWBBBBPPP./kWWBBBBWWWWWWk../kWWWWBBBBWWWWk../.kWWk.kPPk.kWWk./.kBBk......kBBk./.kHHk......kHHk./.kkkk......kkkk.", "kWBPH", cowPal);
    animalRight[AN_COW][1] = s("..........kk.kk./.........kHHkHHk/.........kWWWWk./........kWBWWkBk/.kkkkkkkWWWWPPP./kBWWWWWWBBBBPPP./kWWBBBBWWWWWWk../kWWWWBBBBWWWWk../kWWk..kPPk..kWWk/kBBk........kBBk/kHHk........kHHk/kkkk........kkkk", "kWBPH", cowPal);
    int[] pigPal = p(0xff381e22, 0xfff09aa6, 0xffd47482, 0xffffc4ce);
    animalRight[AN_PIG][0] = s("........kk.kk../.......kPPkPPk./..kkkkkkkkPkPPk/kPPPPPWWkPPSSSSk/.kPPPPPPPPSSSSk./.kPPDDDDPPPPPkk./.kPPPPPPPPPPk.../..kDDk..kDDk..../..kDDk..kDDk..../..kkkk..kkkk....", "kPDS", pigPal);
    animalRight[AN_PIG][1] = s("........kk.kk../.......kPPkPPk./..kkkkkkkkPkPPk/kPPPPPWWkPPSSSSk/.kPPPPPPPPSSSSk./.kPPDDDDPPPPPkk./.kPPPPPPPPPPk.../.kDDk....kDDk.../.kDDk....kDDk.../.kkkk....kkkk...", "kPDS", pigPal);
    for (int a = 0; a < ANIMAL_TYPE_COUNT; a++) { animalLeft[a][0] = flip(animalRight[a][0]); animalLeft[a][1] = flip(animalRight[a][1]); }

    bobberBmp = s("..kk../.kRRk./.kWWk./..kk..", "kRW", p(0xff181c22, 0xffe62e2e, 0xfff7f9fc));

    int[] wheatCropPal = p(0xff2c6b1c, 0xff5eb32f, 0xffd9b443, 0xfff7de68);
    cropBmps[0][0] = s("................/................/................/................/................/................/.....g....g...../.....g....g...../....gG....Gg..../....gG....Gg..../...g.G....G.g.../................", "gGYH", wheatCropPal);
    cropBmps[0][1] = s("................/................/................/................/....g......g..../...gG..g...Gg.../....G..G...G..../...gG.gG..gGg.../....G..G...G..../....G..G...G..../...gG.gG..gGg.../................", "gGYH", wheatCropPal);
    cropBmps[0][2] = s("................/................/...Y...Y...Y..../...g...g...g..../..gG..gG..gG..../..gG..gG..gG..../..GG..GG..GG..../..GG..GG..GG..../..GG..GG..GG..../..gG..gG..gG..../..gG..gG..gG..../................", "gGYH", wheatCropPal);
    cropBmps[0][3] = s("................/..HY..HY..HY..../..YY..YY..YY..../..YY..YY..YY..../..YG..YG..YG..../..YG..YG..YG..../..YY..YY..YY..../..YG..YG..YG..../..GG..GG..GG..../..GG..GG..GG..../..gG..gG..gG..../................", "gGYH", wheatCropPal);

    int[] carCropPal = p(0xff225918, 0xff4ba32c, 0xffe86e20, 0xffff9e45);
    cropBmps[1][0] = s("................/................/................/................/................/................/.....g....g...../....gG....Gg..../.....G....G...../.....g....g...../................/................", "gGOC", carCropPal);
    cropBmps[1][1] = s("................/................/................/................/....g..g..g...../...gG.gG.gG...../....G..G..G...../...gG.gG.gG...../....G..G..G...../....g..g..g...../................/................", "gGOC", carCropPal);
    cropBmps[1][2] = s("................/................/....g..g..g...../...gG.gG.gG...../...gG.gG.gG...../....G..G..G...../....O..O..O...../...OO.OO.OO...../....O..O..O...../................/................/................", "gGOC", carCropPal);
    cropBmps[1][3] = s("................/....g..g..g...../...gG.gG.gG...../...gG.gG.gG...../....G..G..G...../...CO.CO.CO...../...OO.OO.OO...../...OO.OO.OO...../....O..O..O...../................/................/................", "gGOC", carCropPal);

    int[] potCropPal = p(0xff1e4f16, 0xff408c27, 0xffb38249, 0xffd9ab6c);
    cropBmps[2][0] = s("................/................/................/................/................/................/......g..g....../.....gG..Gg...../......G..G....../................/................/................", "gGBL", potCropPal);
    cropBmps[2][1] = s("................/................/................/................/.....gG..Gg...../....gGG..GGg..../....GGG..GGG..../....gGG..GGg..../.....g....g...../................/................/................", "gGBL", potCropPal);
    cropBmps[2][2] = s("................/................/....gGG..GGg..../...gGGG..GGGg.../....GGG..GGG..../...gGGG..GGGg.../....gGG..GGg..../....B..B..B...../....BB.BB.BB..../................/................/................", "gGBL", potCropPal);
    cropBmps[2][3] = s("................/....gGG..GGg..../...gGGG..GGGg.../....GGG..GGG..../...gGGG..GGGg.../....gGG..GGg..../...BLB.BLB.BLB.../....BBB.BBB.BBB./....BB..BB..BB../................/................/................", "gGBL", potCropPal);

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
    bedBmp = s("kkkkkkkkkkkkkkkk/kBBBBBBBBBBBBBBk/kBWWWWWWBBBBBBBk/kBWWWWWWWRRRRRRk/kBBBBBBBBRRRRRRk/kBRRRRRRRRRRRRRk/kBRRRRRRRRRRRRRk/kBRRRRRRRRRRRRRk/kBddddddddddddBk/kBddddddddddddBk/kBBBBBBBBBBBBBBk/kkkkkkkkkkkkkkkk", "kBWRd", p(0xff211409, 0xff8a572a, 0xfff5f7fa, 0xffc93b3b, 0xff942525));
    floodlightBmp = s("...kkkkkkkk.../..kYYYYYYYYk../.kYYYYYYYYYYk./.kYYYYYYYYYYk./.kkkkkkkkkkkk./....kMMMMk..../....kMMMMk..../....kMMMMk..../....kMMMMk..../....kMMMMk..../..kkkMMMMkkk../.kMMMMMMMMMMk./.kkkkkkkkkkkk.", "kYM", p(0xff161a22, 0xffffe266, 0xff667080));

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

    itemIcons[ITEM_SAPLING] = s("...kkkk.../..kGGGGk../.kGGLGGGk./..kGGGGk../....kBk.../....kBk.../..kkBBBkk./..........", "kGLB", p(0xff162910, 0xff3b8724, 0xff73bd38, 0xff7a4d29));
    itemIcons[ITEM_ROD] = s("       kk /      kBk /     kBkW /    kBk W /   kBk  R /  kBk   R / kBk      /kk        ", "kBWR", p(0xff1f160d, 0xff8a5733, 0xffd5dde8, 0xffe62e2e));
    itemIcons[ITEM_RAW_FISH] = s("..kkkkk   /.kBBBBBk.k/kBWBBBBkBk/kBBBBBBkk./.kBBBBBk.k/  kkkkk   ", "kBW", p(0xff142233, 0xff5fa8e8, 0xffd5eefc));
    itemIcons[ITEM_COOKED_FISH] = s("..kkkkk   /.kOOOOOk.k/kOYOOOOkOk/kOOOOOOkk./.kOOOOOk.k/  kkkkk   ", "kOY", p(0xff29180b, 0xffd97d2b, 0xfff5c466));
    itemIcons[ITEM_HOE] = s("  kkkkkk  /.kBBBBBBk./.kk..kBk../.....kBk../....kBk.../....kBk.../....kkk...", "kB", p(0xff24160d, 0xff9c6334));
    itemIcons[ITEM_SEEDS] = s("..kk  kk../.kYYk.kYYk/..kk  kk../...kk..kk./..kYYkkYYk/...kk..kk.", "kY", p(0xff2b2210, 0xffa8bd48));
    itemIcons[ITEM_WHEAT] = s("     kkkk /...kkYYYYk/..kYYYYk../.kYYYYk.../.kYYk...../kBBk....../kk........", "kYB", p(0xff2e210b, 0xfff0c443, 0xffb3882b));
    itemIcons[ITEM_BREAD] = s("..kkkkkk../.kLLLLLLk./kLLBBBBLLk/kBBBBBBBBk/.kkkkkkkk.", "kLB", p(0xff2e1a0b, 0xffe8ae58, 0xffbf7a2c));
    itemIcons[ITEM_CARROT] = s("......kk../.....kGGk./...kkOOkk./..kOOOOOk./.kOOOOOk../.kOOkk..../kk        ", "kGO", p(0xff24140a, 0xff499e2d, 0xfff07022));
    itemIcons[ITEM_POTATO] = s("..kkkkkk../.kLLLLLLk./kLLBBLBBBk/kBBBBBBBBk/.kkkkkkkk.", "kLB", p(0xff291c0e, 0xffd9ad6f, 0xffad7d44));
    itemIcons[ITEM_BAKED_POTATO] = s("..kkkkkk../.kYYYYYYk./kYYBBBBYYk/kBBBBBBBBk/.kkkkkkkk.", "kYB", p(0xff291c0e, 0xffffe066, 0xffb57d3b));
    itemIcons[ITEM_BUCKET] = s("..kkkkkk../.kMMMMMMk./kMLLLLMMk./kMMMMMMMk./kMMdddMMk./.kkkkkkk..", "kMLd", p(0xff1a1d24, 0xff8c96a3, 0xffcfd8e6, 0xff545a63));
    itemIcons[ITEM_MILK] = s("..kkkkkk../.kWWWWWWk./kWWWWWWWWk/kMMWWWWMMk/kMMMMMMMMk/.kkkkkkkk.", "kWM", p(0xff1a1d24, 0xfff7f9fc, 0xff8c96a3));
    itemIcons[ITEM_EGG] = s("...kkkk.../..kWWWWk../.kWWWWWWk./.kWWSSWWk./..kSSSSk../...kkkk...", "kWS", p(0xff29231a, 0xfffaf6eb, 0xffdfd4bc));
    itemIcons[ITEM_RAW_MEAT] = s("..kkkkkk../.kRRRRRRk./kRRWWWRRRk/kRRRRRRRRk/.kRRddRRk./..kkkkkk..", "kWRd", p(0xff2b0e10, 0xfff2ece1, 0xffd93b3b, 0xff941e1e));
    itemIcons[ITEM_COOKED_MEAT] = s("..kkkkkk../.kBBBBBBk./kBBLLBBBBk/kBBBBBBBBk/.kBBddBBk./..kkkkkk..", "kBLd", p(0xff241209, 0xff8f4722, 0xffc7783e, 0xff592811));

    itemIcons[ITEM_GAS_FULL] = s("...kkk..../..kRRRk.../.kRRRRRRk./kRRRWWWRRk/kRRRRRRRRk/kRRRRRRRRk/kRRRRRRRRk/.kkkkkkkk.", "kRW", p(0xff1c1212, 0xffd63228, 0xfffff2cc));
    itemIcons[ITEM_GAS_EMPTY] = s("...kkk..../..kMMMk.../.kMMMMMMk./kMMMWWMMMk/kMMMMMMMMk/kMMMMMMMMk/kMMMMMMMMk/.kkkkkkkk.", "kMW", p(0xff1c1f24, 0xff7d8794, 0xffdce3eb));
    itemIcons[ITEM_STORAGE_BOX] = s("..kkkkkk../.kYYYYYYk./kYYBBBYYk/kYYBBBYYk/kYYYYYYYYk/.kkkkkkkk.", "kYB", p(0xff211409, 0xffe6b35a, 0xff664220));
    itemIcons[ITEM_FLOODLIGHT] = floodlightBmp;
    itemIcons[ITEM_SCANNER] = s("...kk...../..kMMk..../..kMMk..../.kMMMMMMk./kMYYYYYYMk/kMMMMMMMMk/kMMWWWWMMk/.kkkkkkkk.", "kMYW", p(0xff141820, 0xff4d586b, 0xff5eff82, 0xff9ec8f5));

    int[] pPal = p(0xff1c1816, 0xff7c4b2a, 0xff5b351c, 0xffe8b78f, 0xff1f1f24, 0xff326fc4, 0xff224e8f, 0xff2e3440, 0xff543622);
    playerRight[0] = s("    kkkkkk    /...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../..kSSSSSSSSk.../  kkSSSSkk   /.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../...kPPPPPPk.../...kPPkkPPk.../...kPP  PPk.../...kRR  RRk.../  kkk  kkk...", "kHhSKBbPR", pPal);
    playerRight[1] = s("              /    kkkkkk    /...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../..kSSSSSSSSk.../  kkSSSSkk   /.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../...kPPPPPPk.../..kPPk  kPPk../..kRRk  kRRk../..kkk    kkk..", "kHhSKBbPR", pPal);
    playerLeft[0] = flip(playerRight[0]); playerLeft[1] = flip(playerRight[1]);

    int[][] npcColors = {
        p(0xff1a1816, 0xff4f3b28, 0xff382718, 0xffe0b38c, 0xff1f2420, 0xff2e5938, 0xff1e3d25, 0xff262c28, 0xff3b291c),
        p(0xff1a1816, 0xff222226, 0xff17171a, 0xffe8ba94, 0xff1f2126, 0xff8c3b2e, 0xff66251c, 0xff2a2d36, 0xff261b14),
        p(0xff1a1816, 0xff6e5436, 0xff523c24, 0xffe2b58d, 0xff1f241a, 0xff4c783c, 0xff345427, 0xff383d34, 0xff453221),
        p(0xff1a1816, 0xff7a756e, 0xff59544c, 0xffdab28c, 0xff222120, 0xff5a4e3c, 0xff3d3426, 0xff2b2825, 0xff423120),
        p(0xff1a1816, 0xff211f24, 0xff17151a, 0xffdeb592, 0xff24211a, 0xffc4732b, 0xff8c4d16, 0xff2e2d33, 0xff2b1e16),
        p(0xff1a1816, 0xff36291e, 0xff261c14, 0xffdeb592, 0xff1e2226, 0xff3d6b8c, 0xff264861, 0xff2b3038, 0xff241d18),
        p(0xff1a1816, 0xff45382a, 0xff2f251a, 0xffe0b38a, 0xff1f2422, 0xff4b614d, 0xff304232, 0xff2d3330, 0xff291d14),
        p(0xff1a1816, 0xff4f4c47, 0xff363430, 0xffe2b894, 0xff202428, 0xff3a8cb8, 0xff245f80, 0xff262b30, 0xff292019),
        p(0xff1a1816, 0xff29231f, 0xff1c1714, 0xffe4ba98, 0xff1c1b21, 0xff3b3647, 0xff262230, 0xff24222b, 0xff291f1a),
        p(0xff1a1816, 0xff3d2e24, 0xff291d16, 0xffe2b792, 0xff1c2126, 0xfff0f6fc, 0xffb8c8d9, 0xff292d33, 0xff33261d),
        p(0xff1a1816, 0xff8c877e, 0xff666157, 0xffd6b08e, 0xff21201f, 0xff4d5448, 0xff343a30, 0xff2b2d29, 0xff3b2e22)
    };

    for (int k = 0; k < 11; k++) {
      npcRight[k][0] = s("    kkkkkk    /...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../..kSSSSSSSSk.../  kkSSSSkk   /.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../...kPPPPPPk.../...kPPkkPPk.../...kPP  PPk.../...kRR  RRk.../  kkk  kkk...", "kHhSKBbPR", npcColors[k]);
      npcRight[k][1] = s("              /    kkkkkk    /...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../..kSSSSSSSSk.../  kkSSSSkk   /.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../...kPPPPPPk.../..kPPk  kPPk../..kRRk  kRRk../..kkk    kkk..", "kHhSKBbPR", npcColors[k]);
      npcLeft[k][0] = flip(npcRight[k][0]);
      npcLeft[k][1] = flip(npcRight[k][1]);
    }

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
