package com.yourname.customchat;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class ClearChatCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("chcl")
                .executes(context -> {
                    ChatManager.getInstance().clearAll();
                    context.getSource().sendSuccess(Component.literal("История чата очищена"), true);
                    return 1;
                })
        );
    }
}