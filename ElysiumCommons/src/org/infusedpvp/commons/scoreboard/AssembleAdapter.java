
package org.infusedpvp.commons.scoreboard;

import java.util.List;
import org.bukkit.entity.Player;

public interface AssembleAdapter {
    String getTitle(Player var1);

    List<String> getLines(Player var1);
}
