package in.kitty.talk;

import java.util.*;

/** Language of the current turn, independent of the label used for the AI provider. */
final class India {
    static final List<String> KEYS=Arrays.asList("hello","search","type","who","yes","unknown","incoming","saved","song","next","confirm","sent","cancel","choose","typed","screen");
    static final Map<String,String[]> phrases=new LinkedHashMap<>();
    static void row(String data){String[] parts=data.split("\\|");phrases.put(parts[0],Arrays.copyOfRange(parts,1,parts.length));}
    static {
        row("or|କୁହ ନା|କ’ଣ ଖୋଜିବି?|କ’ଣ ଲେଖିବି?|କାହାକୁ?|ହଁ ନା ନାହିଁ?|ଅଜଣା ନମ୍ବର|ଫୋନ୍ କରିଛନ୍ତି। ଉଠାଇବି କି?|ମନେ ରଖିଲି।|କେଉଁ ଗୀତ ଶୁଣିବ?|ଏବେ କ’ଣ କରିବି?|ପଠାଇ ଦେବି କି?|ପଠାଇବା ବଟନ୍ ଦବାଇଲି।|ପଠାଇଲି ନାହିଁ।|କାହାର ଚାଟ୍ ଖୋଲିବି?|ଲେଖିଦେଲି।|ସ୍କ୍ରିନରେ ଦେଖାଯାଉଛି।");
        row("en|Go ahead.|What should I search for?|What should I type?|Who is it for?|Yes or no?|Unknown number|is calling. Should I answer?|I'll remember that.|Which song would you like to hear?|What would you like me to do next?|Should I send it?|I tapped send.|I didn't send it.|Whose chat should I open?|I've typed it.|Here's what I can see.");
        row("te|చెప్పండి|ఏం వెతకాలి?|ఏం రాయాలి?|ఎవరికి?|అవునా కాదా?|తెలియని నంబర్|నుంచి కాల్ వస్తోంది. ఎత్తాలా?|గుర్తుపెట్టుకున్నాను.|ఏ పాట వినాలి?|ఇప్పుడు ఏం చేయాలి?|పంపించనా?|పంపే బటన్ నొక్కాను.|పంపలేదు.|ఎవరి చాట్ తెరవాలి?|రాశాను.|తెరపై కనిపిస్తున్నవి.");
        row("ta|சொல்லுங்கள்|என்ன தேட வேண்டும்?|என்ன எழுத வேண்டும்?|யாருக்கு?|ஆம் அல்லது இல்லை?|தெரியாத எண்|அழைக்கிறார். எடுக்கவா?|நினைவில் வைத்தேன்.|எந்தப் பாடல் கேட்க வேண்டும்?|அடுத்து என்ன செய்ய வேண்டும்?|அனுப்பவா?|அனுப்பும் பொத்தானை அழுத்தினேன்.|அனுப்பவில்லை.|யாருடைய உரையாடலைத் திறக்க வேண்டும்?|எழுதி விட்டேன்.|திரையில் தெரிவது.");
        row("bn|বলো|কী খুঁজব?|কী লিখব?|কাকে?|হ্যাঁ নাকি না?|অচেনা নম্বর|থেকে ফোন এসেছে। ধরব?|মনে রাখলাম।|কোন গান শুনবে?|এখন কী করব?|পাঠিয়ে দেব?|পাঠানোর বোতাম চাপলাম।|পাঠাইনি।|কার চ্যাট খুলব?|লিখে দিলাম।|স্ক্রিনে দেখছি।");
        row("mr|बोला ना|काय शोधू?|काय लिहू?|कोणाला?|हो की नाही?|अनोळखी नंबर|कडून फोन आला आहे. उचलू का?|लक्षात ठेवलं.|कोणतं गाणं ऐकायचं आहे?|आता काय करू?|पाठवू का?|पाठवण्याचे बटण दाबले.|पाठवलं नाही.|कोणाचं चॅट उघडू?|लिहिलं.|स्क्रीनवर दिसत आहे.");
        row("gu|બોલો|શું શોધું?|શું લખું?|કોને?|હા કે ના?|અજાણ્યો નંબર|નો ફોન છે. ઉપાડું?|યાદ રાખ્યું.|કયું ગીત સાંભળવું છે?|હવે શું કરું?|મોકલી દઉં?|મોકલવાનું બટન દબાવ્યું.|મોકલ્યું નથી.|કોની ચેટ ખોલું?|લખી દીધું.|સ્ક્રીન પર દેખાય છે.");
        row("kn|ಹೇಳಿ|ಏನು ಹುಡುಕಲಿ?|ಏನು ಬರೆಯಲಿ?|ಯಾರಿಗೆ?|ಹೌದಾ ಇಲ್ಲವಾ?|ಅಪರಿಚಿತ ಸಂಖ್ಯೆ|ಕರೆ ಬಂದಿದೆ. ಸ್ವೀಕರಿಸಲೇ?|ನೆನಪಿಟ್ಟುಕೊಂಡೆ.|ಯಾವ ಹಾಡು ಕೇಳಬೇಕು?|ಈಗ ಏನು ಮಾಡಲಿ?|ಕಳುಹಿಸಲೇ?|ಕಳುಹಿಸುವ ಬಟನ್ ಒತ್ತಿದೆ.|ಕಳುಹಿಸಿಲ್ಲ.|ಯಾರ ಚಾಟ್ ತೆರೆಯಲಿ?|ಬರೆದಿದ್ದೇನೆ.|ಪರದೆಯಲ್ಲಿ ಕಾಣುತ್ತಿದೆ.");
        row("ml|പറയൂ|എന്ത് തിരയണം?|എന്ത് എഴുതണം?|ആർക്ക്?|അതോ അല്ലയോ?|അറിയാത്ത നമ്പർ|വിളിക്കുന്നു. എടുക്കട്ടെ?|ഓർത്തുവെച്ചു.|ഏത് പാട്ട് കേൾക്കണം?|ഇനി എന്ത് ചെയ്യണം?|അയക്കട്ടെ?|അയക്കാനുള്ള ബട്ടൺ അമർത്തി.|അയച്ചില്ല.|ആരുടെ ചാറ്റ് തുറക്കണം?|എഴുതി.|സ്ക്രീനിൽ കാണുന്നത്.");
        row("pa|ਦੱਸੋ ਜੀ|ਕੀ ਲੱਭਾਂ?|ਕੀ ਲਿਖਾਂ?|ਕਿਸ ਨੂੰ?|ਹਾਂ ਜਾਂ ਨਾਂ?|ਅਣਜਾਣ ਨੰਬਰ|ਤੋਂ ਫੋਨ ਆਇਆ ਹੈ। ਚੁੱਕਾਂ?|ਯਾਦ ਰੱਖ ਲਿਆ।|ਕਿਹੜਾ ਗੀਤ ਸੁਣਨਾ ਹੈ?|ਹੁਣ ਕੀ ਕਰਾਂ?|ਭੇਜ ਦਿਆਂ?|ਭੇਜਣ ਵਾਲਾ ਬਟਨ ਦੱਬ ਦਿੱਤਾ।|ਨਹੀਂ ਭੇਜਿਆ।|ਕਿਸ ਦੀ ਚੈਟ ਖੋਲ੍ਹਾਂ?|ਲਿਖ ਦਿੱਤਾ।|ਸਕਰੀਨ ਤੇ ਦਿਸ ਰਿਹਾ ਹੈ।");
        row("as|কোৱা|কি বিচাৰিম?|কি লিখিম?|কাক?|হয় নে নহয়?|অচিনাকি নম্বৰ|ফোন আহিছে। ধৰোঁনে?|মনত ৰাখিলোঁ।|কোনটো গান শুনিবা?|এতিয়া কি কৰিম?|পঠিয়াই দিওঁনে?|পঠিওৱা বুটামটো টিপিলোঁ।|নপঠিয়ালোঁ।|কাৰ চাট খোলিম?|লিখি দিলোঁ।|পৰ্দাত দেখা গৈছে।");
        row("ur|بولیں|کیا تلاش کروں؟|کیا لکھوں؟|کس کو؟|ہاں یا نہیں؟|نامعلوم نمبر|سے فون آیا ہے۔ اٹھاؤں؟|یاد رکھ لیا۔|کون سا گانا سننا ہے؟|اب کیا کروں؟|بھیج دوں؟|بھیجنے کا بٹن دبا دیا۔|نہیں بھیجا۔|کس کی چیٹ کھولوں؟|لکھ دیا۔|سکرین پر یہ نظر آ رہا ہے۔");
        row("mai|बाजू|की खोजी?|की लिखी?|केकरा?|हँ वा नहि?|अनचिन्हार नम्बर|सँ फोन आयल अछि। उठाबी?|मोन राखलहुँ।|कोन गीत सुनब?|आब की करी?|पठा दी?|पठेबाक बटन दबेलहुँ।|नहि पठेलहुँ।|केकर चैट खोली?|लिखि देलहुँ।|स्क्रीन पर देखाइत अछि।");
        row("doi|दस्सो|केह् तुप्पां?|केह् लिखां?|कुस गी?|हां जां ना?|अनजान नंबर|दा फोन आया ऐ। चुक्कां?|चेता रक्खेआ।|केह्ड़ा गाना सुनना ऐ?|हुन केह् करां?|भेजी देआं?|भेजने दा बटन दबाया।|नेईं भेजेआ।|कुस दी चैट खोलां?|लिखी दित्ता।|स्क्रीन पर दिक्खा करदा ऐ।");
        row("ne|भन्नुहोस्|के खोजूँ?|के लेखूँ?|कसलाई?|हो कि होइन?|अपरिचित नम्बर|बाट फोन आयो। उठाऊँ?|सम्झिएँ।|कुन गीत सुन्नुहुन्छ?|अब के गरूँ?|पठाऊँ?|पठाउने बटन थिचेँ।|पठाइनँ।|कसको च्याट खोलूँ?|लेखेँ।|स्क्रिनमा देखिएको छ।");
        row("kok|सांगात|कितें सोदूं?|कितें बरयूं?|कोणाक?|हय वा ना?|अनोळखी नंबर|फोन आयला. घेवं?|याद दवरलें.|खंयचें गीत आयकपाचें?|आतां कितें करूं?|धाडूं काय?|धाडपाचें बटण दामलें.|धाडलें ना.|कोणाची चॅट उगडूं?|बरयलें.|स्क्रीनाचेर दिसता.");
        row("ks|وَنِو|کیا ژھانڈٕ؟|کیا لیٚکھٕ؟|کَس؟|آ یا نا؟|غٲر مانوس نمبر|فون چھُ آمُت۔ تُلٕ؟|یاد تھووُم۔|کُس گیٖو بوزیو؟|وَنۍ کیا کرٕ؟|سوزٕ؟|بٹن دبووُم۔|نہٕ سوزُم۔|کَمِ سُنٛد چیٹ کھولٕ؟|لیوکھُم۔|سکرین پٮ۪ٹھ چھُ یِہ ہاوان۔");
        row("sd|ٻڌايو|ڇا ڳوليان؟|ڇا لکان؟|ڪنهن کي؟|ها يا نه؟|اڻڄاتل نمبر|فون آيو آهي، کڻان؟|ياد رکيم.|ڪهڙو گانو ٻڌندؤ؟|هاڻي ڇا ڪريان؟|موڪليان؟|موڪلڻ جو بٽڻ دٻايم.|نه موڪليو.|ڪنهن جي چيٽ کولان؟|لکي ڇڏيو.|اسڪرين تي ڏسجي ٿو.");
        row("sa|वदतु|किं अन्वेषयामि?|किं लिखामि?|कस्मै?|आम् अथवा न?|अज्ञातसङ्ख्या|दूरभाषः आगतः। स्वीकरोमि किम्?|स्मृतम्।|किं गीतं श्रोतुमिच्छति?|अधुना किं करोमि?|प्रेषयामि किम्?|प्रेषणबटनं नुदितम्।|न प्रेषितम्।|कस्य संवादम् उद्घाटयामि?|लिखितम्।|पटले दृश्यते।");
        row("sat|ᱢᱮᱱ ᱢᱮ|ᱪᱮᱫ ᱥᱮᱸᱫᱽᱨᱟᱭᱟᱹᱧ?|ᱪᱮᱫ ᱚᱞᱟᱹᱧ?|ᱚᱠᱚᱭ ᱴᱷᱮᱱ?|ᱦᱚᱭ ᱥᱮ ᱵᱟᱝ?|ᱵᱟᱝ ᱵᱟᱰᱟᱭ ᱱᱚᱢᱵᱚᱨ|ᱯᱷᱚᱱ ᱦᱤᱡᱩᱜ ᱠᱟᱱᱟ|ᱩᱭᱦᱟᱹᱨ ᱫᱚᱦᱚ ᱠᱮᱜᱼᱟᱹᱧ|ᱚᱠᱟ ᱥᱮᱨᱮᱧ?|ᱱᱤᱛ ᱪᱮᱫ ᱪᱮᱠᱟᱭᱟᱹᱧ?|ᱠᱩᱞᱟᱹᱧ?|ᱵᱩᱛᱟᱹᱢ ᱞᱤᱱ ᱠᱮᱜᱼᱟᱹᱧ|ᱵᱟᱝ ᱠᱩᱞ ᱟᱠᱟᱱᱟ|ᱚᱠᱚᱭ ᱨᱮᱱᱟᱜ ᱪᱮᱴ?|ᱚᱞ ᱠᱮᱜᱼᱟᱹᱧ|ᱥᱠᱨᱤᱱ ᱨᱮ");
        row("mni|ꯍꯥꯏꯕꯤꯌꯨ|ꯀꯔꯤ ꯊꯤꯒꯅꯤ?|ꯀꯔꯤ ꯏꯒꯅꯤ?|ꯀꯅꯥꯗꯥ?|ꯍꯣꯌ ꯅꯠꯇ꯭ꯔꯒ ꯅꯠꯇꯦ?|ꯁꯛꯈꯪꯗꯕ ꯅꯝꯕꯔ|ꯐꯣꯟ ꯂꯥꯛꯂꯤ|ꯅꯤꯡꯁꯤꯡꯂꯦ|ꯀꯔꯝꯕ ꯏꯁꯩ ꯇꯥꯒꯅꯤ?|ꯍꯧꯖꯤꯛ ꯀꯔꯤ ꯇꯧꯒꯅꯤ?|ꯊꯥꯒꯗ꯭ꯔꯥ?|ꯕꯇꯟ ꯅꯝꯂꯦ|ꯊꯥꯗꯦ|ꯀꯅꯥꯒꯤ ꯆꯦꯠ ꯍꯥꯡꯒꯅꯤ?|ꯏꯔꯦ|ꯁ꯭ꯀ꯭ꯔꯤꯟꯗꯥ");
        row("brx|बुं|मा नागिरगोन?|मा लिरगोन?|सोरनो?|नंगौ ना नङा?|मिथियै नम्बर|फन फैदों। लागोन नामा?|गोसोआव लाखिबाय।|मबे मेथाइ खोनासंगोन?|दा मा खालामगोन?|दैथाय हरगोन नामा?|बुटाम नारसिनबाय।|दैथाय हराखै।|सोरनि चेट खेवनांगौ?|लिरबाय।|स्क्रिनआव नुदों।");
        row("hi|बोलो ना|क्या सर्च करूँ?|क्या लिखूँ?|किसको?|हाँ या नहीं?|अनजान नंबर|का कॉल आया है। उठाऊँ?|याद रख लिया।|कौन सा गाना सुनना है?|अब क्या करूँ?|पक्का भेजूँ? हाँ या नहीं बोलो।|भेजने का बटन दबाया।|मैसेज नहीं भेजा।|किसकी चैट खोलूँ?|लिख दिया।|स्क्रीन पर ये दिख रहा है।");
    }
    static String phrase(String lang,String key){
        String[] words=phrases.get(lang);int i=KEYS.indexOf(key);
        return (words==null?phrases.get("en"):words)[Math.max(0,i)];
    }
    static int clipIndex(String lang,String text){
        String[] words=phrases.get(lang);
        return words==null?-1:Arrays.asList(words).indexOf(text);
    }
    static String detect(String text,String hint,String previous){
        String explicit=hint.toLowerCase(Locale.ROOT).split("[-_]")[0].replaceFirst("^od$","or");
        if(phrases.containsKey(explicit))return explicit;
        String s=text.toLowerCase(Locale.ROOT).trim();
        if(s.matches("(?s).*[\u0b00-\u0b7f].*"))return "or";
        if(s.matches("(?s).*[\u0b80-\u0bff].*"))return "ta";
        if(s.matches("(?s).*[\u0c00-\u0c7f].*"))return "te";
        if(s.matches("(?s).*[\u0c80-\u0cff].*"))return "kn";
        if(s.matches("(?s).*[\u0d00-\u0d7f].*"))return "ml";
        if(s.matches("(?s).*[\u0a00-\u0a7f].*"))return "pa";
        if(s.matches("(?s).*[\u0a80-\u0aff].*"))return "gu";
        if(s.matches("(?s).*[\u1c50-\u1c7f].*"))return "sat";
        if(s.matches("(?s).*[\uabc0-\uabff].*"))return "mni";
        if(s.matches("(?s).*[\u0980-\u09ff].*"))return previous.matches("as|mni")?previous:s.matches("(?s).*[ৰৱ].*")?"as":"bn";
        if(s.matches("(?s).*[\u0600-\u06ff].*"))return previous.matches("sd|ks")?previous:"ur";
        if(s.matches("(?s).*[\u0900-\u097f].*")){
            if(s.matches("(?s).*(काय|आहे|आणि|उघडा|सांगा|कसे).*"))return "mr";
            if(s.matches("(?s).*(हुनुहुन्छ|गर्नुहोस्|खोल्नुहोस्).*"))return "ne";
            return previous.matches("mai|brx|kok|doi|sa|ne|mr")&&!s.matches("(?s).*(क्या|खोलो|करो|है|मुझे).*")?previous:"hi";
        }
        if(s.matches("(?s).*\\b(mora|mo|kouthi|kemiti|achha ki|khola|karantu|kuhantu|odia|lekha|kariba|kaha ku|khojantu)\\b.*"))return "or";
        if(s.matches("(?s).*\\b(karo|kaise|kaisi|mujhe|bol|bolo|batao|kya|kia|khol|kholo|chala|chalao|bhej|bhejo|likh|likho|haan|nahi|hai|kar|kr|gaana|gana|usko|kaun|bajao|tum|mere|mera)\\b.*"))return "hi";
        if(s.matches("(?s).*\\b(what|where|how|when|who|open|please|search|could|send|write|tell|show|play|hello|i|you|your|yes|thanks|english|good morning|good night|goodnight|bye|scroll down|scroll up|turn it|turn on|turn off)\\b.*"))return "en";
        return previous.isEmpty()?"hi":previous;
    }
    static String localize(String lang,String s){
        if(lang.equals("hi"))return s;
        String adapted=OfflineReplies.local(lang,s);
        if(!adapted.equals(s))return adapted;
        if(lang.equals("or")||lang.equals("en")){
            boolean od=lang.equals("or");
            if(s.startsWith("Kaunsa switch? "))return (od?"କେଉଁ ସ୍ୱିଚ୍? ":"Which switch? ")+s.substring("Kaunsa switch? ".length());
            if(s.equals("Koi supported switch nahi mila."))return od?"କୌଣସି ସ୍ୱିଚ୍ ମିଳିଲା ନାହିଁ।":"I couldn't find a switch I can use.";
            if(s.equals("Screen move nahi hui.")||s.equals("Screen scroll nahi hui."))return od?"ଏଠି ସ୍କ୍ରୋଲ୍ ହେଲା ନାହିଁ।":"I couldn't scroll here.";
            if(s.equals("Yeh screen private hai ya text available nahi hai."))return od?"ଏହି ସ୍କ୍ରିନ୍ ପଢ଼ି ପାରୁନାହିଁ।":"I can't read this screen.";
            if(s.equals("Screen ka text clear nahi hai."))return od?"ଲେଖା ସ୍ପଷ୍ଟ ନାହିଁ।":"I couldn't read the text.";
            if(s.equals("Switch confirm nahi hua."))return od?"ସ୍ୱିଚ୍ ବଦଳାଇଲି ନାହିଁ।":"I couldn't confirm the switch. Nothing changed.";
            if(s.matches("(Dark mode|Autoplay|Captions|Repeat|Shuffle|Auto rotate|Reading mode|Night light|Sound) (pehle se )?(on|off) hai[.]")){
                boolean on=s.contains(" on ");boolean already=s.contains(" pehle se ");
                String label=s.substring(0,s.indexOf(already?" pehle se ":on?" on ":" off "));
                return od?label+(already?" ଆଗରୁ":"")+(on?" ଚାଲୁ ଅଛି।":" ବନ୍ଦ ଅଛି।"):label+" is "+(already?"already ":"")+(on?"on.":"off.");
            }
        }
        if(s.equals("Bolo na")||s.equals("बोलो ना"))return phrase(lang,"hello");
        if(s.equals("Kya likhun?"))return phrase(lang,"type");
        if(s.equals("Kya search karun?"))return phrase(lang,"search");
        if(s.equals("Kisko?"))return phrase(lang,"who");
        if(s.equals("Kaunsa gaana sunna hai?"))return phrase(lang,"song");
        if(s.equals("Pakka bhejun? Haan ya nahi bolo."))return phrase(lang,"confirm");
        if(s.equals("Send dabaya."))return phrase(lang,"sent");
        if(s.equals("Send cancel kiya.")||s.equals("Cancel kiya."))return phrase(lang,"cancel");
        if(s.equals("Text likh diya.")||s.equals("Text likh diya. Check kar lo.")||s.equals("Search likh di."))return phrase(lang,"typed");
        if(s.equals("Kiska inbox? Naam ya number bolo.")||s.equals("Ek se zyada naam mile. List ka number bolo.")||s.equals("Ye naam nahi mila. Poora naam ya list ka number bolo."))return phrase(lang,"choose");
        if(s.startsWith("Mujhe ")&&s.endsWith(" dikh rahe hain. Kiski chat kholun?"))return s.substring(6,s.lastIndexOf(" dikh rahe hain."))+". "+phrase(lang,"choose");
        if(s.endsWith(" ki chat khuli hai. Kya likhun?"))return s.substring(0,s.lastIndexOf(" ki chat khuli hai."))+". "+phrase(lang,"type");
        if(s.endsWith(" khol rahi hoon. Ab kya karun?"))return phrase(lang,"next");
        if(s.endsWith(" khol rahi hoon."))return s.substring(0,s.lastIndexOf(" khol rahi hoon."));
        if(s.startsWith("Screen par ye dikh raha hai."))return phrase(lang,"screen")+s.substring("Screen par ye dikh raha hai.".length());
        if(s.indexOf(" par ")>=0 && s.indexOf(" ko ye bhejun? “")>s.indexOf(" par ")+5){
            String recipient=s.substring(s.indexOf(" par ")+5,s.indexOf(" ko ye bhejun? “"));
            return recipient+". "+s.substring(s.indexOf("“"))+" "+phrase(lang,"confirm");
        }
        if(s.startsWith("Is sawaal ke liye Setup"))return lang.equals("or")?"ପ୍ରଶ୍ନ ପାଇଁ ସେଟଅପ୍ ରେ ଏଆଇ ଚାଲୁ କର।":"Turn on AI in Setup to ask general questions.";
        if(s.equals("Main badhiya hoon! Tum kaise ho?")||s.equals("I’m doing well! How are you?"))return lang.equals("or")?"ମୁଁ ଭଲ ଅଛି। ତୁମେ କେମିତି ଅଛ?":lang.equals("en")?"I'm doing well! How are you?":phrase(lang,"hello");
        if(s.startsWith("Main Kitty hoon,")||s.startsWith("I’m Kitty,"))return lang.equals("or")?"ମୁଁ କିଟି। କୁହ ନା।":lang.equals("en")?"I'm Kitty, your voice assistant.":"Kitty. "+phrase(lang,"hello");
        if(s.startsWith("Kabhi bhi!"))return lang.equals("or")?"ଆଉ କ’ଣ କରିବି?":lang.equals("en")?"You're welcome!":phrase(lang,"next");
        return s;
    }
    static boolean neural(String lang){return lang.matches("hi|or|en|mr|ta|te|kn|ml|pa|bn|gu");}
}
