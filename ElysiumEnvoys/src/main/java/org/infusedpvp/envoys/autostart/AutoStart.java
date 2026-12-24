package org.infusedpvp.envoys.autostart;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.envoys.EnvoyPlugin;
import org.infusedpvp.envoys.config.api.Envoy;
import org.infusedpvp.envoys.envoylogic.EnvoySpawnLogic;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;

public class AutoStart {
   public static final Map<String, AtomicLong> secondsLeftMap = new ConcurrentHashMap();

   public static void init() {
      RunnableBuilder.forPlugin(EnvoyPlugin.getInstance()).with(() -> {
         EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.forEach((envoy) -> {
            if (envoy.auto_spawn && !envoy.chest_locations.isEmpty() && envoy.minutes_between_spawn != 0) {
               AtomicLong secondsLeft = (AtomicLong)secondsLeftMap.computeIfAbsent(envoy.type_name, (xd) -> {
                  return new AtomicLong((long)envoy.minutes_between_spawn * 60L);
               });
               long secLeft = secondsLeft.get();
               secondsLeft.decrementAndGet();
               String timeLeftFormatted = TimeUnits.convertMillisToString(secLeft * 1000L, true);
               String msg = EnvoyPlugin.prefix(EnvoyPlugin.getInstance().getConfigService().getConfig().timer_message_format.replace("{display_name}", envoy.display_name).replace("{time}", timeLeftFormatted));
               if (secLeft <= 0L) {
                  EnvoySpawnLogic.start(envoy.type_name);
               } else if (secLeft <= 60L && secLeft % 15L == 0L || secLeft <= 10L) {
                  ((NotificationFeature)FeatureManager.getInstance().getByClass(NotificationFeature.class)).performIfEnabled(NotificationType.ENVOYS, (player) -> {
                     player.sendMessage(msg);
                  });
               }
            }

         });
      }).runSyncTimer(20L, 20L);
   }

   public static void onStart(Envoy envoy) {
      secondsLeftMap.put(envoy.type_name, new AtomicLong((long)envoy.minutes_between_spawn * 60L));
   }
}
