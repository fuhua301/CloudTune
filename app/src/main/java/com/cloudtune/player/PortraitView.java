package com.cloudtune.player;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Large, top-biased portrait, fading into the frosted glass player surface behind the lyrics. */
public final class PortraitView extends View {
    private Bitmap image;
    private String hint="选择歌曲后显示歌手写真";
    private final Paint paint=new Paint(3);
    public PortraitView(Context c){super(c);setContentDescription("歌手写真");}
    public void setPortrait(Bitmap b,String message){image=b;hint=message==null?"":message;invalidate();}
    @Override protected void onDraw(Canvas c){
        float w=getWidth(),h=getHeight(),d=getResources().getDisplayMetrics().density;
        if(w<=0||h<=0)return;
        boolean apple=GlassStyle.isApple(getContext());
        paint.setShader(new LinearGradient(0,0,w,h,
                apple?new int[]{0x38a8d4ff,0x2effb6c6,0x00ffffff}:new int[]{0x4484d4b9,0x2696c8f5,0x00ffffff},
                new float[]{0,.5f,1},Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,paint);paint.setShader(null);
        if(image!=null&&!image.isRecycled()){
            float scale=Math.max(w/image.getWidth(),h/image.getHeight());
            float iw=image.getWidth()*scale,ih=image.getHeight()*scale;
            c.drawBitmap(image,null,new RectF((w-iw)/2,(h-ih)*.25f,(w+iw)/2,(h-ih)*.25f+ih),paint);
        }
        paint.setShader(new LinearGradient(0,0,0,Math.min(h*.32f,135*d),
                apple?new int[]{0xfff1f4fa,0x99f2f4fa,0x00f2f4fa}:new int[]{0xffe6f1f0,0x99e8f2f3,0x00e8f2f3},
                new float[]{0,.35f,1},Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,paint);paint.setShader(null);
        paint.setShader(new LinearGradient(0,Math.max(0,h-190*d),0,h,
                apple?new int[]{0x00f4f5fa,0xdcf4f5fa,0xf2f5f6fa}:new int[]{0x00ebf3f5,0xd8ebf3f5,0xeeedf4f5},
                new float[]{0,.62f,1},Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,paint);paint.setShader(null);
        if(!hint.isEmpty()){
            paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(14*d);paint.setColor(apple?0xff5b6376:0xff4a6c60);
            c.drawText(hint,w/2,Math.max(30*d,(h-100*d)/2),paint);
        }
    }
}
