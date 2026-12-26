package com.goetyfocusrevert.menu;

import com.goetyfocusrevert.GoetyFocusRevert;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Menu type for the Z-key "储存聚晶包" screen (one slot that holds a Focus Bag / Focus Pack item).
 */
public final class ModMenuTypes {

    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, GoetyFocusRevert.MODID);

    public static final RegistryObject<MenuType<WandBagMenu>> WAND_BAG =
            MENU_TYPES.register("wand_bag", () -> IForgeMenuType.create(WandBagMenu::createClientSide));

    private ModMenuTypes() {
    }
}
