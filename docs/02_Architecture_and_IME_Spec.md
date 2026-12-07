# Architecture & Android IME Specification

## 1. High-Level Architecture
- **Service Layer:** `AllInOneImeService : InputMethodService` manages `EditorInfo`, `InputConnection`, and active `KeyboardMode` state.
- **UI Layer:** Single `rootContainer` hosting a persistent 44dp **Mode Bar** above a swappable view area (`StandardKeyboardView`, `CodingKeyboardView`, `FontsKeyboardView`, `MediaDrawerView`, `ToolsPanelView`).
- **Domain Engines:**
  - `TransliterationEngine`: Compressed Trie / SQLite FTS for offline English + Hinglish-to-Hindi suggestions.
  - `CodingKeyHandler`: Handles sticky `META_CTRL_ON` `KeyEvent` dispatch, cursor-repositioning auto-close pairs, and navigation keycodes.
  - `FontMapper`: Pure Unicode code-point transformer for 100+ font styles.
  - `ThemeRenderer`: `Canvas` / Compose shader layer with frame throttling when idle.

## 2. Mode Bar State Machine
- `STANDARD` <-> `CODING` <-> `FONTS` <-> `MEDIA` <-> `TOOLS`
- Switching modes preserves the current `InputConnection` and resets transient modifier states (`isCtrlActive = false`).
- Long-pressing Spacebar triggers `InputMethodManager.showInputMethodPicker()` for instant system keyboard switching.

## 3. Privacy & Permission Isolation
- **Zero-Network Core:** Typing, clipboard history, AutoText, calculator, and Hinglish transliteration run locally.
- **Password Fields:** Automatically disable learning, clipboard capture, and sticker suggestions when `EditorInfo.inputType` indicates a password/PIN field.
