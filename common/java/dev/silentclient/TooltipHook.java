package dev.silentclient;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public interface TooltipHook { void add(ItemStack stack, List<Component> lines, boolean advanced); }
