# KING OF 8BP

An independent Android 8-ball pool prototype using selected reusable Kotlin modules from the author's Miniclip8bp project.

## Current foundation
- Offline table rendering, ball rack, drag-to-aim, power control and shot simulation.
- Basic ball collisions, cushion rebounds, pocket detection and predicted paths.
- Reusable shot solver, ball/table vision models and tracking modules retained for later optional analysis features.
- Initial match-rule model for solids/stripes, turn changes, fouls and 8-ball win/loss.

## Build
Open the repository in Android Studio or run `gradle testDebugUnitTest assembleDebug` with JDK 17 and Android SDK installed.

## Status
Prototype foundation only. Match rules are not yet fully integrated into the interactive practice screen; break rules, ball-in-hand, complete foul handling, match UI, audio, menus and multiplayer are still pending. Build and device validation are pending.

This project uses original project code and independently authored gameplay logic. It does not include MiniClip proprietary game binaries, protected code, branding or assets.
