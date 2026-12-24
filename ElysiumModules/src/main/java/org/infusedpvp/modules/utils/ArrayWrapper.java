package org.infusedpvp.modules.utils;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import org.apache.commons.lang.Validate;

public final class ArrayWrapper<E> {
  private E[] _array;
  
  public ArrayWrapper(E... elements) {
    setArray(elements);
  }
  
  public static <T> T[] toArray(Iterable<? extends T> list, Class<T> c) {
    int size = -1;
    if (list instanceof Collection) {
      Collection coll = (Collection)list;
      size = coll.size();
    } 
    if (size < 0) {
      size = 0;
      for (T element : list)
        size++; 
    } 
    T[] result = (T[])Array.newInstance(c, size);
    int i = 0;
    for (T element : list)
      result[i++] = element; 
    return result;
  }
  
  public E[] getArray() {
    return this._array;
  }
  
  public void setArray(E[] array) {
    Validate.notNull(array, "The array must not be null.");
    this._array = array;
  }
  
  public boolean equals(Object other) {
    if (!(other instanceof ArrayWrapper))
      return false; 
    return Arrays.equals(this._array, ((ArrayWrapper)other)._array);
  }
  
  public int hashCode() {
    return Arrays.hashCode(this._array);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */