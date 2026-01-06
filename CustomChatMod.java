package com.yourname.customchat;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("customchat")
public class CustomChatMod {
    public static final String MOD_ID = "customchat";
    public static final Logger LOGGER = LogManager.getLogger();
    private static int lastCustomColor = 0xFFFFFF;

    public CustomChatMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::clientSetup);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new ChatHudRenderer());
        MinecraftForge.EVENT_BUS.register(new ChatEventHandler());

        AvatarManager.getInstance();
        LOGGER.info("Custom Chat Mod initialized!");
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            LOGGER.info("Custom Chat Mod client setup complete!");
        });
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        MessageCommand.register(event.getDispatcher());
        ClearChatCommand.register(event.getDispatcher());
    }

    public static void setLastCustomColor(int color) {
        lastCustomColor = color;
    }

    public static int getLastCustomColor() {
        return lastCustomColor;
    }
}