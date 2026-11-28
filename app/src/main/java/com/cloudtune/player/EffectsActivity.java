package com.cloudtune.player;

import android.app.Activity;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.os.*;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;

/** Built-in original DSP and impulse presets supporting both Emerald Mint and Apple Pearl themes. */
public class EffectsActivity extends Activity {
    private final Handler ui=new Handler();private SharedPreferences prefs;
    private TextView status,title,state,heroBadge;private Switch power,gain;private boolean binding,dead;
    private final LinearLayout[] cards=new LinearLayout[EffectPresets.NAMES.length];
    private final TextView[] actions=new TextView[EffectPresets.NAMES.length];
    private final TextView[] badges=new TextView[EffectPresets.NAMES.length];
    private final TextView[] titles=new TextView[EffectPresets.NAMES.length];

    private int ink(){return GlassStyle.ink(this);}
    private int accent(){return GlassStyle.accent(this);}
    private int muted(){return GlassStyle.muted(this);}
    private int sub(){return GlassStyle.subText(this);}

    private int dp(float x){return (int)(getResources().getDisplayMetrics().density*x+.5f);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private TextView text(String s,int size,int color){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
    private TextView bold(String s,int size,int color){TextView v=text(s,size,color);v.setTypeface(Typeface.create("sans-serif-medium",0));return v;}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private void space(LinearLayout l,int h){l.addView(new View(this),lp(1,h));}
    private void tint(Switch v){
        v.setTextColor(ink());
        v.setThumbTintList(ColorStateList.valueOf(accent()));
        v.setTrackTintList(ColorStateList.valueOf(GlassStyle.switchTrack(this)));
    }

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        AppDefaults.initialize(this);
        prefs=getSharedPreferences("sound_effects",0);
        getWindow().setStatusBarColor(GlassStyle.statusColor(this));
        getWindow().setNavigationBarColor(GlassStyle.navColor(this));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        LinearLayout root=column();
        root.setBackground(GlassStyle.meshBackground(this));
        root.setPadding(dp(18),dp(8),dp(18),0);
        setContentView(root);

        LinearLayout top=row();
        TextView back=bold("‹",26,ink());
        back.setGravity(Gravity.CENTER);
        back.setBackground(GlassStyle.pillSecondary(this,14));
        back.setElevation(dp(2));
        back.setContentDescription("返回播放器");
        top.addView(back,lp(40,40));
        back.setOnClickListener(new View.OnClickListener(){public void onClick(View v){finish();}});

        LinearLayout titleCol=column();
        titleCol.setPadding(dp(12),0,dp(8),0);
        TextView brand=bold("蝰蛇音效",21,ink());
        TextView subBrand=text("SPATIAL AUDIO · HIFI DSP",9,muted());
        subBrand.setLetterSpacing(.14f);
        titleCol.addView(brand);
        titleCol.addView(subBrand);
        top.addView(titleCol,new LinearLayout.LayoutParams(0,-2,1));

        LinearLayout powerPill=row();
        powerPill.setBackground(GlassStyle.pillSecondary(this,18));
        powerPill.setElevation(dp(2));
        powerPill.setPadding(dp(12),dp(4),dp(8),dp(4));
        power=new Switch(this);
        tint(power);
        power.setTextSize(12);
        power.setTypeface(Typeface.create("sans-serif-medium",0));
        power.setContentDescription("音效总开关，关闭后原声播放");
        powerPill.addView(power);
        top.addView(powerPill,lp(-2,38));
        root.addView(top,lp(-1,52));
        space(root,8);

        ScrollView scroll=new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout body=column();
        body.setPadding(0,dp(2),0,dp(26));
        scroll.addView(body);

        FrameLayout hero=new FrameLayout(this);
        hero.setBackground(GlassStyle.hero(this,28));
        hero.setElevation(dp(4));
        hero.setMinimumHeight(dp(184));
        hero.addView(new AcousticWaves(this),new FrameLayout.LayoutParams(-1,-1));

        LinearLayout labels=column();
        labels.setGravity(Gravity.CENTER);
        labels.setPadding(dp(20),dp(18),dp(20),dp(18));
        heroBadge=bold("空间音频 · 引擎已就绪",11,accent());
        heroBadge.setGravity(Gravity.CENTER);
        heroBadge.setBackground(GlassStyle.pillSecondary(this,12));
        heroBadge.setPadding(dp(12),dp(4),dp(12),dp(4));
        labels.addView(heroBadge,lp(-2,-2));
        space(labels,12);

        title=bold("3D丽音",28,ink());
        title.setGravity(Gravity.CENTER);
        labels.addView(title,lp(-1,-2));
        space(labels,6);

        state=text("内置音效 · 即点即用",13,sub());
        state.setGravity(Gravity.CENTER);
        state.setLineSpacing(dp(3),1);
        labels.addView(state,lp(-1,-2));
        hero.addView(labels,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER));
        body.addView(hero,lp(-1,-2));
        space(body,18);

        LinearLayout secRow=row();
        TextView heading=bold("精选声场",18,ink());
        secRow.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        TextView secHint=text("点选即可实时切换",11,muted());
        secRow.addView(secHint);
        body.addView(secRow);
        space(body,12);

        String[] icons={"◉","◇","LIVE","≋","♫","◎","◌","◉","HIFI","⟳"};
        int[] displayOrder={0,8,1,2,3,4,5,6,7,9};
        for(int first=0;first<displayOrder.length;first+=2){
            LinearLayout gridRow=new EqualHeightRow();
            gridRow.setOrientation(LinearLayout.HORIZONTAL);
            gridRow.setGravity(Gravity.TOP);
            for(int j=0;j<2;j++){
                final int position=first+j;
                if(position>=displayOrder.length)break;
                final int id=displayOrder[position];
                if(j==1)gridRow.addView(new View(this),lp(10,1));
                if(id>=cards.length){
                    gridRow.addView(new View(this),new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1));
                    continue;
                }
                LinearLayout card=column();
                cards[id]=card;
                card.setPadding(dp(14),dp(14),dp(14),dp(14));
                card.setElevation(dp(2));

                LinearLayout cardTop=row();
                boolean textIcon=(id==2||id==8);
                TextView icon=bold(icons[id],textIcon?10:16,accent());
                icon.setGravity(Gravity.CENTER);
                badges[id]=icon;
                cardTop.addView(icon,lp(textIcon?42:34,34));
                cardTop.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
                TextView act=bold("使用",11,accent());
                act.setGravity(Gravity.CENTER);
                act.setPadding(dp(10),dp(4),dp(10),dp(4));
                actions[id]=act;
                cardTop.addView(act,lp(-2,26));
                card.addView(cardTop,lp(-1,34));
                space(card,10);

                TextView name=bold(EffectPresets.NAMES[id],16,ink());
                name.setSingleLine(true);
                name.setEllipsize(TextUtils.TruncateAt.END);
                titles[id]=name;
                card.addView(name,lp(-1,-2));
                space(card,5);

                TextView note=text(EffectPresets.NOTES[id],12,muted());
                note.setGravity(Gravity.TOP);
                note.setLineSpacing(dp(3),1);
                note.setMinHeight(dp(42));
                card.addView(note,new LinearLayout.LayoutParams(-1,-2,1));

                card.setContentDescription("使用"+EffectPresets.NAMES[id]);
                card.setOnClickListener(new View.OnClickListener(){public void onClick(View v){select(EffectPresets.IDS[id]);}});
                gridRow.addView(card,new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1));
            }
            body.addView(gridRow,new LinearLayout.LayoutParams(-1,LinearLayout.LayoutParams.WRAP_CONTENT));
            space(body,10);
        }

        space(body,4);
        status=text("",13,sub());
        status.setLineSpacing(dp(4),1);
        status.setPadding(dp(16),dp(14),dp(16),dp(14));
        status.setBackground(GlassStyle.card(this,18));
        status.setElevation(dp(2));
        body.addView(status,lp(-1,-2));
        space(body,12);

        LinearLayout gainBox=column();
        gainBox.setPadding(dp(16),dp(10),dp(16),dp(14));
        gainBox.setBackground(GlassStyle.card(this,20));
        gainBox.setElevation(dp(2));
        gain=new Switch(this);
        gain.setText("动态响度增强");
        gain.setTextSize(15);
        gain.setTypeface(Typeface.create("sans-serif-medium",0));
        gain.setMinHeight(dp(44));
        tint(gain);
        gainBox.addView(gain);
        gainBox.addView(text("智能补偿细节响度，开启后整体音量可能略微提升。",12,muted()));
        body.addView(gainBox,lp(-1,-2));
        space(body,14);

        TextView tip=text("佩戴耳机可获得更立体的 HIFI 现场与 3D 环绕声场体验。",12,muted());
        tip.setGravity(Gravity.CENTER);
        tip.setLineSpacing(dp(3),1);
        body.addView(tip,lp(-1,-2));
        space(body,8);

        power.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){public void onCheckedChanged(CompoundButton v,boolean on){
            if(binding)return;
            if(on&&!Native3d.installed(EffectsActivity.this)){
                Toast.makeText(EffectsActivity.this,"内置音效未能加载，请使用 ARM64 完整安装包",Toast.LENGTH_LONG).show();
                refresh();return;
            }
            prefs.edit().putBoolean("enabled",on).apply();refresh();
        }});
        gain.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){public void onCheckedChanged(CompoundButton v,boolean on){
            if(!binding)prefs.edit().putBoolean("loudness",on).apply();
        }});
        refresh();
        ui.post(tick);
    }

    private void select(int id){
        if(!Native3d.installed(this)){
            Toast.makeText(this,"内置音效未能加载，请使用 ARM64 完整安装包",Toast.LENGTH_LONG).show();
            return;
        }
        prefs.edit().putInt("preset",id).putBoolean("enabled",true).apply();
        refresh();
    }

    private void refresh(){
        if(dead)return;
        boolean on=prefs.getBoolean("enabled",false);
        int selected=EffectPresets.clamp(prefs.getInt("preset",0));
        int acc=accent(),mut=muted(),ik=ink();
        binding=true;
        power.setChecked(on);
        power.setText(on?"已开启 ":"已关闭 ");
        power.setTextColor(on?acc:mut);
        gain.setChecked(prefs.getBoolean("loudness",false));
        binding=false;

        heroBadge.setText(on?"空间音频 · 正在生效":"空间音频 · 已关闭");
        heroBadge.setTextColor(on?acc:mut);
        title.setText(on?EffectPresets.name(selected):"原声直出");
        state.setText(on?EffectPresets.note(selected):"开启右上角开关，体验沉浸式空间声场");

        for(int i=0;i<cards.length;i++){
            boolean active=on&&selected==EffectPresets.IDS[i];
            cards[i].setBackground(active?GlassStyle.cardActive(this,22):GlassStyle.card(this,22));
            cards[i].setElevation(dp(active?5:2));
            badges[i].setBackground(active?GlassStyle.pillSelected(this,14):GlassStyle.pillSecondary(this,14));
            badges[i].setTextColor(active?Color.WHITE:acc);
            titles[i].setTextColor(active?acc:ik);
            actions[i].setText(active?"已启用":"使用");
            actions[i].setTextColor(active?Color.WHITE:acc);
            actions[i].setBackground(active?GlassStyle.pillSelected(this,13):GlassStyle.pillSecondary(this,13));
        }

        PlaybackService s=PlaybackService.live;
        String detail=!Native3d.installed(this)?"此安装包的内置音效不可用，当前保持原声"
                :!on?"总开关已关闭 · 原声播放"
                :s!=null?s.effectStatus():"内置引擎已就绪 · 播放后自动应用";
        status.setText((on&&Native3d.installed(this)?"● ":"○ ")+detail);
        status.setTextColor(on&&Native3d.installed(this)?acc:mut);
    }

    private final Runnable tick=new Runnable(){public void run(){if(dead)return;refresh();ui.postDelayed(this,1000);}};
    @Override protected void onDestroy(){dead=true;ui.removeCallbacksAndMessages(null);super.onDestroy();}

    private final class EqualHeightRow extends LinearLayout {
        EqualHeightRow(){super(EffectsActivity.this);}
        @Override protected void onMeasure(int widthSpec,int heightSpec){
            super.onMeasure(widthSpec,heightSpec);
            int height=0;
            for(int i=0;i<getChildCount();i++)height=Math.max(height,getChildAt(i).getMeasuredHeight());
            for(int i=0;i<getChildCount();i++){
                View child=getChildAt(i);
                if(child instanceof LinearLayout)child.measure(View.MeasureSpec.makeMeasureSpec(child.getMeasuredWidth(),View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));
            }
            setMeasuredDimension(getMeasuredWidth(),height);
        }
    }

    private final class AcousticWaves extends View {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path=new Path();
        AcousticWaves(Context c){super(c);}
        @Override protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight();
            if(w<=0||h<=0)return;
            int mode=GlassStyle.themeMode(getContext());
            paint.setStyle(Paint.Style.FILL);
            int glow=mode==2?0x28fa243c:mode==1?0x3810b981:0x3432a888;
            paint.setShader(new RadialGradient(w/2f,h*0.52f,Math.max(w,h)*0.48f,
                    glow,glow&0x00ffffff,Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(0.9f));
            for(int r=0;r<12;r++){
                int alpha=Math.max(10,46-r*3);
                if(mode==2){
                    paint.setColor((r%2==0)?Color.argb(alpha,250,36,60):Color.argb(alpha,90,148,245));
                }else if(mode==1){
                    paint.setColor((r%2==0)?Color.argb(alpha,16,185,129):Color.argb(alpha,56,189,248));
                }else{
                    paint.setColor((r%2==0)?Color.argb(alpha,31,111,91):Color.argb(alpha,86,158,214));
                }
                path.reset();
                float rx=w*(0.18f+r*0.032f),ry=h*(0.16f+r*0.024f);
                for(int j=0;j<=90;j++){
                    double a=j*Math.PI*2/90;
                    float x=w/2f+(float)Math.cos(a)*rx;
                    float y=h*0.52f+(float)Math.sin(a)*ry+(float)Math.sin(a*3+r*0.25)*dp(4);
                    if(j==0)path.moveTo(x,y);else path.lineTo(x,y);
                }
                c.drawPath(path,paint);
            }
        }
    }
}
