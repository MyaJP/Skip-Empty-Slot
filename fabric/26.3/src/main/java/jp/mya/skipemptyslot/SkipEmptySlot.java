/*
 * Skip Empty Slot by Mya - MIT License
 */
package jp.mya.skipemptyslot;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** ホイールでホットバーを回すとき、空のスロットを飛ばす */
public final class SkipEmptySlot {
    public static final String MOD_ID = "skip_empty_slot";

    private SkipEmptySlot() {}

    /**
     * 次に選ぶスロットを返す。
     * amount が正（ホイール上）なら左へ、負なら右へ、止まれるスロットまで進む。
     * 止まれるスロットが他に無ければ今のスロットのまま。
     */
    public static int next(double amount, int selected, int size) {
        scrolled = true;
        int dir = -(int) Math.signum(amount);
        if (dir == 0) return selected;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return Math.floorMod(selected + dir, size);
        Inventory inv = mc.player.getInventory();
        ModConfig cfg = ModConfig.get();

        boolean[] stop = new boolean[size];
        int count = 0;
        for (int i = 0; i < size; i++) {
            stop[i] = canStop(inv, i, cfg);
            if (stop[i]) count++;
        }
        // ループ：オンでも、止まれるスロットが n 個以下ならループしない
        boolean loop = cfg.loop && count > cfg.noLoopAtOrBelow;

        for (int i = 1; i < size; i++) {
            int slot = selected + dir * i;
            if (!loop && (slot < 0 || slot >= size)) break;
            slot = Math.floorMod(slot, size);
            if (stop[slot]) return slot;
        }
        return selected;
    }

    // ---- 判定の更新時に、対応するスロットへ自動で移動する ----
    private static final ItemStack[] prev = new ItemStack[9];
    private static int prevSelected = -1;
    /** 数字キーなどでプレイヤーが自分で選んだ（自動移動を一時停止中） */
    private static boolean manual;
    /** ホイールでスクロールした（自動移動を再開する） */
    private static boolean scrolled;
    /** キー操作処理の直前の選択スロット */
    private static int selectedBeforeKeys = -1;
    /** カーソルで持ち上げるなどして選択スロットから消えたアイテム（移動先を探す間だけ覚えておく） */
    private static ItemStack pendingHeld = ItemStack.EMPTY;
    private static int pendingTicks;

    /** キー操作処理の直前（mixin から） */
    public static void beforeKeybinds() {
        Minecraft mc = Minecraft.getInstance();
        selectedBeforeKeys = mc.player == null ? -1 : selectedSlot(mc.player.getInventory());
    }

    /** キー操作処理の直後（mixin から）。数字キーやピックブロックでプレイヤーが選んだら一時停止 */
    public static void afterKeybinds() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || selectedBeforeKeys < 0) return;
        if (selectedSlot(mc.player.getInventory()) != selectedBeforeKeys) manual = true;
    }

    private static int selectedSlot(Inventory inv) {
        return inv.getSelectedSlot();
    }

    /** 毎ティック呼ばれる（mixin から） */
    public static void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            prevSelected = -1;
            manual = false;
            scrolled = false;
            pendingHeld = ItemStack.EMPTY;
            return;
        }
        Inventory inv = mc.player.getInventory();
        int size = Math.min(9, Inventory.getSelectionSize());
        int sel = selectedSlot(inv);

        if (scrolled) {
            manual = false; // スクロールしたら自動移動を再開
            scrolled = false;
        }
        if (sel != prevSelected) pendingHeld = ItemStack.EMPTY;
        if (pendingTicks > 0 && --pendingTicks == 0) pendingHeld = ItemStack.EMPTY;

        if (!manual && sel == prevSelected && sel >= 0 && sel < size) {
            boolean changed = false;
            for (int i = 0; i < size; i++) {
                if (!ItemStack.matches(prev[i], inv.getItem(i))) {
                    changed = true;
                    break;
                }
            }
            if (changed) {
                ItemStack current = inv.getItem(sel);
                if (!current.isEmpty()) pendingHeld = ItemStack.EMPTY;
                else if (!prev[sel].isEmpty()) {
                    pendingHeld = prev[sel].copy(); // 一旦カーソルに持ち上げた場合に備えて覚えておく
                    pendingTicks = 20 * 30;
                }
                int target = follow(inv, sel, size);
                if (target != sel) {
                    select(inv, target);
                    sel = target;
                    pendingHeld = ItemStack.EMPTY;
                }
            }
        }
        // ホットバーが空なら最左端のスロットへ移動（カーソルでアイテムを持っている間は移動しない）
        if (!manual && sel != 0 && carried(mc).isEmpty()) {
            boolean empty = true;
            for (int i = 0; i < size; i++) {
                if (!inv.getItem(i).isEmpty()) {
                    empty = false;
                    break;
                }
            }
            if (empty) {
                select(inv, 0);
                sel = 0;
            }
        }
        for (int i = 0; i < size; i++) prev[i] = inv.getItem(i).copy();
        prevSelected = sel;
    }

    /** カーソルで持っているアイテム */
    private static ItemStack carried(Minecraft mc) {
        if (mc.gui.screen() instanceof AbstractContainerScreen<?> screen) return screen.getMenu().getCarried();
        return mc.player.containerMenu.getCarried();
    }

    private static void select(Inventory inv, int slot) {
        inv.setSelectedSlot(slot);
    }

    /** 中身が変わったあと、選ぶべきスロット */
    private static int follow(Inventory inv, int sel, int size) {
        ModConfig cfg = ModConfig.get();
        ItemStack current = inv.getItem(sel);

        // 1. 持っていたアイテムが別のスロットへ移動した：移動先を持つ
        ItemStack held = !prev[sel].isEmpty() ? prev[sel] : pendingHeld;
        if (!held.isEmpty() && !ItemStack.isSameItemSameComponents(current, held)) {
            for (int k = 0; k < size; k++) {
                if (k == sel) continue;
                ItemStack now = inv.getItem(k);
                if (!ItemStack.matches(prev[k], now) && ItemStack.isSameItemSameComponents(now, held)) {
                    return representative(inv, k, cfg);
                }
            }
        }

        // 2. ホットバーが空だったところにアイテムが入った：一番左のアイテムを持つ
        boolean wasEmpty = true;
        for (int i = 0; i < size; i++) {
            if (!prev[i].isEmpty()) {
                wasEmpty = false;
                break;
            }
        }
        if (wasEmpty) return leftmost(inv, size, cfg, sel);

        // 3. 選択中のスロットを含め、複数のアイテムが同時に入れ替わった（ホットバースワップ系MODなど）：一番左のアイテムを持つ
        if (!ItemStack.isSameItemSameComponents(prev[sel], current)) {
            int added = 0;
            for (int k = 0; k < size; k++) {
                ItemStack now = inv.getItem(k);
                if (!now.isEmpty() && !ItemStack.matches(prev[k], now)) added++;
            }
            if (added >= 2) return leftmost(inv, size, cfg, sel);
        }

        // 4. 選択中のスロットが統合される側になった：統合先（一番左）を持つ
        if (current.isEmpty()) return sel;
        return representative(inv, sel, cfg);
    }

    /** 止まれるスロットのうち一番左（無ければ今のまま） */
    private static int leftmost(Inventory inv, int size, ModConfig cfg, int fallback) {
        for (int i = 0; i < size; i++) {
            if (canStop(inv, i, cfg)) return i;
        }
        return fallback;
    }

    /** 統合先のスロット（重複アイテム統合がオフなら、そのまま） */
    private static int representative(Inventory inv, int slot, ModConfig cfg) {
        if (!cfg.skipDuplicates) return slot;
        ItemStack stack = inv.getItem(slot);
        for (int i = 0; i < slot; i++) {
            ItemStack other = inv.getItem(i);
            if (!other.isEmpty() && sameForMerge(other, stack, cfg)) return i;
        }
        return slot;
    }

    /** そのスロットで止まるか（空なら飛ばす。重複アイテム統合がオンなら、統合対象のうち一番左のものだけ止まる） */
    private static boolean canStop(Inventory inv, int slot, ModConfig cfg) {
        ItemStack stack = inv.getItem(slot);
        if (stack.isEmpty()) return false;
        if (!cfg.skipDuplicates) return true;
        for (int i = 0; i < slot; i++) {
            ItemStack other = inv.getItem(i);
            if (!other.isEmpty() && sameForMerge(other, stack, cfg)) return false;
        }
        return true;
    }

    /**
     * 統合対象か。アイテムの種類（素材を含む）が違えば常に別扱い。
     * 耐久値・エンチャントは、設定がオンなら一致が必要（エンチャントはレベルを含む）、オフなら無視。
     * 金床の修理コストは外見で判別できない値なので常に無視。
     */
    private static boolean sameForMerge(ItemStack a, ItemStack b, ModConfig cfg) {
        if (a.getItem() != b.getItem()) return false;
        return ItemStack.isSameItemSameComponents(compareKey(a, cfg), compareKey(b, cfg));
    }

    /** 比較用の複製（判定に含めない項目を削除） */
    private static ItemStack compareKey(ItemStack stack, ModConfig cfg) {
        ItemStack copy = stack.copy();
        copy.remove(DataComponents.REPAIR_COST);
        if (!cfg.compareDamage) copy.remove(DataComponents.DAMAGE);
        if (!cfg.compareEnchantments) {
            copy.remove(DataComponents.ENCHANTMENTS);
            copy.remove(DataComponents.STORED_ENCHANTMENTS);
        }
        return copy;
    }
}
