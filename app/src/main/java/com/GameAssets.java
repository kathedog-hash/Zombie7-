package com.survivalcraft.game;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

public class GameAssets {
  public static final String[] TRACK_NAMES = {"1. Ruined Dusk", "2. Soft Rain", "3. Hollow Pines", "4. Warm Ember"};
  public final Bitmap[] grassTiles = new Bitmap[6], roadTiles = new Bitmap[2], campfireBmps = new Bitmap[2];
  public final Bitmap[] playerRight = new Bitmap[2], playerLeft = new Bitmap[2];
  public final Bitmap[][] zombieRight = new Bitmap[3][2], zombieLeft = new Bitmap[3][2];
  public Bitmap sidewalkBmp, ruinWallBmp, rubbleBmp, wreckedCarBmp, streetlampBmp;
  public Bitmap pineTreeBmp, oakTreeBmp, stumpBmp, logBmp, rockBmp;
  public Bitmap pondFullBmp, pondDryBmp, berryBushRipeBmp, berryBushBareBmp, foodDropBmp;
  public Bitmap woodWallBmp, stoneWallBmp, gateClosedBmp, gateOpenBmp, spikeTrapBmp, towerBmp;
  public Bitmap iconHeart, iconHunger, iconThirst, iconGear;

  public volatile boolean musicMuted = false, autoCycle = true, viewVisible = true, inMenu = true, playerAlive = true, audioRunning = false;
  public volatile float musicVolume = 0.70f, sfxVolume = 0.80f;
  public volatile int currentTrack = 0, sfxFlags = 0;
  private Thread audioThread;

  public GameAssets() { buildTiles(); buildSprites(); }

  public void startAudio() {
    if (audioRunning) return;
    audioRunning = true;
    audioThread = new Thread(new Runnable() { @Override public void run() { runMusicLoop(); } }, "SurvivalMusic");
    audioThread.start();
  }

  public void stopAudio() {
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
      boolean menu = inMenu, alive = playerAlive || menu;
      float mV = musicMuted ? 0f : musicVolume, sV = sfxVolume;
      int sLen = lens[trk];
      for (int i = 0; i < buf.length; i++) {
        long sIdx = sTot++, gSt = sIdx / sLen;
        if (gSt != lastG) {
          lastG = gSt;
          if (autoCycle && ++sw >= 192) { sw = 0; currentTrack = (currentTrack + 1) % 4; trk = currentTrack; lastT = trk; }
        }
        int step = (int) (gSt % 32), inS = (int) (sIdx % sLen), bar = step / 8;
        double tSt = (double) inS / sLen, mMix = 0.0;
        if (mV > 0.005f) {
          double env = Math.min(1.0, inS / 160.0) * Math.exp(-tSt * 2.6);
          pB += 440.0 * Math.pow(2.0, (bass[trk][bar] - 69) / 12.0) / sr; if (pB >= 1.0) pB -= 1.0;
          pA += 440.0 * Math.pow(2.0, (arp[trk][bar][step % 4] - 69) / 12.0) / sr; if (pA >= 1.0) pA -= 1.0;
          double leadS = 0.0;
          if (mel[trk][step] > 0 && alive) {
            pL += 440.0 * Math.pow(2.0, (mel[trk][step] - 69) / 12.0) / sr; if (pL >= 1.0) pL -= 1.0;
            leadS = (Math.sin(pL * 6.28318) * 0.8 + Math.sin(pL * 12.56637) * 0.2) * Math.min(1.0, inS / 180.0) * Math.exp(-tSt * 2.0) * 0.14;
          }
          rSeed = rSeed * 1664525 + 1013904223;
          rLp = rLp * 0.92 + (((rSeed >> 16) & 0xff) / 128.0 - 1.0) * 0.08;
          mMix = (Math.sin(pB * 6.28318) * env * (menu ? 0.18 : 0.22) + Math.sin(pA * 6.28318) * env * 0.13 + leadS + rLp * (trk == 1 ? 0.045 : 0.015)) * mV;
        }
        double sMix = 0.0;
        if (sfxR > 0 && sV > 0.005f) {
          sfxR--;
          double f = (sfxT == 1) ? 320.0 - (1100 - sfxR) * 0.15 : (sfxT == 2 ? 160.0 + (sfxR / 1700.0) * 140.0 : (sfxT == 4 ? 130.0 : (sfxR > 1050 ? 587.0 : 880.0)));
          double amp = (sfxT == 1) ? 0.12 * (sfxR / 1100.0) : (sfxT == 2 ? 0.26 * (sfxR / 1700.0) : (sfxT == 4 ? 0.28 * (sfxR / 2400.0) : 0.18 * (sfxR / 2100.0)));
          sfxP += f / sr; if (sfxP >= 1.0) sfxP -= 1.0;
          sMix = Math.sin(sfxP * 6.28318) * amp * sV;
        }
        buf[i] = (short) (Math.max(-0.95, Math.min(0.95, mMix + sMix)) * 32767.0);
      }
      try { track.write(buf, 0, buf.length); } catch (Throwable t) { break; }
    }
    try { track.stop(); track.release(); } catch (Throwable ignored) {}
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
    for (int y = 0; y < h; y++) { String row = rows[y]; for (int x = 0; x < row.length(); x++) { char ch = row.charAt(x)
