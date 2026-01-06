package com.yourname.customchat;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

public class ChatHudRenderer {
    private final Minecraft mc = Minecraft.getInstance();
    private static final int MAX_BUBBLE_WIDTH = 300;
    private static final int LINE_HEIGHT = 10;
    private static final int PADDING = 8;
    private static final int AVATAR_SIZE = 12;
    private static final int AVATAR_PADDING = 4;
    private static final int ANIMATION_OFFSET = 50;
    private static final int HEADER_HEIGHT = 16;
    private static final int CORNER_RADIUS = 6;

    @SubscribeEvent
    public void onRenderGui(RenderGuiEvent event) {
        renderChatBubblesHud(event.getPoseStack());
    }

    private void renderChatBubblesHud(PoseStack poseStack) {
        if (mc.player == null) return;

        Font font = mc.font;
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        var messages = ChatManager.getInstance().getActiveMessages();

        if (!messages.isEmpty()) {
            ChatMessage message = messages.get(messages.size() - 1);

            message.updateAnimation();

            if (message.isFullyDisappeared()) {
                ChatManager.getInstance().removeMessage(message);
                return;
            }

            int baseYPosition = screenHeight - 85;
            int animatedY = calculateAnimatedYPosition(baseYPosition, message.getAnimationProgress());

            renderMessage(poseStack, message, screenWidth, animatedY, font);
        }
    }

    private int calculateAnimatedYPosition(int baseY, float progress) {
        int startY = baseY + ANIMATION_OFFSET;
        int endY = baseY;
        float easedProgress = easeOutCubic(progress);
        return (int) (startY + (endY - startY) * easedProgress);
    }

    private float easeOutCubic(float x) {
        return (float) (1 - Math.pow(1 - x, 3));
    }

    private float easeInCubic(float x) {
        return x * x * x;
    }

    private void renderMessage(PoseStack poseStack, ChatMessage message, int screenWidth, int y, Font font) {
        String playerName = message.getPlayerName();
        String messageText = message.getAnimatedMessageText();

        float disappearProgress = message.getDisappearProgress();
        int slideOffset = 0;

        if (message.isDisappearing()) {
            slideOffset = (int) (screenWidth * easeInCubic(disappearProgress));
        }

        // Разделяем на две части: шапка и текст
        List<String> wrappedMessageLines = wrapPlainText(font, messageText);

        // ШАПКА с аватаркой и именем
        int headerWidth = calculateHeaderWidth(font, playerName);
        int bubbleWidth = Math.max(headerWidth, calculatePlainBubbleWidth(font, wrappedMessageLines, false));
        int bubbleHeight = HEADER_HEIGHT + calculateBubbleHeight(wrappedMessageLines, false);

        int x = (screenWidth - bubbleWidth) / 2 + slideOffset;

        // ОБЩИЙ ФОН с скруглениями - одинаковой прозрачности
        int backgroundColor = 0x66000000; // 40% прозрачности
        renderRoundedRect(poseStack, x, y, bubbleWidth, bubbleHeight, CORNER_RADIUS, backgroundColor);

        // ШАПКА с цветным акцентом
        renderHeaderBackground(poseStack, x, y, bubbleWidth, HEADER_HEIGHT, message.getColor());

        // Аватарка в шапке
        renderAvatar(poseStack, message.getAvatar(), x + PADDING, y + 2, AVATAR_SIZE);

        // Имя игрока в шапке (цветное)
        int nameColor = message.getColor();
        font.drawShadow(poseStack, message.getHeaderText(), x + PADDING + AVATAR_SIZE + AVATAR_PADDING, y + 4, nameColor);

        // Текст сообщения под шапкой
        int textY = y + HEADER_HEIGHT + 4;
        renderPlainText(poseStack, font, wrappedMessageLines, x + PADDING, textY, 0xFFFFFF, message);
    }

    private void renderRoundedRect(PoseStack poseStack, int x, int y, int width, int height, int radius, int color) {
        // Основной прямоугольник
        GuiComponent.fill(poseStack, x + radius, y, x + width - radius, y + height, color);
        GuiComponent.fill(poseStack, x, y + radius, x + width, y + height - radius, color);

        // Углы
        GuiComponent.fill(poseStack, x, y, x + radius, y + radius, color); // Левый верхний
        GuiComponent.fill(poseStack, x + width - radius, y, x + width, y + radius, color); // Правый верхний
        GuiComponent.fill(poseStack, x, y + height - radius, x + radius, y + height, color); // Левый нижний
        GuiComponent.fill(poseStack, x + width - radius, y + height - radius, x + width, y + height, color); // Правый нижний
    }

    private void renderHeaderBackground(PoseStack poseStack, int x, int y, int width, int height, int color) {
        // Скругленная шапка
        renderRoundedRect(poseStack, x, y, width, height, CORNER_RADIUS, 0xAA000000); // 66% прозрачности

        // Цветная полоска слева
        int accentColor = color | 0xFF000000; // Полностью непрозрачная
        GuiComponent.fill(poseStack, x, y + 2, x + 3, y + height - 2, accentColor);
    }

    private int calculateHeaderWidth(Font font, String playerName) {
        return font.width(playerName) + PADDING * 2 + AVATAR_SIZE + AVATAR_PADDING;
    }

    private void renderPlainText(PoseStack poseStack, Font font, List<String> wrappedLines, int x, int y, int color, ChatMessage message) {
        int currentY = y;
        for (String line : wrappedLines) {
            font.drawShadow(poseStack, line, x, currentY, color);
            currentY += LINE_HEIGHT;
        }
    }

    private void renderAvatar(PoseStack poseStack, String avatarName, int x, int y, int size) {
        if (avatarName == null || avatarName.isEmpty()) {
            return;
        }

        try {
            ResourceLocation avatarTexture = new ResourceLocation("customchat", "textures/avatars/" + avatarName + ".png");

            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.setShaderTexture(0, avatarTexture);

            GuiComponent.blit(poseStack, x, y, 0, 0, size, size, size, size);

        } catch (Exception e) {
            drawDefaultAvatarHud(poseStack, x, y, size, avatarName);
        }
    }

    private void drawDefaultAvatarHud(PoseStack poseStack, int x, int y, int size, String avatarName) {
        if ("default".equals(avatarName)) {
            drawPlayerHeadAvatarHud(poseStack, x, y, size);
        } else {
            drawFallbackAvatarHud(poseStack, x, y, size, avatarName);
        }
    }

    private void drawPlayerHeadAvatarHud(PoseStack poseStack, int x, int y, int size) {
        // Голова (синий цвет)
        GuiComponent.fill(poseStack, x, y, x + size, y + size, 0xFF3366FF);

        // Глаза (черные)
        int eyeSize = size / 4;
        int eyeOffset = size / 4;

        GuiComponent.fill(poseStack,
                x + eyeOffset,
                y + eyeOffset,
                x + eyeOffset + eyeSize,
                y + eyeOffset + eyeSize,
                0xFF000000);

        GuiComponent.fill(poseStack,
                x + size - eyeOffset - eyeSize,
                y + eyeOffset,
                x + size - eyeOffset,
                y + eyeOffset + eyeSize,
                0xFF000000);

        // Рот (черная линия)
        int mouthY = y + size - eyeOffset;
        GuiComponent.fill(poseStack,
                x + eyeOffset,
                mouthY,
                x + size - eyeOffset,
                mouthY + 1,
                0xFF000000);
    }

    private void drawFallbackAvatarHud(PoseStack poseStack, int x, int y, int size, String avatarName) {
        int color = getAvatarColorHud(avatarName);
        GuiComponent.fill(poseStack, x, y, x + size, y + size, 0xFF000000 | color);

        Font font = Minecraft.getInstance().font;
        String letter = avatarName.length() > 0 ? String.valueOf(avatarName.charAt(0)).toUpperCase() : "?";
        int textX = x + (size - font.width(letter)) / 2;
        int textY = y + (size - 8) / 2;
        font.drawShadow(poseStack, letter, textX, textY, 0xFFFFFF);
    }

    private int getAvatarColorHud(String avatarName) {
        if (avatarName == null || avatarName.isEmpty()) {
            return 0x888888;
        }

        int hash = avatarName.hashCode();
        int r = (hash & 0xFF0000) >> 16;
        int g = (hash & 0x00FF00) >> 8;
        int b = hash & 0x0000FF;

        r = Math.min(255, r + 50);
        g = Math.min(255, g + 50);
        b = Math.min(255, b + 50);

        return (r << 16) | (g << 8) | b;
    }

    private List<String> wrapPlainText(Font font, String text) {
        List<String> lines = new ArrayList<>();
        int availableWidth = MAX_BUBBLE_WIDTH - PADDING * 2;

        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            String testLine = currentLine.length() > 0 ? currentLine + " " + word : word;
            if (font.width(testLine) <= availableWidth) {
                currentLine.append(currentLine.length() > 0 ? " " + word : word);
            } else {
                if (currentLine.length() > 0) {
                    lines.add(currentLine.toString());
                }
                currentLine = new StringBuilder(word);
            }
        }

        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }

        return lines;
    }

    private int calculatePlainBubbleWidth(Font font, List<String> wrappedLines, boolean hasAvatar) {
        int maxWidth = 0;
        for (String line : wrappedLines) {
            maxWidth = Math.max(maxWidth, font.width(line));
        }

        int avatarSpace = hasAvatar ? AVATAR_SIZE + AVATAR_PADDING : 0;
        return Math.min(MAX_BUBBLE_WIDTH, maxWidth + PADDING * 2 + avatarSpace);
    }

    private int calculateBubbleHeight(List<String> wrappedLines, boolean hasAvatar) {
        int textHeight = wrappedLines.size() * LINE_HEIGHT + PADDING;
        return HEADER_HEIGHT + textHeight;
    }
}