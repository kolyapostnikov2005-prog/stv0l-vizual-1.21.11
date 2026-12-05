/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.core.Holder
 *  net.minecraft.network.chat.CommonComponents
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.ComponentUtils
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.chat.Style
 *  net.minecraft.tags.EnchantmentTags
 *  net.minecraft.world.item.enchantment.Enchantment
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.example.mixin;

import com.example.StorageClusterMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Enchantment.class})
public abstract class EnchantmentMixin {
    @Inject(method={"getFullname"}, at={@At(value="RETURN")}, cancellable=true)
    private static void im_stv0l$numericEnchantLevel(Holder<Enchantment> holder, int level, CallbackInfoReturnable<Component> cir) {
        if (!StorageClusterMod.numericEnchantsEnabled) {
            return;
        }
        MutableComponent base = ((Enchantment)holder.value()).description().copy();
        base = holder.is(EnchantmentTags.CURSE) ? ComponentUtils.mergeStyles((MutableComponent)base, (Style)Style.EMPTY.withColor(ChatFormatting.RED)) : ComponentUtils.mergeStyles((MutableComponent)base, (Style)Style.EMPTY.withColor(ChatFormatting.GRAY));
        if (level != 1 || ((Enchantment)holder.value()).getMaxLevel() != 1) {
            base.append(CommonComponents.SPACE).append((Component)Component.literal((String)Integer.toString(level)));
        }
        cir.setReturnValue(base);
    }
}

