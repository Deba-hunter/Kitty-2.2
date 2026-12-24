# Kitty 2.2

Personal Android voice assistant • in.kitty.talk.control • version code 7

## Phone par shuru karo

1. Purani Kitty ki Conversation aur uske Accessibility controls band karo. Purani app ko rakho agar usmein saved notes hain. Nayi Kitty 2.2 ka application ID aur signing key alag hain. Isliye ye 2.1 ke saath alag app ki tarah install hogi. Notes, keys aur permissions apne aap transfer nahi hote.
2. Signed APK ko phone ke Downloads se kholo. Apne bharose ki copy hi install karo. APK mil gaya hai toh GitHub build ki zaroorat nahi hai.
3. **Kitty 2.2 → Setup → Microphone** allow karo. **Spoken replies** on rakho. **Screen controls → Agree & open** se Android Accessibility khulegi. **Kitty 2.2 • Voice controls** chuno aur permission padhkar enable karo.
4. **Setup → Back test → Test** try karo. Test ke liye Conversation off rakho. Agar dialog band ho jaye toh Android Back action kaam kar raha hai. Agar khula rahe toh Cancel karke isi app ke Screen controls ko dobara connect karo.
5. Saved contacts ke liye **Setup → Contacts** allow karo. **Kitty offline voice → Listen** par bina API key ke sample suno. **Kitty voice → Preview** mein naam aur messages ke liye phone ki voice chuno.
6. Chat par **Conversation → Start** dabao. Phone unlocked rakho. Ab har command se pehle "Hey Kitty" nahi bolna padega. **Bas Kitty**, phone ki screen off ya notification ka **Stop** session rokta hai.
7. Pehle kisi browser ya list mein "Scroll kar", "Upar scroll kar" aur "Kya dikh raha hai?" try karo. Agar Kitty ruk gayi toh notification ka **Speak** dabao. Doosri app kholne ke liye kabhi Android **Tap to continue** dikha sakta hai.

## 2.2 mein kya badla

- "Back kar", "बैक करो ना", "वापस आ जाओ", "पिछले पेज पर जाओ", "ବ୍ୟାକ୍ କର" aur "Go back" ko pehle handle kiya jaata hai. Back se pending confirmation cancel hoti hai. Android request reject kare toh usi window par ek retry ho sakta hai. Agar pehle keyboard band hua toh pichhle page ke liye phir se Back bolo.
- "Riya ko WhatsApp pe hello bhej de" mein message sirf "hello" hota hai. Contact ke naam mein kuch akshar alag sunai dein toh Kitty tumhare phone par milte-julte naam dhoondhti hai. Screen par kisi chat ke naam ko approximate match samajh kar Send nahi dabati.
- Misaal ke liye "Debasis" sunne par "Debasish Dash" suggest ho sakta hai. Single close match ko pehle confirm karo. Do ya zyada options aaye toh pehla, doosra, naam ya aakhri chaar digits bolo. Number aur message sahi hain tabhi "Haan bhej de" bolo. Nahi bolne par Send rukta hai. Ek naam ke alag numbers mein Kitty WhatsApp ka draft khol kar manual Send tumhare liye chhodti hai.
- Ye awaaz ko text mein badal kar naam match karti hai. Kaun bol raha hai uski identity verify nahi karti. Paas ke log bhi commands aur confirmations de sakte hain.
- Bina kisi AI key ke 322 bundled voice clips hain. 48 Hindi aur 27 English prompts naye hain. Sab clips har language mein nahi hain. Contact names, message bodies, aur baaki badalte text ke liye installed Android voice chahiye. Internet ki zaroorat phone ki speech recognition service par depend karti hai.

## Awaaz se kaam

| Tum bolo | Kitty ka kaam |
| --- | --- |
| Scroll kar / upar scroll kar | Visible list mein ek baar neeche / upar scroll. App ko scroll action dena hoga. |
| Back kar / Home page ja | Android Back / Home. |
| Kya dikh raha hai? | Is waqt dikhne wale text aur controls ka chhota summary. WhatsApp ki Chats tab par zyada se zyada 10 visible naam. Agle naam ke liye scroll karo. |
| Screen padho | **Setup → Screen scan** alag se on karo. Android 11+ aur Conversation chahiye. Ek baar display image se Hindi/English text phone par padhti hai. |
| Usko on kar | Pehle "Kya dikh raha hai?" bolo. Agar ek supported switch mila toh 30 second ke andar usi screen par command do. Kai switches mile toh naam bolo. |
| Dark mode on kar / Autoplay off kar | Visible, pehchana hua switch badalti hai. Pehle se sahi ho toh dobara tap nahi karti. |
| YouTube pe Kesariya chala de | Naam mila toh doosri permission poochhe bina match dhoondhegi. Sirf "YouTube kholo" bologe toh agla gaana 45 second ke andar bolo. |
| Google pe Odisha weather search karo | Search khulegi. In-app search aur doosri apps ke selected, khaali field ke liye **Setup → Extra typing** bhi chuno. |
| WhatsApp kholo → doosra kholo → likho hello | Dikh rahi list se chat kholegi. Naam bhi bol sakte ho. Recipient aur text sun kar hi "Haan bhej de" bolo. "Nahi" se Send cancel hota hai. Draft reh sakta hai. |

Switches mein Dark mode, Autoplay, Captions, Repeat, Shuffle, Auto rotate, Reading mode, Night light aur Sound ki pehchaan hai. Label, switch aur uska state app se milna zaroori hai. Password, payment ya permission approvals Kitty ko mat do. Kitty har app ya poore phone ko control nahi kar sakti.

### WhatsApp aur Messenger

- WhatsApp ki Chats tab par "naam batao", phir "Riya ka inbox ja" ya "pehla kholo". Ek hi naam ki kai chats hon toh list number se chuno. Screen change hone par naam dobara suno. Purani ya chhupi chats scan nahi hoti.
- "Usko hello bhej de" par bhi pehle draft check karo. "Bhej de" se confirmation dobara aa sakta hai. "Haan bhej de" ya "Haan" se ek Send tap hoga. Kisi aur ki awaaz bhi confirmation de sakti hai. Public jagah par session off rakho.
- Messenger mein exact profile ya khuli chat use karo. Contact number se WhatsApp ke liye **Contacts** allow karo. Naam, composer ya Send button verify na ho toh khud chat check karo. Send tap ka matlab delivery confirm hona nahi hai. Retry se pehle outgoing chat dekh lo.
- Protected aur pehle se bhare fields mein automatic overwrite nahi hota. Naya text jodne ke liye optional **Kitty Voice keyboard** mein Speak aur Insert hai.

### Music

Song start hone par baar-baar Android speech recognition shuru karne ki jagah Kitty limited offline commands sunti hai. Isse repeated play/pause kam karne ki koshish hai. "Pause music", "Next song", "Previous song", "Scroll down", "Scroll up", "Go back", "Go home" aur "Stop listening" try karo. Baaki commands ke liye "Voice command" bolo ya notification mein **Speak** dabao. YouTube ka layout, ads, network, volume aur phone ke audio rules se result badal sakta hai.

### Language aur voice

- **Voice language → Auto** mein Kitty har turn ka language hint ya transcript dekhti hai. Hindi, Odia, English aur baaki scheduled Indian languages ke options hain. Har regional command ya mixed-language line sahi samajhna guaranteed nahi hai. Kuch local prompts Hinglish mein hain.
- Android 11 par bina key ke recognizer Auto mein Hindi se shuru hota hai. Doosri language ke liye manually select karo. Automatic speech detection ke liye **Setup → Sarvam API key → Saaras v4 speech** optional hai. Isse mic clips Sarvam ko jaati hain. API credits lag sakte hain.
- **Voice clips** mein 15 languages ke chhote offline replies hain. **Kitty voice** mein installed voice suno aur chuno. Names, drafts aur dynamic local replies Android voice se padhe jaate hain. Language pack na ho toh fallback awaaz alag lag sakti hai. **Slow speech** se Android voice aur supported phones par bundled clips ki speed kam hoti hai.
- **Natural AI voice** ke liye apni Sarvam key aur internet chahiye. Conversation band karke **Try natural voice** suno. Hindi, Odia, English, Tamil, Telugu, Bengali, Marathi, Kannada, Malayalam, Punjabi aur Gujarati ke liye option hai. Ye sample aur general AI replies ka text Sarvam ko bhejta hai, doosre AI ke answers bhi. Ye kisi real person ya ChatGPT voice ki copy nahi hai.
- General chat ke liye Setup mein ek AI provider choose karo. Chat mein processing status **Kitty soch rahi hai…** hai. Setup mein service ka naam rahega taaki tumhe pata ho ki data kahan jaa raha hai.

## Privacy

Screen controls sirf apne phone aur bharose ki apps mein on karo. Screen scan continuous screen share nahi hai. Command ke time ek screenshot mein notifications ya private text bhi dikh sakta hai. Image file save ya AI ko upload nahi hoti. Text aur chat names awaaz mein sunai de sakte hain. Password aur payment screens ka filter har app ko pehchaan nahi sakta. **Setup → Screen controls → Turn off** se access band kar sakte ho.

Mic ke aas-paas ki awaaz bhi command ban sakti hai. Android speech service internet use kar sakti hai. Optional AI chat mein question, command aur pichhla answer provider ke paas ja sakta hai. Notes ko AI ke saath use karne ki setting alag hai. OTP, keys ya bank details chat mein mat daalo. API keys sirf Setup mein daalo. Is ZIP aur APK mein user ki API key nahi hai.

## Mobile se khud build karo

1. Private GitHub repository mein **Kitty-2.2-Source.zip** isi naam se top level par upload karo. ZIP ke andar sirf build.sh upload karne se kaam nahi hoga.
2. Phone mein ZIP extract karke **Kitty/Kitty-build.txt** ka poora text copy karo. Repository mein **Add file → Create new file** se **.github/workflows/kitty.yml** banao. Agar workflow pehle se hai toh usse edit karo. Poora text paste karke default branch par commit karo.
3. **Actions → Kitty 2.2 APK → Run workflow**. Run green hone par **Artifacts** se APK download karo. Ye workflow ZIP ko pehle dekhta hai. Pehle ke ZIP mein 2.1 ya 2.0 ho toh bhi 2.2 wala workflow aur 2.2 ka ZIP hi use karo. Agar tum full source files se build karna chahte ho toh ZIP ko repo mein mat rakho. Full source ka app folder aur build.sh dono ek hi level par rakho.
4. Har fresh GitHub runner par nayi signing key banegi. Isliye ye test build hai. Pehle installed 2.2 par alag key wala APK update nahi hoga. Notes bachakar rakho. Private signing key, password aur API keys GitHub par commit mat karna.

## Computer par build

Linux, JDK 21, Python 3.11+, zip, unzip, Android SDK platform 35 aur build-tools 35.0.0 chahiye. ANDROID_HOME SDK par set karo. Kitty folder mein run karo.

```bash
bash build.sh
bash test.sh
bash test-android.sh
```

APK build/Kitty.apk mein banta hai. tools/deps.py dependencies aur models internet se download karke SHA-256 verify karta hai. Pehle se local cache ho toh KITTY_CACHE set kar sakte ho. Default signing files .local/ mein banti hain. Inka private backup rakho. Existing compatible signing.p12 aur password files ke folder ke liye KITTY_SIGN_DIR use karo. Signing key source ZIP ka hissa nahi hai. Java classes in.kitty.talk namespace mein hain. Manifest ka alag application ID aur build.sh ka --custom-package isi layout ke liye hai.

Offline voice samples personal, non-commercial use ke liye hain. Attribution aur conditions app/src/main/assets/NOTICES.txt aur LICENSE.txt mein hain. Tests aur phone par verification ke liye TESTS.md dekho.
