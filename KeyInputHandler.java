package com.yourname.customchat;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "customchat", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class KeyInputHandler {
    private static long lastCloseTime = 0;
    private static final long COOLDOWN_MS = 200;

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();

        if (event.getKey() == 72 && mc.screen == null) {
            long currentTime = System.currentTimeMillis();

            if (currentTime - lastCloseTime >= COOLDOWN_MS) {
                mc.setScreen(new CustomChatScreen());
            }
        }
    }

    public static void setLastCloseTime() {
        lastCloseTime = System.currentTimeMillis();
    }
}