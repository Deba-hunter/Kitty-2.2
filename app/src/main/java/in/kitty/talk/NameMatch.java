package in.kitty.talk;

import java.util.*;
import java.text.Normalizer;

/** Local ranking only. This class never selects a phone number or triggers an action. */
final class NameMatch {
    static final int NONE=1000;
    static String fold(String name){
        if(name==null)return "";
        String n=Normalizer.normalize(name,Normalizer.Form.NFD).toLowerCase(Locale.ROOT);
        return n.replaceAll("\\p{M}+", "").replaceAll("[^a-z0-9]+"," ").trim();
    }
    // Broad equivalences are for suggesting a name, never verifying a WhatsApp header.
    static String sound(String n){
        return n.replace("ph","f").replace("sh","s").replace("chh","ch")
            .replace("kh","k").replace("th","t").replace("dh","d").replace("bh","b")
            .replace("gh","g").replace("jh","j").replace("zh","j")
            .replace("ee","i").replace("oo","u").replace("iy","i")
            .replace('w','b').replace('v','b').replace('z','j').replace('y','i')
            .replaceAll("([a-z])\\1+","$1").replaceFirst("(?<=[bcdfgjklmnpqrstvxz])a$","");
    }
    // Small bounded edit distance, adjacent transposition included.
    static int distance(String x,String y,int max){
        if(Math.abs(x.length()-y.length())>max)return max+1;
        int n=y.length();int[] past=new int[n+1],prev=new int[n+1],now=new int[n+1];
        for(int j=0;j<=n;j++)prev[j]=j;
        for(int i=1;i<=x.length();i++){
            now[0]=i;int min=i;
            for(int j=1;j<=n;j++){
                int d=x.charAt(i-1)==y.charAt(j-1)?0:1;
                now[j]=Math.min(Math.min(prev[j]+1,now[j-1]+1),prev[j-1]+d);
                if(i>1&&j>1&&x.charAt(i-1)==y.charAt(j-2)&&x.charAt(i-2)==y.charAt(j-1))
                    now[j]=Math.min(now[j],past[j-2]+1);
                min=Math.min(min,now[j]);
            }
            if(min>max)return max+1;
            int[] t=past;past=prev;prev=now;now=t;
        }
        return prev[n];
    }
    static final class Key {
        final String raw,latin,joined,phonetic;
        final String[] parts;
        Key(String original,String transliterated){
            raw=original;latin=fold(transliterated);
            joined=latin.replace(" ","");
            phonetic=sound(joined);
            parts=latin.split(" ");
        }
    }
    // Low scores rank first. Keep additional words (especially surnames) significant.
    static int rank(Key q,Key c){
        if(q.raw.isEmpty()||c.raw.isEmpty())return NONE;
        if(q.raw.equals(c.raw))return 0;
        if(q.joined.isEmpty()||c.joined.isEmpty())return NONE;
        if(q.latin.equals(c.latin)||q.joined.equals(c.joined))return 3;
        if(q.joined.length()<2||q.joined.length()>55)return NONE;
        if((" "+c.latin+" ").contains(" "+q.latin+" "))return c.latin.startsWith(q.latin+" ")?10:14;
        if(q.joined.matches(".*[0-9].*"))return NONE;
        int best=compare(q.joined,q.phonetic,c.joined,c.phonetic);
        if(c.parts.length>1){
            int size=q.parts.length;
            if(size>c.parts.length)return best;
            for(int i=0;i+size<=c.parts.length;i++){
                StringBuilder b=new StringBuilder();
                for(int j=0;j<size;j++)b.append(c.parts[i+j]);
                String t=b.toString();
                if(q.joined.equals(t))return i==0?10:14;
                best=Math.min(best,compare(q.joined,q.phonetic,t,sound(t))+(i==0?5:8));
            }
        }
        return best;
    }
    private static int compare(String a,String sa,String b,String sb){
        if(a.length()<3||b.length()<3||b.matches(".*[0-9].*"))return NONE;
        if(sa.equals(sb)&&sa.length()>=2)return 16;
        if(sa.isEmpty()||sb.isEmpty()||sa.charAt(0)!=sb.charAt(0))return NONE;
        if(Math.abs(sa.length()-sb.length())>2)return NONE;
        int shorter=Math.min(a.length(),b.length()),longer=Math.max(a.length(),b.length());
        if(shorter<3||longer<4)return NONE;
        int cap=shorter>=7?2:1;
        int d=distance(sa,sb,cap);
        if(d<=cap&&(shorter>=4||Math.abs(a.length()-b.length())==1))return 24+5*d;
        if(shorter>=5){
            String ca=sa.replaceAll("[aeiou]",""),cb=sb.replaceAll("[aeiou]","");
            if(ca.length()>=3&&ca.equals(cb))return 35;
        }
        return NONE;
    }
}
