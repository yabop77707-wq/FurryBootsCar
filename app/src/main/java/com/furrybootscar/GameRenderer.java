package com.furrybootscar;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class GameRenderer implements GLSurfaceView.Renderer {
    private static final String VERT =
        "uniform mat4 uMVP; attribute vec3 aPos; void main(){gl_Position=uMVP*vec4(aPos,1.0);}";
    private static final String FRAG =
        "precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}";
    private final float[] cube = {
        -1,-1,1, 1,-1,1, 1,1,1, -1,1,1, -1,-1,-1, -1,1,-1, 1,1,-1, 1,-1,-1,
        -1,1,-1, -1,1,1, 1,1,1, 1,1,-1, -1,-1,-1, 1,-1,-1, 1,-1,1, -1,-1,1,
        1,-1,-1, 1,1,-1, 1,1,1, 1,-1,1, -1,-1,-1, -1,-1,1, -1,1,1, -1,1,-1
    };
    private final short[] indices = {
        0,1,2,0,2,3,4,5,6,4,6,7,8,9,10,8,10,11,
        12,13,14,12,14,15,16,17,18,16,18,19,20,21,22,20,22,23
    };
    private FloatBuffer vb;
    private java.nio.ShortBuffer ib;
    private int program, aPos, uMvp, uColor;
    private final float[] proj=new float[16], view=new float[16], vp=new float[16], model=new float[16], mvp=new float[16];
    private volatile float moveX, moveZ;
    private float playerX=0, playerZ=7;
    private int crushed=0;
    private final float[][] cars = {
        {-5,1,0},{4,0,-3},{-2,-5,1},{7,-7,2},{-8,-8,0},
        {1,-12,1},{-6,-15,2},{8,-17,0},{-1,-21,1},{5,-25,2}
    };
    private final boolean[] destroyed=new boolean[cars.length];
    private long last=System.nanoTime();
    private float step=0;

    public void setMove(float x,float z){moveX=x;moveZ=z;}
    public void stomp(){
        for(int i=0;i<cars.length;i++){
            if(!destroyed[i]){
                float dx=playerX-cars[i][0], dz=playerZ-cars[i][1];
                if(dx*dx+dz*dz<12.5f){destroyed[i]=true;crushed++;return;}
            }
        }
    }

    @Override public void onSurfaceCreated(GL10 gl,EGLConfig config){
        GLES20.glClearColor(0.48f,0.72f,0.88f,1);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        int vs=shader(GLES20.GL_VERTEX_SHADER,VERT), fs=shader(GLES20.GL_FRAGMENT_SHADER,FRAG);
        program=GLES20.glCreateProgram(); GLES20.glAttachShader(program,vs); GLES20.glAttachShader(program,fs); GLES20.glLinkProgram(program);
        aPos=GLES20.glGetAttribLocation(program,"aPos"); uMvp=GLES20.glGetUniformLocation(program,"uMVP"); uColor=GLES20.glGetUniformLocation(program,"uColor");
        vb=ByteBuffer.allocateDirect(cube.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer(); vb.put(cube).position(0);
        ib=ByteBuffer.allocateDirect(indices.length*2).order(ByteOrder.nativeOrder()).asShortBuffer(); ib.put(indices).position(0);
    }
    private int shader(int type,String src){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,src);GLES20.glCompileShader(s);return s;}
    @Override public void onSurfaceChanged(GL10 gl,int w,int h){GLES20.glViewport(0,0,w,h);Matrix.perspectiveM(proj,0,55f,(float)w/Math.max(1,h),0.1f,180f);}
    @Override public void onDrawFrame(GL10 gl){
        long now=System.nanoTime(); float dt=Math.min(.05f,(now-last)/1e9f);last=now;
        playerX+=moveX*dt*5.2f; playerZ+=moveZ*dt*5.2f;
        playerX=Math.max(-17,Math.min(17,playerX)); playerZ=Math.max(-31,Math.min(13,playerZ));
        step+=dt*(Math.abs(moveX)+Math.abs(moveZ))*5;
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
        Matrix.setLookAtM(view,0,playerX+0.0f,8.5f,playerZ+13.5f,playerX,1.7f,playerZ-3f,0,1,0);
        Matrix.multiplyMM(vp,0,proj,0,view,0);
        GLES20.glUseProgram(program);
        box(0,-.55f,-8,42,.35f,65,0.24f,.48f,.22f);
        for(int i=-18;i<=18;i+=3) box(i,-.34f,-8,.035f,.015f,65,.35f,.57f,.30f);
        for(int i=0;i<cars.length;i++) if(!destroyed[i]) drawCar(cars[i][0],cars[i][1],cars[i][2]);
        drawFurry();
    }
    private void drawFurry(){
        float bob=(Math.abs(moveX)+Math.abs(moveZ)>.1f)?(float)Math.sin(step*7)*.10f:0;
        // Oversized warm-brown furry creature, ears, muzzle and tail.
        box(playerX,2.0f+bob,playerZ,1.0f,1.65f,.72f,.55f,.29f,.17f);
        box(playerX,4.0f+bob,playerZ-.12f,.88f,.86f,.78f,.62f,.34f,.20f);
        box(playerX-.48f,4.85f+bob,playerZ-.12f,.25f,.62f,.25f,.48f,.22f,.14f);
        box(playerX+.48f,4.85f+bob,playerZ-.12f,.25f,.62f,.25f,.48f,.22f,.14f);
        box(playerX,3.8f+bob,playerZ-.83f,.48f,.34f,.35f,.86f,.63f,.38f);
        box(playerX-.28f,4.05f+bob,playerZ-.91f,.09f,.12f,.07f,.05f,.04f,.03f);
        box(playerX+.28f,4.05f+bob,playerZ-.91f,.09f,.12f,.07f,.05f,.04f,.03f);
        box(playerX,3.05f+bob,playerZ+.73f,.48f,.42f,1.0f,.58f,.30f,.16f);
        box(playerX-1.15f,2.65f+bob,playerZ,.28f,1.0f,.30f,.55f,.29f,.17f);
        box(playerX+1.15f,2.65f+bob,playerZ,.28f,1.0f,.30f,.55f,.29f,.17f);
        // Bright oversized rubber boots.
        box(playerX-.55f,.72f+bob,playerZ-.08f,.48f,.72f,.60f,.96f,.72f,.10f);
        box(playerX+.55f,.72f-bob,playerZ-.08f,.48f,.72f,.60f,.96f,.72f,.10f);
        box(playerX-.55f,.13f,playerZ-.27f,.58f,.15f,.78f,.10f,.10f,.09f);
        box(playerX+.55f,.13f,playerZ-.27f,.58f,.15f,.78f,.10f,.10f,.09f);
        // Fluffy tail.
        box(playerX+.0f,2.2f+bob,playerZ+1.1f,.42f,.42f,.85f,.62f,.34f,.18f);
    }
    private void drawCar(float x,float z,float variant){
        float c=(variant==0)?.65f:(variant==1)?.42f:.72f;
        box(x,.65f,z,1.55f,.48f,2.35f,c,.12f,.10f);
        box(x,.1f,z,1.0f,.55f,1.05f,.22f,.25f,.27f);
        box(x,1.28f,z-.18f,.95f,.48f,1.15f,.25f,.48f,.62f);
        for(int s=-1;s<=1;s+=2) for(int e=-1;e<=1;e+=2)
            box(x+s*1.35f,.42f,z+e*1.48f,.22f,.43f,.43f,.045f,.045f,.05f);
        box(x,.65f,z-2.37f,1.35f,.18f,.08f,.95f,.78f,.28f);
    }
    private void box(float x,float y,float z,float sx,float sy,float sz,float r,float g,float b){
        Matrix.setIdentityM(model,0);
        Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz);
        Matrix.multiplyMM(mvp,0,vp,0,model,0);
        GLES20.glUniformMatrix4fv(uMvp,1,false,mvp,0); GLES20.glUniform4f(uColor,r,g,b,1);
        vb.position(0); GLES20.glEnableVertexAttribArray(aPos);
        GLES20.glVertexAttribPointer(aPos,3,GLES20.GL_FLOAT,false,0,vb);
        ib.position(0); GLES20.glDrawElements(GLES20.GL_TRIANGLES,indices.length,GLES20.GL_UNSIGNED_SHORT,ib);
    }
}
