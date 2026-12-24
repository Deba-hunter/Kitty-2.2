package in.kitty.talk;

import android.media.MediaDataSource;
import android.media.MediaPlayer;
import android.util.Base64;
import java.util.Arrays;

/** Optional speech for public preview / non-private AI answers only. No file on disk. */
final class Neural {
    static final class Clip extends MediaDataSource {
        private final byte[] data;
        Clip(byte[] bytes){data=bytes;}
        public int readAt(long offset,byte[] buffer,int start,int len){
            if(offset<0||offset>=data.length)return -1;
            int n=Math.min(len,data.length-(int)offset);
            System.arraycopy(data,(int)offset,buffer,start,n);return n;
        }
        public long getSize(){return data.length;}
        public void close(){Arrays.fill(data,(byte)0);}
    }
    static void request(Kitty k,String text,String lang,String tag){
        final boolean[] waiting={true};
        Runnable fallback=()->{
            if(!waiting[0])return;
            waiting[0]=false;
            if(tag.equals(String.valueOf(k.utterance))&&k.afterSpeech!=null){
                k.stopAudio();if(k.locked()){k.spoken(tag);return;}
                k.localSpeech(text,tag);
            }
        };
        k.h.postDelayed(fallback,6500);
        k.io.execute(()->{
            try{
                if(!k.cloud("natural")||k.locked())throw new IllegalStateException();
                String encoded=k.brain.speak(k.vault.api(),text,lang,k.pref("slow"));
                final byte[] data=Base64.decode(encoded,Base64.DEFAULT);
                k.h.post(()->{
                    if(!waiting[0]||!tag.equals(String.valueOf(k.utterance))||k.locked()||!k.cloud("natural")||k.pref("mute")){
                        Arrays.fill(data,(byte)0);fallback.run();return;
                    }
                    try{
                        MediaPlayer player=new MediaPlayer();k.promptAudio=player;
                        player.setDataSource(new Clip(data));
                        player.setOnPreparedListener(p->{
                            if(p!=k.promptAudio||!waiting[0])return;
                            if(k.locked()){fallback.run();return;}
                            try{
                                p.start();waiting[0]=false;k.h.removeCallbacks(fallback);
                                k.h.postDelayed(()->{if(k.promptAudio==p){k.stopAudio();k.spoken(tag);}},Math.max(6000,p.getDuration()+1500));
                            }catch(RuntimeException e){fallback.run();}
                        });
                        player.setOnCompletionListener(p->{if(k.promptAudio==p){k.stopAudio();k.spoken(tag);}});
                        player.setOnErrorListener((p,a,b)->{if(p==k.promptAudio){if(waiting[0])fallback.run();else{k.stopAudio();k.spoken(tag);}}return true;});
                        player.prepareAsync();
                    }catch(Exception e){fallback.run();}
                });
            }catch(Exception e){k.h.post(fallback);}
        });
    }
}
