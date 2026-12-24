package org.infusedpvp.inventorypets.struct;

import java.beans.ConstructorProperties;
import org.infusedpvp.commons.utils.StringUtil;

public enum PetType {
  ACTIVE("&a&lACTIVE"),
  PASSIVE("&e&lPASSIVE"),
  BOTH("&a&lACTIVE &f& &e&lPASSIVE");
  
  private final String display;
  
  @ConstructorProperties({"display"})
  PetType(String display) {
    this.display = display;
  }
  
  public String getDisplay() {
    return StringUtil.color(this.display);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */