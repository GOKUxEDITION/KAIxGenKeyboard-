# UI/UX & Theme Engine Specification

## 1. Layout Hierarchy
1. **Top Strip (44dp):** Mode Bar icons (`Type`, `Code`, `Fonts`, `Media`, `Tools`) + contextual suggestion chips or quick-edit actions (`Undo`, `Redo`, `Case`).
2. **Optional Number / Symbol Row (36dp):** Toggled in settings; replaced by `Esc`, `Tab`, `Ctrl`, and arrows in `CODING` mode.
3. **Main Key Grid (Configurable Height):** 4 rows with 4dp key gaps and rounded keycaps.

## 2. Coding Mode Key Map
- **Top Utility Row:** `Esc` | `Tab` | `Ctrl` (sticky) | `←` | `↓` | `↑` | `→` | `Undo` | `Redo`
- **Symbol Access:** Direct braces `{ [ < ( ) > ] }` and operators `; / \ ! | & $` without switching views.
- **Gestures:** Swipe down on key grid to collapse to compact alphabet view; swipe up to restore full coding view.

## 3. Theme & RGB Controls
- **Animated RGB Presets:** Wave, Pulse, Sparkle, Matrix Rain, Lightning.
- **User Controls:** Color picker, animation speed slider, brightness slider, key shape, and key material (`Glass`, `Metal`, `Wood`, `Candy`).
- **Photo Background:** Gallery image cropper + Blur (`0–25dp`), Brightness, and Dark/Light Overlay controls.
