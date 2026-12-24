package org.infusedpvp.modules.struct;

import org.bukkit.Sound;

public enum CustomSound {
  BREAK(Sound.ITEM_BREAK, 1.0F, 0.75F),
  SUCCESS(Sound.LEVEL_UP, 1.0F, 1.25F),
  CLICK(Sound.WOOD_CLICK, 1.0F, 0.5F),
  BAT_LOW(Sound.BAT_TAKEOFF, 1.0F, 0.75F),
  BAT_HIGH(Sound.BAT_TAKEOFF, 1.0F, 1.25F);
  
  private final Sound sound;
  
  private final float audio;
  
  private final float pitch;
  
  public Sound getSound() {
    return this.sound;
  }
  
  public float getAudio() {
    return this.audio;
  }
  
  public float getPitch() {
    return this.pitch;
  }
  
  CustomSound(Sound sound, float audio, float pitch) {
    this.sound = sound;
    this.audio = audio;
    this.pitch = pitch;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */