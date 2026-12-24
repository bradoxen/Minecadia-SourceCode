package org.infusedpvp.envoys.config.api;

import java.util.HashSet;
import java.util.Set;

public class Envoy {
   public String type_name = "default";
   public String display_name = "&c&lDefault";
   public String summoner_item_material = "redstonetorch";
   public String summoner_item_name_format = "{display_name} &f&lEnvoy Summoner";
   public String block_material = "sponge";
   public String spawn_message_format = "&fA {display_name} &fenvoy has spawned!";
   public String ended_message_format = "&fThe {display_name} &fenvoy has ended!";
   public boolean auto_spawn = false;
   public int minutes_between_spawn = 60;
   public int minutes_active = 5;
   public int chest_spawn_limit = 75;
   public int min_rewards_per_chest = 1;
   public int max_rewards_per_chest = 6;
   public Set<String> chest_locations = new HashSet();
}
