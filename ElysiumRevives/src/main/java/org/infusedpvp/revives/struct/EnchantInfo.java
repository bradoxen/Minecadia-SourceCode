package org.infusedpvp.revives.struct;

public class EnchantInfo {
   private boolean isSilenced;
   private boolean isCursedMarked;

   public boolean isSilenced() {
      return this.isSilenced;
   }

   public boolean isCursedMarked() {
      return this.isCursedMarked;
   }

   public void setSilenced(boolean isSilenced) {
      this.isSilenced = isSilenced;
   }

   public void setCursedMarked(boolean isCursedMarked) {
      this.isCursedMarked = isCursedMarked;
   }

   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof EnchantInfo)) {
         return false;
      } else {
         EnchantInfo other = (EnchantInfo)o;
         if (!other.canEqual(this)) {
            return false;
         } else if (this.isSilenced() != other.isSilenced()) {
            return false;
         } else {
            return this.isCursedMarked() == other.isCursedMarked();
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof EnchantInfo;
   }

   @Override
   public int hashCode() {
      int result = 1;
      result = result * 59 + (this.isSilenced() ? 79 : 97);
      result = result * 59 + (this.isCursedMarked() ? 79 : 97);
      return result;
   }


   public String toString() {
      return "EnchantInfo(isSilenced=" + this.isSilenced() + ", isCursedMarked=" + this.isCursedMarked() + ")";
   }
}
