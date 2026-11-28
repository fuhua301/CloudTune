package com.cloudtune.player;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.RemoteViews;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Apple frosted-glass desktop widget with real-time singer portrait artwork. */
public class PlayerWidget extends AppWidgetProvider {
    static final String ACTION="com.cloudtune.player.WIDGET";
    private static final ExecutorService portraitJobs=Executors.newSingleThreadExecutor();
    private static volatile String portraitKey="";
    private static volatile String loadingKey="";
    private static volatile Bitmap portraitCover;
    private static Bitmap fallbackCover;

    static int res(Context c,String type,String name){return c.getResources().getIdentifier(name,type,c.getPackageName());}
    public static void updateAll(Context c){
        AppWidgetManager manager=AppWidgetManager.getInstance(c);
        new PlayerWidget().onUpdate(c,manager,manager.getAppWidgetIds(new ComponentName(c,PlayerWidget.class)));
    }
    static Bitmap icon(Context c,String name,int color){
        int size=Math.max(48,(int)(24*c.getResources().getDisplayMetrics().density));
        Bitmap b=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
        Drawable d=c.getResources().getDrawable(res(c,"drawable",name),c.getTheme()).mutate();
        d.setTint(color);d.setBounds(0,0,size,size);d.draw(new Canvas(b));return b;
    }
    /** Circular Apple frosted-glass pill badge for the center Play/Pause control. */
    static Bitmap playBadge(Context c,boolean active,boolean light,int mode){
        int size=Math.max(72,(int)(34*c.getResources().getDisplayMetrics().density));
        Bitmap b=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(b);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float cx=size/2f,cy=size/2f,r=size/2f-2f;
        p.setShader(new LinearGradient(0,0,0,size,
                light?(mode==2?0xf5ff375f:mode==1?0xf010b981:0xe624735e):0x52ffffff,
                light?(mode==2?0xe8e01635:mode==1?0xe6047857:0xd8185444):0x28ffffff,
                Shader.TileMode.CLAMP));
        canvas.drawCircle(cx,cy,r,p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.5f,size*0.03f));
        p.setColor(light?0x88ffffff:0x68ffffff);
        canvas.drawCircle(cx,cy,r,p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.WHITE);
        if(active){
            float halfH=size*0.18f,bar=size*0.085f,gap=size*0.09f;
            canvas.drawRoundRect(new RectF(cx-gap/2f-bar,cy-halfH,cx-gap/2f,cy+halfH),bar*0.4f,bar*0.4f,p);
            canvas.drawRoundRect(new RectF(cx+gap/2f,cy-halfH,cx+gap/2f+bar,cy+halfH),bar*0.4f,bar*0.4f,p);
        }else{
            float w=size*0.28f,halfH=size*0.19f;
            float left=cx-w/3f,right=cx+w*2f/3f;
            Path tri=new Path();
            tri.moveTo(left,cy-halfH);tri.lineTo(right,cy);tri.lineTo(left,cy+halfH);tri.close();
            canvas.drawPath(tri,p);
        }
        return b;
    }
    /** Top-biased center-cropped rounded artwork card with subtle glass rim. */
    private static Bitmap roundCover(Bitmap src,int size,float radius){
        Bitmap out=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(out);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        RectF rect=new RectF(1.5f,1.5f,size-1.5f,size-1.5f);
        Path clip=new Path();
        clip.addRoundRect(rect,radius,radius,Path.Direction.CW);
        c.save();
        c.clipPath(clip);
        float scale=Math.max(size/(float)src.getWidth(),size/(float)src.getHeight());
        float dw=src.getWidth()*scale,dh=src.getHeight()*scale;
        float left=(size-dw)/2f;
        float top=(size-dh)*0.22f;
        c.drawBitmap(src,null,new RectF(left,top,left+dw,top+dh),p);
        // Subtle glossy top highlight
        p.setShader(new LinearGradient(0,0,0,size*0.45f,0x24ffffff,0x00ffffff,Shader.TileMode.CLAMP));
        c.drawRect(rect,p);
        p.setShader(null);
        c.restore();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2f);
        p.setColor(0x70ffffff);
        c.drawRoundRect(rect,radius,radius,p);
        return out;
    }
    private static final Bitmap[] fallbackCovers=new Bitmap[3];
    private static Bitmap getFallbackCover(int mode){
        int idx=(mode>=0&&mode<=2)?mode:0;
        if(fallbackCovers[idx]==null||fallbackCovers[idx].isRecycled()){
            fallbackCovers[idx]=roundCover(DiscView.bitmap(180,idx),180,38f);
        }
        return fallbackCovers[idx];
    }
    private static Track resolveTrack(Context c){
        PlaybackService s=PlaybackService.live;
        if(s!=null&&s.current()!=null)return s.current();
        SharedPreferences sp=c.getSharedPreferences("player",0);
        String hash=sp.getString("hash","");
        String title=sp.getString("title","");
        String artist=sp.getString("artist","");
        if(hash.isEmpty()&&artist.isEmpty())return null;
        try{
            JSONObject j=new JSONObject();
            j.put("hash",hash);
            j.put("name",title);
            j.put("author_name",artist);
            if(hash.startsWith("local:"))j.put("local_path","cached");
            return new Track(j);
        }catch(Exception ignored){return null;}
    }
    private static void fetchPortraitAsync(Context c,final Track track,final String key){
        if(track==null||key.isEmpty())return;
        if(key.equals(loadingKey))return;
        loadingKey=key;
        final Context app=c.getApplicationContext();
        portraitJobs.execute(new Runnable(){
            public void run(){
                Bitmap found=null;
                try{
                    ArrayList<String> urls=SingerPortraits.urls(track);
                    for(int i=0;i<urls.size();i++){
                        try{
                            found=SingerPortraits.load(app,urls.get(i));
                            if(found!=null)break;
                        }catch(Exception ignored){}
                    }
                }catch(Exception ignored){}
                if(!key.equals(loadingKey))return;
                if(found!=null&&!found.isRecycled()){
                    portraitCover=roundCover(found,180,38f);
                    portraitKey=key;
                    updateAll(app);
                }else{
                    portraitKey=key;
                    portraitCover=null;
                }
            }
        });
    }
    static PendingIntent open(Context c,String page,int request){
        Intent i=new Intent(c,MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("widget_page",page);
        return PendingIntent.getActivity(c,request,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    static PendingIntent command(Context c,String cmd,int request){
        Intent i=new Intent(c,PlayerWidget.class).setAction(ACTION).putExtra("cmd",cmd);
        return PendingIntent.getBroadcast(c,request,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    @Override public void onUpdate(Context c,AppWidgetManager manager,int[] ids){
        if(ids==null||ids.length==0)return;
        boolean light=c.getSharedPreferences("settings",0).getBoolean("widget_light",false);
        int modeIdx=GlassStyle.themeMode(c);
        int foreground=light?GlassStyle.ink(c):Color.WHITE;
        int secondaryIcon=light?GlassStyle.subText(c):0xddffffff;
        PlaybackService s=PlaybackService.live;
        Track t=resolveTrack(c);
        boolean logged=new AccountStore(c).loggedIn()||!LocalMusic.read(c).isEmpty();
        String title=t!=null?t.name:logged?c.getSharedPreferences("player",0).getString("title","我的酷狗云盘"):"登录酷狗，听你的云盘";
        String artist=t!=null?t.artist:logged?c.getSharedPreferences("player",0).getString("artist",""):"";
        if(artist!=null&&!artist.isEmpty()&&!"我的酷狗云盘".equals(artist)&&!"我的酷狗云盘音乐".equals(artist)&&!"本地音乐".equals(artist)&&!title.contains(artist))title+=" · "+artist;
        boolean active=s!=null&&(s.isPlaying()||s.isPreparing());
        if(s!=null&&s.isPreparing())title="加载中… "+title;
        String mode=c.getSharedPreferences("settings",0).getString("mode","order");
        String modeIcon="shuffle".equals(mode)?"ic_shuffle":"one".equals(mode)?"ic_repeat_one":"ic_repeat";
        String modeName="shuffle".equals(mode)?"随机播放":"one".equals(mode)?"单曲循环":"顺序循环";

        String key=t==null?"":(t.hash+"|"+t.artist);
        Bitmap artwork=getFallbackCover(modeIdx);
        if(!key.isEmpty()&&key.equals(portraitKey)&&portraitCover!=null&&!portraitCover.isRecycled()){
            artwork=portraitCover;
        }else if(t!=null&&!key.equals(portraitKey)){
            fetchPortraitAsync(c,t,key);
        }

        Bitmap playBtnBitmap=playBadge(c,active,light,modeIdx);
        for(int id:ids){
            int height=manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,72);
            String layout=height<52?"player_widget_tiny":height<72?"player_widget_compact":"player_widget";
            RemoteViews v=new RemoteViews(c.getPackageName(),res(c,"layout",layout));
            v.setInt(res(c,"id","widget_root"),"setBackgroundResource",res(c,"drawable",light?"widget_bg_light":"widget_bg"));
            v.setTextViewText(res(c,"id","widget_title"),title);v.setTextColor(res(c,"id","widget_title"),foreground);
            v.setImageViewBitmap(res(c,"id","widget_record"),artwork);
            v.setImageViewBitmap(res(c,"id","widget_mode"),icon(c,modeIcon,secondaryIcon));
            v.setImageViewBitmap(res(c,"id","widget_prev"),icon(c,"ic_prev",foreground));
            v.setImageViewBitmap(res(c,"id","widget_play"),playBtnBitmap);
            v.setImageViewBitmap(res(c,"id","widget_next"),icon(c,"ic_next",foreground));
            v.setImageViewBitmap(res(c,"id","widget_queue"),icon(c,"ic_queue",secondaryIcon));
            v.setImageViewBitmap(res(c,"id","widget_skin"),icon(c,"ic_skin",secondaryIcon));
            v.setContentDescription(res(c,"id","widget_mode"),modeName+"，点击切换");
            v.setContentDescription(res(c,"id","widget_play"),active?"暂停":"播放");
            v.setContentDescription(res(c,"id","widget_skin"),light?"切换为深色磨砂卡片":"切换为浅色磨砂卡片");
            PendingIntent player=open(c,"player",101),library=open(c,"library",102);
            for(String name:new String[]{"widget_root","widget_record","widget_title"})v.setOnClickPendingIntent(res(c,"id",name),player);
            v.setOnClickPendingIntent(res(c,"id","widget_queue"),library);
            String[] controls={"widget_mode","widget_prev","widget_play","widget_next","widget_skin"};
            String[] actions={"MODE","PREV","TOGGLE","NEXT","THEME"};
            for(int n=0;n<controls.length;n++)v.setOnClickPendingIntent(res(c,"id",controls[n]),command(c,actions[n],120+n));
            manager.updateAppWidget(id,v);
        }
    }
    @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,Bundle options){onUpdate(c,m,new int[]{id});}
    @Override public void onReceive(Context c,Intent i){
        super.onReceive(c,i);
        if(Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())){updateAll(c);return;}
        if(!ACTION.equals(i.getAction()))return;
        String cmd=i.getStringExtra("cmd");
        if("THEME".equals(cmd)){
            android.content.SharedPreferences pref=c.getSharedPreferences("settings",0);pref.edit().putBoolean("widget_light",!pref.getBoolean("widget_light",false)).apply();updateAll(c);return;
        }
        if("MODE".equals(cmd)){cycleMode(c);updateAll(c);c.sendBroadcast(new Intent(PlaybackService.UPDATE).setPackage(c.getPackageName()));return;}
        if(!"PREV".equals(cmd)&&!"TOGGLE".equals(cmd)&&!"NEXT".equals(cmd))return;
        if((!new AccountStore(c).loggedIn()||MusicLibrary.read(c).isEmpty())&&LocalMusic.read(c).isEmpty()){
            c.startActivity(new Intent(c,MainActivity.class).putExtra("widget_page","library").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP));return;
        }
        PlaybackService.command(c,cmd);
    }
    static void cycleMode(Context c){String m=c.getSharedPreferences("settings",0).getString("mode","order");String next="order".equals(m)?"shuffle":"shuffle".equals(m)?"one":"order";c.getSharedPreferences("settings",0).edit().putString("mode",next).apply();}
}
