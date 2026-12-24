"""Optional test using Vosk and FFmpeg Flite. No recorded voice, device or music."""
import ast
import json
from pathlib import Path
import re
import subprocess
import vosk

root = Path(__file__).resolve().parents[1]
vosk.SetLogLevel(-1)
model = vosk.Model(str(root/'build/deps/assets/speech'))
java = (root/'app/src/main/java/in/kitty/talk/MusicGuard.java').read_text()
grammar = ast.literal_eval(re.search('GRAMMAR=(.*?);', java)[1])
triggers = json.loads(grammar)[:-1]
negative = ['it is a lovely day', 'please open the window', 'stop', 'play',
            'the weather is hot today', 'send', 'thank you', 'read a book', 'home']
positive_count = false_positives = 0
voices = ['slt','rms','kal','awb','kal16']
for prompt in triggers + negative:
    hits = []
    for voice in voices:
        src = f'flite=text={prompt}:voice={voice},aresample=16000,apad=pad_dur=1.8'
        audio = subprocess.check_output(['ffmpeg','-loglevel','error','-f','lavfi','-i',src,'-ac','1','-f','s16le','-'])
        rec = vosk.KaldiRecognizer(model,16000,grammar)
        rec.SetWords(True)
        for i in range(0,len(audio),2560):
            if not rec.AcceptWaveform(audio[i:i+2560]):
                continue
            result = json.loads(rec.Result())
            detected = result.get('text','')
            words = result.get('result',[])
            if detected not in triggers or len(words)<2 or sum(w['conf'] for w in words)/len(words)<0.84:
                continue
            if detected == prompt:
                positive_count += 1
            else:
                false_positives += 1
            hits.append((voice,detected))
            break
    print(prompt, hits, flush=True)
print('Correct commands',positive_count,'of',len(voices)*len(triggers),'Wrong triggers',false_positives,'across',len(voices)*(len(triggers)+len(negative)),'samples')
