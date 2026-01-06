package com.yourname.customchat;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public class AvatarManager {
    private static final AvatarManager INSTANCE = new AvatarManager();

    public AvatarManager() {
    }

    public static AvatarManager getInstance() {
        return INSTANCE;
    }

    public boolean hasAvatar(String avatarName) {
        if (avatarName == null || avatarName.isEmpty()) {
            return false;
        }

        try {
            ResourceLocation texture = getAvatarTexture(avatarName);
            // Пробуем загрузить текстуру
            Minecraft.getInstance().getTextureManager().getTexture(texture);
            return true;
        } catch (Exception e) {
            System.err.println("Аватарка не найдена: " + avatarName);
            return false;
        }
    }

    public ResourceLocation getAvatarTexture(String avatarName) {
        if (avatarName == null || avatarName.isEmpty()) {
            return new ResourceLocation("customchat", "textures/avatars/default.png");
        }

        return new ResourceLocation("customchat", "textures/avatars/" + "default" + ".png");
    }
}