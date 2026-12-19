/*
 * Skip Empty Slot by Mya - MIT License
 */
package jp.mya.skipemptyslot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * config/skip_empty_slot.json に保存される設定。
 * ゲーム内の「設定 → 操作設定 → Skip Empty Slot」からも変えられる。
 */
public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ModConfig instance;

    /** 端まで行ったら反対側に戻る（ループする） */
    public boolean loop = true;
    /** 止まれるスロットがこの数以下ならループしない（1～9） */
    public int noLoopAtOrBelow = 4;
    /** 同じアイテムが複数あるときは、一番左のスロットだけに止まる */
    public boolean skipDuplicates = false;
    /** ツールの統合判定：オンなら耐久値が同一の場合のみ統合（オフなら無視） */
    public boolean compareDamage = true;
    /** ツールの統合判定：オンならエンチャント（レベルを含む）が同一の場合のみ統合（オフなら無視） */
    public boolean compareEnchantments = true;

    public static synchronized ModConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("skip_empty_slot.json");
    }

    /** 全設定を初期値に戻して保存する */
    public static synchronized void reset() {
        instance = new ModConfig();
        save();
    }

    public static synchronized void save() {
        try {
            Path path = path();
            Files.createDirectories(path.getParent());
            try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(get(), w);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static ModConfig load() {
        ModConfig cfg = new ModConfig();
        try {
            Path path = path();
            if (Files.exists(path)) {
                try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                    ModConfig loaded = GSON.fromJson(r, ModConfig.class);
                    if (loaded != null) cfg = loaded;
                }
            }
            cfg.noLoopAtOrBelow = Math.max(1, Math.min(9, cfg.noLoopAtOrBelow));
        } catch (Exception e) {
            e.printStackTrace();
            cfg = new ModConfig();
        }
        return cfg;
    }
}
