package in.kitty.talk;

/** Bundled synthetic phrases and their spoken forms. No keys or runtime downloads needed. */
final class OfflineReplies {
    private OfflineReplies(){}
    static String id(String text){
        switch(text){
            case "Kitty ki awaaz suno.":return "preview";
            case "Theek hai.":return "ready";
            case "Haan, sun rahi hoon. Bolo na.":return "listen";
            case "Kya yahi contact hai?":return "pick";
            case "Kiski chat kholun?":return "list";
            case "Naam aur message sahi hain? Bhej doon?":return "check";
            case "Kaunsa number?":return "number";
            case "Contact nahi mila. Poora naam ya number bolo.":return "no_name";
            case "Contact select nahi hua.":return "choose";
            case "Setup mein Contacts allow karo ya number bolo.":return "contacts";
            case "Setup mein Screen controls allow karo. Phir se command bolo.":return "controls";
            case "Navigation nahi hui. Setup mein Back test chalao.":return "back";
            case "Screen controls disconnect hain. Accessibility mein Kitty 2.2 dobara on karo.":return "cut";
            case "WhatsApp khula hai. Chat ke naam clear nahi hain. Kiska inbox kholun?":return "empty";
            case "WhatsApp ki Chats tab kholo aur ‘naam batao’ bolo.":return "repeat";
            case "WhatsApp khol rahi hoon.":return "whats";
            case "WhatsApp khol rahi hoon. Ab kya karun?":return "whatnext";
            case "YouTube khol rahi hoon.":return "yt";
            case "YouTube Music khol rahi hoon.":return "ytm";
            case "Kaunsa gaana chalaun?":return "whichsong";
            case "Screen par ye dikh raha hai.":return "show";
            case "Yeh screen private hai ya text available nahi hai.":return "protect";
            case "Screen ka text clear nahi hai.":return "nothing";
            case "Screen move nahi hui.":return "scroll";
            case "Koi supported switch nahi mila.":return "switch";
            case "Purana draft hai. Chat check karo.":return "busy";
            case "Draft ready. Bhejna hai toh ‘bhej do’ bolo.":return "draft";
            case "Draft check karke Send dabao.":return "tap";
            case "Send dabaya. Chat mein check karo.":return "finish";
            case "Screen ya draft badal gaya. Action cancel kiya.":return "fail";
            case "Chat verify nahi hui. WhatsApp check karo.":return "chat";
            case "Chat verify nahi hui. Send nahi kiya.":return "chatcheck";
            case "Abhi samajh nahi aaya. Ek baar phir bolo.":return "retry";
            case "Main baat kar sakti hoon, notes yaad rakh sakti hoon aur awaaz se apps, music aur chats chala sakti hoon.":return "about";
            case "Achha laga sunkar. Aaj kya plan hai?":return "nice";
            case "Aaj kya karne ka mann hai?":return "plan";
            case "Good morning! Neend achhi aayi?":return "morning";
            case "Good night! Aaram se sona.":return "night";
            case "Theek hai, phir milte hain!":return "bye";
            case "Badiya! Aur sunao.":return "great";
            case "Sab theek hai. Tum batao, kaise ho?":return "fine";
            case "Main toh kha nahi sakti. Tumne khaya?":return "hungry";
            case "Chalo kuch karte hain. Gaana sunoge ya ek joke sunaun?":return "bored";
            case "Teacher ne poochha, homework kahan hai? Maine kaha, ma’am, ghar par. Naam hi homework hai!":return "joke";
            case "Haan, main tumhari dost hoon. Bolo, kya baat hai?":return "friend";
            case "Main yahin hoon. Aaram se batao, kya hua?":return "feel";
            case "Hello! Aaj ka din kaisa raha?":return "hi";
            case "Is sawaal ke liye Setup mein AI on karo. Phone ke commands bina key ke chalenge.":return "unknown";
            case "Main badhiya hoon! Tum kaise ho?":return "fine";
            case "I’m doing well! How are you?":return "fine";
            case "Main Kitty hoon, tumhari voice assistant. Bolo na!":return "identity";
            case "I’m Kitty, your chat and voice assistant.":return "identity";
            case "Kabhi bhi! Aur kuch poochhna hai?":return "thanks";
            case "Tumhari baat sun rahi hoon. Aaj ka din kaisa raha?":return "today";
            case "ମୁଁ ତୁମ କଥା ଶୁଣୁଛି। ଆଉ କ’ଣ କରିବି?":return "today";
            case "ଆଉ କ’ଣ କରିବି?":return "thanks";
            case "Screen scroll nahi hui.":return "scroll";
            case "Hi, I'm Kitty. What shall we do today?":return "preview";
            case "ନମସ୍କାର। ମୁଁ କିଟି। ଆଜି କଣ କରିବା?":return "preview";
            case "Okay.":return "ready";
            case "ଠିକ୍ ଅଛି।":return "ready";
            case "Yes, I'm listening.":return "listen";
            case "ହଁ କୁହ। ମୁଁ ଶୁଣୁଛି।":return "listen";
            case "Is that the right contact?":return "pick";
            case "ଏହି ନମ୍ବର ଠିକ୍ ତ?":return "pick";
            case "Should I send it?":return "check";
            case "ପଠାଇ ଦେବି କି?":return "check";
            case "Which contact?":return "number";
            case "କେଉଁ ନମ୍ବର?":return "number";
            case "I couldn't find that contact. Say the full name or phone number.":return "no_name";
            case "ନାଁ ମିଳିଲା ନାହିଁ। ପୂରା ନାଁ କିମ୍ବା ଫୋନ ନମ୍ବର କୁହ।":return "no_name";
            case "I couldn't tell which contact you meant.":return "choose";
            case "କାହାକୁ କହୁଛ ବୁଝିପାରିଲିନି।":return "choose";
            case "Allow contacts in Setup, or say the phone number.":return "contacts";
            case "ସେଟଅପରେ କଣ୍ଟାକ୍ଟସ୍ ଅନ୍ କର। ନହେଲେ ନମ୍ବର କୁହ।":return "contacts";
            case "Turn on screen controls in Setup and try again.":return "controls";
            case "ସେଟଅପରେ ସ୍କ୍ରିନ କଣ୍ଟ୍ରୋଲ ଅନ୍ କର।":return "controls";
            case "I couldn't go back. Try the back test in Setup.":return "back";
            case "ପଛକୁ ଯାଇ ପାରିଲିନି। ସେଟଅପରେ ବ୍ୟାକ୍ ଟେଷ୍ଟ କର।":return "back";
            case "Reconnect Kitty's screen controls in Accessibility.":return "cut";
            case "ସ୍କ୍ରିନ କଣ୍ଟ୍ରୋଲ ପୁଣିଥରେ ଅନ୍ କର।":return "cut";
            case "WhatsApp is open. Whose chat should I open?":return "empty";
            case "ହ୍ୱାଟସଆପ୍ ଖୋଲିଲା। କାହା ଚାଟ୍ ଖୋଲିବି?":return "empty";
            case "Open the chats tab in WhatsApp and ask for names.":return "repeat";
            case "ହ୍ୱାଟସଆପରେ ଚାଟ୍ ତାଲିକା ଖୋଲି ନାଁ ପଚାର।":return "repeat";
            case "What song should I play?":return "whichsong";
            case "କେଉଁ ଗୀତ ଚଲାଇବି?":return "whichsong";
            case "I couldn't read the text.":return "nothing";
            case "ଲେଖା ସ୍ପଷ୍ଟ ନାହିଁ।":return "nothing";
            case "I couldn't scroll here.":return "scroll";
            case "ଏଠି ସ୍କ୍ରୋଲ୍ ହେଲା ନାହିଁ।":return "scroll";
            case "I couldn't find a switch I can use.":return "switch";
            case "କୌଣସି ସ୍ୱିଚ୍ ମିଳିଲା ନାହିଁ।":return "switch";
            case "There's an existing draft. Please check the chat.":return "busy";
            case "ଆଗରୁ ଲେଖା ଅଛି। ଚାଟ୍ ଦେଖ।":return "busy";
            case "The draft is ready. Say send if it looks right.":return "draft";
            case "ଲେଖିଦେଲି। ଠିକ୍ ଥିଲେ ପଠାଇବାକୁ କୁହ।":return "draft";
            case "Check your message, then tap send.":return "tap";
            case "ମେସେଜ୍ ଦେଖି ପଠାଇବା ବଟନ ଦବାଅ।":return "tap";
            case "I tapped send. Please check your chat.":return "finish";
            case "ପଠାଇବା ବଟନ୍ ଦବାଇଲି। ଚାଟ୍ ଦେଖ।":return "finish";
            case "The screen or message changed. I cancelled.":return "fail";
            case "ସ୍କ୍ରିନ୍ ବଦଳିଗଲା। ମୁଁ ପଠାଇଲି ନାହିଁ।":return "fail";
            case "I couldn't confirm the chat. Check WhatsApp.":return "chat";
            case "ଚାଟ୍ ଚିହ୍ନି ପାରିଲିନି। ହ୍ୱାଟସଆପ ଦେଖ।":return "chat";
            case "I couldn't verify the chat. I didn't send it.":return "chatcheck";
            case "ଚାଟ୍ ଚିହ୍ନି ପାରିଲିନି। ମୁଁ ପଠାଇଲି ନାହିଁ।":return "chatcheck";
            case "Could you say that again?":return "retry";
            case "ଆଉ ଥରେ କହିବ?":return "retry";
            case "Great! What are your plans for today?":return "nice";
            case "ଭଲ କଥା। ଆଜି କଣ କରିବ?":return "nice";
            case "Good morning! Did you sleep well?":return "morning";
            case "ସୁପ୍ରଭାତ। ଭଲ ନିଦ ହେଲା?":return "morning";
            case "Good night! Sleep well.":return "night";
            case "ଶୁଭ ରାତ୍ରି। ଭଲରେ ଶୁଅ।":return "night";
            case "See you soon!":return "bye";
            case "ଆଚ୍ଛା ପରେ ଦେଖା ହେବ।":return "bye";
            case "Great! Tell me more.":return "great";
            case "ବଢ଼ିଆ। ଆଉ କୁହ।":return "great";
            case "I'm doing well! How are you?":return "fine";
            case "ମୁଁ ଭଲ ଅଛି। ତୁମେ କେମିତି ଅଛ?":return "fine";
            case "I can't eat. Have you had anything yet?":return "hungry";
            case "ମୁଁ ତ ଖାଇ ପାରିବିନି। ତୁମେ ଖାଇଲ?":return "hungry";
            case "How about a song or a joke?":return "bored";
            case "ଗୀତ ଶୁଣିବ ନା ମଜା କଥା କହିବି?":return "bored";
            case "Of course I'm your friend. What's on your mind?":return "friend";
            case "ହଁ ମୁଁ ତୁମର ସାଙ୍ଗ। କୁହ କଣ ହେଲା?":return "friend";
            case "I'm here. Take your time and tell me what happened.":return "feel";
            case "ମୁଁ ଏଇଠି ଅଛି। ଧୀରେ କୁହ କଣ ହେଲା।":return "feel";
            case "Hello! How was your day?":return "hi";
            case "ନମସ୍କାର! ମୁଁ କିଟି। ତୁମେ କେମିତି ଅଛ?":return "hi";
            case "I'm Kitty, your voice assistant.":return "identity";
            case "ମୁଁ କିଟି। କୁହ ନା।":return "identity";
            case "You're welcome!":return "thanks";
            case "ଆଉ କଣ କରିବି?":return "thanks";
            case "I'm listening. How's your day going?":return "today";
            case "ମୁଁ ତୁମ କଥା ଶୁଣୁଛି। ଆଉ କଣ କରିବି?":return "today";
            default:return "";
        }
    }
    static String local(String lang,String text){
        if(!lang.equals("or")&&!lang.equals("en"))return text;
        switch(id(text)){
            case "preview":return lang.equals("or")?"ନମସ୍କାର। ମୁଁ କିଟି। ଆଜି କଣ କରିବା?":"Hi, I'm Kitty. What shall we do today?";
            case "ready":return lang.equals("or")?"ଠିକ୍ ଅଛି।":"Okay.";
            case "listen":return lang.equals("or")?"ହଁ କୁହ। ମୁଁ ଶୁଣୁଛି।":"Yes, I'm listening.";
            case "pick":return lang.equals("or")?"ଏହି ନମ୍ବର ଠିକ୍ ତ?":"Is that the right contact?";
            case "check":return lang.equals("or")?"ପଠାଇ ଦେବି କି?":"Should I send it?";
            case "number":return lang.equals("or")?"କେଉଁ ନମ୍ବର?":"Which contact?";
            case "no_name":return lang.equals("or")?"ନାଁ ମିଳିଲା ନାହିଁ। ପୂରା ନାଁ କିମ୍ବା ଫୋନ ନମ୍ବର କୁହ।":"I couldn't find that contact. Say the full name or phone number.";
            case "choose":return lang.equals("or")?"କାହାକୁ କହୁଛ ବୁଝିପାରିଲିନି।":"I couldn't tell which contact you meant.";
            case "contacts":return lang.equals("or")?"ସେଟଅପରେ କଣ୍ଟାକ୍ଟସ୍ ଅନ୍ କର। ନହେଲେ ନମ୍ବର କୁହ।":"Allow contacts in Setup, or say the phone number.";
            case "controls":return lang.equals("or")?"ସେଟଅପରେ ସ୍କ୍ରିନ କଣ୍ଟ୍ରୋଲ ଅନ୍ କର।":"Turn on screen controls in Setup and try again.";
            case "back":return lang.equals("or")?"ପଛକୁ ଯାଇ ପାରିଲିନି। ସେଟଅପରେ ବ୍ୟାକ୍ ଟେଷ୍ଟ କର।":"I couldn't go back. Try the back test in Setup.";
            case "cut":return lang.equals("or")?"ସ୍କ୍ରିନ କଣ୍ଟ୍ରୋଲ ପୁଣିଥରେ ଅନ୍ କର।":"Reconnect Kitty's screen controls in Accessibility.";
            case "empty":return lang.equals("or")?"ହ୍ୱାଟସଆପ୍ ଖୋଲିଲା। କାହା ଚାଟ୍ ଖୋଲିବି?":"WhatsApp is open. Whose chat should I open?";
            case "repeat":return lang.equals("or")?"ହ୍ୱାଟସଆପରେ ଚାଟ୍ ତାଲିକା ଖୋଲି ନାଁ ପଚାର।":"Open the chats tab in WhatsApp and ask for names.";
            case "whichsong":return lang.equals("or")?"କେଉଁ ଗୀତ ଚଲାଇବି?":"What song should I play?";
            case "nothing":return lang.equals("or")?"ଲେଖା ସ୍ପଷ୍ଟ ନାହିଁ।":"I couldn't read the text.";
            case "scroll":return lang.equals("or")?"ଏଠି ସ୍କ୍ରୋଲ୍ ହେଲା ନାହିଁ।":"I couldn't scroll here.";
            case "switch":return lang.equals("or")?"କୌଣସି ସ୍ୱିଚ୍ ମିଳିଲା ନାହିଁ।":"I couldn't find a switch I can use.";
            case "busy":return lang.equals("or")?"ଆଗରୁ ଲେଖା ଅଛି। ଚାଟ୍ ଦେଖ।":"There's an existing draft. Please check the chat.";
            case "draft":return lang.equals("or")?"ଲେଖିଦେଲି। ଠିକ୍ ଥିଲେ ପଠାଇବାକୁ କୁହ।":"The draft is ready. Say send if it looks right.";
            case "tap":return lang.equals("or")?"ମେସେଜ୍ ଦେଖି ପଠାଇବା ବଟନ ଦବାଅ।":"Check your message, then tap send.";
            case "finish":return lang.equals("or")?"ପଠାଇବା ବଟନ୍ ଦବାଇଲି। ଚାଟ୍ ଦେଖ।":"I tapped send. Please check your chat.";
            case "fail":return lang.equals("or")?"ସ୍କ୍ରିନ୍ ବଦଳିଗଲା। ମୁଁ ପଠାଇଲି ନାହିଁ।":"The screen or message changed. I cancelled.";
            case "chat":return lang.equals("or")?"ଚାଟ୍ ଚିହ୍ନି ପାରିଲିନି। ହ୍ୱାଟସଆପ ଦେଖ।":"I couldn't confirm the chat. Check WhatsApp.";
            case "chatcheck":return lang.equals("or")?"ଚାଟ୍ ଚିହ୍ନି ପାରିଲିନି। ମୁଁ ପଠାଇଲି ନାହିଁ।":"I couldn't verify the chat. I didn't send it.";
            case "retry":return lang.equals("or")?"ଆଉ ଥରେ କହିବ?":"Could you say that again?";
            case "nice":return lang.equals("or")?"ଭଲ କଥା। ଆଜି କଣ କରିବ?":"Great! What are your plans for today?";
            case "morning":return lang.equals("or")?"ସୁପ୍ରଭାତ। ଭଲ ନିଦ ହେଲା?":"Good morning! Did you sleep well?";
            case "night":return lang.equals("or")?"ଶୁଭ ରାତ୍ରି। ଭଲରେ ଶୁଅ।":"Good night! Sleep well.";
            case "bye":return lang.equals("or")?"ଆଚ୍ଛା ପରେ ଦେଖା ହେବ।":"See you soon!";
            case "great":return lang.equals("or")?"ବଢ଼ିଆ। ଆଉ କୁହ।":"Great! Tell me more.";
            case "fine":return lang.equals("or")?"ମୁଁ ଭଲ ଅଛି। ତୁମେ କେମିତି ଅଛ?":"I'm doing well! How are you?";
            case "hungry":return lang.equals("or")?"ମୁଁ ତ ଖାଇ ପାରିବିନି। ତୁମେ ଖାଇଲ?":"I can't eat. Have you had anything yet?";
            case "bored":return lang.equals("or")?"ଗୀତ ଶୁଣିବ ନା ମଜା କଥା କହିବି?":"How about a song or a joke?";
            case "friend":return lang.equals("or")?"ହଁ ମୁଁ ତୁମର ସାଙ୍ଗ। କୁହ କଣ ହେଲା?":"Of course I'm your friend. What's on your mind?";
            case "feel":return lang.equals("or")?"ମୁଁ ଏଇଠି ଅଛି। ଧୀରେ କୁହ କଣ ହେଲା।":"I'm here. Take your time and tell me what happened.";
            case "hi":return lang.equals("or")?"ନମସ୍କାର! ମୁଁ କିଟି। ତୁମେ କେମିତି ଅଛ?":"Hello! How was your day?";
            case "identity":return lang.equals("or")?"ମୁଁ କିଟି। କୁହ ନା।":"I'm Kitty, your voice assistant.";
            case "thanks":return lang.equals("or")?"ଆଉ କଣ କରିବି?":"You're welcome!";
            case "today":return lang.equals("or")?"ମୁଁ ତୁମ କଥା ଶୁଣୁଛି। ଆଉ କଣ କରିବି?":"I'm listening. How's your day going?";
            default:return text;
        }
    }
    static String hindi(String text){
        switch(id(text)){
            case "preview":return "नमस्ते! मैं किटी हूँ। बताओ, आज क्या करें?";
            case "ready":return "ठीक है।";
            case "listen":return "हाँ, बोलो ना। मैं सुन रही हूँ।";
            case "pick":return "क्या तुम इसी नंबर की बात कर रहे हो?";
            case "list":return "इनमें से किसकी चैट खोलूँ?";
            case "check":return "नाम और मैसेज सही हैं? भेज दूँ?";
            case "number":return "कौन सा नंबर?";
            case "no_name":return "इस नाम से कोई नहीं मिला। एक बार पूरा नाम या नंबर बोलो।";
            case "choose":return "मुझे सही नाम समझ नहीं आया। एक बार फिर बताओ।";
            case "contacts":return "पहले कॉन्टैक्ट्स की परमिशन दे दो। या फिर नंबर बोलो।";
            case "controls":return "पहले सेटअप में स्क्रीन कंट्रोल्स चालू करो। फिर से बोलना।";
            case "back":return "बैक नहीं हुआ। सेटअप में बैक टेस्ट करके देखो।";
            case "cut":return "स्क्रीन कंट्रोल्स का कनेक्शन टूट गया है। सेटिंग्स में किटी को फिर से चालू करो।";
            case "empty":return "वॉट्सऐप खुल गया। किसकी चैट खोलूँ?";
            case "repeat":return "वॉट्सऐप की चैट लिस्ट खोलकर बोलो, नाम बताओ।";
            case "whats":return "वॉट्सऐप खोल रही हूँ।";
            case "whatnext":return "वॉट्सऐप खोल रही हूँ। अब क्या करूँ?";
            case "yt":return "यूट्यूब खोल रही हूँ।";
            case "ytm":return "यूट्यूब म्यूज़िक खोल रही हूँ।";
            case "whichsong":return "कौन सा गाना चलाऊँ?";
            case "show":return "स्क्रीन पर ये दिख रहा है।";
            case "protect":return "मैं इस स्क्रीन को नहीं पढ़ सकती।";
            case "nothing":return "यहाँ लिखा हुआ साफ़ नहीं दिख रहा।";
            case "scroll":return "यहाँ स्क्रॉल नहीं हो रहा।";
            case "switch":return "अभी ऐसा कोई स्विच नहीं दिख रहा।";
            case "busy":return "यहाँ पहले से एक मैसेज लिखा हुआ है। एक बार देख लो।";
            case "draft":return "लिख दिया। अगर ठीक है तो बोलो, भेज दो।";
            case "tap":return "एक बार मैसेज देख लो और सेंड दबाओ।";
            case "finish":return "सेंड दबा दिया। चैट में एक बार देख लो।";
            case "fail":return "स्क्रीन या मैसेज बदल गया। इसलिए मैंने नहीं भेजा।";
            case "chat":return "मैं चैट की पहचान नहीं कर पाई। वॉट्सऐप में देख लो।";
            case "chatcheck":return "सही चैट का पता नहीं चला। मैसेज नहीं भेजा।";
            case "retry":return "ठीक से सुन नहीं पाई। एक बार फिर बोलोगे?";
            case "about":return "मैं तुमसे बात कर सकती हूँ। गाना चला सकती हूँ। और मैसेज भी लिख सकती हूँ।";
            case "nice":return "अच्छा लगा सुनकर। आज क्या प्लान है?";
            case "plan":return "आज क्या करने का मन है?";
            case "morning":return "गुड मॉर्निंग! नींद अच्छी आई?";
            case "night":return "गुड नाइट। आराम से सोना।";
            case "bye":return "अच्छा, फिर मिलते हैं।";
            case "great":return "बढ़िया! और सुनाओ।";
            case "fine":return "सब ठीक है। तुम बताओ, कैसे हो?";
            case "hungry":return "मैं तो खा नहीं सकती। तुमने खाया?";
            case "bored":return "चलो कुछ करते हैं। गाना सुनोगे या एक चुटकुला सुनाऊँ?";
            case "joke":return "टीचर ने पूछा, होमवर्क कहाँ है? मैंने कहा, मैम, घर पर। नाम ही होमवर्क है!";
            case "friend":return "हाँ, मैं तुम्हारी दोस्त हूँ। बोलो, क्या बात है?";
            case "feel":return "मैं यहीं हूँ। आराम से बताओ, क्या हुआ?";
            case "hi":return "हेलो! आज का दिन कैसा रहा?";
            case "unknown":return "इस सवाल का जवाब अभी मेरे पास नहीं है। फोन के काम के लिए तुम सीधे बोल सकते हो।";
            default:return text;
        }
    }
    // Only split a complete instruction after its variable part. No parsed actions here.
    static String[] sequence(String lang,String text,boolean confirmation){
        if(!lang.matches("hi|en|or"))return null;
        String type=India.phrase(lang,"type"),choose=India.phrase(lang,"choose");
        String contact=local(lang,"Kya yahi contact hai?");
        if(confirmation&&text.endsWith(contact)&&text.length()>contact.length()+5){
            String name=text.substring(0,text.length()-contact.length()).trim();
            if(name.endsWith(".")||name.endsWith("।"))name=name.substring(0,name.length()-1);
            int split=name.lastIndexOf(", ");
            if(split>0&&name.substring(split+2).matches("[0-9]{4}")){
                String digits=name.substring(split+2);
                name=name.substring(0,split)+". "+digits.charAt(0)+", "+digits.charAt(1)+", "+digits.charAt(2)+", "+digits.charAt(3)+".";
            }
            return new String[]{name,contact};
        }
        if(confirmation&&text.contains("“")&&text.contains("”")&&text.length()<260){
            if(lang.equals("hi")){
                int pos=text.indexOf(" ko ye bhejun? “");
                if(pos<0)pos=text.indexOf(" ko “");
                if(pos>13&&text.startsWith("WhatsApp par ")&&text.lastIndexOf("”")>text.indexOf("“")){
                    String body=text.substring(text.indexOf("“"),text.lastIndexOf("”")+1);
                    return new String[]{"वॉट्सऐप पर "+text.substring(13,pos)+". "+body,"Naam aur message sahi hain? Bhej doon?"};
                }
            }else if(text.endsWith(" "+India.phrase(lang,"confirm"))){
                return new String[]{text.substring(0,text.lastIndexOf("”")+1),India.phrase(lang,"confirm")};
            }
        }
        if(lang.equals("hi")){
            String header=" ki chat khuli hai. Kya likhun?";
            if(text.endsWith(header)&&text.length()>header.length())return new String[]{text.substring(0,text.length()-header.length())+" की चैट खुल गई।","Kya likhun?"};
            String names=" dikh rahe hain. Kiski chat kholun?";
            if(text.startsWith("Mujhe ")&&text.endsWith(names))return new String[]{text.substring(6,text.length()-names.length()),"Kiski chat kholun?"};
        }else{
            for(String suffix:new String[]{type,choose})if(text.endsWith(". "+suffix)&&text.length()>suffix.length()+2)
                return new String[]{text.substring(0,text.length()-suffix.length()),suffix};
        }
        return null;
    }
}
