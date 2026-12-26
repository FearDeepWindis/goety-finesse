package com.goetyfocusrevert.mixin;

import com.Polarice3.Goety.common.items.magic.EsotericTesseract;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.goetyfocusrevert.enchant.ModEnchantments;
import com.goetyfocusrevert.util.TesseractCosts;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeConfigSpec;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 把四枚方匣附魔接进 Goety 的 {@link EsotericTesseract}。
 *
 * <ul>
 *   <li>占格统计：{@code getServantsInTesseract} 换成带附魔修正的 {@link TesseractCosts#total}</li>
 *   <li>容量上限：把 {@code TesseractCapacity.get()} 换成 {@link TesseractCosts#capacity}</li>
 *   <li>收纳判定：带附魔时整段接管 {@code onLeftClickEntity} 的收纳分支</li>
 *   <li>释放扣耐久：按修正后的占格扣（{@code ejectSingleServant} 的返回值）</li>
 * </ul>
 */
@Mixin(EsotericTesseract.class)
public class TesseractEnchantMixin {

    static {
        LoggerFactory.getLogger("goetyfocusrevert").info("[goetyfocusrevert] TesseractEnchantMixin applied to EsotericTesseract");
    }

    /** 占格统计：换成带「减负」修正的总和（没有附魔时与原版完全一致）。 */
    @Inject(method = "getServantsInTesseract", at = @At("HEAD"), cancellable = true)
    private static void goetyfocusrevert$enchantedCount(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (stack == null) {
            return;
        }
        cir.setReturnValue(TesseractCosts.total(stack));
    }

    /** 每放出 1 只扣的耐久：按修正后的占格算。 */
    @Inject(method = "ejectSingleServant", at = @At("RETURN"), cancellable = true)
    private static void goetyfocusrevert$discountedEject(ItemStack stack, Level level, BlockPos pos,
                                                         CallbackInfoReturnable<Integer> cir) {
        Integer base = cir.getReturnValue();
        if (base == null || base <= 0) {
            return;
        }
        cir.setReturnValue(TesseractCosts.reduced(stack, base));
    }

    /**
     * 收纳：带附魔时整段接管，按「减负」后的占格判断放不放得下。
     * 没有附魔时直接返回，交给原版逻辑。
     */
    @Inject(method = "onLeftClickEntity", at = @At("HEAD"), cancellable = true)
    private void goetyfocusrevert$storeEnchanted(ItemStack stack, Player player, Entity target,
                                                 CallbackInfoReturnable<Boolean> cir) {
        if (TesseractCosts.level(stack, ModEnchantments.TESSERACT_CAPACITY) <= 0
                && TesseractCosts.level(stack, ModEnchantments.TESSERACT_LIGHTNESS) <= 0) {
            return;
        }
        if (!(target instanceof Mob)) {
            return;
        }
        Mob mob = (Mob) target;
        if (!(mob instanceof OwnableEntity)) {
            return;
        }
        OwnableEntity ownable = (OwnableEntity) mob;
        if (!mob.m_6084_() || ownable.m_269323_() != player || !mob.m_6072_()) {
            return;
        }
        Item self = (Item) (Object) this;
        if (stack.m_41720_() != self) {
            return;
        }
        if (player.m_9236_().f_46443_) {
            return;
        }
        if (stack.m_41773_() >= stack.m_41776_()) {
            return;
        }

        cir.setReturnValue(Boolean.TRUE);

        int total = TesseractCosts.total(stack);
        int cost = TesseractCosts.costOf(stack, mob);
        if (total + cost > TesseractCosts.capacity(stack)) {
            return;
        }
        EsotericTesseract.putServantIntoTesseract(stack, mob, total + 1);
        player.m_5496_(SoundEvents.f_11771_, 1.0f, 0.75f);
        ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.f_11771_, 1.0f, 0.75f));
        mob.m_146870_();
    }

    /** 工具提示里那行「已容纳 x/y」用的是内联求和，这里直接换成修正后的数值。 */
    @Redirect(method = "m_7373_",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;m_237110_(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent goetyfocusrevert$tooltipContents(String key, Object[] args,
                                                              ItemStack stack, Level level, List<Component> tooltip,
                                                              TooltipFlag flag) {
        if ("info.goety.tesseract.contains".equals(key)) {
            return Component.m_237110_(key, TesseractCosts.total(stack), TesseractCosts.capacity(stack));
        }
        return Component.m_237110_(key, args);
    }

    /** 其它地方读容量（例如工具提示里的 x/y）：换成带「扩容」的容量。 */
    @Redirect(method = "m_7373_",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraftforge/common/ForgeConfigSpec$ConfigValue;get()Ljava/lang/Object;"))
    private Object goetyfocusrevert$capacityInTooltip(ForgeConfigSpec.ConfigValue<Integer> original,
                                                      ItemStack stack, Level level, List<Component> tooltip,
                                                      TooltipFlag flag) {
        return TesseractCosts.capacity(stack);
    }
}
