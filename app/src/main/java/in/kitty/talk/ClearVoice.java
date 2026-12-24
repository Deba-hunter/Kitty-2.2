package in.kitty.talk;

import android.speech.tts.*;
import java.util.*;

/** Select an installed offline voice and use normal Hindi spelling for common prompts. */
final class ClearVoice {
    static Locale locale(Kitty k){
        String use=k.lang().equals("auto")?(k.detected.isEmpty()?"hi":k.detected):k.lang();
        return Locale.forLanguageTag(Languages.tag(use));
    }
    static List<Voice> options(TextToSpeech t,Locale l){
        List<Voice> result=new ArrayList<>();
        try{
            Set<Voice> voices=t.getVoices();
            if(voices!=null)for(Voice v:voices){
                if(v==null||v.isNetworkConnectionRequired()||!v.getLocale().getLanguage().equals(l.getLanguage()))continue;
                if(v.getFeatures()!=null&&v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED))continue;
                result.add(v);
            }
            Collections.sort(result,(a,b)->{
                int x=score(a,l),y=score(b,l);
                return x==y?a.getName().compareTo(b.getName()):Integer.compare(y,x);
            });
        }catch(RuntimeException ignored){}
        return result;
    }
    static int score(Voice v,Locale l){
        return (v.getLocale().getCountry().equals(l.getCountry())?1000:0)+v.getQuality()-v.getLatency()/8;
    }
    static String prepare(Kitty k,String text,boolean literal){
        TextToSpeech t=k.tts;
        Locale l=locale(k);
        if(t.setLanguage(l)<0){l=Locale.forLanguageTag("en-IN");t.setLanguage(l);}
        List<Voice> list=options(t,l);
        if(!list.isEmpty()){
            String pref=k.vault.prefs.getString("voice_"+l.toLanguageTag(),"");
            Voice best=list.get(0);
            for(Voice v:list)if(v.getName().equals(pref))best=v;
            t.setVoice(best);
        }
        t.setSpeechRate(k.pref("slow")?.83f:.94f);
        t.setPitch(1.0f);
        if(literal)return text;
        return l.getLanguage().equals("hi")?hindi(text):text;
    }
    static int clip(String text){
        switch(text){
            case "बोलो ना।":return R.raw.voice_bolo;
            case "नमस्ते, मैं किटी हूँ। आज कौन सा गाना सुनना है?":return R.raw.voice_hello;
            case "कौन सा गाना सुनना है?":return R.raw.voice_song;
            case "क्या लिखूँ?":return R.raw.voice_write;
            case "क्या सर्च करूँ?":return R.raw.voice_search;
            case "किसको?":return R.raw.voice_who;
            case "अब क्या करूँ?":return R.raw.voice_nextstep;
            case "पक्का भेजूँ? हाँ या नहीं बोलो।":return R.raw.voice_confirm;
            case "किसका इनबॉक्स? नाम या नंबर बोलो।":return R.raw.voice_choose;
            case "लिख दिया।":return R.raw.voice_typed;
            case "भेजने का बटन दबाया।":return R.raw.voice_done;
            case "रद्द कर दिया।":return R.raw.voice_cancel;
            case "मैसेज नहीं भेजा।":return R.raw.voice_nosend;
            case "सर्च लिख दी।":return R.raw.voice_searched;
            case "याद रख लिया।":return R.raw.voice_saved;
            case "मुझे सही नाम नहीं मिला। पूरा नाम बोलो।":return R.raw.voice_unknown;
            case "मैं बढ़िया हूँ! तुम कैसे हो?":return R.raw.voice_fine;
            case "कभी भी! और कुछ पूछना है?":return R.raw.voice_thanks;
            case "तुम्हारी बात सुन रही हूँ। आज का दिन कैसा रहा?":return R.raw.voice_listen;
            case "मैं किटी हूँ, तुम्हारी वॉइस असिस्टेंट। बोलो ना।":return R.raw.voice_name;
            case "एक से ज़्यादा नाम मिले। लिस्ट का नंबर बोलो।":return R.raw.voice_other;
            case "चैट खुल गई। क्या लिखूँ?":return R.raw.voice_ready;
            case "चैट बदल गई। नाम चेक करो। कुछ नहीं लिखा।":return R.raw.voice_changed;
            default:return 0;
        }
    }
    static String hindi(String s){
        if(s.startsWith("Kaunsa number? "))return s.replaceFirst("Kaunsa number[?] ","कौन सा नंबर? ").replace("Ya poora naam bolo.","या पूरा नाम बोलो।");
        if(s.endsWith(". Kya yahi contact hai?"))return s.replace(". Kya yahi contact hai?", "। क्या यही नंबर है?");
        if(s.endsWith(" ko SIM call karun?"))return s.replace(" ko SIM call karun?", " को कॉल करूँ?");
        if(s.endsWith(" ki chat khuli hai. Kya likhun?"))return s.replace(" ki chat khuli hai. Kya likhun?"," की चैट खुल गई। क्या लिखूँ?");
        if(s.matches("Battery [0-9]{1,3}%"))return "बैटरी "+s.substring(8,s.length()-1)+" प्रतिशत है।";
        if(s.startsWith("Tumhara naam ")&&s.endsWith(" hai."))return "तुम्हारा नाम "+s.substring(13,s.length()-5)+" है।";
        if(s.endsWith(" khol rahi hoon. Ab kya karun?"))return s.replace(" khol rahi hoon. Ab kya karun?", " खोल रही हूँ। अब क्या करूँ?");
        if(s.startsWith("Hi ")&&s.endsWith("! Is chat mein tumhara naam yaad rakhungi."))return s.replace("! Is chat mein tumhara naam yaad rakhungi.","। मैं इस चैट में तुम्हारा नाम याद रखूँगी।");
        switch(s){
            case "Yaad rakh liya.":return "याद रख लिया।";
            case "Main badhiya hoon! Tum kaise ho?":return "मैं बढ़िया हूँ! तुम कैसे हो?";
            case "Kabhi bhi! Aur kuch poochhna hai?":return "कभी भी! और कुछ पूछना है?";
            case "Tumhari baat sun rahi hoon. Aaj ka din kaisa raha?":return "तुम्हारी बात सुन रही हूँ। आज का दिन कैसा रहा?";
            case "Main Kitty hoon, tumhari voice assistant. Bolo na!":return "मैं किटी हूँ, तुम्हारी वॉइस असिस्टेंट। बोलो ना।";
            case "Ek se zyada naam mile. List ka number bolo.":return "एक से ज़्यादा नाम मिले। लिस्ट का नंबर बोलो।";
            case "Ye naam nahi mila. Poora naam ya list ka number bolo.":return "मुझे सही नाम नहीं मिला। पूरा नाम बोलो।";
            case "Chat badal gayi. Naam check karo. Kuch nahi likha.":return "चैट बदल गई। नाम चेक करो। कुछ नहीं लिखा।";
        }
        String nativePhrase=OfflineReplies.hindi(s);if(!nativePhrase.equals(s))return nativePhrase;
        // Never rewrite arbitrary dictated message content.
        int start=s.indexOf("“"),end=s.lastIndexOf("”");
        if(start>=0&&end>start&&s.contains("bhejun?")){
            String prefix=s.substring(0,start).replace(" par "," पर ").replace(" ko ye bhejun?"," को ये भेजूँ?").replace("ye bhejun?","ये भेजूँ?");
            return prefix+" "+s.substring(start+1,end);
        }
        if(s.startsWith("Mujhe ")&&s.endsWith(" dikh rahe hain. Kiski chat kholun?"))
            return "मुझे "+s.substring(6,s.indexOf(" dikh rahe hain."))+" दिख रहे हैं। किसकी चैट खोलूँ?";
        if(s.startsWith("Screen par ye dikh raha hai."))return s.replaceFirst("Screen par ye dikh raha hai[.]","स्क्रीन पर ये दिख रहा है।");
        if(s.startsWith("Kaunsa switch? "))return s.replace("Kaunsa switch?", "कौन सा स्विच?");
        if(s.endsWith(" on hai.")||s.endsWith(" off hai."))return s.replace(" pehle se "," पहले से ").replace(" on hai."," चालू है।").replace(" off hai."," बंद है।");
        if(s.equals("Screen move nahi hui.")||s.equals("Screen scroll nahi hui."))return "यहाँ स्क्रॉल नहीं हुआ।";
        if(s.equals("Koi supported switch nahi mila."))return "ऐसा कोई स्विच नहीं मिला।";
        if(s.equals("Yeh screen private hai ya text available nahi hai."))return "मैं इस स्क्रीन को नहीं पढ़ सकती।";
        return s.replace("Bolo na","बोलो ना").replace("Kya likhun?","क्या लिखूँ?").replace("Kya search karun?","क्या सर्च करूँ?")
            .replace("Kaunsa gaana sunna hai?","कौन सा गाना सुनना है?").replace("Kisko?","किसको?")
            .replace(" ki chat khuli hai."," की चैट खुली है।").replace(" khol rahi hoon."," खोल रही हूँ।")
            .replace("Ab kya karun?","अब क्या करूँ?").replace("Send dabaya.","भेजने का बटन दबाया।")
            .replace("Pakka bhejun? Haan ya nahi bolo.","पक्का भेजूँ? हाँ या नहीं बोलो।")
            .replace("Kiska inbox? Naam ya number bolo.","किसका इनबॉक्स? नाम या नंबर बोलो।")
            .replace("Text likh diya.","लिख दिया।").replace("Cancel kiya.","रद्द कर दिया।")
            .replace("Search likh di.","सर्च लिख दी।").replace("Send cancel kiya.","मैसेज नहीं भेजा।");
    }
}
