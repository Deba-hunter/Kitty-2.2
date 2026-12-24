package in.kitty.talk;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.accessibility.*;
import java.util.*;

/** Bounded, command-driven operations only. Events are not recorded or processed. */
public final class ScreenControl extends AccessibilityService {
    private Kitty k;
    final VisibleSwitch switches=new VisibleSwitch();
    final VisibleChats chats=new VisibleChats();
    private String selectedName="",selectedPkg="";
    private int selectedWindow;
    private long selectedUntil;
    void selected(String name,Page p){
        selectedName=name;selectedPkg=p.pkg;selectedWindow=p.window;selectedUntil=android.os.SystemClock.elapsedRealtime()+90000;
    }
    void resetContext(){switches.clear();chats.reset();selectedName="";forgetDraft();}
    Page switchPage(){
        try{
            if(k==null||k.locked()||!k.pref("access"))return null;
            AccessibilityNodeInfo root=getRootInActiveWindow();
            if(root!=null&&str(root.getPackageName()).equals("com.android.settings"))return new Page(root,"settings");
            return visible();
        }catch(RuntimeException e){return null;}
    }
    Page visible(){
        if(k==null||k.locked()||!k.pref("access"))return null;
        AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null)return null;
        String pkg=str(root.getPackageName());
        if(DisplayReader.blocked(pkg))return null;
        String a=Apps.from(pkg);return new Page(root,a.isEmpty()?"other":a);
    }
    void describe(boolean scan){
        Page p=scan?visible():switchPage();
        if(!DisplayReader.allowed(p)){k.finish("Yeh screen private hai ya text available nahi hai.");return;}
        if(scan){DisplayReader.scan(this,k,p);return;}
        if(p.app.equals("whatsapp")){showChats(p);return;}
        k.privateReply(switches.describe(p)+k.local(DisplayReader.labels(p)));
    }
    void showChats(Page p){
        selectedName="";
        if(p.edit(false,false)!=null&&!p.chatName().isEmpty())selected(p.chatName(),p);
        k.privateReply(chats.describe(p,VisibleChats.rows(p)));
    }
    void announceChats(){
        resetContext();int[] tries={0};
        waitFor("whatsapp",16,"WhatsApp ki Chats tab kholo aur ‘naam batao’ bolo.",p->{
            if(p.privateField)return false;
            if(p.edit(false,false)==null&&VisibleChats.rows(p).isEmpty()&&++tries[0]<7)return false;
            showChats(p);return true;
        });
    }
    boolean onChatList(){
        try{Page p=page("whatsapp");return p!=null&&p.edit(false,false)==null;}catch(RuntimeException e){return false;}
    }
    boolean selectReply(String text,Commands command){
        if(!chats.offered()&&command.kind!=Commands.Kind.CHOOSE&&command.kind!=Commands.Kind.CHAT)return false;
        try{return chats.choose(this,k,page("whatsapp"),text,command);}
        catch(RuntimeException ex){k.finish("List badal gayi. Naam phir se bolo.");return true;}
    }
    void searchHere(String text){
        final boolean[] tapped={false};
        Page before=visible();
        if(!DisplayReader.allowed(before)){k.finish("App mein search available nahi hai.");return;}
        waitFor("",8,"Search box kholo aur phir bolo.",p->{
            if(!p.pkg.equals(before.pkg)||!DisplayReader.allowed(p)){k.finish("Screen badli. Search cancel hua.");return true;}
            AccessibilityNodeInfo box=p.edit(true,false);
            if(box==null){
                if(!tapped[0])tapped[0]=click(p.button(SEARCH,"search|search_button|search_bar|action_search"));
                return false;
            }
            if(!fill(box,text)){k.finish("Search box khali karo.");return true;}
            if(android.os.Build.VERSION.SDK_INT>=30&&box.refresh()&&text.equals(content(box))&&
                    box.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER))
                box.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.getId());
            k.finish("Search likh di.");return true;
        });
    }
    private Draft draft;
    void forgetDraft(){draft=null;}
    static final String SOCIAL="whatsapp|instagram|messenger|facebook";
    static final String EXTRA="telegram|keep|messages";
    static final String HEADER=".*(contact_name|conversation_title|conversation_name|action_bar_title|toolbar_title|thread_title|header_title|thread_name|title_view).*";
    static final String SEARCH="search|search here|search or start new chat|search messenger|search instagram|search facebook|खोजें|सर्च|खोज|ଖୋଜ|వెతకండి|தேடு|খুঁজুন|शोधा";
    static final String INBOX="direct|direct messages|messages|messenger|inbox|संदेश|मैसेज|मैसेजेस|মেসেজ";
    static final String COMMENTS="comment|comments|add a comment|write a comment|view comments|comment on post|कमेंट|टिप्पणी|କମେଣ୍ଟ|కామెంట్|கருத்து|মন্তব্য|মন্তব্য করুন";
    static final String LIKE="like|like post|like this post|like this video|पसंद करें|लाइक|ଲାଇକ|லைக்|লাইক|లైక్|आवडले";
    static final String SEND="send|send message|send now|send text message|send comment|post comment|post|भेजें|भेजो|पोस्ट करें|ପଠାଅ|ପଠାନ୍ତୁ|పంపు|அனுப்பு|পাঠান|पाठवा|મોકલો|ಕಳುಹಿಸು|അയയ്ക്കുക|ਭੇਜੋ";
    @Override protected void onServiceConnected(){k=(Kitty)getApplication();k.controls=this;if(k.ui!=null&&k.ui.tab==2)k.ui.page(2);else k.update();}
    @Override public void onDestroy(){if(k!=null&&k.controls==this){forgetDraft();k.controls=null;k.abort("Screen controls off.");}super.onDestroy();}
    @Override public void onAccessibilityEvent(AccessibilityEvent e){}
    @Override public void onInterrupt(){if(k!=null)k.abort("Rok diya.");}
    static String hint(AccessibilityNodeInfo n){return android.os.Build.VERSION.SDK_INT>=26?str(n.getHintText()):"";}
    static String str(CharSequence s){return s==null?"":s.toString().trim();}
    static String id(AccessibilityNodeInfo n){String v=str(n.getViewIdResourceName());return v.substring(v.lastIndexOf('/')+1);}
    static Rect rect(AccessibilityNodeInfo n){Rect r=new Rect();n.getBoundsInScreen(r);return r;}
    static boolean exposed(AccessibilityNodeInfo n){return n!=null&&n.isVisibleToUser()&&n.isEnabled()&&!n.isPassword();}
    static String title(AccessibilityNodeInfo n){return People.normalize(str(n.getContentDescription()).isEmpty()?str(n.getText()):str(n.getContentDescription()));}
    static boolean risky(AccessibilityNodeInfo n){
        int t=n.getInputType(), variation=t&4080;
        return n.isPassword()||(t&15)==2||(t&15)==3||variation==128||variation==144||variation==224||((t&15)==2&&variation==16)||
            (str(n.getContentDescription())+" "+id(n).replace('_',' ')+" "+hint(n)).toLowerCase(Locale.ROOT)
            .matches(".*(passcode|password|security code|\\botp\\b|one.time|\\bpin\\b|verification|credit card|debit card|upi|aadhaar|security|पासवर्ड|ओटीपी|पिन|log.?in|sign.?in|cvv|bank|payment|email address|username|phone number).*");
    }
    static final class Page {
        boolean privateField;
        final String app,pkg;final int window;
        final List<AccessibilityNodeInfo> nodes=new ArrayList<>();
        Page(AccessibilityNodeInfo root,String a){app=a;pkg=str(root.getPackageName());window=root.getWindowId();walk(root,0);}
        void walk(AccessibilityNodeInfo v,int depth){
            if(v!=null&&v.isPassword()&&v.isVisibleToUser())privateField=true;
            if(v==null||depth>28||nodes.size()>400||v.isPassword()||!pkg.equals(str(v.getPackageName())))return;
            nodes.add(v);
            for(int i=0;i<v.getChildCount()&&nodes.size()<=400;i++)walk(v.getChild(i),depth+1);
        }
        AccessibilityNodeInfo clickable(AccessibilityNodeInfo v){
            for(int i=0;i<5&&exposed(v)&&str(v.getPackageName()).equals(pkg);i++,v=v.getParent())if(v.isClickable())return v;
            return null;
        }
        AccessibilityNodeInfo button(String labels,String ids){
            AccessibilityNodeInfo found=null;
            for(AccessibilityNodeInfo v:nodes){
                if(!exposed(v)||v.isEditable()||v.isSelected()||v.isChecked())continue;
                String t=title(v);
                if(!t.matches(labels)&&!(t.isEmpty()&&id(v).matches(ids))&&
                    !(labels.equals(SEND)&&id(v).matches(ids)&&t.matches("send button|send message button|मैसेज भेजें|संदेश भेजें")))continue;
                // A message with a matching word must never masquerade as a button.
                String cls=str(v.getClassName());
                if(!v.isClickable()&&!cls.contains("Button")&&!cls.contains("Image")&&!id(v).matches(ids))continue;
                if(id(v).matches(".*(message_text|caption|username|comment_text).*"))continue;
                AccessibilityNodeInfo b=clickable(v);if(b==null||b.isChecked()||b.isSelected())continue;
                if(found!=null&&!found.equals(b))return null;found=b;
            }return found;
        }
        AccessibilityNodeInfo edit(boolean search,boolean comment){
            AccessibilityNodeInfo chosen=null;
            int count=0;
            for(AccessibilityNodeInfo v:nodes){
                if(!exposed(v)||!v.isEditable()||risky(v))continue;
                String info=(id(v)+" "+hint(v)+" "+str(v.getContentDescription())).toLowerCase(Locale.ROOT);
                boolean finding=info.matches(".*(search|query|खोज|सर्च|ଖୋଜ|தேடு|খুঁজ|शोध|వెతక).*")||(v.getInputType()&0xfff)==0xb1;
                if(search!=finding)continue;
                boolean discussion=info.matches(".*(comment|reply to post|कमेंट|टिप्पणी|মন্তব্য|କମେଣ୍ଟ|கருத்து|కామెంట్).*");
                boolean chat=info.matches(".*(entry|message|composer|compose|chat|reply|संदेश|मैसेज|লিখুন|বার্তা|సందేశం|ମେସେଜ|செய்தி|मेसेज).*");
                if(comment&&!discussion)continue;
                if(!search&&!comment&&!chat&&!discussion&&!v.isFocused())continue;
                chosen=v;count++;
            }return count==1?chosen:null;
        }
        AccessibilityNodeInfo compose(boolean comment){
            if(comment)return edit(false,true);
            AccessibilityNodeInfo focused=null;
            for(AccessibilityNodeInfo n:nodes){
                if(!n.isEditable()||!n.isFocused())continue;
                if(focused!=null||!exposed(n)||risky(n))return null;
                focused=n;
            }
            if(focused!=null)return focused;
            if(app.matches(EXTRA+"|google"))return null;
            return edit(false,false);
        }
        String chatName(){
            if(!app.matches("whatsapp|instagram|messenger"))return "";
            String name="";
            for(AccessibilityNodeInfo n:nodes){
                if(!exposed(n)||n.isEditable()||!id(n).matches(HEADER))continue;
                String candidate=str(n.getText());
                if(candidate.isEmpty()||candidate.length()>70||Recall.sensitive(candidate)||!verifiedHeader(candidate))continue;
                if(!name.isEmpty())return "";
                name=candidate;
            }
            return name;
        }
        AccessibilityNodeInfo person(String who,boolean header){
            String q=People.normalize(who); if(q.isEmpty())return null;
            AccessibilityNodeInfo found=null;
            for(AccessibilityNodeInfo v:nodes){
                if(!exposed(v)||v.isEditable()||!named(v,q))continue;
                if(header){if(rect(v).top<rect(nodes.get(0)).height()*0.26)return v;continue;}
                AccessibilityNodeInfo click=clickable(v);
                if(click==null)continue;
                if(found!=null&&!found.equals(click))return null;found=click;
            }return found;
        }
        static boolean named(AccessibilityNodeInfo n,String name){
            return title(n).equals(name)||People.normalize(str(n.getText())).equals(name);
        }
        boolean verifiedHeader(String who){
            String name=People.normalize(who);
            if(name.isEmpty()||!app.matches("whatsapp|instagram|messenger"))return false;
            Rect root=rect(nodes.get(0));
            int matches=0;
            for(AccessibilityNodeInfo n:nodes){
                if(!exposed(n)||n.isEditable()||!named(n,name))continue;
                if(!id(n).matches(HEADER))continue;
                if(rect(n).top>=root.top&&rect(n).bottom<=root.top+root.height()*.24)matches++;
            }
            return matches==1;
        }
        int signature(){
            int hash=31*window+pkg.hashCode(),limit=0;
            for(AccessibilityNodeInfo v:nodes){
                if(limit>=60)break;
                if(exposed(v)&&!v.isPassword()&&!v.isEditable()&&!str(v.getText()).isEmpty()){
                    hash=hash*31+str(v.getText()).hashCode();limit++;
                }
            }
            return hash;
        }
    }
    Page page(String app){
        if(k==null||k.locked()||!k.pref("access"))return null;
        AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null)return null;
        String a=Apps.from(str(root.getPackageName()));
        if(app.isEmpty()&&k.continuous()&&k.pref("extraTyping")&&!DisplayReader.blocked(str(root.getPackageName()))&&
                !a.matches(SOCIAL+"|youtube|google|"+EXTRA))return new Page(root,"other");
        if(!(a.matches(SOCIAL+"|youtube|google")||k.pref("extraTyping")&&a.matches(EXTRA))||(!app.isEmpty()&&!a.equals(app)))return null;
        return new Page(root,a);
    }
    String current(){
        if(k==null||k.locked()||!k.pref("access"))return "";
        try{
            AccessibilityNodeInfo root=getRootInActiveWindow();
            String a=root==null?"":Apps.from(str(root.getPackageName()));
            return a.matches(SOCIAL+"|youtube|ytmusic|google")||k.pref("extraTyping")&&a.matches(EXTRA)?a:"";
        }catch(RuntimeException stale){return "";}
    }
    static boolean click(AccessibilityNodeInfo n){try{return exposed(n)&&n.performAction(AccessibilityNodeInfo.ACTION_CLICK);}catch(RuntimeException stale){return false;}}
    static String content(AccessibilityNodeInfo e){
        if(e==null||android.os.Build.VERSION.SDK_INT>=26&&e.isShowingHintText())return "";
        return str(e.getText());
    }
    static boolean fill(AccessibilityNodeInfo e,String text){
        if(!exposed(e)||!e.isEditable()||!content(e).isEmpty()||risky(e)||text.isEmpty()||Recall.sensitive(text))return false;
        if(!e.isFocused())e.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
        Bundle b=new Bundle();b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,text);
        return e.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,b);
    }
    interface Attempt {boolean run(Page p);}
    void waitFor(String app,int tries,String failed,Attempt attempt){
        int seq=k.seq;
        k.h.postDelayed(()->{
            if(seq!=k.seq)return;
            if(k.controls!=this||k.locked()||!k.pref("access")){k.abort("Screen unavailable hai.");return;}
            try{Page p=page(app);if(p!=null&&attempt.run(p))return;}
            catch(RuntimeException ex){k.finish("Screen badal gayi. Dobara bolo.");return;}
            if(tries>1)waitFor(app,tries-1,failed,attempt);else k.finish(failed);
        },400);
    }
    void play(String query,boolean first){
        if(!first&&People.normalize(query).isEmpty()){k.finish("Gaane ka naam bolo.");return;}
        final String[] stable={""};final int[] ticks={0};final String alt=People.latin(query);
        k.status("YouTube par video dhoondh rahi hoon…");
        waitFor("youtube",24,"Video pakka nahi mila. YouTube mein video chuno ya ‘pehla video chalao’ bolo.",p->{
            ticks[0]++;
            if(YouTube.player(p)&&ticks[0]>=4&&k.music()&&YouTube.containsQuery(p,query)){k.mediaStarted();k.finish("");return true;}
            YouTube.Result pick=YouTube.best(p,query,first,alt);
            if(pick==null){stable[0]="";return false;}
            String key=p.window+" "+rect(pick.button)+" "+title(pick.button);
            if(!stable[0].equals(key)||ticks[0]<(pick.rank==1&&!first?5:2)){stable[0]=key;return false;}
            boolean hadMusic=k.music();
            if(!click(pick.button)){k.finish("YouTube mein video par tap karo.");return true;}
            k.mediaStarted();k.status("Video khul raha hai…");
            waitFor("youtube",14,"Play confirm nahi hua. YouTube mein Play check karo.",r->{
                if(!(k.music()&&(!hadMusic||YouTube.player(r))))return false;
                k.finish("");return true;
            });
            return true;
        });
    }
    void find(String app,String query,boolean inbox,String draft,boolean send){
        String fail="Search nahi mili. "+Apps.label(app)+" mein search khol kar phir bolo.";
        boolean[] clicked={false,false};
        waitFor(app,13,fail,p->{
            if(inbox&&app.equals("instagram")&&!clicked[0]){
                if(click(p.button(INBOX,".*(direct_inbox|action_bar_inbox|inbox_icon).*"))){clicked[0]=true;return false;}
            }
            AccessibilityNodeInfo e=p.edit(true,false);
            if(e==null){
                if(!clicked[1])clicked[1]=click(p.button(SEARCH,"search|menuitem_search|search_button|search_bar|action_search"));
                return false;
            }
            if(!People.normalize(content(e)).equals(People.normalize(query))&&!fill(e,query)){k.finish("Search field pehle khali karo.");return true;}
            if(!inbox){
                if(app.equals("whatsapp")&&k.continuous())announceChats();else k.finish("Search likh di.");
                return true;
            }
            waitFor(app,10,"Sahi profile khud select karo. Phir ‘likho’ bolo.",r->{
                if(!click(r.person(query,false)))return false;
                waitFor(app,10,"Chat ka naam verify nahi hua. Chat kholkar ‘likho’ bolo.",z->{
                    if(z.person(query,true)==null||z.edit(false,false)==null)return false;
                    if(draft.isEmpty())k.dictateTo(app,query);else type(app,draft,false,query,send);
                    return true;
                });return true;
            });return true;
        });
    }
    void type(String app,String text,boolean comment,String who,boolean send){
        forgetDraft();
        boolean[] clicked={false};
        waitFor(app,7,comment?"Comment box khol kar ‘likho’ bolo.":"Chat ka khali message box select karo.",p->{
            if(p.app.equals("other")){
                if(!DisplayReader.allowed(p)||comment||send||!who.isEmpty()){k.finish("Yahan typing available nahi hai.");return true;}
                AccessibilityNodeInfo e=p.compose(false);
                boolean ok=e!=null&&e.isFocused()&&fill(e,text);
                k.finish(ok?"Text likh diya.":"Ek khali text box select karo.");return true;
            }
            if(!p.app.matches(SOCIAL+"|youtube|google|"+EXTRA))return false;
            if(p.app.equals("whatsapp")&&!comment){
                if(p.chatName().isEmpty()||p.edit(false,false)==null||p.edit(true,false)!=null)return false;
                if(!selectedName.isEmpty()&&android.os.SystemClock.elapsedRealtime()<selectedUntil&&who.isEmpty()&&
                        (!p.pkg.equals(selectedPkg)||p.window!=selectedWindow||!p.verifiedHeader(selectedName))){
                    resetContext();k.finish("Chat badal gayi. Naam check karo. Kuch nahi likha.");return true;
                }
            }
            if(comment&&!p.app.matches(SOCIAL+"|youtube"))return false;
            if(!who.isEmpty()&&p.person(who,true)==null)return false;
            AccessibilityNodeInfo field=p.compose(comment);
            if(field==null){
                if(comment&&!clicked[0])clicked[0]=click(p.button(COMMENTS,"comment|comment_button|.*feed_button_comment"));
                return false;
            }
            if(!comment&&p.app.matches("whatsapp|messenger|instagram")&&field!=null&&!field.equals(p.edit(false,false)))return false;
            String name=who.isEmpty()?p.chatName():who;
            if(!fill(field,text)){k.finish("Draft ya protected field hai. Naya text jodne ke liye Kitty Voice keyboard use karo.");return true;}
            waitFor(p.app,4,"Draft check karo. Send nahi kiya.",r->{
                AccessibilityNodeInfo check=r.compose(comment);
                if(check==null||!id(check).equals(id(field))||!content(check).equals(text.trim()))return false;
                if(r.window!=p.window||!r.pkg.equals(p.pkg)||(!who.isEmpty()&&r.person(who,true)==null))return false;
                if(!name.isEmpty()&&!r.verifiedHeader(name))return false;
                if(comment||!r.app.matches(SOCIAL)||r.edit(false,false)==null){k.finish("Text likh diya. Check kar lo.");return true;}
                k.draft(r.app,text,name,send&&!comment);return true;
            });
            return true;
        });
    }
    void rememberDraft(String app,String body,String who){
        forgetDraft();
        Page p=page(app);
        if(p==null||who.isEmpty()||!p.verifiedHeader(who)||!body.equals(content(p.edit(false,false))))return;
        Draft remembered=new Draft(p.pkg,p.window,who,body,android.os.SystemClock.elapsedRealtime());
        draft=remembered;
        k.h.postDelayed(()->{if(draft==remembered)forgetDraft();},60000);
    }
    void commit(String app,boolean like,String expected,boolean explicit){
        commit(app,like,expected,explicit,"");
    }
    void commit(String app,boolean like,String expected,boolean explicit,String confirmedName){
        Page p=page(app);
        if(p==null||!p.app.matches(SOCIAL+"|youtube")){k.finish("Pehle supported app ka post ya chat kholo.");return;}
        AccessibilityNodeInfo edit=p.edit(false,false);
        String body=content(edit);
        if(!like&&(body.isEmpty()||(!expected.isEmpty()&&!expected.trim().equals(body))||Recall.sensitive(body))){
            k.finish("Draft badal gaya ya confirm nahi hua. Khud check karo.");return;
        }
        String labels=like?LIKE:SEND, ids=like?"like|like_button|row_feed_button_like":"send|send_button|send_message_button|comment_send_button";
        AccessibilityNodeInfo button=p.button(labels,ids);
        if(button==null){k.finish("Ek clear "+(like?"Like":"Send / Post")+" button nahi mila. Khud tap karo.");return;}
        Rect bounds=rect(button);int signature=p.signature();
        Draft known=like?null:draft;
        boolean verified=known!=null&&known.matches(p.pkg,p.window,body,p.verifiedHeader(known.name),android.os.SystemClock.elapsedRealtime());
        if(!like&&(known!=null||!expected.isEmpty())&&!verified){
            forgetDraft();k.finish("Chat ya draft badla hai. Khud check karo.");return;
        }
        boolean message=!like&&p.app.matches("whatsapp|instagram|messenger")&&
            id(edit).matches("entry|message_input|message_edit_text|row_thread_composer_edittext|composer_edit_text|text_input|compose_text|composer_input")&&
            (id(button).matches("send|send_button|send_message_button|row_thread_composer_button_send")||title(button).matches("send|send message|भेजें|ପଠାଅ"));
        boolean confirmed=!confirmedName.isEmpty()&&verified&&confirmedName.equals(known.name)&&
            p.app.equals("whatsapp")&&explicit&&message&&expected.equals(body);
        if(!confirmedName.isEmpty()&&!confirmed){forgetDraft();k.finish("Chat verify nahi hui. Send nahi kiya.");return;}
        boolean direct=Draft.canSend(confirmed,explicit,verified,message,!k.locked());
        if(!like&&p.app.equals("whatsapp")&&(!message||p.chatName().isEmpty()||p.edit(true,false)!=null)){
            forgetDraft();k.finish("Chat verify nahi hui. Send nahi kiya.");return;
        }
        if(!like)forgetDraft();
        String recipient=verified?known.name:p.chatName();
        String question=like?Apps.label(p.app)+" par ye post like karun?":Apps.label(p.app)+" par "+(!recipient.isEmpty()?recipient+" ko ":"")+"ye bhejun? “"+body+"”";
        Runnable apply=()->{
            Page now=page(p.app);
            AccessibilityNodeInfo next=now==null?null:now.button(labels,ids);
            if(next==null||(!like&&!recipient.isEmpty()&&!now.verifiedHeader(recipient))||!bounds.equals(rect(next))||signature!=now.signature()||!next.equals(button)||
                (direct&&(!known.matches(now.pkg,now.window,body,now.verifiedHeader(known.name),android.os.SystemClock.elapsedRealtime())))||
                (!like&&!content(now.edit(false,false)).equals(body))){
                k.finish("Screen ya draft badal gaya. Action cancel kiya.");return;
            }
            if(!click(next)){k.finish("Button kaam nahi kar raha. Khud tap karo.");return;}
            if(like){k.finish("Like button dabaya.");return;}
            waitFor(p.app,6,"Send dabaya. Chat mein check karo.",post->{
                AccessibilityNodeInfo box=post.edit(false,false);
                if(post.window!=p.window||!post.pkg.equals(p.pkg)||box==null||!content(box).isEmpty())return false;
                k.finish("Send dabaya.");return true;
            });
        };
        if(direct)apply.run();
        else if(k.ui==null&&(!k.voice||k.session==null||!k.ttsReady||k.pref("mute")))k.finish("Pehle check karo. Phir khud tap karo.");
        else if(!like&&message)k.askSend(question,apply);
        else k.ask(question,apply);
    }
    // Android can reject a global operation during an app transition. Never issue a
    // second accepted Back. Retry only a rejected request, on the same unlocked window.
    private String windowKey(){
        try{
            AccessibilityNodeInfo node=getRootInActiveWindow();
            return node==null?"":str(node.getPackageName())+"#"+node.getWindowId();
        }catch(RuntimeException stale){return "";}
    }
    boolean global(int op){
        if(k==null||k.locked()||k.controls!=this||!k.pref("access"))return false;
        try{return performGlobalAction(op);}catch(RuntimeException e){return false;}
    }
    private void navigate(int op){
        final String window=windowKey();
        if(global(op)){k.finish(k.voice&&!k.music()?"Theek hai.":"");return;}
        String failure="Navigation nahi hui. Setup mein Back test chalao.";
        if(window.isEmpty()){k.finish(failure);return;}
        final int ticket=k.seq;
        k.h.postDelayed(()->{
            if(ticket!=k.seq||k.controls!=this)return;
            if(k.locked()||!k.pref("access")||!window.equals(windowKey())){k.abort("Screen badli. Action cancel kiya.");return;}
            k.finish(global(op)?"":failure);
        },275);
    }
    void move(Commands.Kind action){
        if(k==null||k.locked()||!k.pref("access"))return;
        resetContext();
        if(action==Commands.Kind.BACK||action==Commands.Kind.HOME){
            navigate(action==Commands.Kind.BACK?GLOBAL_ACTION_BACK:GLOBAL_ACTION_HOME);return;
        }
        Page p=switchPage();if(!DisplayReader.allowed(p)){k.finish("Screen scroll nahi hui.");return;}
        boolean ok=false;
        ArrayList<AccessibilityNodeInfo> scroll=new ArrayList<>();
        for(AccessibilityNodeInfo v:p.nodes)if(exposed(v)&&v.isScrollable()&&!v.isEditable()&&!str(v.getClassName()).contains("HorizontalScroll"))scroll.add(v);
        Collections.sort(scroll,(x,y)->Integer.compare(rect(y).height(),rect(x).height()));
        boolean down=action==Commands.Kind.DOWN;
        for(AccessibilityNodeInfo v:scroll){
            if(v.performAction(down?AccessibilityNodeInfo.ACTION_SCROLL_FORWARD:AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)){ok=true;break;}
            if(android.os.Build.VERSION.SDK_INT>=23){
                AccessibilityNodeInfo.AccessibilityAction dir=down?AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_DOWN:AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_UP;
                if(v.getActionList().contains(dir)&&v.performAction(dir.getId())){ok=true;break;}
            }
        }
        if(ok&&p.app.equals("whatsapp")&&k.continuous()&&p.edit(false,false)==null){announceChats();return;}
        k.finish(ok?"":"Screen move nahi hui.");
    }
}
