package dev.silentclient.modules;

import dev.silentclient.*;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Picks the fastest hotbar tool for the block you mine and returns to your old slot afterwards. */
public class AutoSwitch extends Feature {
    private final Settings.Bool back = add(new Settings.Bool("Switch back", true));
    private final Settings.Num backDelay = add(new Settings.Num("Switch back delay (ticks)", 5, 0, 40, 1));
    private final Settings.Bool weapon = add(new Settings.Bool("Sword when attacking mobs", true));
    private final Settings.Bool noBreak = add(new Settings.Bool("Skip nearly broken tools", true));
    private int original = -1, idle;

    public AutoSwitch() { super("Auto Switch", "Best tool for the block, then back to your old slot.", Category.UTILITY); }

    private boolean ok(ItemStack s) {
        return !noBreak.value || !s.isDamageableItem() || s.getMaxDamage() - s.getDamageValue() > 2;
    }

    @Override public void onTick(Minecraft mc) {
        if (mc.player == null || mc.level == null || Compat.screen(mc) != null) return;
        Inventory inv = mc.player.getInventory();
        boolean attack = mc.options.keyAttack.isDown();
        int cur = inv.getSelectedSlot();
        if (attack && mc.hitResult instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
            BlockState st = mc.level.getBlockState(bhr.getBlockPos());
            int best = cur; float bestSpeed = inv.getItem(cur).getDestroySpeed(st);
            for (int i = 0; i < 9; i++) {
                ItemStack s = inv.getItem(i);
                if (!ok(s)) continue;
                float sp = s.getDestroySpeed(st);
                if (sp > bestSpeed + 0.01f) { best = i; bestSpeed = sp; }
            }
            idle = 0;
            if (best != cur) { if (original == -1) original = cur; inv.setSelectedSlot(best); }
        } else if (attack && weapon.value && mc.hitResult instanceof EntityHitResult) {
            idle = 0;
            for (int i = 0; i < 9; i++) {
                ItemStack s = inv.getItem(i);
                if (ok(s) && s.is(ItemTags.SWORDS)) {
                    if (i != cur) { if (original == -1) original = cur; inv.setSelectedSlot(i); }
                    break;
                }
            }
        } else if (original != -1) {
            if (!back.value) { original = -1; return; }
            if (++idle >= backDelay.i()) { inv.setSelectedSlot(original); original = -1; idle = 0; }
        }
    }
}
