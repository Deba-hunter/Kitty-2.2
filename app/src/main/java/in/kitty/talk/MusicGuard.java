package in.kitty.talk;

import android.os.SystemClock;
import static in.kitty.talk.Commands.Kind;

/** Never auto-resume and never use a play/pause toggle. During music use one local recorder. */
final class MusicGuard {
    static final String GRAMMAR="[\"scroll up\",\"scroll down\",\"pause music\",\"pause song\",\"kitty pause\",\"next song\",\"next track\",\"previous song\",\"go back\",\"back car\",\"back button\",\"go home\",\"stop listening\",\"hey kitty\",\"hello kitty\",\"voice command\",\"[unk]\"]";
    static String command(String words){
        switch(words){
            case "scroll up":case "scroll down":return words;
            case "pause music":case "pause song":case "kitty pause":return "pause";
            case "next song":case "next track":return "next";
            case "previous song":return "previous";
            case "go back":case "back car":case "back button":return "back";
            case "go home":return "home";
            case "stop listening":return "stop listening";
            case "hey kitty":case "hello kitty":case "voice command":return "kitty";
            default:return "";
        }
    }
    private long until;
    boolean armed;
    void expect(){until=SystemClock.elapsedRealtime()+14000;}
    boolean use(boolean active,long now){
        if(active)until=Math.max(until,now+5000);
        return now<until;
    }
    void clear(){armed=false;until=0;}
}
