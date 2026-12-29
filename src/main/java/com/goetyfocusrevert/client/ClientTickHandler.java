package com.goetyfocusrevert.client;

import com.goetyfocusrevert.GoetyFocusRevert;
import com.goetyfocusrevert.grimoire.GrimoireKind;
import com.goetyfocusrevert.network.C2SOpenWandBag;
import com.goetyfocusrevert.network.C2SOpenGrimoire;
import com.goetyfocusrevert.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 客户端每 tick 检查一次 Z 键：按下就请服务端打开手里魔杖的「储存聚晶包」界面。
 */
@Mod.EventBusSubscriber(modid = GoetyFocusRevert.MODID, value = Dist.CLIENT)
public final class ClientTickHandler {

    private ClientTickHandler() {
    }

    private static int autoTicks = 0;
    private static int autoWorldTicks = 0;
    private static int openWheelTicks = 0;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null) {
            ClientAlertState.clear();
        } else {
            long gameTime = minecraft.f_91073_ != null ? minecraft.f_91073_.m_46467_() : 0L;
            ClientAlertState.tick(gameTime);
        }

        // 自动进世界（仅测试用）：-Dgoetyfocusrevert.autoworld=<存档文件夹名>
        String autoWorld = System.getProperty("goetyfocusrevert.autoworld");
        if (autoWorld != null && minecraft.f_91074_ == null && minecraft.f_91080_ != null) {
            autoWorldTicks++;
            if (autoWorldTicks == 120) {
                org.apache.logging.log4j.LogManager.getLogger("goetyfocusrevert")
                        .info("[goetyfocusrevert] autoworld: opening level {}", autoWorld);
                minecraft.m_231466_().m_233133_(minecraft.f_91080_, autoWorld);
            }
        }

        // 自测钩子：-Dgoetyfocusrevert.autotest=200 表示进入世界后第 200 tick 自动发一次包
        String auto = System.getProperty("goetyfocusrevert.autotest");
        if (auto != null && minecraft.f_91074_ != null && minecraft.f_91080_ == null) {
            autoTicks++;
            if (autoTicks == Integer.parseInt(auto)) {
                org.apache.logging.log4j.LogManager.getLogger("goetyfocusrevert")
                        .info("[goetyfocusrevert] autotest: sending C2S open-bag at tick {}", autoTicks);
                ModNetwork.CHANNEL.sendToServer(new C2SOpenWandBag());
            }
        }

        // 界面自测钩子（仅测试用）：-Dgoetyfocusrevert.openwheel=200
        // 进入世界后第 200 tick 自动打开一次法术圆盘，用来验证 FocusRadialMenuScreenMixin 的注入是否成立。
        String openWheel = System.getProperty("goetyfocusrevert.openwheel");
        if (openWheel != null && minecraft.f_91074_ != null && minecraft.f_91080_ == null) {
            openWheelTicks++;
            if (openWheelTicks == Integer.parseInt(openWheel)) {
                org.apache.logging.log4j.LogManager.getLogger("goetyfocusrevert")
                        .info("[goetyfocusrevert] openwheel: opening FocusRadialMenuScreen at tick {}", openWheelTicks);
                minecraft.m_91152_(new com.Polarice3.Goety.client.gui.screen.inventory.FocusRadialMenuScreen());
            }
        }

        // m_90859_ = KeyMapping#consumeClick()（消费一次点击）。
        // 注意：m_90857_ 是 isDown()，以前误当成 consumeClick 用，按住 Z 会死循环狂发包把服务器刷爆。
        if (ClientModEvents.TOGGLE_FOCUS.m_90859_()) {
            if (minecraft.f_91074_ != null && minecraft.f_91080_ == null) {
                ModNetwork.CHANNEL.sendToServer(new C2SOpenWandBag());
            }
        }

        // X 键：手持亲善/怨恨/坚守之书时打开管理界面。
        if (ClientModEvents.OPEN_GRIMOIRE.m_90859_()) {
            if (minecraft.f_91074_ != null && minecraft.f_91080_ == null
                    && (GrimoireKind.fromStack(minecraft.f_91074_.m_21205_()) != null
                    || GrimoireKind.fromStack(minecraft.f_91074_.m_21206_()) != null)) {
                ModNetwork.CHANNEL.sendToServer(new C2SOpenGrimoire());
            }
        }
    }
}
