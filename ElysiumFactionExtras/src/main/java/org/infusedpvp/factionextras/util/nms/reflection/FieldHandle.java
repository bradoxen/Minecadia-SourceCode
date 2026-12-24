package org.infusedpvp.factionextras.util.nms.reflection;

import java.lang.reflect.Field;

public class FieldHandle<T> {
    private final String fieldName;

    private final Class<?> clazz;

    private final Field field;

    public FieldHandle(String fieldName, Class<?> clazz) {
        this.fieldName = fieldName;
        this.clazz = clazz;
        try {
            this.field = clazz.getDeclaredField(fieldName);
            this.field.setAccessible(true);
        } catch (NoSuchFieldException exc) {
            throw new RuntimeException(exc);
        }
    }

    public void set(Object object, Object value) {
        try {
            this.field.set(object, value);
            return;
        } catch (IllegalAccessException illegalAccessException) {
            throw new RuntimeException(String.format("Couldn't set value of field %s!", this.field.getName()));
        }
    }

    public T get(Object object) {
        try {
            return (T) this.field.get(object);
        } catch (IllegalAccessException illegalAccessException) {
            throw new RuntimeException(String.format("Couldn't retrieve value of field %s!", this.field.getName()));
        }
    }
}
