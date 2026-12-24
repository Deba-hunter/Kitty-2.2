package in.kitty.talk;

import android.os.SystemClock;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.*;
import static in.kitty.talk.ScreenControl.*;
import static in.kitty.talk.Commands.Kind;

/** Only visible chat title widgets. Never use a preview, clock, or message bubble as a target. */
final class VisibleChats {
    static final String ROW="(?:conversations?_row_(?:contact_name|name|title)|contact_row_name|contact_name|chat_name|chat_title|conversation_name|conversation_title|contactpicker_row_name|conversation_contact_name|search_result_name)";
    static final class Row {
        final String name;final AccessibilityNodeInfo tap;final int top;
        Row(String name,AccessibilityNodeInfo tap,int y){this.name=name;this.tap=tap;top=y;}
    }
    static ArrayList<Row> rows(Page p){
        ArrayList<Row> rows=new ArrayList<>();
        if(p==null||!p.app.equals("whatsapp")||p.edit(false,false)!=null)return rows;
        for(AccessibilityNodeInfo n:p.nodes){
            if(!exposed(n)||n.isEditable()||!id(n).matches(ROW))continue;
            String name=str(n.getText());
            if(name.isEmpty())name=str(n.getContentDescription());
            if(name.isEmpty()||name.length()>56||name.contains("\n")||Recall.sensitive(name)||name.matches(".*\\d{5,}.*")||
                name.matches("(?iu)archived|whatsapp|new chat|locked chats|chats|channels|updates"))continue;
            AccessibilityNodeInfo tap=p.clickable(n);
            if(tap==null||tap.isCheckable()||tap.isSelected()||tap.isLongClickable()&&id(tap).contains("avatar"))continue;
            boolean seen=false;
            for(Row old:rows)if(old.tap.equals(tap)){seen=true;break;}
            if(!seen)rows.add(new Row(name,tap,rect(n).top));
        }
        Collections.sort(rows,(x,y)->Integer.compare(x.top,y.top));return rows;
    }
    private List<String> spoken=Collections.emptyList();
    private String pkg="";
    private int win;
    private long until;
    void reset(){spoken=Collections.emptyList();until=0;pkg="";}
    boolean offered(){return !spoken.isEmpty()&&SystemClock.elapsedRealtime()<until;}
    String describe(Page p,List<Row> rows){
        reset();
        String name=p.chatName();
        if(p.edit(false,false)!=null)return name.isEmpty()?"WhatsApp chat khuli hai. Ab kya karun?":name+" ki chat khuli hai. Kya likhun?";
        if(rows.isEmpty())return "WhatsApp khula hai. Chat ke naam clear nahi hain. Kiska inbox kholun?";
        List<String> list=new ArrayList<>();
        int len=0;
        for(Row r:rows){
            if(list.size()>=10||len+r.name.length()>185)break;
            list.add(r.name);len+=r.name.length()+3;
        }
        spoken=list;pkg=p.pkg;win=p.window;until=SystemClock.elapsedRealtime()+75000;
        return "Mujhe "+Languages.join(", ",list)+" dikh rahe hain. Kiski chat kholun?";
    }
    static int index(String q){
        String[] numbers={"1|first|one|ek|pehla|pahla|pehli|पहला|पहली|एक","2|two|second|dusra|dusri|doosra|doosri|दूसरा|दूसरी|दो","3|third|three|teesra|teesri|tisra|तीसरा|तीसरी|तीन","4|four|fourth|chautha|चौथा|चार","5|five|fifth|panchva|पांच|पाँच","6|six|छह","7|seven|सात","8|eight|आठ","9|nine|नौ","10|ten|दस"};
        for(int i=0;i<numbers.length;i++)if(q.matches(numbers[i]))return i;
        return -1;
    }
    // Recognise a reply to the last list only while the list is still visible.
    boolean choose(ScreenControl ctl,Kitty k,Page p,String input,Commands c){
        if(p==null||!p.app.equals("whatsapp")||p.edit(false,false)!=null)return false;
        boolean select=c.kind==Kind.CHOOSE;
        boolean named=c.kind==Kind.CHAT&&c.app.equals("whatsapp")&&!c.who.isEmpty()&&c.text.isEmpty()&&!c.explicitSend;
        if(!select&&!named&&!offered())return false;
        if(!select&&!named&&c.kind!=Kind.OPEN&&c.kind!=Kind.NONE&&c.kind!=Kind.CALL&&c.kind!=Kind.QUERY)return false;
        if(c.kind==Kind.CALL||c.kind==Kind.OPEN&&c.app.matches(Commands.APPS+"|ytmusic"))return false;
        String raw=named?c.who:c.kind==Kind.OPEN?c.app:input;
        String q=People.normalize(raw).replaceFirst("^(?:number|नंबर|no) ","").replaceFirst(" (?:ka|ke|ki|का|के|की|wala|wali|वाला|वाली)(?: .*)?$","");
        int idx=index(q);boolean ordinal=idx>=0;
        if(!select&&!named&&!ordinal&&!offered())return false;
        List<Row> list=rows(p);
        if(select||ordinal){
            boolean same=offered()&&p.window==win&&pkg.equals(p.pkg)&&spoken.size()<=list.size();
            for(int i=0;same&&i<spoken.size();i++)same=spoken.get(i).equals(list.get(i).name);
            if(!same){k.privateReply(describe(p,list));return true;}
            if(select){
                if(list.size()!=1){k.finish("Kiska inbox? Naam ya number bolo.");return true;}
                idx=0;
            }
            if(idx>=spoken.size()){k.finish("List mein itne naam nahi hain. Naam bolo.");return true;}
        }else{
            if(q.isEmpty())return false;
            String lat=People.latin(q);
            int best=0;
            for(int i=0;i<list.size();i++){
                String name=People.normalize(list.get(i).name);
                int rank=name.equals(q)?4:People.familiar(name).equals(People.familiar(q))?3:
                    name.startsWith(q+" ")?2:!lat.equals(q)&&(lat.equals(name)||lat.equals(name+"a")||lat.equals(name.replaceAll("aa","a")))?1:0;
                if(rank>best){best=rank;idx=i;}
                else if(rank!=0&&rank==best)idx=-2;
            }
            if(idx==-2){k.finish("Ek se zyada naam mile. List ka number bolo.");return true;}
            if(idx<0)return false;
            // Prefer the owner's address book for approximate names. A partial visible row alone
            // must never override an exact saved name elsewhere.
            if(best<4&&k.allowed(android.Manifest.permission.READ_CONTACTS)){
                Commands choice=Commands.of(Kind.CHAT,"whatsapp",raw,"").copyHints(c);
                k.resolve(choice);return true;
            }
        }
        Row chosen=list.get(idx);String name=chosen.name;
        reset();ctl.forgetDraft();
        if(!click(chosen.tap)){k.finish("Chat nahi khuli. Phir se naam bolo.");return true;}
        ctl.waitFor("whatsapp",14,"Chat ka naam verify nahi hua. Message nahi likha.",r->{
            if(!r.pkg.equals(p.pkg)||!r.verifiedHeader(name)||r.edit(false,false)==null)return false;
            ctl.selected(name,r);
            if(k.continuous()&&k.voice)k.dictateTo("whatsapp",name);
            else k.finish(name+" ki chat khuli hai. Kya likhun?");
            return true;
        });return true;
    }
}
