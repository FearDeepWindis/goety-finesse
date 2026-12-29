package com.goetyfocusrevert.client;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.menu.ModMenuTypes;
import com.goetyfocusrevert.menu.WandBagMenu;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * 注册 Z 键（打开手里魔杖的「储存聚晶包」界面）以及该界面的菜单屏幕。
 *
 * 注意：MenuScreens.m_96206_ 与 MenuScreens$ScreenConstructor 在原始 SRG jar 中是 private，
 * 运行时由 Forge 的 access transformer 改为 public。为了不依赖编译期 AT，这里用反射 + 动态代理注册屏幕。
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientModEvents {

    public static final KeyMapping TOGGLE_FOCUS = new KeyMapping(
            "key.goety_finesse.toggle_focus",
            GLFW.GLFW_KEY_Z,
            "key.categories.goety_finesse");

    public static final KeyMapping OPEN_GRIMOIRE = new KeyMapping(
            "key.goety_finesse.open_grimoire",
            GLFW.GLFW_KEY_X,
            "key.categories.goety_finesse");

    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_FOCUS);
        event.register(OPEN_GRIMOIRE);
    }

    @SubscribeEvent
    public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "goety_finesse_alerts", AlertOverlay.INSTANCE);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ClientModEvents::registerWandBagScreen);
    }

    @SuppressWarnings("unchecked")
    private static void registerWandBagScreen() {
        try {
            Class<?> constructorInterface = Class.forName("net.minecraft.client.gui.screens.MenuScreens$ScreenConstructor");
            Method register = MenuScreens.class.getDeclaredMethod("m_96206_", MenuType.class, constructorInterface);
            register.setAccessible(true);
            Object factory = Proxy.newProxyInstance(
                    constructorInterface.getClassLoader(),
                    new Class<?>[]{constructorInterface},
                    (proxy, method, args) -> {
                        if (args != null && args.length == 3) {
                            return new WandBagScreen((WandBagMenu) args[0], (Inventory) args[1], (Component) args[2]);
                        }
                        switch (method.getName()) {
                            case "toString":
                                return "WandBagScreenFactory";
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "equals":
                                return args != null && args.length == 1 && proxy == args[0];
                            default:
                                return null;
                        }
                    });
            register.invoke(null, ModMenuTypes.WAND_BAG.get(), factory);
        } catch (Throwable t) {
            GoetyFocusRevert.LOGGER.error("[goetyfocusrevert] failed to register WandBagScreen", t);
        }
    }
}
