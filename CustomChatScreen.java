package com.yourname.customchat;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.List;
import java.util.ArrayList;

public class CustomChatScreen extends Screen {
    private static final int HEADER_HEIGHT = 18;
    private static final int FOOTER_HEIGHT = 18;
    private static final int TEXTURE_WIDTH = 256;
    private static final int MESSAGE_SPACING = 20;
    private static final int CHAT_MARGIN_SIDES = 15;
    private static final int SNAP_THRESHOLD = 5;
    private static final int CONTENT_PADDING_TOP = 8;
    private static final int CONTENT_PADDING_BOTTOM = 8;
    private static final int CORNER_RADIUS = 6;

    private List<ChatMessage> messageHistory;
    private ResourceLocation headerTexture;
    private ResourceLocation footerTexture;
    private float scrollOffset;
    private float targetScrollOffset;
    private int maxScrollOffset;
    private int chatCenterX;
    private int chatLeftX;
    private int chatContentTop;
    private int chatContentBottom;
    private int contentAreaTop;
    private int contentAreaBottom;
    private long screenOpenTime;
    private float openAnimationProgress;
    private boolean isClosing = false;
    private long closeStartTime;
    private float closeAnimationProgress;

    public CustomChatScreen() {
        super(Component.literal("Custom Chat"));
        this.messageHistory = ChatManager.getInstance().getMessageHistory();
        this.scrollOffset = 0;
        this.targetScrollOffset = 0;
        this.screenOpenTime = System.currentTimeMillis();
        this.openAnimationProgress = 0.0f;
        this.isClosing = false;
        this.closeAnimationProgress = 0.0f;

        this.headerTexture = new ResourceLocation("customchat", "textures/gui/chat_top.png");
        this.footerTexture = new ResourceLocation("customchat", "textures/gui/chat_bottom.png");
    }

    @Override
    protected void init() {
        super.init();
        this.chatCenterX = this.width / 2;
        this.chatLeftX = chatCenterX - TEXTURE_WIDTH / 2;

        this.chatContentTop = HEADER_HEIGHT;
        this.chatContentBottom = this.height - FOOTER_HEIGHT;

        this.contentAreaTop = chatContentTop + CONTENT_PADDING_TOP;
        this.contentAreaBottom = chatContentBottom - CONTENT_PADDING_BOTTOM;

        calculateMaxScrollOffset();
    }

    private void calculateMaxScrollOffset() {
        int totalHeight = calculateTotalMessagesHeight();
        int availableHeight = contentAreaBottom - contentAreaTop - 10;

        this.maxScrollOffset = Math.max(0, totalHeight - availableHeight);
        this.scrollOffset = Math.min(scrollOffset, maxScrollOffset);
        this.targetScrollOffset = Math.min(targetScrollOffset, maxScrollOffset);

        if (maxScrollOffset == 0) {
            this.scrollOffset = 0;
            this.targetScrollOffset = 0;
        }
    }

    private int calculateTotalMessagesHeight() {
        int totalHeight = 0;
        int maxMessages = Math.min(messageHistory.size(), 100);

        for (int i = 0; i < maxMessages; i++) {
            ChatMessage message = messageHistory.get(i);
            totalHeight += calculateMessageHeight(message) + MESSAGE_SPACING;
        }

        return totalHeight + 20;
    }

    private int calculateMessageHeight(ChatMessage message) {
        String messageText = message.getMessageText();
        List<String> wrappedLines = wrapPlainTextForChat(Minecraft.getInstance().font, messageText);
        return (wrappedLines.size() * 10) + 20; // 20px для шапки
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        updateAnimations();

        if (isClosing && closeAnimationProgress >= 1.0f) {
            KeyInputHandler.setLastCloseTime();
            this.minecraft.setScreen(null);
            return;
        }

        // ОБЩАЯ АНИМАЦИЯ ДЛЯ ВСЕХ ЭЛЕМЕНТОВ
        float globalProgress = getCurrentAnimationProgress();
        float globalAlpha = globalProgress;

        renderAnimatedBackground(poseStack, globalAlpha);

        updateSmoothScrolling();

        renderAnimatedHeader(poseStack, chatLeftX, 0, globalAlpha);

        int footerY = this.height - FOOTER_HEIGHT;
        renderAnimatedFooter(poseStack, chatLeftX, footerY, globalAlpha);

        renderAnimatedChatBackground(poseStack, chatLeftX, HEADER_HEIGHT, TEXTURE_WIDTH, this.height - HEADER_HEIGHT - FOOTER_HEIGHT, globalAlpha);

        renderContentBlocks(poseStack, globalAlpha);

        renderMessages(poseStack, font, globalProgress);

        super.render(poseStack, mouseX, mouseY, partialTicks);
    }

    private void updateAnimations() {
        long currentTime = System.currentTimeMillis();

        if (isClosing) {
            long elapsedClose = currentTime - closeStartTime;
            float closeDuration = 500.0f;
            this.closeAnimationProgress = Math.min(1.0f, elapsedClose / closeDuration);
        } else {
            long elapsedOpen = currentTime - screenOpenTime;
            float openDuration = 600.0f;
            this.openAnimationProgress = Math.min(1.0f, elapsedOpen / openDuration);
        }
    }

    private float easeOutCubic(float x) {
        return (float) (1 - Math.pow(1 - x, 3));
    }

    private float easeInCubic(float x) {
        return x * x * x;
    }

    private float getCurrentAnimationProgress() {
        if (isClosing) {
            return 1.0f - easeInCubic(closeAnimationProgress);
        }
        return easeOutCubic(openAnimationProgress);
    }

    private int calculateAnimatedYPosition(int baseY, float progress) {
        if (isClosing) {
            int startY = baseY;
            int endY = baseY + 100;
            return (int) (startY + (endY - startY) * easeInCubic(closeAnimationProgress));
        } else {
            int startY = baseY + 50;
            int endY = baseY;
            return (int) (startY + (endY - startY) * progress);
        }
    }

    private void renderAnimatedBackground(PoseStack poseStack, float alpha) {
        float progress = getCurrentAnimationProgress();
        float bgAlpha = progress * 0.75f * alpha;
        int color = (int)(bgAlpha * 255) << 24;
        this.fillGradient(poseStack, 0, 0, this.width, this.height, color, color);
    }

    private void renderAnimatedHeader(PoseStack poseStack, int x, int y, float alpha) {
        float progress = getCurrentAnimationProgress();
        int animatedY = calculateAnimatedYPosition(y, progress);

        try {
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, progress * alpha);
            RenderSystem.setShaderTexture(0, headerTexture);

            GuiComponent.blit(poseStack, x, animatedY, 0, 0, TEXTURE_WIDTH, HEADER_HEIGHT, TEXTURE_WIDTH, HEADER_HEIGHT);

        } catch (Exception e) {
            GuiComponent.fill(poseStack, x, animatedY, x + TEXTURE_WIDTH, animatedY + HEADER_HEIGHT, 0xFF333333);
            Font font = Minecraft.getInstance().font;
            font.drawShadow(poseStack, "Custom Chat", x + 10, animatedY + 5, 0xFFFFFF);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderAnimatedFooter(PoseStack poseStack, int x, int y, float alpha) {
        float progress = getCurrentAnimationProgress();
        int animatedY = calculateAnimatedYPosition(y, progress);

        try {
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, progress * alpha);
            RenderSystem.setShaderTexture(0, footerTexture);

            GuiComponent.blit(poseStack, x, animatedY, 0, 0, TEXTURE_WIDTH, FOOTER_HEIGHT, TEXTURE_WIDTH, FOOTER_HEIGHT);

        } catch (Exception e) {
            GuiComponent.fill(poseStack, x, animatedY, x + TEXTURE_WIDTH, animatedY + FOOTER_HEIGHT, 0xFF222222);

            Font font = Minecraft.getInstance().font;
            String info = "Сообщений: " + messageHistory.size();
            font.drawShadow(poseStack, info, x + 10, animatedY + 5, 0xAAAAAA);

            String hint = "Закрыть: H или ESC";
            font.drawShadow(poseStack, hint, x + TEXTURE_WIDTH - font.width(hint) - 10, animatedY + 5, 0xAAAAAA);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderAnimatedChatBackground(PoseStack poseStack, int x, int y, int width, int height, float alpha) {
        float progress = getCurrentAnimationProgress();
        float bgAlpha = progress * 0.4f * alpha;

        GuiComponent.fill(poseStack,
                x, y,
                x + width, y + height,
                (int)(bgAlpha * 255) << 24
        );
    }

    private void updateSmoothScrolling() {
        if (isClosing) return;

        float diff = targetScrollOffset - scrollOffset;
        if (Math.abs(diff) > 0.1f) {
            scrollOffset += diff * 0.3f;
        } else {
            scrollOffset = targetScrollOffset;
        }

        scrollOffset = Math.max(0, Math.min(maxScrollOffset, scrollOffset));
        targetScrollOffset = Math.max(0, Math.min(maxScrollOffset, targetScrollOffset));
    }

    private int findNearestSnapPosition(float currentScroll) {
        if (messageHistory.isEmpty()) return 0;

        int totalHeight = 0;
        int bestSnapPosition = 0;
        float bestDistance = Float.MAX_VALUE;

        for (int i = 0; i < Math.min(messageHistory.size(), 100); i++) {
            ChatMessage message = messageHistory.get(i);
            int messageHeight = calculateMessageHeight(message);
            int sectionHeight = messageHeight + MESSAGE_SPACING;

            float distance = Math.abs(currentScroll - totalHeight);
            if (distance < bestDistance) {
                bestDistance = distance;
                bestSnapPosition = totalHeight;
            }

            distance = Math.abs(currentScroll - (totalHeight + sectionHeight / 2));
            if (distance < bestDistance) {
                bestDistance = distance;
                bestSnapPosition = totalHeight;
            }

            totalHeight += sectionHeight;
        }

        return bestSnapPosition;
    }

    private void renderContentBlocks(PoseStack poseStack, float alpha) {
        float progress = getCurrentAnimationProgress();
        float blockAlpha = progress * 0.4f * alpha;
        int color = (int)(blockAlpha * 255) << 24;

        GuiComponent.fill(poseStack,
                chatLeftX, chatContentTop,
                chatLeftX + TEXTURE_WIDTH, contentAreaTop,
                color
        );

        GuiComponent.fill(poseStack,
                chatLeftX, contentAreaBottom,
                chatLeftX + TEXTURE_WIDTH, chatContentBottom,
                color
        );
    }

    private void renderMessages(PoseStack poseStack, Font font, float globalProgress) {
        int visibleAreaTop = contentAreaTop + 5;
        int visibleAreaBottom = contentAreaBottom - 5;
        int visibleHeight = visibleAreaBottom - visibleAreaTop;

        int currentY = visibleAreaTop - (int)scrollOffset;
        int maxMessages = Math.min(messageHistory.size(), 100);

        float messageAnimationProgress = globalProgress;

        for (int i = 0; i < maxMessages; i++) {
            ChatMessage message = messageHistory.get(i);
            int messageHeight = calculateMessageHeight(message);

            boolean isVisible = currentY + messageHeight > visibleAreaTop && currentY < visibleAreaBottom;

            if (isVisible) {
                renderAnimatedMessageInChat(poseStack, message, currentY, font, messageAnimationProgress);
            }

            currentY += messageHeight + MESSAGE_SPACING;

            if (currentY > visibleAreaBottom + visibleHeight) {
                break;
            }
        }
    }

    private int renderAnimatedMessageInChat(PoseStack poseStack, ChatMessage message, int y, Font font, float animationProgress) {
        message.updateTypewriterAnimation();

        String playerName = message.getPlayerName();
        String messageText = message.getAnimatedMessageText();

        List<String> wrappedMessageLines = wrapPlainTextForChat(font, messageText);

        // ШАПКА
        int headerWidth = calculateHeaderWidthForChat(font, playerName);
        int headerHeight = 16;
        int bubbleWidth = Math.max(headerWidth, calculatePlainBubbleWidthForChat(font, wrappedMessageLines, false));
        int bubbleHeight = headerHeight + calculateBubbleHeightForChat(wrappedMessageLines, false);

        int x = chatCenterX - bubbleWidth / 2;
        int animatedY = y;

        // ОБЩИЙ ФОН с одинаковой прозрачностью
        int backgroundColor = (int)(animationProgress * 0.4 * 255) << 24; // 40% прозрачности
        renderRoundedRect(poseStack, x, animatedY, bubbleWidth, bubbleHeight, CORNER_RADIUS, backgroundColor);

        // Шапка с темным фоном
        int headerBgColor = (int)(animationProgress * 0.66 * 255) << 24; // 66% прозрачности
        renderRoundedRect(poseStack, x, animatedY, bubbleWidth, headerHeight, CORNER_RADIUS, headerBgColor);

        // Цветная полоска в шапке
        int accentColor = applyAlphaToColor(message.getColor(), animationProgress);
        GuiComponent.fill(poseStack, x, animatedY + 2, x + 3, animatedY + headerHeight - 2, accentColor);

        // Аватарка
        renderAvatar(poseStack, message.getAvatar(), x + 8, animatedY + 2, 12, animationProgress);

        // Имя игрока (цветное!)
        int nameColor = applyAlphaToColor(message.getColor(), animationProgress);
        font.drawShadow(poseStack, message.getHeaderText(), x + 24, animatedY + 4, nameColor);

        // Текст сообщения
        int textY = animatedY + headerHeight + 4;
        renderAnimatedPlainText(poseStack, font, wrappedMessageLines, x + 8, textY, 0xFFFFFF, animationProgress);

        return bubbleHeight;
    }

    private void renderRoundedRect(PoseStack poseStack, int x, int y, int width, int height, int radius, int color) {
        // Основной прямоугольник
        GuiComponent.fill(poseStack, x + radius, y, x + width - radius, y + height, color);
        GuiComponent.fill(poseStack, x, y + radius, x + width, y + height - radius, color);

        // Углы
        GuiComponent.fill(poseStack, x, y, x + radius, y + radius, color);
        GuiComponent.fill(poseStack, x + width - radius, y, x + width, y + radius, color);
        GuiComponent.fill(poseStack, x, y + height - radius, x + radius, y + height, color);
        GuiComponent.fill(poseStack, x + width - radius, y + height - radius, x + width, y + height, color);
    }

    private int calculateHeaderWidthForChat(Font font, String playerName) {
        return font.width(playerName) + 32; // + место для аватарки и отступов
    }

    private int calculatePlainBubbleWidthForChat(Font font, List<String> wrappedLines, boolean hasAvatar) {
        int maxWidth = 0;
        for (String line : wrappedLines) {
            maxWidth = Math.max(maxWidth, font.width(line));
        }

        int avatarSpace = hasAvatar ? 14 + 4 : 0;
        return Math.min(TEXTURE_WIDTH - CHAT_MARGIN_SIDES * 2, maxWidth + 8 * 2 + avatarSpace);
    }

    private int calculateBubbleHeightForChat(List<String> wrappedLines, boolean hasAvatar) {
        int textHeight = wrappedLines.size() * 10 + 8;
        return 16 + textHeight; // 16px для шапки
    }

    private void renderAnimatedPlainText(PoseStack poseStack, Font font, List<String> wrappedLines, int x, int y, int color, float alpha) {
        int currentY = y;
        int textColor = applyAlphaToColor(color, alpha);

        for (String line : wrappedLines) {
            font.drawShadow(poseStack, line, x, currentY, textColor);
            currentY += 10;
        }
    }

    private int applyAlphaToColor(int color, float alpha) {
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int a = (int)(alpha * 255);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private List<String> wrapPlainTextForChat(Font font, String text) {
        List<String> lines = new ArrayList<>();
        int availableWidth = TEXTURE_WIDTH - CHAT_MARGIN_SIDES * 2 - 8 * 2;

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

    private void renderAvatar(PoseStack poseStack, String avatarName, int x, int y, int size, float alpha) {
        if (avatarName == null || avatarName.isEmpty()) {
            return;
        }

        try {
            ResourceLocation avatarTexture = new ResourceLocation("customchat", "textures/avatars/" + avatarName + ".png");

            Minecraft.getInstance().getTextureManager().bindForSetup(avatarTexture);

            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
            RenderSystem.setShaderTexture(0, avatarTexture);

            GuiComponent.blit(poseStack, x, y, 0, 0, size, size, size, size);

        } catch (Exception e) {
            drawDefaultAvatar(poseStack, x, y, size, alpha, avatarName);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void drawDefaultAvatar(PoseStack poseStack, int x, int y, int size, float alpha, String avatarName) {
        if ("default".equals(avatarName)) {
            drawPlayerHeadAvatar(poseStack, x, y, size, alpha);
        } else {
            drawFallbackAvatar(poseStack, x, y, size, alpha, avatarName);
        }
    }

    private void drawPlayerHeadAvatar(PoseStack poseStack, int x, int y, int size, float alpha) {
        // Голова (синий цвет)
        int headColor = applyAlphaToColor(0x3366FF, alpha);
        GuiComponent.fill(poseStack, x, y, x + size, y + size, headColor);

        // Глаза (черные)
        int eyeColor = applyAlphaToColor(0x000000, alpha);
        int eyeSize = size / 4;
        int eyeOffset = size / 4;

        // Левый глаз
        GuiComponent.fill(poseStack,
                x + eyeOffset,
                y + eyeOffset,
                x + eyeOffset + eyeSize,
                y + eyeOffset + eyeSize,
                eyeColor);

        // Правый глаз
        GuiComponent.fill(poseStack,
                x + size - eyeOffset - eyeSize,
                y + eyeOffset,
                x + size - eyeOffset,
                y + eyeOffset + eyeSize,
                eyeColor);

        // Рот (черная линия)
        int mouthY = y + size - eyeOffset;
        GuiComponent.fill(poseStack,
                x + eyeOffset,
                mouthY,
                x + size - eyeOffset,
                mouthY + 1,
                eyeColor);
    }

    private void drawFallbackAvatar(PoseStack poseStack, int x, int y, int size, float alpha, String avatarName) {
        // Цветной фон
        int color = getAvatarColor(avatarName);
        int backgroundColor = (int)(alpha * 255) << 24 | color;
        GuiComponent.fill(poseStack, x, y, x + size, y + size, backgroundColor);

        // Буква
        Font font = Minecraft.getInstance().font;
        String letter = avatarName.length() > 0 ? String.valueOf(avatarName.charAt(0)).toUpperCase() : "?";
        int textColor = applyAlphaToColor(0xFFFFFF, alpha);
        int textX = x + (size - font.width(letter)) / 2;
        int textY = y + (size - 8) / 2;
        font.drawShadow(poseStack, letter, textX, textY, textColor);
    }

    private int getAvatarColor(String avatarName) {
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

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (openAnimationProgress < 0.5f || isClosing) return true;

        float scrollAmount = (float) (delta * 15);

        targetScrollOffset = Math.max(0, Math.min(maxScrollOffset, targetScrollOffset - scrollAmount));

        if (Math.abs(scrollAmount) < 2) {
            int snapPosition = findNearestSnapPosition(targetScrollOffset);
            if (Math.abs(targetScrollOffset - snapPosition) < SNAP_THRESHOLD) {
                targetScrollOffset = snapPosition;
            }
        }

        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((keyCode == 256 || keyCode == 72) && !isClosing) {
            this.isClosing = true;
            this.closeStartTime = System.currentTimeMillis();
            KeyInputHandler.setLastCloseTime();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}