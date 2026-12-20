package app.practice;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class NativePractice extends Activity {
    static final String STEM="通常下一条 32 位 MIPS 指令的地址是 PC 加多少字节？";
    static final String FIELD="内置 PC 偏移填空";
    static final String ANSWER="4";
    static final String RADIO_MODE="owned_radio_sample";
    static NativePractice current;
    private boolean radio;
    private TextView notice;
    private EditText autoBlank;
    private android.widget.RadioButton autoA, autoB;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root=Ui.col(this);
        root.setPadding(Ui.dp(this,20),Ui.dp(this,28),Ui.dp(this,20),Ui.dp(this,20));
        root.setBackgroundColor(Ui.BG);
        root.setFocusableInTouchMode(true);
        radio=getIntent().getBooleanExtra(RADIO_MODE,false);
        if(radio){createRadio(root);setContentView(root);root.requestFocus();return;}
        root.addView(Ui.text(this,"内置本地填空 · 不提交",21f,Ui.INK,true));
        root.addView(Ui.text(this,STEM,16f,Ui.INK,false));
        EditText field=new EditText(this); autoBlank=field;
        field.setContentDescription(FIELD); field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        root.addView(field,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
        notice=Ui.text(this,"先生成离线草稿，再确认填入。已有内容不会被覆盖。",12f,Ui.INK_MUTED,false);
        root.addView(notice);
        root.addView(Ui.tonalButton(this,"生成离线填空草稿",0,Ui.SURFACE_MUTED,Ui.INK_SECONDARY,Ui.BORDER,()->{
            Reader r=Reader.instance;
            if(r==null){report("请先开启题目速读无障碍服务");return;}
            r.drafts.add(STEM,ANSWER);report("已保存填空草稿");
        }));
        root.addView(Ui.primaryButton(this,"确认填入内置填空",Ui.IC_CHECK,()->{
            Reader r=Reader.instance;
            if(r==null){report("请先开启题目速读无障碍服务");return;}
            r.confirmOwnedText(this);
        }));
        addOwnedAuto(root);
        root.addView(Ui.tonalButton(this,"返回",0,Ui.SURFACE_MUTED,Ui.INK_SECONDARY,Ui.BORDER,this::finish));
        setContentView(root); root.requestFocus();
    }
    private void createRadio(LinearLayout root) {
        root.addView(Ui.text(this,"内置本地单选 · 不提交",21f,Ui.INK,true));
        root.addView(Ui.text(this,Fixture.STEM,16f,Ui.INK,false));
        android.widget.RadioGroup choices=new android.widget.RadioGroup(this);
        for(String label:new String[]{Fixture.LABEL,Fixture.OTHER}){
            android.widget.RadioButton button=new android.widget.RadioButton(this);
            button.setId(android.view.View.generateViewId());
            button.setText(label);
            if(Fixture.LABEL.equals(label))autoA=button;else autoB=button;
            choices.addView(button);
        }
        root.addView(choices);
        notice=Ui.text(this,"先生成离线草稿，再明确确认选入。",12f,Ui.INK_MUTED,false);
        root.addView(notice);
        root.addView(Ui.tonalButton(this,"生成离线单选草稿",0,Ui.SURFACE_MUTED,Ui.INK_SECONDARY,Ui.BORDER,()->{
            Reader r=Reader.instance;
            if(r==null){report("请先开启题目速读无障碍服务");return;}
            r.drafts.add(Fixture.DRAFT_STEM,Fixture.DRAFT_ANSWER);report("已保存单选草稿");
        }));
        root.addView(Ui.primaryButton(this,"确认选入内置单选",Ui.IC_CHECK,()->{
            Reader r=Reader.instance;
            if(r==null){report("请先开启题目速读无障碍服务");return;}
            r.confirmFixture(this);
        }));
        addOwnedAuto(root);
        root.addView(Ui.tonalButton(this,"返回",0,Ui.SURFACE_MUTED,Ui.INK_SECONDARY,Ui.BORDER,this::finish));
    }
    private void addOwnedAuto(LinearLayout root) {
        String previous=getPreferences(MODE_PRIVATE).getString(radio?"owned_auto_radio":"owned_auto_blank","");
        if(!previous.isEmpty())root.addView(Ui.text(this,"上次本机练习："+previous,12f,Ui.INK_MUTED,false));
        root.addView(Ui.primaryButton(this,"运行本机练习",Ui.IC_CHECK,this::startOwnedAutoFromOverlay));
    }
    boolean startOwnedAutoFromOverlay() {
        if(android.os.Looper.myLooper()!=android.os.Looper.getMainLooper()||!autoTargetLive())return false;
        OwnedAuto.Target target=new OwnedAuto.Target(){
            public boolean live(){return autoTargetLive();}
            public String read(){
                if(!radio)return autoBlank.getText().toString();
                if(autoA.isChecked()&&autoB.isChecked())return null;
                return autoA.isChecked()?"A":autoB.isChecked()?"B":"";
            }
            public void write(){
                if(!autoTargetLive())return;
                if(radio)autoA.performClick();else autoBlank.setText(ANSWER);
            }
        };
        OwnedAuto.Result result=OwnedAuto.execute(target,radio?"A":ANSWER);
        if(!autoTargetLive())return false;
        String message;
        switch(result){
            case VERIFIED: message="已写入并回读确认";break;
            case ALREADY_VERIFIED: message="当前内容已回读确认";break;
            case PRESERVED_INPUT: message="已保留现有内容";break;
            default: message="本次未确认，请查看题目";break;
        }
        getPreferences(MODE_PRIVATE).edit().putString(radio?"owned_auto_radio":"owned_auto_blank",message).apply();
        report(message);
        return true;
    }
    private boolean own(android.view.View v) {
        return v!=null && v.isAttachedToWindow() && v.isShown() && v.isEnabled() &&
            v.getRootView()==getWindow().getDecorView() && v.getWindowToken()==getWindow().getDecorView().getWindowToken() &&
            v.getGlobalVisibleRect(new android.graphics.Rect());
    }
    private boolean autoTargetLive() {
        if(!live())return false;
        return radio?own(autoA)&&own(autoB)&&autoA.isClickable()&&
            Fixture.LABEL.contentEquals(autoA.getText())&&Fixture.OTHER.contentEquals(autoB.getText())&&
            autoA.getParent()==autoB.getParent()&&autoA.getParent() instanceof android.widget.RadioGroup:
            own(autoBlank)&&autoBlank.isFocusable()&&FIELD.contentEquals(autoBlank.getContentDescription());
    }

    boolean radioLive(){return radio&&live();}
    boolean blankLive(){return !radio&&live();}
    @Override public void onResume(){super.onResume();current=this;}
    @Override public void onPause(){if(current==this)current=null;super.onPause();}
    boolean live(){return current==this&&!isFinishing()&&!isDestroyed()&&hasWindowFocus();}
    void report(String s){if(current==this&&!isFinishing())notice.setText(s);}
}
