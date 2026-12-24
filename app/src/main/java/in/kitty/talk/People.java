package in.kitty.talk;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.provider.ContactsContract.CommonDataKinds.Phone;
import android.telephony.PhoneNumberUtils;
import android.os.Build;
import java.text.Normalizer;
import java.util.*;

final class People {
    final String name,number;
    People(String n,String p){name=n;number=p;}
    static boolean allowed(String x){return x.matches("\\+?[0-9]{7,15}");}
    static String safeNumber(String x) {
        String n=PhoneNumberUtils.normalizeNumber(x);
        if(!x.matches("[+\\p{Nd} .()\\-]+")||!allowed(n))return "";
        return n;
    }
    String whatsapp(){String n=number.replaceFirst("^0(?=\\d{10}$)","");return n.startsWith("+")?n.substring(1):n.length()==10?"91"+n:n;}
    String tail(){return number.substring(Math.max(0,number.length()-4));}
    static String normalize(String n){
        return Normalizer.normalize(n,Normalizer.Form.NFC).toLowerCase(Locale.ROOT)
            .replaceAll("[^\\p{L}\\p{M}\\p{N}]+"," ").trim();
    }
    static String clean(String name){
        if(name==null)return "";
        String x=name.replaceAll("[^\\p{L}\\p{M}\\p{N} ._-]"," ").replaceAll("\\s+"," ").trim();
        return x.length()>50?x.substring(0,50):x;
    }
    static String lookup(Context c,String phone){
        if(phone==null||phone.isEmpty())return "";
        Uri u=Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI,Uri.encode(phone));
        try(Cursor cur=c.getContentResolver().query(u,new String[]{ContactsContract.PhoneLookup.DISPLAY_NAME},null,null,null)){
            if(cur!=null&&cur.moveToFirst())return clean(cur.getString(0));
        }catch(RuntimeException ignored){}return "";
    }
    static String familiar(String name){
        switch(normalize(name)){
            case "पापा":case "ପାପା":case "পাপা":case "પાપા":case "ਪਾਪਾ":return "papa";
            case "मम्मी":case "ମମି":case "ମମ୍ମି":return "mummy";
            case "माँ":case "मां":case "ମା":case "মা":return "maa";
            case "ବାପା":return "bapa";
            default:return normalize(name);
        }
    }
    private static final class Icu {
        static final ThreadLocal<android.icu.text.Transliterator> local=new ThreadLocal<>();
        static String asLatin(String name){
            android.icu.text.Transliterator t=local.get();
            if(t==null){
                t=android.icu.text.Transliterator.getInstance("Any-Latin; Latin-ASCII");
                local.set(t);
            }
            return t.transliterate(name);
        }
    }
    static String latin(String name){
        if(Build.VERSION.SDK_INT>=29&&name.matches(".*[^\\x00-\\x7F].*")){
            try{return normalize(Icu.asLatin(name));}catch(RuntimeException|LinkageError ignored){}
        }
        return normalize(name);
    }
    static NameMatch.Key key(String name){
        String raw=normalize(name);
        return new NameMatch.Key(raw,latin(familiar(raw)));
    }
    static final class Ranked {
        final People who;final int rank;
        Ranked(People who,int rank){this.who=who;this.rank=rank;}
    }
    static final class Matches {
        final List<NameMatch.Key> keys=new ArrayList<>();
        final Map<String,Ranked> best=new LinkedHashMap<>();
        Matches(String query,List<String> variants){
            keys.add(key(query));
            for(String alt:variants){
                if(keys.size()>=5)break;
                if(!alt.isEmpty()&&alt.length()<=60&&safeNumber(alt).isEmpty())keys.add(key(alt));
            }
        }
        void add(People contact){
            if(!allowed(contact.number))return;
            NameMatch.Key candidate=key(contact.name);
            int score=NameMatch.NONE;
            for(int i=0;i<keys.size();i++){
                int value=NameMatch.rank(keys.get(i),candidate);
                if(i>0)value+=8+i;
                score=Math.min(score,value);
            }
            if(score>=NameMatch.NONE)return;
            String id=contact.whatsapp();
            Ranked prior=best.get(id);
            if(prior==null||score<prior.rank)best.put(id,new Ranked(contact,score));
        }
        List<People> results(){
            List<Ranked> ordered=new ArrayList<>(best.values());
            Collections.sort(ordered,(a,b)->Integer.compare(a.rank,b.rank));
            List<People> hits=new ArrayList<>();
            if(ordered.isEmpty())return hits;
            int first=ordered.get(0).rank;
            int limit=first==0?0:first+12;
            for(Ranked r:ordered){
                if(r.rank>limit)break;
                hits.add(r.who);
            }
            return hits;
        }
    }
    static List<People> find(Context c,String query){
        return find(c,query,Collections.emptyList());
    }
    static List<People> find(Context c,String query,List<String> variants){
        String number=safeNumber(query);
        if(!number.isEmpty())return Collections.singletonList(new People(number,number));
        if(normalize(query).isEmpty()||query.length()>65||query.matches(".*[0-9]{5,}.*"))return Collections.emptyList();
        Matches matches=new Matches(query,variants);
        try(Cursor cur=c.getContentResolver().query(Phone.CONTENT_URI,new String[]{Phone.DISPLAY_NAME,Phone.NUMBER,Phone.NORMALIZED_NUMBER},null,null,Phone.DISPLAY_NAME+" ASC")){
            while(cur!=null&&cur.moveToNext()){
                String name=clean(cur.getString(0));
                String raw=cur.getString(1);
                if(name.isEmpty()||raw==null)continue;
                String num=safeNumber(raw);if(num.isEmpty())continue;
                String intl=cur.getString(2);
                if(intl!=null&&allowed(intl)&&intl.startsWith("+"))num=intl;
                matches.add(new People(name,num));
            }
        }
        return matches.results();
    }
}
