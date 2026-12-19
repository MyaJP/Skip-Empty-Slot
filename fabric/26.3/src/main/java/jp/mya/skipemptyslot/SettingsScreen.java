/*
 * Skip Empty Slot by Mya - MIT License
 */
package jp.mya.skipemptyslot;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 設定画面（設定 → 操作設定 → Skip Empty Slot）。
 * 言語ファイルを使わず、ゲームの言語が日本語なら日本語、それ以外は英語で出す。
 */
public class SettingsScreen extends Screen {
    private final Screen parent;
    private NoLoopSlider slider;
    private Button damageButton;
    private Button enchantButton;

    public SettingsScreen(Screen parent) {
        super(Component.literal("Skip Empty Slot"));
        this.parent = parent;
    }

    static boolean japanese() {
        try {
            return "ja_jp".equals(Minecraft.getInstance().getLanguageManager().getSelected());
        } catch (Throwable t) {
            return false;
        }
    }

    static Component text(String en, String ja) {
        return Component.literal(japanese() ? ja : en);
    }

    private static Component onOff(String en, String ja, boolean on) {
        return japanese()
                ? Component.literal(ja + "：" + (on ? "オン" : "オフ"))
                : Component.literal(en + ": " + (on ? "ON" : "OFF"));
    }

    private static Component distinguish(String en, String ja, boolean on) {
        return japanese()
                ? Component.literal(ja + "：" + (on ? "オン" : "オフ"))
                : Component.literal(en + ": " + (on ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        ModConfig cfg = ModConfig.get();
        int w = 260;
        int x = this.width / 2 - w / 2;
        int y = Math.max(8, this.height / 2 - 84);

        addRenderableWidget(new StringWidget(x, y, w, 12, this.title, Minecraft.getInstance().font));
        y += 20;

        addRenderableWidget(Button.builder(onOff("Scroll loop", "ループスクロール", cfg.loop), b -> {
            cfg.loop = !cfg.loop;
            b.setMessage(onOff("Scroll loop", "ループスクロール", cfg.loop));
            slider.active = cfg.loop;
        }).bounds(x, y, w, 20)
                .tooltip(Tooltip.create(text("Wrap around from one end of the hotbar to the other.",
                        "ホットバー両端間の循環移動を有効化。")))
                .build());
        y += 24;

        slider = addRenderableWidget(new NoLoopSlider(x, y, w, 20));
        slider.active = cfg.loop;
        y += 36; // ループ関連と重複アイテム関連の区切り

        addRenderableWidget(Button.builder(onOff("One slot per item", "重複アイテム統合", cfg.skipDuplicates), b -> {
            cfg.skipDuplicates = !cfg.skipDuplicates;
            b.setMessage(onOff("One slot per item", "重複アイテム統合", cfg.skipDuplicates));
            damageButton.active = cfg.skipDuplicates;
            enchantButton.active = cfg.skipDuplicates;
        }).bounds(x, y, w, 20)
                .tooltip(Tooltip.create(text("When the same item is in several slots, only the leftmost one is selected.",
                        "同一アイテムが複数スロットに存在する場合、最左端スロットのみ選択対象。")))
                .build());
        y += 26;

        // 重複アイテムの判定（耐久値・エンチャントが違っても統合するか）
        addRenderableWidget(new StringWidget(x, y, w, 12, text("Tool merge check", "ツールの統合判定"), Minecraft.getInstance().font));
        y += 14;
        int half = (w - 4) / 2;
        damageButton = addRenderableWidget(Button.builder(distinguish("Durability", "耐久値", cfg.compareDamage), b -> {
            cfg.compareDamage = !cfg.compareDamage;
            b.setMessage(distinguish("Durability", "耐久値", cfg.compareDamage));
        }).bounds(x, y, half, 20)
                .tooltip(Tooltip.create(text("Merge only if durability is identical.",
                        "耐久値が同一の場合のみ統合。")))
                .build());
        enchantButton = addRenderableWidget(Button.builder(distinguish("Enchantments", "エンチャント", cfg.compareEnchantments), b -> {
            cfg.compareEnchantments = !cfg.compareEnchantments;
            b.setMessage(distinguish("Enchantments", "エンチャント", cfg.compareEnchantments));
        }).bounds(x + w - half, y, half, 20)
                .tooltip(Tooltip.create(text("Merge only if enchantments (including levels) are identical.",
                        "エンチャント（レベル含む）が同一の場合のみ統合。")))
                .build());
        damageButton.active = cfg.skipDuplicates;
        enchantButton.active = cfg.skipDuplicates;
        y += 32;

        // 下段：設定リセット（確認画面を表示）と完了
        addRenderableWidget(Button.builder(text("Reset settings", "設定リセット"), b -> {
            ModConfig.save();
            open(new ResetConfirmScreen(parent));
        }).bounds(x, y, half, 20).build());
        addRenderableWidget(Button.builder(text("Done", "完了"), b -> onClose()).bounds(x + w - half, y, half, 20).build());
    }

    @Override
    public void onClose() {
        ModConfig.save();
        open(parent);
    }

    /** 画面を切り替える（26.2 から場所が変わった） */
    public static void open(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }

    /** 設定リセットの確認画面。誤操作防止のため「OK」は2秒間押せない */
    private static class ResetConfirmScreen extends Screen {
        private static final int DELAY_TICKS = 40;
        private final Screen settingsParent;
        private Button ok;
        private int ticks;

        ResetConfirmScreen(Screen settingsParent) {
            super(text("Reset settings", "設定リセット"));
            this.settingsParent = settingsParent;
        }

        @Override
        protected void init() {
            int w = 260;
            int x = this.width / 2 - w / 2;
            int y = this.height / 2 - 40;
            addRenderableWidget(new StringWidget(x, y, w, 12, this.title, Minecraft.getInstance().font));
            addRenderableWidget(new StringWidget(x, y + 18, w, 12,
                    text("Reset all settings to their defaults?", "全設定を初期値にリセットします。よろしいですか？"),
                    Minecraft.getInstance().font));
            int half = (w - 4) / 2;
            ok = addRenderableWidget(Button.builder(okLabel(), b -> {
                ModConfig.reset();
                open(new SettingsScreen(settingsParent));
            }).bounds(x, y + 44, half, 20).build());
            ok.active = ticks >= DELAY_TICKS;
            addRenderableWidget(Button.builder(text("Cancel", "キャンセル"), b -> onClose())
                    .bounds(x + w - half, y + 44, half, 20).build());
        }

        private Component okLabel() {
            int remain = (DELAY_TICKS - ticks + 19) / 20;
            return Component.literal(remain > 0 ? "OK (" + remain + ")" : "OK");
        }

        @Override
        public void tick() {
            super.tick();
            if (ticks < DELAY_TICKS) {
                ticks++;
                if (ok != null) {
                    ok.setMessage(okLabel());
                    ok.active = ticks >= DELAY_TICKS;
                }
            }
        }

        @Override
        public void onClose() {
            open(new SettingsScreen(settingsParent));
        }
    }

    /** 「アイテムが n 個以下ならループしない」（1～9） */
    private static class NoLoopSlider extends AbstractSliderButton {
        NoLoopSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(), (ModConfig.get().noLoopAtOrBelow - 1) / 8.0);
            updateMessage();
        }

        private int n() {
            return 1 + (int) Math.round(this.value * 8);
        }

        @Override
        protected void updateMessage() {
            int n = n();
            setMessage(Component.literal(japanese()
                    ? "ループ無効条件：アイテム" + n + "個以下"
                    : "No loop when items ≤ " + n));
        }

        @Override
        protected void applyValue() {
            ModConfig.get().noLoopAtOrBelow = n();
        }
    }
}
