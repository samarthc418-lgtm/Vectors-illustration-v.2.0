package com.nova.vector;
import android.graphics.Path;
import android.graphics.RectF;

public class VectorItem {
    public static final int RECT=0, ELLIPSE=1, FREE=2, LINE=3;
    public int type,color;
    public float left,top,right,bottom,stroke=0;
    public Path path;
    public VectorItem(int type,float left,float top,float right,float bottom,int color,Path path){this.type=type;this.left=left;this.top=top;this.right=right;this.bottom=bottom;this.color=color;this.path=path;}
    public RectF bounds(){return new RectF(Math.min(left,right),Math.min(top,bottom),Math.max(left,right),Math.max(top,bottom));}
    public VectorItem copy(){VectorItem v=new VectorItem(type,left,top,right,bottom,color,path==null?null:new Path(path));v.stroke=stroke;return v;}
}
