package in.kitty.talk;

import android.graphics.Rect;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.*;
import static in.kitty.talk.ScreenControl.*;

/** Narrow, labelled, reversible display and playback preferences. Never click a dialog. */
final class VisibleSwitch {
    private String last="";
    private long expires;
    static String option(String s){
        String label=People.normalize(s).replaceFirst(" (?:switch|toggle)? ?(?:on|off|enabled|disabled|चालू|बंद)$","").trim();
        if(label.matches("dark mode|dark theme|डार्क मोड|डार्क थीम|night mode|ନାଇଟ ମୋଡ"))return "Dark mode";
        if(label.matches("autoplay|auto play|ऑटोप्ले|ऑटो प्ले|ଅଟୋ ପ୍ଲେ"))return "Autoplay";
        if(label.matches("captions|subtitles|closed captions|कैप्शन|सबटाइटल|उपशीर्षक"))return "Captions";
        if(label.matches("repeat|repeat song|रिपीट"))return "Repeat";
        if(label.matches("shuffle|शफल"))return "Shuffle";
        if(label.matches("auto rotate|auto rotate screen|auto rotation|ऑटो रोटेट"))return "Auto rotate";
        if(label.matches("reading mode|रीडिंग मोड"))return "Reading mode";
        if(label.matches("night light|नाइट लाइट"))return "Night light";
        if(label.matches("sound|sounds|साउंड|आवाज|आवाज़"))return "Sound";
        return "";
    }
    static String label(AccessibilityNodeInfo n){
        String name=option(str(n.getText()));
        if(name.isEmpty())name=option(str(n.getContentDescription()));
        return name;
    }
    static Map<String,AccessibilityNodeInfo> controls(Page p){
        Map<String,AccessibilityNodeInfo> map=new LinkedHashMap<>();
        for(AccessibilityNodeInfo n:p.nodes){
            if(!exposed(n)||!n.isCheckable()||!n.isClickable()||risky(n)||
               !str(n.getClassName()).matches(".*(Switch|SwitchCompat|ToggleButton|SwitchMaterial|MaterialSwitch)"))continue;
            String name=label(n);
            if(name.isEmpty()){
                AccessibilityNodeInfo parent=n.getParent();
                if(parent==null||parent.getChildCount()>4||parent.isScrollable())continue;
                int count=0;
                for(int i=0;i<parent.getChildCount();i++){
                    AccessibilityNodeInfo sibling=parent.getChild(i);
                    if(!exposed(sibling))continue;
                    if(sibling.isCheckable())count++;
                    else if(!sibling.isEditable()&&!str(sibling.getText()).isEmpty()){
                        if(!name.isEmpty()){name="";break;}name=label(sibling);
                    }
                }
                if(count!=1)continue;
            }
            if(!name.isEmpty())map.put(name,map.containsKey(name)?null:n);
        }
        return map;
    }
    static String stamp(Page p,String key,AccessibilityNodeInfo n){
        return p.pkg+"#"+p.window+"#"+key+"#"+rect(n)+"#"+n.isChecked();
    }
    void clear(){last="";expires=0;}
    String describe(Page p){
        clear();Map<String,AccessibilityNodeInfo> choices=controls(p);
        List<String> names=new ArrayList<>();
        for(Map.Entry<String,AccessibilityNodeInfo> entry:choices.entrySet()){
            AccessibilityNodeInfo n=entry.getValue();if(n==null)continue;
            names.add(entry.getKey()+(n.isChecked()?" on":" off"));
            if(choices.size()==1){last=stamp(p,entry.getKey(),n);expires=SystemClock.elapsedRealtime()+30000;}
        }
        return names.isEmpty()?"":Languages.join(", ",names)+". ";
    }
    void change(Kitty k,ScreenControl service,Page p,String text,boolean on){
        if(!DisplayReader.allowed(p)){clear();k.finish("Is screen par switch nahi badal sakti.");return;}
        Map<String,AccessibilityNodeInfo> choices=controls(p);
        String key=option(text);
        if(text.isEmpty()){
            if(choices.size()!=1){
                clear();
                if(choices.size()>1){
                    String ask="Kaunsa switch? "+Languages.join(", ",new ArrayList<>(choices.keySet()));
                    Map<String,String> seen=new HashMap<>();
                    for(Map.Entry<String,AccessibilityNodeInfo> e:choices.entrySet())
                        if(e.getValue()!=null)seen.put(e.getKey(),stamp(p,e.getKey(),e.getValue()));
                    long deadline=SystemClock.elapsedRealtime()+30000;
                    k.waitReply(ask,false,false,reply->{
                        String name=option(reply);
                        Page fresh=service.switchPage();
                        AccessibilityNodeInfo candidate=DisplayReader.allowed(fresh)?controls(fresh).get(name):null;
                        if(candidate==null||SystemClock.elapsedRealtime()>deadline||!stamp(fresh,name,candidate).equals(seen.get(name))){
                            k.finish("Switch confirm nahi hua.");return;
                        }
                        change(k,service,fresh,name,on);
                    });
                }else k.finish("Koi supported switch nahi mila.");
                return;
            }
            key=choices.keySet().iterator().next();
        }
        AccessibilityNodeInfo n=choices.get(key);
        if(n==null||key.isEmpty()){clear();k.finish("Switch ka naam clear nahi hai. Kuch nahi badla.");return;}
        if(text.isEmpty()&&(SystemClock.elapsedRealtime()>expires||!last.equals(stamp(p,key,n)))){
            describe(p);k.finish(key+(n.isChecked()?" on hai.":" off hai.")+" Naam ke saath bolo.");return;
        }
        clear();final String target=key;
        if(n.isChecked()==on){k.finish(key+(on?" pehle se on hai.":" pehle se off hai."));return;}
        if(!click(n)){k.finish("Switch par tap nahi hua.");return;}
        final int ticket=k.seq;
        k.h.postDelayed(()->{
            if(k.seq!=ticket||k.locked()||k.controls!=service)return;
            Page now=service.switchPage();
            AccessibilityNodeInfo check=DisplayReader.allowed(now)&&p.pkg.equals(now.pkg)&&p.window==now.window?controls(now).get(target):null;
            if(check!=null&&check.isChecked()==on)k.finish(target+(on?" on hai.":" off hai."));
            else k.finish("Ek baar tap kiya. Switch check karo.");
        },650);
    }
}
