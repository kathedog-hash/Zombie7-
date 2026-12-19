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
  private static final float VIRTUAL_HEIGHT = 320f;
  private static final float GRID_SIZE = 16f;
  private static final float SWING_DURATION = 0.22f;

  private static final String[] ZOMBIE_MODES = {"Peaceful (Ignore)", "Slow Classic", "Relentless Hunt"};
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
  private static final int ST_WOOD = 0, ST_STONE = 1, ST_GATE = 2, ST_FIRE = 3, ST_SPIKE = 4, ST_TOWER = 5, ST_COLLECTOR = 6, ST_CHEST = 7, ST_BED = 8;
  private static final int AN_DEER = 0, AN_RABBIT = 1, AN_FOX = 2, AN_CHICKEN = 3, AN_COW = 4, AN_PIG = 5;
  private static final int ANIMAL_TYPE_COUNT = 6;
  private static final int[] COST_W = {2, 0, 3, 4, 2, 8, 3, 4, 6};
  private static final int[] COST_S = {0, 2, 1, 2, 1, 6, 2, 0, 0};
  private static final String[] ST_NAMES = {"Wood Wall", "Stone Wall", "Player Gate", "Campfire", "Spike Trap", "Watchtower", "Rain Collector", "Storage Chest", "Wooden Bed"};
  private static final String[] TRACK_NAMES = {
      "1. Slow Campfire", "2. Hollow Wind", "3. Quiet Rain", "4. Dead Signal",
      "5. Autumn Porch", "6. Frozen Midnight", "7. Empty Highway", "8. Haven Lullaby"
  };
  private static final int[] WAYPOINT_COLORS = {0xffffd859, 0xff5eff82, 0xff5cb5ff, 0xffff66aa, 0xffff8844, 0xffb47aff};

  private static final int INV_COLS = 8, INV_ROWS = 4, INV_SLOTS = INV_COLS * INV_ROWS;
  public static final int ITEM_WOOD = 0, ITEM_STONE = 1, ITEM_RAGS = 2, ITEM_BANDAGE = 3, ITEM_ALCOHOL = 4;
  public static final int ITEM_ANTIBIOTICS = 5, ITEM_SPLINT = 6, ITEM_BERRIES = 7, ITEM_RATION = 8, ITEM_WATER = 9;
  public static final int ITEM_BATTERY = 10, ITEM_SCRAP = 11, ITEM_FLASHLIGHT = 12, ITEM_SPEAR = 13, ITEM_SLEDGE = 14;
  public static final int ITEM_PISTOL = 15, ITEM_AMMO = 16, ITEM_REPAIRKIT = 17, ITEM_BACKPACK = 18;
  public static final int ITEM_SAPLING = 19, ITEM_ROD = 20, ITEM_RAW_FISH = 21, ITEM_COOKED_FISH = 22;
  public static final int ITEM_HOE = 23, ITEM_SEEDS = 24, ITEM_WHEAT = 25, ITEM_BREAD = 26;
  public static final int ITEM_CARROT = 27, ITEM_POTATO = 28, ITEM_BAKED_POTATO = 29;
  public static final int ITEM_BUCKET = 30, ITEM_MILK = 31, ITEM_EGG = 32, ITEM_RAW_MEAT = 33, ITEM_COOKED_MEAT = 34;
  public static final int ITEM_GAS_FULL = 35, ITEM_STORAGE_BOX = 36;
  public static final int ITEM_CASH = 37, ITEM_EMPTY_BOTTLE = 38, ITEM_MEDKIT = 39;
  public static final int ITEM_GUN_REVOLVER = 40, ITEM_GUN_SAWEDOFF = 41, ITEM_GUN_BOLT = 42, ITEM_GUN_SMG = 43, ITEM_GUN_CARBINE = 44;
  public static final int ITEM_GUN_POCKET380 = 45, ITEM_GUN_PATROL9 = 46, ITEM_GUN_COMBAT = 47, ITEM_GUN_PUMP = 48, ITEM_GUN_HUNTING = 49;
  public static final int ITEM_GUN_POLICE = 50, ITEM_GUN_ASSAULT = 51, ITEM_GUN_BATTLE = 52, ITEM_GUN_SNIPER = 53, ITEM_GUN_RAILGUN = 54;
  public static final int ITEM_GAS_EMPTY = 55;
  public static final int ITEM_COUNT = 56;

  private static final String[] ITEM_NAMES = {
      "Wood", "Stone", "Ripped Rags", "Sterile Bandage", "Alcohol Wipes",
      "Antibiotics", "Wooden Splint", "Wild Berries", "Field Ration", "Water Bottle",
      "Battery", "Scrap Metal", "Flashlight", "Wooden Spear", "Heavy Sledge",
      "Handmade Pistol", "9mm Ammo", "Car Repair Kit", "Canvas Pack",
      "Tree Sapling", "Fishing Rod", "Raw Fish", "Cooked Fish",
      "Wooden Hoe", "Wheat Seeds", "Wheat", "Fresh Bread",
      "Carrot", "Potato", "Baked Potato",
      "Metal Bucket", "Fresh Milk", "Chicken Egg", "Raw Meat", "Cooked Meat",
      "Full Gas Can", "Storage Box",
      "Cash", "Empty Bottle", "Field Medkit",
      "Rust Revolver", "Sawed-Off", "Bolt Rifle", "Tactical SMG", "Marksman Carbine",
      "Pocket .380", "Patrol 9mm", "Combat Pistol", "Pump Shotgun", "Hunting Rifle",
      "Police Carbine", "Assault Rifle", "Battle Rifle", "Precision Sniper", "Pulse Railgun",
      "Empty Gas Can"
  };
  private static final String[] ITEM_DESCS = {
      "Building & crafting material", "Sturdy building material",
      "Used to craft Field Medkits", "Safely stops bleeding & heals",
      "Disinfects wounds & cures early infection", "Cures advanced infection",
      "Fixes broken leg & restores run speed", "Restores +18 Hunger, +5 Thirst",
      "Restores +35 Hunger, +20 Thirst", "Restores +40 Thirst & leaves Empty Bottle",
      "Recharges flashlight (+55%)", "Salvaged metal from trash/wrecks",
      "Equippable light source [L]", "Long-reach wooden poke weapon",
      "Slow, high-damage stone crusher", "Crafted firearm (3 DMG). [G] to switch",
      "Ammunition for all firearms", "Repairs abandoned broken cars", "Increases max carry weight by +8kg",
      "Hold & tap/Space on grass to grow a tree", "Hold near lake & cast to catch fish",
      "Cook at Campfire for +40 Hunger", "Restores +40 Hunger & +8 HP",
      "Hold & tap/Space on grass to till farmland", "Hold to lure Chickens or plant farmland",
      "Hold to lure Cows/Deer, or bake Bread", "Restores +38 Hunger",
      "Eat (+16 Hunger), plant, or lure Pigs", "Plant on farmland or bake at Campfire",
      "Restores +35 Hunger", "Hold & use on a Cow to collect Milk",
      "Restores +30 Thirst, +10 Hunger & cures Inf", "Restores +18 Hunger",
      "Cook at Campfire for +55 Hunger", "Restores +55 Hunger & +10 HP",
      "Refuels a working car (+100% fuel)", "Use near a working car to expand trunk",
      "Unlimited currency (1 slot). Spend at settlements", "Fill at a lake or collector [E]",
      "Stops bleed, cures infection & heals +45 HP",
      "Found Gun • 5 DMG, crisp cylinder", "Found Gun • 3x4 pellets close burst",
      "Found Gun • 10 DMG long rifle", "Found Gun • 5 DMG rapid SMG",
      "Found Gun • 9 DMG accurate carbine",
      "Shop Gun • 3 DMG compact sidearm", "Shop Gun • 5 DMG reliable 9mm",
      "Shop Gun • 7 DMG heavy pistol", "Shop Gun • 4x5 pellets buckshot",
      "Shop Gun • 13 DMG scoped rifle", "Shop Gun • 8 DMG fast carbine",
      "Shop Gun • 10 DMG full-auto rifle", "Shop Gun • 14 DMG heavy 7.62",
      "Shop Gun • 26 DMG extreme range", "Shop Gun • 36 DMG armor-piercing",
      "Fill at a city Gas Station pump [E]"
  };
  private static final float[] ITEM_WEIGHTS = {
      1.2f, 1.8f, 0.15f, 0.20f, 0.15f,
      0.10f, 0.60f, 0.20f, 0.50f, 0.45f,
      0.25f, 0.85f, 0.40f, 1.40f, 3.20f,
      1.60f, 0.10f, 2.50f, 0.50f,
      0.30f, 0.90f, 0.50f, 0.45f,
      1.00f, 0.05f, 0.15f, 0.35f,
      0.20f, 0.25f, 0.25f,
      0.80f, 0.70f, 0.15f, 0.60f, 0.50f,
      2.20f, 1.80f,
      0.00f, 0.10f, 0.35f,
      1.50f, 2.00f, 2.60f, 2.10f, 2.40f,
      1.10f, 1.30f, 1.50f, 2.50f, 2.80f,
      2.40f, 2.80f, 3.10f, 3.40f, 3.80f,
      0.60f
  };
  private static final int[] ITEM_MAX_STACK = {
      9999, 9999, 9999, 9999, 9999, 9999, 9999, 9999, 9999, 9999, 9999, 9999, 1, 1, 1, 1, 9999, 9999, 9999,
      9999, 1, 9999, 9999, 1, 9999, 9999, 9999, 9999, 9999, 9999, 1, 9999, 9999, 9999, 9999,
      9999, 9999,
      Integer.MAX_VALUE, 9999, 9999,
      1, 1, 1, 1, 1,
      1, 1, 1, 1, 1, 1, 1, 1, 1, 1,
      9999
  };
  private static final int[] ITEM_SELL_PRICE = {
      4, 5, 3, 18, 15,
      30, 12, 6, 22, 12,
      25, 10, 45, 15, 35,
      75, 4, 85, 60,
      5, 30, 10, 18,
      20, 4, 8, 22,
      7, 7, 15,
      25, 20, 6, 12, 22,
      65, 55,
      0, 3, 25,
      120, 220, 340, 480, 650,
      90, 160, 240, 350, 475,
      650, 875, 1150, 1500, 2100,
      12
  };
  private static final int[] SHOP_GUN_ITEMS = {
      ITEM_GUN_POCKET380, ITEM_GUN_PATROL9, ITEM_GUN_COMBAT, ITEM_GUN_PUMP, ITEM_GUN_HUNTING,
      ITEM_GUN_POLICE, ITEM_GUN_ASSAULT, ITEM_GUN_BATTLE, ITEM_GUN_SNIPER, ITEM_GUN_RAILGUN
  };
  private static final int[] SHOP_GUN_PRICES = {
      180, 320, 480, 700, 950, 1300, 1750, 2300, 3000, 4200
  };
  private static final String[] JOB_TITLES = {
      "Clear 5 Zombies", "Deliver 8 Wood", "Deliver 6 Stone",
      "Deliver 5 Scrap", "Deliver 4 Raw Meat", "Eliminate 2 Raiders"
  };
  private static final int[] JOB_REWARDS = { 90, 65, 75, 95, 110, 240 };

  private static final int WEP_BAT = 0, WEP_SPEAR = 1, WEP_SLEDGE = 2, WEP_PISTOL = 3;
  private static final int WEP_ROD = 4, WEP_HOE = 5, WEP_BUCKET = 6;
  private static final int WEP_SAPLING = 7, WEP_SEEDS = 8, WEP_WHEAT = 9, WEP_CARROT = 10, WEP_POTATO = 11;
  private static final int WEP_EMPTY_BOTTLE = 12;
  private int currentWeapon = WEP_BAT;
  private int equippedGunItem = ITEM_PISTOL;

  private final SharedPreferences prefs;
  private final GameBuildings buildingManager = new GameBuildings();
  private final GameSettlements settlementManager = new GameSettlements();
  private final GameFactions factionManager = new GameFactions();
  private final HashSet<Long> generatedSectors = new HashSet<>();
  private final HashSet<GameBuildings.Building> lootedBuildings = new HashSet<>();
  private final HashSet<String> lootedBuildingKeys = new HashSet<>();
  private final HashSet<String> playerLootedBuildingKeys = new HashSet<>();
  private final HashSet<Long> clearedCities = new HashSet<>();
  private final HashSet<Long> enteredCities = new HashSet<>();
  private final HashMap<Long, Integer> cityZombieKills = new HashMap<>();
  private static final int CITY_CLEAR_TARGET = 20;
  private int nextZombieVisual = 0;
  private float cityClearBannerTimer = 0f;
  private volatile boolean audioMoving = false, audioDriving = false, audioInWoods = false, audioIsDay = true, audioPaused = false;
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
  private final Bitmap[][] zombieRight = new Bitmap[8][2], zombieLeft = new Bitmap[8][2];
  private final Bitmap[][] animalRight = new Bitmap[ANIMAL_TYPE_COUNT][2], animalLeft = new Bitmap[ANIMAL_TYPE_COUNT][2];
  private final Bitmap[] itemIcons = new Bitmap[ITEM_COUNT], collectorBmps = new Bitmap[3];
  private final Bitmap[][] cropBmps = new Bitmap[3][4];
  private Bitmap farmlandDryBmp, farmlandWetBmp, bobberBmp;

  private Bitmap sidewalkBmp, ruinWallBmp, rubbleBmp, wreckedCarBmp, workingCarBmp, trashCanBmp, streetlampBmp, pebblePatchBmp, lilyPadBmp;
  private Bitmap abandonedTankBmp, policeCarBmp, barricadeBmp, barrelBmp, coneBmp, milCrateBmp;
  private Bitmap pineTreeBmp, oakTreeBmp, snowPineBmp, logBmp, rockBmp, snowRockBmp, cactusBmp, chestBmp, bedBmp;
  private Bitmap pondFullBmp, pondDryBmp, berryBushRipeBmp, berryBushBareBmp;
  private Bitmap woodWallBmp, stoneWallBmp, gateClosedBmp, gateOpenBmp, spikeTrapBmp, towerBmp;
  private Bitmap iconHeart, iconHunger, iconThirst, iconStamina, iconGear;
  private Bitmap moodleBleed, moodleInfect, moodleExhaust, moodleCold, moodleFracture, moodleEncumb;

  private Bitmap lightBmp, radialGlowBmp, coneGlowBmp;
  private Canvas lightCanvas;
  private int lightBmpW = 0, lightBmpH = 0;

  private volatile int gameState = STATE_MENU;
  private float menuPanTime = 0f, px = 0f, py = 0f, cameraX = 0f, cameraY = 0f;
  private float camLeadX = 0f, camLeadY = 0f;
  private final ArrayList<GameBuildings.Building> visibleBuildings = new ArrayList<>();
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
  private int craftPage = 0, shopTab = 0;
  private int activeJobId = -1, activeJobProgress = 0;
  private boolean chestLastFocusedChest = true;
  private Structure openChestStructure = null;
  private Car openTrunkCar = null;
  private boolean hasSavedRun = false;

  private String playerName = "Survivor";
  private float bedSpawnX = 0f, bedSpawnY = 0f;
  private boolean hasBedSpawn = false;
  private int treesChoppedForSapling = 0;

  private float mapCamX = 0f, mapCamY = 0f, mapRange = 950f;
  private boolean mapDragging = false;
  private float mapDragLastX = 0f, mapDragLastY = 0f;

  private final RectF playBtnRect = new RectF(), continueBtnRect = new RectF(), restartBtnRect = new RectF(), respawnBedBtnRect = new RectF(), settingsBtnRect = new RectF();
  private final RectF shootBtnRect = new RectF();
  private boolean isShootingButtonHeld = false;
  private int shootPointerId = -1;
  private final RectF lightBtnRect = new RectF(), bagBtnRect = new RectF(), buildBtnRect = new RectF(), demolishBtnRect = new RectF(), craftBtnRect = new RectF();
  private final RectF gunBtnRect = new RectF(), carBtnRect = new RectF(), trunkBtnRect = new RectF(), chargeCarBtnRect = new RectF(), minimapRect = new RectF(), hintRect = new RectF();
  private final RectF quickHealRect = new RectF(), quickEatRect = new RectF(), quickDrinkRect = new RectF();
  private final RectF compFollowRect = new RectF(), compGearRect = new RectF(), compTalkRect = new RectF();
  private final RectF mapCenterRect = new RectF(), mapZoomInRect = new RectF(), mapZoomOutRect = new RectF();
  private final RectF mapAddWpHereRect = new RectF(), mapAddWpPinRect = new RectF(), mapDelWpRect = new RectF();
  private final RectF[] dlgBtnRects = {new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
  private final RectF[] tradeOfferRects = {new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
  private final RectF[] shopTabRects = {new RectF(), new RectF(), new RectF(), new RectF()};
  private final RectF[] shopGunRects = {
      new RectF(), new RectF(), new RectF(), new RectF(), new RectF(),
      new RectF(), new RectF(), new RectF(), new RectF(), new RectF()
  };
  private final RectF shopSellOneRect = new RectF(), shopSellAllRect = new RectF();
  private final RectF[] shopJobRects = {new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
  private final RectF[] shopSupplyRects = {new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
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
  private final RectF chestStoreStackRect = new RectF(), chestTakeStackRect = new RectF();

  private final RectF tmpR1 = new RectF(), tmpR2 = new RectF(), tmpR3 = new RectF(), arcRect = new RectF();
  private final Rect srcGlowRect = new Rect(0, 0, 128, 128), srcConeRect = new Rect(0, 0, 128, 128);

  private int movePointerId = -1, aimPointerId = -1;
  private float joyX = 0f, joyY = 0f, joyOriginX = 0f, joyOriginY = 0f;
  private float aimOriginX = 0f, aimOriginY = 0f, aimStickX = 0f, aimStickY = 0f;
  private boolean touchMoving = false, touchAiming = false, moving = false, mouseFiring = false;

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
  private float maxWeight = 99999.0f;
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
  private Jeep startJeep = null;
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
  private final HashSet<Long> brokenRubble = new HashSet<>();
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
    float x, y, speed = 0f, fuel = 100f;
     boolean working, isJeep = false;
     InvSlot[] trunkSlots = new InvSlot[INV_SLOTS];
    Car(float x, float y, boolean working) {
      this.x = x; this.y = y; this.working = working;
      for (int i = 0; i < INV_SLOTS; i++) trunkSlots[i] = new InvSlot();
    }
  }
  public static class Jeep {
    private static final String[] ROWS = {
        "..KKKKKKKKKK..",
        ".KYYGggggGYYK.",
        ".KGGGggggGGGK.",
        "BKGGDDDDDDGGKB",
        "BBKGggSSggGKBB",
        "BBKGgSSSSgGKBB",
        "BBKGggSSggGKBB",
        "BKGGDDDDDDGGKB",
        ".KWWWWWWWWWWK.",
        ".KWWWWWWWWWWK.",
        ".KGGGGGGGGGGK.",
        ".KGDDGGGGDDGK.",
        ".KGDDGGGGDDGK.",
        ".KGGGGGGGGGGK.",
        ".KGDDGGGGDDGK.",
        ".KGDDGGGGDDGK.",
        ".KGGGGGGGGGGK.",
        "BBKTTTTTTTTKBB",
        "BBKTDDTTDDTKBB",
        "BBKTTTTTTTTKBB",
        "BBKTDDTTDDTKBB",
        "BBKTTTTTTTTKBB",
        ".KGGGGGGGGGGK.",
        ".KRRGGGGGGRRK.",
        ".KKKKKKKKKKKK."
    };

    public float x, y, angle, vx, vy;
    public boolean onRoad = true;
    public boolean up, down, left, right;

    private final Bitmap sprite;
    private final Paint spritePaint = new Paint();
    private final Paint shadowPaint = new Paint();
    private final RectF shadowRect = new RectF(-26, -42, 26, 42);

    public Jeep(float startX, float startY) {
      x = startX;
      y = startY;
      sprite = buildSprite();
      spritePaint.setFilterBitmap(false);
      spritePaint.setAntiAlias(false);
      shadowPaint.setColor(android.graphics.Color.argb(90, 0, 0, 0));
      shadowPaint.setAntiAlias(true);
    }

    private static int colorFor(char c) {
      switch (c) {
        case 'K': return android.graphics.Color.parseColor("#1B1F14");
        case 'G': return android.graphics.Color.parseColor("#5A6B32");
        case 'g': return android.graphics.Color.parseColor("#6F8340");
        case 'D': return android.graphics.Color.parseColor("#435022");
        case 'W': return android.graphics.Color.parseColor("#7FB4C8");
        case 'B': return android.graphics.Color.parseColor("#111111");
        case 'T': return android.graphics.Color.parseColor("#8A7A4A");
        case 'Y': return android.graphics.Color.parseColor("#FFF3A0");
        case 'R': return android.graphics.Color.parseColor("#D23A2A");
        case 'S': return android.graphics.Color.parseColor("#E8E8D0");
        default:  return android.graphics.Color.TRANSPARENT;
      }
    }

    private static Bitmap buildSprite() {
      int w = ROWS[0].length(), h = ROWS.length;
      Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
      for (int j = 0; j < h; j++)
        for (int i = 0; i < w; i++)
          bmp.setPixel(i, j, colorFor(ROWS[j].charAt(i)));
      return bmp;
    }

    public float update(float dt) {
      float thr = (up ? 1 : 0) - (down ? 1 : 0);
      float steer = (right ? 1 : 0) - (left ? 1 : 0);

      float fx = (float) Math.sin(angle), fy = (float) -Math.cos(angle);
      float rx = (float) Math.cos(angle), ry = (float) Math.sin(angle);
      float vf = vx * fx + vy * fy;
      float vr = vx * rx + vy * ry;

      if (thr > 0) vf += 240f * dt;
      else if (thr < 0) vf -= (vf > 0 ? 460f : 150f) * dt;
      vf -= vf * (onRoad ? 0.9f : 1.9f) * dt;
      vf = Math.max(-110f, Math.min(vf, onRoad ? 300f : 210f));
      vr *= (float) Math.exp(-5f * dt);

      angle += steer * 2.3f * dt * Math.min(1f, Math.abs(vf) / 70f) * (vf >= 0 ? 1 : -1);

      fx = (float) Math.sin(angle); fy = (float) -Math.cos(angle);
      rx = (float) Math.cos(angle); ry = (float) Math.sin(angle);
      vx = fx * vf + rx * vr;
      vy = fy * vf + ry * vr;
      x += vx * dt;
      y += vy * dt;
      return vf;
    }

    public void draw(Canvas canvas, float scale) {
      float deg = (float) Math.toDegrees(angle);

      canvas.save();
      canvas.translate(x + 4 * scale / 3f, y + 6 * scale / 3f);
      canvas.rotate(deg);
      canvas.scale(scale / 3f, scale / 3f);
      canvas.drawOval(shadowRect, shadowPaint);
      canvas.restore();

      canvas.save();
      canvas.translate(x, y);
      canvas.rotate(deg);
      canvas.scale(scale, scale);
      canvas.drawBitmap(sprite, -sprite.getWidth() / 2f, -sprite.getHeight() / 2f, spritePaint);
      canvas.restore();
    }
  }

  private static class TrashCan {
    float x, y;
    boolean searched = false;
    TrashCan(float x, float y) { this.x = x; this.y = y; }
  }

  private static class Bullet {
    float x, y, vx, vy, life;
    int dmg;
    Bullet(float x, float y, float vx, float vy, float life, int dmg) {
      this.x = x; this.y = y; this.vx = vx; this.vy = vy; this.life = life; this.dmg = dmg;
    }
  }

  private static class Zombie {
    float x, y, vx, vy, speed, attackCooldown, spikeCooldown, hitFlash, animOffset, wanderTimer, wx, wy;
    float lungeTimer = 0f, recoveryTimer = 0f;
    boolean isSprinting = false, aggroed = false;
    int variant, visualIndex, hp, damage;
    boolean alive = true, facingRight = true;
    Zombie(float x, float y, int v, int vis, float anim) {
      this.visualIndex = vis;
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
    float x, y, life = 60f, pickupDelay;
    int type, count;
    ItemDrop(float x, float y, int t, int c, float delay) { this.x = x; this.y = y; this.type = t; this.count = c; this.pickupDelay = delay; }
  }
  private static class Pond { float x, y, refillTimer; int sipsLeft = 3; Pond(float x, float y) { this.x = x; this.y = y; } }
  private static class BerryBush { float x, y, regrowTimer; boolean ripe = true; BerryBush(float x, float y) { this.x = x; this.y = y; } }
  private static class TowerBolt { float x, y, vx, vy, life = 0.8f; TowerBolt(float x, float y, float vx, float vy) { this.x = x; this.y = y; this.vx = vx; this.vy = vy; } }
  private static class Structure {
    int gx, gy, type;
    float fireTimer = 0.5f, waterLevel = 0f;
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
    return 99999.0f;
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
      root.put("equippedGunItem", equippedGunItem);
      root.put("activeJobId", activeJobId);
      root.put("activeJobProgress", activeJobProgress);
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

      JSONArray stArr = new JSONArray();
      for (Structure st : structures.values()) {
        JSONObject o = new JSONObject();
        o.put("gx", st.gx); o.put("gy", st.gy); o.put("type", st.type);
        o.put("wl", st.waterLevel);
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
        o.put("x", c.x); o.put("y", c.y); o.put("w", c.working); o.put("f", c.fuel); o.put("j", c.isJeep);
        if (c.trunkSlots != null) {
          JSONArray trArr = new JSONArray();
          for (int i = 0; i < INV_SLOTS; i++) {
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
      JSONArray plbArr = new JSONArray();
      for (String k : playerLootedBuildingKeys) plbArr.put(k);
      root.put("playerLooted", plbArr);

      JSONArray ccArr = new JSONArray();
      for (Long ck : clearedCities) ccArr.put(ck);
      root.put("clearedCities", ccArr);

      JSONArray ckaArr = new JSONArray();
      for (Map.Entry<Long, Integer> en : cityZombieKills.entrySet()) {
        JSONObject o = new JSONObject();
        o.put("k", en.getKey()); o.put("v", en.getValue());
        ckaArr.put(o);
      }
      root.put("cityKills", ckaArr);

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
      maxWeight = (float) root.optDouble("maxWeight", 22.0);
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
      equippedGunItem = root.optInt("equippedGunItem", ITEM_PISTOL);
      activeJobId = root.optInt("activeJobId", -1);
      activeJobProgress = root.optInt("activeJobProgress", 0);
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

      structures.clear();
      JSONArray stArr = root.optJSONArray("structures");
      if (stArr != null) {
        for (int i = 0; i < stArr.length(); i++) {
          JSONObject o = stArr.getJSONObject(i);
          Structure st = new Structure(o.getInt("gx"), o.getInt("gy"), o.getInt("type"));
          st.waterLevel = (float) o.optDouble("wl", 0.0);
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
    o.optInt("t", GameFactions.TYPE_RAIDER), random, false);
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
      JSONArray plbArr = root.optJSONArray("playerLooted");
      playerLootedBuildingKeys.clear();
      if (plbArr != null) {
        for (int i = 0; i < plbArr.length(); i++) playerLootedBuildingKeys.add(plbArr.getString(i));
      }

      JSONArray ccArr = root.optJSONArray("clearedCities");
      clearedCities.clear();
      if (ccArr != null) {
        for (int i = 0; i < ccArr.length(); i++) clearedCities.add(ccArr.getLong(i));
      }

      JSONArray ckaArr = root.optJSONArray("cityKills");
      cityZombieKills.clear();
      if (ckaArr != null) {
        for (int i = 0; i < ckaArr.length(); i++) {
          JSONObject o = ckaArr.getJSONObject(i);
          cityZombieKills.put(o.getLong("k"), o.getInt("v"));
        }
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
        if (lootedBuildingKeys.contains(bk)) {
          lootedBuildings.add(b);
        } else if (GameBuildings.isCabin(b.type, b.biome, b.name) || b.type == GameBuildings.TYPE_GAS_STATION) {
          lootedBuildings.add(b);
          lootedBuildingKeys.add(bk);
          spawnBuildingLootChest(b);
        }
      }

      JSONArray carArr = root.optJSONArray("cars");
      if (carArr != null && carArr.length() > 0) {
        cars.clear();
        for (int i = 0; i < carArr.length(); i++) {
          JSONObject o = carArr.getJSONObject(i);
          Car c = new Car((float) o.getDouble("x"), (float) o.getDouble("y"), o.optBoolean("w", false));
          c.fuel = (float) o.optDouble("f", 100.0);
          c.isJeep = o.optBoolean("j", i == 0);
          if (c.isJeep) {
            startJeep = new Jeep(c.x, c.y);
            startJeep.angle = (float) (Math.PI / 2.0);
          }
          JSONArray trArr = o.optJSONArray("trunk");
          if (trArr != null && c.trunkSlots != null) {
            for (int j = 0; j < INV_SLOTS && j < trArr.length(); j++) {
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
    isShootingButtonHeld = false;
    shootPointerId = -1;
    kbUp = kbDown = kbLeft = kbRight = kbShift = false;    
    touchMoving = false;
    touchAiming = false;
    mouseFiring = false;
    moving = false;
    movePointerId = -1;
    aimPointerId = -1;
    joyX = joyY = 0f;
    aimStickX = aimStickY = 0f;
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
      if (x >= b.x - pad && x <= b.x + b.w + pad && y >= b.y - pad && y <= b.y + b.h + pad) return true;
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

  private boolean addBuildingIfDry(float bx, float by, float bw, float bh, int type, int bBiome, String name) {
    GameBuildings.Building b = new GameBuildings.Building(bx, by, bw, bh, type, bBiome, name);
    boolean cabin = GameBuildings.isCabin(type, bBiome, name);
    if (isInsideAnySafeZone(b.x + b.w / 2f, b.y + b.h / 2f, Math.max(b.w, b.h) / 2f + 24f)) return false;

    float pad = cabin ? 48f : 6f;
    int gx0 = (int) Math.floor((b.x - pad) / GRID_SIZE), gx1 = (int) Math.floor((b.x + b.w + pad) / GRID_SIZE);
    int gy0 = (int) Math.floor((b.y - pad) / GRID_SIZE), gy1 = (int) Math.floor((b.y + b.h + pad) / GRID_SIZE);
    for (int gx = gx0; gx <= gx1; gx++) {
      for (int gy = gy0; gy <= gy1; gy++) {
        if (isHighwayTile(gx, gy)) return false;
      }
    }
    if (overlapsLakeRect(b.x, b.y, b.w, b.h)) return false;

    for (GameBuildings.Building ex : buildingManager.buildings) {
      float gap = (cabin || GameBuildings.isCabin(ex.type, ex.biome, ex.name)) ? 260f : 16f;
      if (b.x + b.w + gap > ex.x && b.x - gap < ex.x + ex.w && b.y + b.h + gap > ex.y && b.y - gap < ex.y + ex.h) {
        return false;
      }
    }

    buildingManager.buildings.add(b);
    String bKey = buildingKey(b);
    if (lootedBuildingKeys.contains(bKey)) {
      lootedBuildings.add(b);
    } else {
      lootedBuildingKeys.add(bKey);
      lootedBuildings.add(b);
      spawnBuildingLootChest(b);
    }
    return true;
  }

 private void spawnBuildingLootChest(GameBuildings.Building b) {
    boolean isCabin = GameBuildings.isCabin(b.type, b.biome, b.name);
   float[][] spots = isCabin
        ? (b.w >= 120f
            ? new float[][]{
                {b.x + b.w * 0.24f, b.y + b.h * 0.72f},
                {b.x + b.w * 0.24f, b.y + b.h * 0.24f},
                {b.x + b.w * 0.74f, b.y + b.h * 0.24f},
                {b.x + b.w * 0.74f, b.y + b.h * 0.72f}
              }
            : new float[][]{
                {b.x + b.w * 0.24f, b.y + b.h * 0.72f},
                {b.x + b.w * 0.24f, b.y + b.h * 0.24f},
                {b.x + b.w * 0.74f, b.y + b.h * 0.24f}
              })
        : new float[][]{
            {b.x + b.w * 0.26f, b.y + 22f},
            {b.x + b.w * 0.74f, b.y + 22f}
          };

    for (int cIdx = 0; cIdx < spots.length; cIdx++) {
      int gx = (int) Math.floor(spots[cIdx][0] / GRID_SIZE);
      int gy = (int) Math.floor(spots[cIdx][1] / GRID_SIZE);
      long sKey = gridKey(gx, gy);
      if (structures.containsKey(sKey)) continue;

      Structure chest = new Structure(gx, gy, ST_CHEST);
      Random rng = new Random(((long) Math.round(b.x) * 73856093L) ^ ((long) Math.round(b.y) * 19349663L) ^ (cIdx * 83492791L) ^ 0x5bd1e995L);

      boolean isGas = (b.type == GameBuildings.TYPE_GAS_STATION);
      boolean isCity = (b.biome == GameBuildings.BIOME_CITY);
      boolean isMed = (b.type == GameBuildings.TYPE_CLINIC || b.type == GameBuildings.TYPE_PHARMACY);
      boolean isHardware = (b.type == GameBuildings.TYPE_HARDWARE || b.type == GameBuildings.TYPE_POLICE);
      int[] foundGuns = {ITEM_GUN_REVOLVER, ITEM_GUN_SAWEDOFF, ITEM_GUN_BOLT, ITEM_GUN_SMG, ITEM_GUN_CARBINE};

      if (isCabin) {
        addItemToSlots(chest.chestSlots, ITEM_CASH, 75 + rng.nextInt(135));
      } else if (isGas) {
        addItemToSlots(chest.chestSlots, ITEM_CASH, 25 + rng.nextInt(55));
        if (rng.nextFloat() < 0.75f) addItemToSlots(chest.chestSlots, rng.nextFloat() < 0.55f ? ITEM_GAS_FULL : ITEM_GAS_EMPTY, 1);
      } else if (isCity && rng.nextFloat() < 0.65f) {
        addItemToSlots(chest.chestSlots, ITEM_CASH, (b.type == GameBuildings.TYPE_DINER ? 35 : 20) + rng.nextInt(55));
      } else if (rng.nextFloat() < 0.40f) {
        addItemToSlots(chest.chestSlots, ITEM_CASH, 10 + rng.nextInt(25));
      }

      if (isCabin && rng.nextFloat() < (cIdx == 0 ? 0.45f : 0.25f)) {
        addItemToSlots(chest.chestSlots, foundGuns[rng.nextInt(foundGuns.length)], 1);
      } else if (isCity && rng.nextFloat() < (isHardware ? 0.20f : 0.08f)) {
        addItemToSlots(chest.chestSlots, foundGuns[rng.nextInt(foundGuns.length)], 1);
      }

      float emptyChance = isCabin ? 0.10f : (isGas ? 0.20f : (isMed || isHardware ? 0.30f : 0.35f));
      if (rng.nextFloat() >= emptyChance) {
        int rolls = isCabin ? 2 : 1;
        for (int r = 0; r < rolls; r++) {
          float roll = rng.nextFloat();
          if (isCabin) {
            if (roll < 0.25f) addItemToSlots(chest.chestSlots, ITEM_MEDKIT, 1);
            else if (roll < 0.48f) addItemToSlots(chest.chestSlots, ITEM_WATER, 1);
            else if (roll < 0.70f) addItemToSlots(chest.chestSlots, ITEM_RATION, 1);
            else if (roll < 0.88f) addItemToSlots(chest.chestSlots, ITEM_AMMO, 6 + rng.nextInt(7));
            else addItemToSlots(chest.chestSlots, ITEM_EMPTY_BOTTLE, 2);
          } else if (isGas) {
            if (roll < 0.38f) addItemToSlots(chest.chestSlots, ITEM_RATION, 1);
            else if (roll < 0.70f) addItemToSlots(chest.chestSlots, ITEM_WATER, 1);
            else addItemToSlots(chest.chestSlots, ITEM_GAS_EMPTY, 1);
          } else if (isMed) {
            if (roll < 0.42f) addItemToSlots(chest.chestSlots, ITEM_RAGS, 1 + rng.nextInt(2));
            else if (roll < 0.75f) addItemToSlots(chest.chestSlots, ITEM_MEDKIT, 1);
            else addItemToSlots(chest.chestSlots, ITEM_SPLINT, 1);
          } else if (isHardware) {
            if (roll < 0.32f) addItemToSlots(chest.chestSlots, ITEM_SCRAP, 1 + rng.nextInt(2));
            else if (roll < 0.56f) addItemToSlots(chest.chestSlots, rng.nextBoolean() ? ITEM_WOOD : ITEM_STONE, 2);
            else if (roll < 0.75f) addItemToSlots(chest.chestSlots, ITEM_GAS_EMPTY, 1);
            else if (roll < 0.90f) addItemToSlots(chest.chestSlots, ITEM_AMMO, 4 + rng.nextInt(5));
            else if (roll < 0.96f) addItemToSlots(chest.chestSlots, ITEM_BATTERY, 1);
            else addItemToSlots(chest.chestSlots, ITEM_REPAIRKIT, 1);
          } else {
            if (roll < 0.34f) addItemToSlots(chest.chestSlots, ITEM_RAGS, 1);
            else if (roll < 0.56f) addItemToSlots(chest.chestSlots, ITEM_EMPTY_BOTTLE, 1);
            else if (roll < 0.74f) addItemToSlots(chest.chestSlots, ITEM_SEEDS, 1 + rng.nextInt(2));
            else if (roll < 0.88f) addItemToSlots(chest.chestSlots, ITEM_RATION, 1);
            else addItemToSlots(chest.chestSlots, ITEM_GAS_EMPTY, 1);
          }
        }
      }
      structures.put(sKey, chest);
    }
  }

  private void spawnSectorBuildings(int sx, int sy) {
    float cx = sx * 256f, cy = sy * 256f;
    int bType = getBiome(cx, cy);
    int bBiome = (bType == BIOME_DESERT) ? GameBuildings.BIOME_DESERT
        : (bType == BIOME_SNOW ? GameBuildings.BIOME_SNOW
        : (bType == BIOME_CITY ? GameBuildings.BIOME_CITY : GameBuildings.BIOME_GRASS));

    float bw = 96f, bh = 74f;
    int h = cellHash(sx, sy);
    if (sx == 0 && sy == 0) {
      addBuildingIfDry(120f, -110f, bw, bh, GameBuildings.TYPE_FAMILY_HOUSE, bBiome, "Cottage");
      addBuildingIfDry(-155f, -120f, bw, bh, GameBuildings.TYPE_HARDWARE, bBiome, "Workshop");
      trashCans.add(new TrashCan(65f, -65f));
      trashCans.add(new TrashCan(-75f, -65f));
    } else if (isCitySector(sx, sy)) {
      int rx = floorDiv(sx, 3), ry = floorDiv(sy, 3);
      boolean isGasBlock = ((sx - rx * 3 == 1 && sy - ry * 3 == 1) || ((sx + sy) & 1) == 0);

      addBuildingIfDry(cx - 125f, cy - 105f, bw, bh, GameBuildings.TYPE_HARDWARE, bBiome, "Gun & Armory");
      addBuildingIfDry(cx + 25f,  cy - 105f, bw, bh, GameBuildings.TYPE_PHARMACY, bBiome, "Med Supply");
      if (isGasBlock) {
        addBuildingIfDry(cx - 125f, cy + 25f, 108f, 70f, GameBuildings.TYPE_GAS_STATION, bBiome, "Gas Station");
      } else {
        addBuildingIfDry(cx - 125f, cy + 25f, bw, bh, GameBuildings.TYPE_CLINIC, bBiome, "City Clinic");
      }
      addBuildingIfDry(cx + 25f,  cy + 25f,  bw, bh, GameBuildings.TYPE_DINER,    bBiome, "Bank & Trade");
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
      if (!isInsideAnySafeZone(cx + 50f, cy + 18f, 20f)) cars.add(new Car(cx + 50f, cy + 18f, false));
      if ((h % 5) == 0) addBuildingIfDry(cx - 40f, cy - 30f, bw, bh, GameBuildings.TYPE_DINER, bBiome, "Roadside Haven");
    } else if (bType == BIOME_FOREST && Math.hypot(cx, cy) > 900f && (h % 100) == 0) {
      float forestDensity = fbmNoise(cx * 0.0055f + 11.3f, cy * 0.0055f + 4.7f);
      if (forestDensity > 0.40f) {
        float offX = ((h % 7) - 3) * 20f, offY = (((h >> 4) % 7) - 3) * 20f;
        addBuildingIfDry(cx + offX - 48f, cy + offY - 37f, bw, bh, GameBuildings.TYPE_CABIN, bBiome, "Cabin");
      }
    } else if ((h % 11) == 0) {
      float offX = ((h % 7) - 3) * 20f, offY = (((h >> 4) % 7) - 3) * 20f;
      addBuildingIfDry(cx + offX - 48f, cy + offY - 37f, bw, bh, GameBuildings.TYPE_FAMILY_HOUSE, bBiome, "House");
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
        int space = maxS - s.count;
        int add = Math.min(rem, space);
        if (add > 0) {
          s.count += add;
          rem -= add;
          if (rem <= 0) { syncResources(); return true; }
        }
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

  private boolean addItemToSlots(InvSlot[] slots, int type, int amount) {
    if (slots == null) return false;
    int rem = amount;
    int maxS = ITEM_MAX_STACK[type];
    for (InvSlot s : slots) {
      if (!s.isEmpty() && s.type == type && s.count < maxS) {
        int space = maxS - s.count;
        int add = Math.min(rem, space);
        if (add > 0) {
          s.count += add; rem -= add;
          if (rem <= 0) return true;
        }
      }
    }
    for (InvSlot s : slots) {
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

  private void sortAndMergeSlots(InvSlot[] slots) {
    if (slots == null) return;
    long[] counts = new long[ITEM_COUNT];
    for (InvSlot s : slots) {
      if (!s.isEmpty() && s.type >= 0 && s.type < ITEM_COUNT) counts[s.type] += s.count;
      s.clear();
    }
    int idx = 0;
    for (int t = 0; t < ITEM_COUNT && idx < slots.length; t++) {
      long rem = counts[t];
      while (rem > 0 && idx < slots.length) {
        int put = (int) Math.min(rem, ITEM_MAX_STACK[t]);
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
      itemDrops.add(new ItemDrop(wx, wy, type, count, 1.5f));
      floatingTexts.add(new FloatingText(wx, wy - 12f, "Bag Full!", 0xffff7a7a));
    }
  }

  private int findFirstItemSlot(int type) {
    for (int i = 0; i < INV_SLOTS; i++) if (!inventory[i].isEmpty() && inventory[i].type == type) return i;
    return -1;
  }

  public static boolean isGunItem(int t) {
    return t == ITEM_PISTOL || (t >= ITEM_GUN_REVOLVER && t <= ITEM_GUN_RAILGUN);
  }

  private int getGunDamage(int g) {
    switch (g) {
      case ITEM_GUN_POCKET380: return 3;
      case ITEM_GUN_REVOLVER: case ITEM_GUN_PATROL9: case ITEM_GUN_SMG: return 5;
      case ITEM_GUN_SAWEDOFF: return 3;
      case ITEM_GUN_COMBAT: return 7;
      case ITEM_GUN_PUMP: return 4;
      case ITEM_GUN_POLICE: return 8;
      case ITEM_GUN_CARBINE: return 9;
      case ITEM_GUN_BOLT: case ITEM_GUN_ASSAULT: return 10;
      case ITEM_GUN_HUNTING: return 13;
      case ITEM_GUN_BATTLE: return 14;
      case ITEM_GUN_SNIPER: return 26;
      case ITEM_GUN_RAILGUN: return 36;
      default: return 3;
    }
  }

  private float getGunCooldown(int g) {
    switch (g) {
      case ITEM_GUN_ASSAULT: return 0.12f;
      case ITEM_GUN_SMG: return 0.13f;
      case ITEM_GUN_POLICE: case ITEM_GUN_BATTLE: return 0.15f;
      case ITEM_GUN_COMBAT: return 0.20f;
      case ITEM_GUN_PATROL9: return 0.21f;
      case ITEM_GUN_CARBINE: return 0.22f;
      case ITEM_GUN_POCKET380: return 0.24f;
      case ITEM_GUN_REVOLVER: return 0.34f;
      case ITEM_GUN_RAILGUN: return 0.36f;
      case ITEM_GUN_HUNTING: return 0.50f;
      case ITEM_GUN_SNIPER: return 0.52f;
      case ITEM_GUN_BOLT: return 0.55f;
      case ITEM_GUN_PUMP: return 0.56f;
      case ITEM_GUN_SAWEDOFF: return 0.58f;
      default: return 0.28f;
    }
  }

  private float getGunBulletSpeed(int g) {
    if (g == ITEM_GUN_RAILGUN) return 600f;
    if (g == ITEM_GUN_SNIPER) return 520f;
    if (g == ITEM_GUN_HUNTING || g == ITEM_GUN_BATTLE) return 435f;
    if (g == ITEM_GUN_BOLT || g == ITEM_GUN_ASSAULT) return 405f;
    if (g == ITEM_GUN_CARBINE || g == ITEM_GUN_POLICE) return 375f;
    if (g == ITEM_GUN_PUMP || g == ITEM_GUN_SAWEDOFF) return 280f;
    return 320f;
  }

  private float getGunRangeLife(int g) {
    if (g == ITEM_GUN_RAILGUN) return 1.15f;
    if (g == ITEM_GUN_SNIPER) return 1.05f;
    if (g == ITEM_GUN_HUNTING || g == ITEM_GUN_BOLT) return 0.85f;
    if (g == ITEM_GUN_BATTLE || g == ITEM_GUN_ASSAULT || g == ITEM_GUN_CARBINE) return 0.72f;
    if (g == ITEM_GUN_SAWEDOFF) return 0.34f;
    if (g == ITEM_GUN_PUMP) return 0.40f;
    return 0.58f;
  }

  private int getGunPellets(int g) {
    if (g == ITEM_GUN_SAWEDOFF) return 4;
    if (g == ITEM_GUN_PUMP) return 5;
    return 1;
  }

  private GameBuildings.Building getNearbyGasPump(float x, float y, float radius) {
    for (GameBuildings.Building b : buildingManager.buildings) {
      if (b.type == GameBuildings.TYPE_GAS_STATION && b.fuelReserve > 1f) {
        if (Math.hypot(x - b.getPumpX(), y - b.getPumpY()) <= radius) return b;
      }
    }
    return null;
  }

  private boolean tryFillGasCans() {
    GameBuildings.Building station = getNearbyGasPump(px, py, 32f);
    if (station == null) return false;
    int empty = getItemCount(ITEM_GAS_EMPTY);
    if (empty <= 0) {
      floatingTexts.add(new FloatingText(px, py - 16f, "Need Empty Gas Can (Craft [C])", 0xffffa666));
      return true;
    }
    int canFill = Math.min(empty, (int) (station.fuelReserve / 50f));
    if (canFill <= 0 && station.fuelReserve >= 10f) canFill = 1;
    if (canFill > 0) {
      consumeItem(ITEM_GAS_EMPTY, canFill);
      station.fuelReserve = Math.max(0f, station.fuelReserve - canFill * 50f);
      giveOrDropItem(ITEM_GAS_FULL, canFill, px, py, "+" + canFill + " Full Gas Can" + (canFill > 1 ? "s" : ""), 0xff5eff82);
      return true;
    }
    floatingTexts.add(new FloatingText(px, py - 16f, "Gas Pump Empty!", 0xffff7a7a));
    return true;
  }

  private boolean isNearWaterSource() {
    if (isNearLake(px, py)) return true;
    for (Pond p : ponds) {
      if (p.sipsLeft > 0 && Math.hypot(p.x - px, p.y - py) < 20f) return true;
    }
    for (Structure st : structures.values()) {
      if (st.type == ST_COLLECTOR && st.waterLevel >= 25f) {
        float cx = (st.gx + 0.5f) * GRID_SIZE, cy = (st.gy + 0.5f) * GRID_SIZE;
        if (Math.hypot(cx - px, cy - py) < 26f) return true;
      }
    }
    return false;
  }

  private boolean tryFillWaterBottles() {
    if (!isNearWaterSource()) return false;
    int empty = getItemCount(ITEM_EMPTY_BOTTLE);
    if (empty <= 0) {
      floatingTexts.add(new FloatingText(px, py - 16f, "Need Empty Bottle (Craft [C])", 0xff7ad2ff));
      return true;
    }
    if (isNearLake(px, py)) {
      consumeItem(ITEM_EMPTY_BOTTLE, empty);
      giveOrDropItem(ITEM_WATER, empty, px, py, "+" + empty + " Water Bottle" + (empty > 1 ? "s" : ""), 0xff5ec2ff);
      return true;
    }
    for (Pond p : ponds) {
      if (p.sipsLeft > 0 && Math.hypot(p.x - px, p.y - py) < 20f) {
        int fill = Math.min(empty, p.sipsLeft);
        consumeItem(ITEM_EMPTY_BOTTLE, fill);
        p.sipsLeft -= fill;
        if (p.sipsLeft <= 0) p.refillTimer = 22f;
        giveOrDropItem(ITEM_WATER, fill, px, py, "+" + fill + " Water Bottle(s)", 0xff5ec2ff);
        return true;
      }
    }
    for (Structure st : structures.values()) {
      if (st.type == ST_COLLECTOR && st.waterLevel >= 25f) {
        float cx = (st.gx + 0.5f) * GRID_SIZE, cy = (st.gy + 0.5f) * GRID_SIZE;
        if (Math.hypot(cx - px, cy - py) < 26f) {
          int canFill = Math.min(empty, (int) (st.waterLevel / 25f));
          if (canFill > 0) {
            consumeItem(ITEM_EMPTY_BOTTLE, canFill);
            st.waterLevel -= canFill * 25f;
            giveOrDropItem(ITEM_WATER, canFill, px, py, "+" + canFill + " Water Bottle(s)", 0xff5ec2ff);
            return true;
          }
        }
      }
    }
    return false;
  }

  private void tryQuickHeal() {
    if (health <= 0) return;
    int mkIdx = findFirstItemSlot(ITEM_MEDKIT);
    if (mkIdx >= 0 && (bleeding || infected || health < 95)) { useInventorySlot(mkIdx); return; }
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
    else floatingTexts.add(new FloatingText(px, py - 16f, getItemCount(ITEM_EMPTY_BOTTLE) > 0 ? "Fill Empty Bottle at Lake!" : "No Water Bottle!", 0xffffa0a0));
  }

  private void holdInventorySlot(int idx) {
    if (idx < 0 || idx >= INV_SLOTS) return;
    InvSlot s = inventory[idx];
    if (s.isEmpty()) return;
    int t = s.type;
    if (isGunItem(t)) {
      currentWeapon = WEP_PISTOL;
      equippedGunItem = t;
      floatingTexts.add(new FloatingText(px, py - 16f, "Equipped " + ITEM_NAMES[t], 0xffffd859));
    } else if (t == ITEM_SPEAR) { currentWeapon = WEP_SPEAR; floatingTexts.add(new FloatingText(px, py - 16f, "Equipped Spear", 0xffffd859)); }
    else if (t == ITEM_SLEDGE) { currentWeapon = WEP_SLEDGE; floatingTexts.add(new FloatingText(px, py - 16f, "Equipped Heavy Sledge", 0xffffd859)); }
    else if (t == ITEM_ROD) { currentWeapon = WEP_ROD; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Equipped Fishing Rod", 0xff7ad2ff)); }
    else if (t == ITEM_HOE) { currentWeapon = WEP_HOE; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Equipped Wooden Hoe", 0xffa8f59c)); }
    else if (t == ITEM_BUCKET) { currentWeapon = WEP_BUCKET; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Bucket", 0xffd5dde8)); }
    else if (t == ITEM_EMPTY_BOTTLE) { currentWeapon = WEP_EMPTY_BOTTLE; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Empty Bottle", 0xff7ad2ff)); }
    else if (t == ITEM_SAPLING) { currentWeapon = WEP_SAPLING; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Sapling", 0xff8ce06c)); }
    else if (t == ITEM_SEEDS) { currentWeapon = WEP_SEEDS; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Seeds", 0xffe8c266)); }
    else if (t == ITEM_WHEAT) { currentWeapon = WEP_WHEAT; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Wheat", 0xffe8c266)); }
    else if (t == ITEM_CARROT) { currentWeapon = WEP_CARROT; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Carrot", 0xffff9e4d)); }
    else if (t == ITEM_POTATO) { currentWeapon = WEP_POTATO; bagOpen = false; floatingTexts.add(new FloatingText(px, py - 16f, "Holding Potato", 0xffd6a669)); }
    else { useInventorySlot(idx); return; }
    sfxFlags |= 8;
  }

  private static boolean isHoldableItem(int t) {
    return isGunItem(t) || t == ITEM_SPEAR || t == ITEM_SLEDGE || t == ITEM_ROD || t == ITEM_HOE
        || t == ITEM_BUCKET || t == ITEM_EMPTY_BOTTLE || t == ITEM_SAPLING || t == ITEM_SEEDS
        || t == ITEM_WHEAT || t == ITEM_CARROT || t == ITEM_POTATO;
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
    } else if (t == ITEM_MEDKIT) {
      if (!bleeding && !infected && health >= 100) { floatingTexts.add(new FloatingText(px, py - 16f, "Healthy!", 0xffd5dde8)); return; }
      bleeding = false; infected = false; infectionProgress = 0f;
      health = Math.min(100, health + 45);
      floatingTexts.add(new FloatingText(px, py - 16f, "Medkit +45 HP!", 0xff7ae070));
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
    } else if (t == ITEM_EMPTY_BOTTLE) {
      if (tryFillWaterBottles()) bagOpen = false;
      else floatingTexts.add(new FloatingText(px, py - 16f, "Stand by a Lake/Collector!", 0xff7ad2ff));
      return;
    } else if (t == ITEM_CASH) {
      floatingTexts.add(new FloatingText(px, py - 16f, "Cash: $" + s.count + " (Spend at Settlements)", 0xff8ce06c));
      return;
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
    } else if (t == ITEM_BATTERY) {
      if (battery >= 99f) { floatingTexts.add(new FloatingText(px, py - 16f, "Battery Full!", 0xffd5dde8)); return; }
      battery = Math.min(100f, battery + 55f);
      floatingTexts.add(new FloatingText(px, py - 16f, "+55% Flashlight Battery", 0xffffe27a));
      used = true;
    } else if (t == ITEM_GAS_FULL) {
      Car targetCar = (drivenCar != null) ? drivenCar : getNearbyCar(px, py, 30f);
      if (targetCar != null && targetCar.working && targetCar.fuel < 99f) {
        targetCar.fuel = 100f;
        floatingTexts.add(new FloatingText(px, py - 16f, "Car Refueled (100%)!", 0xff5eff82));
        used = true;
      } else {
        floatingTexts.add(new FloatingText(px, py - 16f, targetCar == null ? "Stand by a Working Car!" : "Car Fuel Full!", 0xffffa0a0));
        return;
      }
    } else if (t == ITEM_GAS_EMPTY) {
      if (tryFillGasCans()) bagOpen = false;
      else floatingTexts.add(new FloatingText(px, py - 16f, "Stand by a City Gas Pump!", 0xffffa666));
      return;
    } else if (t == ITEM_FLASHLIGHT) {
      toggleFlashlight();
    } else if (isHoldableItem(t)) {
      holdInventorySlot(idx);
    } else if (t == ITEM_BACKPACK) {
      maxWeight += 8f;
      floatingTexts.add(new FloatingText(px, py - 16f, "Capacity Expanded to " + (int) maxWeight + "kg!", 0xff7ae070));
      used = true;
    }

    if (used) {
      sfxFlags |= 8;
      s.count--;
      if (s.count <= 0) s.clear();
      if (t == ITEM_WATER) giveOrDropItem(ITEM_EMPTY_BOTTLE, 1, px, py, null, 0);
      if (t == ITEM_GAS_FULL) giveOrDropItem(ITEM_GAS_EMPTY, 1, px, py, null, 0);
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
    itemDrops.add(new ItemDrop(px + (facingRight ? 8f : -8f), py + 6f, type, dropAmt, 2.5f));
    sfxFlags |= 8;
  }

  private void resetWorld() {
    px = 0f; py = 0f;
    health = 100; hunger = 100; thirst = 100; stamina = 100f;
    kills = 0; newBestThisRun = false;
    batDamage = 1; batLevel = 1; reachLevel = 1; packLevel = 1; maxWeight = 22.0f;
    baseCoreX = 0f; baseCoreY = 0f; hasBasePlaced = false;
    bedSpawnX = 0f; bedSpawnY = 0f; hasBedSpawn = false;
    treesChoppedForSapling = 0;

    bleeding = false; infected = false; fractured = false;
    bleedTickTimer = 0f; infectionProgress = 0f; infectTickTimer = 0f;
    disinfectedTimer = 0f; antibioticImmunityTimer = 0f; healingRegenTimer = 0f; healingTickTimer = 0f;
    wetness = 0f; coldLevel = 0f; coldTickTimer = 0f; docHarrowHealCd = 0f;

    hasFlashlight = false; flashlightOn = false; battery = 100f;
    currentWeapon = WEP_BAT; equippedGunItem = ITEM_PISTOL;
    gunShootCooldown = 0f; drivenCar = null; lowFuelMsgCooldown = 0f;
    isFishing = false; fishBite = false; fishWaitTimer = 0f; fishBiteWindow = 0f;
    openChestStructure = null; openTrunkCar = null; openCompanionPack = null;
    activeTalkNpc = null; dialogueOpen = false; tradeOpen = false;
    activeJobId = -1; activeJobProgress = 0;

    dayTime = 0.20f; dayCount = 1;
    raining = false; rainIntensity = 0f; weatherTimer = 220f;
    mapCamX = 0f; mapCamY = 0f; mapRange = 950f; mapDragging = false;

    for (InvSlot s : inventory) s.clear();
    selectedInvSlot = 0; selectedChestSlot = 0; craftPage = 0; shopTab = 0;
    addItem(ITEM_MEDKIT, 1);
    addItem(ITEM_WATER, 1);
    addItem(ITEM_EMPTY_BOTTLE, 2);
    addItem(ITEM_CASH, 25);
    syncResources();

    facingRight = true; aimX = 1f; aimY = 0f;
    touchMoving = false; touchAiming = false; mouseFiring = false; moving = false;
    movePointerId = -1; aimPointerId = -1; joyX = joyY = 0f; aimStickX = aimStickY = 0f;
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
    playerLootedBuildingKeys.clear();
    clearedCities.clear();
    enteredCities.clear();
    cityZombieKills.clear();
    nextZombieVisual = 0;

    settlementManager.resetNpcs();
    settlementManager.populateSettlementBuildings(buildingManager);
    for (GameBuildings.Building b : buildingManager.buildings) {
      lootedBuildings.add(b);
      if (GameBuildings.isCabin(b.type, b.biome, b.name) || b.type == GameBuildings.TYPE_GAS_STATION) {
        lootedBuildingKeys.add(buildingKey(b));
        spawnBuildingLootChest(b);
      }
    }
    for (int[] sp : settlementManager.getSettlementStructureSpecs()) {
      structures.put(gridKey(sp[0], sp[1]), new Structure(sp[0], sp[1], sp[2]));
    }
    for (int[] fm : settlementManager.getOakhavenFarmSpecs()) {
      farmCrops.put(gridKey(fm[0], fm[1]), new FarmCrop(fm[0], fm[1], fm[2], 2, 42f));
    }

    checkProceduralSpawns();

    Car starter = new Car(35f, 25f, true);
    starter.isJeep = true;
    cars.add(starter);
    startJeep = new Jeep(35f, 25f);
    startJeep.angle = (float) (Math.PI / 2.0);
    for (float[] cs : settlementManager.getSettlementCarSpecs()) {
      cars.add(new Car(cs[0], cs[1], cs[2] > 0.5f));
    }

    for (int i = 0; i < 8; i++) {
      float rx = random.nextInt(440) - 220, ry = random.nextInt(280) - 140;
      if (Math.hypot(rx, ry) < 28) rx += 40;
      if (!isSolidImpassable((int) Math.floor(rx / GRID_SIZE), (int) Math.floor(ry / GRID_SIZE))
          && !overlapsBuilding(rx, ry, 18f) && !isInsideAnySafeZone(rx, ry, 12f))
        resources.add(new Resource(rx, ry, 1));
    }
    for (int i = 0; i < 3; i++) spawnPondAtAngle(125f, 270f);
    spawnBushAtAngle(55f, 110f);
    spawnBushAtAngle(85f, 145f);
    for (int i = 0; i < 7; i++) spawnBushAtAngle(140f, 290f);
    for (int i = 0; i < 5; i++) spawnZombieNearPlayer(260f, 440f);
    for (int i = 0; i < 3; i++) spawnAnimalNearPlayer(45f, 185f);
  }

  private void spawnPondAtAngle(float minD, float maxD) {
    // Small puddles disabled
  }

  private void spawnBushAtAngle(float minD, float maxD) {
    for (int t = 0; t < 12; t++) {
      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);
      float x = px + (float) Math.cos(a) * d, y = py + (float) Math.sin(a) * d;
      if (!isSolidImpassable((int) Math.floor(x / GRID_SIZE), (int) Math.floor(y / GRID_SIZE))
          && !overlapsBuilding(x, y, 16f) && !isInsideAnySafeZone(x, y, 12f)) { berryBushes.add(new BerryBush(x, y)); return; }
    }
  }
private static final String[] CITY_PREFIXES = {
      "Ash", "Pine", "Rust", "River", "Oak", "Gray", "Red", "Cedar", "Mill", "Iron",
      "Brook", "Clear", "Crow", "Stone", "Maple", "Haven", "Frost", "West", "Port", "Coal"
  };
  private static final String[] CITY_SUFFIXES = {
      "burg", "field", "wood", "vale", "ton", "haven", "ford", "ridge", "view", "crest",
      "wick", "dale", "port", "brook", "falls", "stead"
  };

  private String getCityName(int rx, int ry) {
    int h1 = cellHash(rx * 31 + 7, ry * 53 + 13);
    int h2 = cellHash(rx * 71 + 19, ry * 23 + 31);
    String pre = CITY_PREFIXES[h1 % CITY_PREFIXES.length];
    String suf = CITY_SUFFIXES[h2 % CITY_SUFFIXES.length];
    if (pre.equalsIgnoreCase(suf)) suf = "crest";
    return pre + suf;
  }

  private String getCityNameAt(float wx, float wy) {
    int gx = (int) Math.floor(wx / GRID_SIZE), gy = (int) Math.floor(wy / GRID_SIZE);
    int sx = (gx + 8) >> 4, sy = (gy + 8) >> 4;
    return getCityName(floorDiv(sx, 3), floorDiv(sy, 3));
  }
  private boolean isCityAt(float wx, float wy) {
    int gx = (int) Math.floor(wx / GRID_SIZE), gy = (int) Math.floor(wy / GRID_SIZE);
    return isCitySector((gx + 8) >> 4, (gy + 8) >> 4);
  }

  private long getCityKeyAt(float wx, float wy) {
    int gx = (int) Math.floor(wx / GRID_SIZE), gy = (int) Math.floor(wy / GRID_SIZE);
    int sx = (gx + 8) >> 4, sy = (gy + 8) >> 4;
    return gridKey(floorDiv(sx, 3), floorDiv(sy, 3));
  }

  private boolean isInClearedCity(float wx, float wy) {
    return isCityAt(wx, wy) && clearedCities.contains(getCityKeyAt(wx, wy));
  }

  private void spawnZombieNearPlayer(float minD, float maxD) {
    for (int attempt = 0; attempt < 24; attempt++) {
      double a = random.nextDouble() * Math.PI * 2.0; float d = minD + random.nextFloat() * (maxD - minD);
      float zx = px + (float) Math.cos(a) * d, zy = py + (float) Math.sin(a) * d;
      if (isInsideAnySafeZone(zx, zy, 36f)) continue;
      if (isInClearedCity(zx, zy)) continue;
      int gx = (int) Math.floor(zx / GRID_SIZE), gy = (int) Math.floor(zy / GRID_SIZE);
      if (isSolidImpassable(gx, gy) || structures.containsKey(gridKey(gx, gy)) || overlapsBuilding(zx, zy, 8f)) continue;
      int vis = nextZombieVisual;
      nextZombieVisual = (nextZombieVisual + 1) % 8;
      int v = (vis >= 6) ? 2 : (vis >= 3 ? 1 : 0);
      zombies.add(new Zombie(zx, zy, v, vis, random.nextFloat() * 10f));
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
    int gx = (int) Math.floor(wx / GRID_SIZE), gy = (int) Math.floor(wy / GRID_SIZE);
    if (isCityTile(gx, gy)) return false;
    float dx = wx + 108f, dy = wy - 64f;
    float dSpawnLake = (float) Math.hypot(dx * 0.92f, dy * 1.12f);
    float warp = (fbmNoise(wx * 0.025f, wy * 0.025f) - 0.5f) * 26f;
    if (dSpawnLake + warp < 25f) return true;
    int biome = getBiome(wx, wy);
    float lv = fbmNoise(wx * 0.0062f - 4.2f, wy * 0.0062f + 7.9f);
    if (biome == BIOME_DESERT) return lv > 0.88f;
    return lv > 0.80f;
  }

  private static boolean isLakeTile(int tx, int ty) { return isLakeAt(tx * 16f + 8f, ty * 16f + 8f); }

  private static boolean isForestPath(float wx, float wy) {
    if (getBiome(wx, wy) != BIOME_FOREST || isLakeAt(wx, wy)) return false;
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

  private static int floorDiv(int a, int b) {
    int r = a / b;
    if ((a ^ b) < 0 && (r * b != a)) r--;
    return r;
  }

  private static boolean isCitySector(int sx, int sy) {
    int rx = floorDiv(sx, 3), ry = floorDiv(sy, 3);
    if (rx >= -1 && rx <= 0 && ry >= -1 && ry <= 0) return false;
    if ((rx & 1) != 0 || (ry & 1) != 0) return false;
    return (cellHash(rx * 19 + 5, ry * 37 + 11) % 11) == 0;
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
    if (brokenRubble.contains(gridKey(gx, gy))) return false;
    if (!isCityTile(gx, gy)) return false;
    float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;
    if (overlapsBuilding(wx, wy, 18f) || isInsideAnySafeZone(wx, wy, 16f)) return false;
    int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
    if (isCityBuildingTile(gx, gy) || isStreetlampTile(gx, gy) || isCityRoad(lx, ly)) return false;
    return (cellHash(gx, gy) % 13) == 0;
  }

  private static boolean isHighwayTile(int tx, int ty) {
    if (GameSettlements.SETTLEMENTS != null) {
      for (GameSettlements.Settlement st : GameSettlements.SETTLEMENTS) {
        int scx = (int) Math.round(st.cx / GRID_SIZE);
        int scy = (int) Math.round(st.cy / GRID_SIZE);
        int minX = Math.min(0, scx), maxX = Math.max(0, scx);
        if ((ty == 0 || ty == 1) && tx >= minX && tx <= maxX) return true;
        int minY = Math.min(0, scy), maxY = Math.max(0, scy);
        if ((tx == scx || tx == scx + 1) && ty >= minY && ty <= maxY) return true;
      }
    }
    if (GameDirector.MEGA_SETTLEMENTS != null) {
      for (GameDirector.MegaSettlement ms : GameDirector.MEGA_SETTLEMENTS) {
        int scx = (int) Math.round(ms.cx / GRID_SIZE);
        int scy = (int) Math.round(ms.cy / GRID_SIZE);
        int minX = Math.min(0, scx), maxX = Math.max(0, scx);
        if ((ty == 0 || ty == 1) && tx >= minX && tx <= maxX) return true;
        int minY = Math.min(0, scy), maxY = Math.max(0, scy);
        if ((tx == scx || tx == scx + 1) && ty >= minY && ty <= maxY) return true;
      }
    }
    return false;
  }

  private static boolean isHighway(float wx, float wy, float pad) {
    int gx0 = (int) Math.floor((wx - pad) / GRID_SIZE);
    int gx1 = (int) Math.floor((wx + pad) / GRID_SIZE);
    int gy0 = (int) Math.floor((wy - pad) / GRID_SIZE);
    int gy1 = (int) Math.floor((wy + pad) / GRID_SIZE);
    for (int gx = gx0; gx <= gx1; gx++) {
      for (int gy = gy0; gy <= gy1; gy++) {
        if (isHighwayTile(gx, gy)) return true;
      }
    }
    return false;
  }

  private boolean isSolidImpassable(int gx, int gy) {
    if (isHighwayTile(gx, gy)) return false;
    if (isLakeTile(gx, gy)) return true;
    float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;
    int biome = getBiome(wx, wy);
    if (biome == BIOME_CITY || isCityTile(gx, gy)) {
      if (isCityBuildingTile(gx, gy) || isRubbleTile(gx, gy)) return true;
    }
    return false;
  }

  private static boolean isSolidToZombies(int t) { return t == ST_WOOD || t == ST_STONE || t == ST_GATE || t == ST_TOWER || t == ST_COLLECTOR || t == ST_CHEST; }
  private static boolean isSolidToPlayer(int t) { return t == ST_WOOD || t == ST_STONE || t == ST_TOWER || t == ST_COLLECTOR || t == ST_CHEST; }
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
    if (isHighway(wx, wy, 14f)) return false;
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
  }@Override protected void onAttachedToWindow() {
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
      audioPaused = settingsOpen || craftOpen || bagOpen || chestOpen || mapOpen || dialogueOpen || tradeOpen || health <= 0;      if (!settingsOpen && !craftOpen && !bagOpen && !chestOpen && !mapOpen && !dialogueOpen && !tradeOpen) updateGame(dt);

      float sx = (shakeTimer > 0f) ? (random.nextFloat() * 2f - 1f) * shakeIntensity : 0f;
      float sy = (shakeTimer > 0f) ? (random.nextFloat() * 2f - 1f) * shakeIntensity : 0f;
      float lookLead = (drivenCar != null) ? 24f : 14f;
      float leadBlend = 1f - (float) Math.exp(-5.5f * dt);
      camLeadX += (aimX * lookLead - camLeadX) * leadBlend;
      camLeadY += (aimY * lookLead - camLeadY) * leadBlend;
      cameraX = (px + camLeadX) - viewW / 2f + sx;
      cameraY = (py + camLeadY) - viewH / 2f + sy;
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
      if (health > 0 && drivenCar == null && !buildMode && currentWeapon == WEP_PISTOL) drawAimTarget(c);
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
      if (touchAiming && health > 0 && currentWeapon == WEP_PISTOL && !buildMode) drawAimJoystick(c, dp);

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
    for (int i = 0; i < waypoints.size(); i++) {
      Waypoint wp = waypoints.get(i);
      drawCompassArrow(c, w, h, dp, wp.x, wp.y, wp.name, wp.color, 0.35f);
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

      if (isHighwayTile(tx, ty)) {
        b = ((ty == 0 && tx % 2 == 0) || (ty % 2 == 0 && tx % 2 == 0)) ? roadTiles[1] : roadTiles[0];
      } else if (isLakeTile(tx, ty)) {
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
      } else if (biome == BIOME_SNOW) {
        int m = cellHash(tx, ty) % 24;
        b = snowTiles[(m < 12) ? 0 : (m < 18 ? 1 : 2)];
      } else if (biome == BIOME_DESERT) {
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
      else continue;
      float sx = wx - cameraX - b.getWidth() / 2f, sy = wy - cameraY - b.getHeight() / 2f;
      srcRect.set(0, 0, b.getWidth(), b.getHeight());
      dstRect.set(sx, sy, sx + b.getWidth(), sy + b.getHeight());
      c.drawBitmap(b, srcRect, dstRect, spritePaint);
    }
  }

  private void collectVisibleTrees(float viewW, float viewH) {
    visibleBuildings.clear();
    float vbMinX = cameraX - 80f, vbMaxX = cameraX + viewW + 80f;
    float vbMinY = cameraY - 80f, vbMaxY = cameraY + viewH + 80f;
    for (GameBuildings.Building b : buildingManager.buildings) {
      if (b.x + b.w >= vbMinX && b.x <= vbMaxX && b.y + b.h >= vbMinY && b.y <= vbMaxY) {
        visibleBuildings.add(b);
      }
    }
    int sX = (int) Math.floor((cameraX - 48) / TREE_CELL), eX = (int) Math.floor((cameraX + viewW + 48) / TREE_CELL);
    int sY = (int) Math.floor((cameraY - 36) / TREE_CELL), eY = (int) Math.floor((cameraY + viewH + 64) / TREE_CELL);
    for (int tx = sX; tx <= eX; tx++) for (int ty = sY; ty <= eY; ty++) {
      int hash = cellHash(tx, ty);
      float wX = treeWorldX(tx, hash), wY = treeWorldY(ty, hash);
      boolean hitBld = false;
      for (int bi = 0; bi < visibleBuildings.size(); bi++) {
        GameBuildings.Building b = visibleBuildings.get(bi);
        if (wX >= b.x - 22f && wX <= b.x + b.w + 22f && wY >= b.y - 22f && wY <= b.y + b.h + 22f) { hitBld = true; break; }
      }
      if (hitBld || isInsideAnySafeZone(wX, wY, 14f)) continue;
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

  private void addProp(Bitmap bmp, float sortY, float sx, float sy, float scale, float rX, float rY) {
    DrawItem it = addSpriteItem(bmp, sortY, sx, sy, rX * scale, rY * scale, false, false);
    it.drawW = bmp.getWidth() * scale;
    it.drawH = bmp.getHeight() * scale;
    it.drawX = sx - it.drawW / 2f;
    it.drawY = sy - it.drawH + 2f;
  }

  private void collectVisibleCityProps(float viewW, float viewH) {
    int sX = (int) Math.floor((cameraX - 48) / GRID_SIZE), eX = (int) Math.floor((cameraX + viewW + 48) / GRID_SIZE);
    int sY = (int) Math.floor((cameraY - 48) / GRID_SIZE), eY = (int) Math.floor((cameraY + viewH + 48) / GRID_SIZE);
    for (int gx = sX; gx <= eX; gx++) for (int gy = sY; gy <= eY; gy++) {
      float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;
      if (getBiome(wx, wy) != BIOME_CITY && !isCityTile(gx, gy)) continue;
      if (overlapsBuilding(wx, wy, 16f) || isInsideAnySafeZone(wx, wy, 16f)) continue;
      float sx = gx * GRID_SIZE - cameraX, sy = gy * GRID_SIZE - cameraY, wY = (gy + 1f) * GRID_SIZE;
      int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
      int h = cellHash(gx, gy);

      if (isStreetlampTile(gx, gy)) {
        addProp(streetlampBmp, wY - 2f, sx + 8f, sy + 13f, 1.9f, 3f, 1.5f);
      } else if (isRubbleTile(gx, gy)) {
        addProp(rubbleBmp, wY - 2f, sx + 8f, sy + 13f, 1.7f, 6f, 2.2f);
      } else if (isCitySidewalk(lx, ly)) {
        int m = h % 38;
        if (m == 0) addProp(abandonedTankBmp, wY - 1f, sx + 8f, sy + 13f, 2.3f, 12f, 4.5f);
        else if (m == 1 || m == 2) addProp(policeCarBmp, wY - 1f, sx + 8f, sy + 13f, 2.0f, 11f, 4.2f);
        else if (m == 3 || m == 4) addProp(barricadeBmp, wY - 2f, sx + 8f, sy + 12f, 1.8f, 6f, 2f);
        else if (m == 5 || m == 6) addProp(barrelBmp, wY - 2f, sx + 8f, sy + 13f, 1.7f, 4f, 1.5f);
        else if (m == 7) addProp(milCrateBmp, wY - 2f, sx + 8f, sy + 13f, 1.7f, 5f, 2f);
        else if (m == 8 || m == 9) addProp(coneBmp, wY - 2f, sx + 8f, sy + 13f, 1.4f, 2.5f, 1f);
      } else if (isCityRoad(lx, ly) && (lx == 5 || lx == 8 || ly == 6 || ly == 9)) {
        if (h % 29 == 0) addProp(coneBmp, wY - 2f, sx + 8f, sy + 13f, 1.4f, 2.5f, 1f);
      }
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
      if (car.isJeep && startJeep != null) { startJeep.x = car.x; startJeep.y = car.y; continue; }
      float sx = car.x - cameraX, sy = car.y - cameraY;
      if (sx >= -50 && sx <= viewW + 50 && sy >= -50 && sy <= viewH + 50) {
        addProp(car.working ? workingCarBmp : wreckedCarBmp, car.y, sx, sy, 1.9f, 14f, 5.5f);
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
      else if (st.type == ST_GATE) b = isGateOpen(st) ? gateOpenBmp : gateClosedBmp;
      else b = campfireBmps[fireFr];

      DrawItem it = new DrawItem();
      it.bmp = b; it.sortY = (st.type == ST_BED) ? (wY - 10f) : wY; it.drawW = b.getWidth(); it.drawH = b.getHeight();
      it.drawX = sx; it.drawY = wY - b.getHeight() - cameraY;
      it.drawShadow = (st.type == ST_FIRE || st.type == ST_TOWER || st.type == ST_COLLECTOR || st.type == ST_CHEST || st.type == ST_BED);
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
      int zv = Math.max(0, Math.min(7, z.visualIndex));
      addSpriteItem(z.facingRight ? zombieRight[zv][fr] : zombieLeft[zv][fr],
          z.y, sx, sy, z.variant == 2 ? 6f : 5f, 2f, z.hitFlash > 0f, false);
    }

    if (drivenCar != null) {
      if (drivenCar.isJeep && startJeep != null) {
        startJeep.x = px; startJeep.y = py;
      } else {
        addSpriteItem(workingCarBmp, py + 2f, px - cameraX, py - cameraY, 15f, 6f, false, false);
      }
    } else {
      int pFr = moving ? (((int) walkCycle) % 2) : 0;
      addSpriteItem(facingRight ? playerRight[pFr] : playerLeft[pFr],
          py, px - cameraX, py - cameraY, 5f, 2f, false, playerHurtFlash > 0f).isPlayer = true;
    }
    drawSortedEntities(c);

    if (startJeep != null && Math.abs(startJeep.x - px) < 420f && Math.abs(startJeep.y - py) < 320f) {
      c.save();
      c.translate(-cameraX, -cameraY);
      startJeep.draw(c, 1.25f);
      c.restore();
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
  
  for (GameBuildings.Building b : buildingManager.buildings) {
      if (!isBuildingLooted(b)) continue;
      if (isInsideAnySafeZone(b.x + b.w / 2f, b.y + b.h / 2f, 4f)) continue;
      float bx = b.x + b.w / 2f - cameraX, by = b.y - 4f - cameraY;
      if (bx < -40 || bx > viewW + 40 || by < -20 || by > viewH + 20) continue;
      uiPaint.setTextAlign(Paint.Align.CENTER);
      uiPaint.setTextSize(5.0f);
      drawWorldPromptBadge(c, bx, by, "LOOTED ✓", 0xff9aa7ba);
    }
    uiPaint.setTextAlign(Paint.Align.LEFT);
}
private DrawItem addSpriteItem(Bitmap bmp, float sortY, float sx, float sy, float rX, float rY, boolean wF, boolean rF) {
    DrawItem it = new DrawItem();
    it.bmp = bmp; it.sortY = sortY; it.drawW = bmp.getWidth(); it.drawH = bmp.getHeight();
    it.drawX = sx - it.drawW / 2f; it.drawY = sy - it.drawH + 2f;
    it.shadowX = sx; it.shadowY = sy + 1f; it.shadowRx = rX; it.shadowRy = rY;
    it.flashWhite = wF; it.flashRed = rF; drawList.add(it);
    return it;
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

  private void drawBullets(Canvas c) {
    uiPaint.setColor(0xffffe875);
    for (Bullet b : bullets) {
      float sx = b.x - cameraX, sy = b.y - cameraY;
      c.drawCircle(sx, sy, b.dmg >= 20 ? 1.8f : 1.4f, uiPaint);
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
    boolean ok = isPlacementValid(t[0], t[1]) && wood >= COST_W[selectedStructure] && stone >= COST_S[selectedStructure];
    uiPaint.setColor(ok ? 0x5544ff55 : 0x55ff4444); c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);
    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.2f);
    uiPaint.setColor(ok ? 0xff77ff77 : 0xffff6666); c.drawRect(sx, sy, sx + GRID_SIZE, sy + GRID_SIZE, uiPaint);
    uiPaint.setStyle(Paint.Style.FILL);
  }


  private void autoAimAtNearestTarget() {
    float bestD = 240f;
    float targetX = -1f, targetY = -1f;
    for (Zombie z : zombies) {
      if (!z.alive) continue;
      float d = (float) Math.hypot(z.x - px, z.y - py);
      if (d < bestD) {
        bestD = d;
        targetX = z.x;
        targetY = z.y - 5f;
      }
    }
    for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
      if (!fn.alive || fn.type != GameFactions.TYPE_RAIDER) continue;
      float d = (float) Math.hypot(fn.x - px, fn.y - py);
      if (d < bestD) {
        bestD = d;
        targetX = fn.x;
        targetY = fn.y - 5f;
      }
    }
    if (targetX != -1f) {
      float dx = targetX - px, dy = targetY - (py - 5f);
      float d = (float) Math.hypot(dx, dy);
      if (d > 0.01f) {
        aimX = dx / d;
        aimY = dy / d;
        if (Math.abs(dx) > 1f) facingRight = (dx >= 0f);
      }
    }
  }

  private float[] findAimLockTarget(float maxDist, float coneCos) {
    float bestScore = maxDist + 1f;
    float[] best = null;
    for (Zombie z : zombies) {
      if (!z.alive) continue;
      float dx = z.x - px, dy = (z.y - 5f) - (py - 5f);
      float d = (float) Math.hypot(dx, dy);
      if (d > 4f && d < maxDist) {
        float dot = (dx / d) * aimX + (dy / d) * aimY;
        if (dot >= coneCos && d < bestScore) {
          bestScore = d;
          best = new float[]{z.x, z.y - 5f};
        }
      }
    }
    for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
      if (!fn.alive || fn.type != GameFactions.TYPE_RAIDER) continue;
      float dx = fn.x - px, dy = (fn.y - 5f) - (py - 5f);
      float d = (float) Math.hypot(dx, dy);
      if (d > 4f && d < maxDist) {
        float dot = (dx / d) * aimX + (dy / d) * aimY;
        if (dot >= coneCos && d < bestScore) {
          bestScore = d;
          best = new float[]{fn.x, fn.y - 5f};
        }
      }
    }
    return best;
  }

  private void drawAimTarget(Canvas c) {
    float gunRange = getGunBulletSpeed(equippedGunItem) * getGunRangeLife(equippedGunItem);
    float sightDist = Math.min(gunRange * 0.55f,
        (equippedGunItem == ITEM_GUN_SNIPER || equippedGunItem == ITEM_GUN_RAILGUN) ? 105f : 72f);

    float tx = px + aimX * sightDist;
    float ty = (py - 5f) + aimY * sightDist;
    if (mouseAiming && getHeight() > 0) {
      float wS = getHeight() / VIRTUAL_HEIGHT;
      tx = cameraX + mouseScreenX / wS;
      ty = cameraY + mouseScreenY / wS;
    }

    float[] locked = findAimLockTarget(gunRange, mouseAiming ? 0.985f : 0.55f);
    boolean onTarget = (locked != null);
    if (onTarget && !mouseAiming) {
      tx = locked[0];
      ty = locked[1];
    }

    float sx0 = px - cameraX + aimX * 6f, sy0 = (py - 5f) - cameraY + aimY * 6f;
    float sx1 = tx - cameraX, sy1 = ty - cameraY;

    uiPaint.setColor(onTarget ? 0x55ff4d4d : (equippedGunItem == ITEM_GUN_RAILGUN ? 0x4438bdf8 : 0x33fff2b3));
    uiPaint.setStrokeWidth(0.75f);
    c.drawLine(sx0, sy0, sx1, sy1, uiPaint);

    float kick = (gunShootCooldown > 0.05f) ? 1.8f : 0f;
    float rad = (onTarget ? 4.8f : 5.5f) + kick;
    int col = onTarget ? 0xffff4444 : (equippedGunItem == ITEM_GUN_RAILGUN ? 0xff38bdf8 : 0xffffe875);

    uiPaint.setStyle(Paint.Style.STROKE);
    uiPaint.setStrokeWidth(1.1f);
    uiPaint.setColor(0xbb10141c);
    c.drawCircle(sx1, sy1, rad + 0.5f, uiPaint);
    uiPaint.setColor(col);
    c.drawCircle(sx1, sy1, rad, uiPaint);

    float tIn = rad - 1.5f, tOut = rad + 2.4f;
    c.drawLine(sx1 - tOut, sy1, sx1 - tIn, sy1, uiPaint);
    c.drawLine(sx1 + tIn, sy1, sx1 + tOut, sy1, uiPaint);
    c.drawLine(sx1, sy1 - tOut, sx1, sy1 - tIn, uiPaint);
    c.drawLine(sx1, sy1 + tIn, sx1, sy1 + tOut, uiPaint);

    uiPaint.setStyle(Paint.Style.FILL);
    uiPaint.setColor(col);
    c.drawCircle(sx1, sy1, 1.1f, uiPaint);
  }

  private void drawAimJoystick(Canvas c, float dp) {
    float maxR = 42f * dp;
    uiPaint.setColor(0x28ff4d4d);
    c.drawCircle(aimOriginX, aimOriginY, maxR, uiPaint);
    uiPaint.setStyle(Paint.Style.STROKE);
    uiPaint.setStrokeWidth(1.5f * dp);
    uiPaint.setColor(0x66ffe875);
    c.drawCircle(aimOriginX, aimOriginY, maxR * 0.35f, uiPaint);
    uiPaint.setStyle(Paint.Style.FILL);
    float kx = aimOriginX + aimStickX * maxR, ky = aimOriginY + aimStickY * maxR;
    boolean firing = isShootingButtonHeld || Math.hypot(aimStickX, aimStickY) > 0.35f;
    uiPaint.setColor(firing ? 0xccff5555 : 0x99ffe875);
    c.drawCircle(kx, ky, 14f * dp, uiPaint);
  }

  private void drawWorldPrompts(Canvas c) {
    if (health <= 0 || drivenCar != null || buildMode) return;
    uiPaint.setTextAlign(Paint.Align.CENTER);
    uiPaint.setTextSize(5.5f);

    GameSettlements.Npc talkNpc = getNearbyNpc(px, py, 26f);
    if (talkNpc != null) {
      String tag = (talkNpc.roleType == GameSettlements.ROLE_TRADER) ? "Market / Guns [E]"
          : (talkNpc.companionId >= 0 ? "Talk / Recruit [E]" : "Talk / Jobs [E]");
      drawWorldPromptBadge(c, talkNpc.x - cameraX, talkNpc.y - 17f - cameraY, talkNpc.name + " • " + tag, 0xffa8f59c);
      uiPaint.setTextAlign(Paint.Align.LEFT);
      return;
    }

    GameFactions.FactionNpc surv = getNearbySurvivor(px, py, 34f);
    if (surv != null) {
      drawWorldPromptBadge(c, surv.x - cameraX, surv.y - 24f - cameraY, surv.dialogue, 0xffe8eef7);
      drawWorldPromptBadge(c, surv.x - cameraX, surv.y - 16f - cameraY, "Survivor • " + (usedKeyboardOrMouse ? "[E] Help" : "Tap HELP"), 0xffffe24d);
      uiPaint.setTextAlign(Paint.Align.LEFT);
      return;
    }

    if (isFishing) {
      drawWorldPromptBadge(c, px - cameraX, py - 18f - cameraY,
          fishBite ? (usedKeyboardOrMouse ? "[E/Space] CATCH FISH!" : "TAP TO CATCH!") : "Waiting for bite...",
          fishBite ? 0xffffe24d : 0xff7ad2ff);
      uiPaint.setTextAlign(Paint.Align.LEFT);
      return;
    }

    GameBuildings.Building gasPump = getNearbyGasPump(px, py, 32f);
    if (gasPump != null && getItemCount(ITEM_GAS_EMPTY) > 0) {
      drawWorldPromptBadge(c, px - cameraX, py - 18f - cameraY,
          usedKeyboardOrMouse ? "[E] Fill Gas Can" : "Tap PUMP GAS", 0xff5eff82);
      uiPaint.setTextAlign(Paint.Align.LEFT);
      return;
    }

    if (isNearWaterSource()) {
      int emp = getItemCount(ITEM_EMPTY_BOTTLE);
      drawWorldPromptBadge(c, px - cameraX, py - 18f - cameraY,
          emp > 0 ? (usedKeyboardOrMouse ? "[E] Fill Water Bottles (" + emp + ")" : "Tap FILL (" + emp + " Bottles)") : "Need Empty Bottle (Craft [C])",
          emp > 0 ? 0xff5ec2ff : 0xffffa666);
      uiPaint.setTextAlign(Paint.Align.LEFT);
      return;
    }

    Structure bed = getNearbyBed(px, py, 24f);
    if (bed != null) {
      boolean isNight = (dayTime >= 0.48f || dayTime < 0.08f);
      drawWorldPromptBadge(c, (bed.gx + 0.5f) * GRID_SIZE - cameraX, bed.gy * GRID_SIZE - 4f - cameraY,
          isNight ? (usedKeyboardOrMouse ? "[E] Sleep & Save" : "Tap BED to Sleep") : (usedKeyboardOrMouse ? "[E] Set Spawn & Save" : "Tap BED to Save"),
          0xff8ce06c);
      uiPaint.setTextAlign(Paint.Align.LEFT);
      return;
    }

    Structure chest = getNearbyChest(px, py, 24f);
    if (chest != null) {
      drawWorldPromptBadge(c, (chest.gx + 0.5f) * GRID_SIZE - cameraX, chest.gy * GRID_SIZE - 4f - cameraY,
          usedKeyboardOrMouse ? "[E] Open Crate" : "Tap CHEST", 0xffffd266);
      uiPaint.setTextAlign(Paint.Align.LEFT);
      return;
    }

    Car car = getNearbyCar(px, py, 28f);
    if (car != null) {
      String txt;
      if (car.working) {
        txt = usedKeyboardOrMouse
            ? ("[E] Drive  [T] Trunk" + (car.fuel < 99f && getItemCount(ITEM_GAS_FULL) > 0 ? "  [R] Gas" : ""))
            : "Tap DRIVE / TRUNK";
      } else {
        txt = "Need Repair Kit (5M, 2S)";
      }
      drawWorldPromptBadge(c, car.x - cameraX, car.y - 16f - cameraY, txt, car.working ? 0xff7eff98 : 0xffffa666);
      uiPaint.setTextAlign(Paint.Align.LEFT);
      return;
    }

    if (isNearCampfire(px, py, 32f) && hasCookableFood()) {
      drawWorldPromptBadge(c, px - cameraX, py - 18f - cameraY,
          usedKeyboardOrMouse ? "[E] Cook Food" : "Tap COOK", 0xffffb055);
      uiPaint.setTextAlign(Paint.Align.LEFT);
      return;
    }

    TrashCan tc = getNearbyTrashCan(px, py, 20f);
    if (tc != null) {
      drawWorldPromptBadge(c, tc.x - cameraX, tc.y - 13f - cameraY,
          usedKeyboardOrMouse ? "[E] Search Trash" : "Tap/Hit to Search", 0xffcfd8e6);
    }
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }
  private void drawWorldPromptBadge(Canvas c, float sx, float sy, String txt, int col) {
    float tw = uiPaint.measureText(txt);
    tmpR1.set(sx - tw / 2f - 3f, sy - 6.5f, sx + tw / 2f + 3f, sy + 2f);
    uiPaint.setColor(0xbb10151c);
    c.drawRoundRect(tmpR1, 2f, 2f, uiPaint);
    uiPaint.setColor(col);
    c.drawText(txt, sx, sy, uiPaint);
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

  private void drawEquippedWeapon(Canvas c, float hX, float hY) {
    float offX = facingRight ? 4.5f : -4.5f;
    if (currentWeapon == WEP_PISTOL) {
      c.save();
      float ang = (float) Math.toDegrees(Math.atan2(aimY, aimX));
      c.translate(hX + offX, hY + 1f);
      c.rotate(ang);
      boolean isLong = (equippedGunItem == ITEM_GUN_BOLT || equippedGunItem == ITEM_GUN_HUNTING
          || equippedGunItem == ITEM_GUN_SNIPER || equippedGunItem == ITEM_GUN_RAILGUN
          || equippedGunItem == ITEM_GUN_PUMP || equippedGunItem == ITEM_GUN_ASSAULT
          || equippedGunItem == ITEM_GUN_BATTLE || equippedGunItem == ITEM_GUN_CARBINE
          || equippedGunItem == ITEM_GUN_POLICE || equippedGunItem == ITEM_GUN_SAWEDOFF);
      float len = isLong ? 12.5f : 7.5f;
      uiPaint.setColor(equippedGunItem == ITEM_GUN_RAILGUN ? 0xff38bdf8 : 0xff2b2b2b);
      c.drawRect(0, -1.2f, len, 1.2f, uiPaint);
      uiPaint.setColor(isLong ? 0xff5e3a1e : 0xff6e4a2b);
      c.drawRect(0, 1.2f, 2.5f, 4.0f, uiPaint);
      if (gunShootCooldown > 0.08f) {
        uiPaint.setColor(equippedGunItem == ITEM_GUN_RAILGUN ? 0xff7dd3fc : 0xfffff080);
        c.drawCircle(len + 1f, 0f, 2.5f, uiPaint);
      }
      c.restore();
    } else if (currentWeapon == WEP_ROD) {
      c.save();
      c.translate(hX + offX, hY);
      c.rotate(facingRight ? (isFishing ? -20f : -45f) : (isFishing ? 200f : 225f));
      uiPaint.setColor(0xff6b4423); c.drawRect(-1f, -12f, 0.8f, 1f, uiPaint);
      uiPaint.setColor(0xffd5dde8); c.drawRect(-0.5f, -12f, 0.5f, -10.5f, uiPaint);
      c.restore();
    } else if (currentWeapon == WEP_HOE) {
      c.save();
      float ang = (swingTimer > 0f) ? (facingRight ? (-105f + (1f - swingTimer / SWING_DURATION) * 165f) : (285f - (1f - swingTimer / SWING_DURATION) * 165f)) : (facingRight ? -40f : 220f);
      c.translate(hX + offX, hY); c.rotate(ang);
      uiPaint.setColor(0xff6b4423); c.drawRect(-0.8f, -10.5f, 0.8f, 1f, uiPaint);
      uiPaint.setColor(0xff9c6334); c.drawRect(-0.8f, -10.5f, 4.5f, -8.8f, uiPaint);
      c.restore();
    } else if (currentWeapon >= WEP_BUCKET) {
      int itemType = getHeldItemType();
      if (itemType >= 0 && itemType < ITEM_COUNT && itemIcons[itemType] != null) {
        Bitmap ic = itemIcons[itemType];
        srcRect.set(0, 0, ic.getWidth(), ic.getHeight());
        dstRect.set(hX + offX - 3.5f, hY - 3.5f, hX + offX + 3.5f, hY + 3.5f);
        c.drawBitmap(ic, srcRect, dstRect, spritePaint);
      }
    } else if (currentWeapon == WEP_SPEAR) {
      if (swingTimer > 0f) {
        float prog = 1f - (swingTimer / SWING_DURATION);
        float thrust = (float) Math.sin(prog * Math.PI) * 11f;
        c.save();
        float ang = (float) Math.toDegrees(Math.atan2(aimY, aimX));
        c.translate(hX + offX + (float) Math.cos(Math.toRadians(ang)) * thrust, hY + (float) Math.sin(Math.toRadians(ang)) * thrust);
        c.rotate(ang);
        uiPaint.setColor(0xff7a4f29); c.drawRect(-4f, -0.9f, 14f, 0.9f, uiPaint);
        uiPaint.setColor(0xffc2d4e6); c.drawRect(14f, -1.5f, 19f, 1.5f, uiPaint);
        c.restore();
      } else {
        c.save();
        c.translate(hX + offX, hY);
        c.rotate(facingRight ? -45f : 225f);
        uiPaint.setColor(0xff7a4f29); c.drawRect(-4f, -0.9f, 14f, 0.9f, uiPaint);
        uiPaint.setColor(0xffc2d4e6); c.drawRect(14f, -1.5f, 19f, 1.5f, uiPaint);
        c.restore();
      }
    } else if (currentWeapon == WEP_SLEDGE) {
      drawPlayerSledge(c, hX + offX, hY);
    } else {
      drawPlayerBat(c, hX + offX, hY);
    }
  }

  private void drawPlayerSledge(Canvas c, float x, float y) {
    c.save();
    float ang = (swingTimer > 0f) ? (facingRight ? (-110f + (1f - swingTimer / SWING_DURATION) * 180f) : (290f - (1f - swingTimer / SWING_DURATION) * 180f)) : (facingRight ? -40f : 220f);
    c.translate(x, y); c.rotate(ang);
    uiPaint.setColor(0xff57381d); c.drawRect(-1f, -11f, 1f, 1f, uiPaint);
    uiPaint.setColor(0xff737d8c); c.drawRect(-4f, -14.5f, 4f, -10f, uiPaint);
    c.restore();
  }

  private void drawPlayerBat(Canvas c, float x, float y) {
    if (swingTimer > 0f) {
      float prog = 1f - (swingTimer / SWING_DURATION), r = 13f + (reachLevel - 1) * 3f;
      uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(2.6f);
      uiPaint.setColor(((int) ((1f - prog) * 180f) << 24) | 0xfff5d4);
      arcRect.set(x - r, y - r, x + r, y + r);
      c.drawArc(arcRect, facingRight ? -80f : 100f,
          (facingRight ? 155f : -155f) * Math.min(1f, prog * 1.4f), false, uiPaint);
      uiPaint.setStyle(Paint.Style.FILL);
    }
    c.save();
    float ang = (swingTimer > 0f) ? (facingRight ? (-95f + (1f - swingTimer / SWING_DURATION) * 170f) : (275f - (1f - swingTimer / SWING_DURATION) * 170f)) : (facingRight ? -35f : 215f);
    c.translate(x, y); c.rotate(ang);
    uiPaint.setColor(0xff23160c);
    tmpR1.set(-1.5f, -10.5f, 2.5f, 1.5f); c.drawRoundRect(tmpR1, 1.5f, 1.5f, uiPaint);
    uiPaint.setColor(batLevel >= 2 ? 0xff7e8a99 : 0xff9c6334);
    tmpR1.set(-0.8f, -9.8f, 1.8f, 0.8f); c.drawRoundRect(tmpR1, 1f, 1f, uiPaint);
    uiPaint.setColor(batLevel >= 3 ? 0xffffd859 : 0xffc2844b); c.drawRect(-0.5f, -9f, 0.8f, -3f, uiPaint);
    c.restore();
  }

  private void punchLightCircle(float cx, float cy, float radius, float strength) {
    if (radius <= 1f || radialGlowBmp == null) return;
    int a = (int) (Math.max(0f, Math.min(1f, strength)) * 255f);
    lightPunchPaint.setAlpha(a);
    dstRect.set(cx - radius, cy - radius, cx + radius, cy + radius);
    lightCanvas.drawBitmap(radialGlowBmp, srcGlowRect, dstRect, lightPunchPaint);
  }

  private void punchLightCone(float ox, float oy, float dirX, float dirY, float length, float spreadRad, float strength) {
    if (coneGlowBmp == null || length <= 1f) return;
    float baseDeg = (float) Math.toDegrees(Math.atan2(dirY, dirX));
    float halfH = (float) Math.tan(Math.min(1.1f, spreadRad)) * length * 1.15f;
    int a = (int) (Math.max(0f, Math.min(1f, strength)) * 255f);
    lightPunchPaint.setAlpha(a);
    lightCanvas.save();
    lightCanvas.translate(ox, oy);
    lightCanvas.rotate(baseDeg);
    dstRect.set(0f, -halfH, length, halfH);
    lightCanvas.drawBitmap(coneGlowBmp, srcConeRect, dstRect, lightPunchPaint);
    lightCanvas.restore();
  }

  private void drawDayNightOverlay(Canvas c, int w, int h, float worldScale, float viewW, float viewH) {
    int darkAlpha = 0;
    int darkRGB = 0x050918;
    if (dayTime >= 0.50f && dayTime < 0.65f) {
      float t = (dayTime - 0.50f) / 0.15f;
      darkAlpha = (int) (t * 220f);
      darkRGB = (t < 0.45f) ? 0x261510 : 0x050918;
    } else if (dayTime >= 0.65f || dayTime < 0.08f) {
      darkAlpha = 224;
    } else if (dayTime >= 0.08f && dayTime < 0.22f) {
      float t = (dayTime - 0.08f) / 0.14f;
      darkAlpha = (int) ((1f - t) * 220f);
    }

    if (rainIntensity > 0.05f && darkAlpha < 195) {
      darkAlpha = Math.min(220, darkAlpha + (int) (rainIntensity * 34f));
    }

    if (darkAlpha <= 6) return;

    int lw = Math.max(16, (int) Math.ceil(viewW));
    int lh = Math.max(16, (int) Math.ceil(viewH));
    if (lightBmp == null || lightBmpW != lw || lightBmpH != lh) {
      if (lightBmp != null) lightBmp.recycle();
      lightBmp = Bitmap.createBitmap(lw, lh, Bitmap.Config.ARGB_8888);
      lightCanvas = new Canvas(lightBmp);
      lightBmpW = lw; lightBmpH = lh;
    }

    lightBmp.eraseColor((darkAlpha << 24) | darkRGB);

    float pSx = px - cameraX, pSy = py - cameraY - 5f;
    punchLightCircle(pSx, pSy, 22f, 0.72f);

    if (drivenCar != null) {
      float hLen = (float) Math.hypot(aimX, aimY);
      float dx = (hLen > 0.1f) ? aimX / hLen : 1f, dy = (hLen > 0.1f) ? aimY / hLen : 0f;
      punchLightCone(pSx, pSy, dx, dy, 240f, 0.44f, 1.0f);
    } else if (hasFlashlight && flashlightOn && battery > 0f) {
      punchLightCircle(pSx, pSy, 28f, 0.92f);
      punchLightCone(pSx, pSy, aimX, aimY, 118f, 0.38f, 1.0f);
    }

    for (Structure st : structures.values()) {
      float sx = (st.gx + 0.5f) * GRID_SIZE - cameraX;
      float sy = (st.gy + 0.5f) * GRID_SIZE - cameraY;
      if (sx < -90 || sx > viewW + 90 || sy < -90 || sy > viewH + 90) continue;
      if (st.type == ST_FIRE) {
        float flicker = (float) Math.sin(survivalSeconds * 11f + st.gx) * 2.5f;
        punchLightCircle(sx, sy, 125f + flicker, 1.0f);
      } else if (st.type == ST_TOWER) {
        punchLightCircle(sx, sy - 6f, 40f, 0.85f);
      }
    }

    for (GameBuildings.Building b : buildingManager.buildings) {
      float bx = b.x + b.w / 2f - cameraX, by = b.y + b.h / 2f - cameraY;
      if (bx < -80 || bx > viewW + 80 || by < -80 || by > viewH + 80) continue;
      punchLightCircle(bx, by, 44f, 0.62f);
    }

    int sX = (int) Math.floor(cameraX / GRID_SIZE) - 2, eX = sX + (int) Math.ceil(viewW / GRID_SIZE) + 4;
    int sY = (int) Math.floor(cameraY / GRID_SIZE) - 2, eY = sY + (int) Math.ceil(viewH / GRID_SIZE) + 4;
    for (int gx = sX; gx <= eX; gx++) for (int gy = sY; gy <= eY; gy++) {
      if (isStreetlampTile(gx, gy) && cellHash(gx, gy) % 4 != 0) {
        punchLightCircle((gx + 0.5f) * GRID_SIZE - cameraX, gy * GRID_SIZE - cameraY, 36f, 0.90f);
      }
    }

    srcRect.set(0, 0, lw, lh);
    dstRect.set(0, 0, w, h);
    c.drawBitmap(lightBmp, srcRect, dstRect, lightDrawPaint);

    if (darkAlpha > 45) {
      for (Structure st : structures.values()) {
        if (st.type == ST_FIRE) {
          float cx = ((st.gx + 0.5f) * GRID_SIZE - cameraX) * worldScale;
          float cy = ((st.gy + 0.5f) * GRID_SIZE - cameraY) * worldScale;
          lightGlowPaint.setColor(0x28ff9d3b);
          c.drawCircle(cx, cy, 48f * worldScale, lightGlowPaint);
        }
      }
      if ((hasFlashlight && flashlightOn && battery > 0f) || drivenCar != null) {
        lightGlowPaint.setColor(0x18fff6b3);
        float fx = (pSx + aimX * 42f) * worldScale, fy = (pSy + aimY * 42f) * worldScale;
        c.drawCircle(fx, fy, 36f * worldScale, lightGlowPaint);
      }
    }
  }

  private int getHeldItemType() {
    switch (currentWeapon) {
      case WEP_SPEAR: return ITEM_SPEAR;
      case WEP_SLEDGE: return ITEM_SLEDGE;
      case WEP_PISTOL: return equippedGunItem;
      case WEP_ROD: return ITEM_ROD;
      case WEP_HOE: return ITEM_HOE;
      case WEP_BUCKET: return ITEM_BUCKET;
      case WEP_EMPTY_BOTTLE: return ITEM_EMPTY_BOTTLE;
      case WEP_SAPLING: return ITEM_SAPLING;
      case WEP_SEEDS: return ITEM_SEEDS;
      case WEP_WHEAT: return ITEM_WHEAT;
      case WEP_CARROT: return ITEM_CARROT;
      case WEP_POTATO: return ITEM_POTATO;
      default: return -1;
    }
  }

  private String getWeaponShortLabel() {
    switch (currentWeapon) {
      case WEP_SPEAR: return "SPEAR";
      case WEP_SLEDGE: return "SLEDGE";
      case WEP_PISTOL: return ITEM_NAMES[equippedGunItem] + "(" + getItemCount(ITEM_AMMO) + ")";
      case WEP_ROD: return "ROD";
      case WEP_HOE: return "HOE";
      case WEP_BUCKET: return "BUCKET";
      case WEP_EMPTY_BOTTLE: return "BOTTLE(" + getItemCount(ITEM_EMPTY_BOTTLE) + ")";
      case WEP_SAPLING: return "SAPLING(" + getItemCount(ITEM_SAPLING) + ")";
      case WEP_SEEDS: return "SEEDS(" + getItemCount(ITEM_SEEDS) + ")";
      case WEP_WHEAT: return "WHEAT(" + getItemCount(ITEM_WHEAT) + ")";
      case WEP_CARROT: return "CARROT(" + getItemCount(ITEM_CARROT) + ")";
      case WEP_POTATO: return "POTATO(" + getItemCount(ITEM_POTATO) + ")";
      default: return "BAT";
    }
  }

  private void drawHud(Canvas c, float dp) {
    float pad = 10f * dp, pW = 198f * dp, pH = 98f * dp;
    tmpR1.set(pad, pad, pad + pW, pad + pH);
    drawPanelBox(c, dp, tmpR1, 0xe629303d, 0xff495366, 5f);
    drawStatusBar(c, dp, "HEALTH",  iconHeart,   health,        0xffd84343, 0xffed6f6f, pad + 10f * dp, pad + 19f * dp);
    drawStatusBar(c, dp, "HUNGER",  iconHunger,  hunger,        0xffe0a332, 0xfff5c458, pad + 10f * dp, pad + 42f * dp);
    drawStatusBar(c, dp, "THIRST",  iconThirst,  thirst,        0xff3b8de5, 0xff6cb1f5, pad + 10f * dp, pad + 65f * dp);
    drawStatusBar(c, dp, "STAMINA", iconStamina, (int) stamina, 0xff44b85e, 0xff7ae08e, pad + 10f * dp, pad + 88f * dp);

    float qY = pad + pH + 6f * dp, qH = 22f * dp, qW = 63f * dp, qGap = 4.5f * dp;
    int medCnt = getItemCount(ITEM_MEDKIT) + getItemCount(ITEM_BANDAGE) + getItemCount(ITEM_RAGS) + getItemCount(ITEM_ALCOHOL)
        + getItemCount(ITEM_ANTIBIOTICS) + getItemCount(ITEM_SPLINT) + getItemCount(ITEM_MILK);
    int foodCnt = getItemCount(ITEM_BERRIES) + getItemCount(ITEM_RATION) + getItemCount(ITEM_COOKED_FISH)
        + getItemCount(ITEM_COOKED_MEAT) + getItemCount(ITEM_BREAD) + getItemCount(ITEM_BAKED_POTATO)
        + getItemCount(ITEM_CARROT) + getItemCount(ITEM_EGG);
    int waterCnt = getItemCount(ITEM_WATER) + getItemCount(ITEM_MILK);
    boolean needHeal = bleeding || infected || fractured || health < 70;
    boolean needFood = hunger < 50;
    boolean needWater = thirst < 50;

    quickHealRect.set(pad, qY, pad + qW, qY + qH);
    quickEatRect.set(quickHealRect.right + qGap, qY, quickHealRect.right + qGap + qW, qY + qH);
    quickDrinkRect.set(quickEatRect.right + qGap, qY, quickEatRect.right + qGap + qW, qY + qH);

    drawSmallButton(c, dp, quickHealRect, "HEAL:" + medCnt, needHeal ? 0xe682272d : 0xe629303d, 8f);
    drawSmallButton(c, dp, quickEatRect, "EAT:" + foodCnt, needFood ? 0xe67a561e : 0xe629303d, 8f);
    drawSmallButton(c, dp, quickDrinkRect, "H2O:" + waterCnt, needWater ? 0xe61e4b7a : 0xe629303d, 8f);

    int w = getWidth();
    float midX = w / 2f;
    boolean isNight = (dayTime >= 0.65f || dayTime < 0.08f);
    boolean isDusk = (dayTime >= 0.50f && dayTime < 0.65f);
    boolean isDawn = (dayTime >= 0.08f && dayTime < 0.22f);

    float secLeftInPhase;
    String phaseName;
    if (isNight) {
      phaseName = "NIGHT";
      float prog = (dayTime >= 0.65f) ? (dayTime - 0.65f) : (dayTime + 0.35f);
      secLeftInPhase = Math.max(0f, (0.43f - prog) * 260f);
    } else if (isDusk) {
      phaseName = "DUSK";
      secLeftInPhase = Math.max(0f, (0.65f - dayTime) * 260f);
    } else if (isDawn) {
      phaseName = "DAWN";
      secLeftInPhase = Math.max(0f, (0.22f - dayTime) * 260f);
    } else {
      phaseName = "DAY";
      secLeftInPhase = Math.max(0f, (0.50f - dayTime) * 260f);
    }

    int mRem = ((int) secLeftInPhase) / 60, sRem = ((int) secLeftInPhase) % 60;
    String clockTxt = String.format(Locale.US, "DAY %d  •  %s  %02d:%02d", dayCount, phaseName, mRem, sRem);
    uiPaint.setTextSize(11f * dp);
    float ctw = uiPaint.measureText(clockTxt);
    tmpR1.set(midX - ctw / 2f - 10f * dp, pad, midX + ctw / 2f + 10f * dp, pad + 24f * dp);
    drawPanelBox(c, dp, tmpR1, isNight ? 0xe61b2438 : (isDusk ? 0xe63d231b : 0xe6243b2a), isNight ? 0xff4a6f9e : (isDusk ? 0xffbf6a3b : 0xff5fb375), 5f);
    uiPaint.setTextAlign(Paint.Align.CENTER);
    drawShadowTextCol(c, clockTxt, midX, pad + 16f * dp, dp, isNight ? 0xff9ec8f5 : (isDusk ? 0xffffb07a : 0xffa8f59c));
    uiPaint.setTextAlign(Paint.Align.LEFT);

    float tX = pad + pW + 12f * dp;
    uiPaint.setTextSize(10.5f * dp);
    String repStr = GameFactions.playerReputation < 0 ? (" Rep: " + GameFactions.playerReputation) : (GameFactions.playerReputation > 0 ? (" Rep: +" + GameFactions.playerReputation) : "");
    String btyStr = GameFactions.activeBountyName != null ? (" | Bounty: " + GameFactions.activeBountyName) : "";
    drawShadowTextCol(c, "$" + getItemCount(ITEM_CASH) + "  •  W:" + wood + " S:" + stone + "  •  K:" + kills + repStr + btyStr,
        tX, pad + 14f * dp, dp, GameFactions.playerReputation < -5 ? 0xffff7a7a : 0xff8ce06c);
    GameSettlements.Npc activeComp = settlementManager.getActiveCompanion();
    GameSettlements.Settlement localSet = GameSettlements.getSettlementAt(px, py);
    GameDirector.MegaSettlement megaSet = GameDirector.getExpandedSettlementAt(px, py);

    uiPaint.setTextSize(9f * dp);
   
    String cityTxt = null;
    if (isCityAt(px, py)) {
      long ck = getCityKeyAt(px, py);
      if (clearedCities.contains(ck)) cityTxt = "City (Cleared ✓)";
      else {
        Integer kObj = cityZombieKills.get(ck);
        cityTxt = "City Overrun (" + (kObj != null ? kObj : 0) + "/" + CITY_CLEAR_TARGET + ")";
      }
    }
    String locTxt = (localSet != null) ? ("Safe: " + localSet.name)
        : (megaSet != null ? ("Safe: " + megaSet.name + " • " + megaSet.subtitle)
        : (cityTxt != null ? cityTxt
        : ((getBiome(px, py) == BIOME_SNOW) ? "Snowfall" : (raining ? "Rainstorm" : "Wilds"))));
    String rightTxt = (activeJobId >= 0) ? ("Job: " + JOB_TITLES[activeJobId] + (isJobComplete(activeJobId) ? " [CLAIM]" : ""))
        : ((activeComp != null) ? ("Comp: " + activeComp.name) : ("Hand: " + getWeaponShortLabel() + " [G]"));
    int subCol = (activeJobId >= 0 && isJobComplete(activeJobId)) ? 0xffffd859
        : ((activeComp != null && activeComp.downed) ? 0xffff7a7a : ((localSet != null || megaSet != null) ? 0xff7ae070 : (raining ? 0xff8ed2ff : 0xffcfd8e6)));
    drawShadowTextCol(c, locTxt + "  |  " + rightTxt + (hasFlashlight ? "  |  Light: " + (int) battery + "%" : ""),
        tX, pad + 28f * dp, dp, subCol);

    if (activeComp != null) {
      float compY = pad + pH + 6f * dp, compW = 60f * dp;
      float compX = pad + pW + 12f * dp;
      compFollowRect.set(compX, compY, compX + compW, compY + qH);
      compGearRect.set(compFollowRect.right + qGap, compY, compFollowRect.right + qGap + compW, compY + qH);
      compTalkRect.set(compGearRect.right + qGap, compY, compGearRect.right + qGap + compW, compY + qH);

      drawSmallButton(c, dp, compFollowRect, activeComp.waiting ? "WAITING" : "FOLLOW", activeComp.waiting ? 0xe66e4a22 : 0xe62d6635, 8f);
      drawSmallButton(c, dp, compGearRect, "PACK", 0xe629303d, 8f);
      drawSmallButton(c, dp, compTalkRect, "TALK", 0xe63b4a5e, 8f);
    } else {
      compFollowRect.set(0, 0, 0, 0); compGearRect.set(0, 0, 0, 0); compTalkRect.set(0, 0, 0, 0);
    }

    float mX = tX, mY = pad + 35f * dp, mSz = 25f * dp, mGap = 5f * dp;
    if (bleeding) {
      drawMoodleBadge(c, dp, mX, mY, mSz, moodleBleed, "BLEED", 0xff7a1e24, 0xffff5e5e);
      mX += mSz + mGap;
    }
    if (infected) {
      drawMoodleBadge(c, dp, mX, mY, mSz, moodleInfect, "INF " + (int) infectionProgress + "%", 0xff285923, 0xff7ee85a);
      mX += mSz + mGap;
    }
    if (healingRegenTimer > 0f && !bleeding) {
      drawMoodleBadge(c, dp, mX, mY, mSz, iconHeart, "REGEN " + (int) Math.ceil(healingRegenTimer) + "s", 0xff23522b, 0xff7ae08e);
      mX += mSz + mGap;
    }
    if (stamina < 25f) {
      drawMoodleBadge(c, dp, mX, mY, mSz, moodleExhaust, "EXHAUST", 0xff6b4d1b, 0xffffc44d);
      mX += mSz + mGap;
    }
    if (wetness >= 30f || coldLevel >= 35f) {
      drawMoodleBadge(c, dp, mX, mY, mSz, moodleCold, "COLD " + (int) Math.max(wetness, coldLevel) + "%", 0xff1e456e, 0xff6bc7ff);
      mX += mSz + mGap;
    }
    if (fractured) {
      drawMoodleBadge(c, dp, mX, mY, mSz, moodleFracture, "FRACT", 0xff5e361c, 0xfff59d56);
      mX += mSz + mGap;
    }
    if (isOverencumbered()) {
      drawMoodleBadge(c, dp, mX, mY, mSz, moodleEncumb, "HEAVY", 0xff5c2828, 0xffff8866);
      mX += mSz + mGap;
    }

    if (hintFadeTimer > 0.02f) {
      int ha = (int) (hintFadeTimer * 255f);
      uiPaint.setTextSize(9f * dp);
      String txt = usedKeyboardOrMouse
          ? "WASD:Move E:Interact/Fill/Market G:Tool M:Map I:Bag C:Craft B:Build [✕]"
          : "Fill Empty Bottles at lakes • Talk to Settlement traders to Buy Guns & Sell! [✕]";
      hintRect.set(tX - 4f * dp, pad + 78f * dp, tX + uiPaint.measureText(txt) + 6f * dp, pad + 96f * dp);
      uiPaint.setColor((ha << 24) & 0xbb000000); c.drawText(txt, tX + 1f * dp, pad + 90f * dp, uiPaint);
      uiPaint.setColor((ha << 24) | 0x00eef3fa); c.drawText(txt, tX, pad + 89f * dp, uiPaint);
    } else hintRect.set(0, 0, 0, 0);
  }

  private void drawMoodleBadge(Canvas c, float dp, float x, float y, float sz, Bitmap icon, String lbl, int bg, int border) {
    tmpR1.set(x, y, x + sz, y + sz);
    drawPanelBox(c, dp, tmpR1, bg, border, 5f);
    float icSz = sz * 0.62f;
    srcRect.set(0, 0, icon.getWidth(), icon.getHeight());
    dstRect.set(tmpR1.centerX() - icSz / 2f, tmpR1.centerY() - icSz / 2f, tmpR1.centerX() + icSz / 2f, tmpR1.centerY() + icSz / 2f);
    c.drawBitmap(icon, srcRect, dstRect, spritePaint);
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(6.5f * dp);
    drawShadowTextCol(c, lbl, tmpR1.centerX(), tmpR1.bottom + 8.5f * dp, dp, border);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private void drawJoystick(Canvas c, float dp) {
    float maxR = 46f * dp;
    uiPaint.setColor(0x33ffffff);
    c.drawCircle(joyOriginX, joyOriginY, maxR, uiPaint);
    uiPaint.setStyle(Paint.Style.STROKE);
    uiPaint.setStrokeWidth(1.5f * dp);
    uiPaint.setColor(0x55a8f59c);
    c.drawCircle(joyOriginX, joyOriginY, maxR * 0.90f, uiPaint);
    uiPaint.setStyle(Paint.Style.FILL);
    float kx = joyOriginX + joyX * maxR, ky = joyOriginY + joyY * maxR;
    uiPaint.setColor(Math.hypot(joyX, joyY) > 0.90f ? 0xaa8ce06c : 0x88ffffff);
    c.drawCircle(kx, ky, 16f * dp, uiPaint);
  }

  private void drawMinimap(Canvas c, int w, float dp, float rSafe) {
    float sz = 82f * dp, mL = w - sz - rSafe, mT = 10f * dp;
    minimapRect.set(mL, mT, mL + sz, mT + sz);
    drawMapContents(c, dp, minimapRect, 260f, true);
    drawSettingsButton(c, dp, mL - 36f * dp, mT, 30f * dp, 28f * dp);

    if (hasFlashlight) {
      lightBtnRect.set(mL - 54f * dp, mT + 34f * dp, mL - 6f * dp, mT + 60f * dp);
      drawSmallButton(c, dp, lightBtnRect, (flashlightOn ? "ON " : "") + (int) battery + "%",
          flashlightOn ? 0xe6695f20 : 0xe629303d, 8.5f);
    } else {
      lightBtnRect.set(0, 0, 0, 0);
    }
    uiPaint.setTextSize(8f * dp);
    drawShadowText(c, usedKeyboardOrMouse ? "MAP [M]" : "MAP", minimapRect.left + 4f * dp, minimapRect.top + 9.5f * dp, dp);
  }

  private void drawFullMapModal(Canvas c, int w, int h, float dp) {
    uiPaint.setColor(0xaa080b10); c.drawRect(0, 0, w, h, uiPaint);
    float mW = Math.min(w - 28f * dp, 520f * dp), mH = Math.min(h - 18f * dp, 304f * dp);
    float mL = (w - mW) / 2f, mT = (h - mH) / 2f;
    modalRect.set(mL, mT, mL + mW, mT + mH);
    drawMapContents(c, dp, modalRect, mapRange, false);

    modalCloseRect.set(mL + mW - 32f * dp, mT + 8f * dp, mL + mW - 8f * dp, mT + 32f * dp);
    drawSmallButton(c, dp, modalCloseRect, "✕", 0xff4b3236, 12f);

    uiPaint.setTextSize(10f * dp);
    drawShadowTextCol(c, "MAP (Drag to Pan • Zoom: " + (int) mapRange + "m)", mL + 10f * dp, mT + 18f * dp, dp, 0xffd5dde8);

    float bH = 24f * dp, bY = mT + mH - bH - 8f * dp, gap = 4f * dp;
    float bw = (mW - 20f * dp - gap * 5f) / 6f;
    mapCenterRect.set(mL + 10f * dp, bY, mL + 10f * dp + bw, bY + bH);
    mapZoomInRect.set(mapCenterRect.right + gap, bY, mapCenterRect.right + gap + bw, bY + bH);
    mapZoomOutRect.set(mapZoomInRect.right + gap, bY, mapZoomInRect.right + gap + bw, bY + bH);
    mapAddWpHereRect.set(mapZoomOutRect.right + gap, bY, mapZoomOutRect.right + gap + bw, bY + bH);
    mapAddWpPinRect.set(mapAddWpHereRect.right + gap, bY, mapAddWpHereRect.right + gap + bw, bY + bH);
    mapDelWpRect.set(mapAddWpPinRect.right + gap, bY, mapAddWpPinRect.right + gap + bw, bY + bH);

    drawSmallButton(c, dp, mapCenterRect, "ME", 0xe6293b52, 8.5f);
    drawSmallButton(c, dp, mapZoomInRect, "ZOOM+", 0xe62e3847, 8f);
    drawSmallButton(c, dp, mapZoomOutRect, "ZOOM-", 0xe62e3847, 8f);
    drawSmallButton(c, dp, mapAddWpHereRect, "+PIN ME", 0xe62d6635, 7.8f);
    drawSmallButton(c, dp, mapAddWpPinRect, "+PIN +", 0xe67a561e, 7.8f);
    drawSmallButton(c, dp, mapDelWpRect, "DEL PIN", 0xe66e3236, 7.8f);
  }

  private void drawMapContents(Canvas c, float dp, RectF targetRect, float rng, boolean mini) {
    drawPanelBox(c, dp, targetRect, 0xeb1b3016, 0xff495366, 5f);
    minimapClip.reset(); minimapClip.addRoundRect(targetRect, 5f * dp, 5f * dp, Path.Direction.CW);
    c.save(); c.clipPath(minimapClip);
    float centerX = mini ? px : mapCamX;
    float centerY = mini ? py : mapCamY;
    float sz = Math.min(targetRect.width(), targetRect.height());
    float cx = targetRect.centerX(), cy = targetRect.centerY(), sc = (sz / 2f) / rng;
    int stepG = mini ? 2 : Math.max(2, (int) Math.ceil(rng / 300f));
    float halfSpanX = (targetRect.width() / 2f) / sc;
    float halfSpanY = (targetRect.height() / 2f) / sc;
    int gsX = (int) Math.floor((centerX - halfSpanX) / GRID_SIZE);
    int geX = (int) Math.floor((centerX + halfSpanX) / GRID_SIZE);
    int gsY = (int) Math.floor((centerY - halfSpanY) / GRID_SIZE);
    int geY = (int) Math.floor((centerY + halfSpanY) / GRID_SIZE);
    gsX = (gsX / stepG) * stepG;
    gsY = (gsY / stepG) * stepG;
    float gs = Math.max(1.2f * dp, GRID_SIZE * stepG * sc);
    for (int gx = gsX; gx <= geX; gx += stepG) for (int gy = gsY; gy <= geY; gy += stepG) {
      float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;
      int biome = getBiome(wx, wy);
      if (isHighwayTile(gx, gy)) {
        uiPaint.setColor(0xff3b4048);
        float mx = cx + (wx - centerX) * sc, my = cy + (wy - centerY) * sc;
        c.drawRect(mx - gs * 0.55f, my - gs * 0.55f, mx + gs * 0.55f, my + gs * 0.55f, uiPaint);
      } else if (isLakeTile(gx, gy)) {
        uiPaint.setColor(biome == BIOME_SNOW ? 0xff70a5cc : 0xff2876bf);
        float mx = cx + (wx - centerX) * sc, my = cy + (wy - centerY) * sc;
        c.drawRect(mx - gs * 0.55f, my - gs * 0.55f, mx + gs * 0.55f, my + gs * 0.55f, uiPaint);
      } else if (biome == BIOME_CITY || isCityTile(gx, gy)) {
        int lx = (gx + 8) & 15, ly = (gy + 8) & 15;
        if (isCityBuildingTile(gx, gy) || isCityRoad(lx, ly)) {
          uiPaint.setColor(isCityBuildingTile(gx, gy) ? 0xff6b727d : 0xff3b4048);
          float mx = cx + (wx - centerX) * sc, my = cy + (wy - centerY) * sc;
          c.drawRect(mx - gs * 0.5f, my - gs * 0.5f, mx + gs * 0.5f, my + gs * 0.5f, uiPaint);
        }
      } else if (isForestPathTile(gx, gy)) {
        uiPaint.setColor(0xff5e482e);
        float mx = cx + (wx - centerX) * sc, my = cy + (wy - centerY) * sc;
        c.drawRect(mx - gs * 0.5f, my - gs * 0.5f, mx + gs * 0.5f, my + gs * 0.5f, uiPaint);
      } else if (!mini && biome != BIOME_FOREST) {
        uiPaint.setColor(biome == BIOME_SNOW ? 0x33dce8f5 : 0x33d9c382);
        float mx = cx + (wx - centerX) * sc, my = cy + (wy - centerY) * sc;
        c.drawRect(mx - gs * 0.55f, my - gs * 0.55f, mx + gs * 0.55f, my + gs * 0.55f, uiPaint);
      }
    }
    uiPaint.setColor(0x20ffffff); c.drawLine(cx, targetRect.top, cx, targetRect.bottom, uiPaint); c.drawLine(targetRect.left, cy, targetRect.right, cy, uiPaint);
    int rMinX = floorDiv((int) Math.floor((centerX - halfSpanX - 384f) / 256f), 3);
    int rMaxX = floorDiv((int) Math.floor((centerX + halfSpanX + 384f) / 256f), 3);
    int rMinY = floorDiv((int) Math.floor((centerY - halfSpanY - 384f) / 256f), 3);
    int rMaxY = floorDiv((int) Math.floor((centerY + halfSpanY + 384f) / 256f), 3);
    for (int rx = rMinX; rx <= rMaxX; rx++) {
      for (int ry = rMinY; ry <= rMaxY; ry++) {
        if (!isCitySector(rx * 3, ry * 3)) continue;
        float cityCx = (rx * 3 + 1) * 256f, cityCy = (ry * 3 + 1) * 256f;
        float csx = cx + (cityCx - centerX) * sc, csy = cy + (cityCy - centerY) * sc;
        float hw = 384f * sc;
        boolean cleared = clearedCities.contains(gridKey(rx, ry));

        uiPaint.setColor(cleared ? 0x1a5eff82 : 0x14ff5555);
        c.drawRect(csx - hw, csy - hw, csx + hw, csy + hw, uiPaint);
        uiPaint.setStyle(Paint.Style.STROKE);
        uiPaint.setStrokeWidth(1.2f * dp);
        uiPaint.setColor(cleared ? 0x995eff82 : 0x88ff5555);
        c.drawRect(csx - hw, csy - hw, csx + hw, csy + hw, uiPaint);
        uiPaint.setStyle(Paint.Style.FILL);

        if (!mini) {
          String cName = getCityName(rx, ry) + (cleared ? " ✓" : "");
          float lblY = (hw > 22f * dp) ? (csy - 4f * dp) : (csy - hw - 4f * dp);
          uiPaint.setTextAlign(Paint.Align.CENTER);
          uiPaint.setTextSize(8.5f * dp);
          float tw = uiPaint.measureText(cName);
          tmpR1.set(csx - tw / 2f - 4f * dp, lblY - 8.5f * dp, csx + tw / 2f + 4f * dp, lblY + 2.5f * dp);
          uiPaint.setColor(0xbb10151c);
          c.drawRoundRect(tmpR1, 3f * dp, 3f * dp, uiPaint);
          drawShadowTextCol(c, cName, csx, lblY, dp, cleared ? 0xff5eff82 : 0xffff6b6b);
          uiPaint.setTextAlign(Paint.Align.LEFT);
        }
      }
    }

    for (GameSettlements.Settlement st : GameSettlements.SETTLEMENTS) {
      float dx = st.cx - centerX, dy = st.cy - centerY;
      if (Math.abs(dx) <= halfSpanX + st.halfW && Math.abs(dy) <= halfSpanY + st.halfH) {
        float sx = cx + dx * sc, sy = cy + dy * sc;
        float sw = Math.max(3f * dp, st.halfW * sc), sh = Math.max(3f * dp, st.halfH * sc);
        uiPaint.setColor(0x35388ee6);
        c.drawRect(sx - sw, sy - sh, sx + sw, sy + sh, uiPaint);
        uiPaint.setColor(0xff5cb5ff);
        c.drawCircle(sx, sy, 3.0f * dp, uiPaint);
        if (!mini) {
          uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(8f * dp);
          drawShadowTextCol(c, st.name, sx, sy - sh - 3f * dp, dp, 0xff8cd0ff);
          uiPaint.setTextAlign(Paint.Align.LEFT);
        }
      }
    }
    if (GameDirector.MEGA_SETTLEMENTS != null) {
      for (GameDirector.MegaSettlement ms : GameDirector.MEGA_SETTLEMENTS) {
        float dx = ms.cx - centerX, dy = ms.cy - centerY;
        if (Math.abs(dx) <= halfSpanX + ms.halfW && Math.abs(dy) <= halfSpanY + ms.halfH) {
          float sx = cx + dx * sc, sy = cy + dy * sc;
          float sw = Math.max(3f * dp, ms.halfW * sc), sh = Math.max(3f * dp, ms.halfH * sc);
          uiPaint.setColor(0x35388ee6);
          c.drawRect(sx - sw, sy - sh, sx + sw, sy + sh, uiPaint);
          uiPaint.setColor(0xff5cb5ff);
          c.drawCircle(sx, sy, 3.0f * dp, uiPaint);
          if (!mini) {
            uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(8f * dp);
            drawShadowTextCol(c, ms.name, sx, sy - sh - 3f * dp, dp, 0xff8cd0ff);
            uiPaint.setTextAlign(Paint.Align.LEFT);
          }
        }
      }
    }
    for (GameFactions.FactionCamp fc : factionManager.camps) {
      float dx = fc.x - centerX, dy = fc.y - centerY;
      if (Math.abs(dx) <= halfSpanX + 60f && Math.abs(dy) <= halfSpanY + 60f) {
        float sx = cx + dx * sc, sy = cy + dy * sc;
        if (!fc.discovered) {
          uiPaint.setColor(0xbb1e2530);
          c.drawCircle(sx, sy, 5.0f * dp, uiPaint);
          uiPaint.setStyle(Paint.Style.STROKE);
          uiPaint.setStrokeWidth(1.0f * dp);
          uiPaint.setColor(0xffb8c7db);
          c.drawCircle(sx, sy, 5.0f * dp, uiPaint);
          uiPaint.setStyle(Paint.Style.FILL);
          uiPaint.setTextAlign(Paint.Align.CENTER);
          uiPaint.setTextSize(mini ? 6.5f * dp : 8.0f * dp);
          drawShadowTextCol(c, "?", sx, sy + 2.8f * dp, dp, 0xffffe27a);
          uiPaint.setTextAlign(Paint.Align.LEFT);
        } else {
          int col = (fc.type == GameFactions.TYPE_RAIDER) ? 0xffff4444 : 0xffffe24d;
          uiPaint.setColor(col);
          c.drawRect(sx - 3f * dp, sy - 3f * dp, sx + 3f * dp, sy + 3f * dp, uiPaint);
          if (!mini) {
            uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(7.5f * dp);
            drawShadowTextCol(c, fc.name, sx, sy - 5f * dp, dp, col);
            uiPaint.setTextAlign(Paint.Align.LEFT);
          }
        }
      }
    }
    for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
      if (!fn.alive || !fn.isBountyTarget) continue;
      float dx = fn.x - centerX, dy = fn.y - centerY;
      if (Math.abs(dx) <= halfSpanX + 40f && Math.abs(dy) <= halfSpanY + 40f) {
        float sx = cx + dx * sc, sy = cy + dy * sc;
        uiPaint.setColor(0xffffd859);
        c.drawCircle(sx, sy, 4.0f * dp, uiPaint);
        if (!mini) {
          uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(7.5f * dp);
          drawShadowTextCol(c, "★ BOUNTY TARGET", sx, sy - 6f * dp, dp, 0xffffd859);
          uiPaint.setTextAlign(Paint.Align.LEFT);
        }
      }
    }

    for (GameBuildings.Building b : buildingManager.buildings) {
      float dx = (b.x + b.w / 2f) - centerX, dy = (b.y + b.h / 2f) - centerY;
      if (Math.abs(dx) <= halfSpanX && Math.abs(dy) <= halfSpanY) {
        boolean isLooted = isBuildingLooted(b) && !isInsideAnySafeZone(b.x + b.w / 2f, b.y + b.h / 2f, 4f);
        if (isLooted) uiPaint.setColor(0xff5a626e);
        else if (GameBuildings.isCabin(b.type, b.biome, b.name)) uiPaint.setColor(0xffffd859);
        else if (b.type == GameBuildings.TYPE_GAS_STATION) uiPaint.setColor(0xff5eff82);
        else uiPaint.setColor(b.biome == GameBuildings.BIOME_DESERT ? 0xffc86a3d : (b.biome == GameBuildings.BIOME_SNOW ? 0xff4d6d8f : 0xffa83232));
        float bx = cx + dx * sc, by = cy + dy * sc;
        float bwSc = Math.max(2.0f * dp, (b.w / 2f) * sc), bhSc = Math.max(1.8f * dp, (b.h / 2f) * sc);
        c.drawRect(bx - bwSc, by - bhSc, bx + bwSc, by + bhSc, uiPaint);
        if (!mini && isLooted) {
          uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(7f * dp);
          drawShadowTextCol(c, "✓", bx, by + 2.5f * dp, dp, 0xffd5dde8);
          uiPaint.setTextAlign(Paint.Align.LEFT);
        }
      }
    }

   if (mini) {
      int sX = (int) Math.floor((centerX - halfSpanX) / TREE_CELL), eX = (int) Math.floor((centerX + halfSpanX) / TREE_CELL);
      int sY = (int) Math.floor((centerY - halfSpanY) / TREE_CELL), eY = (int) Math.floor((centerY + halfSpanY) / TREE_CELL);
      uiPaint.setColor(0xff3e8234);
      for (int tx = sX; tx <= eX; tx++) for (int ty = sY; ty <= eY; ty++) {
        int hash = cellHash(tx, ty);
        if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.contains(gridKey(tx, ty))) continue;
        float wx = treeWorldX(tx, hash), wy = treeWorldY(ty, hash);
        c.drawCircle(cx + (wx - centerX) * sc, cy + (wy - centerY) * sc, 1.3f * dp, uiPaint);
      }
    }

    for (FarmCrop fc : farmCrops.values()) {
      float dx = (fc.gx + 0.5f) * GRID_SIZE - centerX, dy = (fc.gy + 0.5f) * GRID_SIZE - centerY;
      if (Math.abs(dx) <= halfSpanX && Math.abs(dy) <= halfSpanY) {
        uiPaint.setColor(fc.stage >= 3 ? 0xffffd859 : 0xff6e4a2b);
        c.drawRect(cx + dx * sc - 1.2f * dp, cy + dy * sc - 1.2f * dp, cx + dx * sc + 1.2f * dp, cy + dy * sc + 1.2f * dp, uiPaint);
      }
    }

    for (Structure st : structures.values()) {
      float dx = (st.gx + 0.5f) * GRID_SIZE - centerX, dy = (st.gy + 0.5f) * GRID_SIZE - centerY;
      if (Math.abs(dx) > halfSpanX || Math.abs(dy) > halfSpanY) continue;
      uiPaint.setColor(st.type == ST_BED ? 0xffff6b6b : (st.type == ST_FIRE ? 0xffffd24d : (st.type == ST_CHEST ? 0xffffbb33 : (st.type == ST_COLLECTOR ? 0xff4ec7ff : (st.type == ST_GATE ? 0xff80ffea : (st.type == ST_TOWER ? 0xffff77ff : 0xffc78a4e))))));
      float hs = 1.7f * dp; c.drawRect(cx + dx * sc - hs, cy + dy * sc - hs, cx + dx * sc + hs, cy + dy * sc + hs, uiPaint);
    }

    if (hasBedSpawn) {
      float bdx = bedSpawnX - centerX, bdy = bedSpawnY - centerY;
      if (Math.abs(bdx) <= halfSpanX && Math.abs(bdy) <= halfSpanY) {
        uiPaint.setColor(0xff5eff82);
        c.drawCircle(cx + bdx * sc, cy + bdy * sc, 3.4f * dp, uiPaint);
        if (!mini) {
          uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(7.5f * dp);
          drawShadowTextCol(c, "BED", cx + bdx * sc, cy + bdy * sc - 5f * dp, dp, 0xff5eff82);
          uiPaint.setTextAlign(Paint.Align.LEFT);
        }
      }
    } else if (hasBasePlaced) {
      float bdx = baseCoreX - centerX, bdy = baseCoreY - centerY;
      if (Math.abs(bdx) <= halfSpanX && Math.abs(bdy) <= halfSpanY) {
        uiPaint.setColor(0xff5eff82);
        c.drawCircle(cx + bdx * sc, cy + bdy * sc, 3.2f * dp, uiPaint);
      }
    }

    for (Car car : cars) {
      float dx = car.x - centerX, dy = car.y - centerY;
      if (Math.abs(dx) <= halfSpanX && Math.abs(dy) <= halfSpanY) {
        uiPaint.setColor(car.working ? 0xff5eff82 : 0xffff9e4d);
        c.drawRect(cx + dx * sc - 2.5f * dp, cy + dy * sc - 1.8f * dp, cx + dx * sc + 2.5f * dp, cy + dy * sc + 1.8f * dp, uiPaint);
      }
    }

    for (GameSettlements.Npc n : settlementManager.npcs) {
      float dx = n.x - centerX, dy = n.y - centerY;
      if (Math.abs(dx) <= halfSpanX && Math.abs(dy) <= halfSpanY) {
        uiPaint.setColor(n.recruited ? 0xff5eff82 : 0xff6bd6ff);
        c.drawCircle(cx + dx * sc, cy + dy * sc, 2.2f * dp, uiPaint);
      }
    }

    for (Waypoint wp : waypoints) {
      float dx = wp.x - centerX, dy = wp.y - centerY;
      if (Math.abs(dx) <= halfSpanX + 20f && Math.abs(dy) <= halfSpanY + 20f) {
        float wx = cx + dx * sc, wy = cy + dy * sc;
        Path pin = new Path();
        pin.moveTo(wx, wy - 4.5f * dp);
        pin.lineTo(wx + 4f * dp, wy);
        pin.lineTo(wx, wy + 4.5f * dp);
        pin.lineTo(wx - 4f * dp, wy);
        pin.close();
        uiPaint.setColor(0xff10141c);
        c.drawCircle(wx, wy, 4.8f * dp, uiPaint);
        uiPaint.setColor(wp.color);
        c.drawPath(pin, uiPaint);
        if (!mini) {
          uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(8f * dp);
          drawShadowTextCol(c, wp.name, wx, wy - 6f * dp, dp, wp.color);
          uiPaint.setTextAlign(Paint.Align.LEFT);
        }
      }
    }

    float pMapX = cx + (px - centerX) * sc, pMapY = cy + (py - centerY) * sc;
    uiPaint.setColor(0xffffffff); c.drawCircle(pMapX, pMapY, 3.2f * dp, uiPaint);
    uiPaint.setColor(0xff389bff); c.drawCircle(pMapX, pMapY, 2.2f * dp, uiPaint);

    if (!mini) {
      uiPaint.setColor(0x99ffffff);
      uiPaint.setStrokeWidth(1.2f * dp);
      c.drawLine(cx - 7f * dp, cy, cx + 7f * dp, cy, uiPaint);
      c.drawLine(cx, cy - 7f * dp, cx, cy + 7f * dp, uiPaint);
      uiPaint.setStrokeWidth(1f);
    }
    c.restore();

    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.5f * dp); uiPaint.setColor(0xff495366);
    c.drawRoundRect(targetRect, 5f * dp, 5f * dp, uiPaint); uiPaint.setStyle(Paint.Style.FILL);
  }

  private void drawBottomButtons(Canvas c, int w, int h, float dp, float rSafe) {
    float padB = 10f * dp, bH = 30f * dp, y = h - bH - padB;
    float bW = usedKeyboardOrMouse ? 76f * dp : 64f * dp;
    float cW = usedKeyboardOrMouse ? 68f * dp : 58f * dp;
    float gW = usedKeyboardOrMouse ? 62f * dp : 54f * dp;
    float wW = usedKeyboardOrMouse ? 92f * dp : 78f * dp;
    float vW = usedKeyboardOrMouse ? 74f * dp : 64f * dp;

    buildBtnRect.set(w - rSafe - bW, y, w - rSafe, y + bH);
    craftBtnRect.set(buildBtnRect.left - 5f * dp - cW, y, buildBtnRect.left - 5f * dp, y + bH);
    bagBtnRect.set(craftBtnRect.left - 5f * dp - gW, y, craftBtnRect.left - 5f * dp, y + bH);
    gunBtnRect.set(bagBtnRect.left - 5f * dp - wW, y, bagBtnRect.left - 5f * dp, y + bH);
    carBtnRect.set(gunBtnRect.left - 5f * dp - vW, y, gunBtnRect.left - 5f * dp, y + bH);

    if (buildMode && health > 0) {
      demolishBtnRect.set(buildBtnRect.left, y - 28f * dp, buildBtnRect.right, y - 4f * dp);
      drawSmallButton(c, dp, demolishBtnRect, demolishMode ? "SALVAGE:ON" : "SALVAGE", demolishMode ? 0xe68c3232 : 0xe629303d, 8f);
    } else {
      demolishBtnRect.set(0, 0, 0, 0);
    }

    GameSettlements.Npc talkNpc = getNearbyNpc(px, py, 28f);
    GameFactions.FactionNpc nearbySurv = getNearbySurvivor(px, py, 34f);
    Car nearbyCar = getNearbyCar(px, py, 28f);
    Structure nearbyBed = getNearbyBed(px, py, 24f);
    Structure nearbyChest = getNearbyChest(px, py, 24f);
    TrashCan nearbyTrash = getNearbyTrashCan(px, py, 20f);
    boolean nearFireCook = isNearCampfire(px, py, 32f) && hasCookableFood();
    boolean nearWaterFill = isNearWaterSource() && getItemCount(ITEM_EMPTY_BOTTLE) > 0;
    boolean nearGasPump = getNearbyGasPump(px, py, 32f) != null && getItemCount(ITEM_GAS_EMPTY) > 0;

    Car activeCar = (drivenCar != null) ? drivenCar : ((nearbyCar != null && nearbyCar.working) ? nearbyCar : null);
    if (activeCar != null && health > 0) {
      trunkBtnRect.set(carBtnRect.left, y - 28f * dp, carBtnRect.right, y - 4f * dp);
      drawSmallButton(c, dp, trunkBtnRect, usedKeyboardOrMouse ? "TRUNK [T]" : "TRUNK", 0xe6694a22, 8f);
      if (activeCar.fuel < 99f) {
        chargeCarBtnRect.set(gunBtnRect.left, y - 28f * dp, gunBtnRect.right, y - 4f * dp);
        boolean hasGas = getItemCount(ITEM_GAS_FULL) > 0 || getNearbyGasPump(activeCar.x, activeCar.y, 38f) != null;
        drawSmallButton(c, dp, chargeCarBtnRect, usedKeyboardOrMouse ? "GAS+ [R]" : "GAS+", hasGas ? 0xe62d6635 : 0xe64d2b2b, 8f);
      } else {
        chargeCarBtnRect.set(0, 0, 0, 0);
      }
    } else {
      trunkBtnRect.set(0, 0, 0, 0);
      chargeCarBtnRect.set(0, 0, 0, 0);
    }

    String actionLabel = (drivenCar != null) ? "EXIT CAR"
        : (talkNpc != null ? (talkNpc.roleType == GameSettlements.ROLE_TRADER ? "MARKET [E]" : "TALK [E]")
        : (nearbySurv != null ? (usedKeyboardOrMouse ? "HELP [E]" : "HELP")
        : (isFishing ? (fishBite ? "CATCH !!" : "REEL IN")
        : (nearGasPump ? "PUMP [E]"
        : (nearWaterFill ? "FILL [E]"
        : (nearbyBed != null ? ((dayTime >= 0.48f || dayTime < 0.08f) ? "SLEEP [E]" : "BED [E]")
        : (nearbyChest != null ? "CHEST [E]"
        : (nearbyCar != null ? (nearbyCar.working ? "DRIVE [E]" : "FIX CAR")
        : (nearFireCook ? "COOK [E]"
        : (nearbyTrash != null ? "SEARCH [E]" : "ACT [E]"))))))))));
    int actBg = drivenCar != null ? 0xe62d6635
        : (talkNpc != null ? 0xe6265747
        : (nearbySurv != null ? 0xe67a641b
        : (nearGasPump ? 0xe62d6635
        : (nearWaterFill ? 0xe61e4b7a
        : (isFishing && fishBite ? 0xe6a66e14
        : (nearbyBed != null ? 0xe62b5c36
        : (nearbyChest != null ? 0xe6735222
        : (nearFireCook ? 0xe68c4d19 : 0xe6252d3a))))))));

    String wLabel = getWeaponShortLabel();
    drawSmallButton(c, dp, carBtnRect, actionLabel, actBg, 8.2f);
    drawSmallButton(c, dp, gunBtnRect, usedKeyboardOrMouse ? (wLabel + " [G]") : wLabel, 0xe65c4928, 7.2f);
    drawSmallButton(c, dp, bagBtnRect, usedKeyboardOrMouse ? "BAG [I]" : "BAG", isOverencumbered() ? 0xe66e2c2c : 0xe6293d38, 9.5f);
    drawSmallButton(c, dp, craftBtnRect, usedKeyboardOrMouse ? "CRAFT [C]" : "CRAFT", 0xe63b3324, 9.5f);
    if (health > 0 && drivenCar == null && !buildMode) {
      float sBtnSz = 56f * dp;
      float sBtnX = w - rSafe - sBtnSz;
      float sBtnY = y - sBtnSz - 10f * dp;
      shootBtnRect.set(sBtnX, sBtnY, sBtnX + sBtnSz, sBtnY + sBtnSz);

      boolean isGun = (currentWeapon == WEP_PISTOL);
      int ammo = getItemCount(ITEM_AMMO);
      boolean canShoot = !isGun || ammo > 0;
      int btnBg = isShootingButtonHeld ? 0xeecc3333 : (canShoot ? 0xdd8c2b2b : 0xaa423838);
      int borderCol = isShootingButtonHeld ? 0xffff7777 : (canShoot ? 0xffff5555 : 0xff776666);

      drawPanelBox(c, dp, shootBtnRect, btnBg, borderCol, 8f);
      uiPaint.setTextAlign(Paint.Align.CENTER);
      uiPaint.setTextSize(isGun ? 12f * dp : 11f * dp);
      drawShadowTextCol(c, isGun ? "FIRE" : "HIT", shootBtnRect.centerX(), shootBtnRect.centerY() + (isGun ? -1.5f * dp : 3.5f * dp), dp, 0xffffffff);
      if (isGun) {
        uiPaint.setTextSize(8.5f * dp);
        drawShadowTextCol(c, "(" + ammo + ")", shootBtnRect.centerX(), shootBtnRect.centerY() + 11f * dp, dp, ammo > 0 ? 0xffffd859 : 0xffff7a7a);
      }
      uiPaint.setTextAlign(Paint.Align.LEFT);
    } else {
      shootBtnRect.set(0, 0, 0, 0);
    }    drawSmallButton(c, dp, buildBtnRect, buildMode ? "BUILD:ON" : (usedKeyboardOrMouse ? "BUILD [B]" : "BUILD"), buildMode ? 0xe6367538 : 0xe629303d, 9.5f);
  }

  private void drawBuildToolbar(Canvas c, int h, float dp) {
    float pad = 10f * dp, availR = carBtnRect.left - 8f * dp;
    float sW = Math.min(36f * dp, (availR - pad - 32f * dp) / 9f), sH = 46f * dp;
    float startX = Math.max(pad, (availR - (sW * 9f + 32f * dp)) / 2f), topY = h - sH - pad;
    Bitmap[] icons = {woodWallBmp, stoneWallBmp, gateClosedBmp, campfireBmps[0], spikeTrapBmp, towerBmp, collectorBmps[2], chestBmp, bedBmp};
    String[] costs = {"2W", "2S", "3W1S", "4W2S", "2W1S", "8W6S", "3W2S", "4W", "6W"};
    String[] labels = {"Wall", "Stone", "Gate", "Fire", "Spike", "Tower", "Barrel", "Chest", "Bed"};
    for (int i = 0; i < 9; i++) {
      float sx = startX + i * (sW + 4f * dp);
      buildSlotRects[i].set(sx, topY, sx + sW, topY + sH);
      boolean sel = (!demolishMode && selectedStructure == i), afford = wood >= COST_W[i] && stone >= COST_S[i];
      drawPanelBox(c, dp, buildSlotRects[i], sel ? 0xf0315233 : 0xe6222833, sel ? 0xff7ae070 : (afford ? 0xff4e596e : 0xff6e3838), 5f);
      float icSz = 15f * dp;
      srcRect.set(0, 0, icons[i].getWidth(), icons[i].getHeight());
      dstRect.set(buildSlotRects[i].centerX() - icSz / 2f, topY + 4f * dp, buildSlotRects[i].centerX() + icSz / 2f, topY + 4f * dp + icSz);
      c.drawBitmap(icons[i], srcRect, dstRect, spritePaint);
      if (usedKeyboardOrMouse) {
        uiPaint.setTextAlign(Paint.Align.LEFT); uiPaint.setTextSize(6.5f * dp);
        drawShadowTextCol(c, String.valueOf(i + 1), sx + 2.5f * dp, topY + 9.5f * dp, dp, 0xff9fb0c7);
      }
      uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(7f * dp);
      drawShadowText(c, labels[i], buildSlotRects[i].centerX(), topY + 30f * dp, dp);
      drawShadowTextCol(c, costs[i], buildSlotRects[i].centerX(), topY + 41f * dp, dp, afford ? 0xffb3f0a8 : 0xffff7a7a);
    }
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }
private void drawChestModal(Canvas c, int w, int h, float dp) {
    uiPaint.setColor(0x99080b10); c.drawRect(0, 0, w, h, uiPaint);
    float mW = Math.min(w - 32f * dp, 440f * dp), mH = Math.min(h - 14f * dp, 260f * dp);
    float mL = (w - mW) / 2f, mT = (h - mH) / 2f;
    modalRect.set(mL, mT, mL + mW, mT + mH);
    drawPanelBox(c, dp, modalRect, 0xf5232934, 0xff526078, 9f);

    boolean isPack = (openCompanionPack != null);
    boolean isTrunk = (openTrunkCar != null);
    String title = isPack ? (openCompanionPack.name + "'s Pack") : (isTrunk ? "CAR TRUNK" : "STORAGE CRATE");
    uiPaint.setTextSize(14f * dp);
    drawShadowTextCol(c, title, mL + 14f * dp, mT + 20f * dp, dp, isPack ? 0xff6bd6ff : (isTrunk ? 0xff5eff82 : 0xffffc44d));
    
    modalCloseRect.set(mL + mW - 32f * dp, mT + 8f * dp, mL + mW - 8f * dp, mT + 30f * dp);
    drawSmallButton(c, dp, modalCloseRect, "✕", 0xff4b3236, 12f);

    float halfW = (mW - 28f * dp) / 2f;
    float gridT = mT + 30f * dp;
    InvSlot[] chestSlots = getOpenContainerSlots();
    
    drawSubGrid(c, dp, mL + 10f * dp, gridT, halfW, isTrunk ? "Trunk" : "Chest", chestSlots, chestSlotRects, selectedChestSlot);
    drawSubGrid(c, dp, mL + 18f * dp + halfW, gridT, halfW, "Backpack", inventory, invSlotRects, selectedInvSlot);

    float bH = 28f * dp, bY = mT + mH - bH - 10f * dp, gap = 4f * dp;
    float bw = (mW - 24f * dp - gap * 5f) / 6f;

    chestStoreOneRect.set(mL + 12f * dp, bY, mL + 12f * dp + bw, bY + bH);
    chestStoreStackRect.set(chestStoreOneRect.right + gap, bY, chestStoreOneRect.right + gap + bw, bY + bH);
    chestStoreAllRect.set(chestStoreStackRect.right + gap, bY, chestStoreStackRect.right + gap + bw, bY + bH);
    chestTakeOneRect.set(chestStoreAllRect.right + gap, bY, chestStoreAllRect.right + gap + bw, bY + bH);
    chestTakeStackRect.set(chestTakeOneRect.right + gap, bY, chestTakeOneRect.right + gap + bw, bY + bH);
    chestTakeAllRect.set(chestTakeStackRect.right + gap, bY, chestTakeStackRect.right + gap + bw, bY + bH);

    drawSmallButton(c, dp, chestStoreOneRect, "STORE 1", 0xff524029, 7.8f);
    drawSmallButton(c, dp, chestStoreStackRect, "STK ➔", 0xff634a26, 8f);
    drawSmallButton(c, dp, chestStoreAllRect, "ALL ➔", 0xff78592b, 8f);
    drawSmallButton(c, dp, chestTakeOneRect, "TAKE 1", 0xff2f5438, 7.8f);
    drawSmallButton(c, dp, chestTakeStackRect, "⬅ STK", 0xff32613b, 8f);
    drawSmallButton(c, dp, chestTakeAllRect, "⬅ ALL", 0xff397542, 8f);
  }


  private void drawSubGrid(Canvas c, float dp, float left, float top, float width, String title, InvSlot[] slots, RectF[] rects, int selIdx) {
    uiPaint.setTextSize(9.5f * dp);
    drawShadowTextCol(c, title, left + 2f * dp, top + 9f * dp, dp, 0xffcfd8e6);
    float gT = top + 13f * dp, gap = 3f * dp;
    int cols = INV_COLS, rows = INV_ROWS;
    float slotSz = Math.min(36f * dp, (width - gap * (cols - 1)) / cols);

    for (int r = 0; r < rows; r++) {
      for (int col = 0; col < cols; col++) {
        int i = r * cols + col;
        float sx = left + col * (slotSz + gap);
        float sy = gT + r * (slotSz + gap);
        rects[i].set(sx, sy, sx + slotSz, sy + slotSz);
        InvSlot sl = (slots != null && i < slots.length) ? slots[i] : null;
        boolean sel = (i == selIdx);
        drawPanelBox(c, dp, rects[i], sel ? 0xff3b4c5c : 0xff1a2029, sel ? 0xff8ce06c : 0xff3b4454, 4f);
        if (sl != null && !sl.isEmpty()) {
          Bitmap ic = itemIcons[sl.type];
          float icSz = slotSz * 0.54f;
          if (ic != null) {
            srcRect.set(0, 0, ic.getWidth(), ic.getHeight());
            dstRect.set(rects[i].centerX() - icSz / 2f, sy + 2.5f * dp, rects[i].centerX() + icSz / 2f, sy + 2.5f * dp + icSz);
            c.drawBitmap(ic, srcRect, dstRect, spritePaint);
          }
          String lbl = (sl.type == ITEM_CASH ? "$" : "x") + sl.count;
          uiPaint.setTextAlign(Paint.Align.RIGHT); uiPaint.setTextSize(sl.count >= 1000 ? 6.0f * dp : 7.0f * dp);
          drawShadowTextCol(c, lbl, sx + slotSz - 2f * dp, sy + slotSz - 2f * dp, dp, sl.type == ITEM_CASH ? 0xff8ce06c : 0xffffffff);
          uiPaint.setTextAlign(Paint.Align.LEFT);
        }
      }
    }
  }

  private void drawBackpackModal(Canvas c, int w, int h, float dp) {
    uiPaint.setColor(0x99080b10); c.drawRect(0, 0, w, h, uiPaint);
    float mW = Math.min(w - 48f * dp, 430f * dp), mH = Math.min(h - 20f * dp, 288f * dp);
    float mL = (w - mW) / 2f, mT = (h - mH) / 2f;
    modalRect.set(mL, mT, mL + mW, mT + mH);
    drawPanelBox(c, dp, modalRect, 0xf5232934, 0xff526078, 9f);

    uiPaint.setTextSize(16f * dp); drawShadowTextCol(c, "BACKPACK", mL + 16f * dp, mT + 25f * dp, dp, 0xff9be687);
    modalCloseRect.set(mL + mW - 36f * dp, mT + 10f * dp, mL + mW - 10f * dp, mT + 34f * dp);
    drawSmallButton(c, dp, modalCloseRect, "✕", 0xff4b3236, 13f);

    uiPaint.setTextSize(11f * dp);
    drawShadowTextCol(c, "Cash: $" + getItemCount(ITEM_CASH) + "   •   Items: 32 Slots", mL + 114f * dp, mT + 24f * dp, dp, 0xff8ce06c);

    float gridT = mT + 44f * dp, gap = 5f * dp;
    float slotSz = Math.min(40f * dp, (mW - 32f * dp - gap * (INV_COLS - 1)) / INV_COLS);
    float gridStartX = mL + (mW - (slotSz * INV_COLS + gap * (INV_COLS - 1))) / 2f;

    for (int r = 0; r < INV_ROWS; r++) {
      for (int col = 0; col < INV_COLS; col++) {
        int i = r * INV_COLS + col;
        float sx = gridStartX + col * (slotSz + gap);
        float sy = gridT + r * (slotSz + gap);
        invSlotRects[i].set(sx, sy, sx + slotSz, sy + slotSz);
        InvSlot sl = inventory[i];
        boolean sel = (i == selectedInvSlot);
        drawPanelBox(c, dp, invSlotRects[i], sel ? 0xff32485c : 0xff1a2029, sel ? 0xff8ce06c : 0xff3b4454, 5f);
        if (!sl.isEmpty()) {
          Bitmap ic = itemIcons[sl.type];
          float icSz = slotSz * 0.56f;
          if (ic != null) {
            srcRect.set(0, 0, ic.getWidth(), ic.getHeight());
            dstRect.set(invSlotRects[i].centerX() - icSz / 2f, sy + 5f * dp, invSlotRects[i].centerX() + icSz / 2f, sy + 5f * dp + icSz);
            c.drawBitmap(ic, srcRect, dstRect, spritePaint);
          }
          String lbl = (sl.type == ITEM_CASH ? "$" : "x") + sl.count;
          uiPaint.setTextAlign(Paint.Align.RIGHT); uiPaint.setTextSize(sl.count >= 1000 ? 7.0f * dp : 8.5f * dp);
          drawShadowTextCol(c, lbl, sx + slotSz - 3f * dp, sy + slotSz - 3.5f * dp, dp, sl.type == ITEM_CASH ? 0xff8ce06c : 0xffffffff);
          uiPaint.setTextAlign(Paint.Align.LEFT);
        }
      }
    }

    float footT = gridT + INV_ROWS * (slotSz + gap) + 4f * dp;
    InvSlot sel = (selectedInvSlot >= 0 && selectedInvSlot < INV_SLOTS) ? inventory[selectedInvSlot] : null;
    float bH = 26f * dp, bY = mT + mH - bH - 10f * dp;
    invSortRect.set(mL + mW - 76f * dp, bY, mL + mW - 16f * dp, bY + bH);

    if (sel != null && !sel.isEmpty()) {
      uiPaint.setTextSize(11.5f * dp);
      String valTag = ITEM_SELL_PRICE[sel.type] > 0 ? ("  •  Sell: $" + ITEM_SELL_PRICE[sel.type] + " ea") : "";
      drawShadowTextCol(c, ITEM_NAMES[sel.type] + valTag, mL + 16f * dp, footT + 11f * dp, dp, 0xffe8c266);
      uiPaint.setTextSize(9f * dp);
      drawShadowTextCol(c, ITEM_DESCS[sel.type], mL + 16f * dp, footT + 24f * dp, dp, 0xffb8c7db);

      boolean usable = (sel.type != ITEM_WOOD && sel.type != ITEM_STONE && sel.type != ITEM_SCRAP && sel.type != ITEM_AMMO && sel.type != ITEM_REPAIRKIT);
      boolean holdable = isHoldableItem(sel.type);
      invUseRect.set(mL + 16f * dp, bY, mL + 84f * dp, bY + bH);
      if (holdable) {
        invHoldRect.set(mL + 90f * dp, bY, mL + 162f * dp, bY + bH);
        invDropOneRect.set(mL + 168f * dp, bY, mL + 236f * dp, bY + bH);
        invDropAllRect.set(mL + 242f * dp, bY, mL + 314f * dp, bY + bH);
        drawSmallButton(c, dp, invUseRect, "USE", usable ? 0xff366e3d : 0xff272c36, 9.5f);
        drawSmallButton(c, dp, invHoldRect, "HOLD", 0xff2d4a66, 9.5f);
      } else {
        invHoldRect.set(0, 0, 0, 0);
        invDropOneRect.set(mL + 92f * dp, bY, mL + 168f * dp, bY + bH);
        invDropAllRect.set(mL + 174f * dp, bY, mL + 256f * dp, bY + bH);
        drawSmallButton(c, dp, invUseRect, "USE", usable ? 0xff366e3d : 0xff272c36, 10f);
      }
      drawSmallButton(c, dp, invDropOneRect, "DROP 1", 0xff59422b, 9f);
      drawSmallButton(c, dp, invDropAllRect, "DROP ALL", 0xff6e3236, 9f);
    } else {
      invUseRect.set(0, 0, 0, 0); invHoldRect.set(0, 0, 0, 0); invDropOneRect.set(0, 0, 0, 0); invDropAllRect.set(0, 0, 0, 0);
      uiPaint.setTextSize(10f * dp);
      drawShadowTextCol(c, "Tap slot to inspect • Double-tap slot to quick-use.", mL + 16f * dp, footT + 16f * dp, dp, 0xff8e9aad);
    }
    drawSmallButton(c, dp, invSortRect, "SORT", 0xff324157, 9.5f);
  }

  private void drawDialogueModal(Canvas c, int w, int h, float dp) {
    if (activeTalkNpc == null) return;
    uiPaint.setColor(0x99080b10); c.drawRect(0, 0, w, h, uiPaint);
    float mW = Math.min(w - 36f * dp, 480f * dp), mH = Math.min(h - 18f * dp, 276f * dp);
    float mL = (w - mW) / 2f, mT = (h - mH) / 2f;
    modalRect.set(mL, mT, mL + mW, mT + mH);
    drawPanelBox(c, dp, modalRect, 0xf5232934, 0xff526078, 9f);

    float portraitSz = 48f * dp;
    tmpR1.set(mL + 14f * dp, mT + 14f * dp, mL + 14f * dp + portraitSz, mT + 14f * dp + portraitSz);
    drawPanelBox(c, dp, tmpR1, 0xff161c24, 0xff3b4454, 5f);
    int style = Math.max(0, Math.min(npcRight.length - 1, activeTalkNpc.spriteStyle));
    Bitmap pB = npcRight[style][0];
    float sc = 2.4f * dp;
    srcRect.set(0, 0, pB.getWidth(), pB.getHeight());
    dstRect.set(tmpR1.centerX() - (pB.getWidth() * sc) / 2f, tmpR1.bottom - pB.getHeight() * sc - 2f * dp,
        tmpR1.centerX() + (pB.getWidth() * sc) / 2f, tmpR1.bottom - 2f * dp);
    c.drawBitmap(pB, srcRect, dstRect, spritePaint);

    float tL = tmpR1.right + 12f * dp;
    uiPaint.setTextSize(15f * dp);
    drawShadowTextCol(c, activeTalkNpc.name, tL, mT + 24f * dp, dp, 0xff8ce06c);
    uiPaint.setTextSize(10f * dp);
    drawShadowTextCol(c, activeTalkNpc.role + (activeTalkNpc.companionId >= 0 ? (" • " + GameSettlements.getPerkName(activeTalkNpc.companionId)) : ""),
        tL, mT + 39f * dp, dp, 0xffffc44d);
    uiPaint.setTextSize(8.5f * dp);
    drawShadowTextCol(c, activeTalkNpc.bio, tL, mT + 52f * dp, dp, 0xffa4b3c7);

    modalCloseRect.set(mL + mW - 34f * dp, mT + 8f * dp, mL + mW - 8f * dp, mT + 31f * dp);
    drawSmallButton(c, dp, modalCloseRect, "✕", 0xff4b3236, 12f);

    float boxT = mT + 68f * dp, boxH = 68f * dp;
    tmpR2.set(mL + 14f * dp, boxT, mL + mW - 14f * dp, boxT + boxH);
    drawPanelBox(c, dp, tmpR2, 0xff161a22, 0xff384252, 5f);

    String body = settlementManager.getDialogueBody(activeTalkNpc, dialogueBranch, dayTime, raining);
    uiPaint.setTextSize(9.5f * dp);
    drawWrappedText(c, dp, "\"" + body + "\"", tmpR2.left + 8f * dp, tmpR2.top + 16f * dp, tmpR2.width() - 16f * dp, 0xffffffff);

    float bY = boxT + boxH + 8f * dp, bH = 26f * dp, gap = 5f * dp;
    float rowW = (mW - 28f * dp - gap) / 2f;

    String b1 = "1. Ask about Outbreak";
    String b2 = "2. Ask for Rumors / Map";
    String b3 = (activeTalkNpc.companionId >= 0) ? ("3. Quest (" + activeTalkNpc.questKills + "/8)") : "3. Background Secret";
    String b4 = (activeTalkNpc.roleType == GameSettlements.ROLE_TRADER) ? "4. Market / Guns"
        : ((activeTalkNpc.companionId >= 0) ? (activeTalkNpc.recruited ? (activeTalkNpc.waiting ? "4. Resume Following" : "4. Wait Here") : "4. Recruit to Follow") : "4. Offer Favorite Food");

    dlgBtnRects[0].set(mL + 14f * dp, bY, mL + 14f * dp + rowW, bY + bH);
    dlgBtnRects[1].set(dlgBtnRects[0].right + gap, bY, dlgBtnRects[0].right + gap + rowW, bY + bH);
    dlgBtnRects[2].set(mL + 14f * dp, bY + bH + gap, mL + 14f * dp + rowW, bY + bH * 2f + gap);
    dlgBtnRects[3].set(dlgBtnRects[2].right + gap, bY + bH + gap, dlgBtnRects[2].right + gap + rowW, bY + bH * 2f + gap);

    drawSmallButton(c, dp, dlgBtnRects[0], b1, dialogueBranch == 1 ? 0xff2e593b : 0xff252c38, 8.5f);
    drawSmallButton(c, dp, dlgBtnRects[1], b2, dialogueBranch == 2 ? 0xff2e593b : 0xff252c38, 8.5f);
    drawSmallButton(c, dp, dlgBtnRects[2], b3, dialogueBranch == 3 ? 0xff2e593b : 0xff252c38, 8.5f);
    drawSmallButton(c, dp, dlgBtnRects[3], b4, 0xff3b4a5e, 8.5f);

    if (activeTalkNpc.companionId >= 0 && activeTalkNpc.recruited) {
      dlgBtnRects[4].set(mL + 14f * dp, bY + (bH + gap) * 2f, mL + 14f * dp + rowW, bY + bH * 3f + gap * 2f);
      dlgBtnRects[5].set(dlgBtnRects[4].right + gap, bY + (bH + gap) * 2f, dlgBtnRects[4].right + gap + rowW, bY + bH * 3f + gap * 2f);
      drawSmallButton(c, dp, dlgBtnRects[4], "5. Open Pack (32)", 0xff29384d, 8.5f);
      drawSmallButton(c, dp, dlgBtnRects[5], activeTalkNpc.atBase ? "6. Return to Party" : "6. Assign to My Base", 0xff593b2e, 8.5f);
    } else {
      dlgBtnRects[4].set(mL + 14f * dp, bY + (bH + gap) * 2f, mL + mW - 14f * dp, bY + bH * 3f + gap * 2f);
      dlgBtnRects[5].set(0, 0, 0, 0);
      drawSmallButton(c, dp, dlgBtnRects[4], "5. Settlement Jobs & Market ($)", 0xff2d5935, 9f);
    }
  }

  private void drawWrappedText(Canvas c, float dp, String text, float x, float y, float maxW, int col) {
    uiPaint.setColor(col);
    String[] words = text.split(" ");
    StringBuilder line = new StringBuilder();
    float lineH = 13.5f * dp;
    float curY = y;
    for (String w : words) {
      String test = line.length() == 0 ? w : (line + " " + w);
      if (uiPaint.measureText(test) > maxW && line.length() > 0) {
        c.drawText(line.toString(), x, curY, uiPaint);
        line = new StringBuilder(w);
        curY += lineH;
      } else {
        line = new StringBuilder(test);
      }
    }
    if (line.length() > 0) {
      c.drawText(line.toString(), x, curY, uiPaint);
    }
  }

  private boolean isJobComplete(int id) {
    if (id == 0) return activeJobProgress >= 5;
    if (id == 1) return wood >= 8;
    if (id == 2) return stone >= 6;
    if (id == 3) return scrap >= 5;
    if (id == 4) return getItemCount(ITEM_RAW_MEAT) >= 4;
    if (id == 5) return activeJobProgress >= 2;
    return false;
  }

  private void handleJobClick(int id) {
    if (activeJobId == id) {
      if (isJobComplete(id)) {
        if (id == 1) consumeItem(ITEM_WOOD, 8);
        else if (id == 2) consumeItem(ITEM_STONE, 6);
        else if (id == 3) consumeItem(ITEM_SCRAP, 5);
        else if (id == 4) consumeItem(ITEM_RAW_MEAT, 4);
        int reward = JOB_REWARDS[id];
        activeJobId = -1; activeJobProgress = 0;
        giveOrDropItem(ITEM_CASH, reward, px, py, "+$" + reward + " Job Paid!", 0xff8ce06c);
      } else {
        floatingTexts.add(new FloatingText(px, py - 16f, "Job In Progress!", 0xffffd859));
      }
    } else {
      activeJobId = id; activeJobProgress = 0;
      sfxFlags |= 8;
      floatingTexts.add(new FloatingText(px, py - 16f, "Job Started: " + JOB_TITLES[id], 0xff8ce06c));
    }
  }

  private void drawTradeModal(Canvas c, int w, int h, float dp) {
    uiPaint.setColor(0x99080b10); c.drawRect(0, 0, w, h, uiPaint);
    float mW = Math.min(w - 28f * dp, 510f * dp), mH = Math.min(h - 14f * dp, 300f * dp);
    float mL = (w - mW) / 2f, mT = (h - mH) / 2f;
    modalRect.set(mL, mT, mL + mW, mT + mH);
    drawPanelBox(c, dp, modalRect, 0xf5232934, 0xff526078, 9f);

    int cash = getItemCount(ITEM_CASH);
    String title = (activeTalkNpc != null ? activeTalkNpc.name : "Settlement") + " Market  •  Cash: $" + cash;
    uiPaint.setTextSize(13.5f * dp);
    drawShadowTextCol(c, title, mL + 14f * dp, mT + 22f * dp, dp, 0xff8ce06c);
    modalCloseRect.set(mL + mW - 34f * dp, mT + 8f * dp, mL + mW - 8f * dp, mT + 30f * dp);
    drawSmallButton(c, dp, modalCloseRect, "✕", 0xff4b3236, 12f);

    float tabY = mT + 33f * dp, tabH = 22f * dp, tabGap = 4f * dp, tabW = (mW - 28f * dp - tabGap * 3f) / 4f;
    String[] tabNames = {"BUY GUNS", "SELL", "JOBS", "BOUNTY/TRADES"};
    for (int t = 0; t < 4; t++) {
      shopTabRects[t].set(mL + 14f * dp + t * (tabW + tabGap), tabY, mL + 14f * dp + t * (tabW + tabGap) + tabW, tabY + tabH);
      drawSmallButton(c, dp, shopTabRects[t], tabNames[t], shopTab == t ? 0xff2d6635 : 0xff1e242e, 7.5f);
    }

    float bodyT = tabY + tabH + 7f * dp;
    if (shopTab == 0) {
      float gap = 5f * dp, colW = (mW - 34f * dp) / 2f, itemH = (mT + mH - bodyT - 10f * dp - gap * 4f) / 5f;
      for (int i = 0; i < 10; i++) {
        int gItem = SHOP_GUN_ITEMS[i], price = SHOP_GUN_PRICES[i];
        int col = i % 2, row = i / 2;
        float x = mL + 14f * dp + col * (colW + gap), y = bodyT + row * (itemH + gap);
        shopGunRects[i].set(x, y, x + colW, y + itemH);
        boolean canAfford = cash >= price;
        drawPanelBox(c, dp, shopGunRects[i], canAfford ? 0xff253a2c : 0xff1e242e, canAfford ? 0xff62ab60 : 0xff3b4454, 4f);
        Bitmap ic = itemIcons[gItem];
        float icSz = itemH * 0.58f;
        if (ic != null) {
          srcRect.set(0, 0, ic.getWidth(), ic.getHeight());
          dstRect.set(x + 6f * dp, y + itemH / 2f - icSz / 2f, x + 6f * dp + icSz, y + itemH / 2f + icSz / 2f);
          c.drawBitmap(ic, srcRect, dstRect, spritePaint);
        }
        String stat = (getGunPellets(gItem) > 1 ? (getGunDamage(gItem) + "x" + getGunPellets(gItem)) : String.valueOf(getGunDamage(gItem))) + " DMG";
        uiPaint.setTextSize(9.2f * dp);
        drawShadowTextCol(c, ITEM_NAMES[gItem] + "  ($" + price + ")", x + icSz + 10f * dp, y + itemH / 2f - 2f * dp, dp, canAfford ? 0xffffffff : 0xff98a2b0);
        uiPaint.setTextSize(7.8f * dp);
        drawShadowTextCol(c, stat + "  •  Tap to Buy", x + icSz + 10f * dp, y + itemH / 2f + 10f * dp, dp, canAfford ? 0xffb9ebb4 : 0xffff7a7a);
      }
    } else if (shopTab == 1) {
      drawSubGrid(c, dp, mL + 14f * dp, bodyT, mW * 0.58f, "Tap Item to Sell for Cash", inventory, invSlotRects, selectedInvSlot);
      float rightX = mL + mW * 0.58f + 24f * dp, rightW = mL + mW - 14f * dp - rightX;
      InvSlot sel = (selectedInvSlot >= 0 && selectedInvSlot < INV_SLOTS) ? inventory[selectedInvSlot] : null;
      if (sel != null && !sel.isEmpty() && ITEM_SELL_PRICE[sel.type] > 0) {
        int each = ITEM_SELL_PRICE[sel.type];
        uiPaint.setTextSize(11f * dp);
        drawShadowTextCol(c, ITEM_NAMES[sel.type], rightX, bodyT + 20f * dp, dp, 0xffe8c266);
        uiPaint.setTextSize(9.5f * dp);
        drawShadowTextCol(c, "Value: $" + each + " ea", rightX, bodyT + 36f * dp, dp, 0xff8ce06c);
        drawShadowTextCol(c, "Stack: $" + (each * sel.count), rightX, bodyT + 50f * dp, dp, 0xffcfd8e6);
        shopSellOneRect.set(rightX, bodyT + 66f * dp, rightX + rightW, bodyT + 96f * dp);
        shopSellAllRect.set(rightX, bodyT + 104f * dp, rightX + rightW, bodyT + 134f * dp);
        drawSmallButton(c, dp, shopSellOneRect, "SELL 1 (+$" + each + ")", 0xff2f5438, 9.5f);
        drawSmallButton(c, dp, shopSellAllRect, "SELL ALL (+$" + (each * sel.count) + ")", 0xff366e3d, 9.5f);
      } else {
        shopSellOneRect.set(0, 0, 0, 0); shopSellAllRect.set(0, 0, 0, 0);
        uiPaint.setTextSize(9.5f * dp);
        drawShadowTextCol(c, "Select an item to sell", rightX, bodyT + 30f * dp, dp, 0xff98a2b0);
      }
   } else if (shopTab == 2) {
      uiPaint.setTextSize(9.5f * dp);
      drawShadowTextCol(c, "SETTLEMENT JOBS (Click to Accept / Claim Reward)", mL + 14f * dp, bodyT + 10f * dp, dp, 0xffffd859);
      float jGap = 4f * dp, jColW = (mW - 34f * dp) / 2f, jH = 34f * dp;
      for (int i = 0; i < 6; i++) {
        int col = i % 2, row = i / 2;
        float x = mL + 14f * dp + col * (jColW + jGap), y = bodyT + 15f * dp + row * (jH + jGap);
        shopJobRects[i].set(x, y, x + jColW, y + jH);
        boolean active = (activeJobId == i), done = active && isJobComplete(i);
        drawPanelBox(c, dp, shopJobRects[i], done ? 0xff2b5930 : (active ? 0xff2b3e54 : 0xff1e242e), done ? 0xff8ce06c : 0xff495366, 4f);
        String status = done ? "CLAIM $" + JOB_REWARDS[i] + "!" : (active ? "ACTIVE" : ("Pay: $" + JOB_REWARDS[i]));
        uiPaint.setTextSize(9f * dp);
        drawShadowTextCol(c, JOB_TITLES[i], x + 6f * dp, y + 13f * dp, dp, 0xffffffff);
        uiPaint.setTextSize(8f * dp);
        drawShadowTextCol(c, status, x + 6f * dp, y + 26f * dp, dp, done ? 0xff8ce06c : 0xffe8c266);
      }

      float supY = bodyT + 134f * dp, supH = 34f * dp, supW = (mW - 28f * dp - jGap * 4f) / 5f;
      String[] supNames = {"Ammo x8 ($40)", "Bottle ($15)", "Medkit ($60)", "Gas Can ($55)", "Repair ($180)"};
      int[] supCosts = {40, 15, 60, 55, 180};
      for (int i = 0; i < 5; i++) {
        shopSupplyRects[i].set(mL + 14f * dp + i * (supW + jGap), supY, mL + 14f * dp + i * (supW + jGap) + supW, supY + supH);
        drawSmallButton(c, dp, shopSupplyRects[i], supNames[i], cash >= supCosts[i] ? 0xff2b4730 : 0xff1e242e, 7.0f);
      }
    } else {
      uiPaint.setTextSize(9.5f * dp);
      drawShadowTextCol(c, (activeTalkNpc != null ? activeTalkNpc.name : "Trader") + " • Custom Barter & Bounties", mL + 14f * dp, bodyT + 10f * dp, dp, 0xffffd859);
      GameSettlements.TradeOffer[] offers = (activeTalkNpc != null) ? activeTalkNpc.trades : null;
      if (offers != null && offers.length > 0) {
        float tGap = 5f * dp, tH = 36f * dp;
        for (int i = 0; i < offers.length && i < 6; i++) {
          GameSettlements.TradeOffer off = offers[i];
          float y = bodyT + 20f * dp + i * (tH + tGap);
          shopJobRects[i].set(mL + 14f * dp, y, mL + mW - 14f * dp, y + tH);
          boolean canAfford = (off.giveItem == ITEM_CASH) ? (cash >= off.giveCount) : (getItemCount(off.giveItem) >= off.giveCount);
          drawPanelBox(c, dp, shopJobRects[i], canAfford ? 0xff253a2c : 0xff1e242e, canAfford ? 0xff62ab60 : 0xff3b4454, 5f);
          uiPaint.setTextSize(9.5f * dp);
          drawShadowTextCol(c, off.label, mL + 24f * dp, y + 14f * dp, dp, canAfford ? 0xffffffff : 0xff98a2b0);
          uiPaint.setTextSize(8f * dp);
          drawShadowTextCol(c, canAfford ? "Tap to Trade" : "Missing Requirements", mL + 24f * dp, y + 27f * dp, dp, canAfford ? 0xffb9ebb4 : 0xffff7a7a);
        }
      } else {
        uiPaint.setTextSize(10f * dp);
        drawShadowTextCol(c, "No special trades available with this person.", mL + 14f * dp, bodyT + 35f * dp, dp, 0xff98a2b0);
      }
    }
  }

  private void drawStartScreen(Canvas c, int w, int h, float dp, float rSafe) {
    uiPaint.setColor(0x7a0c120d); c.drawRect(0, 0, w, h, uiPaint);
    drawSettingsButton(c, dp, w - rSafe - 36f * dp, 12f * dp, 36f * dp, 32f * dp);
    float cW = Math.min(w - rSafe - 40f * dp, 430f * dp), cH = Math.min(h - 32f * dp, 265f * dp);
    float cL = (w - rSafe * 0.4f - cW) / 2f, cT = (h - cH) / 2f;
    tmpR1.set(cL, cT, cL + cW, cT + cH);
    drawPanelBox(c, dp, tmpR1, 0xe8242b36, 0xff4c586e, 9f);
    uiPaint.setTextAlign(Paint.Align.CENTER);
    float midX = cL + cW / 2f;
    uiPaint.setTextSize(26f * dp); drawShadowTextCol(c, "SURVIVALCRAFT", midX, cT + 42f * dp, dp, 0xff8ce06c);
    uiPaint.setTextSize(11f * dp);
    drawShadowTextCol(c, bestKills > 0 ? "SETTLEMENTS & COMPANIONS UPDATE   •   BEST KILLS: " + bestKills : "SETTLEMENTS & COMPANIONS UPDATE", midX, cT + 62f * dp, dp, 0xffe8c266);

    float sc = 2.9f * dp, sprY = cT + 74f * dp;
    Bitmap pB = playerRight[0], zB = zombieLeft[0][0];
    srcRect.set(0, 0, pB.getWidth(), pB.getHeight());
    dstRect.set(midX - 48f * dp, sprY, midX - 48f * dp + pB.getWidth() * sc, sprY + pB.getHeight() * sc);
    c.drawBitmap(pB, srcRect, dstRect, spritePaint);
    srcRect.set(0, 0, zB.getWidth(), zB.getHeight());
    dstRect.set(midX + 8f * dp, sprY, midX + 8f * dp + zB.getWidth() * sc, sprY + zB.getHeight() * sc);
    c.drawBitmap(zB, srcRect, dstRect, spritePaint);

    uiPaint.setTextSize(9.5f * dp);
    drawShadowTextCol(c,
        usedKeyboardOrMouse
            ? "WASD:Move • E:Interact/Fill/Market • M:Map • I:Bag • C:Craft • B:Build"
            : "Fill Water Bottles at lakes • Find Cash & Guns in Cabins/Cities!",
        midX, cT + 148f * dp, dp, 0xffd5dde8);

    float bH = 44f * dp, bY = cT + cH - bH - 20f * dp;
    if (hasSavedRun) {
      float bW = 148f * dp, gap = 12f * dp;
      continueBtnRect.set(midX - bW - gap / 2f, bY, midX - gap / 2f, bY + bH);
      playBtnRect.set(midX + gap / 2f, bY, midX + gap / 2f + bW, bY + bH);
      drawGreenButton(c, dp, continueBtnRect, "CONTINUE", 15f);
      drawSmallButton(c, dp, playBtnRect, "NEW GAME", 0xff424a59, 14f);
    } else {
      continueBtnRect.set(0, 0, 0, 0);
      float bW = 180f * dp;
      playBtnRect.set(midX - bW / 2f, bY, midX + bW / 2f, bY + bH);
      drawGreenButton(c, dp, playBtnRect, "PLAY", 18f);
    }
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private void drawGameOverOverlay(Canvas c, int w, int h, float dp) {
    uiPaint.setColor(0x9a0b0d12); c.drawRect(0, 0, w, h, uiPaint);
    float cW = Math.min(w - 56f * dp, 370f * dp), cH = Math.min(h - 32f * dp, 226f * dp);
    float cL = (w - cW) / 2f, cT = (h - cH) / 2f;
    tmpR1.set(cL, cT, cL + cW, cT + cH);
    drawPanelBox(c, dp, tmpR1, 0xf0242a35, 0xff5e4348, 9f);
    uiPaint.setTextAlign(Paint.Align.CENTER);
    uiPaint.setTextSize(26f * dp); drawShadowTextCol(c, "YOU DIED", w / 2f, cT + 38f * dp, dp, 0xfff05b5b);
    int s = (int) survivalSeconds;
    uiPaint.setTextSize(14f * dp);
    drawShadowTextCol(c, String.format(Locale.US, "Kills: %d    •    Survived: %d:%02d (Day %d)", kills, s / 60, s % 60, dayCount), w / 2f, cT + 72f * dp, dp, 0xffffffff);
    uiPaint.setTextSize(12f * dp);
    drawShadowTextCol(c, newBestThisRun ? "NEW BEST KILLS: " + bestKills + "!" : (hasBedSpawn ? "Your Bed respawn is ready!" : "Place a Wooden Bed to set a base respawn."),
        w / 2f, cT + 96f * dp, dp, newBestThisRun ? 0xffffd859 : 0xffd2dae6);

    float bW = 148f * dp, bH = 42f * dp, gap = 12f * dp;
    float bY = cT + cH - bH - 22f * dp;
    respawnBedBtnRect.set(w / 2f - bW - gap / 2f, bY, w / 2f - gap / 2f, bY + bH);
    restartBtnRect.set(w / 2f + gap / 2f, bY, w / 2f + gap / 2f + bW, bY + bH);
    drawGreenButton(c, dp, respawnBedBtnRect, hasBedSpawn ? "RESPAWN BED" : "RESPAWN", 13.5f);
    drawSmallButton(c, dp, restartBtnRect, "NEW WORLD", 0xff4b3236, 13.5f);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private void drawSettingsModal(Canvas c, int w, int h, float dp) {
    uiPaint.setColor(0x99080b10); c.drawRect(0, 0, w, h, uiPaint);
    float mW = Math.min(w - 64f * dp, 370f * dp), mH = Math.min(h - 14f * dp, 286f * dp);
    float mL = (w - mW) / 2f, mT = (h - mH) / 2f;
    modalRect.set(mL, mT, mL + mW, mT + mH);
    drawPanelBox(c, dp, modalRect, 0xf5232934, 0xff526078, 9f);
    uiPaint.setTextSize(16.5f * dp); drawShadowTextCol(c, "AUDIO & SETTINGS", mL + 16f * dp, mT + 26f * dp, dp, 0xffffffff);
    modalCloseRect.set(mL + mW - 36f * dp, mT + 8f * dp, mL + mW - 10f * dp, mT + 32f * dp);
    drawSmallButton(c, dp, modalCloseRect, "✕", 0xff4b3236, 13f);

    float rowX = mL + 16f * dp, sX = mL + 116f * dp, sW = mW - 196f * dp;
    uiPaint.setTextSize(12f * dp);
    drawShadowText(c, "Music Vol", rowX, mT + 60f * dp, dp);
    musicSliderRect.set(sX, mT + 48f * dp, sX + sW, mT + 64f * dp);
    drawSlider(c, dp, musicSliderRect, musicMuted ? 0f : musicVolume, 0xff4ea3f5);
    muteToggleRect.set(sX + sW + 10f * dp, mT + 44f * dp, mL + mW - 14f * dp, mT + 68f * dp);
    drawSmallButton(c, dp, muteToggleRect, musicMuted ? "MUTED" : "ON", musicMuted ? 0xff6e3236 : 0xff366e3d, 10.5f);

    drawShadowText(c, "SFX Vol", rowX, mT + 96f * dp, dp);
    sfxSliderRect.set(sX, mT + 84f * dp, mL + mW - 16f * dp, mT + 100f * dp);
    drawSlider(c, dp, sfxSliderRect, sfxVolume, 0xffe6a945);

    drawShadowTextCol(c, "Dark Lo-Fi Track", rowX, mT + 120f * dp, dp, 0xffb8c7db);
    trackPrevRect.set(rowX, mT + 126f * dp, rowX + 38f * dp, mT + 154f * dp);
    trackNextRect.set(mL + mW - 54f * dp, mT + 126f * dp, mL + mW - 16f * dp, mT + 154f * dp);
    drawSmallButton(c, dp, trackPrevRect, "◀", 0xff323b4a, 13f);
    drawSmallButton(c, dp, trackNextRect, "▶", 0xff323b4a, 13f);

    tmpR1.set(trackPrevRect.right + 8f * dp, mT + 126f * dp, trackNextRect.left - 8f * dp, mT + 154f * dp);
    drawPanelBox(c, dp, tmpR1, 0xff181d26, 0xff3e485c, 5f);
    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(12f * dp);
    drawShadowTextCol(c, TRACK_NAMES[currentTrack], tmpR1.centerX(), tmpR1.centerY() + 4.5f * dp, dp, 0xff9be687);
    uiPaint.setTextAlign(Paint.Align.LEFT);

    autoCycleRect.set(rowX, mT + 162f * dp, mL + mW - 16f * dp, mT + 190f * dp);
    drawSmallButton(c, dp, autoCycleRect, "Auto-Cycle Tracks: " + (autoCycle ? "ON" : "OFF"), autoCycle ? 0xff2f593b : 0xff323a48, 11.5f);

    zombieModeRect.set(rowX, mT + 198f * dp, mL + mW - 16f * dp, mT + 226f * dp);
    int zBg = (zombieMode == 0) ? 0xff2f593b : (zombieMode == 1 ? 0xff594b29 : 0xff6e3236);
    drawSmallButton(c, dp, zombieModeRect, "Zombies: " + ZOMBIE_MODES[zombieMode], zBg, 11.5f);

    uiPaint.setTextAlign(Paint.Align.CENTER); uiPaint.setTextSize(10f * dp);
    drawShadowTextCol(c, "Active gameplay is paused & auto-saved while open", modalRect.centerX(), mT + mH - 12f * dp, dp, 0xff9aa7ba);
    uiPaint.setTextAlign(Paint.Align.LEFT);
  }

  private void drawCraftModal(Canvas c, int w, int h, float dp) {
    uiPaint.setColor(0x99080b10); c.drawRect(0, 0, w, h, uiPaint);
    float mW = Math.min(w - 36f * dp, 470f * dp), mH = Math.min(h - 18f * dp, 288f * dp);
    float mL = (w - mW) / 2f, mT = (h - mH) / 2f;
    modalRect.set(mL, mT, mL + mW, mT + mH);
    drawPanelBox(c, dp, modalRect, 0xf5232934, 0xff526078, 9f);
    uiPaint.setTextSize(15f * dp);
    drawShadowTextCol(c, craftPage == 0 ? "CRAFTING (1/2: GEAR, MEDS & WATER)" : "CRAFTING (2/2: TOOLS & COOKING)", mL + 16f * dp, mT + 24f * dp, dp, 0xffe8c266);
    uiPaint.setTextSize(9.5f * dp);
    drawShadowTextCol(c, "W:" + wood + " S:" + stone + " M:" + scrap + " Rags:" + getItemCount(ITEM_RAGS) + " $: " + getItemCount(ITEM_CASH),
        mL + 16f * dp, mT + 38f * dp, dp, 0xffd5dde8);

    craftPrevRect.set(mL + mW - 104f * dp, mT + 10f * dp, mL + mW - 74f * dp, mT + 34f * dp);
    craftNextRect.set(mL + mW - 70f * dp, mT + 10f * dp, mL + mW - 40f * dp, mT + 34f * dp);
    modalCloseRect.set(mL + mW - 34f * dp, mT + 10f * dp, mL + mW - 10f * dp, mT + 34f * dp);
    drawSmallButton(c, dp, craftPrevRect, "◀", craftPage == 0 ? 0xff262c36 : 0xff3b4a5e, 11f);
    drawSmallButton(c, dp, craftNextRect, "▶", craftPage == 1 ? 0xff262c36 : 0xff3b4a5e, 11f);
    drawSmallButton(c, dp, modalCloseRect, "✕", 0xff4b3236, 13f);

    boolean nearFire = isNearCampfire(px, py, 34f);
    String[] titles0 = {
        "Field Medkit (Health)", "Water Bottle (Empty x2)", "Handmade Pistol", "9mm Ammo (x8)",
        "Reinforced Bat", "Wooden Spear", "Heavy Sledge", "Flashlight",
        "Car Repair Kit", "Wooden Bed", "Storage Chest", "Ripped Rags (x2)"
    };
    String[] descs0 = {
        "2 Rags, 1 Wood", "1 Metal, 1 Wood", "4 Metal, 2 Wood, 2 Stone", "1 Metal, 1 Stone",
        "4 Wood, 2 Stone", "3 Wood", "2 Wood, 4 Stone", "2 Metal, 1 Battery",
        "5 Metal, 2 Stone", "6 Wood (Sleep/Save)", "4 Wood (Place)", "1 Wood"
    };
    boolean[] ok0 = {
        getItemCount(ITEM_RAGS) >= 2 && wood >= 1,
        scrap >= 1 && wood >= 1,
        getItemCount(ITEM_PISTOL) == 0 && scrap >= 4 && wood >= 2 && stone >= 2,
        scrap >= 1 && stone >= 1,
        batLevel < 4 && wood >= 4 && stone >= 2,
        wood >= 3,
        wood >= 2 && stone >= 4,
        getItemCount(ITEM_FLASHLIGHT) == 0 && scrap >= 2 && getItemCount(ITEM_BATTERY) >= 1,
        scrap >= 5 && stone >= 2,
        wood >= 6,
        wood >= 4,
        wood >= 1
    };

    String[] titles1 = {
        "Fishing Rod", "Wooden Hoe", "Metal Bucket", "Heavy Reach",
        "Cooked Fish", "Cooked Meat", "Fresh Bread", "Baked Potato",
        "Tree Sapling (x2)", "Wheat Seeds (x2)", "Empty Gas Can", "Campfire (Build)"
    };
    String[] descs1 = {
        "3 Wood, 2 Rags", "2 Wood, 1 Stone", "3 Metal", "3 Wood, 3 Stone",
        "1 Raw Fish + Fire", "1 Raw Meat + Fire", "2 Wheat + Fire", "1 Potato + Fire",
        "2 Wood", "1 Wheat", "3 Metal", "4 Wood, 2 Stone"
    };
    boolean[] ok1 = {
        getItemCount(ITEM_ROD) == 0 && wood >= 3 && getItemCount(ITEM_RAGS) >= 2,
        getItemCount(ITEM_HOE) == 0 && wood >= 2 && stone >= 1,
        getItemCount(ITEM_BUCKET) == 0 && scrap >= 3,
        reachLevel < 3 && wood >= 3 && stone >= 3,
        nearFire && getItemCount(ITEM_RAW_FISH) >= 1,
        nearFire && getItemCount(ITEM_RAW_MEAT) >= 1,
        nearFire && getItemCount(ITEM_WHEAT) >= 2,
        nearFire && getItemCount(ITEM_POTATO) >= 1,
        wood >= 2,
        getItemCount(ITEM_WHEAT) >= 1,
        scrap >= 3,
        wood >= 4 && stone >= 2
    };

    String[] titles = (craftPage == 0) ? titles0 : titles1;
    String[] descs = (craftPage == 0) ? descs0 : descs1;
    boolean[] ok = (craftPage == 0) ? ok0 : ok1;

    float gap = 5f * dp, colW = (mW - 34f * dp) / 2f, itemH = (mH - 60f * dp - gap * 5f) / 6f;
    for (int i = 0; i < 12; i++) {
      int col = i % 2, row = i / 2;
      float x = mL + 14f * dp + col * (colW + gap);
      float y = mT + 44f * dp + row * (itemH + gap);
      craftItemRects[i].set(x, y, x + colW, y + itemH);
      drawPanelBox(c, dp, craftItemRects[i], ok[i] ? 0xff2b4730 : 0xff1e242e, ok[i] ? 0xff62ab60 : 0xff3b4454, 4f);
      uiPaint.setTextSize(9.5f * dp);
      drawShadowTextCol(c, titles[i], x + 7f * dp, y + 13.5f * dp, dp, ok[i] ? 0xffffffff : 0xff98a2b0);
      uiPaint.setTextSize(8f * dp);
      drawShadowTextCol(c, descs[i], x + 7f * dp, y + 25f * dp, dp, ok[i] ? 0xffb9ebb4 : 0xff7b8494);
    }
  }

  private void drawSlider(Canvas c, float dp, RectF r, float val, int col) {
    float cy = r.centerY();
    uiPaint.setColor(0xff141820);
    tmpR2.set(r.left, cy - 4f * dp, r.right, cy + 4f * dp);
    c.drawRoundRect(tmpR2, 4f * dp, 4f * dp, uiPaint);
    float fR = r.left + r.width() * Math.max(0f, Math.min(1f, val));
    if (fR > r.left + 2f * dp) {
      uiPaint.setColor(col);
      tmpR2.set(r.left, cy - 3.5f * dp, fR, cy + 3.5f * dp);
      c.drawRoundRect(tmpR2, 3.5f * dp, 3.5f * dp, uiPaint);
    }
    uiPaint.setColor(0xffffffff); c.drawCircle(fR, cy, 7.5f * dp, uiPaint);
    uiPaint.setColor(col); c.drawCircle(fR, cy, 4.5f * dp, uiPaint);
  }

  private void drawPanelBox(Canvas c, float dp, RectF r, int fill, int stroke, float rad) {
    uiPaint.setColor(0xff12161d);
    tmpR3.set(r.left - 2f * dp, r.top - 2f * dp, r.right + 2f * dp, r.bottom + 2f * dp);
    c.drawRoundRect(tmpR3, (rad + 1f) * dp, (rad + 1f) * dp, uiPaint);
    uiPaint.setColor(fill); c.drawRoundRect(r, rad * dp, rad * dp, uiPaint);
    uiPaint.setStyle(Paint.Style.STROKE); uiPaint.setStrokeWidth(1.5f * dp); uiPaint.setColor(stroke);
    c.drawRoundRect(r, rad * dp, rad * dp, uiPaint); uiPaint.setStyle(Paint.Style.FILL);
  }

  private void drawGreenButton(Canvas c, float dp, RectF r, String label, float textDp) {
    uiPaint.setColor(0xff142611);
    tmpR2.set(r.left - 2f * dp, r.top - 2f * dp, r.right + 2f * dp, r.bottom + 2f * dp);
    c.drawRoundRect(tmpR2, 8f * dp, 8f * dp, uiPaint);
    uiPaint.setColor(0xff42943b); c.drawRoundRect(r, 7f * dp, 7f * dp, uiPaint);
    uiPaint.setColor(0xff67c45a);
    tmpR2.set(r.left + 3f * dp, r.top + 3f * dp, r.right - 3f * dp, r.top + 11f * dp);
    c.drawRoundRect(tmpR2, 4f * dp, 4f * dp, uiPaint);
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
    uiPaint.setTextSize(9.5f * dp); uiPaint.setColor(0xffffffff); c.drawText(lbl, x, y, uiPaint);
    float icSz = 12f * dp, icX = x + 52f * dp, icY = y - 9.5f * dp;
    srcRect.set(0, 0, ic.getWidth(), ic.getHeight());
    dstRect.set(icX, icY, icX + icSz, icY + icSz);
    c.drawBitmap(ic, srcRect, dstRect, spritePaint);
    float bX = icX + icSz + 5f * dp, bW = 106f * dp, bT = y - 9f * dp, bB = y + 1.5f * dp;
    uiPaint.setColor(0xff141820);
    tmpR2.set(bX - 1f * dp, bT - 1f * dp, bX + bW + 1f * dp, bB + 1f * dp);
    c.drawRoundRect(tmpR2, 3f * dp, 3f * dp, uiPaint);
    uiPaint.setColor(0xff2c3340);
    tmpR2.set(bX, bT, bX + bW, bB);
    c.drawRoundRect(tmpR2, 2.5f * dp, 2.5f * dp, uiPaint);
    float fW = bW * Math.max(0f, Math.min(100, val)) / 100f;
    if (fW > 1f) {
      uiPaint.setColor(col);
      tmpR2.set(bX, bT, bX + fW, bB);
      c.drawRoundRect(tmpR2, 2.5f * dp, 2.5f * dp, uiPaint);
      uiPaint.setColor(hi);
      tmpR2.set(bX + 1f * dp, bT + 1f * dp, bX + fW - 1f * dp, bT + 3.0f * dp);
      c.drawRoundRect(tmpR2, 1.5f * dp, 1.5f * dp, uiPaint);
    }
  }
  private boolean isNearLake(float wx, float wy) {
    int pgx = (int) Math.floor(wx / GRID_SIZE), pgy = (int) Math.floor(wy / GRID_SIZE);
    for (int gx = pgx - 1; gx <= pgx + 1; gx++) for (int gy = pgy - 1; gy <= pgy + 1; gy++) {
      if (isLakeTile(gx, gy)) {
        float cx = (gx + 0.5f) * GRID_SIZE, cy = (gy + 0.5f) * GRID_SIZE;
        if (Math.hypot(wx - cx, wy - cy) < 20f) return true;
      }
    }
    return false;
  }

  private float[] findNearestLakePoint(float x, float y, float dx, float dy) {
    float bestDist = 42f;
    float[] best = null;
    float tx = x + dx * 22f, ty = y + dy * 22f;
    if (isLakeAt(tx, ty)) return new float[]{tx, ty};
    int pgx = (int) Math.floor(x / GRID_SIZE), pgy = (int) Math.floor(y / GRID_SIZE);
    for (int gx = pgx - 2; gx <= pgx + 2; gx++) for (int gy = pgy - 2; gy <= pgy + 2; gy++) {
      if (isLakeTile(gx, gy)) {
        float cx = (gx + 0.5f) * GRID_SIZE, cy = (gy + 0.5f) * GRID_SIZE;
        float d = (float) Math.hypot(x - cx, y - cy);
        if (d < bestDist) {
          bestDist = d;
          best = new float[]{cx, cy};
        }
      }
    }
    return best;
  }

  private boolean isTillableTile(int gx, int gy) {
    if (isSolidImpassable(gx, gy) || structures.containsKey(gridKey(gx, gy))) return false;
    float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;
    if (overlapsBuilding(wx, wy, 6f) || isInsideAnySafeZone(wx, wy, 8f)) return false;
    int biome = getBiome(wx, wy);
    if (biome == BIOME_CITY && (isCityRoad((gx + 8) & 15, (gy + 8) & 15) || isCitySidewalk((gx + 8) & 15, (gy + 8) & 15))) return false;
    return true;
  }

  private boolean isNearWaterForCrop(int gx, int gy) {
    if (raining) return true;
    float wx = (gx + 0.5f) * GRID_SIZE, wy = (gy + 0.5f) * GRID_SIZE;
    for (int ox = -3; ox <= 3; ox++) for (int oy = -3; oy <= 3; oy++) {
      if (isLakeTile(gx + ox, gy + oy)) return true;
      Structure st = structures.get(gridKey(gx + ox, gy + oy));
      if (st != null && st.type == ST_COLLECTOR && st.waterLevel > 1f) return true;
    }
    for (Pond p : ponds) if (p.sipsLeft > 0 && Math.hypot(p.x - wx, p.y - wy) < 52f) return true;
    return false;
  }

  private boolean isNearPlayerStructure(float x, float y, float radius) {
    for (Structure st : structures.values()) {
      float cx = (st.gx + 0.5f) * GRID_SIZE, cy = (st.gy + 0.5f) * GRID_SIZE;
      if (Math.hypot(x - cx, y - cy) < radius) return true;
    }
    return false;
  }

  private boolean matchesFavoriteFood(int animalType, int wep) {
    if (wep == WEP_WHEAT) return (animalType == AN_COW || animalType == AN_DEER);
    if (wep == WEP_SEEDS) return (animalType == AN_CHICKEN);
    if (wep == WEP_CARROT || wep == WEP_POTATO) return (animalType == AN_PIG || animalType == AN_RABBIT);
    return false;
  }

  private Car getNearbyCar(float x, float y, float radius) {
    for (Car c : cars) {
      if (Math.hypot(c.x - x, c.y - y) <= radius) return c;
    }
    return null;
  }

  private Structure getNearbyBed(float x, float y, float radius) {
    for (Structure st : structures.values()) {
      if (st.type == ST_BED) {
        float cx = (st.gx + 0.5f) * GRID_SIZE, cy = (st.gy + 0.5f) * GRID_SIZE;
        if (Math.hypot(cx - x, cy - y) <= radius) return st;
      }
    }
    return null;
  }

  private Structure getNearbyChest(float x, float y, float radius) {
    for (Structure st : structures.values()) {
      if (st.type == ST_CHEST) {
        float cx = (st.gx + 0.5f) * GRID_SIZE, cy = (st.gy + 0.5f) * GRID_SIZE;
        if (Math.hypot(cx - x, cy - y) <= radius) return st;
      }
    }
    return null;
  }

  private TrashCan getNearbyTrashCan(float x, float y, float radius) {
    for (TrashCan tc : trashCans) {
      if (!tc.searched && Math.hypot(tc.x - x, tc.y - y) <= radius) return tc;
    }
    return null;
  }

  private GameSettlements.Npc getNearbyNpc(float x, float y, float radius) {
    for (GameSettlements.Npc n : settlementManager.npcs) {
      if (Math.hypot(n.x - x, n.y - y) <= radius) return n;
    }
    return null;
  }

  private GameFactions.FactionNpc getNearbySurvivor(float x, float y, float radius) {
    for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
      if (fn.alive && fn.type == GameFactions.TYPE_SURVIVOR && !fn.helped
          && Math.hypot(fn.x - x, fn.y - y) <= radius) {
        return fn;
      }
    }
    return null;
  }

  private void respawnPlayerAtBed() {
    drivenCar = null;
    isFishing = false;
    px = hasBedSpawn ? bedSpawnX : 0f;
    py = hasBedSpawn ? bedSpawnY : 0f;
    health = 100;
    hunger = 85;
    thirst = 85;
    stamina = 100f;
    bleeding = false;
    infected = false;
    infectionProgress = 0f;
    fractured = false;
    coldLevel = 0f;
    wetness = 0f;
    playerHurtFlash = 0f;
    for (InvSlot s : inventory) s.clear();
    currentWeapon = WEP_BAT;
    equippedGunItem = ITEM_PISTOL;
    flashlightOn = false;
    syncResources();
    for (Zombie z : zombies) {
      if (z.alive && Math.hypot(z.x - px, z.y - py) < 120f) z.alive = false;
    }
    saveGameState();
    floatingTexts.add(new FloatingText(px, py - 18f, hasBedSpawn ? "Respawned at Bed!" : "Respawned!", 0xff7ae070));
  }

  private void promptNameAndStartNewGame() {
    clearInputState();
    post(new Runnable() {
      @Override public void run() {
        final EditText input = new EditText(getContext());
        input.setHint("Enter character name...");
        input.setText(playerName.equals("Survivor") ? "" : playerName);
        input.setSingleLine(true);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        new AlertDialog.Builder(getContext())
            .setTitle("Name Your Survivor")
            .setView(input)
            .setCancelable(true)
            .setPositiveButton("Start", new DialogInterface.OnClickListener() {
              @Override public void onClick(DialogInterface d, int which) {
                String val = input.getText().toString().trim();
                playerName = val.isEmpty() ? "Survivor" : val;
                clearSavedRun();
                resetWorld();
                gameState = STATE_PLAYING;
                saveGameState();
              }
            })
            .setNegativeButton("Cancel", null)
            .show();
      }
    });
  }

  private void promptAddWaypoint(final float wx, final float wy) {
    clearInputState();
    post(new Runnable() {
      @Override public void run() {
        final EditText input = new EditText(getContext());
        input.setHint("e.g., Oakhaven, Base, Raiders...");
        input.setSingleLine(true);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(18)});
        new AlertDialog.Builder(getContext())
            .setTitle("New Waypoint")
            .setView(input)
            .setPositiveButton("Save Pin", new DialogInterface.OnClickListener() {
              @Override public void onClick(DialogInterface d, int which) {
                String nm = input.getText().toString().trim();
                if (nm.isEmpty()) nm = "Pin " + (waypoints.size() + 1);
                int col = WAYPOINT_COLORS[waypoints.size() % WAYPOINT_COLORS.length];
                waypoints.add(new Waypoint(wx, wy, nm, col));
                sfxFlags |= 8;
                saveGameState();
                floatingTexts.add(new FloatingText(px, py - 18f, "Pinned: " + nm, col));
              }
            })
            .setNegativeButton("Cancel", null)
            .show();
      }
    });
  }

  private void deleteNearestWaypoint(float wx, float wy) {
    if (waypoints.isEmpty()) return;
    int bestIdx = -1;
    float bestDist = mapRange * 0.45f;
    for (int i = 0; i < waypoints.size(); i++) {
      Waypoint wp = waypoints.get(i);
      float d = (float) Math.hypot(wp.x - wx, wp.y - wy);
      if (d < bestDist) {
        bestDist = d;
        bestIdx = i;
      }
    }
    if (bestIdx >= 0) {
      String removed = waypoints.remove(bestIdx).name;
      sfxFlags |= 8;
      saveGameState();
      floatingTexts.add(new FloatingText(px, py - 18f, "Deleted Pin: " + removed, 0xffff7a7a));
    }
  }

  private boolean hasCookableFood() {
    return getItemCount(ITEM_RAW_MEAT) > 0 || getItemCount(ITEM_RAW_FISH) > 0
        || getItemCount(ITEM_POTATO) > 0 || getItemCount(ITEM_WHEAT) >= 2;
  }

  private boolean tryCookAtCampfire() {
    if (!isNearCampfire(px, py, 34f)) return false;
    if (consumeItem(ITEM_RAW_MEAT, 1)) {
      giveOrDropItem(ITEM_COOKED_MEAT, 1, px, py, "+1 Cooked Meat", 0xffffbe55);
      return true;
    }
    if (consumeItem(ITEM_RAW_FISH, 1)) {
      giveOrDropItem(ITEM_COOKED_FISH, 1, px, py, "+1 Cooked Fish", 0xffffbe55);
      return true;
    }
    if (consumeItem(ITEM_POTATO, 1)) {
      giveOrDropItem(ITEM_BAKED_POTATO, 1, px, py, "+1 Baked Potato", 0xffffd859);
      return true;
    }
    if (consumeItem(ITEM_WHEAT, 2)) {
      giveOrDropItem(ITEM_BREAD, 1, px, py, "+1 Fresh Bread", 0xffffd859);
      return true;
    }
    return false;
  }

  private boolean isBuildingLooted(GameBuildings.Building b) {
    return playerLootedBuildingKeys.contains(buildingKey(b));
  }

  private void checkBuildingLooted(GameBuildings.Building b) {
    String k = buildingKey(b);
    if (playerLootedBuildingKeys.contains(k)) return;
    if (isInsideAnySafeZone(b.x + b.w / 2f, b.y + b.h / 2f, 4f)) return;
    int gx0 = (int) Math.floor(b.x / GRID_SIZE), gx1 = (int) Math.floor((b.x + b.w) / GRID_SIZE);
    int gy0 = (int) Math.floor(b.y / GRID_SIZE), gy1 = (int) Math.floor((b.y + b.h) / GRID_SIZE);
    boolean hasChest = false;
    for (int gx = gx0; gx <= gx1; gx++) {
      for (int gy = gy0; gy <= gy1; gy++) {
        Structure st = structures.get(gridKey(gx, gy));
        if (st != null && st.type == ST_CHEST && st.chestSlots != null) {
          hasChest = true;
          for (InvSlot cs : st.chestSlots) {
            if (!cs.isEmpty()) return;
          }
        }
      }
    }
    if (hasChest || b.discovered) {
      playerLootedBuildingKeys.add(k);
      floatingTexts.add(new FloatingText(b.x + b.w / 2f, b.y - 4f, "Building Looted ✓", 0xff9aa7ba));
    }
  }

  private void checkBuildingScavenge() {
    for (GameBuildings.Building b : buildingManager.buildings) {
      if (px >= b.x + 12f && px <= b.x + b.w - 12f && py >= b.y + 12f && py <= b.y + b.h - 12f) {
        b.discovered = true;
        checkBuildingLooted(b);
      }
    }
  }
  private void checkTrashCanLoot(float x, float y) {
    for (TrashCan tc : trashCans) {
      if (!tc.searched && Math.hypot(tc.x - x, tc.y - y) < 18f) {
        tc.searched = true;
        sfxFlags |= 8;
        giveOrDropItem(ITEM_SCRAP, 1 + random.nextInt(2), tc.x, tc.y, "+Scrap Metal", 0xffcfd8e0);
        if (random.nextFloat() < 0.35f) giveOrDropItem(ITEM_CASH, 5 + random.nextInt(14), tc.x, tc.y, "+Cash", 0xff8ce06c);
        if (random.nextFloat() < 0.35f) giveOrDropItem(ITEM_BATTERY, 1, tc.x, tc.y, "+1 Battery", 0xffffe27a);
        if (random.nextFloat() < 0.30f) giveOrDropItem(ITEM_RAGS, 1, tc.x, tc.y, "+1 Rag", 0xfff0e6d2);
        return;
      }
    }
  }

  private void cycleNextWeapon() {
    isFishing = false; fishBite = false;
    ArrayList<Integer> gunList = new ArrayList<>();
    for (InvSlot sl : inventory) {
      if (!sl.isEmpty() && isGunItem(sl.type) && !gunList.contains(sl.type)) gunList.add(sl.type);
    }
    if (currentWeapon == WEP_PISTOL && !gunList.isEmpty()) {
      int curIdx = gunList.indexOf(equippedGunItem);
      if (curIdx >= 0 && curIdx + 1 < gunList.size()) {
        equippedGunItem = gunList.get(curIdx + 1);
        floatingTexts.add(new FloatingText(px, py - 15f, "Equipped " + ITEM_NAMES[equippedGunItem], 0xffffd859));
        sfxFlags |= 8; return;
      }
    }
    int start = currentWeapon;
    for (int step = 1; step <= 13; step++) {
      int next = (start + step) % 13;
      if (next == WEP_BAT) { currentWeapon = WEP_BAT; floatingTexts.add(new FloatingText(px, py - 15f, "Equipped Bat", 0xffffd859)); sfxFlags |= 8; return; }
      else if (next == WEP_SPEAR && getItemCount(ITEM_SPEAR) > 0) { currentWeapon = WEP_SPEAR; floatingTexts.add(new FloatingText(px, py - 15f, "Equipped Spear", 0xffffd859)); sfxFlags |= 8; return; }
      else if (next == WEP_SLEDGE && getItemCount(ITEM_SLEDGE) > 0) { currentWeapon = WEP_SLEDGE; floatingTexts.add(new FloatingText(px, py - 15f, "Equipped Heavy Sledge", 0xffffd859)); sfxFlags |= 8; return; }
      else if (next == WEP_PISTOL && !gunList.isEmpty()) { currentWeapon = WEP_PISTOL; equippedGunItem = gunList.get(0); floatingTexts.add(new FloatingText(px, py - 15f, "Equipped " + ITEM_NAMES[equippedGunItem], 0xffffd859)); sfxFlags |= 8; return; }
      else if (next == WEP_ROD && getItemCount(ITEM_ROD) > 0) { currentWeapon = WEP_ROD; floatingTexts.add(new FloatingText(px, py - 15f, "Equipped Rod", 0xff7ad2ff)); sfxFlags |= 8; return; }
      else if (next == WEP_HOE && getItemCount(ITEM_HOE) > 0) { currentWeapon = WEP_HOE; floatingTexts.add(new FloatingText(px, py - 15f, "Equipped Hoe", 0xffa8f59c)); sfxFlags |= 8; return; }
      else if (next == WEP_BUCKET && getItemCount(ITEM_BUCKET) > 0) { currentWeapon = WEP_BUCKET; floatingTexts.add(new FloatingText(px, py - 15f, "Holding Bucket", 0xffd5dde8)); sfxFlags |= 8; return; }
      else if (next == WEP_EMPTY_BOTTLE && getItemCount(ITEM_EMPTY_BOTTLE) > 0) { currentWeapon = WEP_EMPTY_BOTTLE; floatingTexts.add(new FloatingText(px, py - 15f, "Holding Empty Bottle", 0xff7ad2ff)); sfxFlags |= 8; return; }
      else if (next == WEP_SAPLING && getItemCount(ITEM_SAPLING) > 0) { currentWeapon = WEP_SAPLING; floatingTexts.add(new FloatingText(px, py - 15f, "Holding Sapling", 0xff8ce06c)); sfxFlags |= 8; return; }
      else if (next == WEP_SEEDS && getItemCount(ITEM_SEEDS) > 0) { currentWeapon = WEP_SEEDS; floatingTexts.add(new FloatingText(px, py - 15f, "Holding Seeds", 0xffe8c266)); sfxFlags |= 8; return; }
      else if (next == WEP_WHEAT && getItemCount(ITEM_WHEAT) > 0) { currentWeapon = WEP_WHEAT; floatingTexts.add(new FloatingText(px, py - 15f, "Holding Wheat", 0xffe8c266)); sfxFlags |= 8; return; }
      else if (next == WEP_CARROT && getItemCount(ITEM_CARROT) > 0) { currentWeapon = WEP_CARROT; floatingTexts.add(new FloatingText(px, py - 15f, "Holding Carrot", 0xffff9e4d)); sfxFlags |= 8; return; }
      else if (next == WEP_POTATO && getItemCount(ITEM_POTATO) > 0) { currentWeapon = WEP_POTATO; floatingTexts.add(new FloatingText(px, py - 15f, "Holding Potato", 0xffd6a669)); sfxFlags |= 8; return; }
    }
  }

  private void updateGame(float dt) {
    if (playerHurtFlash > 0f) playerHurtFlash = Math.max(0f, playerHurtFlash - dt);
    if (drinkCooldown > 0f) drinkCooldown = Math.max(0f, drinkCooldown - dt);
    if (campfireHealTimer > 0f) campfireHealTimer = Math.max(0f, campfireHealTimer - dt);
    if (shakeTimer > 0f) shakeTimer = Math.max(0f, shakeTimer - dt);
    if (gunShootCooldown > 0f) gunShootCooldown = Math.max(0f, gunShootCooldown - dt);
    if (lowFuelMsgCooldown > 0f) lowFuelMsgCooldown = Math.max(0f, lowFuelMsgCooldown - dt);
    if (docHarrowHealCd > 0f) docHarrowHealCd = Math.max(0f, docHarrowHealCd - dt);
    if ((hintDismissed || (hasMoved && hasAttacked)) && hintFadeTimer > 0f) hintFadeTimer = Math.max(0f, hintFadeTimer - dt * 0.7f);

    if (gameState == STATE_PLAYING && health > 0 && drivenCar == null && !buildMode) {
      if (isShootingButtonHeld || mouseFiring) {
        if (currentWeapon == WEP_PISTOL) {
          autoAimAtNearestTarget();
          if (gunShootCooldown <= 0f) triggerAttack();
        } else if (swingTimer <= 0f) {
          triggerAttack();
        }
      }
    }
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
audioMoving = moving && health > 0 && gameState == STATE_PLAYING;
    audioDriving = (drivenCar != null) && moving && health > 0 && gameState == STATE_PLAYING;
    audioInWoods = (getBiome(px, py) == BIOME_FOREST) && !isPlayerIndoors() && gameState == STATE_PLAYING;
    audioIsDay = (dayTime >= 0.14f && dayTime <= 0.60f) && !raining;

   
   

    checkProceduralSpawns();
    checkBuildingScavenge();

    for (PlantedTree pt : plantedTrees) {
      if (!pt.grown) {
        pt.growthTimer += dt * (raining ? 1.5f : 1.0f);
        if (pt.growthTimer >= 75f) {
          pt.grown = true;
          floatingTexts.add(new FloatingText(pt.x, pt.y - 16f, "Sapling Grew!", 0xff8ce06c));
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
      GameBuildings.Building pump = getNearbyGasPump(px, py, 36f);
      if (pump != null && drivenCar.fuel < 99.5f && pump.fuelReserve > 0.5f) {
        float add = Math.min(18f * dt, Math.min(100f - drivenCar.fuel, pump.fuelReserve));
        drivenCar.fuel += add;
        pump.fuelReserve -= add;
      }

      float carSpeed = 125f;
      if (moving && drivenCar.fuel > 0f) {
        float fuelRate = 1.2f;
        if (activeComp != null && activeComp.companionId == GameSettlements.COMP_MAYA) fuelRate *= 0.75f;
        drivenCar.fuel = Math.max(0f, drivenCar.fuel - fuelRate * dt);
        px += moveX * carSpeed * dt; resolvePlayerCollisions(true);
        py += moveY * carSpeed * dt; resolvePlayerCollisions(true);
       drivenCar.x = px; drivenCar.y = py;
        hasMoved = true;
        if (drivenCar.isJeep && startJeep != null) {
          float targetAng = (float) Math.atan2(moveX, -moveY);
          float diff = targetAng - startJeep.angle;
          while (diff > (float) Math.PI) diff -= (float) (Math.PI * 2.0);
          while (diff < -(float) Math.PI) diff += (float) (Math.PI * 2.0);
          startJeep.angle += diff * Math.min(1f, dt * 10f);
          startJeep.x = px; startJeep.y = py;
          aimX = (float) Math.sin(startJeep.angle);
          aimY = (float) -Math.cos(startJeep.angle);
        } else {
          aimX = moveX; aimY = moveY;
        }
        facingRight = moveX >= 0f;

        if (activeComp != null && !activeComp.waiting) {
          activeComp.x = px; activeComp.y = py;
          activeComp.moving = true;
        }

        int ramDmg = (activeComp != null && activeComp.companionId == GameSettlements.COMP_MAYA) ? 35 : 25;
        for (Zombie z : zombies) {
          if (z.alive && Math.hypot(z.x - px, z.y - py) < 18f) {
            damageZombie(z, ramDmg, moveX * 220f, moveY * 220f);
            sfxFlags |= 2;
          }
        }
        for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
          if (fn.alive && fn.type == GameFactions.TYPE_RAIDER && Math.hypot(fn.x - px, fn.y - py) < 18f) {
            damageRaider(fn, ramDmg * 3, moveX * 200f, moveY * 200f);
            sfxFlags |= 2;
          }
        }
      } else {
        if (moving && drivenCar.fuel <= 0f && lowFuelMsgCooldown <= 0f) {
          lowFuelMsgCooldown = 2.0f;
          floatingTexts.add(new FloatingText(px, py - 18f,
              getItemCount(ITEM_GAS_FULL) > 0 ? "Out of Fuel! Tap GAS+ [R]" : "Out of Fuel! Need Gas Can", 0xffff7a7a));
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
          stamina = Math.max(0f, stamina - 3f * dt);
        } else {
          float regen = (wetness >= 30f || coldLevel >= 35f || infected) ? 3.5f : 7f;
          stamina = Math.min(100f, stamina + regen * dt);
        }
        if (fractured) speed *= 0.65f;
        if (stamina < 25f) speed *= 0.80f;

        float ox = px, oy = py;
        px += moveX * speed * dt; resolvePlayerCollisions(false);
        py += moveY * speed * dt; resolvePlayerCollisions(false);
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
    } else if (isShootingButtonHeld || touchAiming) {
      // Keeps your aim locked onto the zombie while you hold the FIRE button and walk!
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
          damageZombie(z, b.dmg, b.vx * 0.18f, b.vy * 0.18f);
          bullets.remove(i); hit = true; break;
        }
      }
      if (!hit) {
        for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
          if (fn.alive && fn.type == GameFactions.TYPE_RAIDER && Math.hypot(fn.x - b.x, (fn.y - 6f) - b.y) < 11f) {
            damageRaider(fn, b.dmg * 5, b.vx * 0.18f, b.vy * 0.18f);
            bullets.remove(i); hit = true; break;
          }
        }
      }
      if (!hit) {
        for (Animal a : animals) {
          if (a.alive && Math.hypot(a.x - b.x, (a.y - 4f) - b.y) < 10f) {
            damageAnimal(a, b.dmg, b.vx * 0.12f, b.vy * 0.12f);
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
            st.fireTimer = 0.50f; float d = Math.max(1f, bestD);
            bolts.add(new TowerBolt(cx, cy - 10f, ((bestX - cx) / d) * 215f, ((bestY - cy) / d) * 215f));
            sfxFlags |= 1;
          } else st.fireTimer = 0.25f;
        }
      } else if (st.type == ST_COLLECTOR) {
        if (rainIntensity > 0.1f) {
          st.waterLevel = Math.min(100f, st.waterLevel + 12f * rainIntensity * dt);
        }
      }
    }

    for (int i = bolts.size() - 1; i >= 0; i--) {
      TowerBolt b = bolts.get(i); b.x += b.vx * dt; b.y += b.vy * dt; b.life -= dt;
      if (b.life <= 0f) { bolts.remove(i); continue; }
      boolean hit = false;
      for (Zombie z : zombies) if (z.alive && Math.hypot(z.x - b.x, (z.y - 6f) - b.y) < 9f) {
        damageZombie(z, 3, b.vx * 0.28f, b.vy * 0.28f); sfxFlags |= 2; bolts.remove(i); hit = true; break;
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
      Resource r = resources.get(i); float d = (float) Math.hypot(r.x - px, r.y - py);
      if (r.type == 0) { resources.remove(i); continue; }
      if (d < 13f) {
        giveOrDropItem(ITEM_STONE, 1, r.x, r.y, "+1 Stone", 0xffcfd8e0);
        resources.remove(i);
      } else if (d > 360f) resources.remove(i);
    }

    if (resources.size() < 8 && (resourceRespawnTimer += dt) >= 14f) {
      resourceRespawnTimer = 0f; double a = random.nextDouble() * Math.PI * 2.0; float d = 120f + random.nextFloat() * 145f;
      float rx = px + (float) Math.cos(a) * d, ry = py + (float) Math.sin(a) * d;
      if (!isSolidImpassable((int) Math.floor(rx / GRID_SIZE), (int) Math.floor(ry / GRID_SIZE))
          && !overlapsBuilding(rx, ry, 18f) && !isInsideAnySafeZone(rx, ry, 12f))
        resources.add(new Resource(rx, ry, 1));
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
      if ((fd.life -= dt) <= 0f) { itemDrops.remove(i); continue; }
      if (fd.pickupDelay <= 0f && Math.hypot(fd.x - px, fd.y - py) < 13f) {
        if (addItem(fd.type, fd.count)) {
          sfxFlags |= 8;
          floatingTexts.add(new FloatingText(fd.x, fd.y - 10f, "+" + fd.count + " " + ITEM_NAMES[fd.type], 0xffffbe55));
          itemDrops.remove(i);
        }
      }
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
    } else if (zombieMode == 2) {
      activeShambleRange = 155f;
      activeSprintRange = 90f;
      activeShambleSpeed = 26.0f;
      activeSprintSpeed = 42.0f;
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
      if (onSpikes && z.spikeCooldown <= 0f) { z.spikeCooldown = 0.65f; damageZombie(z, 4, 0f, 0f); if (!z.alive) continue; }

      if (zombieMode == 2) {
        if (!isInsideAnySafeZone(px, py, 0f) && targetDist <= activeShambleRange) z.aggroed = true;
        else if (isInsideAnySafeZone(px, py, 0f) || targetDist > 245f) z.aggroed = false;
      } else {
        z.aggroed = false;
      }
      if (activeShambleRange > 0f && (z.aggroed || targetDist <= activeShambleRange)) {
        float dx = targetX - z.x, dy = targetY - z.y, d = Math.max(1f, targetDist);
        if (Math.abs(dx) > 1f) z.facingRight = dx >= 0;

        if (z.hitFlash <= 0f) {
          if (d > 11.5f) {
            if (z.recoveryTimer > 0f) z.recoveryTimer -= dt;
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
    boolean inActiveCity = isCityAt(px, py) && !clearedCities.contains(getCityKeyAt(px, py));
    boolean inSafeClearedCity = isInClearedCity(px, py);
    int zCap = inActiveCity ? 24 : 8;
    float zDelay = inActiveCity ? 0.9f : 3.6f;
    if (!inSafeClearedCity && aliveCount < zCap && (spawnTimer += dt) >= zDelay) {
      spawnTimer = 0f;
      spawnZombieNearPlayer(inActiveCity ? 120f : 230f, inActiveCity ? 260f : 420f);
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
            npc.x += (dx / d) * spd * dt; resolvePlayerCollisions(false);
            npc.y += (dy / d) * spd * dt; resolvePlayerCollisions(false);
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
            bullets.add(new Bullet(npc.x, npc.y - 5f, vx, vy, 0.55f, 3));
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

    if (wildCount < 4 && (animalSpawnTimer += dt) >= 30.0f) {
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
      if (activeJobId == 5 && activeJobProgress < 2) activeJobProgress++;
      if (kills > bestKills) { bestKills = kills; newBestThisRun = true; prefs.edit().putInt("best_kills", bestKills).apply(); }
      floatingTexts.add(new FloatingText(fn.x, fn.y - 14f, "RAIDER DOWN!", 0xffffd859));
      float r = random.nextFloat();
      if (r < 0.40f) itemDrops.add(new ItemDrop(fn.x, fn.y, ITEM_AMMO, 5, 0f));
      else if (r < 0.70f) itemDrops.add(new ItemDrop(fn.x, fn.y, ITEM_SCRAP, 2, 0f));
      else itemDrops.add(new ItemDrop(fn.x, fn.y, ITEM_RATION, 1, 0f));
      itemDrops.add(new ItemDrop(fn.x - 4f, fn.y, ITEM_CASH, 20 + random.nextInt(35), 0f));
    } else {
      floatingTexts.add(new FloatingText(fn.x, fn.y - 14f, "-" + dmg, 0xffff8866));
    }
  }

  private void interactWithSurvivor(GameFactions.FactionNpc fn) {
    if (fn == null || fn.helped) return;
    String dl = fn.dialogue;
    if (dl.contains("Water")) {
      if (!consumeItem(ITEM_WATER, 1)) {
        floatingTexts.add(new FloatingText(fn.x, fn.y - 16f, "Need Water Bottle!", 0xff7ad2ff));
        return;
      }
    } else if (dl.contains("Bandages")) {
      if (!consumeItem(ITEM_MEDKIT, 1) && !consumeItem(ITEM_BANDAGE, 1) && !consumeItem(ITEM_RAGS, 1)) {
        floatingTexts.add(new FloatingText(fn.x, fn.y - 16f, "Need Medkit or Rags!", 0xffff7a7a));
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
    giveOrDropItem(ITEM_CASH, 35, fn.x, fn.y + 4f, "+$35 Cash", 0xff8ce06c);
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
      if (activeJobId == 0 && activeJobProgress < 5) activeJobProgress++;
      if (kills > bestKills) { bestKills = kills; newBestThisRun = true; prefs.edit().putInt("best_kills", bestKills).apply(); }
      floatingTexts.add(new FloatingText(z.x, z.y - 14f, "KILL!", 0xffe8e878));
      long ck = isCityAt(z.x, z.y) ? getCityKeyAt(z.x, z.y) : (isCityAt(px, py) ? getCityKeyAt(px, py) : Long.MIN_VALUE);
      if (ck != Long.MIN_VALUE && !clearedCities.contains(ck)) {
        Integer cur = cityZombieKills.get(ck);
        int nk = (cur != null ? cur : 0) + 1;
        cityZombieKills.put(ck, nk);
        if (nk >= CITY_CLEAR_TARGET) {
          clearedCities.add(ck);
          String cName = isCityAt(z.x, z.y) ? getCityNameAt(z.x, z.y) : getCityNameAt(px, py);
          floatingTexts.add(new FloatingText(px, py - 24f, cName.toUpperCase(Locale.US) + " CLEARED! Zombies Stopped Spawning!", 0xff5eff82));
          giveOrDropItem(ITEM_CASH, 100, px, py, "+$100 City Clear Bonus!", 0xff8ce06c);
          saveGameState();
        }
      }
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
        itemDrops.add(new ItemDrop(z.x + 4f, z.y, ITEM_MEDKIT, 1, 0f));
      } else if (roll < 0.25f) {
        itemDrops.add(new ItemDrop(z.x, z.y, ITEM_RAGS, 1, 0f));
      } else if (roll < 0.42f) {
        itemDrops.add(new ItemDrop(z.x, z.y, ITEM_RATION, 1, 0f));
      } else if (roll < 0.55f) {
        itemDrops.add(new ItemDrop(z.x, z.y, ITEM_CASH, 4 + random.nextInt(9), 0f));
      } else if (roll < 0.68f) {
        itemDrops.add(new ItemDrop(z.x, z.y, ITEM_SCRAP, 1, 0f));
      } else if (roll < 0.78f) {
        itemDrops.add(new ItemDrop(z.x, z.y, ITEM_AMMO, 4, 0f));
      }
    } else floatingTexts.add(new FloatingText(z.x, z.y - 14f, "-" + dmg, 0xffffffff));
  }

  private void pushPlayerOutOfRect(float minX, float minY, float maxX, float maxY, float rad) {
    float cx = Math.max(minX, Math.min(px, maxX));
    float cy = Math.max(minY, Math.min(py, maxY));
    float dx = px - cx, dy = py - cy, d2 = dx * dx + dy * dy;
    if (d2 < rad * rad) {
      if (d2 > 0.0001f) {
        float d = (float) Math.sqrt(d2);
        px = cx + (dx / d) * rad;
        py = cy + (dy / d) * rad;
      } else {
        float l = px - minX, r = maxX - px, t = py - minY, b = maxY - py;
        float m = Math.min(Math.min(l, r), Math.min(t, b));
        if (m == l) px = minX - rad;
        else if (m == r) px = maxX + rad;
        else if (m == t) py = minY - rad;
        else py = maxY + rad;
      }
    }
  }

  private void resolveBuildingCollisions(float rad, boolean inCar) {
    for (GameBuildings.Building b : buildingManager.buildings) {
      if (px + rad < b.x - 2f || px - rad > b.x + b.w + 2f
          || py + rad < b.y - 2f || py - rad > b.y + b.h + 2f) continue;

      if (inCar) {
        pushPlayerOutOfRect(b.x, b.y, b.x + b.w, b.y + b.h, rad);
        continue;
      }

      float wallT = 6f;
      float doorW = GameBuildings.getDoorWidth(b);
      float doorCenter = GameBuildings.getDoorCenterX(b);
      float doorL = doorCenter - doorW * 0.5f;
      float doorR = doorCenter + doorW * 0.5f;

      pushPlayerOutOfRect(b.x, b.y, b.x + b.w, b.y + wallT, rad);
      pushPlayerOutOfRect(b.x, b.y, b.x + wallT, b.y + b.h, rad);
      pushPlayerOutOfRect(b.x + b.w - wallT, b.y, b.x + b.w, b.y + b.h, rad);
      pushPlayerOutOfRect(b.x, b.y + b.h - wallT, doorL, b.y + b.h, rad);
      pushPlayerOutOfRect(doorR, b.y + b.h - wallT, b.x + b.w, b.y + b.h, rad);

      if (GameBuildings.isCabin(b.type, b.biome, b.name)) {
        float splitX = b.x + b.w * 0.45f;
        float splitY = b.y + b.h * 0.49f;
        float hDoorW = 30f;
        float leftHallX = b.x + (splitX - b.x) * 0.5f - hDoorW * 0.5f;
        float rightHallX = splitX + (b.x + b.w - splitX) * 0.5f - hDoorW * 0.5f;
        pushPlayerOutOfRect(b.x + wallT, splitY - 2.5f, leftHallX, splitY + 2.5f, rad);
        pushPlayerOutOfRect(leftHallX + hDoorW, splitY - 2.5f, rightHallX, splitY + 2.5f, rad);
        pushPlayerOutOfRect(rightHallX + hDoorW, splitY - 2.5f, b.x + b.w - wallT, splitY + 2.5f, rad);

        float vDoorH = 30f;
        float topDoorY = b.y + (splitY - b.y) * 0.5f - vDoorH * 0.5f;
        float btmDoorY = splitY + (b.y + b.h - splitY) * 0.5f - vDoorH * 0.5f;
        pushPlayerOutOfRect(splitX - 2.5f, b.y + wallT, splitX + 2.5f, topDoorY, rad);
        pushPlayerOutOfRect(splitX - 2.5f, topDoorY + vDoorH, splitX + 2.5f, btmDoorY, rad);
        pushPlayerOutOfRect(splitX - 2.5f, btmDoorY + vDoorH, splitX + 2.5f, b.y + b.h - wallT, rad);
      }
    }
  }

  private void resolvePlayerCollisions() {
    resolvePlayerCollisions(false);
  }

  private void resolvePlayerCollisions(boolean inCar) {
    float treeRad = inCar ? 10.5f : 5.2f;
    float structRad = inCar ? 10.5f : 5.5f;
    resolveBuildingCollisions(inCar ? 11f : 5.5f, inCar);

    int ptx = (int) Math.floor(px / TREE_CELL), pty = (int) Math.floor(py / TREE_CELL);
    for (int tx = ptx - 1; tx <= ptx + 1; tx++) for (int ty = pty - 1; ty <= pty + 1; ty++) {
      int hash = cellHash(tx, ty);
      if (!hasTreeAtCell(tx, ty, hash) || choppedTrees.contains(gridKey(tx, ty))) continue;
      float trX = treeWorldX(tx, hash), trY = treeWorldY(ty, hash);
      if (overlapsBuilding(trX, trY, 22f)) continue;
      float dx = px - trX, dy = py - trY, d = (float) Math.hypot(dx, dy);
      if (d < treeRad && d > 0.001f) { px = trX + (dx / d) * treeRad; py = trY + (dy / d) * treeRad; }
    }
    for (PlantedTree pt : plantedTrees) {
      if (!pt.grown) continue;
      float dx = px - pt.x, dy = py - pt.y, d = (float) Math.hypot(dx, dy);
      if (d < treeRad && d > 0.001f) { px = pt.x + (dx / d) * treeRad; py = pt.y + (dy / d) * treeRad; }
    }
    int pgx = (int) Math.floor(px / GRID_SIZE), pgy = (int) Math.floor(py / GRID_SIZE);
    for (int gx = pgx - 1; gx <= pgx + 1; gx++) for (int gy = pgy - 1; gy <= pgy + 1; gy++) {
      Structure st = structures.get(gridKey(gx, gy));
      if ((st != null && isSolidToPlayer(st.type)) || isSolidImpassable(gx, gy)) pushPoint(true, null, gx, gy, structRad);
    }
  }

  private void resolveZombieCollision(Zombie z) {
    float rad = (z.variant == 2) ? 8.2f : 7.2f;
    for (GameBuildings.Building b : buildingManager.buildings) {
      if (z.x + rad >= b.x && z.x - rad <= b.x + b.w && z.y + rad >= b.y && z.y - rad <= b.y + b.h) {
        float cx = Math.max(b.x, Math.min(z.x, b.x + b.w));
        float cy = Math.max(b.y, Math.min(z.y, b.y + b.h));
        float dx = z.x - cx, dy = z.y - cy, d2 = dx * dx + dy * dy;
        if (d2 < rad * rad) {
          if (d2 > 0.0001f) {
            float d = (float) Math.sqrt(d2);
            z.x = cx + (dx / d) * rad;
            z.y = cy + (dy / d) * rad;
          } else {
            float l = z.x - b.x, r = b.x + b.w - z.x, t = z.y - b.y, bt = b.y + b.h - z.y;
            float m = Math.min(Math.min(l, r), Math.min(t, bt));
            if (m == l) z.x = b.x - rad;
            else if (m == r) z.x = b.x + b.w + rad;
            else if (m == t) z.y = b.y - rad;
            else z.y = b.y + b.h + rad;
          }
        }
      }
    }
    int zgx = (int) Math.floor(z.x / GRID_SIZE), zgy = (int) Math.floor(z.y / GRID_SIZE);
    for (int gx = zgx - 1; gx <= zgx + 1; gx++) for (int gy = zgy - 1; gy <= zgy + 1; gy++) {
      Structure st = structures.get(gridKey(gx, gy));
      if ((st != null && isSolidToZombies(st.type)) || isSolidImpassable(gx, gy)) {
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
    if (wood < cw || stone < cs) { floatingTexts.add(new FloatingText(px, py - 15f, "Need " + cw + "W " + cs + "S", 0xffff6666)); return; }
    if (cw > 0) consumeItem(ITEM_WOOD, cw);
    if (cs > 0) consumeItem(ITEM_STONE, cs);

    farmCrops.remove(gridKey(targetGx, targetGy));
    structures.put(gridKey(targetGx, targetGy), new Structure(targetGx, targetGy, selectedStructure));
    if (!hasBasePlaced || selectedStructure == ST_FIRE || selectedStructure == ST_CHEST || selectedStructure == ST_BED) {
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

  private void tryCraftUpgrade(int i) {
    if (craftPage == 0) {
      if (i == 0 && getItemCount(ITEM_RAGS) >= 2 && wood >= 1) {
        consumeItem(ITEM_RAGS, 2); consumeItem(ITEM_WOOD, 1); giveOrDropItem(ITEM_MEDKIT, 1, px, py, "+1 Field Medkit", 0xff7ae070);
      } else if (i == 1 && scrap >= 1 && wood >= 1) {
        consumeItem(ITEM_SCRAP, 1); consumeItem(ITEM_WOOD, 1); giveOrDropItem(ITEM_EMPTY_BOTTLE, 2, px, py, "+2 Empty Bottles", 0xff7ad2ff);
      } else if (i == 2 && getItemCount(ITEM_PISTOL) == 0 && scrap >= 4 && wood >= 2 && stone >= 2) {
        consumeItem(ITEM_SCRAP, 4); consumeItem(ITEM_WOOD, 2); consumeItem(ITEM_STONE, 2);
        giveOrDropItem(ITEM_PISTOL, 1, px, py, "+Handmade Pistol [G]", 0xffffd859);
        currentWeapon = WEP_PISTOL; equippedGunItem = ITEM_PISTOL;
      } else if (i == 3 && scrap >= 1 && stone >= 1) {
        consumeItem(ITEM_SCRAP, 1); consumeItem(ITEM_STONE, 1); giveOrDropItem(ITEM_AMMO, 8, px, py, "+8 Ammo", 0xffd2dae6);
      } else if (i == 4 && batLevel < 4 && wood >= 4 && stone >= 2) {
        consumeItem(ITEM_WOOD, 4); consumeItem(ITEM_STONE, 2); batLevel++; batDamage++; sfxFlags |= 8;
        floatingTexts.add(new FloatingText(px, py - 15f, "Bat Lv." + batLevel + "!", 0xffffd859));
      } else if (i == 5 && wood >= 3) {
        consumeItem(ITEM_WOOD, 3); giveOrDropItem(ITEM_SPEAR, 1, px, py, "+Wooden Spear", 0xffffd859); currentWeapon = WEP_SPEAR;
      } else if (i == 6 && wood >= 2 && stone >= 4) {
        consumeItem(ITEM_WOOD, 2); consumeItem(ITEM_STONE, 4); giveOrDropItem(ITEM_SLEDGE, 1, px, py, "+Heavy Sledge", 0xffffd859); currentWeapon = WEP_SLEDGE;
      } else if (i == 7 && getItemCount(ITEM_FLASHLIGHT) == 0 && scrap >= 2 && getItemCount(ITEM_BATTERY) >= 1) {
        consumeItem(ITEM_SCRAP, 2); consumeItem(ITEM_BATTERY, 1); giveOrDropItem(ITEM_FLASHLIGHT, 1, px, py, "+Flashlight [L]", 0xffffe27a); hasFlashlight = true; flashlightOn = true;
      } else if (i == 8 && scrap >= 5 && stone >= 2) {
        consumeItem(ITEM_SCRAP, 5); consumeItem(ITEM_STONE, 2); giveOrDropItem(ITEM_REPAIRKIT, 1, px, py, "+Repair Kit", 0xff7ae070);
      } else if (i == 9 && wood >= 6) {
        selectedStructure = ST_BED; buildMode = true; demolishMode = false; craftOpen = false;
      } else if (i == 10 && wood >= 4) {
        selectedStructure = ST_CHEST; buildMode = true; demolishMode = false; craftOpen = false;
      } else if (i == 11 && wood >= 1) {
        consumeItem(ITEM_WOOD, 1); giveOrDropItem(ITEM_RAGS, 2, px, py, "+2 Rags", 0xfff0e6d2);
      }
    } else {
      boolean nearFire = isNearCampfire(px, py, 34f);
      if (i == 0 && getItemCount(ITEM_ROD) == 0 && wood >= 3 && getItemCount(ITEM_RAGS) >= 2) {
        consumeItem(ITEM_WOOD, 3); consumeItem(ITEM_RAGS, 2); giveOrDropItem(ITEM_ROD, 1, px, py, "+Fishing Rod", 0xff7ad2ff); currentWeapon = WEP_ROD;
      } else if (i == 1 && getItemCount(ITEM_HOE) == 0 && wood >= 2 && stone >= 1) {
        consumeItem(ITEM_WOOD, 2); consumeItem(ITEM_STONE, 1); giveOrDropItem(ITEM_HOE, 1, px, py, "+Wooden Hoe", 0xffa8f59c); currentWeapon = WEP_HOE;
      } else if (i == 2 && getItemCount(ITEM_BUCKET) == 0 && scrap >= 3) {
        consumeItem(ITEM_SCRAP, 3); giveOrDropItem(ITEM_BUCKET, 1, px, py, "+Metal Bucket", 0xffd5dde8); currentWeapon = WEP_BUCKET;
      } else if (i == 3 && reachLevel < 3 && wood >= 3 && stone >= 3) {
        consumeItem(ITEM_WOOD, 3); consumeItem(ITEM_STONE, 3); reachLevel++; sfxFlags |= 8;
      } else if (i == 4 && nearFire && getItemCount(ITEM_RAW_FISH) >= 1) {
        consumeItem(ITEM_RAW_FISH, 1); giveOrDropItem(ITEM_COOKED_FISH, 1, px, py, "+1 Cooked Fish", 0xffffbe55);
      } else if (i == 5 && nearFire && getItemCount(ITEM_RAW_MEAT) >= 1) {
        consumeItem(ITEM_RAW_MEAT, 1); giveOrDropItem(ITEM_COOKED_MEAT, 1, px, py, "+1 Cooked Meat", 0xffffbe55);
      } else if (i == 6 && nearFire && getItemCount(ITEM_WHEAT) >= 2) {
        consumeItem(ITEM_WHEAT, 2); giveOrDropItem(ITEM_BREAD, 1, px, py, "+1 Bread", 0xffffd859);
      } else if (i == 7 && nearFire && getItemCount(ITEM_POTATO) >= 1) {
        consumeItem(ITEM_POTATO, 1); giveOrDropItem(ITEM_BAKED_POTATO, 1, px, py, "+1 Baked Potato", 0xffffd859);
      } else if (i == 8 && wood >= 2) {
        consumeItem(ITEM_WOOD, 2); giveOrDropItem(ITEM_SAPLING, 2, px, py, "+2 Saplings", 0xff8ce06c);
      } else if (i == 9 && getItemCount(ITEM_WHEAT) >= 1) {
        consumeItem(ITEM_WHEAT, 1); giveOrDropItem(ITEM_SEEDS, 2, px, py, "+2 Seeds", 0xffe8c266);
      } else if (i == 10 && scrap >= 3) {
        consumeItem(ITEM_SCRAP, 3); giveOrDropItem(ITEM_GAS_EMPTY, 1, px, py, "+1 Empty Gas Can", 0xffffa666);
      } else if (i == 11 && wood >= 4 && stone >= 2) {
        selectedStructure = ST_FIRE; buildMode = true; demolishMode = false; craftOpen = false;
      }
    }
  }

  private void handleCarInteract() {
    if (drivenCar != null) {
      drivenCar.x = px; drivenCar.y = py;
      drivenCar = null;
      floatingTexts.add(new FloatingText(px, py - 15f, "Exited Car", 0xffd5dde8));
      return;
    }

    GameSettlements.Npc talkNpc = getNearbyNpc(px, py, 28f);
    if (talkNpc != null) {
      if (talkNpc.downed) {
        if (consumeItem(ITEM_MEDKIT, 1) || consumeItem(ITEM_BANDAGE, 1)) {
          talkNpc.downed = false;
          talkNpc.hp = 50;
          talkNpc.affinity = Math.min(100, talkNpc.affinity + 15);
          sfxFlags |= 8;
          floatingTexts.add(new FloatingText(talkNpc.x, talkNpc.y - 18f, talkNpc.name + " Revived!", 0xff7ae070));
        } else {
          floatingTexts.add(new FloatingText(px, py - 15f, "Need Medkit or Bandage to Revive!", 0xffff7a7a));
        }
        return;
      }
      activeTalkNpc = talkNpc;
      dialogueBranch = 0;
      if (talkNpc.roleType == GameSettlements.ROLE_TRADER) {
        shopTab = 0;
        tradeOpen = true;
      } else {
        dialogueOpen = true;
      }
      clearInputState();
      return;
    }

    GameFactions.FactionNpc surv = getNearbySurvivor(px, py, 34f);
    if (surv != null) {
      interactWithSurvivor(surv);
      return;
    }

    if (isFishing) {
      triggerFishingAction();
      return;
    }

    if (getItemCount(ITEM_GAS_EMPTY) > 0 && tryFillGasCans()) {
      sfxFlags |= 8;
      return;
    }

    if (tryFillWaterBottles()) {
      sfxFlags |= 8;
      return;
    }

    Structure bed = getNearbyBed(px, py, 26f);
    if (bed != null) {
      bedSpawnX = (bed.gx + 0.5f) * GRID_SIZE;
      bedSpawnY = (bed.gy + 0.5f) * GRID_SIZE;
      hasBedSpawn = true;
      boolean isDuskOrNight = (dayTime >= 0.48f || dayTime < 0.08f);
      if (isDuskOrNight) {
        if (dayTime >= 0.48f) dayCount++;
        dayTime = 0.20f;
        health = Math.min(100, health + 30);
        stamina = 100f;
        coldLevel = 0f;
        wetness = 0f;
        floatingTexts.add(new FloatingText(px, py - 18f, "Slept to Dawn! Saved & Spawn Set", 0xff8ce06c));
      } else {
        floatingTexts.add(new FloatingText(px, py - 18f, "Spawn Set & Game Saved!", 0xff7ad2ff));
      }
      sfxFlags |= 8;
      saveGameState();
      return;
    }

    Structure chest = getNearbyChest(px, py, 26f);
    if (chest != null) {
      openCompanionPack = null;
      openTrunkCar = null;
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

    if (tryCookAtCampfire()) {
      sfxFlags |= 8;
      return;
    }

    TrashCan tc = getNearbyTrashCan(px, py, 24f);
    if (tc != null) {
      checkTrashCanLoot(tc.x, tc.y);
      return;
    }

    if (currentWeapon == WEP_ROD || currentWeapon == WEP_HOE || currentWeapon == WEP_BUCKET
        || currentWeapon == WEP_EMPTY_BOTTLE || currentWeapon >= WEP_SAPLING) {
      triggerAttack();
    }
  }
  private void tryOpenCarTrunk() {
    Car target = (drivenCar != null) ? drivenCar : getNearbyCar(px, py, 30f);
    if (target == null) {
      floatingTexts.add(new FloatingText(px, py - 15f, "No Car Nearby", 0xffffa0a0));
      return;
    }
    if (!target.working) {
      floatingTexts.add(new FloatingText(target.x, target.y - 15f, "Repair Car First!", 0xffff7a7a));
      return;
    }
    openCompanionPack = null;
    openChestStructure = null;
    openTrunkCar = target;
    chestOpen = true;
    chestLastFocusedChest = true;
    clearInputState();
  }

  private void tryChargeCarWithBattery() {
    Car target = (drivenCar != null) ? drivenCar : getNearbyCar(px, py, 30f);
    if (target == null || !target.working) {
      floatingTexts.add(new FloatingText(px, py - 15f, "No Working Car Nearby", 0xffffa0a0));
      return;
    }
    if (target.fuel >= 99f) {
      floatingTexts.add(new FloatingText(px, py - 15f, "Car Fuel Full!", 0xffd5dde8));
      return;
    }
    GameBuildings.Building pump = getNearbyGasPump(target.x, target.y, 38f);
    if (pump != null && pump.fuelReserve > 1f) {
      float need = 100f - target.fuel;
      float take = Math.min(need, pump.fuelReserve);
      target.fuel = Math.min(100f, target.fuel + take);
      pump.fuelReserve -= take;
      sfxFlags |= 8;
      floatingTexts.add(new FloatingText(px, py - 16f, "Pumped Gas (" + (int) target.fuel + "%)", 0xff5eff82));
      return;
    }
    if (consumeItem(ITEM_GAS_FULL, 1)) {
      target.fuel = 100f;
      giveOrDropItem(ITEM_GAS_EMPTY, 1, px, py, null, 0);
      sfxFlags |= 8;
      floatingTexts.add(new FloatingText(px, py - 16f, "Car Refueled (100%)!", 0xff5eff82));
    } else {
      floatingTexts.add(new FloatingText(px, py - 16f, "Need Full Gas Can!", 0xffff7a7a));
    }
  }

  private int addItemToSlotsCount(InvSlot[] slots, int type, int amount) {
    if (slots == null || amount <= 0) return 0;
    int rem = amount;
    int maxS = ITEM_MAX_STACK[type];
    for (InvSlot s : slots) {
      if (!s.isEmpty() && s.type == type && s.count < maxS) {
        int space = maxS - s.count;
        int add = Math.min(rem, space);
        if (add > 0) {
          s.count += add; rem -= add;
          if (rem <= 0) return amount;
        }
      }
    }
    for (InvSlot s : slots) {
      if (s.isEmpty()) {
        int add = Math.min(rem, maxS);
        s.type = type; s.count = add; rem -= add;
        if (rem <= 0) return amount;
      }
    }
    return amount - rem;
  }

  private void refreshOpenBuildingLootStatus() {
    if (openChestStructure == null) return;
    float cx = (openChestStructure.gx + 0.5f) * GRID_SIZE, cy = (openChestStructure.gy + 0.5f) * GRID_SIZE;
    for (GameBuildings.Building b : buildingManager.buildings) {
      if (cx >= b.x && cx <= b.x + b.w && cy >= b.y && cy <= b.y + b.h) {
        checkBuildingLooted(b);
      }
    }
  }

  private boolean handleChestTouch(float tx, float ty) {
    if (modalCloseRect.contains(tx, ty) || !modalRect.contains(tx, ty)) {
      refreshOpenBuildingLootStatus();
      chestOpen = false; openChestStructure = null; openTrunkCar = null; openCompanionPack = null; return true;
    }

    long now = System.currentTimeMillis();
    for (int i = 0; i < INV_SLOTS; i++) {
      if (chestSlotRects[i].contains(tx, ty)) {
        selectedChestSlot = i; chestLastFocusedChest = true;
        if (lastSlotTapIdx == i && lastSlotTapWasChest && (now - lastSlotTapTime) < 340L) transferFromChest(true);
        lastSlotTapIdx = i; lastSlotTapWasChest = true; lastSlotTapTime = now;
        return true;
      }
      if (invSlotRects[i].contains(tx, ty)) {
        selectedInvSlot = i; chestLastFocusedChest = false;
        if (lastSlotTapIdx == i && !lastSlotTapWasChest && (now - lastSlotTapTime) < 340L) transferToChest(true);
        lastSlotTapIdx = i; lastSlotTapWasChest = false; lastSlotTapTime = now;
        return true;
      }
    }

    InvSlot[] slots = getOpenContainerSlots();
    if (slots == null) return true;

    if (chestStoreOneRect.contains(tx, ty)) { transferToChest(false); return true; }
    if (chestStoreStackRect.contains(tx, ty)) { transferToChest(true); return true; }
    if (chestTakeOneRect.contains(tx, ty)) { transferFromChest(false); return true; }
    if (chestTakeStackRect.contains(tx, ty)) { transferFromChest(true); return true; }

    if (chestStoreAllRect.contains(tx, ty)) {
      for (InvSlot s : inventory) {
        if (!s.isEmpty()) {
          int moved = addItemToSlotsCount(slots, s.type, s.count);
          s.count -= moved;
          if (s.count <= 0) s.clear();
        }
      }
      syncResources(); sfxFlags |= 8;
      floatingTexts.add(new FloatingText(px, py - 15f, "Stored All Items!", 0xff7ae070));
      return true;
    }

    if (chestTakeAllRect.contains(tx, ty)) {
      for (InvSlot cs : slots) {
        if (!cs.isEmpty()) {
          int moved = addItemToSlotsCount(inventory, cs.type, cs.count);
          cs.count -= moved;
          if (cs.count <= 0) cs.clear();
        }
      }
      syncResources(); sfxFlags |= 8;
      refreshOpenBuildingLootStatus();
      floatingTexts.add(new FloatingText(px, py - 15f, "Took All Items!", 0xff7ae070));
      return true;
    }
    return true;
  }

  private void transferToChest(boolean all) {
    InvSlot[] slots = getOpenContainerSlots();
    if (slots == null || selectedInvSlot < 0 || selectedInvSlot >= INV_SLOTS) return;
    InvSlot s = inventory[selectedInvSlot];
    if (s.isEmpty()) return;
    int amt = all ? s.count : 1;
    int moved = addItemToSlotsCount(slots, s.type, amt);
    if (moved > 0) {
      s.count -= moved;
      if (s.count <= 0) s.clear();
      syncResources(); sfxFlags |= 8;
    } else {
      floatingTexts.add(new FloatingText(px, py - 15f, "Container Full!", 0xffff7a7a));
    }
  }

  private void transferFromChest(boolean all) {
    InvSlot[] slots = getOpenContainerSlots();
    if (slots == null || selectedChestSlot < 0 || selectedChestSlot >= INV_SLOTS) return;
    InvSlot cs = slots[selectedChestSlot];
    if (cs.isEmpty()) return;
    int amt = all ? cs.count : 1;
    int moved = addItemToSlotsCount(inventory, cs.type, amt);
    if (moved > 0) {
      cs.count -= moved;
      if (cs.count <= 0) cs.clear();
      syncResources(); sfxFlags |= 8;
      refreshOpenBuildingLootStatus();
    } else {
      floatingTexts.add(new FloatingText(px, py - 15f, "Bag Full!", 0xffff7a7a));
    }
  }
  private void quickStackToChest() {
    InvSlot[] slots = getOpenContainerSlots();
    if (slots == null) return;
    HashSet<Integer> present = new HashSet<>();
    for (InvSlot cs : slots) {
      if (!cs.isEmpty()) present.add(cs.type);
    }
    int moved = 0;
    for (InvSlot s : inventory) {
      if (!s.isEmpty() && present.contains(s.type)) {
        int amt = s.count;
        if (addItemToSlots(slots, s.type, amt)) {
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

  private void triggerFishingAction() {
    if (!isFishing) {
      float[] pt = findNearestLakePoint(px, py, aimX, aimY);
      if (pt != null) {
        isFishing = true;
        fishBite = false;
        bobberX = pt[0]; bobberY = pt[1];
        fishWaitTimer = 3.0f + random.nextFloat() * 5.0f;
        sfxFlags |= 1;
        floatingTexts.add(new FloatingText(bobberX, bobberY - 8f, "Cast!", 0xff7ad2ff));
      } else {
        floatingTexts.add(new FloatingText(px, py - 15f, "Stand near a Lake!", 0xff7ad2ff));
      }
    } else {
      if (fishBite) {
        isFishing = false; fishBite = false;
        float r = random.nextFloat();
        if (r < 0.82f) giveOrDropItem(ITEM_RAW_FISH, 1, px, py, "+1 Raw Fish!", 0xff7ad2ff);
        else if (r < 0.92f) giveOrDropItem(ITEM_SCRAP, 1, px, py, "+1 Scrap (Catch)", 0xffcfd8e0);
        else giveOrDropItem(ITEM_BATTERY, 1, px, py, "+1 Battery (Catch)", 0xffffe27a);
      } else {
        isFishing = false;
        floatingTexts.add(new FloatingText(px, py - 15f, "Reeled In", 0xffcfd8e6));
      }
    }
  }

  private boolean tryHarvestOrPlantAt(int gx, int gy, int preferredCropType) {
    long key = gridKey(gx, gy);
    FarmCrop fc = farmCrops.get(key);
    if (fc == null) return false;
    float cx = (gx + 0.5f) * GRID_SIZE, cy = (gy + 0.5f) * GRID_SIZE;
    if (fc.cropType >= 0 && fc.stage >= 3) {
      if (fc.cropType == 0) {
        giveOrDropItem(ITEM_WHEAT, 2, cx, cy, "+2 Wheat", 0xffffd859);
        giveOrDropItem(ITEM_SEEDS, 1 + random.nextInt(2), cx, cy - 4f, "+Seeds", 0xffe8c266);
      } else if (fc.cropType == 1) {
        giveOrDropItem(ITEM_CARROT, 2 + random.nextInt(2), cx, cy, "+Carrots", 0xffff9e4d);
      } else {
        giveOrDropItem(ITEM_POTATO, 2 + random.nextInt(2), cx, cy, "+Potatoes", 0xffd6a669);
      }
      fc.cropType = -1; fc.stage = 0; fc.growthTimer = 0f;
      return true;
    }
    if (fc.cropType == -1) {
      int useItem = -1;
      int cropId = -1;
      if (preferredCropType == 0 && getItemCount(ITEM_SEEDS) > 0) { useItem = ITEM_SEEDS; cropId = 0; }
      else if (preferredCropType == 1 && getItemCount(ITEM_CARROT) > 0) { useItem = ITEM_CARROT; cropId = 1; }
      else if (preferredCropType == 2 && getItemCount(ITEM_POTATO) > 0) { useItem = ITEM_POTATO; cropId = 2; }
      else if (getItemCount(ITEM_SEEDS) > 0) { useItem = ITEM_SEEDS; cropId = 0; }
      else if (getItemCount(ITEM_CARROT) > 0) { useItem = ITEM_CARROT; cropId = 1; }
      else if (getItemCount(ITEM_POTATO) > 0) { useItem = ITEM_POTATO; cropId = 2; }

      if (useItem >= 0 && consumeItem(useItem, 1)) {
        fc.cropType = cropId; fc.stage = 0; fc.growthTimer = 0f;
        sfxFlags |= 8;
        floatingTexts.add(new FloatingText(cx, cy - 8f, "Planted!", 0xff9ef58e));
        return true;
      } else {
        floatingTexts.add(new FloatingText(cx, cy - 8f, "Need Seeds/Carrot/Potato", 0xffffa0a0));
        return true;
      }
    }
    return false;
  }

  private void triggerAttack() {
    hasAttacked = true;
    if (drivenCar != null) return;

    checkTrashCanLoot(px + aimX * 18f, py + aimY * 18f);

    if (currentWeapon == WEP_ROD) {
      triggerFishingAction();
      return;
    }

    if (currentWeapon == WEP_EMPTY_BOTTLE) {
      if (!tryFillWaterBottles()) {
        floatingTexts.add(new FloatingText(px, py - 15f, "Stand near Lake/Collector!", 0xff7ad2ff));
      } else {
        sfxFlags |= 8;
      }
      return;
    }

    if (currentWeapon == WEP_BUCKET) {
      for (Animal a : animals) {
        if (a.alive && a.type == AN_COW && !a.isBaby && Math.hypot(a.x - px, a.y - py) < 32f) {
          if (a.milkCooldown <= 0f) {
            a.tamed = true;
            a.milkCooldown = 45f;
            giveOrDropItem(ITEM_MILK, 1, a.x, a.y, "+1 Fresh Milk!", 0xffffffff);
          } else {
            floatingTexts.add(new FloatingText(a.x, a.y - 14f, "Wait " + (int) a.milkCooldown + "s", 0xffcfd8e6));
          }
          return;
        }
      }
      floatingTexts.add(new FloatingText(px, py - 15f, "Use near a Cow!", 0xffd5dde8));
      return;
    }

    if (currentWeapon == WEP_SAPLING) {
      if (getItemCount(ITEM_SAPLING) <= 0) { currentWeapon = WEP_BAT; return; }
      float wx = px + aimX * 20f, wy = py + aimY * 20f;
      int gx = (int) Math.floor(wx / GRID_SIZE), gy = (int) Math.floor(wy / GRID_SIZE);
      if (!isTillableTile(gx, gy) || isLakeAt(wx, wy)) {
        floatingTexts.add(new FloatingText(px, py - 15f, "Can't plant here!", 0xffff7a7a));
        return;
      }
      for (PlantedTree pt : plantedTrees) {
        if (Math.hypot(pt.x - wx, pt.y - wy) < 18f) {
          floatingTexts.add(new FloatingText(px, py - 15f, "Too close to tree!", 0xffffa0a0));
          return;
        }
      }
      if (consumeItem(ITEM_SAPLING, 1)) {
        plantedTrees.add(new PlantedTree(wx, wy, 0f, false, random.nextInt(4)));
        sfxFlags |= 8;
        floatingTexts.add(new FloatingText(wx, wy - 10f, "Planted Sapling!", 0xff8ce06c));
        if (getItemCount(ITEM_SAPLING) <= 0) currentWeapon = WEP_BAT;
      }
      return;
    }

    if (currentWeapon == WEP_SEEDS || currentWeapon == WEP_WHEAT || currentWeapon == WEP_CARROT || currentWeapon == WEP_POTATO) {
      int foodItem = getHeldItemType();
      for (Animal a : animals) {
        if (a.alive && !a.isBaby && matchesFavoriteFood(a.type, currentWeapon) && Math.hypot(a.x - px, a.y - py) < 32f) {
          if (a.breedCooldown <= 0f && a.loveTimer <= 0f) {
            if (consumeItem(foodItem, 1)) {
              a.tamed = true;
              a.loveTimer = 18f;
              sfxFlags |= 8;
              floatingTexts.add(new FloatingText(a.x, a.y - 14f, "♥ Love Mode!", 0xffff6688));
              if (getItemCount(foodItem) <= 0) currentWeapon = WEP_BAT;
              return;
            }
          }
        }
      }
      int[] tg = getPreviewGridTarget();
      int pref = (currentWeapon == WEP_SEEDS) ? 0 : (currentWeapon == WEP_CARROT ? 1 : (currentWeapon == WEP_POTATO ? 2 : -1));
      if (pref >= 0 && tryHarvestOrPlantAt(tg[0], tg[1], pref)) {
        if (getItemCount(foodItem) <= 0) currentWeapon = WEP_BAT;
        return;
      }
    }

    if (currentWeapon == WEP_HOE) {
      swingTimer = SWING_DURATION; sfxFlags |= 1;
      int[] tg = getPreviewGridTarget();
      if (tryHarvestOrPlantAt(tg[0], tg[1], -1)) return;
      if (isTillableTile(tg[0], tg[1])) {
        farmCrops.put(gridKey(tg[0], tg[1]), new FarmCrop(tg[0], tg[1], -1, 0, 0f));
        sfxFlags |= 2;
        float cx = (tg[0] + 0.5f) * GRID_SIZE, cy = (tg[1] + 0.5f) * GRID_SIZE;
        floatingTexts.add(new FloatingText(cx, cy - 8f, "Tilled Soil", 0xffd6a669));
        if (random.nextFloat() < 0.22f) giveOrDropItem(ITEM_SEEDS, 1, cx, cy - 4f, "+1 Wheat Seeds", 0xffe8c266);
      } else {
        floatingTexts.add(new FloatingText(px, py - 15f, "Cannot Till Here", 0xffffa0a0));
      }
      return;
    }

   if (currentWeapon == WEP_PISTOL) {
      if (getItemCount(equippedGunItem) <= 0) { currentWeapon = WEP_BAT; return; }
      if (gunShootCooldown > 0f) return;
      if (consumeItem(ITEM_AMMO, 1)) {
        gunShootCooldown = getGunCooldown(equippedGunItem);
        sfxFlags |= 1;
        shakeTimer = 0.08f; shakeIntensity = 1.4f;
        int dmg = getGunDamage(equippedGunItem);
        float bSpeed = getGunBulletSpeed(equippedGunItem);
        float life = getGunRangeLife(equippedGunItem);
        int pellets = getGunPellets(equippedGunItem);

        float shotDx = aimX, shotDy = aimY;
        if (!mouseAiming) {
          float[] lock = findAimLockTarget(bSpeed * life, 0.55f);
          if (lock != null) {
            float ldx = lock[0] - px, ldy = lock[1] - (py - 5f);
            float ld = (float) Math.hypot(ldx, ldy);
            if (ld > 1f) { shotDx = ldx / ld; shotDy = ldy / ld; }
          }
        }
        float baseAng = (float) Math.atan2(shotDy, shotDx);
        for (int p = 0; p < pellets; p++) {
          float spread = (pellets > 1) ? ((p - (pellets - 1) * 0.5f) * 0.13f + (random.nextFloat() - 0.5f) * 0.05f) : 0f;
          float ang = baseAng + spread;
          bullets.add(new Bullet(px + shotDx * 6f, py - 5f + shotDy * 6f, (float) Math.cos(ang) * bSpeed, (float) Math.sin(ang) * bSpeed, life, dmg));
        }
      } else {
        gunShootCooldown = 0.5f;
        floatingTexts.add(new FloatingText(px, py - 15f, "Out of Ammo!", 0xffff7a7a));
      }
      return;
    }

    swingTimer = SWING_DURATION; sfxFlags |= 1;

    int dmg = batDamage;
    float rng = 32f + (reachLevel - 1) * 7f;
    float kf = 135f + (reachLevel - 1) * 40f;
    float stamDrain = 1f;

    if (currentWeapon == WEP_SPEAR) {
      rng = 46f; dmg = batDamage + 1; kf = 110f; stamDrain = 4.5f;
    } else if (currentWeapon == WEP_SLEDGE) {
      rng = 30f; dmg = batDamage + 3; kf = 210f; stamDrain = 11f;
    }

    stamina = Math.max(0f, stamina - stamDrain);

    int maxHits = (currentWeapon == WEP_SLEDGE ? 3 : 2);
    int hits = 0;
    for (Zombie z : zombies) {
      if (!z.alive) continue;
      float dx = z.x - px, dy = z.y - py, d = (float) Math.hypot(dx, dy);
      if (d < rng) {
        hits++;
        float nx = (d > 0.01f) ? dx / d : (facingRight ? 1f : -1f), ny = (d > 0.01f) ? dy / d : 0f;
        damageZombie(z, dmg, nx * kf, ny * kf);
        if (hits >= maxHits) break;
      }
    }
    if (hits < maxHits) {
      for (GameFactions.FactionNpc fn : factionManager.factionNpcs) {
        if (!fn.alive || fn.type != GameFactions.TYPE_RAIDER) continue;
        float dx = fn.x - px, dy = fn.y - py, d = (float) Math.hypot(dx, dy);
        if (d < rng) {
          hits++;
          float nx = (d > 0.01f) ? dx / d : (facingRight ? 1f : -1f), ny = (d > 0.01f) ? dy / d : 0f;
          damageRaider(fn, dmg * 5, nx * kf, ny * kf);
          if (hits >= maxHits) break;
        }
      }
    }
    if (hits > 0) { sfxFlags |= 2; shakeTimer = 0.10f; shakeIntensity = (currentWeapon == WEP_SLEDGE ? 2.5f : 1.5f); return; }

    for (Animal a : animals) {
      if (!a.alive) continue;
      float dx = a.x - px, dy = a.y - py, d = (float) Math.hypot(dx, dy);
      if (d < rng) {
        float nx = (d > 0.01f) ? dx / d : (facingRight ? 1f : -1f), ny = (d > 0.01f) ? dy / d : 0f;
        damageAnimal(a, dmg, nx * kf * 0.8f, ny * kf * 0.8f);
        sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.2f;
        return;
      }
    }

    for (int i = resources.size() - 1; i >= 0; i--) {
      Resource r = resources.get(i);
      if (r.type == 1 && Math.hypot(r.x - px, r.y - py) < 38f) {
        giveOrDropItem(ITEM_STONE, 3, r.x, r.y, "+3 Stone", 0xffcfd8e0);
        resources.remove(i);
        sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.2f;
        return;
      }
    }

    int pgx = (int) Math.floor(px / GRID_SIZE), pgy = (int) Math.floor(py / GRID_SIZE);
    for (int gx = pgx - 2; gx <= pgx + 2; gx++) for (int gy = pgy - 2; gy <= pgy + 2; gy++) {
      if (isRubbleTile(gx, gy)) {
        float rx = (gx + 0.5f) * GRID_SIZE, ry = (gy + 0.5f) * GRID_SIZE;
        if (Math.hypot(rx - px, ry - py) < 38f) {
          brokenRubble.add(gridKey(gx, gy));
          sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.2f;
          giveOrDropItem(ITEM_STONE, 3, rx, ry, "+3 Stone", 0xffcfd8e0);
          return;
        }
      }
    }

    for (int i = plantedTrees.size() - 1; i >= 0; i--) {
      PlantedTree pt = plantedTrees.get(i);
      if (pt.grown && Math.hypot(pt.x - px, pt.y - py) < 25f) {
        plantedTrees.remove(i);
        sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.1f;
        giveOrDropItem(ITEM_WOOD, 2, pt.x, pt.y, "+2 Wood", 0xffe6ba7a);
        if (++treesChoppedForSapling >= 5) {
          treesChoppedForSapling = 0;
          giveOrDropItem(ITEM_SAPLING, 1, pt.x, pt.y - 4f, "+1 Sapling", 0xff8ce06c);
        }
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
        choppedTrees.add(key);
        choppedTreeTimers.put(key, 180f);
        sfxFlags |= 2; shakeTimer = 0.08f; shakeIntensity = 1.1f;
        giveOrDropItem(ITEM_WOOD, 3, trX, trY, "+3 Wood", 0xffe6ba7a);
        if (++treesChoppedForSapling >= 5) {
          treesChoppedForSapling = 0;
          giveOrDropItem(ITEM_SAPLING, 1, trX, trY - 4f, "+1 Sapling", 0xff8ce06c);
        }
        return;
      }
    }

    int[] tg = getPreviewGridTarget();
    FarmCrop fc = farmCrops.get(gridKey(tg[0], tg[1]));
    if (fc != null && fc.cropType >= 0 && fc.stage >= 3) {
      tryHarvestOrPlantAt(tg[0], tg[1], -1);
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
      if (gameState == STATE_PLAYING && !settingsOpen && !craftOpen && !bagOpen && !chestOpen && !mapOpen
          && !dialogueOpen && !tradeOpen && health > 0) mouseAiming = true;
      return true;
    }
    return super.onHoverEvent(e);
  }

  @Override public boolean onGenericMotionEvent(MotionEvent e) {
    if ((e.getSource() & InputDevice.SOURCE_CLASS_POINTER) != 0 && e.getActionMasked() == MotionEvent.ACTION_SCROLL) {
      float v = e.getAxisValue(MotionEvent.AXIS_VSCROLL);
      if (v != 0f && gameState == STATE_PLAYING && !settingsOpen && !craftOpen && !bagOpen && !chestOpen && !mapOpen && health > 0 && buildMode) {
        selectedStructure = (selectedStructure + (v < 0f ? 1 : 8)) % 9;
        return true;
      }
    }
    return super.onGenericMotionEvent(e);
  }

  @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
    usedKeyboardOrMouse = true;
    if (keyCode == KeyEvent.KEYCODE_W || keyCode == KeyEvent.KEYCODE_DPAD_UP) {
      if (mapOpen) { mapCamY -= mapRange * 0.14f; return true; }
      kbUp = true; return true;
    }
    if (keyCode == KeyEvent.KEYCODE_S || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
      if (mapOpen) { mapCamY += mapRange * 0.14f; return true; }
      kbDown = true; return true;
    }
    if (keyCode == KeyEvent.KEYCODE_A || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
      if (mapOpen) { mapCamX -= mapRange * 0.14f; return true; }
      kbLeft = true; return true;
    }
    if (keyCode == KeyEvent.KEYCODE_D || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
      if (mapOpen) { mapCamX += mapRange * 0.14f; return true; }
      kbRight = true; return true;
    }
    if (keyCode == KeyEvent.KEYCODE_SHIFT_LEFT || keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT) { kbShift = true; return true; }

    if (event.getRepeatCount() > 0) {
      if (keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_ESCAPE
          || keyCode == KeyEvent.KEYCODE_P || keyCode == KeyEvent.KEYCODE_B || keyCode == KeyEvent.KEYCODE_C
          || keyCode == KeyEvent.KEYCODE_I || keyCode == KeyEvent.KEYCODE_TAB || keyCode == KeyEvent.KEYCODE_L
          || keyCode == KeyEvent.KEYCODE_G || keyCode == KeyEvent.KEYCODE_E || keyCode == KeyEvent.KEYCODE_F
          || keyCode == KeyEvent.KEYCODE_M || keyCode == KeyEvent.KEYCODE_H || keyCode == KeyEvent.KEYCODE_T
          || keyCode == KeyEvent.KEYCODE_R) {
        return true;
      }
      return super.onKeyDown(keyCode, event);
    }

    if (keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_P) {
      if (settingsOpen) { settingsOpen = false; saveSettingsPrefs(); }
      else if (mapOpen) mapOpen = false;
      else if (dialogueOpen) { dialogueOpen = false; activeTalkNpc = null; }
      else if (tradeOpen) { tradeOpen = false; activeTalkNpc = null; }
      else if (craftOpen) craftOpen = false;
      else if (chestOpen) { chestOpen = false; openChestStructure = null; openTrunkCar = null; openCompanionPack = null; }
      else if (bagOpen) bagOpen = false;
      else if (gameState == STATE_PLAYING && health > 0) {
        if (buildMode) buildMode = false;
        else { settingsOpen = true; clearInputState(); }
      } else if (gameState == STATE_MENU) settingsOpen = !settingsOpen;
      return true;
    }

    if (settingsOpen) return super.onKeyDown(keyCode, event);

    if (dialogueOpen) {
      if (keyCode == KeyEvent.KEYCODE_1) { dialogueBranch = 1; return true; }
      if (keyCode == KeyEvent.KEYCODE_2) { dialogueBranch = 2; return true; }
      if (keyCode == KeyEvent.KEYCODE_3) { dialogueBranch = 3; return true; }
      if (keyCode == KeyEvent.KEYCODE_4 && activeTalkNpc != null) {
        if (activeTalkNpc.roleType == GameSettlements.ROLE_TRADER) {
          shopTab = 0; dialogueOpen = false; tradeOpen = true; return true;
        }
        if (activeTalkNpc.companionId >= 0) {
          if (!activeTalkNpc.recruited) {
            for (GameSettlements.Npc n : settlementManager.npcs) {
              if (n.companionId >= 0) { n.recruited = false; n.waiting = false; }
            }
            activeTalkNpc.recruited = true;
            activeTalkNpc.waiting = false;
            activeTalkNpc.atBase = false;
            floatingTexts.add(new FloatingText(px, py - 18f, activeTalkNpc.name + " Joined!", 0xff8ce06c));
          } else {
            activeTalkNpc.waiting = !activeTalkNpc.waiting;
            floatingTexts.add(new FloatingText(activeTalkNpc.x, activeTalkNpc.y - 18f, activeTalkNpc.waiting ? "Waiting Here" : "Following", 0xffd5dde8));
          }
          dialogueOpen = false;
        } else if (activeTalkNpc.favFoodItem >= 0 && consumeItem(activeTalkNpc.favFoodItem, 1)) {
          activeTalkNpc.affinity = Math.min(100, activeTalkNpc.affinity + 20);
          floatingTexts.add(new FloatingText(activeTalkNpc.x, activeTalkNpc.y - 18f, "Gave food! Affinity +20", 0xff7ae070));
        }
        return true;
      }
      if (keyCode == KeyEvent.KEYCODE_5 && activeTalkNpc != null) {
        if (activeTalkNpc.companionId >= 0 && activeTalkNpc.recruited) {
          openCompanionPack = activeTalkNpc; openChestStructure = null; openTrunkCar = null;
          chestOpen = true; chestLastFocusedChest = true; dialogueOpen = false;
        } else {
          shopTab = 2; dialogueOpen = false; tradeOpen = true;
        }
        return true;
      }
      return true;
    }

    if (tradeOpen) return true;

    if (mapOpen) {
      if (keyCode == KeyEvent.KEYCODE_M || keyCode == KeyEvent.KEYCODE_ESCAPE) { mapOpen = false; return true; }
      if (keyCode == KeyEvent.KEYCODE_EQUALS || keyCode == KeyEvent.KEYCODE_PLUS) { mapRange = Math.max(350f, mapRange * 0.65f); return true; }
      if (keyCode == KeyEvent.KEYCODE_MINUS) { mapRange = Math.min(24000f, mapRange * 1.5f); return true; }
      if (keyCode == KeyEvent.KEYCODE_C) { mapCamX = px; mapCamY = py; return true; }
      if (keyCode == KeyEvent.KEYCODE_SPACE) { promptAddWaypoint(mapCamX, mapCamY); return true; }
      return true;
    }

    if (chestOpen) {
      if (keyCode == KeyEvent.KEYCODE_E || keyCode == KeyEvent.KEYCODE_I || keyCode == KeyEvent.KEYCODE_T) {
        chestOpen = false; openChestStructure = null; openTrunkCar = null; openCompanionPack = null; return true;
      }
      if (keyCode == KeyEvent.KEYCODE_ENTER) {
        if (chestLastFocusedChest) transferFromChest(kbShift);
        else transferToChest(kbShift);
        return true;
      }
      return super.onKeyDown(keyCode, event);
    }

    if (bagOpen) {
      if (keyCode == KeyEvent.KEYCODE_I || keyCode == KeyEvent.KEYCODE_TAB) { bagOpen = false; return true; }
      if (keyCode == KeyEvent.KEYCODE_U || keyCode == KeyEvent.KEYCODE_ENTER) { useInventorySlot(selectedInvSlot); return true; }
      if (keyCode == KeyEvent.KEYCODE_Q) { dropInventorySlot(selectedInvSlot, false); return true; }
      return super.onKeyDown(keyCode, event);
    }

    if (craftOpen) {
      if (keyCode == KeyEvent.KEYCODE_C) { craftOpen = false; return true; }
      if (keyCode >= KeyEvent.KEYCODE_1 && keyCode <= KeyEvent.KEYCODE_9) { tryCraftUpgrade(keyCode - KeyEvent.KEYCODE_1); return true; }
      return super.onKeyDown(keyCode, event);
    }

    if (gameState == STATE_MENU) {
      if (keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER) {
        if (hasSavedRun) {
          if (loadGameState()) gameState = STATE_PLAYING;
          else promptNameAndStartNewGame();
        } else {
          promptNameAndStartNewGame();
        }
        return true;
      }
      return super.onKeyDown(keyCode, event);
    }

    if (health <= 0) {
      if (keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_R) { respawnPlayerAtBed(); return true; }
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

    if (keyCode == KeyEvent.KEYCODE_T) { tryOpenCarTrunk(); return true; }
    if (keyCode == KeyEvent.KEYCODE_R) { tryChargeCarWithBattery(); return true; }
    if (keyCode == KeyEvent.KEYCODE_G) { cycleNextWeapon(); return true; }
    if (keyCode == KeyEvent.KEYCODE_H) { tryQuickHeal(); return true; }
    if (keyCode == KeyEvent.KEYCODE_M) { mapCamX = px; mapCamY = py; mapOpen = !mapOpen; clearInputState(); return true; }
    if (keyCode == KeyEvent.KEYCODE_B) { buildMode = !buildMode; if (!buildMode) demolishMode = false; return true; }
    if (keyCode == KeyEvent.KEYCODE_C) { craftOpen = true; clearInputState(); return true; }
    if (keyCode == KeyEvent.KEYCODE_I || keyCode == KeyEvent.KEYCODE_TAB) { bagOpen = true; clearInputState(); return true; }
    if (keyCode == KeyEvent.KEYCODE_L) { toggleFlashlight(); return true; }

    if (keyCode >= KeyEvent.KEYCODE_1 && keyCode <= KeyEvent.KEYCODE_9) {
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
        else if (zombieModeRect.contains(tx, ty)) {
          zombieMode = (zombieMode + 1) % ZOMBIE_MODES.length;
          ZOMBIE_IGNORE_PLAYER = (zombieMode == 0);
          sfxFlags |= 8;
          saveSettingsPrefs();
        }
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

    if (dialogueOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (modalCloseRect.contains(tx, ty) || !modalRect.contains(tx, ty)) { dialogueOpen = false; activeTalkNpc = null; return true; }
        if (dlgBtnRects[0].contains(tx, ty)) { dialogueBranch = 1; return true; }
        if (dlgBtnRects[1].contains(tx, ty)) { dialogueBranch = 2; return true; }
        if (dlgBtnRects[2].contains(tx, ty)) { dialogueBranch = 3; return true; }
        if (dlgBtnRects[3].contains(tx, ty) && activeTalkNpc != null) {
          if (activeTalkNpc.roleType == GameSettlements.ROLE_TRADER) {
            shopTab = 0; dialogueOpen = false; tradeOpen = true; return true;
          }
          if (activeTalkNpc.companionId >= 0) {
            if (!activeTalkNpc.recruited) {
              for (GameSettlements.Npc n : settlementManager.npcs) {
                if (n.companionId >= 0) { n.recruited = false; n.waiting = false; }
              }
              activeTalkNpc.recruited = true;
              activeTalkNpc.waiting = false;
              activeTalkNpc.atBase = false;
              floatingTexts.add(new FloatingText(px, py - 18f, activeTalkNpc.name + " Joined!", 0xff8ce06c));
            } else {
              activeTalkNpc.waiting = !activeTalkNpc.waiting;
              floatingTexts.add(new FloatingText(activeTalkNpc.x, activeTalkNpc.y - 18f, activeTalkNpc.waiting ? "Waiting Here" : "Following", 0xffd5dde8));
            }
            dialogueOpen = false;
            return true;
          }
          if (activeTalkNpc.favFoodItem >= 0 && consumeItem(activeTalkNpc.favFoodItem, 1)) {
            activeTalkNpc.affinity = Math.min(100, activeTalkNpc.affinity + 20);
            floatingTexts.add(new FloatingText(activeTalkNpc.x, activeTalkNpc.y - 18f, "Gave food! Affinity +20", 0xff7ae070));
            return true;
          }
        }
        if (dlgBtnRects[4].contains(tx, ty) && activeTalkNpc != null) {
          if (activeTalkNpc.companionId >= 0 && activeTalkNpc.recruited) {
            openCompanionPack = activeTalkNpc;
            openChestStructure = null;
            openTrunkCar = null;
            chestOpen = true;
            chestLastFocusedChest = true;
            dialogueOpen = false;
          } else {
            shopTab = 2;
            dialogueOpen = false;
            tradeOpen = true;
          }
          return true;
        }
        if (dlgBtnRects[5].contains(tx, ty) && activeTalkNpc != null && activeTalkNpc.companionId >= 0 && activeTalkNpc.recruited) {
          activeTalkNpc.atBase = !activeTalkNpc.atBase;
          if (activeTalkNpc.atBase) {
            activeTalkNpc.x = hasBasePlaced ? baseCoreX : activeTalkNpc.homeX;
            activeTalkNpc.y = hasBasePlaced ? baseCoreY : activeTalkNpc.homeY;
            floatingTexts.add(new FloatingText(px, py - 18f, activeTalkNpc.name + " Guarding Base", 0xff9ef58e));
          } else {
            floatingTexts.add(new FloatingText(px, py - 18f, activeTalkNpc.name + " Rejoined Party", 0xff8ce06c));
          }
          dialogueOpen = false;
          return true;
        }
      }
      return true;
    }

    if (tradeOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (modalCloseRect.contains(tx, ty) || !modalRect.contains(tx, ty)) { tradeOpen = false; activeTalkNpc = null; return true; }
        for (int t = 0; t < 4; t++) {
          if (shopTabRects[t].contains(tx, ty)) { shopTab = t; sfxFlags |= 8; return true; }
        }
        if (shopTab == 0) {
          for (int i = 0; i < 10; i++) {
            if (shopGunRects[i].contains(tx, ty)) {
              int price = SHOP_GUN_PRICES[i], gItem = SHOP_GUN_ITEMS[i];
              if (getItemCount(ITEM_CASH) >= price && consumeItem(ITEM_CASH, price)) {
                giveOrDropItem(gItem, 1, px, py, "+" + ITEM_NAMES[gItem], 0xffffd859);
                currentWeapon = WEP_PISTOL; equippedGunItem = gItem;
              } else {
                floatingTexts.add(new FloatingText(px, py - 16f, "Need $" + price + "!", 0xffff7a7a));
              }
              return true;
            }
          }
        } else if (shopTab == 1) {
          for (int i = 0; i < INV_SLOTS; i++) {
            if (invSlotRects[i].contains(tx, ty)) { selectedInvSlot = i; return true; }
          }
          InvSlot sel = (selectedInvSlot >= 0 && selectedInvSlot < INV_SLOTS) ? inventory[selectedInvSlot] : null;
          if (sel != null && !sel.isEmpty() && ITEM_SELL_PRICE[sel.type] > 0) {
            int each = ITEM_SELL_PRICE[sel.type];
            if (shopSellOneRect.contains(tx, ty)) {
              sel.count--; if (sel.count <= 0) sel.clear(); syncResources();
              addItem(ITEM_CASH, each); sfxFlags |= 8;
              floatingTexts.add(new FloatingText(px, py - 16f, "+$" + each, 0xff8ce06c));
              return true;
            }
            if (shopSellAllRect.contains(tx, ty)) {
              int earn = each * sel.count; sel.clear(); syncResources();
              addItem(ITEM_CASH, earn); sfxFlags |= 8;
              floatingTexts.add(new FloatingText(px, py - 16f, "+$" + earn, 0xff8ce06c));
              return true;
            }
          }
        } else if (shopTab == 2) {
          for (int i = 0; i < 6; i++) {
            if (shopJobRects[i].contains(tx, ty)) { handleJobClick(i); return true; }
          }
          int[] sItems = {ITEM_AMMO, ITEM_EMPTY_BOTTLE, ITEM_MEDKIT, ITEM_GAS_FULL, ITEM_REPAIRKIT};
          int[] sCounts = {8, 1, 1, 1, 1};
          int[] sCosts = {40, 15, 60, 55, 180};
          for (int i = 0; i < 5; i++) {
            if (shopSupplyRects[i].contains(tx, ty)) {
              if (consumeItem(ITEM_CASH, sCosts[i])) giveOrDropItem(sItems[i], sCounts[i], px, py, "+" + ITEM_NAMES[sItems[i]], 0xff8ce06c);
              else floatingTexts.add(new FloatingText(px, py - 16f, "Need $" + sCosts[i] + "!", 0xffff7a7a));
              return true;
            }
          }
        } else {
          GameSettlements.TradeOffer[] offers = (activeTalkNpc != null) ? activeTalkNpc.trades : null;
          if (offers != null) {
            float dp = getResources().getDisplayMetrics().density;
            float w = getWidth(), h = getHeight();
            float mW = Math.min(w - 28f * dp, 510f * dp), mH = Math.min(h - 14f * dp, 300f * dp);
            float mL = (w - mW) / 2f, mT = (h - mH) / 2f;
            float bodyT = mT + 33f * dp + 22f * dp + 7f * dp;
            float tGap = 5f * dp, tH = 36f * dp;
            for (int i = 0; i < offers.length && i < 6; i++) {
              float y = bodyT + 20f * dp + i * (tH + tGap);
              RectF offerRect = new RectF(mL + 14f * dp, y, mL + mW - 14f * dp, y + tH);
              if (offerRect.contains(tx, ty)) {
                GameSettlements.TradeOffer off = offers[i];
                boolean hasEnough = (off.giveItem == ITEM_CASH) ? (getItemCount(ITEM_CASH) >= off.giveCount) : (getItemCount(off.giveItem) >= off.giveCount);
                if (hasEnough) {
                  if (off.giveItem == ITEM_CASH) consumeItem(ITEM_CASH, off.giveCount);
                  else consumeItem(off.giveItem, off.giveCount);
                  giveOrDropItem(off.getItem, off.getCount, px, py, "+" + ITEM_NAMES[off.getItem], 0xff8ce06c);
                  sfxFlags |= 8;
                } else {
                  floatingTexts.add(new FloatingText(px, py - 16f, "Missing Requirements!", 0xffff7a7a));
                }
                return true;
              }
            }
          }
        }
      }
      return true;
    }

    if (mapOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (modalCloseRect.contains(tx, ty)) { mapOpen = false; mapDragging = false; }
        else if (mapCenterRect.contains(tx, ty)) { mapCamX = px; mapCamY = py; sfxFlags |= 8; }
        else if (mapZoomInRect.contains(tx, ty)) { mapRange = Math.max(350f, mapRange * 0.65f); sfxFlags |= 8; }
        else if (mapZoomOutRect.contains(tx, ty)) { mapRange = Math.min(24000f, mapRange * 1.5f); sfxFlags |= 8; }
        else if (mapAddWpHereRect.contains(tx, ty)) { promptAddWaypoint(px, py); }
        else if (mapAddWpPinRect.contains(tx, ty)) { promptAddWaypoint(mapCamX, mapCamY); }
        else if (mapDelWpRect.contains(tx, ty)) { deleteNearestWaypoint(mapCamX, mapCamY); }
        else if (!modalRect.contains(tx, ty)) { mapOpen = false; mapDragging = false; }
        else { mapDragging = true; mapDragLastX = tx; mapDragLastY = ty; }
      } else if (action == MotionEvent.ACTION_MOVE && mapDragging) {
        float sz = Math.min(modalRect.width(), modalRect.height());
        float sc = (sz / 2f) / mapRange;
        mapCamX -= (e.getX() - mapDragLastX) / sc;
        mapCamY -= (e.getY() - mapDragLastY) / sc;
        mapDragLastX = e.getX();
        mapDragLastY = e.getY();
      } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
        mapDragging = false;
      }
      return true;
    }

    if (chestOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        return handleChestTouch(tx, ty);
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
            if (lastSlotTapIdx == i && !lastSlotTapWasChest && (now - lastSlotTapTime) < 320L) useInventorySlot(selectedInvSlot);
            lastSlotTapIdx = i; lastSlotTapWasChest = false; lastSlotTapTime = now;
            return true;
          }
        }
        if (invUseRect.contains(tx, ty)) { useInventorySlot(selectedInvSlot); return true; }
        if (invHoldRect.contains(tx, ty)) { holdInventorySlot(selectedInvSlot); return true; }
        if (invDropOneRect.contains(tx, ty)) { dropInventorySlot(selectedInvSlot, false); return true; }
        if (invDropAllRect.contains(tx, ty)) { dropInventorySlot(selectedInvSlot, true); return true; }
        if (invSortRect.contains(tx, ty)) { sortAndMergeSlots(inventory); return true; }
      }
      return true;
    }

    if (craftOpen) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (modalCloseRect.contains(tx, ty) || !modalRect.contains(tx, ty)) { craftOpen = false; return true; }
        if (craftPrevRect.contains(tx, ty)) { craftPage = 0; return true; }
        if (craftNextRect.contains(tx, ty)) { craftPage = 1; return true; }
        for (int i = 0; i < 12; i++) if (craftItemRects[i].contains(tx, ty)) { tryCraftUpgrade(i); return true; }
      }
      return true;
    }

    if (gameState == STATE_MENU) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (settingsBtnRect.contains(tx, ty)) settingsOpen = true;
        else if (continueBtnRect.contains(tx, ty) && hasSavedRun) {
          if (loadGameState()) gameState = STATE_PLAYING;
          else promptNameAndStartNewGame();
        } else if (playBtnRect.contains(tx, ty)) {
          promptNameAndStartNewGame();
        }
      }
      return true;
    }

    if (health <= 0) {
      if (action == MotionEvent.ACTION_DOWN) {
        if (respawnBedBtnRect.contains(tx, ty)) respawnPlayerAtBed();
        else if (restartBtnRect.contains(tx, ty)) promptNameAndStartNewGame();
        else if (settingsBtnRect.contains(tx, ty)) settingsOpen = true;
      }
      return true;
    }

    if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
      if (settingsBtnRect.contains(tx, ty)) { settingsOpen = true; clearInputState(); return true; }
      if (minimapRect.contains(tx, ty)) { mapCamX = px; mapCamY = py; mapOpen = true; clearInputState(); return true; }
      if (lightBtnRect.contains(tx, ty)) { toggleFlashlight(); return true; }
      if (quickHealRect.contains(tx, ty)) { tryQuickHeal(); return true; }
      if (quickEatRect.contains(tx, ty)) { tryQuickEat(); return true; }
      if (quickDrinkRect.contains(tx, ty)) { tryQuickDrink(); return true; }

      GameSettlements.Npc activeComp = settlementManager.getActiveCompanion();
      if (activeComp != null) {
        if (compFollowRect.contains(tx, ty)) {
          activeComp.waiting = !activeComp.waiting;
          floatingTexts.add(new FloatingText(activeComp.x, activeComp.y - 18f, activeComp.waiting ? "Waiting Here" : "Following", 0xffd5dde8));
          return true;
        }
        if (compGearRect.contains(tx, ty)) {
          openCompanionPack = activeComp; openChestStructure = null; openTrunkCar = null;
          chestOpen = true; chestLastFocusedChest = true; clearInputState();
          return true;
        }
        if (compTalkRect.contains(tx, ty)) {
          activeTalkNpc = activeComp; dialogueBranch = 0; dialogueOpen = true; clearInputState();
          return true;
        }
      }

      if (trunkBtnRect.contains(tx, ty)) { tryOpenCarTrunk(); return true; }
      if (chargeCarBtnRect.contains(tx, ty)) { tryChargeCarWithBattery(); return true; }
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
        for (int i = 0; i < 9; i++) {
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
        mouseFiring = !buildMode && (currentWeapon == WEP_PISTOL);
        updateAimTowardWorld(wX, wY);
        if (buildMode) handleBuildTap(wX, wY);
        else triggerAttack();
        return true;
      }

      if (shootBtnRect.contains(tx, ty)) {
        isShootingButtonHeld = true;
        shootPointerId = pid;
        if (currentWeapon == WEP_PISTOL) autoAimAtNearestTarget();
        triggerAttack();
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
      }
      return true;
    }

    if (action == MotionEvent.ACTION_MOVE) {
      if (isMouse) {
        mouseScreenX = e.getX(); mouseScreenY = e.getY();
        mouseAiming = true;
        return true;
      }
      if (movePointerId != -1) {
        int mIdx = e.findPointerIndex(movePointerId);
        if (mIdx >= 0) updateJoystick(e.getX(mIdx), e.getY(mIdx));
      }
      return true;
    }

    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP || action == MotionEvent.ACTION_CANCEL) {
      if (isMouse || action == MotionEvent.ACTION_CANCEL) mouseFiring = false;
      if (pid == shootPointerId || action == MotionEvent.ACTION_CANCEL) {
        isShootingButtonHeld = false;
        shootPointerId = -1;
      }
      if (!isMouse && (pid == movePointerId || action == MotionEvent.ACTION_CANCEL)) {
        movePointerId = -1; touchMoving = false; joyX = joyY = 0f;
      }
      if (!isMouse && (pid == aimPointerId || action == MotionEvent.ACTION_CANCEL)) {
        aimPointerId = -1; touchAiming = false; aimStickX = aimStickY = 0f;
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

    final int[][] bass = {
        {45, 41, 38, 40}, // 1. Slow Campfire (Am-F-Dm-E)
        {40, 38, 36, 39}, // 2. Hollow Wind (Em-D-C-D#)
        {43, 38, 41, 36}, // 3. Quiet Rain (Gm-Dm-Fm-Cm)
        {36, 37, 35, 36}, // 4. Dead Signal (Drone C-C#-B-C)
        {48, 45, 41, 43}, // 5. Autumn Porch (C-Am-F-G)
        {42, 38, 45, 41}, // 6. Frozen Midnight (F#m-D-A-F)
        {38, 38, 41, 43}, // 7. Empty Highway (D Dorian)
        {43, 40, 48, 45}  // 8. Haven Lullaby (G-Em-C-Am)
    };
    final int[][][] arp = {
        {{57, 60, 64, 60}, {53, 57, 60, 57}, {50, 53, 57, 53}, {52, 55, 59, 55}},
        {{52, 55, 59, 55}, {50, 54, 57, 54}, {48, 52, 55, 52}, {51, 54, 58, 54}},
        {{55, 58, 62, 65}, {50, 53, 57, 60}, {53, 57, 60, 64}, {48, 51, 55, 58}},
        {{48, 54, 55, 54}, {49, 55, 54, 49}, {47, 53, 54, 47}, {48, 55, 54, 48}},
        {{60, 64, 67, 71}, {57, 60, 64, 67}, {53, 57, 60, 64}, {55, 59, 62, 67}},
        {{66, 69, 73, 69}, {62, 66, 69, 66}, {69, 73, 76, 73}, {65, 69, 72, 69}},
        {{50, 57, 62, 57}, {50, 55, 60, 55}, {53, 60, 65, 60}, {55, 62, 67, 62}},
        {{55, 59, 62, 59}, {52, 55, 59, 55}, {60, 64, 67, 64}, {57, 60, 64, 60}}
    };
    final int[][] mel = {
        {69, 0, 0, 72, 71, 0, 67, 0, 65, 0, 0, 69, 67, 0, 0, 0, 64, 0, 67, 0, 65, 0, 62, 0, 64, 0, 0, 0, 0, 0, 0, 0},
        {64, 0, 0, 0, 0, 67, 0, 0, 66, 0, 0, 0, 62, 0, 0, 0, 60, 0, 0, 0, 64, 0, 0, 0, 59, 0, 0, 0, 0, 0, 0, 0},
        {67, 0, 65, 0, 0, 62, 0, 0, 65, 0, 62, 0, 58, 0, 0, 0, 60, 0, 0, 63, 62, 0, 57, 0, 58, 0, 0, 0, 0, 0, 0, 0},
        {60, 0, 0, 0, 0, 66, 0, 0, 59, 0, 0, 0, 0, 0, 0, 0, 58, 0, 0, 0, 0, 64, 0, 0, 60, 0, 0, 0, 0, 0, 0, 0},
        {72, 0, 71, 0, 67, 0, 0, 0, 69, 0, 67, 0, 64, 0, 0, 0, 65, 0, 64, 0, 60, 0, 0, 0, 62, 0, 64, 0, 60, 0, 0, 0},
        {73, 0, 0, 76, 0, 74, 0, 0, 71, 0, 0, 73, 0, 69, 0, 0, 66, 0, 0, 69, 0, 73, 0, 0, 71, 0, 0, 0, 0, 0, 0, 0},
        {62, 0, 0, 0, 65, 0, 69, 0, 67, 0, 0, 0, 64, 0, 62, 0, 60, 0, 0, 0, 62, 0, 65, 0, 64, 0, 0, 0, 0, 0, 0, 0},
        {67, 0, 71, 0, 74, 0, 0, 0, 71, 0, 67, 0, 64, 0, 0, 0, 67, 0, 69, 0, 67, 0, 64, 0, 62, 0, 0, 0, 0, 0, 0, 0}
    };
    final int[] lens = {15500, 20000, 17500, 21000, 16500, 18500, 14500, 17000};
    final short[] buf = new short[1024];
    long sTot = 0, lastG = -1;
    int lastT = currentTrack % TRACK_NAMES.length, sw = 0, sfxR = 0, sfxT = 0, rSeed = 9187;
    double pB = 0, pA = 0, pL = 0, sfxP = 0, rLp = 0;

    int stepTick = 0, stepEnv = 0;
    double stepPh = 0, drivePh = 0, driveLevel = 0;
    int birdCooldown = 36000, birdChirpsLeft = 0, birdEnv = 0, birdDur = 2200;
    double birdPh = 0, birdF0 = 2200, birdF1 = 2700;

    while (audioRunning) {
      if (!viewVisible) { sfxFlags = 0; try { Thread.sleep(60); } catch (InterruptedException ignored) {} continue; }
      int trk = currentTrack % TRACK_NAMES.length;
      if (trk != lastT) { lastT = trk; sw = 0; }
      int trig = sfxFlags;
      if (trig != 0) {
        sfxFlags = 0;
        if ((trig & 4) != 0) { sfxT = 4; sfxR = 2400; } else if ((trig & 2) != 0) { sfxT = 2; sfxR = 1700; }
        else if ((trig & 8) != 0) { sfxT = 8; sfxR = 2100; } else if ((trig & 1) != 0) { sfxT = 1; sfxR = 1100; }
        sfxP = 0;
      }
      boolean menu = (gameState == STATE_MENU), alive = (health > 0) || menu;
      boolean paused = audioPaused, walk = audioMoving && !audioDriving && !paused && !menu;
      boolean drive = audioDriving && !paused && !menu, woods = audioInWoods && !paused && !menu;
      boolean birdsOk = woods && audioIsDay;
      float mV = musicMuted ? 0f : musicVolume, sV = sfxVolume, rInt = menu ? 0f : rainIntensity;
      int sLen = lens[trk];

      for (int i = 0; i < buf.length; i++) {
        long sIdx = sTot++, gSt = sIdx / sLen;
        if (gSt != lastG) {
          lastG = gSt;
          if (autoCycle && ++sw >= 64) {
            sw = 0;
            currentTrack = (currentTrack + 1) % TRACK_NAMES.length;
            trk = currentTrack; lastT = trk;
          }
        }
        int step = (int) (gSt % 32), inS = (int) (sIdx % sLen), bar = step / 8;
        double tSt = (double) inS / sLen, mMix = 0.0;
        rSeed = rSeed * 1664525 + 1013904223;
        rLp = rLp * 0.94 + (((rSeed >> 16) & 0xff) / 128.0 - 1.0) * 0.06;

        if (mV > 0.005f) {
          double atk = Math.min(1.0, inS / 1600.0);
          double dec = Math.exp(-tSt * (trk == 1 || trk == 3 ? 1.0 : 1.55));
          double env = atk * dec;
          double bassFreq = 440.0 * Math.pow(2.0, (bass[trk][bar] - 69) / 12.0);
          double arpFreq = 440.0 * Math.pow(2.0, (arp[trk][bar][step % 4] - 69) / 12.0);
          pB += bassFreq / sr; if (pB >= 1.0) pB -= 1.0;
          pA += arpFreq / sr; if (pA >= 1.0) pA -= 1.0;

          double bWave = Math.sin(pB * 6.28318);
          if (trk == 6) bWave = bWave * 0.75 + (1.0 - 4.0 * Math.abs(pB - 0.5)) * 0.25;
          double aWave = Math.sin(pA * 6.28318);
          if (trk == 2 || trk == 4) aWave = (1.0 - 4.0 * Math.abs(pA - 0.5)) * 0.6 + aWave * 0.4;
          else if (trk == 5) aWave = aWave * 0.8 + Math.sin(pA * 12.56637) * 0.2;

          double leadS = 0.0;
          if (mel[trk][step] > 0 && alive) {
            pL += 440.0 * Math.pow(2.0, (mel[trk][step] - 69) / 12.0) / sr;
            if (pL >= 1.0) pL -= 1.0;
            double mEnv = Math.min(1.0, inS / 1100.0) * Math.exp(-tSt * 1.45);
            double lTone = Math.sin(pL * 6.28318);
            if (trk == 5) lTone = lTone * 0.7 + Math.sin(pL * 18.8495) * 0.15;
            else if (trk == 4 || trk == 7) lTone = lTone * 0.85 + Math.sin(pL * 12.56637) * 0.12;
            leadS = lTone * mEnv * 0.14;
          }
          double drone = (trk == 1 || trk == 3 || trk == 6) ? (Math.sin(pB * 3.14159) * 0.07) : 0.0;
          double windBed = (trk == 1) ? rLp * 0.06 : ((trk == 2 || trk == 3) ? rLp * 0.025 : 0.0);
          mMix = (bWave * env * (menu ? 0.16 : 0.21) + aWave * env * 0.10 + leadS + drone + windBed) * mV;
        }

        double ambMix = 0.0;
        if (sV > 0.005f) {
          // Soft slow footsteps (slower & gentler in woods)
          if (walk) {
            int stepPeriod = woods ? 12800 : 10800;
            if (++stepTick >= stepPeriod) {
              stepTick = 0;
              stepEnv = 1900;
              stepPh = 0;
            }
          } else {
            stepTick = 9000;
          }
          if (stepEnv > 0) {
            stepEnv--;
            double u = 1.0 - (stepEnv / 1900.0);
            double fEnv = Math.sin(u * Math.PI) * (1.0 - u * 0.45);
            stepPh += (woods ? 68.0 : 88.0) / sr; if (stepPh >= 1.0) stepPh -= 1.0;
            double crunch = rLp * (woods ? 0.75 : 0.45) + Math.sin(stepPh * 6.28318) * 0.22;
            ambMix += crunch * fEnv * 0.11;
          }

          // Soft car engine purr when driving
          driveLevel += ((drive ? 1.0 : 0.0) - driveLevel) * 0.0012;
          if (driveLevel > 0.005) {
            drivePh += (woods ? 50.0 : 58.0) / sr; if (drivePh >= 1.0) drivePh -= 1.0;
            double purr = Math.sin(drivePh * 6.28318) * 0.65 + Math.sin(drivePh * 12.56637) * 0.25 + rLp * 0.25;
            ambMix += purr * driveLevel * 0.075;
          }

          // Peaceful birds singing in the woods during daytime
          if (birdsOk) {
            if (birdEnv <= 0) {
              if (birdChirpsLeft > 0) {
                if (--birdCooldown <= 0) {
                  birdChirpsLeft--;
                  birdDur = 1600 + ((rSeed >> 8) & 1023);
                  birdEnv = birdDur;
                  birdF0 = 1850.0 + ((rSeed >> 4) & 511) * 1.4;
                  birdF1 = birdF0 + (((rSeed & 1) == 0) ? 450.0 : -320.0);
                  birdCooldown = 1900 + ((rSeed >> 12) & 1023);
                }
              } else if (--birdCooldown <= 0) {
                birdChirpsLeft = 2 + (Math.abs(rSeed) % 3);
                birdCooldown = 48000 + (Math.abs(rSeed >> 5) % 62000);
              }
            }
          }
          if (birdEnv > 0) {
            double bu = 1.0 - (birdEnv / (double) birdDur);
            birdEnv--;
            double freq = birdF0 + (birdF1 - birdF0) * Math.sin(bu * Math.PI * 0.85);
            birdPh += freq / sr; if (birdPh >= 1.0) birdPh -= 1.0;
            double bShape = Math.sin(bu * Math.PI);
            ambMix += Math.sin(birdPh * 6.28318) * bShape * 0.055;
          }
          ambMix *= sV;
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
        buf[i] = (short) (Math.max(-0.95, Math.min(0.95, mMix + sMix + rainMix + ambMix)) * 32767.0);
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
        b.setPixel(x, y, h % 9 == 0 ? 0xff26292e : (h % 13 == 0 ? 0xff3d414a : (h % 31 == 0 ? 0xff3a522a : 0xff2f333a)));
      }
      if (v == 1) {
        for (int i = 0; i < 16; i++) {
          b.setPixel(i, 6, (i % 4 == 0) ? 0xff9e822e : 0xffcfa836);
          b.setPixel(i, 9, (i % 4 == 0) ? 0xff9e822e : 0xffcfa836);
        }
      }
      roadTiles[v] = b;
    }

    sidewalkBmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
    for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
      int h = Math.abs((x * 19349663) ^ (y * 83492791));
      boolean grout = (x % 4 == 0 || y % 4 == 0);
      sidewalkBmp.setPixel(x, y, grout ? 0xff42464d : (h % 17 == 0 ? 0xff4b6338 : (h % 7 == 0 ? 0xff646a73 : 0xff737982)));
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
    int[] blossomPal = p(0xff123315, 0xff1f5221, 0xff31782e, 0xff4ca33d, 0xff75c752);
    int[] autumnPal  = p(0xff4a210c, 0xff7a3b14, 0xffab571c, 0xffd47928, 0xffeba542);
    int[] pinePal    = p(0xff0c2411, 0xff16471f, 0xff226e2d, 0xff32993d, 0xff4ec756);
    int[] tealPine   = p(0xff0b211a, 0xff134034, 0xff1b634e, 0xff268a68, 0xff3ab882);
    int[] snowPal    = p(0xff1c3638, 0xff2c5657, 0xff457878, 0xffa8c7d9, 0xffeaf4fc);

    forestTrees[0] = buildPineSprite(38, 54, pinePal,    101L);
    forestTrees[1] = buildTreeSprite(42, 48, blossomPal, true,  202L);
    forestTrees[2] = buildPineSprite(46, 70, tealPine,   303L);
    forestTrees[3] = buildTreeSprite(36, 44, autumnPal,  false, 404L);
    forestTrees[4] = buildPineSprite(28, 38, pinePal,    505L);
    forestTrees[5] = buildPineSprite(42, 64, pinePal,    606L);
    snowPineBmp    = buildPineSprite(42, 64, snowPal,    707L);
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
    coneBmp = s("..kk../..kOk./.kWWk./.kOOk./kOOOOOk/kkkkkkk", "kOW", p(0xff1a1816, 0xffe85d1a, 0xfff5f5f5));
    barrelBmp = s(".kkkkkk./kYYYYYYk/kOOOOOOk/kYYYYYYk/kYYddYYk/kOOOOOOk/kddddddk/.kkkkkk.", "kYOd", p(0xff1a1814, 0xffd9a726, 0xffb8731d, 0xff704b18));
    barricadeBmp = s("kkkkkkkkkkkk/kLLYYLLYYLLk/kddYYddYYddk/kLLLLLLLLLLk/kddddddddddk/kkkkkkkkkkkk", "kLYd", p(0xff1c1e22, 0xff8c929c, 0xffd9a726, 0xff5c6066));
    milCrateBmp = s(".kkkkkkkkkk./kGGGGGGGGGGk/kGddddddddGk/kGdGGGGGGdGk/kGdGGGGGGdGk/kddddddddddk/.kkkkkkkkkk.", "kGdg", p(0xff141812, 0xff4b5c3a, 0xff323d26, 0xff6c8256));
    policeCarBmp = s("....kkkkkkkkkkkkkk..../..kkGGGGGGGGGGGGGGkk../.kGGWWWWWWWWWWWWWWGGk./kWWWWWWkRRLLkWWWWWWWWk/kBBBBBBWWWWWWWWBBBBBBk/kBBBBBBBBBBBBBBBBBBBBk/kBBkkBBBBBBBBBBBBkkBBk/kBkBBkBBBBBBBBBBkBBkBk/.kkkk..kkkkkkkk..kkkk.", "kWGBRL", p(0xff14171c, 0xffeef2f7, 0xff4c6775, 0xff22262e, 0xffe03131, 0xff2b8cff));
    abandonedTankBmp = s("......kkkkkkkkkk......../.....kLLLLLLLLLLk......./....kGGGGGGGGGGGGkkkkkkk/....kGGGGGGGGGGGGMMMMMMk/..kkDDDDDDDDDDDDDDkkkkkk/.kTTTTTTTTTTTTTTTTTTTTk./kTTkTTkTTkTTkTTkTTkTTkTTk/kGGGGGGGGGGGGGGGGGGGGGGk/kDDDDDDDDDDDDDDDDDDDDDDk/.kTTTTTTTTTTTTTTTTTTTTk./.kkkkkkkkkkkkkkkkkkkkkk.", "kGLDTM", p(0xff141812, 0xff4d5e3b, 0xff6b7d54, 0xff313d26, 0xff2b2926, 0xff3d4239));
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
    itemIcons[ITEM_GAS_FULL] = s("..kkkk..../.kYYk..../.kRRkkkk../kRRRRRRRk./kRRddRRRk./kRRddRRRk./kRRRRRRRk./.kkkkkkk..", "kRYd", p(0xff1c1414, 0xffd92b2b, 0xffffd452, 0xff941a1a));
    itemIcons[ITEM_STORAGE_BOX] = s(".kkkkkkkk./kBBBBBBBBk/kBMMMMMMBk/kBMbbbbMBk/kBMMMMMMBk/kBbbbbbbBk/kBMMMMMMBk/.kkkkkkkk.", "kBMb", p(0xff211409, 0xffa66b38, 0xff8c96a3, 0xff6e4320));

    itemIcons[ITEM_CASH] = s(".kkkkkkkkkk./kGGGGGGGGGGk/kGLLG$$GLLGk/kGGGGGGGGGGk/kGddddddddGk/.kkkkkkkkkk.", "kGL$d", p(0xff142116, 0xff499e44, 0xff8ce06c, 0xfff5e696, 0xff2b6327));
    itemIcons[ITEM_EMPTY_BOTTLE] = s("   kkkk   /..kBBBBk../.kBWWWWBk./kBW    WBk/kBW    WBk/kBWWWWWWBk/.kBBBBBBk./  kkkkkk  ", "kBW", p(0xff141e2b, 0xff6cb4e8, 0xffd9f0ff));
    itemIcons[ITEM_MEDKIT] = s(".kkkkkkkkkk./kWWWWWWWWWWk/kWWWRRRRWWWk/kWWRRRRRRWWk/kWWWRRRRWWWk/kWWWWWWWWWWk/.kkkkkkkkkk.", "kWR", p(0xff1e242b, 0xfff5f7fa, 0xffd93232));

    itemIcons[ITEM_GUN_REVOLVER] = s("..kkkkkk../.kBBBBBBk./kMMkMMMMk./..kBBk    /..kBBk    /..kkkk    ", "kMB", p(0xff1a1d21, 0xff8c96a3, 0xff7a4d29));
    itemIcons[ITEM_GUN_SAWEDOFF] = s("..kkkkkkkkkk../.kMMMMMMMMMMk/kBBkBBBBkkkk  /kBBk          /kkk           ", "kMB", p(0xff1a1d21, 0xff6b7280, 0xff8a5733));
    itemIcons[ITEM_GUN_BOLT] = s("...kkkkkkkkkkkkk/.kMMMMMMMMMMMMMk/kBBBBBBBBBBkkkk /kBBkBBk         /kkk             ", "kMB", p(0xff1a1d21, 0xff6b7280, 0xff7a4d29));
    itemIcons[ITEM_GUN_SMG] = s("..kkkkkkkkk../.kMMMMMMMMMk./kMMkMMMMkkkk /..kMMkMMk    /..kMMk.kk    /..kkk        ", "kM", p(0xff14171c, 0xff3b424d));
    itemIcons[ITEM_GUN_CARBINE] = s("..kkkkkkkkkkkk../.kMMMMMMMMMMMMk/kBBkMMMMkMMkkkk /kBBk.kMMk       /kkk   kkk       ", "kMB", p(0xff14171c, 0xff495057, 0xff6e4728));

    itemIcons[ITEM_GUN_POCKET380] = s("..kkkkkkk../.kMMMMMMMk/..kMMk    /..kBBk    /..kkkk    ", "kMB", p(0xff14171c, 0xff9aa4b0, 0xff3d3d3d));
    itemIcons[ITEM_GUN_PATROL9] = s("..kkkkkkkk../.kMMMMMMMMk/..kMMk    /..kBBk    /..kkkk    ", "kMB", p(0xff14171c, 0xff5a626e, 0xff2b2e33));
    itemIcons[ITEM_GUN_COMBAT] = s("..kkkkkkkkk./.kMMMMMMMMMk/kYYMMMMMMMk /..kBBk     /..kkkk     ", "kMYB", p(0xff14171c, 0xff3b424d, 0xffe8c266, 0xff26292e));
    itemIcons[ITEM_GUN_PUMP] = s("..kkkkkkkkkkkkk/.kMMMMMMMMMMMMMk/kBBkBBBBBBkkkk /kBBk           /kkk            ", "kMB", p(0xff14171c, 0xff545a63, 0xff59381d));
    itemIcons[ITEM_GUN_HUNTING] = s("...kkk...kkkkk../..kMMMkMMMMMMMMk/kBBBBBBBBBBkkkk  /kBBk             /kkk              ", "kMB", p(0xff14171c, 0xff4f565e, 0xff8a5733));
    itemIcons[ITEM_GUN_POLICE] = s("..kkkkkkkkkkkk../.kMMMMMMMMMMMMk/kMMkMMMMkMMkkkk /kMMk.kMMk       /kkk   kkk       ", "kM", p(0xff14171c, 0xff343a42));
    itemIcons[ITEM_GUN_ASSAULT] = s("..kkkkkkkkkkkkk./.kMMMMMMMMMMMMMk/kBBkMMMMkMMkkkk  /kBBk..kMMk      /kkk    kkk      ", "kMB", p(0xff14171c, 0xff3b4538, 0xff4f5e48));
    itemIcons[ITEM_GUN_BATTLE] = s("..kkkkkkkkkkkkkk/.kMMMMMMMMMMMMMMk/kBBkMMMMMkMMkkkk /kBBk..kMMk       /kkk    kkk       ", "kMB", p(0xff14171c, 0xff45423d, 0xff7a5d3b));
    itemIcons[ITEM_GUN_SNIPER] = s("....kkkk..kkkkkk../...kMMMMkMMMMMMMk/kGGGGGGGGGGkkkk   /kGGk  kMMk        /kkk   kkk         ", "kMG", p(0xff14171c, 0xff5a626e, 0xff3b5236));
    itemIcons[ITEM_GUN_RAILGUN] = s("..kkkkkkkkkkkkkk/.kCCCCCCCCCCCCk/kBBkCCCMMMkkkk  /kBBk..kMMk      /kkk    kkk      ", "kCMB", p(0xff101824, 0xff38bdf8, 0xff475569, 0xff1e293b));
    itemIcons[ITEM_GAS_EMPTY] = s("..kkkk..../.kYYk..../.kMMkkkk../kMMMMMMMk./kMMddMMMk./kMMddMMMk./kMMMMMMMk./.kkkkkkk..", "kMYd", p(0xff1c1414, 0xff707885, 0xffffd452, 0xff464c54));

    int[] pPal = p(0xff1c1816, 0xff7c4b2a, 0xff5b351c, 0xffe8b78f, 0xff1f1f24, 0xff326fc4, 0xff224e8f, 0xff2e3440, 0xff543622);
    playerRight[0] = s("    kkkkkk    /...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../..kSSSSSSSSk.../  kkSSSSkk   /.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../...kPPPPPPk.../...kPPkkPPk.../...kPP  PPk.../...kRR  RRk.../  kkk  kkk...", "kHhSKBbPR", pPal);
    playerRight[1] = s("              /    kkkkkk    /...kHHHHHHk.../..kHhhHHHHHk../..khhSSSShhk../..kSSSKSSSKk../..kSSSSSSSSk.../  kkSSSSkk   /.kBBBBBBBBBBk./kSSBBbBBBBSSk/kSSBBbBBBBSSk/..kkBBBBBBkk../...kPPPPPPk.../..kPPk  kPPk../..kRRk  kRRk../..kkk    kkk..", "kHhSKBbPR", pPal);
    playerLeft[0] = flip(playerRight[0]); playerLeft[1] = flip(playerRight[1]);

    int[][] npcColors = {
        // 0: Green field jacket, jeans
        p(0xff14161a, 0xff4f3b28, 0xff382718, 0xffe0b38c, 0xff1a1d22, 0xff3a6b44, 0xff24472b, 0xff2e3b4e, 0xff2b2018),
        // 1: Red/maroon hoodie, dark pants (Raiders / Street)
        p(0xff14161a, 0xff26262b, 0xff19191d, 0xffe8ba94, 0xff1a1d22, 0xff943b30, 0xff66241c, 0xff262933, 0xff1e1814),
        // 2: Olive vest, khaki pants
        p(0xff14161a, 0xff6e5436, 0xff523c24, 0xffe2b58d, 0xff1a1d22, 0xff567a3e, 0xff395427, 0xff5c5340, 0xff38291b),
        // 3: Riot / tactical guard
        p(0xff14161a, 0xff4a4f59, 0xff32363d, 0xffdab28c, 0xff1a1d22, 0xff434d5c, 0xff2a313b, 0xff282b30, 0xff1c1b1a),
        // 4: Orange/rust hoodie, dark jeans
        p(0xff14161a, 0xff211f24, 0xff17151a, 0xffdeb592, 0xff1a1d22, 0xffc76e28, 0xff8c4814, 0xff2b2d36, 0xff241a13),
        // 5: Blue denim jacket, ponytail
        p(0xff14161a, 0xff3b291e, 0xff261a12, 0xffdeb592, 0xff1a1d22, 0xff3d6b94, 0xff264766, 0xff293242, 0xff241b16),
        // 6: Sage work jacket, dark slacks
        p(0xff14161a, 0xff45382a, 0xff2f251a, 0xffe0b38a, 0xff1a1d22, 0xff526b54, 0xff354737, 0xff2b2f30, 0xff261b12),
        // 7: Cyan/teal top, dark hair
        p(0xff14161a, 0xff2e241f, 0xff1f1713, 0xffe2b894, 0xff1a1d22, 0xff388cb8, 0xff235c7a, 0xff28303b, 0xff211a14),
        // 8: Purple/plum tank/vest, street pants
        p(0xff14161a, 0xff29231f, 0xff1c1714, 0xffe4ba98, 0xff1a1d22, 0xff524663, 0xff362d42, 0xff26252e, 0xff241b17),
        // 9: White medic/trench coat, dark slacks
        p(0xff14161a, 0xff3d2e24, 0xff291d16, 0xffe2b792, 0xff1a1d22, 0xffdce3eb, 0xff9fb0c2, 0xff282c33, 0xff2b2018),
        // 10: Veteran / grey tactical
        p(0xff14161a, 0xff7a756c, 0xff59544c, 0xffd6b08e, 0xff1a1d22, 0xff545c4e, 0xff383e34, 0xff2b2d29, 0xff2e241b)
    };

    // 16x20 Street-Proportion Civilian Templates
    // Template A: Collared Jacket / Street Survivor (0, 2, 6)
    String npcA0 =
        "     kkkkk      /" +
        "    kHHHHHk     /" +
        "    kHhSSSk     /" +
        "    kSSKSSk     /" +
        "    kSSSSSk     /" +
        "     kkkkk      /" +
        "   kkBBBBbkk    /" +
        "  kSBBBBBBBSk   /" +
        "  kSBBbBBbBSk   /" +
        "  kSBBBBBBBSk   /" +
        "  kSkBBBBBkSk   /" +
        "   kkbbbbbkk    /" +
        "    kPPPPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kRRkRRk     /" +
        "    kkkkkkk     ";
    String npcA1 =
        "     kkkkk      /" +
        "    kHHHHHk     /" +
        "    kHhSSSk     /" +
        "    kSSKSSk     /" +
        "    kSSSSSk     /" +
        "     kkkkk      /" +
        "   kkBBBBbkk    /" +
        "  kSBBBBBBBSk   /" +
        "  kSBBbBBbBSk   /" +
        "   kSBBBBBSk    /" +
        "    kBBBBBk     /" +
        "    kbbbbbkk    /" +
        "    kPPPPPk     /" +
        "   kPPk kPPk    /" +
        "   kPPk kPPk    /" +
        "  kPPk   kPPk   /" +
        "  kRRk   kRRk   /" +
        "  kkkk   kkkk   /" +
        "                ";

    // Template B: Hoodie / Beanie Scavenger (1, 4)
    String npcB0 =
        "     kkkkk      /" +
        "    kHHHHHk     /" +
        "   kHHhHHSSk    /" +
        "   kHHSSKSSk    /" +
        "   kHHSSSSSk    /" +
        "    kkkkkkk     /" +
        "   kBBBBBBbk    /" +
        "  kBBbBBBBbBk   /" +
        "  kBBBBbBBBBk   /" +
        "  kBBkbbbbkBk   /" +
        "  kSkBBBBBkSk   /" +
        "   kkPPPPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kRRkRRk     /" +
        "    kkkkkkk     /" +
        "                ";
    String npcB1 =
        "     kkkkk      /" +
        "    kHHHHHk     /" +
        "   kHHhHHSSk    /" +
        "   kHHSSKSSk    /" +
        "   kHHSSSSSk    /" +
        "    kkkkkkk     /" +
        "   kBBBBBBbk    /" +
        "  kBBbBBBBbBk   /" +
        "   kBBbBBbBk    /" +
        "   kSkbbbbkSk   /" +
        "    kBBBBBk     /" +
        "    kPPPPPk     /" +
        "   kPPk kPPk    /" +
        "   kPPk kPPk    /" +
        "  kPPk   kPPk   /" +
        "  kRRk   kRRk   /" +
        "  kkkk   kkkk   /" +
        "                /" +
        "                ";

    // Template C: Long Hair / Ponytail Survivor (5, 7)
    String npcC0 =
        "    kkkkkk      /" +
        "   kHHHHHHk     /" +
        "  kHHhHSSSSk    /" +
        "  kHHkSSKSSk    /" +
        "  kHHkSSSSSk    /" +
        "   kk kkkkk     /" +
        "   kkBBBBbkk    /" +
        "  kSBBBBBBBSk   /" +
        "  kSBBbBBbBSk   /" +
        "  kSkBBBBBkSk   /" +
        "   kkbbbbbkk    /" +
        "    kPPPPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kRRkRRk     /" +
        "    kkkkkkk     /" +
        "                ";
    String npcC1 =
        "    kkkkkk      /" +
        "   kHHHHHHk     /" +
        "  kHHhHSSSSk    /" +
        "  kHHkSSKSSk    /" +
        "  kHHkSSSSSk    /" +
        "   kk kkkkk     /" +
        "   kkBBBBbkk    /" +
        "  kSBBBBBBBSk   /" +
        "   kSBBBBBSk    /" +
        "    kBBBBBk     /" +
        "    kbbbbbkk    /" +
        "    kPPPPPk     /" +
        "   kPPk kPPk    /" +
        "   kPPk kPPk    /" +
        "  kPPk   kPPk   /" +
        "  kRRk   kRRk   /" +
        "  kkkk   kkkk   /" +
        "                /" +
        "                ";

    // Template D: Tactical / Guard / Coat (3, 9, 10)
    String npcD0 =
        "    kkkkkkk     /" +
        "   kHHHHHHHk    /" +
        "    kHhSSSk     /" +
        "    kSSKSSk     /" +
        "    kSSSSSk     /" +
        "     kkkkk      /" +
        "  kkBBBBBBBkk   /" +
        " kBBbBBBBBbBBk  /" +
        " kBBbBBBBBbBBk  /" +
        " kSkBBBBBBBkSk  /" +
        "  kkbbbbbbbkk   /" +
        "   kBPPPPPBk    /" +
        "   kBkPPPkBk    /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kRRkRRk     /" +
        "    kkkkkkk     /" +
        "                ";
    String npcD1 =
        "    kkkkkkk     /" +
        "   kHHHHHHHk    /" +
        "    kHhSSSk     /" +
        "    kSSKSSk     /" +
        "    kSSSSSk     /" +
        "     kkkkk      /" +
        "  kkBBBBBBBkk   /" +
        " kBBbBBBBBbBBk  /" +
        "  kSBBBBBBBSk   /" +
        "   kBBBBBBBk    /" +
        "   kbbbbbbbkk   /" +
        "   kBPPPPPBk    /" +
        "   kPPk kPPk    /" +
        "   kPPk kPPk    /" +
        "  kPPk   kPPk   /" +
        "  kRRk   kRRk   /" +
        "  kkkk   kkkk   /" +
        "                /" +
        "                ";

    // Template E: Sleeveless / Street Brawler (8)
    String npcE0 =
        "     kkkkk      /" +
        "    kHHHHHk     /" +
        "    kHhSSSk     /" +
        "    kSSKSSk     /" +
        "    kSSSSSk     /" +
        "     kkkkk      /" +
        "   kkBBBBbkk    /" +
        "  kSSBBBBbSSk   /" +
        "  kSSBBBBbSSk   /" +
        "  kSkBBBBBkSk   /" +
        "   kkbbbbbkk    /" +
        "    kPPPPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kPPkPPk     /" +
        "    kRRkRRk     /" +
        "    kkkkkkk     /" +
        "                ";
    String npcE1 =
        "     kkkkk      /" +
        "    kHHHHHk     /" +
        "    kHhSSSk     /" +
        "    kSSKSSk     /" +
        "    kSSSSSk     /" +
        "     kkkkk      /" +
        "   kkBBBBbkk    /" +
        "  kSSBBBBbSSk   /" +
        "   kSBBBBBSk    /" +
        "    kBBBBBk     /" +
        "    kbbbbbkk    /" +
        "    kPPPPPk     /" +
        "   kPPk kPPk    /" +
        "   kPPk kPPk    /" +
        "  kPPk   kPPk   /" +
        "  kRRk   kRRk   /" +
        "  kkkk   kkkk   /" +
        "                /" +
        "                ";

    for (int k = 0; k < 11; k++) {
      String f0, f1;
      if (k == 1 || k == 4) { f0 = npcB0; f1 = npcB1; }
      else if (k == 5 || k == 7) { f0 = npcC0; f1 = npcC1; }
      else if (k == 3 || k == 9 || k == 10) { f0 = npcD0; f1 = npcD1; }
      else if (k == 8) { f0 = npcE0; f1 = npcE1; }
      else { f0 = npcA0; f1 = npcA1; }
      npcRight[k][0] = s(f0, "kHhSKBbPR", npcColors[k]);
      npcRight[k][1] = s(f1, "kHhSKBbPR", npcColors[k]);
      npcLeft[k][0] = flip(npcRight[k][0]);
      npcLeft[k][1] = flip(npcRight[k][1]);
    }

    // 8 Street-Horde Zombie Variants (keys: k=outline, G=skin, g=skin shade, E=eyes, C=cloth, c=cloth shade, R=blood, r=dark blood, P=pants, d=boots/shade)
    int[][] zPals = {
        // 0: Pale walker, torn white tee, bloodied chest, blue jeans
        p(0xff141618, 0xff92a889, 0xff6e8266, 0xff1e241b, 0xffcfd6de, 0xff959ea8, 0xffcc2929, 0xff851616, 0xff354963, 0xff22262e),
        // 1: Corpse gray walker, dark blue hoodie, bloodied sleeve
        p(0xff141618, 0xff84948c, 0xff5e6e66, 0xff1c211e, 0xff2e4566, 0xff1d2d45, 0xffc92626, 0xff7d1313, 0xff2c2f36, 0xff1c1d21),
        // 2: Bruised green walker, tattered maroon shirt, exposed bloody ribs
        p(0xff141618, 0xff7b946a, 0xff596e4b, 0xff1c2118, 0xff7a3438, 0xff522023, 0xffd62d2d, 0xff8a1616, 0xff3d3835, 0xff24201e),
        // 3: Runner - Jaundiced skin, red eyes, torn dark tracksuit
        p(0xff141618, 0xffa8b878, 0xff7d8c54, 0xffff2e2e, 0xff2b303a, 0xff1a1d24, 0xffd92b2b, 0xff8a1414, 0xff272b33, 0xff181a1f),
        // 4: Runner - Pale blue-gray skin, red eyes, bloody lab/trench coat
        p(0xff141618, 0xff8c9ea6, 0xff63737a, 0xffff2e2e, 0xffd6dde3, 0xff9aa5b0, 0xffd92626, 0xff8f1515, 0xff2e343d, 0xff1d2026),
        // 5: Runner - Shirtless bloody corpse, red eyes, ripped jeans
        p(0xff141618, 0xff889e7a, 0xff617556, 0xffff2e2e, 0xff889e7a, 0xff617556, 0xffde2b2b, 0xff8f1414, 0xff36475c, 0xff21252b),
        // 6: Brute - Heavy dark green skin, red eyes, torn work jacket
        p(0xff141618, 0xff617a59, 0xff44593d, 0xffff3838, 0xff5c4b3b, 0xff3d3024, 0xffd42828, 0xff871414, 0xff2b2e33, 0xff1b1c1f),
        // 7: Brute - Heavy pale corpse, red eyes, bloody riot vest
        p(0xff141618, 0xff839186, 0xff5b665d, 0xffff3838, 0xff3b424d, 0xff252930, 0xffdb2a2a, 0xff8c1515, 0xff29282b, 0xff1a191c)
    };

    // Hunched Walker (reaching arms, bloodied chest)
    String zWalk0 =
        "      kkkkk     /" +
        "     kGGGGgk    /" +
        "     kGEGEgk    /" +
        "     kGRRrgk    /" +
        "      kkkkk     /" +
        "    kkCCCCck    /" +
        "   kCCcRRcGGk   /" +
        "   kCCRrCcGGGk  /" +
        "   kCCcCCckRRk  /" +
        "    kCcCCc      /" +
        "    kPPPPPk     /" +
        "    kPPkPPk     /" +
        "   kPPk kPPk    /" +
        "   kPPk kPPk    /" +
        "   kddk kddk    /" +
        "   kkkk kkkk    /" +
        "                ";
    String zWalk1 =
        "      kkkkk     /" +
        "     kGGGGgk    /" +
        "     kGEGEgk    /" +
        "     kGRRrgk    /" +
        "      kkkkk     /" +
        "    kkCCCCck    /" +
        "   kCCcRRcGGk   /" +
        "   kCCRrCcGRGk  /" +
        "   kCCcCCckkk   /" +
        "    kCcCCc      /" +
        "    kPPPPPk     /" +
        "   kPPk kPPk    /" +
        "  kPPk   kPPk   /" +
        "  kddk   kddk   /" +
        "  kkkk   kkkk   /" +
        "                /" +
        "                ";

    // Hunched Hoodie Walker
    String zHood0 =
        "     kkkkkk     /" +
        "    kCCCCCCk    /" +
        "    kCCGEGEk    /" +
        "    kCCGGRRk    /" +
        "     kkkkkkk    /" +
        "    kCCCCcCk    /" +
        "   kCCrRcGGGGk  /" +
        "   kCCRcCCkRRk  /" +
        "    kCcCCc      /" +
        "    kPPPPPk     /" +
        "    kPPkPPk     /" +
        "   kPPk kPPk    /" +
        "   kPPk kPPk    /" +
        "   kddk kddk    /" +
        "   kkkk kkkk    /" +
        "                /" +
        "                ";
    String zHood1 =
        "     kkkkkk     /" +
        "    kCCCCCCk    /" +
        "    kCCGEGEk    /" +
        "    kCCGGRRk    /" +
        "     kkkkkkk    /" +
        "    kCCCCcCk    /" +
        "   kCCrRcGGGGk  /" +
        "   kCCRcCCkRk   /" +
        "    kCcCCc      /" +
        "    kPPPPPk     /" +
        "   kPPk kPPk    /" +
        "  kPPk   kPPk   /" +
        "  kddk   kddk   /" +
        "  kkkk   kkkk   /" +
        "                /" +
        "                /" +
        "                ";

    // Lunging Runner (leaning forward, bloodied)
    String zRun0 =
        "       kkkkk    /" +
        "      kGGGGgk   /" +
        "      kGEGEgk   /" +
        "      kGRRrgk   /" +
        "     kkkkkkk    /" +
        "    kCCCCcGGGk  /" +
        "   kCCRrCcGRRk  /" +
        "   kCCcCCckkk   /" +
        "    kPPPPPk     /" +
        "   kPPk kPPk    /" +
        "  kPPk   kPPk   /" +
        "  kddk   kddk   /" +
        "  kkkk   kkkk   /" +
        "                /" +
        "                ";
    String zRun1 =
        "                /" +
        "       kkkkk    /" +
        "      kGGGGgk   /" +
        "      kGEGEgk   /" +
        "      kGRRrgk   /" +
        "     kkkkkkk    /" +
        "    kCCCCcGGGk  /" +
        "   kCCRrCcGRRk  /" +
        "   kCCcCCckkk   /" +
        "    kPPPPPk     /" +
        "    kPPkPPk     /" +
        "   kPPk kPPk    /" +
        "   kddk kddk    /" +
        "   kkkk kkkk    /" +
        "                ";

    // Heavy Brute (wide shoulders, bloody fists)
    String zBrute0 =
        "     kkkkkkk    /" +
        "    kGGGGGGGk   /" +
        "    kGGEGEGGk   /" +
        "    kGGRRrGGk   /" +
        "   kkkkkkkkkk   /" +
        "  kCCCCCCCCCCk  /" +
        " kCCcRRCCRRcCCk /" +
        " kCCrCCCCCCrCCk /" +
        " kGGkCCCCCCkRRk /" +
        " kRRkcccccckRRk /" +
        "  kk kPPPPPk    /" +
        "    kPPPkkPPPk  /" +
        "    kPPk  kPPk  /" +
        "    kPPk  kPPk  /" +
        "   kdddk  kdddk /" +
        "   kkkkk  kkkkk /" +
        "                ";
    String zBrute1 =
        "                /" +
        "     kkkkkkk    /" +
        "    kGGGGGGGk   /" +
        "    kGGEGEGGk   /" +
        "    kGGRRrGGk   /" +
        "   kkkkkkkkkk   /" +
        "  kCCCCCCCCCCk  /" +
        " kCCcRRCCRRcCCk /" +
        " kCCrCCCCCCrCCk /" +
        " kGGkCCCCCCkRRk /" +
        " kRRkcccccckRRk /" +
        "  kk kPPPPPk    /" +
        "   kPPPk  kPPPk /" +
        "  kPPk     kPPk /" +
        "  kddk     kddk /" +
        "  kkkk     kkkk /" +
        "                ";

    for (int v = 0; v < 8; v++) {
      String f0, f1;
      if (v == 1) { f0 = zHood0; f1 = zHood1; }
      else if (v >= 3 && v <= 5) { f0 = zRun0; f1 = zRun1; }
      else if (v >= 6) { f0 = zBrute0; f1 = zBrute1; }
      else { f0 = zWalk0; f1 = zWalk1; }
      zombieRight[v][0] = s(f0, "kGgECcRrPd", zPals[v]);
      zombieRight[v][1] = s(f1, "kGgECcRrPd", zPals[v]);
      zombieLeft[v][0] = flip(zombieRight[v][0]);
      zombieLeft[v][1] = flip(zombieRight[v][1]);
    }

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
    drawTrunkAndRoots(b, cx, baseY, (int) (h * 0.68f), Math.max(2.4f, w * 0.085f));

    float[] tierY  = {h * 0.71f, h * 0.58f, h * 0.45f, h * 0.33f, h * 0.22f, h * 0.12f};
    float[] tierRx = {w * 0.26f, w * 0.23f, w * 0.20f, w * 0.16f, w * 0.12f, w * 0.09f};
    float[] tierRy = {h * 0.105f, h * 0.10f, h * 0.095f, h * 0.09f, h * 0.085f, h * 0.08f};
    float[] spread = {w * 0.16f, w * 0.14f, w * 0.11f, w * 0.08f, w * 0.04f, 0f};

    for (int t = 0; t < 6; t++) {
      if (spread[t] > 1f) {
        drawLeafBlob(b, cx - spread[t], tierY[t] + 1.5f, tierRx[t] * 0.9f, tierRy[t], pal, false, seed + t * 17L);
        drawLeafBlob(b, cx + spread[t], tierY[t] + 1.5f, tierRx[t] * 0.9f, tierRy[t], pal, false, seed + t * 31L);
      }
      drawLeafBlob(b, cx, tierY[t] - 1.0f, tierRx[t], tierRy[t], pal, false, seed + t * 47L);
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
