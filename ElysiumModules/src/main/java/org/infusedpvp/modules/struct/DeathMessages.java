package org.infusedpvp.modules.struct;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum DeathMessages {
  DEATHMESSAGE_CONTACT("&c%dead%&4[%dead_kills%] &7lost a battle with a Cactus"),
  DEATHMESSAGE_CUSTOM("&c%dead%&4[%dead_kills%] &7has died"),
  DEATHMESSAGE_DROWNING("&c%dead%&4[%dead_kills%] &7thought he could swim"),
  DEATHMESSAGE_ENTITY_ENTITY("&c%dead%&4[%dead_kills%] &7was slain by a &c%killer%"),
  DEATHMESSAGE_ENTITY_PLAYER("&c%killer%&4[%killer_kills%] &7%killWord% &c%dead%&4[%dead_kills%] &7using &c%item%"),
  DEATHMESSAGE_ENTITY_PLAYER_NOITEM("&c%dead%&4[%dead_kills%] &7was fisted to death by &c%killer%&4[%killer_kills%]"),
  DEATHMESSAGE_PROJECTILE_ENTITY("&c%dead%&4[%dead_kills%] &7died to a &cSkeleton"),
  DEATHMESSAGE_PROJECTILE_PLAYER("&c%dead%&4[%dead_kills%] &7was shot by &c%killer%&4[%killer_kills%] &7using &c%item% &7from &9&l%distance% blocks"),
  DEATHMESSAGE_PROJECTILE_PLAYER_NOITEM("&c%dead%&4[%dead_kills%] &7was shot by &c%killer%&4[%killer_kills%]"),
  DEATHMESSAGE_BLOCK_EXPLOSION("&c%dead%&4[%dead_kills%] &7blew up"),
  DEATHMESSAGE_ENTITY_EXPLOSION("&c%dead%&4[%dead_kills%] &7blew up"),
  DEATHMESSAGE_FALL("&c%dead%&4[%dead_kills%] &7hit the ground too hard"),
  DEATHMESSAGE_FALLING_BLOCK("&c%dead%&4[%dead_kills%] &7died to a falling block"),
  DEATHMESSAGE_FIRE("&c%dead%-4[%dead_kills%] &7thought he was a firefighter"),
  DEATHMESSAGE_FIRE_TICK("&c%dead%&4[%dead_kills%] &7thought he was a firefighter"),
  DEATHMESSAGE_LAVA("&c%dead%&4[%dead_kills%] &7tried to swim in lava"),
  DEATHMESSAGE_LIGHTNING("&c%dead%&4[%dead_kills%] &7has been electrocuted"),
  DEATHMESSAGE_MAGIC("&c%dead%&4[%dead_kills%] &7thought he was a wizard"),
  DEATHMESSAGE_MELTING("&c%dead%&4[%dead_kills%] &7tried to make some smores's"),
  DEATHMESSAGE_POISON("&c%dead%&4[%dead_kills%] &7has died from poison"),
  DEATHMESSAGE_STARVATION("&c%dead%&4[%dead_kills%] &7died of starvation"),
  DEATHMESSAGE_SUFFOCATION("&c%dead%&4[%dead_kills%] &7has suffocated in a wall"),
  DEATHMESSAGE_SUICIDE("&c%dead%&4[%dead_kills%] &7has committed suicide"),
  DEATHMESSAGE_THORNS("&c%dead%&4[%dead_kills%] &7died to a prickly little thang"),
  DEATHMESSAGE_VOID("&c%dead%&4[%dead_kills%] &7fell into the void"),
  DEATHMESSAGE_WITHER("&c%dead%&4[%dead_kills%] &7has withered away");
  
  private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("%([^%]+)%");
  
  private final String def;
  
  public String getDef() {
    return this.def;
  }
  
  DeathMessages(String def) {
    this.def = def;
  }
  
  public String format(Object... arguments) {
    String toString = toString();
    StringBuffer toReturn = new StringBuffer();
    Matcher matcher = PLACEHOLDER_PATTERN.matcher(toString);
    for (int count = 0; matcher.find() && count != arguments.length; count++) {
      String replacement = arguments[count].toString();
      matcher.appendReplacement(toReturn, Matcher.quoteReplacement(replacement));
    } 
    return matcher.appendTail(toReturn).toString();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */