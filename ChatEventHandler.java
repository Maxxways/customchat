package com.yourname.customchat;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "customchat", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ChatEventHandler {

    @SubscribeEvent
    public static void onChatSent(ClientChatEvent event) {
        String messageText = event.getMessage();

        // Игнорируем команды (начинаются с /)
        if (messageText.startsWith("/")) {
            return;
        }

        // Отменяем оригинальное сообщение
        event.setCanceled(true);

        // Получаем имя игрока
        String playerName = getCurrentPlayerName();

        // Проверяем есть ли цвет в кавычках в начале сообщения
        String cleanMessage = messageText;
        int color = CustomChatMod.getLastCustomColor(); // Цвет по умолчанию

        if (messageText.startsWith("\"") && messageText.contains("\" ")) {
            int endQuoteIndex = messageText.indexOf("\" ", 1);
            if (endQuoteIndex != -1) {
                String colorStr = messageText.substring(1, endQuoteIndex);
                try {
                    // Пробуем распарсить цвет
                    color = parseColor(colorStr);
                    cleanMessage = messageText.substring(endQuoteIndex + 2); // Сообщение после кавычек
                } catch (Exception e) {
                    // Если не получилось распарсить цвет, используем сообщение как есть
                    cleanMessage = messageText;
                }
            }
        }

        // Создаём кастомное сообщение с фиксированной аватаркой для обычных сообщений чата
        ChatMessage chatMessage = new ChatMessage(
                playerName,
                "default", // ФИКСИРОВАННАЯ аватарка для обычных сообщений
                "[" + playerName + "]: " + cleanMessage,
                color,
                100 // 5 секунд
        );

        // Добавляем в менеджер
        ChatManager.getInstance().addMessage(chatMessage);
    }

    private static String getCurrentPlayerName() {
        try {
            if (Minecraft.getInstance().player != null) {
                return Minecraft.getInstance().player.getName().getString();
            }
        } catch (Exception e) {
            System.err.println("Ошибка получения имени игрока: " + e.getMessage());
        }
        return "Player";
    }

    private static int parseColor(String colorStr) {
        try {
            if (colorStr.startsWith("#")) {
                String hex = colorStr.substring(1);
                if (hex.length() == 6) {
                    return Integer.parseInt(hex, 16);
                }
            } else if (colorStr.startsWith("0x")) {
                String hex = colorStr.substring(2);
                return Integer.parseInt(hex, 16);
            } else {
                return Integer.parseInt(colorStr);
            }
        } catch (NumberFormatException e) {
            System.err.println("Неверный формат цвета: " + colorStr);
        }
        return CustomChatMod.getLastCustomColor();
    }
}