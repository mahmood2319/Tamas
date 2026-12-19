package ir.tamas.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private static final String PREFS = "tamas_local";
    private static final String KEY_CALLS = "calls";
    private LinearLayout list;
    private TextView count;
    private JSONArray calls;
    private int ink = Color.rgb(24, 48, 61);
    private int teal = Color.rgb(8, 127, 140);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(7, 91, 112));
        getWindow().setNavigationBarColor(Color.rgb(244, 248, 250));
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        try { calls = new JSONArray(getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_CALLS, "[]")); }
        catch (Exception e) { calls = new JSONArray(); }
        render();
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius * getResources().getDisplayMetrics().density); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL); if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0, 5, 0, 5); return t;
    }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private void render() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(Color.rgb(244,248,250));
        LinearLayout root = column(); root.setPadding(dp(20), dp(18), dp(20), dp(24)); scroll.addView(root);
        TextView brand = text("TAMAS  |  تماس", 14, Color.WHITE, true); brand.setGravity(Gravity.CENTER);
        LinearLayout hero = column(); hero.setPadding(dp(18),dp(18),dp(18),dp(18)); hero.setBackground(bg(Color.rgb(7,91,112),22));
        hero.addView(brand); TextView title = text("مدیریت تماس‌های ورودی",22,Color.WHITE,true); title.setGravity(Gravity.CENTER); title.setPadding(0,dp(12),0,dp(5)); hero.addView(title);
        TextView subtitle = text("ثبت تماس‌ها و تهیه گزارش روزانه",14,Color.rgb(218,244,245),false); subtitle.setGravity(Gravity.CENTER); hero.addView(subtitle); root.addView(hero);
        count = text("تعداد تماس‌های ثبت‌شده: " + calls.length(),15,ink,true); count.setPadding(0,dp(18),0,dp(12)); root.addView(count);
        Button add = button("＋  ثبت تماس جدید"); add.setOnClickListener(v -> showAddDialog()); root.addView(add);
        Button report = button("گزارش تماس‌های ثبت‌شده"); report.setOnClickListener(v -> showReport()); LinearLayout.LayoutParams rp = params(); rp.topMargin=dp(10); root.addView(report,rp);
        TextView section = text("آخرین تماس‌ها",18,ink,true); section.setPadding(0,dp(22),0,dp(8)); root.addView(section);
        list = column(); root.addView(list); refreshList();
        setContentView(scroll);
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextSize(15); b.setTextColor(Color.WHITE); b.setAllCaps(false); b.setBackground(bg(teal,15)); b.setPadding(dp(12),dp(8),dp(12),dp(8)); return b;
    }
    private LinearLayout.LayoutParams params() { return new LinearLayout.LayoutParams(-1,-2); }
    private int dp(int n) { return (int)(n*getResources().getDisplayMetrics().density+0.5f); }
    private void refreshList() {
        if (list == null) return; list.removeAllViews();
        if (calls.length()==0) { TextView empty=text("هنوز تماسی ثبت نشده است.",14,Color.GRAY,false); empty.setGravity(Gravity.CENTER); empty.setPadding(0,dp(22),0,dp(22)); list.addView(empty); return; }
        for (int i=calls.length()-1;i>=0;i--) {
            JSONObject item=calls.optJSONObject(i); if(item==null) continue;
            LinearLayout card=column(); card.setPadding(dp(14),dp(10),dp(14),dp(10)); card.setBackground(bg(Color.WHITE,14));
            TextView name=text(item.optString("name","بدون نام"),16,ink,true); card.addView(name);
            card.addView(text(item.optString("phone",""),14,teal,false));
            card.addView(text(item.optString("subject","بدون توضیحات"),13,Color.DKGRAY,false));
            card.addView(text(item.optString("date",""),11,Color.GRAY,false));
            LinearLayout.LayoutParams p=params(); p.bottomMargin=dp(9); list.addView(card,p);
        }
    }
    private void showAddDialog() {
        LinearLayout form=column(); form.setPadding(dp(6),dp(4),dp(6),0);
        EditText name=field("نام و نام خانوادگی",InputType.TYPE_CLASS_TEXT);
        EditText phone=field("شماره تماس",InputType.TYPE_CLASS_PHONE);
        EditText subject=field("موضوع یا شرح تماس",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        form.addView(name); form.addView(phone); form.addView(subject);
        new AlertDialog.Builder(this).setTitle("ثبت تماس ورودی").setView(form)
            .setNegativeButton("انصراف",null).setPositiveButton("ثبت",(d,w)->{
                String n=name.getText().toString().trim(); if(n.isEmpty()){Toast.makeText(this,"نام تماس‌گیرنده را وارد کنید",Toast.LENGTH_SHORT).show();return;}
                JSONObject item=new JSONObject();
                try { item.put("name",n); item.put("phone",phone.getText().toString().trim()); item.put("subject",subject.getText().toString().trim()); item.put("date",java.text.DateFormat.getDateTimeInstance().format(new java.util.Date())); calls.put(item); getSharedPreferences(PREFS,MODE_PRIVATE).edit().putString(KEY_CALLS,calls.toString()).apply(); count.setText("تعداد تماس‌های ثبت‌شده: "+calls.length()); refreshList(); }
                catch(Exception e){Toast.makeText(this,"ثبت تماس انجام نشد",Toast.LENGTH_SHORT).show();}
            }).show();
    }
    private EditText field(String hint,int type){ EditText e=new EditText(this); e.setHint(hint); e.setInputType(type); e.setTextSize(15); e.setSingleLine(type!= (InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE)); return e; }
    private void showReport() {
        StringBuilder s=new StringBuilder("گزارش تماس‌ها\nتعداد کل: ").append(calls.length()).append("\n\n");
        for(int i=0;i<calls.length();i++){JSONObject o=calls.optJSONObject(i);if(o!=null)s.append(i+1).append(". ").append(o.optString("name")).append(" | ").append(o.optString("phone")).append("\n").append(o.optString("subject")).append("\n").append(o.optString("date")).append("\n\n");}
        new AlertDialog.Builder(this).setTitle("گزارش تماس‌ها").setMessage(s.toString()).setPositiveButton("بستن",null).show();
    }
}
