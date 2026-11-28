package org.popcraft.popcraft.commands;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommandStaff extends PopCraftCommand {

    private static final Pattern URL_PATTERN = Pattern.compile("(?<![&§])(?:(https?)://)?([-\\w_.]+\\.\\w{2,})(/\\S*)?");
    private static final char URL_AMPERSAND = '\uE000';
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacySection().toBuilder()
            .extractUrls(URL_PATTERN)
            .build();

    public CommandStaff() {
        super("staff");
    }

    @Override
    public Result execute(CommandSender sender, Command command, String label, String[] args) {
        String text = String.join(" ", args);
        StringBuilder builder = new StringBuilder();
        Matcher matcher = URL_PATTERN.matcher(text);
        int start = 0;
        while (matcher.find()) {
            builder.append(ChatColor.translateAlternateColorCodes('&', text.substring(start, matcher.start())));
            builder.append(matcher.group().replace('&', URL_AMPERSAND));
            start = matcher.end();
        }
        builder.append(ChatColor.translateAlternateColorCodes('&', text.substring(start)));
        String message = builder.toString();
        String prefix = "";
        String name;
        if (sender instanceof Player) {
            name = ((Player) sender).getDisplayName();
        } else if (sender instanceof ConsoleCommandSender) {
            name = plugin.getMessage("consolePrefix") + plugin.getMessage("consoleName");
        } else {
            return Result.UNSUPPORTED_SENDER;
        }
        String formatted = plugin.getMessage("staffChatFormat",
                plugin.getMessage("chatFormat", name, message)).replace(URL_AMPERSAND, '&');
        Bukkit.broadcast(SERIALIZER.deserialize(formatted), "popcraft.staff");
        return Result.SUCCESS;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return null;
    }
}
