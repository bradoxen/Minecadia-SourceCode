package org.infusedpvp.features.types.crew.manager;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.crew.CrewFeature;
import org.infusedpvp.features.types.crew.data.Crew;
import org.infusedpvp.features.types.crew.data.type.BanditCrew;
import org.infusedpvp.features.types.crew.data.type.PlundererCrew;
import org.infusedpvp.features.types.crew.data.type.PyroCrew;
import org.infusedpvp.features.types.crew.data.type.VandalCrew;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;
import org.mockito.internal.util.collections.Sets;

public class CrewManager {
    private final Set<Crew> registered;

    private CrewFeature feature;

    private final HashMap<UUID, Crew> crewCache;

    public void setFeature(CrewFeature feature) {
        this.feature = feature;
    }

    public Set<Crew> getRegistered() {
        return this.registered;
    }

    public CrewFeature getFeature() {
        return this.feature;
    }

    public HashMap<UUID, Crew> getCrewCache() {
        return this.crewCache;
    }

    public CrewManager(CrewFeature feature) {
        this.feature = feature;
        this.registered = Sets.newSet(new Crew[0]);
        this.crewCache = new HashMap<>();
        setupCrews();
    }

    public Crew getCrewByName(String name) {
        return this.registered.stream().filter(crew -> crew.getFriendlyName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public Crew getCrew(Player player) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        if (profile == null)
            return null;
        if (profile.getSector() == null || profile.getSector().isEmpty())
            return null;
        return getCrewByName(profile.getSector());
    }

    public Crew getCrewCache(Player player) {
        return this.crewCache.get(player.getUniqueId());
    }

    public void setPlayerCrew(Player player, Crew crew) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        if (profile != null)
            profile.setSector((crew == null) ? "" : crew.getFriendlyName());
    }

    private void setupCrews() {
        Arrays.asList(new BanditCrew(), new PlundererCrew(), new PyroCrew(), new VandalCrew()).forEach(this::registerCrew);
    }

    private void registerCrew(Crew crew) {
        this.registered.add(crew);
        Bukkit.getConsoleSender().sendMessage(StringUtil.color("&d[InfusedSectors] &f" + crew.getFriendlyName() + " &7has been &aEnabled&7!"));
    }
}


 