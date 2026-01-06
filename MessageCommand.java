package com.yourname.customchat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class MessageCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("message")
                .then(Commands.argument("avatar", StringArgumentType.string())
                        .then(Commands.argument("player", StringArgumentType.string())
                                .then(Commands.argument("message", StringArgumentType.string())
                                        .then(Commands.argument("color", StringArgumentType.string())
                                                .executes(context -> {
                                                    String avatar = StringArgumentType.getString(context, "avatar");
                                                    String player = StringArgumentType.getString(context, "player");
                                                    String message = StringArgumentType.getString(context, "message");
                                                    String colorStr = StringArgumentType.getString(context, "color");

                                                    int color = parseColor(colorStr);
                                                    // Сохраняем цвет для обычных сообщений
                                                    CustomChatMod.setLastCustomColor(color);

                                                    return createBubble(context.getSource(), avatar, player, message, colorStr, 100);
                                                })
                                                .then(Commands.argument("duration", IntegerArgumentType.integer(1, 20))
                                                        .executes(context -> {
                                                            String avatar = StringArgumentType.getString(context, "avatar");
                                                            String player = StringArgumentType.getString(context, "player");
                                                            String message = StringArgumentType.getString(context, "message");
                                                            String colorStr = StringArgumentType.getString(context, "color");
                                                            int durationSeconds = IntegerArgumentType.getInteger(context, "duration");

                                                            int color = parseColor(colorStr);
                                                            // Сохраняем цвет для обычных сообщений
                                                            CustomChatMod.setLastCustomColor(color);

                                                            return createBubble(context.getSource(), avatar, player, message, colorStr, durationSeconds * 20);
                                                        })
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int createBubble(CommandSourceStack source, String avatar, String player, String message, String colorStr, int durationTicks) {
        int color = parseColor(colorStr);

        // УБИРАЕМ КВАДРАТНЫЕ СКОБКИ из сообщения
        ChatMessage chatMessage = new ChatMessage(
                player,
                avatar,
                player + ": " + message, // Без скобок!
                color,
                durationTicks
        );

        ChatManager.getInstance().addMessage(chatMessage);
        return 1;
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
        return 0xFFFFFF;
    }
}