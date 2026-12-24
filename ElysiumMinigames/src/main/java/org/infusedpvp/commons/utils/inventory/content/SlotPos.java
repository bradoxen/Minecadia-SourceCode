package org.infusedpvp.commons.utils.inventory.content;

public class SlotPos {
   private final int row;
   private final int column;

   public SlotPos(int row, int column) {
      this.row = row;
      this.column = column;
   }

   public static SlotPos of(int row, int column) {
      return new SlotPos(row, column);
   }

   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         SlotPos slotPos = (SlotPos)obj;
         return this.row == slotPos.row && this.column == slotPos.column;
      } else {
         return false;
      }
   }

   public int hashCode() {
      int result = this.row;
      result = 31 * result + this.column;
      return result;
   }

   public int getRow() {
      return this.row;
   }

   public int getColumn() {
      return this.column;
   }
}
