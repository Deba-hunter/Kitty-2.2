package in.kitty.talk;
import java.io.*;
import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.graphics.*;
import android.view.*;
import android.os.*;
import android.content.*;
import android.widget.*;
import android.view.accessibility.AccessibilityNodeInfo;
@RunWith(RobolectricTestRunner.class)
@Config(sdk={28,30,35}, application=Kitty.class, qualifiers="w360dp-h760dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Smoke {
   private AccessibilityNodeInfo node(MainActivity a,String id,String text,boolean edit,int top){
      AccessibilityNodeInfo n=AccessibilityNodeInfo.obtain(new View(a));
      n.setPackageName("com.whatsapp");n.setViewIdResourceName("com.whatsapp:id/"+id);
      n.setClassName(edit?"android.widget.EditText":"android.widget.TextView");
      n.setVisibleToUser(true);n.setEnabled(true);n.setEditable(edit);
      n.setBoundsInScreen(new Rect(10,top,420,top+50));n.setText(text);
      return n;
   }
   @Test public void screenMatching() throws Exception{
      try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
        MainActivity a=flow.get();
        AccessibilityNodeInfo root=node(a,"root","",false,0);root.setBoundsInScreen(new Rect(0,0,720,1440));
        AccessibilityNodeInfo title=node(a,"conversation_contact_name","Papa",false,70);
        AccessibilityNodeInfo editor=node(a,"entry","Ghar aa gaya",true,1250);
        AccessibilityNodeInfo send=node(a,"send","Send",false,1240);send.setClickable(true);
        for(AccessibilityNodeInfo n:new AccessibilityNodeInfo[]{title,editor,send})Shadows.shadowOf(root).addChild(n);
        ScreenControl.Page pg=new ScreenControl.Page(root,"whatsapp");
        assertTrue(pg.verifiedHeader("Papa"));assertFalse(pg.verifiedHeader("Mummy"));
        assertEquals("Ghar aa gaya",ScreenControl.content(pg.edit(false,false)));
        assertFalse(ScreenControl.fill(pg.edit(false,false),"overwrite"));
        assertNotNull(pg.button("send","send"));
        AccessibilityNodeInfo duplicate=node(a,"send_button","Send",false,1160);duplicate.setClickable(true);
        Shadows.shadowOf(root).addChild(duplicate);
        assertNull(new ScreenControl.Page(root,"whatsapp").button("send","send_button|send"));
        AccessibilityNodeInfo secret=node(a,"entry","",true,1080);secret.setPassword(true);
        assertFalse(ScreenControl.fill(secret,"Hello"));
        assertEquals("papa",People.familiar("पापा"));assertEquals("papa",People.familiar("ପାପା"));
        a.k.input("WhatsApp pe Papa ko message likho",false);
        assertNotNull(a.k.next);assertEquals("Kya likhun?",a.k.question);
        assertNull(Shadows.shadowOf(a).getNextStartedActivity());
        a.k.input("nahi",false);assertNull(a.k.next);
      }
   }
   @Test public void entryAndRouting() throws Exception{
      try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
        MainActivity a=flow.get();Kitty app=a.k;
        assertFalse(app.cloud("ai"));assertFalse(app.cloud("rag"));assertFalse(app.cloud("cloudStt"));
        assertFalse(app.pref("quick")); assertNull(app.session);
        app.input("Kitty",false);assertEquals("Bolo na",a.reply.getText().toString());
        app.input("Time kya hai",false);assertFalse(app.state.isEmpty());
        app.input("Hey Kitty YouTube pe search karo",false);assertNotNull(app.next);
        app.input("Rangabati & friends",false);
        Intent i=Shadows.shadowOf(a).getNextStartedActivity();
        assertNotNull(i);assertEquals("Rangabati & friends",i.getData().getQueryParameter("search_query"));
        app.input("Google pe search karo",false);app.input("Nahi",false);
        assertNull(app.next);assertNull(Shadows.shadowOf(a).getNextStartedActivity());
        app.input("Yaad rakho my password is hidden",false);assertFalse(app.vault.prefs.contains("facts"));
        app.input("Google pe weather search karo",false);
        i=Shadows.shadowOf(a).getNextStartedActivity();assertEquals("weather",i.getData().getQueryParameter("q"));
        app.input("ୟୁଟ୍ୟୁବରେ ଓଡ଼ିଆ ଗୀତ ଖୋଜ",false);
        i=Shadows.shadowOf(a).getNextStartedActivity();assertEquals("ଓଡ଼ିଆ ଗୀତ",i.getData().getQueryParameter("search_query"));
        app.input("YouTube pe Rangabati chalao",false);
        i=Shadows.shadowOf(a).getNextStartedActivity();assertEquals("Rangabati",i.getData().getQueryParameter("search_query"));
        a.page(3);a.page(0);assertNotNull(a.input);assertEquals(0,a.tab);
      }
   }
   @Test public void messagesAndCalls() throws Exception{
      try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
        MainActivity a=flow.get();Kitty app=a.k;
        People p=new People("Papa","9876543210");assertEquals("919876543210",p.whatsapp());
        assertEquals("",People.safeNumber("*123#"));assertEquals("",People.safeNumber("112"));
        String body="Papa kya kar rahe ho? & कल";
        Intent wa=Apps.chat(a,p,body);assertEquals("wa.me",wa.getData().getHost());assertEquals(body,wa.getData().getQueryParameter("text"));
        app.person(p,Commands.of(Commands.Kind.CHAT,"sms","Papa",body));
        Intent i=Shadows.shadowOf(a).getNextStartedActivity();assertEquals(Intent.ACTION_SENDTO,i.getAction());
        assertEquals("smsto",i.getData().getScheme());assertEquals(p.number,i.getData().getSchemeSpecificPart());
        assertEquals(body,i.getStringExtra("sms_body"));
        app.person(p,Commands.parse("Papa ko call karo",""));assertTrue(app.confirming);
        assertNull(Shadows.shadowOf(a).getNextStartedActivity());app.input("Nahi",false);assertNull(Shadows.shadowOf(a).getNextStartedActivity());
        app.person(p,Commands.parse("Papa ko call karo",""));app.input("Haan",false);
        i=Shadows.shadowOf(a).getNextStartedActivity();assertEquals("tel",i.getData().getScheme());assertEquals(p.number,i.getData().getSchemeSpecificPart());
        app.choose(java.util.Arrays.asList(p,new People("Papa","9988776655")),Commands.parse("Papa ko call karo",""),"Papa");
        assertTrue(app.question.contains("Kaunsa"));app.input("nahi",false);assertNull(Shadows.shadowOf(a).getNextStartedActivity());
        android.app.KeyguardManager key=(android.app.KeyguardManager)a.getSystemService(Context.KEYGUARD_SERVICE);
        Shadows.shadowOf(key).setKeyguardLocked(true);
        app.input("WhatsApp pe Papa ko bhejo Hello",false);
        assertNull(Shadows.shadowOf(a).getNextStartedActivity());assertTrue(app.state.contains("unlock"));
        Shadows.shadowOf(key).setKeyguardLocked(false);
      }
   }
   @Test public void opens() throws Exception{
      try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
        MainActivity a=flow.get();
        assertEquals("Bolo na",a.reply.getText().toString());
        for(int page:new int[]{0,1,2,3}){
           a.page(page);
           int w=720,h=1440;
           a.root.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
           a.root.layout(0,0,w,h);Bitmap pic=Bitmap.createBitmap(w,h, Bitmap.Config.ARGB_8888);
           a.root.draw(new Canvas(pic));
           try(FileOutputStream out=new FileOutputStream("build/android-tests/out/screen"+page+"-"+Build.VERSION.SDK_INT+".png")){pic.compress(Bitmap.CompressFormat.PNG,100,out);}
        }
        a.page(0);a.input.setText("YouTube pe Odia songs search karo");a.submit();
        Intent i=Shadows.shadowOf(a).getNextStartedActivity();
        assertNotNull(i);assertEquals("Odia songs",i.getData().getQueryParameter("search_query"));
      }
   }
   @Implements(android.accessibilityservice.AccessibilityService.class)
   public static class TestWindow extends org.robolectric.shadows.ShadowAccessibilityService {
       static AccessibilityNodeInfo active;
       static final java.util.List<Integer> ops=new java.util.ArrayList<>();
       static int reject;
       @Implementation protected boolean performGlobalAction(int action){
           ops.add(action);if(reject>0){reject--;return false;}return true;
       }
       @Implementation protected AccessibilityNodeInfo getRootInActiveWindow(){return active;}
   }
   private void advance(long ms){Shadows.shadowOf(Looper.getMainLooper()).idleFor(ms,java.util.concurrent.TimeUnit.MILLISECONDS);}
   private AccessibilityNodeInfo yt(MainActivity a,String id,String text,int y){
       AccessibilityNodeInfo v=node(a,id,text,false,y);
       v.setPackageName(YouTube.PKG);v.setViewIdResourceName(YouTube.PKG+":id/"+id);v.setClickable(true);return v;
   }
   @Test public void youtubeRanking(){
      try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
          MainActivity a=flow.get();
          AccessibilityNodeInfo root=yt(a,"root","",0);root.setClickable(false);root.setBoundsInScreen(new Rect(0,0,720,1440));
          AccessibilityNodeInfo ad=yt(a,"video_title","Rangabati • Sponsored",120);
          AccessibilityNodeInfo unrelated=yt(a,"video_title","Another video • 200,000 views",180);
          AccessibilityNodeInfo shorts=yt(a,"video_title","Rangabati Shorts • 32K views",270);
          AccessibilityNodeInfo video=yt(a,"","Rangabati Official Video • 4 minutes 13 seconds • 2M views",390);
          AccessibilityNodeInfo video2=yt(a,"video_title","Rangabati Cover • 90K views",520);
          for(AccessibilityNodeInfo v:new AccessibilityNodeInfo[]{ad,unrelated,shorts,video,video2})Shadows.shadowOf(root).addChild(v);
          ScreenControl.Page p=new ScreenControl.Page(root,"youtube");
          assertEquals(video,YouTube.best(p,"Rangabati song",false).button);
          assertEquals(unrelated,YouTube.best(p,"",true).button);
          assertNull(YouTube.best(p,"Kesariya",false));
          assertTrue(YouTube.score("Tum hi ho song","Tum Hi Ho Full Song Aashiqui 2")>0);
          assertTrue(YouTube.score("केसरिया गाना","केसरिया • 5 मिनट")>0);
          assertEquals("abcdef12345",YouTube.videoId("https://youtu.be/abcdef12345?si=test"));
          assertEquals("abcdef12345",YouTube.videoId("https://m.youtube.com/watch?v=abcdef12345&t=15"));
          for(String u:new String[]{"https://youtu.be.evil.com/abcdef12345","https://other.example/?v=abcdef12345","https://www.youtube.com/watch?v=123","http://youtu.be/abcdef12345"})assertTrue(YouTube.videoId(u).isEmpty());
          a.k.input("play https://youtu.be/abcdef12345?si=test",false);
          assertEquals("https://www.youtube.com/watch?v=abcdef12345",Shadows.shadowOf(a).getNextStartedActivity().getDataString());
      }
   }
   @Test public void keyboardInsertion(){
      try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
          MainActivity a=flow.get();
          android.view.inputmethod.EditorInfo info=new android.view.inputmethod.EditorInfo();
          info.packageName="test.editor";info.inputType=android.text.InputType.TYPE_CLASS_TEXT;
          EditText e=new EditText(a);e.setText("Hello !");e.setSelection(6);
          android.view.inputmethod.BaseInputConnection c=new android.view.inputmethod.BaseInputConnection(e,true){
              @Override public android.text.Editable getEditable(){return e.getText();}
          };
          assertTrue(VoiceKeyboard.commit(c,info,"दोस्त"));assertEquals("Hello दोस्त!",e.getText().toString());
          e.setSelection(0,4);assertFalse(VoiceKeyboard.commit(c,info,"test"));e.setSelection(2);
          assertFalse(VoiceKeyboard.commit(c,info,"OTP 1234"));
          info.hintText="Enter verification code";assertFalse(VoiceKeyboard.commit(c,info,"Test"));
          info.hintText=null;info.inputType|=android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD;
          assertFalse(VoiceKeyboard.commit(c,info,"no"));assertEquals("Hello दोस्त!",e.getText().toString());
      }
   }
   @Test @Config(shadows={TestWindow.class}) public void directAndConfirmedSend(){
      try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
          org.robolectric.android.controller.ServiceController<ScreenControl> ctl=Robolectric.buildService(ScreenControl.class).create();
          MainActivity a=flow.get();Kitty k=a.k;ScreenControl controls=ctl.get();
          controls.onServiceConnected();a.set("access",true);a.set("quick",true);
          AccessibilityNodeInfo root=node(a,"root","",false,0);root.setBoundsInScreen(new Rect(0,0,720,1440));
          AccessibilityNodeInfo title=node(a,"conversation_contact_name","Papa",false,70);
          AccessibilityNodeInfo edit=node(a,"entry","",true,1250);edit.setFocused(true);
          AccessibilityNodeInfo send=node(a,"send","Send",false,1250);send.setClickable(true);
          int[] taps={0};
          Shadows.shadowOf(send).setOnPerformActionListener((action,args)->{if(action!=AccessibilityNodeInfo.ACTION_CLICK)return false;taps[0]++;edit.setText("");return true;});
          Shadows.shadowOf(edit).setOnPerformActionListener((action,args)->{
              if(action!=AccessibilityNodeInfo.ACTION_SET_TEXT)return false;
              edit.setText(args.getCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE));return true;
          });
          for(AccessibilityNodeInfo v:new AccessibilityNodeInfo[]{title,edit,send})Shadows.shadowOf(root).addChild(v);
          TestWindow.active=root;
          assertEquals("whatsapp",controls.current());
          controls.type("whatsapp","Kal aana",false,"",false);advance(1000);
          assertEquals("Kal aana",edit.getText().toString());assertEquals(0,taps[0]);
          controls.commit("whatsapp",false,"",true);assertTrue(k.confirming);assertEquals(0,taps[0]);k.input("haan bhej de",false);assertEquals(1,taps[0]);advance(600);
          controls.commit("whatsapp",false,"",true);assertEquals(1,taps[0]);
          edit.setText("Hello");controls.rememberDraft("whatsapp","Hello","Papa");edit.setText("Edited");
          controls.commit("whatsapp",false,"",true);assertEquals(1,taps[0]);assertFalse(k.confirming);
          edit.setText("Hello");controls.rememberDraft("whatsapp","Hello","Papa");title.setText("Other");
          controls.commit("whatsapp",false,"",true);assertEquals(1,taps[0]);assertFalse(k.confirming);
          title.setText("Papa");a.set("quick",false);
          controls.rememberDraft("whatsapp","Hello","Papa");controls.commit("whatsapp",false,"",true);
          assertTrue(k.confirming);assertEquals(1,taps[0]);k.input("nahi",false);assertEquals(1,taps[0]);
          controls.commit("whatsapp",false,"",true);assertTrue(k.confirming);
          title.setText("Mummy");k.input("haan",false);assertEquals(1,taps[0]);
          title.setText("Papa");controls.commit("whatsapp",false,"",true);k.input("haan",false);
          assertEquals(2,taps[0]);advance(600);
          edit.setText("Aaj");controls.rememberDraft("whatsapp","Aaj","Papa");
          controls.commit("whatsapp",false,"Aaj",true,"Papa");assertEquals(3,taps[0]);advance(600);
          edit.setText("B");controls.rememberDraft("whatsapp","B","Papa");
          controls.commit("whatsapp",false,"B",true,"Other");assertEquals(3,taps[0]);
          edit.setText("");controls.type("whatsapp","cancelled",false,"",false);k.abort("Cancelled");advance(3500);
          assertEquals("",edit.getText().toString());
          a.set("quick",false);
          k.person(new People("Papa","9876543210"),Commands.parse("Papa ko WhatsApp pe bhejo Kal milte hain",""));
          assertTrue(k.confirming);assertTrue(k.question.contains("Papa"));
          k.input("haan",false);
          Intent intent=Shadows.shadowOf(a).getNextStartedActivity();
          assertEquals("Kal milte hain",intent.getData().getQueryParameter("text"));
          assertEquals("919876543210",intent.getData().getLastPathSegment());
          advance(2000);assertEquals(4,taps[0]);
          a.set("quick",true);k.ui=null;
          k.input("Text me type karo Main ghar aa gaya",false);advance(1500);
          assertEquals("Main ghar aa gaya",edit.getText().toString());assertEquals(4,taps[0]);
          k.input("Bhej do",false);advance(1000);assertEquals(4,taps[0]);
          k.ui=a;
          TestWindow.active=null;ctl.destroy();
      }
   }
   @Test public void conversation(){
       try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
           org.robolectric.android.controller.ServiceController<VoiceSession> ctl=Robolectric.buildService(VoiceSession.class).create();
           MainActivity a=flow.get();Kitty k=a.k;
           Shadows.shadowOf(k).grantPermissions(android.Manifest.permission.RECORD_AUDIO);
           k.session=ctl.get();a.set("mute",true);
           k.session.wakeChat=true;
           k.woke();advance(700);assertTrue(k.conversation);assertTrue(k.listening);
           k.retryVoice(true,"silence");assertTrue(k.continuous());assertFalse(k.listening);
           advance(440);assertTrue(k.listening);k.heard("Kitty battery kitni hai");
           advance(1000);assertTrue(k.listening);assertTrue(k.continuous());
           k.heard("time kya hai");advance(1000);assertTrue(k.listening);
           k.input("Bas Kitty",true);advance(1000);
           assertFalse(k.conversation);assertFalse(k.listening);
           k.session=null;k.interrupt();ctl.destroy();
       }
   }

   @Test @Config(shadows={TestWindow.class}) public void youtubePlayAndCancel(){
       try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
           org.robolectric.android.controller.ServiceController<ScreenControl> service=Robolectric.buildService(ScreenControl.class).create();
           MainActivity a=flow.get();ScreenControl ctl=service.get();ctl.onServiceConnected();a.set("access",true);
           AccessibilityNodeInfo root=yt(a,"root","",0);root.setClickable(false);root.setBoundsInScreen(new Rect(0,0,720,1440));
           AccessibilityNodeInfo ad=yt(a,"video_title","Kesariya | Sponsored",150);
           AccessibilityNodeInfo first=yt(a,"video_title","Kesariya Official Video • 4 minutes",250);
           AccessibilityNodeInfo second=yt(a,"video_title","Kesariya cover • 7 minutes",600);
           int[] clicks={0,0,0};
           int index=0;
           for(AccessibilityNodeInfo v:new AccessibilityNodeInfo[]{ad,first,second}){
               int i=index++;Shadows.shadowOf(v).setOnPerformActionListener((action,args)->{clicks[i]++;return true;});
               Shadows.shadowOf(root).addChild(v);
           }
           TestWindow.active=root;ctl.play("Kesariya",false);
           advance(450);assertEquals(0,clicks[1]);advance(400);assertArrayEquals(new int[]{0,1,0},clicks);
           advance(7000);assertArrayEquals(new int[]{0,1,0},clicks);
           ctl.play("Kesariya",false);advance(420);a.k.abort("cancel");advance(4500);
           assertArrayEquals(new int[]{0,1,0},clicks);
           TestWindow.active=null;service.destroy();
       }
   }
 
   private AccessibilityNodeInfo messenger(MainActivity a,String id,String text,boolean editor,int top){
       AccessibilityNodeInfo n=node(a,id,text,editor,top);
       n.setPackageName("com.facebook.orca");
       n.setViewIdResourceName("com.facebook.orca:id/"+id);
       return n;
   }
   @Test @Config(shadows={TestWindow.class}) public void messengerConfirmation(){
       try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
           MainActivity a=flow.get();Kitty k=a.k;
           org.robolectric.android.controller.ServiceController<ScreenControl> service=Robolectric.buildService(ScreenControl.class).create();
           ScreenControl ctl=service.get();ctl.onServiceConnected();a.set("access",true);
           AccessibilityNodeInfo root=messenger(a,"root","",false,0);
           root.setBoundsInScreen(new Rect(0,0,720,1440));
           AccessibilityNodeInfo search=messenger(a,"search","",true,60);
           AccessibilityNodeInfo result=messenger(a,"user_name","Riya",false,175);
           result.setClickable(true);search.setFocused(true);
           Shadows.shadowOf(root).addChild(search);Shadows.shadowOf(root).addChild(result);
           AccessibilityNodeInfo chat=messenger(a,"thread","",false,0);
           chat.setBoundsInScreen(new Rect(0,0,720,1440));
           AccessibilityNodeInfo title=messenger(a,"thread_title","Riya",false,70);
           AccessibilityNodeInfo edit=messenger(a,"composer_input","",true,1260);
           AccessibilityNodeInfo button=messenger(a,"send_button","Send",false,1270);
           button.setClickable(true);edit.setFocused(true);
           for(AccessibilityNodeInfo n:new AccessibilityNodeInfo[]{title,edit,button})Shadows.shadowOf(chat).addChild(n);
           int[] taps={0};
           for(AccessibilityNodeInfo field:new AccessibilityNodeInfo[]{search,edit}){
               Shadows.shadowOf(field).setOnPerformActionListener((action,args)->{
                   if(action!=AccessibilityNodeInfo.ACTION_SET_TEXT)return false;
                   field.setText(args.getCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE));return true;
               });
           }
           Shadows.shadowOf(result).setOnPerformActionListener((action,args)->{
               if(action!=AccessibilityNodeInfo.ACTION_CLICK||!"Riya".contentEquals(search.getText()))return false;
               TestWindow.active=chat;return true;
           });
           Shadows.shadowOf(button).setOnPerformActionListener((action,args)->{
               if(action!=AccessibilityNodeInfo.ACTION_CLICK)return false;
               taps[0]++;edit.setText("");return true;
           });
           TestWindow.active=root;
           k.input("Riya ko Messenger pe bhejo Kal milte hain",false);advance(2400);
           assertEquals("Kal milte hain",ScreenControl.content(edit));
           assertTrue(k.confirming);assertEquals(0,taps[0]);
           k.input("Haan",false);advance(1100);assertEquals(1,taps[0]);
           assertEquals("",ScreenControl.content(edit));
           edit.setText("New");ctl.rememberDraft("messenger","New","Riya");
           ctl.commit("messenger",false,"New",true);assertTrue(k.confirming);
           title.setText("Other");k.input("Haan",false);assertEquals(1,taps[0]);
           TestWindow.active=null;service.destroy();
       }
   }
   @Test public void chatAndCommandsTogether() throws Exception{
       try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
           MainActivity a=flow.get();Kitty k=a.k;
           assertTrue(k.chat.lines.isEmpty());assertEquals(View.VISIBLE,a.welcome.getVisibility());
           a.input.setText("Hi");a.submit();
           assertEquals(2,k.chat.lines.size());assertTrue(k.chat.lines.get(0).user);assertFalse(k.chat.lines.get(1).user);
           k.input("Mera naam Aadi hai",false);k.input("Mera naam kya hai?",false);
           assertEquals("Tumhara naam Aadi hai.",k.state);
           assertEquals(View.GONE,a.welcome.getVisibility());
           k.input("12 plus 8",false);k.input("aur times 3",false);
           assertEquals("20 times 3 = 60",k.state);
           a.page(2);a.page(0);assertEquals(10,k.chat.lines.size());
           int w=720,h=1440;
           a.root.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
           a.root.layout(0,0,w,h);advance(150);w=a.root.getWidth();h=a.root.getHeight();
           Bitmap pic=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
           a.root.draw(new Canvas(pic));
           try(FileOutputStream out=new FileOutputStream("build/android-tests/out/chat-"+Build.VERSION.SDK_INT+".png")){pic.compress(Bitmap.CompressFormat.PNG,100,out);}
           k.input("WhatsApp pe message bhejna hai",false);assertEquals("Kisko?",k.question);
           k.input("Riya",false);assertEquals("Kya likhun?",k.question);
           k.input("mat bhejna",false);assertNull(k.next);assertNull(Shadows.shadowOf(a).getNextStartedActivity());
           k.input("Riya ko Messenger pe message bhejna hai",false);assertEquals("Kya likhun?",k.question);
           k.input("Nahi",false);assertNull(k.next);assertNull(Shadows.shadowOf(a).getNextStartedActivity());
           k.input("YouTube pe Rangabati chalao",false);
           assertEquals("Rangabati",Shadows.shadowOf(a).getNextStartedActivity().getData().getQueryParameter("search_query"));
           k.newChat();assertEquals(0,k.chat.lines.size());assertEquals("",k.chat.name);
           assertEquals(View.VISIBLE,a.welcome.getVisibility());
           k.input("my password is test",false);assertTrue(k.chat.lines.isEmpty());
       }
   }
   @Test @Config(shadows={TestWindow.class}) public void whatsappListAndReply(){
       try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
           MainActivity a=flow.get();Kitty k=a.k;
           org.robolectric.android.controller.ServiceController<ScreenControl> service=Robolectric.buildService(ScreenControl.class).create();
           ScreenControl ctl=service.get();ctl.onServiceConnected();a.set("access",true);
           AccessibilityNodeInfo root=node(a,"list","",false,0);
           root.setBoundsInScreen(new Rect(0,0,720,1440));
           AccessibilityNodeInfo one=node(a,"conversations_row_contact_name","Riya",false,200);
           AccessibilityNodeInfo two=node(a,"conversations_row_contact_name","Rohan",false,400);
           AccessibilityNodeInfo preview=node(a,"message_text","Yeh private hai",false,260);
           one.setClickable(true);two.setClickable(true);preview.setClickable(true);
           for(AccessibilityNodeInfo n:new AccessibilityNodeInfo[]{two,preview,one})Shadows.shadowOf(root).addChild(n);
           AccessibilityNodeInfo chat=node(a,"thread","",false,0);
           chat.setBoundsInScreen(new Rect(0,0,720,1440));
           AccessibilityNodeInfo title=node(a,"conversation_contact_name","Riya",false,70);
           AccessibilityNodeInfo edit=node(a,"entry","",true,1260);
           AccessibilityNodeInfo button=node(a,"send","Send",false,1270);
           button.setClickable(true);edit.setFocused(true);
           for(AccessibilityNodeInfo n:new AccessibilityNodeInfo[]{title,edit,button})Shadows.shadowOf(chat).addChild(n);
           int[] taps={0,0};
           Shadows.shadowOf(edit).setOnPerformActionListener((action,args)->{
               if(action!=AccessibilityNodeInfo.ACTION_SET_TEXT)return false;
               edit.setText(args.getCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE));return true;
           });
           Shadows.shadowOf(one).setOnPerformActionListener((action,args)->{
               if(action!=AccessibilityNodeInfo.ACTION_CLICK)return false;
               taps[0]++;TestWindow.active=chat;return true;
           });
           Shadows.shadowOf(button).setOnPerformActionListener((action,args)->{
               if(action!=AccessibilityNodeInfo.ACTION_CLICK)return false;
               taps[1]++;edit.setText("");return true;
           });
           TestWindow.active=root;k.ui=null;ScreenControl.Page p=ctl.page("whatsapp");
           String offered=ctl.chats.describe(p,VisibleChats.rows(p));
           assertTrue(offered.contains("Riya, Rohan"));assertFalse(offered.contains("private"));
           k.input("uska inbox ja",false);assertEquals(0,taps[0]);assertTrue(k.state.contains("Naam ya number"));
           k.input("Riya ka inbox ja",false);advance(800);assertEquals(1,taps[0]);assertTrue(k.state.contains("Riya"));
           k.ui=a;k.input("usko Hlo bhej de",false);advance(1700);
           assertEquals("Hlo",ScreenControl.content(edit));assertTrue(k.confirming);assertEquals(0,taps[1]);
           k.input("bhej de",false);assertTrue(k.confirming);assertEquals(0,taps[1]);
           k.input("han bhej de",false);advance(500);assertEquals(1,taps[1]);assertEquals("",ScreenControl.content(edit));
           k.input("usko nahi bhejo",false);advance(1200);assertEquals(1,taps[1]);
           title.setText("Other");k.input("usko hello bhej de",false);advance(2000);
           assertEquals("",ScreenControl.content(edit));assertEquals(1,taps[1]);
           TestWindow.active=root;k.ui=null;ctl.chats.describe(ctl.page("whatsapp"),VisibleChats.rows(ctl.page("whatsapp")));
           two.setText("Someone");k.input("pehla kholo",false);advance(700);assertEquals(1,taps[0]);
           title.setText("Riya");k.input("pehla kholo",false);advance(700);assertEquals(2,taps[0]);
           TestWindow.active=null;k.ui=a;service.destroy();
       }
   }
   @Test public void guardAndPrivacy(){
       MusicGuard g=new MusicGuard();
       assertTrue(g.use(true,1000));assertTrue(g.use(false,2700));assertFalse(g.use(false,6500));
       g.clear();assertFalse(g.use(false,0));
       assertEquals("pause",MusicGuard.command("pause music"));
       assertEquals("back",MusicGuard.command("go back"));
       assertEquals("scroll up", MusicGuard.command("scroll up"));
       assertEquals("scroll down", MusicGuard.command("scroll down"));
       for(String x:new String[]{"play","play pause","haan","hello","next","send","[unk] pause music","pause","song","open whatsapp"})
          assertTrue(MusicGuard.command(x).isEmpty());
       assertTrue(DisplayReader.blocked("com.android.settings"));
       assertTrue(DisplayReader.blocked("com.my.bank.app"));
       assertFalse(DisplayReader.blocked("com.whatsapp"));
       assertTrue(DisplayReader.unsafe("my OTP is 123456"));
       String aloud=DisplayReader.summarize(java.util.Arrays.asList("Gallery","Gallery","OTP 1234","Photos"));
       assertFalse(aloud.contains("1234"));assertTrue(aloud.contains("Photos"));
       assertEquals("कौन सा गाना सुनना है?",ClearVoice.hindi("Kaunsa gaana sunna hai?"));
       assertTrue(ClearVoice.hindi("WhatsApp par A ko ye bhejun? “Bolo na”").contains("Bolo na"));
   }
   @Test @Config(shadows={TestWindow.class}) public void readOnlyWhenUnlocked(){
       try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
           MainActivity a=flow.get();Kitty k=a.k;
           org.robolectric.android.controller.ServiceController<ScreenControl> service=Robolectric.buildService(ScreenControl.class).create();
           ScreenControl ctl=service.get();ctl.onServiceConnected();a.set("access",true);
           AccessibilityNodeInfo root=node(a,"list","Photos",false,0);root.setPackageName("example.photos");
           TestWindow.active=root;assertTrue(DisplayReader.allowed(ctl.visible()));
           assertTrue(DisplayReader.labels(ctl.visible()).contains("Photos"));
           AccessibilityNodeInfo field=node(a,"entry","Secret",true,45);
           field.setPassword(true);field.setPackageName("example.photos");Shadows.shadowOf(root).addChild(field);
           assertFalse(DisplayReader.allowed(ctl.visible()));
           assertFalse(DisplayReader.labels(ctl.visible()).contains("Secret"));
           android.app.KeyguardManager key=(android.app.KeyguardManager)a.getSystemService(Context.KEYGUARD_SERVICE);
           Shadows.shadowOf(key).setKeyguardLocked(true);assertNull(ctl.visible());
           Shadows.shadowOf(key).setKeyguardLocked(false);a.set("access",false);assertNull(ctl.visible());
           TestWindow.active=null;service.destroy();
       }
   }
   @Test @Config(shadows={TestWindow.class}) public void visibleSwitchAndScroll(){
       try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
          MainActivity a=flow.get(); Kitty k=a.k;
          org.robolectric.android.controller.ServiceController<ScreenControl> ss=Robolectric.buildService(ScreenControl.class).create();
          ScreenControl ctl=ss.get();ctl.onServiceConnected();a.set("access",true);k.ui=null;
          AccessibilityNodeInfo root=node(a,"root","",false,0);root.setPackageName("org.example.reader");
          root.setBoundsInScreen(new Rect(0,0,720,1440));root.setScrollable(true);int[] actions={0,0,0};
          Shadows.shadowOf(root).setOnPerformActionListener((op,args)->{
            if(op==AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)actions[0]++;
            else if(op==AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)actions[1]++;else return false;
            return true;
          });
          AccessibilityNodeInfo tog=node(a,"toggle","Dark mode",false,200);
          tog.setPackageName("org.example.reader");tog.setClassName("android.widget.Switch");
          tog.setCheckable(true);tog.setClickable(true);
          Shadows.shadowOf(tog).setOnPerformActionListener((op,args)->{
             if(op!=AccessibilityNodeInfo.ACTION_CLICK)return false;
             tog.setChecked(!tog.isChecked());actions[2]++;return true;
          });
          Shadows.shadowOf(root).addChild(tog);TestWindow.active=root;
          k.input("scroll kar",false);advance(500);
          k.input("upar scroll kar",false);advance(500);
          assertArrayEquals(new int[]{1,1,0},actions);
          k.input("kya dikh raha hai",false);advance(500);
          k.input("usko on kar",false);advance(900);assertTrue(tog.isChecked());
          k.input("dark mode on kar",false);advance(900);assertEquals(1,actions[2]);
          k.input("dark mode off kar",false);advance(900);assertEquals(2,actions[2]);
          k.input("kya dikh raha hai",false);advance(500);tog.setText("Payments");
          k.input("usko on kar",false);advance(900);assertEquals(2,actions[2]);
          assertTrue(VisibleSwitch.option("Permission").isEmpty());
          tog.setText("Dark mode");
          AccessibilityNodeInfo other=node(a,"second","Autoplay",false,430);
          other.setPackageName("org.example.reader");other.setClassName("android.widget.Switch");
          other.setCheckable(true);other.setClickable(true);Shadows.shadowOf(root).addChild(other);
          k.input("usko on kar",false);advance(500);assertNotNull(k.next);
          tog.setBoundsInScreen(new Rect(10,270,420,320));
          k.input("dark mode",false);advance(900);assertEquals(2,actions[2]);
          k.input("usko on kar",false);advance(500);assertNotNull(k.next);
          k.input("dark mode",false);advance(900);assertEquals(3,actions[2]);assertTrue(tog.isChecked());
          k.input("usko off kar",false);advance(500);assertNotNull(k.next);
          k.input("nahi",false);advance(900);assertEquals(3,actions[2]);
          k.ui=a;TestWindow.active=null;ss.destroy();
       }
   }
   @Test public void switchLanguageOnEachTurn(){
       try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
          MainActivity a=flow.get();Kitty k=a.k;
          k.input("तुम कैसे हो",false);assertEquals("hi",k.language());
          k.input("ତୁମେ କେମିତି ଅଛ",false);assertEquals("or",k.language());assertTrue(k.state.contains("ଭଲ"));
          k.input("how are you",false);assertEquals("en",k.language());assertTrue(k.state.contains("doing well"));
          k.input("kya kar rahi ho",false);assertEquals("hi",k.language());
          k.turnHint="od-IN";k.input("hello",true);assertEquals("or",k.language());k.interrupt();
          for(String l:"en or ta te bn gu mr kn pa ml as ur doi mai".split(" ")){
              assertTrue(l,a.getResources().getIdentifier("kc_"+l+"_8","raw",a.getPackageName())!=0);
          }
       }
   }
    @Test @Config(shadows={TestWindow.class}) public void spokenBackAndWindowGuards(){
        try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
            MainActivity a=flow.get(); Kitty k=a.k;
            org.robolectric.android.controller.ServiceController<ScreenControl> service=Robolectric.buildService(ScreenControl.class).create();
            ScreenControl ctl=service.get();ctl.onServiceConnected();a.set("access",true);
            TestWindow.ops.clear();TestWindow.reject=0;
            AccessibilityNodeInfo root=node(a,"list","",false,0);root.setBoundsInScreen(new Rect(0,0,720,1440));
            TestWindow.active=root;k.ui=null;
            k.input("back kar",true);advance(500);
            assertEquals(java.util.Collections.singletonList(ScreenControl.GLOBAL_ACTION_BACK),TestWindow.ops);
            k.waitReply("Bhejun?",true,false,r->fail("Back must not confirm"));
            k.input("वापस आ जाओ",true);advance(400);assertNull(k.next);assertEquals(2,TestWindow.ops.size());
            TestWindow.reject=1;k.input("ବ୍ୟାକ୍ କର",true);advance(400);assertEquals(4,TestWindow.ops.size());
            TestWindow.reject=1;k.input("बैक कर दो",true);TestWindow.active=null;advance(400);assertEquals(5,TestWindow.ops.size());
            TestWindow.active=root;TestWindow.reject=1;k.input("go back",true);k.input("home page ja",false);advance(450);
            assertEquals(7,TestWindow.ops.size());assertEquals((Integer)ScreenControl.GLOBAL_ACTION_HOME,TestWindow.ops.get(6));
            a.set("access",false);k.input("back kar",false);assertEquals(7,TestWindow.ops.size());assertTrue(k.state.contains("Screen controls"));
            a.set("access",true);android.app.KeyguardManager key=(android.app.KeyguardManager)a.getSystemService(Context.KEYGUARD_SERVICE);
            Shadows.shadowOf(key).setKeyguardLocked(true);k.input("back kar",true);assertEquals(7,TestWindow.ops.size());
            Shadows.shadowOf(key).setKeyguardLocked(false);k.ui=a;a.page(2);k.input("back kar",false);assertEquals(0,a.tab);
            assertEquals("back",MusicGuard.command("back car"));assertEquals("back",MusicGuard.command("go back"));
            TestWindow.active=null;TestWindow.ops.clear();service.destroy();
        }
    }
    @Test public void addressBookRanking(){
        try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
            MainActivity a=flow.get();
            android.content.ContentProvider fake=new android.content.ContentProvider(){
                public boolean onCreate(){return true;}
                public String getType(android.net.Uri uri){return null;}
                public android.net.Uri insert(android.net.Uri uri,ContentValues values){throw new AssertionError();}
                public int delete(android.net.Uri uri,String q,String[] args){throw new AssertionError();}
                public int update(android.net.Uri uri,ContentValues v,String q,String[] args){throw new AssertionError();}
                public android.database.Cursor query(android.net.Uri uri,String[] fields,String where,String[] args,String order){
                    android.database.MatrixCursor rows=new android.database.MatrixCursor(fields);
                    rows.addRow(new Object[]{"Debasish Dash","9012300101","+919012300101"});
                    rows.addRow(new Object[]{"Debasish Dash","90123 00101",null});
                    rows.addRow(new Object[]{"Riya College","9012300202",null});
                    rows.addRow(new Object[]{"Riya Office","9012300303",null});
                    rows.addRow(new Object[]{"Ankit","9012300404",null});
                    rows.addRow(new Object[]{"Ankit","9012300505",null});
                    rows.addRow(new Object[]{"Prakash","*123#",null});
                    return rows;
                }
            };
            org.robolectric.shadows.ShadowContentResolver.registerProviderInternal(android.provider.ContactsContract.AUTHORITY,fake);
            for(String q:new String[]{"Debasish","Debasis","Debashish","Devashis","Debasish Dash","Debasihs Dash"}){
                java.util.List<People> p=People.find(a,q);assertEquals(q,1,p.size());
                assertEquals("919012300101",p.get(0).whatsapp());
            }
            assertEquals(2,People.find(a,"Ria").size());assertEquals(2,People.find(a,"Ankit").size());
            assertEquals(1,People.find(a,"riya office").size());
            assertTrue(People.find(a,"Arjun").isEmpty());assertTrue(People.find(a,"Prakash").isEmpty());
            assertTrue(People.find(a,"A").isEmpty());
            assertEquals(1,People.find(a,"Zee",java.util.Arrays.asList("Debasish")).size());
            if(Build.VERSION.SDK_INT>=29){
                for(String q:new String[]{"रिया","ରିୟା"})assertEquals(q+"/"+People.latin(q),2,People.find(a,q).size());
            }
        }
    }
    @Test public void fuzzyChoiceAndCancel(){
        try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
            MainActivity a=flow.get(); Kitty k=a.k;People p=new People("Debasish Dash","9012300101");
            Commands c=Commands.parse("Debasis ko WhatsApp pe Hello bhej de","");
            k.choose(java.util.Collections.singletonList(p),c,"Debasis");
            assertTrue(k.confirming);assertTrue(k.question.contains("Debasish Dash"));assertTrue(k.question.contains("0101"));
            assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            k.input("nahi",false);assertNull(Shadows.shadowOf(a).getNextStartedActivity());
            k.choose(java.util.Collections.singletonList(p),c,"Debasis");k.input("haan wahi",false);
            Intent draft=Shadows.shadowOf(a).getNextStartedActivity();assertNotNull(draft);
            assertEquals("/919012300101",draft.getData().getPath());assertEquals("Hello",draft.getData().getQueryParameter("text"));
            java.util.List<People> multiple=java.util.Arrays.asList(new People("Riya College","9012300202"),new People("Riya Office","9012300303"));
            for(String s:new String[]{"dusra wala","number 2","second","ଦୁଇ","दूसरा","Riya Office","0303"})
                assertEquals(s,1,Kitty.whichContact(multiple,s));
            assertEquals(-1,Kitty.whichContact(multiple,"haan"));
            k.choose(multiple,Commands.parse("Ria ko hello bhej de",""),"Ria");assertNotNull(k.next);
            assertNull(Shadows.shadowOf(a).getNextStartedActivity());k.input("dusra wala",false);
            Intent right=Shadows.shadowOf(a).getNextStartedActivity();
            assertEquals("/919012300303",right.getData().getPath());assertEquals("hello",right.getData().getQueryParameter("text"));
        }
    }
    @Test public void localVoiceWithoutKeys(){
        try(org.robolectric.android.controller.ActivityController<MainActivity> flow=Robolectric.buildActivity(MainActivity.class).setup()){
            MainActivity a=flow.get(); Kitty k=a.k;
            assertFalse(k.cloud("natural"));assertFalse(k.googleAI());
            for(String s:new String[]{"Kya likhun?","Kya yahi contact hai?","Kiski chat kholun?","Kitty ki awaaz suno.","Contact nahi mila. Poora naam ya number bolo.","Haan, sun rahi hoon. Bolo na.","Naam aur message sahi hain? Bhej doon?"})
                assertTrue(s,k.offlineClip("hi",s)!=0);
            assertTrue(k.offlineClip("en","Is that the right contact?")!=0);
            assertTrue(k.offlineClip("or","କାହାର ଚାଟ୍ ଖୋଲିବି?")!=0);
            a.set("slow",true);assertTrue(k.offlineClip("hi","Kitty ki awaaz suno.")!=0);
            k.input("क्या तुम मेरी दोस्त हो",false);
            k.input("खाना खाया",false);assertTrue(k.state.contains("Tumne khaya"));assertTrue(k.offlineClip("hi",k.state)!=0);
        }
    }
}
