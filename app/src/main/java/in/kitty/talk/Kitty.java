package in.kitty.talk;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.media.AudioManager;
import android.view.KeyEvent;
import android.os.*;
import android.speech.tts.*;
import android.widget.Toast;
import java.util.*;
import java.util.concurrent.*;
import static android.Manifest.permission.*;
import static in.kitty.talk.Commands.Kind;

/** Single main-thread coordinator. Sequence ids invalidate stale audio, UI and network callbacks. */
public final class Kitty extends Application {
    final Handler h=new Handler(Looper.getMainLooper());
    final ExecutorService io=Executors.newFixedThreadPool(2);
    final Brain brain=new Brain(new Brain.Live());
    final Gemini gemini=new Gemini(brain.post);
    boolean googleAI(){return pref("gemini")&&vault.hasGemini();}
    String engine(){return googleAI()?"Gemini":cloud("ai")?"Sarvam":"Local";}
    Vault vault; AudioInput audio; MainActivity ui;
    VoiceSession session; ScreenControl controls;
    String state="Bolo na",transcript="",lastApp="",detected="";
    String turnHint="";
    String language(){return lang().equals("auto")?(detected.isEmpty()?"hi":detected):lang();}
    String local(String text){return India.localize(language(),text);}
    boolean speakAI;
    void answerAI(String text){
        rememberAnswer(text);speakAI=true;
        try{finish(text);}finally{speakAI=false;}
    }
    long lastTime,wantSong;
    boolean conversation;
    final ChatLog chat=new ChatLog();
    boolean chatTurn;
    String priorEngine="";
    void beginTurn(String text){
        chatTurn=ui!=null&&ui.tab==0&&!locked()&&!phone;
        if(chatTurn)chat.add(true,text);
    }
    void record(String text){
        if(chatTurn&&!locked()&&!phone)chat.add(false,text);
        chatTurn=false;
    }
    void newChat(){
        interrupt();clearChat();chat.reset();transcript="";lastReply="";lastApp="";
        if(controls!=null)controls.resetContext();
        status("Bolo na");idle();
    }
    void rememberAnswer(String answer){
        if(!Recall.sensitive(answer)&&answer.length()<=900){
            priorAI=answer;priorTime=SystemClock.elapsedRealtime();priorEngine=engine();
        }else clearChat();
    }
    String priorAI="";
    long priorTime;
    void clearChat(){priorAI="";priorTime=0;}
    String previousReply(){
        if(!priorEngine.equals(engine())||locked()||SystemClock.elapsedRealtime()-priorTime>120000)clearChat();
        return priorAI;
    }
    void micOff(String reason){
        interrupt();conversation=false;clearChat();retries=0;
        if(controls!=null)controls.resetContext();
        if(session!=null)session.stopSelf();
        status(reason);
    }
    int retries;
    String partial="",lastReply="";
    VoiceKeyboard keyboard;
    boolean continuous(){return conversation&&session!=null&&!session.paused&&!locked();}
    void startConversation(){
        if(session==null||session.paused||locked()||!allowed(RECORD_AUDIO))return;
        interrupt();clearChat();lastReply="";conversation=true;voice=true;retries=0;session.refresh();listen();
    }
    void stopConversation(String message){
        micOff(message);
        if(ui==null&&!message.isEmpty())Toast.makeText(this,message,Toast.LENGTH_SHORT).show();
    }
    void retryVoice(boolean silence,String error){
        if(!continuous()||next!=null||phone||limited){missed(error);return;}
        if(!silence&&++retries>3){stopConversation(error+" Conversation pause hua.");return;}
        audio.stop();listening=false;busy=false;partial="";
        status(silence?"Sun rahi hoon…":"Mic dobara connect ho raha hai…");
        rearm(silence?420:800L*retries);
    }
    final MusicGuard guard=new MusicGuard();
    void mediaStarted(){guard.expect();}
    boolean guarding(){return continuous()&&guard.use(music(),SystemClock.elapsedRealtime());}
    void autoListen(){
        if(!guarding()){listen();return;}
        busy=true;listening=false;wakeReady=false;guard.armed=true;
        status("Music • Pause music / Next song / Voice command");
        session.refresh();
        audio.guard();
    }
    void checkPlayback(){
        if(!guard.armed)return;
        if(guarding())return;
        guard.armed=false;audio.stop();busy=false;
        if(session!=null)session.refresh();
        if(continuous())rearm(300);
    }
    void guardFailed(){
        if(!guard.armed)return;
        status("Music mode • Mic ke liye Speak dabao.");
        int ticket=seq;
        h.postDelayed(()->{if(ticket==seq)checkPlaybackLater(ticket);},1500);
    }
    void checkPlaybackLater(int ticket){
        if(seq!=ticket||!guard.armed)return;
        checkPlayback();
        if(guard.armed)h.postDelayed(()->checkPlaybackLater(ticket),1800);
    }
    void mediaHeard(String command){
        if(!guard.armed||!continuous())return;
        if(command.equals("kitty")){interrupt();voice=true;listen();return;}
        input(command,true);
    }
    void rearm(long delay){
        int ticket=seq, t=audio.token;
        h.postDelayed(()->{
            if(ticket!=seq||t!=audio.token||next!=null||busy||listening||keyboard!=null)return;
            if(!continuous()){if(conversation)stopConversation("Conversation ruk gayi.");return;}
            voice=true;autoListen();
        },delay);
    }
    int seq,utterance; boolean voice, listening, busy, wakeReady;
    TextToSpeech tts; boolean ttsReady;
    Runnable afterSpeech;
    interface Next{void take(String answer);}
    Next next; String question=""; boolean confirming,phone,limited;
    @Override public void onCreate(){
        super.onCreate();vault=new Vault(this);audio=new AudioInput(this);
        tts=new TextToSpeech(this,s->{
            ttsReady=s==TextToSpeech.SUCCESS;
            if(ttsReady)tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){
                public void onStart(String id){}
                public void onError(String id){onDone(id);}
                public void onDone(String id){h.post(()->spoken(id));}
            });
        });
    }
    boolean allowed(String name){return Build.VERSION.SDK_INT<23||checkSelfPermission(name)==PackageManager.PERMISSION_GRANTED;}
    boolean pref(String key){return vault.prefs.getBoolean(key,false);}
    boolean cloud(String kind){return vault.hasKey()&&pref(kind);}
    String lang(){return vault.prefs.getString("language","auto");}
    String prompt(String name){return Languages.prompt(lang().equals("auto")&&!detected.isEmpty()&&!detected.equals("hi")?detected:lang(),name);}
    boolean locked(){return ((KeyguardManager)getSystemService(KEYGUARD_SERVICE)).isKeyguardLocked();}
    void update(){if(ui!=null)ui.refresh();}
    void status(String msg){state=msg;update();}
    android.media.MediaPlayer promptAudio;
    void stopAudio(){
        android.media.MediaPlayer player=promptAudio;promptAudio=null;
        if(player!=null)try{player.release();}catch(RuntimeException ignored){}
    }
    int offlineClip(String lang,String text){
        String name=OfflineReplies.id(text);
        if(!name.isEmpty()&&(lang.equals("hi")||lang.equals("en"))){
            int extra=getResources().getIdentifier("warm_"+lang+"_"+name,"raw",getPackageName());
            if(extra!=0)return extra;
        }
        if(lang.equals("hi"))return ClearVoice.clip(ClearVoice.hindi(text));
        int idx=India.clipIndex(lang,text);
        return idx<0?0:getResources().getIdentifier("kc_"+lang+"_"+idx,"raw",getPackageName());
    }
    boolean promptAudio(String text,String tag){
        if(pref("systemOnly"))return false;
        int res=offlineClip(language(),text);
        if(res==0)return false;
        try{
            android.media.MediaPlayer player=android.media.MediaPlayer.create(this,res);
            if(player==null)return false;
            promptAudio=player;
            player.setOnCompletionListener(p->{if(p==promptAudio){stopAudio();spoken(tag);}});
            player.setOnErrorListener((p,a,b)->{if(p==promptAudio){stopAudio();spoken(tag);}return true;});
            int duration=player.getDuration();
            if(pref("slow")&&Build.VERSION.SDK_INT>=23){
                try{player.setPlaybackParams(player.getPlaybackParams().setPitch(1f).setSpeed(.88f));duration=(int)(duration/.88f);}
                catch(RuntimeException ignored){}
            }
            if(!player.isPlaying())player.start();
            h.postDelayed(()->{if(player==promptAudio){stopAudio();spoken(tag);}},Math.max(4000,duration+1700));
            return true;
        }catch(RuntimeException ex){stopAudio();return false;}
    }
    void say(String text,Runnable done){
        stopAudio();
        afterSpeech=done;
        String tag=String.valueOf(++utterance);
        if(!phone)text=local(text);
        if(!pref("mute")&&!phone&&speakAI&&cloud("natural")&&India.neural(language())&&!text.isEmpty()&&!Recall.sensitive(text)&&!locked()&&Build.VERSION.SDK_INT>=23){
            Neural.request(this,text.substring(0,Math.min(text.length(),300)),language(),tag);return;
        }
        if(!speakAI&&!phone&&ttsReady&&!pref("mute")&&!pref("systemOnly")&&!locked()){
            String[] parts=OfflineReplies.sequence(language(),text,confirming);
            if(parts!=null&&!parts[0].isEmpty()&&parts[0].length()<=260&&offlineClip(language(),parts[1])!=0){
                afterSpeech=()->{
                    if(locked()){abort("Phone locked hai.");return;}
                    say(parts[1],done);
                };
                deviceSpeech(parts[0],tag,true);return;
            }
        }
        localSpeech(text,tag);
    }
    void localSpeech(String text,String tag){
        if(!pref("mute")&&!phone&&promptAudio(text,tag))return;
        deviceSpeech(text,tag,false);
    }
    void deviceSpeech(String text,String tag,boolean literal){
        if(ttsReady&&!text.isEmpty()&&(!pref("mute")||phone)){
            try{
                String rendered=ClearVoice.prepare(this,text,literal);
                String clipped=rendered.length()>300?rendered.substring(0,300):rendered;
                if(tts.speak(clipped,TextToSpeech.QUEUE_FLUSH,null,tag)==TextToSpeech.SUCCESS){
                    h.postDelayed(()->{if(afterSpeech!=null&&tag.equals(String.valueOf(utterance))){tts.stop();spoken(tag);}},Math.max(6500,clipped.length()*155L));return;
                }
            }catch(Exception ignored){}
        }
        h.postDelayed(()->spoken(tag),250);
    }
    void spoken(String id){
        if(!id.equals(String.valueOf(utterance))||afterSpeech==null)return;
        Runnable r=afterSpeech;afterSpeech=null;int id0=seq;
        h.postDelayed(()->{if(id0==seq)r.run();},300);
    }
    void interrupt(){
        if(guard.armed){guard.armed=false;if(session!=null)session.refresh();}
        stopAudio();seq++;utterance++;afterSpeech=null;partial="";chatTurn=false;
        if(keyboard!=null){VoiceKeyboard pad=keyboard;keyboard=null;pad.cancelled();}
        if(tts!=null&&ttsReady)tts.stop();
        audio.stop();listening=false;wakeReady=false;busy=false;
        next=null;question="";confirming=false;phone=false;limited=false;
    }
    void idle(){
        busy=false;listening=false;update();
        if(continuous()&&next==null&&allowed(RECORD_AUDIO))rearm(280);
        else if(session!=null&&!session.paused&&next==null&&allowed(RECORD_AUDIO))audio.wake();
        else if(session==null)audio.release();
    }
    void abort(String s){record(s);interrupt();if(controls!=null)controls.forgetDraft();status(s);idle();}
    void finish(String msg){
        if(next!=null){next=null;question="";confirming=false;phone=false;}
        msg=local(msg);
        record(msg.isEmpty()?"Theek hai.":msg);
        lastReply=msg;listening=false;status(msg.isEmpty()?"Bolo na":msg);
        if(ui==null&&!voice&&!msg.isEmpty())Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();
        if(voice&&!msg.isEmpty())say(msg,this::idle);else idle();
    }
    void beginSession(){interrupt();status("Wake word taiyaar ho raha hai…");idle();}
    void endSession(){guard.clear();clearChat();conversation=false;retries=0;interrupt();if(controls!=null)controls.resetContext();audio.release();status("Hands-free off");}
    void armed(){wakeReady=true;if(state.startsWith("Wake word"))state="Hey Kitty bolo";update();}
    void wakeFailed(){
        if(session!=null){session.stopSelf();h.postDelayed(()->{if(session==null)status("Mic start nahi hua. Doosra recording app band karke phir try karo.");},700);}
    }
    void woke(){
        if(session==null||session.paused)return;
        interrupt();voice=true;
        limited=locked();
        if(session.wakeChat&&!limited){clearChat();conversation=true;session.refresh();lastReply="";retries=0;}
        String greeting=India.phrase(language(),"hello");
        busy=true;status(greeting);say(greeting,this::listen);
    }
    void tap(){
        if(listening){if(conversation&&session!=null)micOff("Mic band kiya.");else abort("Rok diya.");return;}
        if(session!=null&&session.paused&&!phone)return;
        if(next==null)interrupt();
        else {stopAudio();utterance++;afterSpeech=null;if(ttsReady)tts.stop();}
        voice=true;listen();
    }
    void listen(){
        if((locked()&&!phone&&!limited)||(!phone&&session!=null&&session.paused)){abort("Pehle unlock karo.");return;}
        if(!allowed(RECORD_AUDIO)){abort("Setup se mic allow karo.");return;}
        if(ui==null&&session==null){abort("Hands-free on karo.");return;}
        busy=true;listening=true;wakeReady=false;partial="";
        status(next==null?(continuous()?"Sun rahi hoon…":"Listening…"):question);
        int current=seq;audio.listen(phone);
        int t=audio.token;
        h.postDelayed(()->{if(seq==current&&audio.token==t&&listening)retryVoice(false,"Voice timeout. Phir bolo.");},phone?9000:cloud("cloudStt")&&!limited?41000:18000);
    }
    void missed(String error){abort(phone?"Phone app se answer karo.":error);}
    private List<String> alternatives=Collections.emptyList();
    void heardOptions(List<String> options){
        // Lifespan is one final recognition callback. Do not reuse a previous yes, body or name.
        if(options==null||options.isEmpty()||options.get(0)==null){retryVoice(true,"Phir se bolo.");return;}
        alternatives=phone||confirming||limited?Collections.emptyList():new ArrayList<>(options.subList(1,Math.min(options.size(),5)));
        try{heard(options.get(0));}finally{alternatives=Collections.emptyList();}
    }
    void heard(String line){
        retries=0;partial="";
        if(line.trim().isEmpty())retryVoice(true,"Phir se bolo.");else input(line,true);
    }
    void waitReply(String q,boolean confirm,boolean incoming,Next action){
        if(!incoming)q=local(q);
        if(!incoming)record(q);question=q;confirming=confirm;phone=incoming;next=action;busy=false;listening=false;status(q);
        int ticket=seq;
        if(voice&&allowed(RECORD_AUDIO)&&(ui!=null||session!=null)){
            if(incoming&&!ttsReady){abort("Phone app se answer karo.");return;}
            say(q,()->{if(next==action)listen();});
        }else if(ui==null){
            if(!q.isEmpty())Toast.makeText(this,q,Toast.LENGTH_LONG).show();
            if(voice)say(q,()->{});
        }
        h.postDelayed(()->{if(seq==ticket&&next==action)abort("Time khatam. Action cancel kiya.");},incoming?17000:55000);
    }
    void ask(String q,Runnable yes){waitReply(q,true,false,a->{if(Commands.yes(a)&&!locked())yes.run();else abort("Cancel kiya.");});}
    void privateReply(String message){
        chatTurn=false;lastReply="";transcript="";listening=false;
        status("Screen check ho gayi.");
        if(voice&&ttsReady&&!pref("mute"))say(message,this::idle);
        else{Toast.makeText(this,message,Toast.LENGTH_LONG).show();idle();}
    }
    void askSend(String message,Runnable action){
        waitReply(message,true,false,s->{
            String a=Commands.norm(s);
            if(a.matches("send( karo)?( do)?")){
                askSend("Pakka bhejun? Haan ya nahi bolo.",action);return;
            }
            if((Commands.yes(s)||a.matches("haan (usko |ye )?send( karo)?( do)?|haan send it"))&&!locked())action.run();
            else abort("Send cancel kiya.");
        });
    }
    void incoming(String name){
        interrupt();clearChat();voice=true;
        String caller=name.isEmpty()?prompt("unknown"):name;
        String msg=caller+" "+prompt("incoming");
        if(Build.VERSION.SDK_INT<26||!allowed(ANSWER_PHONE_CALLS)){status(msg);say(msg,this::idle);return;}
        waitReply(msg,true,true,a->{
            if(session!=null&&session.ringing()&&Commands.answer(a)){status("Phone app check karo.");session.accept();}
            else if(session!=null&&session.ringing()&&Commands.decline(a))session.decline();
            else status("Phone ring hone diya.");
            busy=false;update();
        });
    }
    void input(String raw,boolean byVoice){
        String text=raw.trim();
        if(text.isEmpty())return;
        Next follow=next;boolean isPhone=phone;
        if(lang().equals("auto")&&!isPhone){
            detected=India.detect(text,byVoice?turnHint:"",detected);
        }
        turnHint="";
        if(!isPhone&&conversation&&text.length()<=80&&Commands.stopSession(text)){
            micOff("Mic band kiya.");return;
        }
        if((locked()||limited)&&!isPhone){
            boolean wasLimited=limited&&byVoice&&session!=null;
            interrupt();voice=byVoice;
            if(!wasLimited||text.length()>100){abort("Phone unlock karo.");return;}
            Kind choice=Commands.parse(text,"").kind;
            if(!simple(choice))finish("Iske liye phone unlock karo.");
            return;
        }
        if(session!=null&&session.paused&&!isPhone)return;
        interrupt();voice=byVoice;busy=true;
        if(text.length()>900||Recall.sensitive(text)){finish("Sensitive ya bahut lamba text nahi le sakti.");return;}
        if(!isPhone){transcript=text;lastReply="";}
        status("Kitty soch rahi hai…");
        if(!isPhone){
            Kind nav=Commands.parse(text,"").kind;
            if(nav==Kind.BACK||nav==Kind.HOME){
                wantSong=0;lastApp="";lastTime=0;
                if(controls!=null)controls.resetContext();
                execute(Commands.cmd(nav));return;
            }
        }
        if(follow!=null){
            if(!isPhone)beginTurn(text);
            if(Commands.no(text)){
                if(controls!=null)controls.forgetDraft();
                if(isPhone)abort("Phone ring hone diya.");else finish("Cancel kiya.");return;
            }
            follow.take(text);return;
        }
        String context=SystemClock.elapsedRealtime()-lastTime<120000?lastApp:"";
        if(controls!=null&&pref("access")&&ui==null)context=controls.current();
        boolean useYTMusic=context.equals("ytmusic");
        if(context.equals("ytmusic"))context="youtube";
        Commands c=Commands.parse(text,context);
        if(byVoice)c.hints(alternatives,context);
        if(context.equals("whatsapp")&&controls!=null&&pref("access")&&controls.selectReply(text,c))return;
        boolean songReply=wantSong>SystemClock.elapsedRealtime()&&context.equals("youtube");
        wantSong=0;
        if(songReply&&c.kind==Kind.NONE&&!Commands.no(text)&&text.length()<120&&!text.endsWith("?")){
            play(text,useYTMusic);return;
        }
        if(c.kind==Kind.NONE&&context.equals("whatsapp")&&controls!=null&&controls.chats.offered()&&controls.onChatList()){
            if(allowed(READ_CONTACTS)&&text.length()<=50&&text.matches("[\\p{L}\\p{M} .'-]+")){
                Commands direct=Commands.of(Kind.CHAT,"whatsapp",text,"");
                for(String alt:alternatives)if(alt!=null)direct.addName(alt);
                resolve(direct);return;
            }
            finish("Ye naam nahi mila. Poora naam ya list ka number bolo.");return;
        }
        beginTurn(text);
        String local=chat.local(text);
        if(!local.isEmpty()&&!text.matches("(?i)(?:hey )?kitty")){finish(local);return;}
        if(text.matches("(?is)^(gemini|जेमिनी|जेमिनाई)\\s+.+")){
            if(googleAI())googlePlan(text.substring(text.indexOf(' ')+1).trim(),context);
            else finish("Setup mein AI on karo.");
            return;
        }
        if(c.kind==Kind.CHAT&&!c.who.isEmpty()&&c.text.isEmpty()&&Commands.needsBody(text)){
            waitReply(prompt("type"),false,false,body->execute(new Commands(Kind.CHAT,c.app,c.who,body,c.explicitSend).copyHints(c)));
            return;
        }
        if(c.kind==Kind.NONE&&googleAI()){googlePlan(text,context);return;}
        if(c.kind==Kind.NONE&&cloud("ai")){understand(text,context);return;}
        execute(c);
    }
    void later(int id,Runnable r){h.post(()->{if(id==seq&&!locked())r.run();else if(id==seq)abort("Phone locked hai.");});}
    void googlePlan(String text,String app){
        final int id=seq;final String previous=previousReply(),language=language();status("Kitty soch rahi hai…");
        io.execute(()->{
            try{
                if(!googleAI()||locked()){later(id,()->finish("Kitty ka AI off hai."));return;}
                Commands c=gemini.plan(vault.gemini(),text,app,previous,language);
                later(id,()->{
                    if(!googleAI()){abort("Kitty ka AI off hai.");return;}
                    if(c.kind==Kind.NONE){finish("Ek baar mein ek kaam bolo. Jaise ‘Rangabati chalao’.");return;}
                    if(c.kind==Kind.ANSWER){
                        answerAI(c.text);return;
                    }
                    if(c.kind==Kind.PLAY){execute(c);return;}
                    String verb=c.kind==Kind.PLAY?"gaana chalaun":c.kind==Kind.CHAT||c.kind==Kind.TYPE||c.kind==Kind.COMMENT?"draft banaun":
                        c.kind==Kind.SEARCH?"search karun":c.kind==Kind.CALL?"dialer ya call ki request karun":"kholun";
                    String label=(c.app.isEmpty()?"":Apps.label(c.app)+" ")+(c.who.isEmpty()?"":c.who+" ")+(c.text.isEmpty()?"":"“"+c.text+"” ");
                    if(ui==null&&(pref("mute")||!ttsReady||!voice||session==null||label.length()>220)){finish("Is action ko confirm karne ke liye Kitty kholo.");return;}
                    ask("Kitty • "+label+verb+"?",()->{if(googleAI())execute(c);else abort("Kitty ka AI off hai.");});
                });
            }catch(Exception e){later(id,()->finish(Gemini.error(e).replace("Gemini","Kitty AI")));}
        });
    }
    void understand(String text,String app){
        int id=seq;status("Kitty soch rahi hai…");
        io.execute(()->{try{
            Commands c=brain.understand(vault.api(),text,app);
            later(id,()->{
                if(c.kind==Kind.QUERY||c.kind==Kind.NONE){query(text);return;}
                ask("Kitty • "+c.kind+" "+Apps.label(c.app)+" "+c.who+" "+c.text+". "+prompt("yes"),()->execute(c));
            });
        }catch(Exception e){later(id,()->finish(Brain.error(e).replace("Sarvam","Kitty AI")));}});
    }
    boolean simple(Kind action){
        switch(action){
            case CLOCK:finish(android.text.format.DateFormat.getTimeFormat(this).format(new Date()));return true;
            case DATE:finish(android.text.format.DateFormat.getLongDateFormat(this).format(new Date()));return true;
            case BATTERY:
                BatteryManager bm=(BatteryManager)getSystemService(BATTERY_SERVICE);
                int percent=bm==null?-1:bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                finish(percent>=0&&percent<=100?"Battery "+percent+"%":"Battery level nahi mila.");return true;
            case STOP: if(session!=null)session.stopSelf();else abort("Rok diya.");return true;
            case CANCEL:finish("Cancel kiya.");return true;
            default:return false;
        }
    }
    void execute(Commands c){
        if(locked()){abort("Pehle unlock karo.");return;}
        if(simple(c.kind))return;
        switch(c.kind){
            case DECLINE:finish("Sirf incoming call par ‘cut’ bolo.");break;
            case HELLO:if(voice){record(prompt("hello"));status(prompt("hello"));say(prompt("hello"),this::listen);}else finish(prompt("hello"));break;
            case HELP:case LIST:
                if(ui!=null){ui.page(c.kind==Kind.LIST?1:3);finish("");}
                else {launch(new Intent(this,MainActivity.class),"");finish(c.kind==Kind.LIST?"Kitty mein Memory kholo.":"Kitty mein Setup kholo.");}break;
            case OPEN:
                Intent open=Apps.open(this,c.app);
                if(open==null&&googleAI()&&!c.app.matches(Commands.APPS)){googlePlan(transcript,"");break;}
                if(controls!=null)controls.resetContext();
                if(launch(open,c.app)){
                    if(continuous()&&c.app.equals("whatsapp")&&controls!=null&&pref("access"))controls.announceChats();
                    else if(continuous()&&c.app.matches("youtube|ytmusic")){
                        wantSong=SystemClock.elapsedRealtime()+45000;
                        finish(music()?"":"Kaunsa gaana sunna hai?");
                    }else finish(Apps.label(c.app)+(continuous()?" khol rahi hoon. Ab kya karun?":" khol rahi hoon."));
                }break;
            case SWITCH_ON:case SWITCH_OFF:
                screen("",()->controls.switches.change(this,controls,controls.switchPage(),c.text,c.kind==Kind.SWITCH_ON));break;
            case CHAT_LIST:case CHOOSE:
                screen("whatsapp",()->controls.announceChats());break;
            case READ_SCREEN:case SCAN:
                screen("",()->controls.describe(c.kind==Kind.SCAN));break;
            case SAVE:saveFact(c.text);break;
            case QUERY:query(c.text);break;
            case RECALL_SEARCH:case RECALL_TYPE:reuse(c);break;
            case SEARCH:search(c.app,c.text);break;
            case PLAY:play(c.text,Commands.norm(transcript).matches(".*youtube (music|म्यूजिक|म्यूज़िक)(?: pe| open).*")||
                    (!Commands.norm(transcript).contains("youtube")&&ui==null&&controls!=null&&controls.current().equals("ytmusic")));break;
            case PAUSE:case RESUME:case NEXT:case PREVIOUS:media(c.kind);break;
            case FIRST:screen("youtube",()->controls.play("",true));break;
            case RECALL_PLAY:
                try{
                    List<String> songs=Recall.best(vault.facts(),c.text);
                    if(songs.size()==1)play(Recall.value(songs.get(0)));
                    else waitReply("Kaunsa gaana chalaun?",false,false,this::play);
                }catch(Exception e){finish("Memory nahi khuli.");}
                break;
            case CALL:case CHAT:
                if(c.kind==Kind.CALL&&!c.who.isEmpty()){finish("SIM call ke liye naam aur ‘call karo’ bolo.");break;}
                if(c.kind==Kind.CALL&&c.text.isEmpty()||c.kind==Kind.CHAT&&c.who.isEmpty()){
                    waitReply(prompt("who"),false,false,name->{
                        Commands targeted=c.kind==Kind.CALL?Commands.of(Kind.CALL,"","",name):c.withRecipient(name);
                        for(String alt:alternatives)if(alt!=null)targeted.addName(alt);
                        if(c.kind==Kind.CHAT&&c.explicitSend&&c.text.isEmpty())
                            waitReply(prompt("type"),false,false,body->execute(new Commands(Kind.CHAT,c.app,name,body,true).copyHints(targeted)));
                        else execute(targeted);
                    });break;
                }
                if(c.kind==Kind.CHAT&&!c.app.matches("whatsapp|sms")){socialFind(c.app.equals("facebook")?"messenger":c.app,c.who,true,c.text,c.explicitSend);break;}
                resolve(c);break;
            case TYPE:case COMMENT:
                if(c.text.isEmpty())dictate(c.app,c.kind==Kind.COMMENT);
                else if(c.explicitSend)screen(c.app,()->controls.type(c.app,c.text,false,"",true));
                else type(c.app,c.text,c.kind==Kind.COMMENT);break;
            case SEND:case LIKE:
                screen(c.app,()->controls.commit(c.app,c.kind==Kind.LIKE,"",c.explicitSend));break;
            case HOME:case BACK:
                if(c.kind==Kind.BACK&&ui!=null){
                    if(ui.tab!=0){ui.page(0);finish(voice&&!music()?"Theek hai.":"");break;}
                    if(ui.moveTaskToBack(true)){finish("");break;}
                }
                if(available())controls.move(c.kind);break;
            case UP:case DOWN:screen("",()->controls.move(c.kind));break;
            default:finish("Is sawaal ke liye Setup mein AI on karo. Phone ke commands bina key ke chalenge.");
        }
    }
    void saveFact(String text){
        if(text.isEmpty()){waitReply("Kya yaad rakhun?",false,false,this::saveFact);return;}
        if(Recall.sensitive(text)||text.length()>500){finish("Private code ya lamba note save nahi hua.");return;}
        try{
            List<String> notes=vault.facts();notes.remove(text);
            if(notes.size()>=500){finish("Memory full hai. Pehle kuch notes delete karo.");return;}
            notes.add(0,text);vault.save(notes);finish(prompt("saved"));if(ui!=null)ui.notesChanged();
        }catch(Exception ex){finish("Memory save nahi hui. Phone ka storage check karo.");}
    }
    void query(String q){
        if(q.isEmpty()){waitReply("Memory mein kya khojun?",false,false,this::query);return;}
        try{
            List<String> facts=Recall.best(vault.facts(),q);
            if(facts.isEmpty()&&googleAI()){googlePlan(q,"");return;}
            if(facts.isEmpty()&&!cloud("ai")){
                finish(q.matches("(?iu).*(mera |mer[ei] |my |मेरा |मेरी |मेरे |ମୋ ).*")?Recall.reply(facts):"Is sawaal ke liye Setup mein AI on karo.");return;
            }
            if(!facts.isEmpty()&&!cloud("rag")){finish(Recall.reply(facts));return;}
            int id=seq;String previous=facts.isEmpty()?previousReply():"",language=language();status("Kitty soch rahi hai…");
            io.execute(()->{
                try{String answer=brain.answer(vault.api(),q,facts,previous,language);later(id,()->{if(facts.isEmpty()&&cloud("ai")&&!googleAI())answerAI(answer);else finish(answer);});}
                catch(Exception ex){later(id,()->finish(facts.isEmpty()?Brain.error(ex).replace("Sarvam","Kitty AI"):Recall.reply(facts)));}
            });
        }catch(Exception e){finish("Memory nahi khuli.");}
    }
    void reuse(Commands c){
        try{
            List<String> facts=Recall.best(vault.facts(),c.text);
            if(facts.size()!=1){finish(facts.isEmpty()?"Note nahi mila.":"Ek se zyada notes mile. Poora naam bolo.");return;}
            String t=Recall.value(facts.get(0));
            ask((c.kind==Kind.RECALL_SEARCH?"Search karun? ":"Likhun? ")+t,()->{if(c.kind==Kind.RECALL_SEARCH)search(c.app,t);else type(c.app,t,false);});
        }catch(Exception e){finish("Memory nahi khuli.");}
    }
    boolean launch(Intent i,String app){
        if(i==null){finish("App nahi mili. Install ya naam check karo.");return false;}
        try{
            if(ui==null&&(controls==null||!pref("access"))&&session!=null){session.offer(i);finish("Notification par tap karo.");return false;}
            Context launchFrom=ui!=null?ui:controls!=null&&pref("access")?controls:this;
            if(!(launchFrom instanceof Activity))i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            launchFrom.startActivity(i);
            if(!app.isEmpty()){lastApp=app;lastTime=SystemClock.elapsedRealtime();}
            return true;
        }catch(RuntimeException e){finish("App open nahi hui. Install aur permissions check karo.");return false;}
    }
    boolean music(){
        AudioManager manager=(AudioManager)getSystemService(AUDIO_SERVICE);
        return manager!=null&&manager.isMusicActive();
    }
    void media(Kind action){
        if(action==Kind.PAUSE)guard.clear();else mediaStarted();
        int key=action==Kind.PAUSE?KeyEvent.KEYCODE_MEDIA_PAUSE:action==Kind.RESUME?KeyEvent.KEYCODE_MEDIA_PLAY:
            action==Kind.NEXT?KeyEvent.KEYCODE_MEDIA_NEXT:KeyEvent.KEYCODE_MEDIA_PREVIOUS;
        try{
            AudioManager manager=(AudioManager)getSystemService(AUDIO_SERVICE);
            manager.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,key));
            manager.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,key));
            finish("");
        }catch(RuntimeException ex){finish("Media control nahi chala. Player check karo.");}
    }
    void play(String query){play(query,false);}
    void play(String query,boolean musicApp){
        if(query.isEmpty()){waitReply("Kaunsa gaana chalaun?",false,false,this::play);return;}
        String link=YouTube.videoId(query);
        if(!link.isEmpty()){if(launch(YouTube.watch(this,link),"youtube")){mediaStarted();finish("");}return;}
        if(musicApp){
            Intent play=Apps.musicIntent(this,query);
            if(play!=null){if(launch(play,"ytmusic")){mediaStarted();finish("");}return;}
        }
        boolean access=controls!=null&&pref("access");
        Intent i=access?Apps.search(this,"youtube",query):Apps.play(this,query);
        if(!launch(i,"youtube"))return;
        if(access&&YouTube.PKG.equals(i.getPackage()))controls.play(query,false);
        else if(Intent.ACTION_VIEW.equals(i.getAction()))finish(access?"YouTube app nahi mili. Video chuno.":"Auto-play ke liye Setup mein Screen controls on karo.");
        else{mediaStarted();finish("");}
    }
    void search(String app,String q){
        if(q.isEmpty()){waitReply(prompt("search"),false,false,v->search(app,v));return;}
        if(app.equals("google")&&continuous()&&controls!=null&&pref("access")&&pref("extraTyping")&&ui==null&&
            !Commands.norm(transcript).matches(".*(?:google|chrome).*")){
            ScreenControl.Page pg=controls.visible();
            if(DisplayReader.allowed(pg)&&(pg.edit(true,false)!=null||pg.button(ScreenControl.SEARCH,"search|search_button|search_bar|action_search")!=null)){
                controls.searchHere(q);return;
            }
        }
        if(Commands.social(app)){socialFind(app,q,false,"",false);return;}
        if(launch(Apps.search(this,app,q),app))finish("");
    }
    boolean available(){
        if(controls!=null&&pref("access"))return true;
        finish(pref("access")?"Screen controls disconnect hain. Accessibility mein Kitty 2.2 dobara on karo.":"Setup mein Screen controls allow karo. Phir se command bolo.");return false;
    }
    void screen(String app,Runnable r){
        if(!available())return;
        if(ui!=null)ui.moveTaskToBack(true);
        int id=seq;
        h.postDelayed(()->{if(seq==id){if(locked()||controls==null||!pref("access"))abort("Screen available nahi hai.");else r.run();}},ui==null?100:700);
    }
    void socialFind(String app,String who,boolean inbox,String body,boolean send){
        if(!available())return;
        if(!controls.current().equals(app)&&!launch(Apps.open(this,app),app))return;
        controls.find(app,who,inbox,body,send);
    }
    void dictateTo(String app,String who){
        waitReply(prompt("type"),false,false,text->{
            Commands c=Commands.parse(text,app);
            if(c.kind==Kind.OPEN||c.kind==Kind.SEARCH||c.kind==Kind.READ_SCREEN||c.kind==Kind.SCAN||c.kind==Kind.CHAT_LIST){execute(c);return;}
            if(c.kind==Kind.SEND){finish("Pehle message bolo.");return;}
            if(c.kind==Kind.CHAT&&!c.who.isEmpty()){execute(c);return;}
            String t=c.kind==Kind.TYPE&&!c.text.isEmpty()?c.text:text;
            screen(app,()->controls.type(app,t,false,who,c.kind==Kind.TYPE&&c.explicitSend));
        });
    }
    void dictate(String app,boolean comment){
        waitReply(prompt("type"),false,false,text->{
            Commands c=Commands.parse(text,app);
            type(app,c.kind==Kind.TYPE&&!c.text.isEmpty()?c.text:text,comment);
        });
    }
    void type(String app,String text,boolean comment){screen(app,()->controls.type(app,text,comment,"",false));}
    void draft(String app,String text,String who,boolean send){
        if(!pref("access")||controls==null){finish("Draft check karo.");return;}
        controls.rememberDraft(app,text,who);
        if(send||(continuous()&&voice&&app.matches("whatsapp|messenger|instagram")&&!who.isEmpty()))controls.commit(app,false,text,true);
        else finish(continuous()?"Draft ready. Bhejna hai toh ‘bhej do’ bolo.":session!=null?"Draft ready. ‘Hey Kitty’ ke baad ‘bhej do’ bolo.":"Draft ready. Check karke Send dabao.");
    }
    void resolve(Commands c){
        String who=Commands.contactWords(c.recipient());
        if(People.safeNumber(who).isEmpty()&&!allowed(READ_CONTACTS)){
            if(ui!=null)ui.permission(READ_CONTACTS,()->resolve(c));
            else finish("Setup mein Contacts allow karo ya number bolo.");return;
        }
        int ticket=seq;status("Contact khoj rahi hoon…");
        io.execute(()->{try{
            List<People> hits=People.find(this,who,c.spokenNames);
            later(ticket,()->choose(hits,c,who));
        }catch(Exception e){later(ticket,()->finish("Contacts check karo."));}});
    }
    static int whichContact(List<People> hits,String reply){
        String clean=People.normalize(reply).replaceFirst("^(?:number|no|नंबर|ନମ୍ବର) ","").replaceFirst(" (?:wala|wali|वाला|वाली|waala|वाले को|ko|को|वाले|ଟା)$","");
        int i=VisibleChats.index(clean);
        if(clean.matches("ଏକ|ପ୍ରଥମ|ପ୍ରଥମଟା|୧|पहले|pehle"))i=0;
        if(clean.matches("ଦୁଇ|ଦ୍ୱିତୀୟ|ଦ୍ଵିତୀୟ|ଦ୍ୱିତୀୟଟା|୨|दूसरे|dusre"))i=1;
        if(clean.matches("ତିନି|ତୃତୀୟ|୩|तीसरे|teesre|teen|तीन"))i=2;
        if(i>=0)return i<hits.size()?i:-1;
        int choice=-1;
        for(int n=0;n<hits.size();n++){
            People p=hits.get(n);
            if(People.normalize(p.name).equals(clean)||p.tail().equals(clean.replace(" ",""))){
                if(choice>=0)return -1;
                choice=n;
            }
        }
        return choice;
    }
    void choose(List<People> hits,Commands c,String who){
        if(hits.isEmpty()){finish("Contact nahi mila. Poora naam ya number bolo.");return;}
        if(hits.size()==1){
            People p=hits.get(0);
            if(c.kind==Kind.CHAT&&!People.normalize(p.name).equals(People.normalize(who))&&People.safeNumber(who).isEmpty()){
                String label=p.name+", "+p.tail();
                String q=language().equals("or")?label+"। ଏହି ନମ୍ବର ଠିକ୍ ତ?":language().equals("en")?label+". Is that the right contact?":label+". Kya yahi contact hai?";
                waitReply(q,true,false,reply->{
                    if(contactYes(reply)&&!locked())person(p,c);else finish("Cancel kiya.");
                });
            }else person(p,c);
            return;
        }
        List<People> choices=new ArrayList<>(hits.subList(0,Math.min(3,hits.size())));
        StringBuilder q=new StringBuilder(language().equals("or")?"କେଉଁ ନମ୍ବର? ":language().equals("en")?"Which contact? ":"Kaunsa number? ");
        for(int i=0;i<choices.size();i++)q.append(i+1).append(". ").append(choices.get(i).name).append(", ").append(choices.get(i).tail()).append(". ");
        if(hits.size()>3)q.append(language().equals("or")?"ପୂରା ନାଁ କହ।":language().equals("en")?"Or say the full name.":"Ya poora naam bolo.");
        waitReply(q.toString(),false,false,reply->{
            int index=whichContact(choices,reply);
            People selected=index<0?null:choices.get(index);
            if(selected==null&&hits.size()>3&&People.normalize(reply).length()>2){
                for(People h:hits)if(People.normalize(h.name).equals(People.normalize(reply))){
                    if(selected!=null){selected=null;break;}
                    selected=h;
                }
            }
            if(selected==null){finish("Contact select nahi hua.");return;}
            int sameName=0;
            for(People h:hits)if(People.normalize(h.name).equals(People.normalize(selected.name)))sameName++;
            if(sameName>1&&c.kind==Kind.CHAT&&c.app.equals("whatsapp")){
                if(controls!=null)controls.resetContext();
                if(launch(Apps.chat(this,selected,c.text),"whatsapp"))finish("Naam ek jaisa hai. Number check karke khud Send dabao.");
            }else person(selected,c);
        });
    }
    static boolean contactYes(String reply){
        String v=Commands.norm(reply);
        return v.matches("haan|haan (?:wahi|yahi|isi|usi|वही|यही|इसी|उसी)(?: ko| hai)?|haan (?:send|open)(?: karo)?(?: do)?|theek hai|confirm|yes please|correct|right|ହଁ|ହଁ ଏହି|ହଁ ସେଇଟା");
    }
    void person(People p,Commands c){
        if(c.kind==Kind.CALL){
            ask(p.name+" "+(p.name.equals(p.number)?"":p.tail())+" ko SIM call karun?",()->{
                if(launch(new Intent(allowed(CALL_PHONE)?Intent.ACTION_CALL:Intent.ACTION_DIAL,Uri.fromParts("tel",p.number,null)),""))finish("");
            });return;
        }
        if(c.app.equals("sms")){
            if(c.text.isEmpty()){waitReply(prompt("type"),false,false,v->person(p,Commands.of(Kind.CHAT,"sms",c.who,v)));return;}
            if(launch(Apps.sms(p,c.text),"sms"))finish("SMS check karke Send dabao.");return;
        }
        if(c.text.isEmpty()&&c.explicitSend){
            waitReply(prompt("type"),false,false,v->person(p,new Commands(Kind.CHAT,"whatsapp",c.who,v,true)));return;
        }
        if(c.explicitSend&&!c.text.isEmpty()&&pref("access")&&controls!=null&&ui!=null&&(!voice||session==null||!ttsReady||pref("mute"))){
            askSend("WhatsApp par "+p.name+" ko “"+c.text+"” bhejun?",()->openChat(p,c,true));return;
        }
        openChat(p,c,false);
    }
    void openChat(People p,Commands c,boolean approved){
        if(controls!=null)controls.resetContext();
        if(!launch(Apps.chat(this,p,c.text),"whatsapp"))return;
        if(!pref("access")||controls==null){finish(c.text.isEmpty()?"WhatsApp check karo.":"Draft check karke Send dabao.");return;}
        if((!voice||session==null)&&c.text.isEmpty()){finish("Chat khulne ke baad ‘likho’ bolo.");return;}
        boolean[] wrote={false};
        controls.waitFor("whatsapp",20,"Chat verify nahi hui. WhatsApp check karo.",pg->{
            if(pg.person(p.name,true)==null&&pg.person(p.number,true)==null)return false;
            if(!c.text.isEmpty()&&c.explicitSend&&!pg.verifiedHeader(p.name))return false;
            android.view.accessibility.AccessibilityNodeInfo e=pg.edit(false,false);if(e==null)return false;
            if(!c.text.isEmpty()&&!ScreenControl.content(e).equals(c.text)){
                if(!wrote[0]&&pg.verifiedHeader(p.name)&&ScreenControl.content(e).isEmpty()){
                    wrote[0]=true;ScreenControl.fill(e,c.text);
                }
                return false;
            }
            if(!c.text.isEmpty()&&c.explicitSend&&pg.button(ScreenControl.SEND,"send|send_button|send_message_button")==null)return false;
            if(c.text.isEmpty()&&ScreenControl.content(e).isEmpty()){
                if(pg.verifiedHeader(p.name))controls.selected(p.name,pg);
                dictateTo("whatsapp",p.name);
            }
            else if(c.text.isEmpty())finish("Purana draft hai. Chat check karo.");
            else if(approved){
                controls.rememberDraft("whatsapp",c.text,p.name);
                controls.commit("whatsapp",false,c.text,true,p.name);
            }else draft("whatsapp",c.text,p.name,c.explicitSend);
            return true;
        });
    }
}
