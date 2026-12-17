package com.arvon.neonracer;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.content.*;
import android.os.Handler;
import java.util.*;

public class MainActivity extends Activity {
  @Override public void onCreate(Bundle b){ super.onCreate(b); getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY); setContentView(new GameView(this)); }

  class GameView extends View {
    Paint p=new Paint(3); Handler h=new Handler(); Random rnd=new Random(); int lane=1, score=0, best; boolean over=false, started=false;
    float carY, roadTop, roadBottom; ArrayList<Obstacle> obs=new ArrayList<>(); long last=0; int tick=0; float downX;
    int cyan=Color.rgb(0,229,255), pink=Color.rgb(255,50,130), white=Color.WHITE;
    class Obstacle { int l; float y; Obstacle(int a,float b){l=a;y=b;} }
    Runnable loop=new Runnable(){public void run(){ if(!over && started){ update(); invalidate(); } h.postDelayed(this,25); }};
    GameView(Context c){super(c); setLayerType(View.LAYER_TYPE_SOFTWARE,null); best=getPreferences(); h.post(loop); }
    int getPreferences(){return getContext().getSharedPreferences("game",0).getInt("best",0);} 
    void saveBest(){getContext().getSharedPreferences("game",0).edit().putInt("best",best).apply();}
    void update(){ tick++; float speed=8+Math.min(score/100,10); if(tick%48==0) obs.add(new Obstacle(rnd.nextInt(3),-80)); for(Iterator<Obstacle> it=obs.iterator();it.hasNext();){Obstacle o=it.next();o.y+=speed; if(o.y>getHeight()+60){it.remove();score+=10;} else if(o.l==lane && o.y>carY-48 && o.y<carY+70){over=true;if(score>best){best=score;saveBest();}} }}
    void text(Canvas c,String s,float x,float y,float size,int color,Paint.Align a){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setTextAlign(a);p.setShadowLayer(12,0,0,color);c.drawText(s,x,y,p);p.clearShadowLayer();}
    protected void onDraw(Canvas c){super.onDraw(c);int w=getWidth(),hh=getHeight(); c.drawColor(Color.rgb(7,12,26));
      // neon horizon and road
      p.setShader(new LinearGradient(0,0,0,hh,Color.rgb(9,20,42),Color.rgb(2,5,13),Shader.TileMode.CLAMP));c.drawRect(0,0,w,hh,p);p.setShader(null);
      roadTop=hh*.12f;roadBottom=hh*.91f; float left=w*.12f,right=w*.88f;
      Path road=new Path();road.moveTo(w*.37f,roadTop);road.lineTo(w*.63f,roadTop);road.lineTo(right,roadBottom);road.lineTo(left,roadBottom);road.close();p.setColor(Color.rgb(20,29,48));c.drawPath(road,p);
      p.setColor(cyan);p.setStrokeWidth(4);c.drawLine(w*.37f,roadTop,w*.12f,roadBottom,p);c.drawLine(w*.63f,roadTop,w*.88f,roadBottom,p);
      for(int j=1;j<=2;j++){float x=w*(.37f+j*.26f/3);p.setColor(Color.argb(150,0,229,255));p.setStrokeWidth(3);c.drawLine(x,roadTop,x+(j-1)*w*.26f,roadBottom,p);}
      // lane markers
      for(int k=0;k<7;k++){float y=roadTop+((k*150+tick*5)%(int)(hh*.9f));float scale=(y-roadTop)/(roadBottom-roadTop);for(int j=1;j<=2;j++){float x=w*(.37f+j*.26f/3)+ (j-1)*scale*w*.13f;p.setColor(Color.argb(130,cyan));p.setStrokeWidth(3+scale*2);c.drawLine(x,y,x+scale*5,y+22+scale*10,p);}}
      carY=hh*.78f; for(Obstacle o:obs) drawCar(c,w*(.37f+(o.l+.5f)*.26f),o.y,Math.max(.55f,(o.y-roadTop)/(roadBottom-roadTop)),pink);
      drawCar(c,w*(.37f+(lane+.5f)*.26f),carY,1f,cyan);
      text(c,"NEON RACER",w/2f,hh*.075f,34,white,Paint.Align.CENTER);text(c,"SCORE  "+score,w*.08f,hh*.12f,21,cyan,Paint.Align.LEFT);text(c,"BEST  "+best,w*.92f,hh*.12f,19,pink,Paint.Align.RIGHT);
      if(!started){overlay(c,"NEON RACER","Tap to start");} else if(over){overlay(c,"CRASH!","Score: "+score+"   •   Tap to retry");}
      // touch controls
      text(c,"◀",w*.23f,hh*.97f,35,cyan,Paint.Align.CENTER);text(c,"▶",w*.77f,hh*.97f,35,cyan,Paint.Align.CENTER);
    }
    void drawCar(Canvas c,float x,float y,float s,int color){float ww=38*s,hh=68*s;p.setColor(Color.argb(65,color));p.setShadowLayer(20,0,0,color);c.drawRoundRect(x-ww*.8f,y-hh*.25f,x+ww*.8f,y+hh*.8f,18*s,18*s,p);p.clearShadowLayer();p.setColor(color);c.drawRoundRect(x-ww/2,y-hh/2,x+ww/2,y+hh/2,12*s,12*s,p);p.setColor(Color.rgb(8,16,30));c.drawRoundRect(x-ww*.32f,y-hh*.25f,x+ww*.32f,y+hh*.12f,8*s,8*s,p);p.setColor(Color.WHITE);c.drawRect(x-ww*.38f,y+hh*.28f,x-ww*.15f,y+hh*.36f,p);c.drawRect(x+ww*.15f,y+hh*.28f,x+ww*.38f,y+hh*.36f,p);}
    void overlay(Canvas c,String title,String sub){p.setColor(0xCC050A16);c.drawRoundRect(getWidth()*.1f,getHeight()*.39f,getWidth()*.9f,getHeight()*.61f,28,28,p);text(c,title,getWidth()/2f,getHeight()*.47f,38,over?pink:cyan,Paint.Align.CENTER);text(c,sub,getWidth()/2f,getHeight()*.535f,19,white,Paint.Align.CENTER);}
    public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();return true;}if(e.getAction()==MotionEvent.ACTION_UP){float dx=e.getX()-downX;if(!started||over){started=true;over=false;score=0;tick=0;obs.clear();lane=1;invalidate();return true;}if(Math.abs(dx)>25){lane=Math.max(0,Math.min(2,lane+(dx>0?1:-1)));}else if(e.getX()<getWidth()/2)lane=Math.max(0,lane-1);else lane=Math.min(2,lane+1);invalidate();return true;}return true;}
  }
}
