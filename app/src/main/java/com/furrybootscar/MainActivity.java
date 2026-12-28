package com.furrybootscar;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private GameSurface game;
    private TextView hud;
    private float downX, downY;
    private boolean joystickTouch = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        FrameLayout root = new FrameLayout(this);
        game = new GameSurface(this);
        root.addView(game);
        hud = new TextView(this);
        hud.setTextColor(Color.WHITE);
        hud.setTextSize(16);
        hud.setShadowLayer(5, 2, 2, Color.BLACK);
        hud.setPadding(22, 16, 22, 16);
        hud.setText("FURRY BOOTS  •  Машины: 0/10     ЛЕВАЯ СТОРОНА — ДВИЖЕНИЕ     ПРАВАЯ — ТОПАТЬ");
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        root.addView(hud, hp);
        TextView stomp = new TextView(this);
        stomp.setText("ТОП!");
        stomp.setTextColor(Color.WHITE);
        stomp.setTextSize(19);
        stomp.setGravity(Gravity.CENTER);
        stomp.setBackgroundColor(0xAAE06B16);
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(150, 100, Gravity.RIGHT | Gravity.BOTTOM);
        sp.setMargins(0, 0, 28, 24);
        root.addView(stomp, sp);
        stomp.setOnClickListener(v -> game.renderer.stomp());
        root.setOnTouchListener((v, e) -> {
            float x=e.getX(), y=e.getY();
            if (x > root.getWidth()*0.52f) {
                if (e.getAction()==MotionEvent.ACTION_DOWN) game.renderer.stomp();
                return true;
            }
            switch(e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    joystickTouch=true; downX=x; downY=y;
                    game.renderer.setMove(0,0); return true;
                case MotionEvent.ACTION_MOVE:
                    if(joystickTouch) {
                        float dx=(x-downX)/110f, dz=(y-downY)/110f;
                        float len=(float)Math.sqrt(dx*dx+dz*dz);
                        if(len>1){dx/=len;dz/=len;}
                        game.renderer.setMove(dx,dz);
                    } return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    joystickTouch=false; game.renderer.setMove(0,0); return true;
            }
            return true;
        });
        setContentView(root);
    }

    @Override protected void onResume(){ super.onResume(); if(game!=null) game.onResume(); }
    @Override protected void onPause(){ if(game!=null) game.onPause(); super.onPause(); }
}
