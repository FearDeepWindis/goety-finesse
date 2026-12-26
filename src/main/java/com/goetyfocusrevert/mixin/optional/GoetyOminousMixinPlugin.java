package com.goetyfocusrevert.mixin.optional;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.ModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Optional Goety Ominous compatibility mixins. They only apply when Goety Ominous
 * (mod id {@code goetyominous}) is present; the mod never references any Ominous
 * class at compile time, so building in this project stays independent of it.
 */
public final class GoetyOminousMixinPlugin implements IMixinConfigPlugin {

    private Boolean enabled;

    private boolean enabled() {
        if (this.enabled == null) {
            boolean present = false;
            try {
                ClassLoader loader = GoetyOminousMixinPlugin.class.getClassLoader();
                present = loader.getResource("com/qiuyue/goetyominous/common/entities/ai/PiglinChestGoal.class") != null;
            } catch (Throwable ignored) {
                present = false;
            }
            if (!present) {
                try {
                    present = ModList.get() != null && ModList.get().isLoaded("goetyominous");
                } catch (Throwable ignored) {
                    present = false;
                }
            }
            this.enabled = present;
        }
        return this.enabled;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return enabled();
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
