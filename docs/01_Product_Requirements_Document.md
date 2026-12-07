# Product Requirements Document: All-in-One Keyboard

## 1. Executive Summary
Android users currently have to switch between separate keyboard apps for Hinglish/Hindi chat, stylish social media fonts, RGB/photo themes, and mobile coding. **All-in-One Keyboard** unifies all four workflows inside a single, lightweight, privacy-first `InputMethodService` powered by a 1-tap **Mode Bar** above the keys—with zero ads in the core typing experience.

## 2. Target Personas
1. **Bilingual Hinglish Chatter:** Types Hindi in English letters (Hinglish) across WhatsApp, Instagram, and messaging apps; wants fast offline predictions, voice input, and Bollywood/TV dialogue stickers.
2. **Social Media Creator:** Customizes Instagram/TikTok bios, captions, and nicknames using 100+ Unicode fonts, kaomoji, symbols, and animated RGB or personal photo themes.
3. **Mobile Developer / Power User:** Edits code, runs terminal commands, or uses SSH on Android; needs `Esc`, `Tab`, `Ctrl+` shortcuts, 4-way arrow keys, all braces `{[<(`, auto-closing brackets/quotes, and QWERTY/DVORAK/COLEMAK/AZERTY/QWERTZ layouts.

## 3. Functional Requirements
### Mode 1 — Daily & Hinglish Input (`STANDARD`)
- Phonetic Hinglish-to-Hindi transliteration (offline Trie/SQLite dictionary + optional online expansion)
- 100+ languages with 1-tap switch and spacebar long-press IME picker
- Gesture/swipe typing and Hindi voice input

### Mode 2 — Developer & Coding (`CODING`)
- Dedicated `Esc`, `Tab`, sticky `Ctrl+` modifier, and 4-way arrow keys
- Direct braces `{ [ < ( ) > ] }`, operators `; / \ ! | & $`, and auto-close brackets/quotes
- Multi-layout support: QWERTY, AZERTY, DVORAK, QWERTZ, COLEMAK, COLEMAK-DH

### Mode 3 — Social Fonts & Expressive Media (`FONTS` & `MEDIA`)
- 100+ Unicode stylish fonts typed directly into Instagram, TikTok, WhatsApp, Snapchat, and Discord
- Categorized emoji search, kaomoji, trending GIFs, and Hindi movie/TV dialogue stickers

### Mode 4 — Smart Typing Tools (`TOOLS`)
- Inline Undo/Redo, jump-by-word, delete-word, Cut/Copy/Paste/Select All, and `UPPER / lower / Title Case` toggle
- Clipboard history, AutoText snippets, built-in Calculator, and quick inline search/translate

### Customization & Theme Engine
- 400+ animated RGB themes (Wave, Pulse, Sparkle, Matrix Rain, Lightning) with speed/brightness sliders
- Custom gallery photo backgrounds (blur, brightness, overlay) and key materials (glass, metal, wood, candy)

## 4. Non-Functional Requirements
- Privacy First: 100% on-device keystroke processing; zero keystroke/password/message collection
- Performance: Cold IME startup < 150ms; key-press latency < 16ms; battery-safe throttled RGB shaders
- Ad-Free Core: Zero banner or interstitial ads during typing

## 5. Monetization & 3-Phase Roadmap
- Free ad-free core + optional one-time Pro unlock for premium RGB shaders and sticker packs
- Phase 1 (MVP): `InputMethodService`, Mode Bar, Standard + Coding Mode, Undo/Redo, Clipboard/AutoText, offline Hinglish
- Phase 2: 100+ Unicode fonts, emoji/kaomoji/GIF/stickers, inline Calculator, Case Toggle
- Phase 3: Custom photo backgrounds, key materials, 400+ animated RGB themes
