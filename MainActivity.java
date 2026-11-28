package com.nova.vector;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.io.*;

public class MainActivity extends Activity {
    private EditorView editor;
    private static final int EXPORT_PNG=11, EXPORT_SVG=12;
    private final int GOLD=0xffd5a62e, INK=0xff242424, MUTED=0xff77736b, PAPER=0xfffffdf7;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xfffffdf7);
        getWindow().setNavigationBarColor(0xfffffdf7);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(0xfff2f0e9); setContentView(root);

        LinearLayout header=new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL); header.setPadding(dp(14),dp(7),dp(10),dp(5)); header.setBackgroundColor(PAPER);
        LinearLayout brandBox=new LinearLayout(this); brandBox.setOrientation(1);
        TextView brand=txt("NOVA VECTOR",20,INK,true); brandBox.addView(brand);
        TextView tagline=txt("A PROFESSIONAL MOBILE VECTOR DESIGN STUDIO",8,MUTED,true); brandBox.addView(tagline);
        header.addView(brandBox,new LinearLayout.LayoutParams(0,dp(48),1));
        header.addView(action("↶", "Undo",()->editor.undo()));
        header.addView(action("↷", "Redo",()->editor.redo()));
        header.addView(action("＋", "Zoom in",()->editor.zoom(1.15f)));
        header.addView(action("－", "Zoom out",()->editor.zoom(.87f)));
        header.addView(action("▣", "Save",()->saveProject()));
        header.addView(action("⇧", "Export",()->exportMenu()));
        root.addView(header);
        View line=new View(this); line.setBackgroundColor(0xffe8dfc8); root.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));

        TextView hint=txt("  WORKSPACE     •     Tap a tool, then draw on the artboard",11,MUTED,false); hint.setPadding(dp(8),dp(7),dp(8),dp(7)); root.addView(hint);
        editor=new EditorView(this); root.addView(editor,new LinearLayout.LayoutParams(-1,0,1));

        HorizontalScrollView toolsScroll=new HorizontalScrollView(this); toolsScroll.setHorizontalScrollBarEnabled(false); toolsScroll.setBackgroundColor(PAPER);
        LinearLayout tools=new LinearLayout(this); tools.setPadding(dp(7),dp(7),dp(7),dp(7)); tools.setGravity(Gravity.CENTER_VERTICAL);
        addTool(tools,"Select",EditorView.SELECT); addTool(tools,"Rectangle",EditorView.RECT); addTool(tools,"Ellipse",EditorView.ELLIPSE); addTool(tools,"Pen",EditorView.PEN); addTool(tools,"Line",EditorView.LINE); addTool(tools,"Eraser",EditorView.ERASER);
        toolsScroll.addView(tools); root.addView(toolsScroll);

        LinearLayout props=new LinearLayout(this); props.setPadding(dp(8),dp(7),dp(8),dp(7)); props.setGravity(Gravity.CENTER_VERTICAL); props.setBackgroundColor(0xfffaf8f1);
        propButton(props,"Fill",this::colorDialog); propButton(props,"Stroke",this::strokeDialog); propButton(props,"Duplicate",()->editor.duplicateSelected()); propButton(props,"Delete",()->editor.deleteSelected()); propButton(props,"Layers",()->layersDialog()); propButton(props,"Clear",()->confirmClear()); root.addView(props);
        TextView footer=txt("Created & Published by Samarth Chougule",10,MUTED,false); footer.setGravity(Gravity.CENTER); footer.setPadding(0,dp(5),0,dp(7)); footer.setBackgroundColor(PAPER); root.addView(footer);
    }

    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,1);return t;}
    private View action(String symbol,String desc,Runnable run){TextView b=txt(symbol,20,INK,true);b.setGravity(Gravity.CENTER);b.setContentDescription(desc);b.setBackground(round(0xfffff8e5,dp(9)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(39),dp(39));lp.setMargins(dp(2),0,dp(2),0);b.setOnClickListener(v->run.run());b.setLayoutParams(lp);return b;}
    private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);d.setStroke(dp(1),0xffe8dfc8);return d;}
    private void addTool(LinearLayout row,String label,int tool){TextView b=txt(label,12,INK,true);b.setGravity(Gravity.CENTER);b.setPadding(dp(13),dp(10),dp(13),dp(10));b.setBackground(round(0xfffff8e5,dp(8)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(42));lp.setMargins(dp(3),0,dp(3),0);row.addView(b,lp);b.setOnClickListener(v->{editor.tool=tool;editor.invalidate();Toast.makeText(this,label+" tool selected",Toast.LENGTH_SHORT).show();});}
    private void propButton(LinearLayout row,String label,Runnable r){TextView b=txt(label,10,INK,true);b.setGravity(Gravity.CENTER);b.setPadding(dp(8),dp(9),dp(8),dp(9));b.setBackground(round(0xffffffff,dp(7)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(38),1);lp.setMargins(dp(2),0,dp(2),0);row.addView(b,lp);b.setOnClickListener(v->r.run());}
    private View action(String s,String desc,Runnable r,boolean unused){return action(s,desc,r);}

    private void colorDialog(){String[] names={"Gold","Black","White","Red","Blue","Green","Purple","Orange"};int[] colors={GOLD,0xff171717,0xffffffff,0xffe53935,0xff2468d7,0xff26965c,0xff8e44ad,0xfff08a24};new AlertDialog.Builder(this).setTitle("Fill color").setItems(names,(d,w)->{editor.currentColor=colors[w];editor.updateSelectedColor(colors[w]);}).show();}
    private void strokeDialog(){final EditText input=new EditText(this);input.setInputType(2);input.setText(String.valueOf((int)editor.strokeWidth));new AlertDialog.Builder(this).setTitle("Stroke width").setMessage("Width in pixels").setView(input).setPositiveButton("Apply",(d,w)->{try{editor.strokeWidth=Math.max(1,Float.parseFloat(input.getText().toString()));editor.invalidate();}catch(Exception ignored){}}).setNegativeButton("Cancel",null).show();}
    private void layersDialog(){String[] names=editor.layerNames();if(names.length==0)names=new String[]{"No objects yet"};new AlertDialog.Builder(this).setTitle("Objects / Layers").setItems(names,(d,w)->{if(editor.items.size()>0){editor.selected=editor.items.size()-1-w;editor.invalidate();}}).setPositiveButton("Close",null).show();}
    private void confirmClear(){new AlertDialog.Builder(this).setTitle("Clear artwork?").setMessage("This removes all objects from the current artboard.").setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->editor.clear()).show();}
    private void exportMenu(){new AlertDialog.Builder(this).setTitle("Export artwork").setItems(new String[]{"PNG image","SVG vector"},(d,w)->save(w==0?EXPORT_PNG:EXPORT_SVG)).show();}
    private void saveProject(){save(EXPORT_SVG);}
    private void save(int type){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(type==EXPORT_PNG?"image/png":"image/svg+xml");i.putExtra(Intent.EXTRA_TITLE,type==EXPORT_PNG?"nova-vector-artwork.png":"nova-vector-artwork.svg");startActivityForResult(i,type);}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(res!=RESULT_OK||data==null)return;try(OutputStream out=getContentResolver().openOutputStream(data.getData())){if(out==null)throw new IOException("Cannot open destination");if(req==EXPORT_PNG){Bitmap bm=editor.renderArtwork(1200,900);bm.compress(Bitmap.CompressFormat.PNG,100,out);bm.recycle();}else if(req==EXPORT_SVG){out.write(editor.toSvg().getBytes("UTF-8"));}Toast.makeText(this,"Artwork exported",Toast.LENGTH_LONG).show();}catch(Exception e){Toast.makeText(this,"Export failed: "+e.getMessage(),Toast.LENGTH_LONG).show();}}
}
