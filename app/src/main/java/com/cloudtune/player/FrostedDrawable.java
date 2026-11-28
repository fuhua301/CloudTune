package com.cloudtune.player;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Rounded translucent Apple-style frosted glass material over a CPU-blurred in-memory view snapshot. */
final class FrostedDrawable extends Drawable {
    private final Bitmap image;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);private final float radius;
    FrostedDrawable(View view,float round){
        radius=round;int w=Math.max(1,view.getWidth()/7),h=Math.max(1,view.getHeight()/7);Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.scale(w/(float)Math.max(1,view.getWidth()),h/(float)Math.max(1,view.getHeight()));view.draw(c);
        int[] pixels=new int[w*h],next=new int[w*h];b.getPixels(pixels,0,w,0,0,w,h);
        for(int pass=0;pass<5;pass++){
            for(int y=0;y<h;y++)for(int x=0;x<w;x++){
                int r=0,g=0,bl=0,n=0;for(int yy=Math.max(0,y-2);yy<=Math.min(h-1,y+2);yy++)for(int xx=Math.max(0,x-2);xx<=Math.min(w-1,x+2);xx++){int v=pixels[yy*w+xx];r+=(v>>16)&255;g+=(v>>8)&255;bl+=v&255;n++;}
                next[y*w+x]=Color.rgb(r/n,g/n,bl/n);
            }int[] swap=pixels;pixels=next;next=swap;
        }b.setPixels(pixels,0,w,0,0,w,h);image=b;
    }
    @Override public void draw(Canvas canvas){
        Rect bounds=getBounds();if(bounds.width()<=0||bounds.height()<=0)return;
        RectF rect=new RectF(bounds.left+1f,bounds.top+1f,bounds.right-1f,bounds.bottom-1f);
        BitmapShader shader=new BitmapShader(image,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
        Matrix m=new Matrix();m.setScale(bounds.width()/(float)image.getWidth(),bounds.height()/(float)image.getHeight());m.postTranslate(bounds.left,bounds.top);shader.setLocalMatrix(m);
        paint.setStyle(Paint.Style.FILL);paint.setShader(shader);canvas.drawRoundRect(rect,radius,radius,paint);
        paint.setShader(new LinearGradient(rect.left,rect.top,rect.left,rect.bottom,0xd6ffffff,0xb8eef5f7,Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect,radius,radius,paint);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2f);
        paint.setShader(new LinearGradient(rect.left,rect.top,rect.left,rect.bottom,0xf0ffffff,0x66ffffff,Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect,radius,radius,paint);
        paint.setShader(null);paint.setStyle(Paint.Style.FILL);
    }
    @Override public void setAlpha(int alpha){}
    @Override public void setColorFilter(ColorFilter filter){}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
