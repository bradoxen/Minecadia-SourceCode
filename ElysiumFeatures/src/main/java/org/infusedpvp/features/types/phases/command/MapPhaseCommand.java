package org.infusedpvp.features.types.phases.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.features.types.phases.MapPhaseManager;
import org.infusedpvp.features.types.phases.data.Phase;

@CommandAlias("mapphase|mapphases|phases|phase")
public class MapPhaseCommand extends BaseCommand {
    private final MapPhaseManager phaseManager;

    public MapPhaseCommand(MapPhaseManager phaseManager) {
        this.phaseManager = phaseManager;
    }

    @Default
    public void onDefault(Player player) {
        showMenu(player);
    }

    @Subcommand("reload")
    @CommandPermission("infused.admin")
    public void onReload(CommandSender sender) {
        this.phaseManager.loadPhasesFromConfig();
        sender.sendMessage(this.phaseManager.getMapPhasesFeature().prefix("Phases configuration reloaded."));
    }

    @Subcommand("save")
    @CommandPermission("infused.admin")
    public void onSave(CommandSender sender) {
        this.phaseManager.savePhasesToConfig();
        sender.sendMessage(this.phaseManager.getMapPhasesFeature().prefix("Phases configuration saved."));
    }

    private void showMenu(Player player) {
        Menu menu = new ChestMenu("Map Phases", 3);
        menu.fillSides(Button.PLACEHOLDER);
        for (Phase phase : this.phaseManager.getAllPhases().values()) {
            ItemBuilder itemBuilder = new ItemBuilder(phase.getMaterial());
            itemBuilder.name("&8» " + phase.getDisplayName() + " &7Phase &8«");
            itemBuilder.lore(phase.getLore());
            itemBuilder.lore(phase.getColor() + "Information:");
            LocalDateTime now = LocalDateTime.now();
            if (phase.isActive(now)) {
                Duration duration = Duration.between(phase.getStartTime(), now);
                itemBuilder.lore(" &f• &a&lACTIVE");
                itemBuilder.lore(" &f• &fTime Left: " + phase.getColor() + phase.getFormattedTimeLeft(now));
                itemBuilder.lore(" &f• &fStarted on: " + phase.getColor() + formatDateTimeWithDuration(phase.getStartTime(), duration));
                itemBuilder.glow();
            } else if (phase.hasEnded(now)) {
                Duration duration = Duration.between(phase.getEndTime(), now);
                itemBuilder.lore(" &f• &c&lENDED");
                itemBuilder.lore(" &f• &fStarted on: " + phase.getColor() + formatDateTime(phase.getStartTime()));
                itemBuilder.lore(" &f• &fEnded on: " + phase.getColor() + formatDateTimeWithDuration(phase.getEndTime(), duration));
            } else if (now.isBefore(phase.getStartTime())) {
                Duration duration = Duration.between(now, phase.getEndTime());
                itemBuilder.lore(" &f• &e&lUP COMING");
                itemBuilder.lore(" &f• &fStarts in: " + phase.getColor() + phase.getFormattedTimeToStart(now));
                itemBuilder.lore(" &f• &fEnds on: " + phase.getColor() + formatDateTimeWithDuration(phase.getEndTime(), duration));
            }
            itemBuilder.lore("");
            menu.addButton(new Button(itemBuilder));
        }
        menu.setRefresh(true);
        menu.show(player);
    }

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("EEEE d MMMM");

    public static String formatDateTimeWithDuration(LocalDateTime dateTime, Duration duration) {
        String formattedDate = formatDateTime(dateTime);
        String formattedDuration = formatDuration(duration);
        return formattedDate + ", " + formattedDuration;
    }

    private static String formatDateTime(LocalDateTime dateTime) {
        String formattedDate = dateTime.format(DATE_TIME_FORMATTER);
        int dayOfMonth = dateTime.getDayOfMonth();
        return formattedDate;
    }

    private static String getOrdinalSuffix(int day) {
        if (day >= 11 && day <= 13)
            return "th";
        switch (day % 10) {
            case 1:
                return "st";
            case 2:
                return "nd";
            case 3:
                return "rd";
        }
        return "th";
    }

    private static String formatDuration(Duration duration) {
        long seconds = duration.getSeconds();
        long days = seconds / 86400L;
        seconds %= 86400L;
        long hours = seconds / 3600L;
        seconds %= 3600L;
        long minutes = seconds / 60L;
        seconds %= 60L;
        StringBuilder sb = new StringBuilder();
        if (days > 0L)
            sb.append(days).append(" day").append((days > 1L) ? "s " : " ");
        if (hours > 0L)
            sb.append(hours).append(" hour").append((hours > 1L) ? "s " : " ");
        if (minutes > 0L)
            sb.append(minutes).append(" minute").append((minutes > 1L) ? "s " : " ");
        if (seconds > 0L)
            sb.append(seconds).append(" second").append((seconds > 1L) ? "s" : "");
        return sb.toString().trim();
    }
}


