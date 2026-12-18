package ro.autoservice;

import android.app.*;
import android.os.*;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    DB db;
    LinearLayout root;
    int navy = Color.rgb(18,35,58);
    int carId;

    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        db = new DB(this);
        home();
    }

    TextView txt(String s, int z) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(z); t.setTextColor(navy);
        t.setPadding(8,12,8,12);
        return t;
    }

    Button button(String s, Runnable r) {
        Button b = new Button(this); b.setText(s);
        b.setOnClickListener(v -> r.run());
        return b;
    }

    void page(String title) {
        ScrollView sc = new ScrollView(this);
        root = new LinearLayout(this);
        root.setPadding(18,16,18,24);
        root.setOrientation(1);
        root.setBackgroundColor(0xfff3f6fa);
        sc.addView(root); setContentView(sc);
        TextView h = txt("🚗 AUTOSERVICE RO",24);
        h.setTextColor(Color.WHITE); h.setBackgroundColor(navy);
        root.addView(h); root.addView(txt(title,21));
    }

    void home() {
        page("Vehiculele mele");
        root.addView(txt("Alege vehiculul pentru a administra separat documentele și intervențiile.",15));
        root.addView(button("＋ ADAUGĂ VEHICUL", () -> addCar()));
        Cursor c = db.getReadableDatabase().rawQuery("SELECT id,nume,numar FROM masini ORDER BY id DESC", null);
        if (c.getCount()==0) root.addView(txt("Nu ai vehicule înregistrate.",16));
        while(c.moveToNext()) {
            int id=c.getInt(0);
            root.addView(txt("🚘 "+c.getString(1)+"\n"+c.getString(2),18));
            root.addView(button("DESCHIDE FIȘA VEHICULULUI", () -> details(id)));
        }
        c.close();
    }

    void addCar() {
        page("Adaugă vehicul");
        EditText n=new EditText(this); n.setHint("Denumire vehicul"); root.addView(n);
        EditText p=new EditText(this); p.setHint("Număr înmatriculare"); root.addView(p);
        EditText v=new EditText(this); v.setHint("VIN (opțional)"); root.addView(v);
        root.addView(button("SALVEAZĂ", () -> {
            if(n.length()==0 || p.length()==0) { say("Completează denumirea și numărul."); return; }
            ContentValues x=new ContentValues();
            x.put("nume",n.getText().toString()); x.put("numar",p.getText().toString()); x.put("vin",v.getText().toString());
            db.getWritableDatabase().insert("masini",null,x); home();
        }));
        root.addView(button("ÎNAPOI", () -> home()));
    }

    void details(int id) {
        carId=id; page("Fișa vehiculului");
        Cursor c=db.getReadableDatabase().rawQuery("SELECT nume,numar,vin FROM masini WHERE id=?",new String[]{""+id});
        if(c.moveToFirst()) root.addView(txt(c.getString(0)+"\n"+c.getString(1)+"\nVIN: "+c.getString(2),18));
        c.close();
        root.addView(txt("DOCUMENTE ȘI TERMENE",17));
        root.addView(button("ITP", () -> termPage(id,"ITP")));
        root.addView(button("REVIZIE", () -> termPage(id,"Revizie")));
        root.addView(button("ASIGURARE (RCA / CASCO)", () -> termPage(id,"Asigurare")));
        root.addView(button("ROVINIETĂ", () -> termPage(id,"Rovinietă")));
        root.addView(button("ABONAMENT PARCARE", () -> termPage(id,"Abonament parcare")));
        root.addView(button("MENTENANȚĂ / ISTORIC INTERVENȚII", () -> maintenance(id)));
        root.addView(button("ÎNAPOI LA VEHICULE", () -> home()));
    }

    void termPage(int id, String category) {
        page(category);
        root.addView(txt("Înregistrări "+category+" pentru acest vehicul",15));
        root.addView(button("＋ ADAUGĂ "+category.toUpperCase(Locale.ROOT), () -> addTerm(id,category)));
        String sql;
        String[] args;
        if(category.equals("Asigurare")) {
            sql="SELECT tip,data,nota FROM termene WHERE masina_id=? AND (tip='Asigurare RCA' OR tip='CASCO') ORDER BY id DESC";
            args=new String[]{""+id};
        } else {
            sql="SELECT tip,data,nota FROM termene WHERE masina_id=? AND tip=? ORDER BY id DESC";
            args=new String[]{""+id,category};
        }
        Cursor r=db.getReadableDatabase().rawQuery(sql,args);
        if(!r.moveToFirst()) root.addView(txt("Nu există încă înregistrări.",15));
        else do {
            root.addView(txt("• "+r.getString(0)+"\nExpiră: "+r.getString(1)+"\n"+r.getString(2),16));
        } while(r.moveToNext());
        r.close();
        root.addView(button("ÎNAPOI LA FIȘA VEHICULULUI", () -> details(id)));
    }

    void addTerm(int id, String category) {
        page("Adaugă "+category);
        Spinner type=new Spinner(this);
        String[] types=category.equals("Asigurare") ? new String[]{"Asigurare RCA","CASCO"} : new String[]{category};
        type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,types));
        root.addView(txt("Tip document",14)); root.addView(type);
        EditText d=new EditText(this); d.setHint("Data expirării ZZ.LL.AAAA"); root.addView(d);
        root.addView(button("ALEGE DATA", () -> {
            Calendar c=Calendar.getInstance();
            new DatePickerDialog(this,(v,y,m,day)->d.setText(String.format(Locale.getDefault(),"%02d.%02d.%04d",day,m+1,y)),c.get(1),c.get(2),c.get(5)).show();
        }));
        EditText note=new EditText(this); note.setHint("Detalii / preț / asigurator"); root.addView(note);
        root.addView(button("SALVEAZĂ", () -> {
            if(d.length()==0) { say("Alege data expirării."); return; }
            ContentValues x=new ContentValues(); x.put("masina_id",id); x.put("tip",type.getSelectedItem().toString());
            x.put("data",d.getText().toString()); x.put("nota",note.getText().toString());
            db.getWritableDatabase().insert("termene",null,x); termPage(id,category);
        }));
        root.addView(button("ANULEAZĂ", () -> termPage(id,category)));
    }

    void maintenance(int id) {
        page("Mentenanță – istoric intervenții");
        root.addView(txt("Fiecare intervenție salvată rămâne separat în istoricul vehiculului.",15));
        root.addView(button("＋ ADAUGĂ INTERVENȚIE", () -> addMaintenance(id)));
        Cursor c=db.getReadableDatabase().rawQuery("SELECT data,km,descriere,cost FROM interventii WHERE masina_id=? ORDER BY id DESC",new String[]{""+id});
        if(!c.moveToFirst()) root.addView(txt("Nu ai înregistrat încă intervenții.",15));
        else do {
            String cost=c.getString(3);
            root.addView(txt("🛠 "+c.getString(0)+"\nKilometraj: "+c.getString(1)+" km\nIntervenție: "+c.getString(2)+"\nCost: "+(cost==null||cost.length()==0?"nespecificat":cost),16));
            root.addView(txt("────────────────────────",12));
        } while(c.moveToNext());
        c.close();
        root.addView(button("ÎNAPOI LA FIȘA VEHICULULUI", () -> details(id)));
    }

    void addMaintenance(int id) {
        page("Înregistrează intervenție");
        EditText date=new EditText(this); date.setHint("Data intervenției ZZ.LL.AAAA"); root.addView(date);
        root.addView(button("ALEGE DATA", () -> {
            Calendar c=Calendar.getInstance();
            new DatePickerDialog(this,(v,y,m,day)->date.setText(String.format(Locale.getDefault(),"%02d.%02d.%04d",day,m+1,y)),c.get(1),c.get(2),c.get(5)).show();
        }));
        EditText km=new EditText(this); km.setHint("Kilometraj (km)"); km.setInputType(2); root.addView(km);
        EditText desc=new EditText(this); desc.setHint("Ce intervenție s-a făcut? (ex. schimb ulei, plăcuțe frână)"); desc.setMinLines(3); desc.setGravity(Gravity.TOP); root.addView(desc);
        EditText cost=new EditText(this); cost.setHint("Cost (opțional)"); cost.setInputType(8194); root.addView(cost);
        root.addView(button("SALVEAZĂ INTERVENȚIA", () -> {
            if(date.length()==0 || desc.length()==0) { say("Completează data și intervenția."); return; }
            ContentValues x=new ContentValues(); x.put("masina_id",id); x.put("data",date.getText().toString());
            x.put("km",km.getText().toString()); x.put("descriere",desc.getText().toString()); x.put("cost",cost.getText().toString());
            long saved=db.getWritableDatabase().insert("interventii",null,x);
            if(saved!=-1) { say("Intervenția a fost salvată separat."); maintenance(id); }
            else say("Nu s-a putut salva intervenția.");
        }));
        root.addView(button("ANULEAZĂ", () -> maintenance(id)));
    }

    void say(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }

    static class DB extends SQLiteOpenHelper {
        DB(Context c) { super(c,"autoservice.db",null,2); }
        public void onCreate(SQLiteDatabase d) {
            d.execSQL("CREATE TABLE masini(id INTEGER PRIMARY KEY AUTOINCREMENT,nume TEXT,numar TEXT,vin TEXT)");
            d.execSQL("CREATE TABLE termene(id INTEGER PRIMARY KEY AUTOINCREMENT,masina_id INTEGER,tip TEXT,data TEXT,nota TEXT)");
            d.execSQL("CREATE TABLE interventii(id INTEGER PRIMARY KEY AUTOINCREMENT,masina_id INTEGER,data TEXT,km TEXT,descriere TEXT,cost TEXT)");
        }
        public void onUpgrade(SQLiteDatabase d,int oldVersion,int newVersion) {
            if(oldVersion<2) d.execSQL("CREATE TABLE IF NOT EXISTS interventii(id INTEGER PRIMARY KEY AUTOINCREMENT,masina_id INTEGER,data TEXT,km TEXT,descriere TEXT,cost TEXT)");
        }
    }
}