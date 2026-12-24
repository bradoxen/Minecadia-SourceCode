package org.infusedpvp.envoys.config.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Config {
   public String timer_message_format = "{display_name} &fenvoy will spawn in {time}";
   public String timer_end_message_format = "{display_name} &fenvoy will end in {time}";
   public String reward_message_format = "&fYou have received {reward} &ffrom the envoy!";
   public String summoner_receive_message_format = "&fYou have received an envoy summoner for {display_name}";
   public String envoy_holo_format = "&8&l[!] {display_name} &f&lEnvoy &8&l[!]";
   public List<Envoy> envoys = new ArrayList(Collections.singletonList(new Envoy()));
}
