# Skip Empty Slot

Skips empty hotbar slots when you scroll with the mouse wheel. The loop and duplicate settings are in **Controls**. Client-side only, no other mods needed.

| Loader   | Minecraft          |
|----------|--------------------|
| Fabric   | 1.21.1 – 26.3      |
| NeoForge | 1.21.1 – 26.3 (not every patch version) |

Each folder under `fabric/` and `neoforge/` is a separate Gradle project for one Minecraft version.

```
cd fabric
./gradlew -p 1.21.1 build
```

`VERSION` holds the version number. The Build workflow compiles every version and pushes the jars to the `dist` branch.

License: MIT

---

マウスホイールでホットバーを切り替えるとき、空のスロットを飛ばします。ループや重複の設定は「操作設定」から開けます。クライアント側のみで動作します。
