# Changelog

## 2.0.0

- Now for Minecraft 26.3, 26.1.2, 1.21.1 and 1.20.1 (Fabric and NeoForge, Forge on 1.20.1), rebuilt on the new mod template.
- Requires TxniLib 2.0 (and Fabric API on Fabric, which TxniLib needs). Forge Config API Port, Conditional Mixin and MixinExtras are no longer used; the config file is still `config/foolproof-common.toml`.
- Immersive Messages is optional: it is only needed for the quest book reminder.
- The FTB Quests changes are applied only when FTB Quests is installed, and are skipped with a log line instead of a crash if FTB Quests changes.
- The world type prompt (BetterEnd / BetterNether) now also covers the world type list on the More tab.
- The void grave reminder also knows Universal Graves.
- The "Connection refused" help keeps the original error line above it.
- Removed: hiding "Can't keep up!" during startup (it could hide server logs).
- Fix issue with server logs not showing in some cases.
