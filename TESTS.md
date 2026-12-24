# Kitty 2.2 verification

The test suite uses synthetic contacts, speech samples, fake app windows and simulated API responses. It does not send a real message, place a call or require an AI key.

| Test | Result |
| --- | --- |
| Local commands, parser, memory, name comparisons and confirmation wording | 473 of 473 passed |
| Simulated AI API checks | 96 of 96 passed |
| Android API 28, 30, 35 under Robolectric | 60 of 60 passed, 20 on each version |
| Android SDK build-tools 35.0.0 | Build, zip alignment and v1/v2/v3 signing verified |

## Covered paths

- Back during a pending confirmation. Android accepting Back once. One retry after rejection on the same window. Cancellation on screen changes, new requests, revoked access and locked devices. In-app Back from Setup.
- Mock Android contacts with duplicate numbers, identical display names, alternative spellings and rejected unrelated names. Hindi and Odia input with English contact names on API 30 and 35. A spoken number choice, no action before confirmation, and cancellation.
- A named WhatsApp draft, direct and confirmed send checks with simulated controls, a changed chat and stale chat lists. YouTube result matching, Messenger, scrolling and simple switches.
- Voice clip resource selection without keys and spoken names separated from the confirmation phrase. Some Android framework resource warnings appear in simulated UI tests. The assertions passed.

In an optional offline music recognizer test, 61 of 80 synthetic Flite phrases matched. Nineteen were missed. There were zero wrong triggers in those 80 plus 45 unrelated samples. "Go back" matched 3 of 5 and "Back button" 5 of 5. This is a quiet synthetic test, not a measurement of the Vivo microphone, background music or accents. If a phrase is missed, tap Speak in the notification. The normal recognizer outside music mode is different.

## Repeat

Run bash build.sh before bash test.sh. Run bash test-android.sh for the Android simulation. The optional python3 tests/music.py diagnostic uses desktop Vosk and FFmpeg with Flite. Setup details are in README.md. The GitHub workflow's shell build step can also be run locally from the source ZIP. Its hosted runner was not used here.

## Still verify on your phone

1. With Conversation off, use Setup → Back test → Test. Enable Contacts, then start Conversation and open a harmless app. Try "Back kar" and "Home page ja". Check whether the first Back closes the keyboard.
2. Test with your own WhatsApp self-chat. Say your saved name with a small spelling variation. Listen to the contact name and digits. Use "Nahi" and verify there is no outgoing message. A draft can remain. Check the destination and draft before any send or retry.
3. Compare Setup → Kitty offline voice → Listen with the separate phone voice preview. Speak Hindi, Odia and English. Use a language pack if a voice is missing.
4. On a public article test scrolling and reading. Try a named YouTube song, then navigation while music is active. Real device permissions, background restrictions, voice quality, real messaging, music playback and online services remain unverified.
