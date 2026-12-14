package com.survivalcraft.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Random;

public class GameView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random(7);
    private float px = 0, py = 0, cameraX = 0, cameraY = 0;
    private float joyX, joyY;
    private boolean moving, attacking;
    private int health = 100, hunger = 100, thirst = 100, wood = 0, stone = 0, kills = 0;
    private long lastTick = System.currentTimeMillis();
    private final ArrayList<Zombie> zombies = new ArrayList<>();
    private final ArrayList<Resource> resources = new ArrayList<>();

    private static class Zombie {
        float x, y; boolean alive = true;
        Zombie(float x, float y) { this.x=x; this.y=y; }
    }
    private static class Resource {
        float x, y; int type;
        Resource(float x, float y, int type) { this.x=x; this.y=y; this.type=type; }
    }

    public GameView(Context c) {
        super(c);
        setFocusable(true);
        for (int i=0;i<18;i++) {
            resources.add(new Resource(random.nextInt(1400)-700, random.nextInt(1000)-500, i%2));
        }
        for (int i=0;i<5;i++) zombies.add(new Zombie(random.nextInt(900)-450, random.nextInt(700)-350));
    }

    private void color(Canvas c, int col, float l, float t, float r, float b) {
        p.setColor(col); c.drawRect(l,t,r,b,p);
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w=getWidth(), h=getHeight();
        c.drawColor(0xff668b45);
        cameraX=px-w/2f; cameraY=py-h/2f;

        // Simple repeating ground tiles and scattered natural details.
        int tile=96;
        int startX=(int)Math.floor(cameraX/tile)-1, endX=startX+w/tile+3;
        int startY=(int)Math.floor(cameraY/tile)-1, endY=startY+h/tile+3;
        for(int tx=startX;tx<endX;tx++) for(int ty=startY;ty<endY;ty++) {
            int hash=Math.abs((tx*73856093)^(ty*19349663));
            int shade=(hash%5)*3;
            p.setColor(0xff668b45+shade); c.drawRect(tx*tile-cameraX,ty*tile-cameraY,(tx+1)*tile-cameraX,(ty+1)*tile-cameraY,p);
            if(hash%7==0) {
                p.setColor(0xff416b36);
                c.drawCircle(tx*tile-cameraX+35,ty*tile-cameraY+40,13,p);
                p.setColor(0xff28552d);
                c.drawCircle(tx*tile-cameraX+35,ty*tile-cameraY+31,19,p);
            }
        }

        for(Resource r:resources) {
            float x=r.x-cameraX, y=r.y-cameraY;
            p.setColor(r.type==0?0xff8b5a2b:0xff999999);
            if(r.type==0) c.drawRect(x-8,y-18,x+8,y+18,p); else c.drawCircle(x,y,12,p);
        }

        long now=System.currentTimeMillis();
        if(now-lastTick>1000) {
            hunger=Math.max(0,hunger-1); thirst=Math.max(0,thirst-2);
            if(hunger==0||thirst==0) health=Math.max(0,health-1);
            lastTick=now;
        }

        for(Zombie z:zombies) if(z.alive) {
            float dx=px-z.x, dy=py-z.y, d=(float)Math.hypot(dx,dy);
            if(d>28) { z.x+=dx/Math.max(1,d)*0.65f; z.y+=dy/Math.max(1,d)*0.65f; }
            else if(now%900<35) health=Math.max(0,health-1);
            p.setColor(0xff8e3434); c.drawCircle(z.x-cameraX,z.y-cameraY,15,p);
            p.setColor(0xffeeeecc); c.drawCircle(z.x-cameraX-5,z.y-cameraY-3,2,p); c.drawCircle(z.x-cameraX+5,z.y-cameraY-3,2,p);
        }

        p.setColor(0xff315fbd); c.drawCircle(w/2f,h/2f,16,p);
        p.setColor(0xffffffff); c.drawCircle(w/2f-5,h/2f-4,3,p); c.drawCircle(w/2f+5,h/2f-4,3,p);

        // HUD
        color(c,0xcc111111,14,14,240,112);
        drawBar(c,"HEALTH",health,0xffd84a4a,24,26);
        drawBar(c,"HUNGER",hunger,0xffe5b94b,24,52);
        drawBar(c,"THIRST",thirst,0xff4b9fe5,24,78);
        p.setColor(0xffffffff); p.setTextSize(17);
        c.drawText("Wood: "+wood+"  Stone: "+stone+"  Kills: "+kills,260,35,p);
        c.drawText("Move: hold left side   Attack: tap right side   Collect: walk near resources",260,62,p);
        if(health<=0) {
            p.setTextSize(42); p.setColor(0xffffdddd); c.drawText("YOU DIED - restart the app",w/2f-250,h/2f-50,p);
        }
        postInvalidateDelayed(33);
    }

    private void drawBar(Canvas c,String label,int value,int col,float x,float y) {
        p.setColor(0xffffffff); p.setTextSize(12); c.drawText(label,x,y,p);
        p.setColor(0xff444444); c.drawRoundRect(new RectF(x+65,y-11,x+190,y+2),5,5,p);
        p.setColor(col); c.drawRoundRect(new RectF(x+65,y-11,x+65+1.25f*value,y+2),5,5,p);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        float x=e.getX(), y=e.getY();
        if(e.getAction()==MotionEvent.ACTION_DOWN || e.getAction()==MotionEvent.ACTION_MOVE) {
            if(x<getWidth()*0.45f) {
                joyX=(x-getWidth()*0.22f)/(getWidth()*0.22f);
                joyY=(y-getHeight()*0.55f)/(getHeight()*0.45f);
                float len=(float)Math.hypot(joyX,joyY);
                if(len>1){joyX/=len;joyY/=len;}
                moving=true;
            } else if(e.getAction()==MotionEvent.ACTION_DOWN) {
                attacking=true;
                for(Zombie z:zombies) if(z.alive && Math.hypot(z.x-px,z.y-py)<100) {
                    z.alive=false; kills++; break;
                }
            }
            return true;
        }
        if(e.getAction()==MotionEvent.ACTION_UP || e.getAction()==MotionEvent.ACTION_CANCEL) {
            moving=false; attacking=false; joyX=joyY=0; return true;
        }
        return true;
    }

    @Override public void computeScroll() {
        if(moving && health>0) { px+=joyX*4.0f; py+=joyY*4.0f; }
        for(int i=resources.size()-1;i>=0;i--) {
            Resource r=resources.get(i);
            if(Math.hypot(r.x-px,r.y-py)<28) {
                if(r.type==0) wood++; else stone++;
                resources.remove(i);
            }
        }
        if(zombies.size()<9 && random.nextInt(120)==0)
            zombies.add(new Zombie(px+random.nextInt(700)-350,py+random.nextInt(500)-250));
        super.computeScroll();
    }
}
