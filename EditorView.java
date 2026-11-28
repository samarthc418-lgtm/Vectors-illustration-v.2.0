package com.nova.vector;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
import java.util.*;

public class EditorView extends View {
    public static final int SELECT=0,RECT=1,ELLIPSE=2,PEN=3,LINE=4,ERASER=5;
    public final ArrayList<VectorItem> items=new ArrayList<>();
    public int tool=RECT,currentColor=0xffd5a62e,selected=-1;
    public float strokeWidth=5f;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG),grid=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ArrayList<ArrayList<VectorItem>> undo=new ArrayList<>(),redo=new ArrayList<>();
    private float sx,sy,lx,ly,scale=1f; private Path active; private boolean moving;
    private RectF art=new RectF();

    public EditorView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);grid.setColor(0x12000000);grid.setStrokeWidth(1);}
    private ArrayList<VectorItem> copyItems(){ArrayList<VectorItem> a=new ArrayList<>();for(VectorItem v:items)a.add(v.copy());return a;}
    private void snapshot(){undo.add(copyItems());if(undo.size()>50)undo.remove(0);redo.clear();}
    public void undo(){if(undo.isEmpty())return;redo.add(copyItems());items.clear();items.addAll(undo.remove(undo.size()-1));selected=-1;invalidate();}
    public void redo(){if(redo.isEmpty())return;undo.add(copyItems());items.clear();items.addAll(redo.remove(redo.size()-1));selected=-1;invalidate();}
    public void clear(){snapshot();items.clear();selected=-1;invalidate();}
    public void zoom(float factor){scale=Math.max(.55f,Math.min(2.2f,scale*factor));invalidate();}
    public void deleteSelected(){if(selected>=0&&selected<items.size()){snapshot();items.remove(selected);selected=-1;invalidate();}}
    public void duplicateSelected(){if(selected>=0&&selected<items.size()){snapshot();VectorItem v=items.get(selected).copy();v.left+=24;v.right+=24;v.top+=24;v.bottom+=24;if(v.path!=null){Matrix m=new Matrix();m.setTranslate(24,24);v.path.transform(m);}items.add(v);selected=items.size()-1;invalidate();}}
    public void updateSelectedColor(int color){currentColor=color;if(selected>=0&&selected<items.size()){snapshot();items.get(selected).color=color;}invalidate();}
    public String[] layerNames(){String[] a=new String[items.size()];for(int i=0;i<a.length;i++)a[i]="Object "+(a.length-i)+" — "+typeName(items.get(a.length-1-i).type);return a;}
    private String typeName(int t){return t==VectorItem.RECT?"Rectangle":t==VectorItem.ELLIPSE?"Ellipse":t==VectorItem.LINE?"Line":"Freehand path";}

    @Override protected void onDraw(Canvas c){super.onDraw(c);c.drawColor(0xfff0eee8);float baseW=Math.min(getWidth()-dp(34), (getHeight()-dp(36))*1.333f);float bw=baseW*scale,bh=bw*.75f;art.set((getWidth()-bw)/2f,(getHeight()-bh)/2f,(getWidth()+bw)/2f,(getHeight()+bh)/2f);
        p.setColor(Color.WHITE);p.setStyle(Paint.Style.FILL);p.setShadowLayer(dp(8),0,dp(3),0x26000000);c.drawRoundRect(art,dp(2),dp(2),p);p.clearShadowLayer();
        c.save();c.clipRect(art);for(float x=art.left;x<art.right;x+=dp(20))c.drawLine(x,art.top,x,art.bottom,grid);for(float y=art.top;y<art.bottom;y+=dp(20))c.drawLine(art.left,y,art.right,y,grid);
        for(int i=0;i<items.size();i++)drawItem(c,items.get(i),i==selected);
        if(active!=null){p.setColor(currentColor);p.setStyle((tool==PEN||tool==LINE)?Paint.Style.STROKE:Paint.Style.FILL);p.setStrokeWidth(strokeWidth);if(tool==RECT)c.drawRect(normalRect(sx,sy,lx,ly),p);else if(tool==ELLIPSE)c.drawOval(normalRect(sx,sy,lx,ly),p);else c.drawPath(active,p);}c.restore();
    }
    private void drawItem(Canvas c,VectorItem v,boolean isSelected){p.setColor(v.color);p.setStyle((v.type==VectorItem.FREE||v.type==VectorItem.LINE)?Paint.Style.STROKE:Paint.Style.FILL);p.setStrokeWidth(v.stroke>0?v.stroke:strokeWidth);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);if(v.type==VectorItem.RECT)c.drawRect(v.bounds(),p);else if(v.type==VectorItem.ELLIPSE)c.drawOval(v.bounds(),p);else if(v.path!=null)c.drawPath(v.path,p);if(isSelected){p.setColor(0xffd5a62e);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.5f));c.drawRect(v.bounds(),p);p.setStyle(Paint.Style.FILL);float[][] pts={{v.left,v.top},{v.right,v.top},{v.right,v.bottom},{v.left,v.bottom}};for(float[] pt:pts)c.drawCircle(pt[0],pt[1],dp(3),p);}}
    private RectF normalRect(float a,float b,float x,float y){return new RectF(Math.min(a,x),Math.min(b,y),Math.max(a,x),Math.max(b,y));}
    private int hit(float x,float y){for(int i=items.size()-1;i>=0;i--){RectF b=items.get(i).bounds();b.inset(-dp(14),-dp(14));if(b.contains(x,y))return i;}return -1;}
    @Override public boolean onTouchEvent(MotionEvent e){float x=e.getX(),y=e.getY();switch(e.getAction()){
        case MotionEvent.ACTION_DOWN:sx=lx=x;sy=ly=y;active=null;moving=false;if(tool==SELECT||tool==ERASER){selected=hit(x,y);if(selected>=0&&tool==SELECT){snapshot();moving=true;}else if(selected>=0&&tool==ERASER){snapshot();items.remove(selected);selected=-1;}invalidate();return true;}snapshot();if(tool==PEN||tool==LINE){active=new Path();active.moveTo(x,y);}invalidate();return true;
        case MotionEvent.ACTION_MOVE:lx=x;ly=y;if(tool==PEN&&active!=null)active.lineTo(x,y);if(moving&&selected>=0){VectorItem v=items.get(selected);float dx=x-sx,dy=y-sy;v.left+=dx;v.right+=dx;v.top+=dy;v.bottom+=dy;if(v.path!=null){Matrix m=new Matrix();m.setTranslate(dx,dy);v.path.transform(m);}sx=x;sy=y;}invalidate();return true;
        case MotionEvent.ACTION_UP:lx=x;ly=y;if(moving){moving=false;return true;}if(tool==RECT||tool==ELLIPSE){RectF r=normalRect(sx,sy,lx,ly);if(r.width()>3&&r.height()>3){items.add(new VectorItem(tool==RECT?VectorItem.RECT:VectorItem.ELLIPSE,sx,sy,lx,ly,currentColor,null));selected=items.size()-1;}}else if((tool==PEN||tool==LINE)&&active!=null){if(tool==LINE){active.reset();active.moveTo(sx,sy);active.lineTo(lx,ly);}items.add(new VectorItem(tool==LINE?VectorItem.LINE:VectorItem.FREE,sx,sy,lx,ly,currentColor,new Path(active)));items.get(items.size()-1).stroke=strokeWidth;selected=items.size()-1;active=null;}invalidate();return true;
    }return true;}
    public Bitmap renderArtwork(int width,int height){Bitmap b=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);float sx=width/Math.max(1f,art.width()),sy=height/Math.max(1f,art.height());c.save();c.scale(sx,sy);c.translate(-art.left,-art.top);for(VectorItem v:items)drawItem(c,v,false);c.restore();return b;}
    public String toSvg(){StringBuilder s=new StringBuilder("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"1200\" height=\"900\" viewBox=\"0 0 1200 900\">");float sx=1200/Math.max(1f,art.width()),sy=900/Math.max(1f,art.height());for(VectorItem v:items){RectF r=v.bounds();float x=(r.left-art.left)*sx,y=(r.top-art.top)*sy,w=r.width()*sx,h=r.height()*sy;String col=String.format(java.util.Locale.US,"#%06X",0xffffff&v.color);if(v.type==VectorItem.RECT)s.append("<rect x=\"").append(x).append("\" y=\"").append(y).append("\" width=\"").append(w).append("\" height=\"").append(h).append("\" fill=\"").append(col).append("\"/>");else if(v.type==VectorItem.ELLIPSE)s.append("<ellipse cx=\"").append(x+w/2).append("\" cy=\"").append(y+h/2).append("\" rx=\"").append(w/2).append("\" ry=\"").append(h/2).append("\" fill=\"").append(col).append("\"/>");else if(v.path!=null){Path q=new Path(v.path);Matrix m=new Matrix();m.setScale(sx,sy);m.postTranslate(-art.left*sx,-art.top*sy);q.transform(m);PathMeasure pm=new PathMeasure(q,false);float[] pos=new float[2];StringBuilder d=new StringBuilder();do{float len=pm.getLength();for(float t=0;t<=len;t+=3){pm.getPosTan(t,pos,null);d.append(t==0?"M":"L").append(pos[0]).append(' ').append(pos[1]).append(' ');} }while(pm.nextContour());s.append("<path d=\"").append(d).append("\" fill=\"none\" stroke=\"").append(col).append("\" stroke-width=\"").append(v.stroke>0?v.stroke:strokeWidth).append("\" stroke-linecap=\"round\"/>");}}return s.append("</svg>").toString();}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
}
