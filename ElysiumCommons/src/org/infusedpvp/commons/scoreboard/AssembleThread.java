
package org.infusedpvp.commons.scoreboard;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

public class AssembleThread extends Thread {
    private final org.infusedpvp.commons.scoreboard.Assemble assemble;

    AssembleThread(org.infusedpvp.commons.scoreboard.Assemble assemble) {
        this.assemble = assemble;
        this.start();
    }

    public void run() {
        while(true) {
            try {
                this.tick();
            } catch (Exception var3) {
                var3.printStackTrace();
            }

            try {
                sleep(this.assemble.getTicks() * 50L);
            } catch (InterruptedException var2) {
                var2.printStackTrace();
            }
        }
    }

    private void tick() {
        Iterator var1 = this.assemble.getPlugin().getServer().getOnlinePlayers().iterator();

        while(var1.hasNext()) {
            Player player = (Player)var1.next();

            try {
                org.infusedpvp.commons.scoreboard.AssembleBoard board = (org.infusedpvp.commons.scoreboard.AssembleBoard)this.assemble.getBoards().get(player.getUniqueId());
                if (board != null) {
                    Scoreboard scoreboard = board.getScoreboard();
                    Objective objective = board.getObjective();
                    if (scoreboard != null && objective != null) {
                        String title = ChatColor.translateAlternateColorCodes('&', this.assemble.getAdapter().getTitle(player));
                        if (!objective.getDisplayName().equals(title)) {
                            objective.setDisplayName(title);
                        }

                        List newLines;
                        if ((newLines = this.assemble.getAdapter().getLines(player)) != null && !newLines.isEmpty()) {
                            if (this.assemble.getAdapter().getLines(player).size() > 15) {
                                newLines = this.assemble.getAdapter().getLines(player).subList(0, 15);
                            }

                            if (!this.assemble.getAssembleStyle().isDecending()) {
                                Collections.reverse(newLines);
                            }

                            int j;
                            if (board.getEntries().size() > newLines.size()) {
                                for(j = newLines.size(); j < board.getEntries().size(); ++j) {
                                    org.infusedpvp.commons.scoreboard.AssembleBoardEntry entry = board.getEntryAtPosition(j);
                                    if (entry != null) {
                                        entry.remove();
                                    }
                                }
                            }

                            j = this.assemble.getAssembleStyle().getStartNumber();

                            for(int i = 0; i < newLines.size(); ++i) {
                                org.infusedpvp.commons.scoreboard.AssembleBoardEntry entry = board.getEntryAtPosition(i);
                                String line = ChatColor.translateAlternateColorCodes('&', (String)newLines.get(i));
                                if (entry == null) {
                                    entry = new org.infusedpvp.commons.scoreboard.AssembleBoardEntry(board, line, i);
                                }

                                entry.setText(line);
                                entry.setup();
                                entry.send(this.assemble.getAssembleStyle().isDecending() ? j-- : j++);
                            }
                        } else {
                            board.getEntries().forEach(org.infusedpvp.commons.scoreboard.AssembleBoardEntry::remove);
                            board.getEntries().clear();
                        }

                        if (player.getScoreboard() != scoreboard && !this.assemble.isHook()) {
                            player.setScoreboard(scoreboard);
                        }
                    }
                }
            } catch (Exception var12) {
                var12.printStackTrace();
                throw new org.infusedpvp.commons.scoreboard.AssembleException("There was an error updating " + player.getName() + "'s scoreboard.");
            }
        }

    }
}
