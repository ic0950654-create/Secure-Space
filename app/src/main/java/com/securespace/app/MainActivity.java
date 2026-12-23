package com.securespace.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.security.SecureRandom;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int PICK_FILE=10, PICK_MEDIA=11;
    private static final int BLUE=Color.rgb(105,190,235), DARK=Color.rgb(35,65,85);
    private LinearLayout root;
    private android.content.SharedPreferences prefs(){return getSharedPreferences("secure_space_settings",MODE_PRIVATE);}
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(225,244,255));
        getWindow().setNavigationBarColor(Color.rgb(225,244,255));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        showPinDialog(prefs().getString("pin_hash",null)==null);
    }
    private void base(String title){
        LinearLayout outer=new LinearLayout(this); outer.setOrientation(1); outer.setPadding(22,24,22,18); outer.setBackgroundColor(Color.rgb(239,249,255));
        TextView h=new TextView(this); h.setText(title); h.setTextColor(DARK); h.setTextSize(26); h.setGravity(Gravity.CENTER_VERTICAL); h.setPadding(4,8,4,18); outer.addView(h);
        ScrollView sc=new ScrollView(this); root=new LinearLayout(this); root.setOrientation(1); sc.addView(root); outer.addView(sc,new LinearLayout.LayoutParams(-1,0,1)); setContentView(outer);
    }
    private void text(String s,int size){TextView v=new TextView(this);v.setText(s);v.setTextColor(DARK);v.setTextSize(size);v.setPadding(8,12,8,12);root.addView(v);}
    private void button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setTextSize(16);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(BLUE));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,7,0,7);root.addView(b,p);b.setOnClickListener(v->r.run());}
    private void showPinDialog(boolean first){
        EditText in=new EditText(this);in.setHint(first?"새 PIN (4자리 이상)":"PIN 입력");in.setInputType( android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        new AlertDialog.Builder(this).setTitle(first?"Secure Space PIN 설정":"잠금 해제").setMessage(first?"사용할 PIN을 설정해 주세요.":"계속하려면 PIN을 입력해 주세요.").setView(in).setCancelable(false).setPositiveButton(first?"설정":"확인",(d,w)->{
            String pin=in.getText().toString();
            if(first){if(pin.length()<4){toast("PIN은 4자리 이상이어야 해요.");showPinDialog(true);return;}byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);prefs().edit().putString("pin_salt",hex(salt)).putString("pin_hash",hash(pin,salt)).apply();showHome();}
            else{byte[] salt=unhex(prefs().getString("pin_salt",""));if(salt!=null&&hash(pin,salt).equals(prefs().getString("pin_hash","")))showHome();else{toast("PIN이 올바르지 않아요.");showPinDialog(false);}}
        }).show();
    }
    private String hash(String pin,byte[] salt){try{javax.crypto.spec.PBEKeySpec s=new javax.crypto.spec.PBEKeySpec(pin.toCharArray(),salt,120000,256);return hex(javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(s).getEncoded());}catch(Exception e){return "";}}
    private String hex(byte[] a){StringBuilder s=new StringBuilder();for(byte b:a)s.append(String.format(Locale.US,"%02x",b&255));return s.toString();}
    private byte[] unhex(String s){try{byte[] a=new byte[s.length()/2];for(int i=0;i<a.length;i++)a[i]=(byte)Integer.parseInt(s.substring(i*2,i*2+2),16);return a;}catch(Exception e){return null;}}
    private void showHome(){base("Secure Space");text("나만의 파일과 미디어 보관 공간",15);button("파일 보관",()->choose(PICK_FILE));button("갤러리 보관",()->choose(PICK_MEDIA));button("보관함 보기",this::showVault);button("스토어",this::showStores);button("설정",this::showSettings);text("앱 내부 보관 기능입니다. 기기 전체의 별도 사용자 공간이나 앱 격리는 제공하지 않습니다.",12);}
    private void choose(int req){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");if(req==PICK_MEDIA)i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/*","video/*"});i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);try{startActivityForResult(i,req);}catch(Exception e){toast("파일 선택기를 열 수 없어요.");}}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if((req==PICK_FILE||req==PICK_MEDIA)&&res==RESULT_OK&&data!=null&&data.getData()!=null){try{Uri u=data.getData();String name=displayName(u);File dir=new File(getFilesDir(),"vault");if(!dir.exists())dir.mkdirs();File out=new File(dir,System.currentTimeMillis()+"_"+name.replaceAll("[^a-zA-Z0-9._-]","_"));try(InputStream in=getContentResolver().openInputStream(u);FileOutputStream fos=new FileOutputStream(out)){if(in==null)throw new IOException();byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)fos.write(buf,0,n);}toast("앱 내부 보관함에 저장했어요.");showVault();}catch(Exception e){toast("파일을 저장하지 못했어요.");}}}
    private String displayName(Uri u){try(Cursor c=getContentResolver().query(u,null,null,null,null)){if(c!=null&&c.moveToFirst()){int i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(i>=0)return c.getString(i);}}catch(Exception ignored){}return "file";}
    private void showVault(){base("보관함");File[] fs=new File(getFilesDir(),"vault").listFiles();if(fs==null||fs.length==0)text("아직 보관된 파일이 없어요.",15);else for(File f:fs){text(f.getName()+" · "+(f.length()/1024)+" KB",14);button("삭제",()->new AlertDialog.Builder(this).setMessage("이 파일을 삭제할까요?").setNegativeButton("취소",null).setPositiveButton("삭제",(d,w)->{f.delete();showVault();}).show());}button("홈으로",this::showHome);}
    private void showStores(){base("스토어 바로가기");text("기기에 설치된 공식 스토어 앱을 엽니다. 별도 스토어 계정이나 앱 격리는 만들지 않습니다.",14);button("Google Play 열기",()->openPackage("com.android.vending"));button("Galaxy Store 열기",()->openPackage("com.sec.android.app.samsungapps"));button("홈으로",this::showHome);}
    private void openPackage(String p){Intent i=getPackageManager().getLaunchIntentForPackage(p);if(i!=null)startActivity(i);else toast("이 기기에서 스토어 앱을 찾을 수 없어요.");}
    private void showSettings(){base("설정");button("PIN 변경",this::changePin);button("보안 안내",()->new AlertDialog.Builder(this).setTitle("보안 안내").setMessage("보관 파일은 앱 내부 저장소에 복사되지만 현재 버전은 파일 내용을 별도로 암호화하지 않습니다. 앱 삭제 또는 데이터 삭제 시 파일이 사라질 수 있습니다.").setPositiveButton("확인",null).show());button("앱 정보",()->new AlertDialog.Builder(this).setTitle("Secure Space 1.0").setMessage("개인 파일·미디어 보관을 위한 기본 앱입니다.").setPositiveButton("확인",null).show());button("홈으로",this::showHome);}
    private void changePin(){EditText old=new EditText(this);old.setHint("현재 PIN");old.setInputType( android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);new AlertDialog.Builder(this).setTitle("PIN 변경").setView(old).setNegativeButton("취소",null).setPositiveButton("다음",(d,w)->{byte[] salt=unhex(prefs().getString("pin_salt",""));if(salt==null||!hash(old.getText().toString(),salt).equals(prefs().getString("pin_hash",""))){toast("현재 PIN이 맞지 않아요.");return;}EditText next=new EditText(this);next.setHint("새 PIN (4자리 이상)");next.setInputType( android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);new AlertDialog.Builder(this).setTitle("새 PIN").setView(next).setNegativeButton("취소",null).setPositiveButton("저장",(dd,ww)->{String p=next.getText().toString();if(p.length()<4){toast("PIN은 4자리 이상이어야 해요.");return;}byte[] s=new byte[16];new SecureRandom().nextBytes(s);prefs().edit().putString("pin_salt",hex(s)).putString("pin_hash",hash(p,s)).apply();toast("PIN을 변경했어요.");showSettings();}).show();}).show();}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
