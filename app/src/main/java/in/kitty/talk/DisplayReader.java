package in.kitty.talk;

import android.accessibilityservice.AccessibilityService;
import android.graphics.*;
import android.hardware.HardwareBuffer;
import android.os.Build;
import android.view.Display;
import android.view.accessibility.AccessibilityNodeInfo;
import com.googlecode.tesseract.android.TessBaseAPI;
import java.io.*;
import java.util.*;
import static in.kitty.talk.ScreenControl.*;

/** User requests one read. No screenshots in files, network calls, actions or chat history. */
final class DisplayReader {
    static boolean blocked(String pkg){
        return pkg.isEmpty()||pkg.matches("(?i).*(?:bank|wallet|gpay|paytm|phonepe|paypal|payapp|authenticator|password|vault|onepassword|bitwarden|lastpass|permissioncontroller|packageinstaller|keychain|systemui|settings|keyguard|inputmethod|keyboard|incognito|credential|android.apps.nbu.paisa|upiapp|in\\.kitty\\.).*");
    }
    static boolean unsafe(String text){
        return Recall.sensitive(text)||text.matches("(?isu).*(?:\\b(?:upi|password|banking|passcode|pin|otp|cvv|verification code|credit card|debit card|log in|sign in|private browsing|incognito|security code)\\b|पासवर्ड|ओटीपी|भुगतान|\\d{4,}).*");
    }
    static boolean allowed(Page p){
        if(p==null||p.privateField||blocked(p.pkg)&&!p.pkg.equals("com.android.settings"))return false;
        for(AccessibilityNodeInfo v:p.nodes){
            if(!exposed(v))continue;
            if(v.isEditable()&&risky(v))return false;
            String line=str(v.getText())+" "+str(v.getContentDescription());
            if(Recall.sensitive(line)||line.matches("(?isu).*(?:\\b(?:upi pin|credit card|debit card|card number|verify identity|banking|verification code|incognito|sign in|log in)\\b|पासवर्ड|ओटीपी).*"))return false;
        }
        return true;
    }
    static String summarize(Collection<String> lines){
        Set<String> seen=new LinkedHashSet<>();StringBuilder text=new StringBuilder();
        for(String part:lines){
            String line=part.replaceAll("\\s+"," ").trim();
            if(line.length()<2||unsafe(line)||!seen.add(line))continue;
            if(line.length()>120)line=line.substring(0,120);
            if(text.length()>0)text.append(". ");
            text.append(line);
            if(text.length()>=215||seen.size()>=10)break;
        }
        if(text.length()>265)text.setLength(265);
        return text.length()==0?"Screen ka text clear nahi hai.":"Screen par ye dikh raha hai. "+text;
    }
    static String labels(Page p){
        List<String> lines=new ArrayList<>();
        for(AccessibilityNodeInfo n:p.nodes){
            if(!exposed(n)||n.isEditable()||id(n).matches(".*(password|message_text|preview|snippet|notification|pin_code).*"))continue;
            String t=str(n.getText());if(t.isEmpty())t=str(n.getContentDescription());
            if(!t.isEmpty())lines.add(t);
        }
        return summarize(lines);
    }
    static void scan(ScreenControl ctl,Kitty k,Page p){
        if(!k.continuous()||!k.pref("scan")||Build.VERSION.SDK_INT<30){
            k.finish("Android 11 ya naya, Conversation aur Setup mein Screen scan on chahiye.");return;
        }
        if(!allowed(p)||blocked(p.pkg)){k.finish("Is screen ko nahi padh sakti.");return;}
        k.status("Screen par text padh rahi hoon…");Frame.take(ctl,k,p);
    }
    // Kept in a separate class so Android 9/10 never load the Android 11 callback.
    static final class Frame {
        static boolean same(ScreenControl ctl,Kitty k,Page before,int ticket){
            if(ticket!=k.seq||ctl!=k.controls||!k.continuous()||!k.pref("access")||!k.pref("scan"))return false;
            try{
                Page now=ctl.visible();
                return allowed(now)&&now.pkg.equals(before.pkg)&&now.window==before.window&&before.signature()==now.signature();
            }catch(RuntimeException stale){return false;}
        }
        static void take(ScreenControl ctl,Kitty k,Page before){
            int ticket=k.seq;
            String fail="Screen scan nahi hua. Screen pe kya hai bolkar dekho.";
            Runnable timeout=()->{if(ticket==k.seq)k.abort("Scan ka time khatam hua.");};
            k.h.postDelayed(timeout,18000);
            try{
                ctl.takeScreenshot(Display.DEFAULT_DISPLAY,k.getMainExecutor(),new AccessibilityService.TakeScreenshotCallback(){
                    public void onFailure(int code){
                        k.h.removeCallbacks(timeout);
                        if(ticket==k.seq)k.finish(fail);
                    }
                    public void onSuccess(AccessibilityService.ScreenshotResult result){
                        try(HardwareBuffer buffer=result.getHardwareBuffer()){
                            if(!same(ctl,k,before,ticket)){onFailure(0);return;}
                            Bitmap hardware=Bitmap.wrapHardwareBuffer(buffer,result.getColorSpace());
                            if(hardware==null){onFailure(0);return;}
                            Bitmap copy;
                            try{copy=hardware.copy(Bitmap.Config.ARGB_8888,false);}finally{hardware.recycle();}
                            if(copy==null){onFailure(0);return;}
                            k.io.execute(()->{
                                String value;
                                try{value=recognize(k,copy);}
                                catch(Exception|LinkageError|OutOfMemoryError e){value=fail;}
                                finally{copy.recycle();}
                                final String answer=value;
                                k.h.post(()->{
                                    k.h.removeCallbacks(timeout);if(ticket!=k.seq)return;
                                    if(same(ctl,k,before,ticket))k.privateReply(answer);else k.abort("Screen badli. Scan cancel hua.");
                                });
                            });
                        }catch(RuntimeException|OutOfMemoryError ex){onFailure(0);}
                    }
                });
            }catch(RuntimeException e){k.h.removeCallbacks(timeout);k.finish(fail);}
        }
    }
    static synchronized String recognize(Kitty k,Bitmap image)throws Exception{
        File base=new File(k.getFilesDir(),"reader1"),data=new File(base,"tessdata");
        if(!data.isDirectory()&&!data.mkdirs())throw new IOException();
        for(String lang:new String[]{"eng","hin"}){
            String name=lang+".traineddata";File target=new File(data,name);
            if(target.isFile())continue;
            File temp=new File(data,name+".tmp");
            try(InputStream in=k.getAssets().open("tessdata/"+name);OutputStream out=new FileOutputStream(temp)){
                byte[] buf=new byte[16384];int n;
                while((n=in.read(buf))>0)out.write(buf,0,n);
            }
            if(!temp.renameTo(target))throw new IOException();
        }
        TessBaseAPI api=new TessBaseAPI();
        try{
            if(!api.init(base.getAbsolutePath()+"/","eng+hin"))throw new IOException();
            api.setPageSegMode(11);
            api.setImage(image);
            String read=api.getUTF8Text();
            if(read==null||read.isEmpty()||api.meanConfidence()<35)return "Screen ka text clear nahi hai.";
            if(Recall.sensitive(read))return "Private text mila. Scan rok diya.";
            return summarize(Arrays.asList(read.split("[\\r\\n]+")));
        }finally{api.recycle();}
    }
}
