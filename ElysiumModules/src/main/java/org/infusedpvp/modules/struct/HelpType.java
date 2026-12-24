  package org.infusedpvp.modules.struct;

  import com.google.common.collect.Lists;
  import java.util.List;
  import org.bukkit.inventory.ItemStack;
  import org.infusedpvp.commons.item.ItemBuilder;
  import org.infusedpvp.inventorypets.utils.SkullUtils;

  public enum HelpType {
    FACTIONS("&b&lFactions &f(/f help)",
      Lists.newArrayList("", "&3&l • &fCreate a faction by typing /f create <name>", "&3&l • &fCreating a faction allows you to compete and build", "&3&l • &fA team, the goal is to become the richest faction!", ""), "f help", "34dbcb7e1fbecea9a7350436cbbea2b496f74c297204f1bb9acc3878d542ccb"),
    STRONG_HOLDS("&3&lStrongholds &f(/stronghold)",
      Lists.newArrayList("", "&b&l • &fStrongholds are capable areas that usually", "&b&l • &fAre faced with many challenges such as fighting other teams!", ""), "strongholds", "37e3e1f42b2fb462bbf7550fadca4b07bb1aade34ddfe61bfc0dd225aaf610ee"),
    EVENTS("&a&lEvents &f(/events)",
      Lists.newArrayList("", "&2&l • &fCompete against other players in special events", "&2&l • &fSuch as SG & Sumo to earn special rewards!", ""), "events", "bc38550b5dac9efafa889945aec3bcd178cb880806eb7e712d1bd96a61df23f6"),
    EXPEDITIONS("&d&lExpeditions &f(/expeditions)",
      Lists.newArrayList("", "&5&l • &fExpeditions is a PVE Game-Mode that allows you", "&5&l • &fTo earn rewards when defeating a wave of creatures!", ""), "expeditions", "79924bcfd7ec6ea437438b75b72ee41a2b57104dba25ecafa6118e68e1b81c9d"),
    BOSSES("&5&lBosses &f(/bosses)",
      Lists.newArrayList("", "&d&l • &fFight against bosses with your team for a chance", "&d&l • &fTo defeat the boss and earn its treasures!", ""), "bosses", "8ddd74dfcc447bc2e787d5ba17361f27d910decafd275d60bd2aeaf83270"),
    PETS("&e&lPets &f(/pets)",
      Lists.newArrayList("", "&6&l • &fPets are clickable items that assist", "&6&l • &fYou in pvp situations, providing perks upon interaction!", ""), "pets", "5df4b3401a4d06ad66ac8b5c4d189618ae617f9c143071c8ac39a563cf4e4208"),
    MASKS("&6&lMasks &f(/masks)",
      Lists.newArrayList("", "&e&l • &fMasks provide a optimal PvP Experience when", "&e&l • &fEquipped, you will receive special abilities!", ""), "masks", "721961642d98cb801a17608ba4a232977b462ef6679b978c9bb6495d1516273"),
    ENCHANTS("&d&lEnchants &f(/enchants)",
      Lists.newArrayList("", "&5&l • &fEnchants allow you to receive special", "&5&l • &feffects whilst applying and pvping!", ""), "enchants", "a8b146c402d457a616ca4f92c2d1be4091bc8f07aab7b23891ba280e5e296326"),
    BALLOONS("&a&lBalloons &f(/balloons)",
      Lists.newArrayList("", "&2&l • &fBalloons are equipable items for weapons.", "&2&l • &fUpon Equip, you will harness the special powers within!", ""), "balloons", "52dd11da04252f76b6934bc26612f54f264f30eed74df89941209e191bebc0a2"),
    STAR_ITEMS("&b&lStar Items &f(/)", Lists.newArrayList("", "&3&l • &fStar Items will give you a unique playing experience .", "&3&l • &fEach Star Item has its own special ability!", ""), "staritems", "43d5cfb8517bcc709f08a6311b2413ba2a109b3abc970270260fd08a828338c7");

    private final String displayName;

    private final List<String> lore;

    private final String command;

    private final String minecraftHead;

    public String getDisplayName() {
      return this.displayName;
    }

    public List<String> getLore() {
      return this.lore;
    }

    public String getCommand() {
      return this.command;
    }

    public String getMinecraftHead() {
      return this.minecraftHead;
    }

    HelpType(String displayName, List<String> lore, String command, String minecraftHead) {
      this.displayName = displayName;
      this.lore = lore;
      this.command = command;
      this.minecraftHead = minecraftHead;
    }

    public ItemStack build() {
      ItemBuilder builder = new ItemBuilder(SkullUtils.fromUrl(SkullUtils.Type.ITEM, "http://textures.minecraft.net/texture/" + this.minecraftHead));
      builder.name(getDisplayName());
      builder.lore(this.lore);
      builder.lore("&7Click me to learn more about this feature!");
      return builder;
    }
  }


  /*
   * Java compiler version: 8 (52.0)
   * JD-Core Version:       1.2.26
   */