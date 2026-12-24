
package org.infusedpvp.commons.nbt;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import net.minecraft.server.v1_8_R3.NBTTagEnd;
import net.minecraft.server.v1_8_R3.NBTTagList;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class NBTEditor {
    private static final Map<String, Class<?>> classCache;
    private static final Map<String, Method> methodCache;
    private static final Map<Class<?>, Constructor<?>> constructorCache;
    private static final Map<Class<?>, Class<?>> NBTClasses;
    private static final Map<Class<?>, Field> NBTTagFieldCache;
    private static final String VERSION = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
    private static final MinecraftVersion LOCAL_VERSION;
    private static Field NBTListData;
    private static Field NBTCompoundMap;

    public NBTEditor() {
    }

    private static Class<?> getNBTTag(Class<?> primitiveType) {
        return NBTClasses.containsKey(primitiveType) ? (Class)NBTClasses.get(primitiveType) : primitiveType;
    }

    private static Object getNBTVar(Object object) {
        if (object == null) {
            return null;
        } else {
            Class<?> clazz = object.getClass();

            try {
                if (NBTTagFieldCache.containsKey(clazz)) {
                    return ((Field)NBTTagFieldCache.get(clazz)).get(object);
                }
            } catch (Exception var3) {
                var3.printStackTrace();
            }

            return null;
        }
    }

    private static Method getMethod(String name) {
        return methodCache.containsKey(name) ? (Method)methodCache.get(name) : null;
    }

    private static Constructor<?> getConstructor(Class<?> clazz) {
        return constructorCache.containsKey(clazz) ? (Constructor)constructorCache.get(clazz) : null;
    }

    private static Class<?> getNMSClass(String name) {
        if (classCache.containsKey(name)) {
            return (Class)classCache.get(name);
        } else {
            try {
                return Class.forName("net.minecraft.server." + VERSION + "." + name);
            } catch (ClassNotFoundException var2) {
                var2.printStackTrace();
                return null;
            }
        }
    }

    private static String getMatch(String string, String regex) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(string);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static Object createItemStack(Object compound) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException, InstantiationException {
        return LOCAL_VERSION != NBTEditor.MinecraftVersion.v1_11 && LOCAL_VERSION != NBTEditor.MinecraftVersion.v1_12 ? getMethod("createStack").invoke((Object)null, compound) : getConstructor(getNMSClass("ItemStack")).newInstance(compound);
    }

    public static String getVersion() {
        return VERSION;
    }

    public static MinecraftVersion getMinecraftVersion() {
        return LOCAL_VERSION;
    }

    public static ItemStack getHead(String skinURL) {
        Material material = Material.getMaterial("SKULL_ITEM");
        if (material == null) {
            material = Material.getMaterial("PLAYER_HEAD");
        }

        ItemStack head = new ItemStack(material, 1, (short)3);
        if (skinURL != null && !skinURL.isEmpty()) {
            ItemMeta headMeta = head.getItemMeta();
            Object profile = null;

            try {
                profile = getConstructor(getNMSClass("GameProfile")).newInstance(UUID.randomUUID(), null);
                Object propertyMap = getMethod("getProperties").invoke(profile);
                Object textureProperty = getConstructor(getNMSClass("Property")).newInstance("textures", new String(Base64.getEncoder().encode(String.format("{textures:{SKIN:{\"url\":\"%s\"}}}", skinURL).getBytes())));
                getMethod("put").invoke(propertyMap, "textures", textureProperty);
            } catch (IllegalArgumentException | InvocationTargetException | InstantiationException | IllegalAccessException var10) {
                var10.printStackTrace();
            }

            if (methodCache.containsKey("setProfile")) {
                try {
                    getMethod("setProfile").invoke(headMeta, profile);
                } catch (IllegalArgumentException | InvocationTargetException | IllegalAccessException var9) {
                    var9.printStackTrace();
                }
            } else {
                Field profileField = null;

                try {
                    profileField = headMeta.getClass().getDeclaredField("profile");
                } catch (SecurityException | NoSuchFieldException var8) {
                    var8.printStackTrace();
                }

                profileField.setAccessible(true);

                try {
                    profileField.set(headMeta, profile);
                } catch (IllegalAccessException | IllegalArgumentException var7) {
                    var7.printStackTrace();
                }
            }

            head.setItemMeta(headMeta);
            return head;
        } else {
            return head;
        }
    }

    public static String getTexture(ItemStack head) {
        ItemMeta meta = head.getItemMeta();
        Field profileField = null;

        try {
            profileField = meta.getClass().getDeclaredField("profile");
        } catch (SecurityException | NoSuchFieldException var9) {
            var9.printStackTrace();
            throw new IllegalArgumentException("Item is not a player skull!");
        }

        profileField.setAccessible(true);

        try {
            Object profile = profileField.get(meta);
            if (profile == null) {
                return null;
            } else {
                Collection<Object> properties = (Collection)getMethod("values").invoke(getMethod("getProperties").invoke(profile));
                Iterator var5 = properties.iterator();

                Object prop;
                do {
                    if (!var5.hasNext()) {
                        return null;
                    }

                    prop = var5.next();
                } while(!"textures".equals(getMethod("getName").invoke(prop)));

                String texture = new String(Base64.getDecoder().decode((String)getMethod("getValue").invoke(prop)));
                return getMatch(texture, "\\{\"url\":\"(.*?)\"\\}");
            }
        } catch (IllegalAccessException | SecurityException | InvocationTargetException | IllegalArgumentException var8) {
            var8.printStackTrace();
            return null;
        }
    }

    private static Object getItemTag(ItemStack item, Object... keys) {
        try {
            return getTag(getCompound(item), keys);
        } catch (IllegalArgumentException | InvocationTargetException | IllegalAccessException var3) {
            var3.printStackTrace();
            return null;
        }
    }

    private static Object getCompound(ItemStack item) {
        if (item == null) {
            return null;
        } else {
            net.minecraft.server.v1_8_R3.ItemStack stack = CraftItemStack.asNMSCopy(item);
            return stack.hasTag() ? stack.getTag() : new NBTTagCompound();
        }
    }

    private static NBTCompound getItemNBTTag(ItemStack item, Object... keys) {
        if (item == null) {
            return null;
        } else {
            try {
                net.minecraft.server.v1_8_R3.ItemStack stack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound tag = new NBTTagCompound();
                return getNBTTag(stack.save(tag), keys);
            } catch (Exception var4) {
                var4.printStackTrace();
                return null;
            }
        }
    }

    private static ItemStack setItemTag(ItemStack item, Object value, Object... keys) {
        if (item == null) {
            return null;
        } else {
            try {
                net.minecraft.server.v1_8_R3.ItemStack stack = CraftItemStack.asNMSCopy(item);
                NBTTagCompound tag = stack.hasTag() ? stack.getTag() : new NBTTagCompound();
                if (keys.length == 0 && value instanceof NBTCompound) {
                    tag = (NBTTagCompound)((NBTCompound)value).tag;
                } else {
                    setTag(tag, value, keys);
                }

                stack.setTag(tag);
                return CraftItemStack.asBukkitCopy(stack);
            } catch (Exception var5) {
                var5.printStackTrace();
                return null;
            }
        }
    }

    public static ItemStack getItemFromTag(NBTCompound compound) {
        if (compound == null) {
            return null;
        } else {
            try {
                Object tag = compound.tag;
                Object count = getTag(tag, "Count");
                Object id = getTag(tag, "id");
                if (count != null && id != null) {
                    return count instanceof Byte && id instanceof String ? (ItemStack)getMethod("asBukkitCopy").invoke((Object)null, createItemStack(tag)) : null;
                } else {
                    return null;
                }
            } catch (Exception var4) {
                var4.printStackTrace();
                return null;
            }
        }
    }

    private static Object getValue(Object object, Object... keys) {
        if (object instanceof ItemStack) {
            return getItemTag((ItemStack)object, keys);
        } else if (object instanceof NBTCompound) {
            try {
                return getTag(((NBTCompound)object).tag, keys);
            } catch (IllegalArgumentException | InvocationTargetException | IllegalAccessException var3) {
                var3.printStackTrace();
                return null;
            }
        } else {
            throw new IllegalArgumentException("Object provided must be of type ItemStack, Entity, Block, or NBTCompound!");
        }
    }

    public static NBTCompound getNBTCompound(Object object, Object... keys) {
        if (object instanceof ItemStack) {
            return getItemNBTTag((ItemStack)object, keys);
        } else if (object instanceof NBTCompound) {
            try {
                return getNBTTag(((NBTCompound)object).tag, keys);
            } catch (IllegalArgumentException | InvocationTargetException | IllegalAccessException var3) {
                var3.printStackTrace();
                return null;
            }
        } else if (object instanceof NBTTagCompound) {
            try {
                return getNBTTag(object, keys);
            } catch (IllegalArgumentException | InvocationTargetException | IllegalAccessException var4) {
                var4.printStackTrace();
                return null;
            }
        } else {
            throw new IllegalArgumentException("Object provided must be of type ItemStack, Entity, Block, or NBTCompound!");
        }
    }

    public static String getString(Object object, Object... keys) {
        Object result = getValue(object, keys);
        return result instanceof String ? (String)result : null;
    }

    public static int getInt(Object object, Object... keys) {
        Object result = getValue(object, keys);
        return result instanceof Integer ? (Integer)result : 0;
    }

    public static double getDouble(Object object, Object... keys) {
        Object result = getValue(object, keys);
        return result instanceof Double ? (Double)result : 0.0;
    }

    public static long getLong(Object object, Object... keys) {
        Object result = getValue(object, keys);
        return result instanceof Long ? (Long)result : 0L;
    }

    public static float getFloat(Object object, Object... keys) {
        Object result = getValue(object, keys);
        return result instanceof Float ? (Float)result : 0.0F;
    }

    public static short getShort(Object object, Object... keys) {
        Object result = getValue(object, keys);
        return result instanceof Short ? (Short)result : 0;
    }

    public static byte getByte(Object object, Object... keys) {
        Object result = getValue(object, keys);
        return result instanceof Byte ? (Byte)result : 0;
    }

    public static boolean getBoolean(Object object, Object... keys) {
        return getByte(object, keys) == 1;
    }

    public static byte[] getByteArray(Object object, Object... keys) {
        Object result = getValue(object, keys);
        return result instanceof byte[] ? (byte[])((byte[])result) : null;
    }

    public static int[] getIntArray(Object object, Object... keys) {
        Object result = getValue(object, keys);
        return result instanceof int[] ? (int[])((int[])result) : null;
    }

    public static boolean contains(Object object, Object... keys) {
        Object result = getValue(object, keys);
        return result != null;
    }

    public static Collection<String> getKeys(Object object, Object... keys) {
        Object compound;
        if (object instanceof ItemStack) {
            compound = getCompound((ItemStack)object);
        } else {
            if (!(object instanceof NBTCompound)) {
                throw new IllegalArgumentException("Object provided must be of type ItemStack, Entity, Block, or NBTCompound!");
            }

            compound = ((NBTCompound)object).tag;
        }

        try {
            NBTCompound nbtCompound = getNBTTag(compound, keys);
            Object tag = nbtCompound.tag;
            return tag instanceof NBTTagCompound ? (Collection)getMethod("getKeys").invoke(tag) : null;
        } catch (IllegalArgumentException | InvocationTargetException | IllegalAccessException var5) {
            var5.printStackTrace();
            return null;
        }
    }

    public static int getSize(Object object, Object... keys) {
        Object compound;
        if (object instanceof ItemStack) {
            compound = getCompound((ItemStack)object);
        } else {
            if (!(object instanceof NBTCompound)) {
                throw new IllegalArgumentException("Object provided must be of type ItemStack, Entity, Block, or NBTCompound!");
            }

            compound = ((NBTCompound)object).tag;
        }

        try {
            NBTCompound nbtCompound = getNBTTag(compound, keys);
            if (getNMSClass("NBTTagCompound").isInstance(nbtCompound.tag)) {
                return getKeys(nbtCompound).size();
            }

            if (getNMSClass("NBTTagList").isInstance(nbtCompound.tag)) {
                return (Integer)getMethod("size").invoke(nbtCompound.tag);
            }
        } catch (IllegalArgumentException | InvocationTargetException | IllegalAccessException var4) {
            var4.printStackTrace();
            return 0;
        }

        throw new IllegalArgumentException("Value is not a compound or list!");
    }

    public static <T> T set(T object, Object value, Object... keys) {
        if (object instanceof ItemStack) {
            return (T) setItemTag((ItemStack)object, value, keys);
        } else if (object instanceof NBTCompound) {
            try {
                setTag(((NBTCompound)object).tag, value, keys);
            } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException | InstantiationException var4) {
                var4.printStackTrace();
            }

            return object;
        } else {
            throw new IllegalArgumentException("Object provided must be of type ItemStack, Entity, Block, or NBTCompound!");
        }
    }

    public static NBTCompound getNBTCompound(String json) {
        return NBTEditor.NBTCompound.fromJson(json);
    }

    public static NBTCompound getEmptyNBTCompound() {
        try {
            return new NBTCompound(getNMSClass("NBTTagCompound").newInstance());
        } catch (IllegalAccessException | InstantiationException var1) {
            var1.printStackTrace();
            return null;
        }
    }

    private static void setTag(Object tag, Object value, Object... keys) throws InstantiationException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        Object notCompound;
        if (value != null) {
            if (value instanceof NBTCompound) {
                notCompound = ((NBTCompound)value).tag;
            } else if (!getNMSClass("NBTTagList").isInstance(value) && !getNMSClass("NBTTagCompound").isInstance(value)) {
                if (value instanceof Boolean) {
                    value = (byte)((Boolean)value ? 1 : 0);
                }

                notCompound = getConstructor(getNBTTag(value.getClass())).newInstance(value);
            } else {
                notCompound = value;
            }
        } else {
            notCompound = null;
        }

        Object compound = tag;

        for(int index = 0; index < keys.length - 1; ++index) {
            Object key = keys[index];
            Object oldCompound = compound;
            if (key instanceof Integer) {
                compound = ((List)NBTListData.get(compound)).get((Integer)key);
            } else if (key != null) {
                compound = getMethod("get").invoke(compound, key);
            }

            if (compound == null || key == null) {
                if (keys[index + 1] != null && !(keys[index + 1] instanceof Integer)) {
                    compound = getNMSClass("NBTTagCompound").newInstance();
                } else {
                    compound = getNMSClass("NBTTagList").newInstance();
                }

                if (oldCompound.getClass().getSimpleName().equals("NBTTagList")) {
                    if (LOCAL_VERSION.greaterThanOrEqualTo(NBTEditor.MinecraftVersion.v1_14)) {
                        getMethod("add").invoke(oldCompound, getMethod("size").invoke(oldCompound), compound);
                    } else {
                        getMethod("add").invoke(oldCompound, compound);
                    }
                } else {
                    getMethod("set").invoke(oldCompound, key, compound);
                }
            }
        }

        if (keys.length > 0) {
            Object lastKey = keys[keys.length - 1];
            if (lastKey == null) {
                if (LOCAL_VERSION.greaterThanOrEqualTo(NBTEditor.MinecraftVersion.v1_14)) {
                    getMethod("add").invoke(compound, getMethod("size").invoke(compound), notCompound);
                } else {
                    getMethod("add").invoke(compound, notCompound);
                }
            } else if (lastKey instanceof Integer) {
                if (notCompound == null) {
                    getMethod("listRemove").invoke(compound, lastKey);
                } else {
                    getMethod("setIndex").invoke(compound, lastKey, notCompound);
                }
            } else if (notCompound == null) {
                getMethod("remove").invoke(compound, lastKey);
            } else {
                getMethod("set").invoke(compound, lastKey, notCompound);
            }
        } else if (notCompound != null && getNMSClass("NBTTagCompound").isInstance(notCompound) && getNMSClass("NBTTagCompound").isInstance(compound)) {
            Iterator var9 = getKeys(notCompound).iterator();

            while(var9.hasNext()) {
                String key = (String)var9.next();
                getMethod("set").invoke(compound, key, getMethod("get").invoke(notCompound, key));
            }
        }

    }

    private static NBTCompound getNBTTag(Object tag, Object... keys) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        Object compound = tag;
        Object[] var3 = keys;
        int var4 = keys.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            Object key = var3[var5];
            if (compound == null) {
                return null;
            }

            if (compound instanceof NBTTagCompound) {
                compound = ((NBTTagCompound)compound).get((String)key);
            } else if (compound instanceof NBTTagList) {
                compound = ((NBTTagList)compound).get((Integer)key);
            }
        }

        return new NBTCompound(compound);
    }

    private static Object getTag(Object tag, Object... keys) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (keys.length == 0) {
            return getTags(tag);
        } else {
            Object notCompound = tag;
            Object[] var3 = keys;
            int var4 = keys.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                Object key = var3[var5];
                if (notCompound == null) {
                    return null;
                }

                if (notCompound instanceof NBTTagCompound) {
                    notCompound = ((NBTTagCompound)notCompound).get((String)key);
                } else {
                    if (!(notCompound instanceof NBTTagList)) {
                        return getNBTVar(notCompound);
                    }

                    notCompound = ((NBTTagList)notCompound).get((Integer)key);
                }
            }

            if (notCompound == null) {
                return null;
            } else if (notCompound instanceof NBTTagList) {
                return getTags(notCompound);
            } else if (notCompound instanceof NBTTagCompound) {
                return getTags(notCompound);
            } else {
                return getNBTVar(notCompound);
            }
        }
    }

    private static Object getTags(Object tag) {
        Map<Object, Object> tags = new HashMap();

        try {
            if (tag instanceof NBTTagCompound) {
                Map<String, Object> tagCompound = (Map)NBTCompoundMap.get(tag);
                Iterator var3 = tagCompound.keySet().iterator();

                while(var3.hasNext()) {
                    String key = (String)var3.next();
                    Object value = tagCompound.get(key);
                    if (!(value instanceof NBTTagEnd)) {
                        tags.put(key, getTag(value));
                    }
                }
            } else {
                if (!(tag instanceof NBTTagList)) {
                    return getNBTVar(tag);
                }

                List<Object> tagList = (List)NBTListData.get(tag);

                for(int index = 0; index < tagList.size(); ++index) {
                    Object value = tagList.get(index);
                    if (!(value instanceof NBTTagEnd)) {
                        tags.put(index, getTag(value));
                    }
                }
            }

            return tags;
        } catch (Exception var6) {
            var6.printStackTrace();
            return tags;
        }
    }

    static {
        LOCAL_VERSION = NBTEditor.MinecraftVersion.get(VERSION);
        classCache = new HashMap();

        try {
            classCache.put("NBTBase", Class.forName("net.minecraft.server." + VERSION + ".NBTBase"));
            classCache.put("NBTTagCompound", Class.forName("net.minecraft.server." + VERSION + ".NBTTagCompound"));
            classCache.put("NBTTagList", Class.forName("net.minecraft.server." + VERSION + ".NBTTagList"));
            classCache.put("MojangsonParser", Class.forName("net.minecraft.server." + VERSION + ".MojangsonParser"));
            classCache.put("ItemStack", Class.forName("net.minecraft.server." + VERSION + ".ItemStack"));
            classCache.put("CraftItemStack", Class.forName("org.bukkit.craftbukkit." + VERSION + ".inventory.CraftItemStack"));
            classCache.put("CraftMetaSkull", Class.forName("org.bukkit.craftbukkit." + VERSION + ".inventory.CraftMetaSkull"));
            classCache.put("Entity", Class.forName("net.minecraft.server." + VERSION + ".Entity"));
            classCache.put("CraftEntity", Class.forName("org.bukkit.craftbukkit." + VERSION + ".entity.CraftEntity"));
            classCache.put("EntityLiving", Class.forName("net.minecraft.server." + VERSION + ".EntityLiving"));
            classCache.put("CraftWorld", Class.forName("org.bukkit.craftbukkit." + VERSION + ".CraftWorld"));
            classCache.put("CraftBlockState", Class.forName("org.bukkit.craftbukkit." + VERSION + ".block.CraftBlockState"));
            classCache.put("BlockPosition", Class.forName("net.minecraft.server." + VERSION + ".BlockPosition"));
            classCache.put("TileEntity", Class.forName("net.minecraft.server." + VERSION + ".TileEntity"));
            classCache.put("World", Class.forName("net.minecraft.server." + VERSION + ".World"));
            classCache.put("IBlockData", Class.forName("net.minecraft.server." + VERSION + ".IBlockData"));
            classCache.put("TileEntitySkull", Class.forName("net.minecraft.server." + VERSION + ".TileEntitySkull"));
            classCache.put("GameProfile", Class.forName("com.mojang.authlib.GameProfile"));
            classCache.put("Property", Class.forName("com.mojang.authlib.properties.Property"));
            classCache.put("PropertyMap", Class.forName("com.mojang.authlib.properties.PropertyMap"));
        } catch (ClassNotFoundException var10) {
            var10.printStackTrace();
        }

        NBTClasses = new HashMap();

        try {
            NBTClasses.put(Byte.class, Class.forName("net.minecraft.server." + VERSION + ".NBTTagByte"));
            NBTClasses.put(Boolean.class, Class.forName("net.minecraft.server." + VERSION + ".NBTTagByte"));
            NBTClasses.put(String.class, Class.forName("net.minecraft.server." + VERSION + ".NBTTagString"));
            NBTClasses.put(Double.class, Class.forName("net.minecraft.server." + VERSION + ".NBTTagDouble"));
            NBTClasses.put(Integer.class, Class.forName("net.minecraft.server." + VERSION + ".NBTTagInt"));
            NBTClasses.put(Long.class, Class.forName("net.minecraft.server." + VERSION + ".NBTTagLong"));
            NBTClasses.put(Short.class, Class.forName("net.minecraft.server." + VERSION + ".NBTTagShort"));
            NBTClasses.put(Float.class, Class.forName("net.minecraft.server." + VERSION + ".NBTTagFloat"));
            NBTClasses.put(Class.forName("[B"), Class.forName("net.minecraft.server." + VERSION + ".NBTTagByteArray"));
            NBTClasses.put(Class.forName("[I"), Class.forName("net.minecraft.server." + VERSION + ".NBTTagIntArray"));
        } catch (ClassNotFoundException var9) {
            var9.printStackTrace();
        }

        methodCache = new HashMap();

        try {
            methodCache.put("get", getNMSClass("NBTTagCompound").getMethod("get", String.class));
            methodCache.put("set", getNMSClass("NBTTagCompound").getMethod("set", String.class, getNMSClass("NBTBase")));
            methodCache.put("hasKey", getNMSClass("NBTTagCompound").getMethod("hasKey", String.class));
            methodCache.put("setIndex", getNMSClass("NBTTagList").getMethod("a", Integer.TYPE, getNMSClass("NBTBase")));
            if (LOCAL_VERSION.greaterThanOrEqualTo(NBTEditor.MinecraftVersion.v1_14)) {
                methodCache.put("getTypeId", getNMSClass("NBTBase").getMethod("getTypeId"));
                methodCache.put("add", getNMSClass("NBTTagList").getMethod("add", Integer.TYPE, getNMSClass("NBTBase")));
            } else {
                methodCache.put("add", getNMSClass("NBTTagList").getMethod("add", getNMSClass("NBTBase")));
            }

            methodCache.put("size", getNMSClass("NBTTagList").getMethod("size"));
            if (LOCAL_VERSION == NBTEditor.MinecraftVersion.v1_8) {
                methodCache.put("listRemove", getNMSClass("NBTTagList").getMethod("a", Integer.TYPE));
            } else {
                methodCache.put("listRemove", getNMSClass("NBTTagList").getMethod("remove", Integer.TYPE));
            }

            methodCache.put("remove", getNMSClass("NBTTagCompound").getMethod("remove", String.class));
            if (LOCAL_VERSION.greaterThanOrEqualTo(NBTEditor.MinecraftVersion.v1_13)) {
                methodCache.put("getKeys", getNMSClass("NBTTagCompound").getMethod("getKeys"));
            } else {
                methodCache.put("getKeys", getNMSClass("NBTTagCompound").getMethod("c"));
            }

            methodCache.put("hasTag", getNMSClass("ItemStack").getMethod("hasTag"));
            methodCache.put("getTag", getNMSClass("ItemStack").getMethod("getTag"));
            methodCache.put("setTag", getNMSClass("ItemStack").getMethod("setTag", getNMSClass("NBTTagCompound")));
            methodCache.put("asNMSCopy", getNMSClass("CraftItemStack").getMethod("asNMSCopy", ItemStack.class));
            methodCache.put("asBukkitCopy", getNMSClass("CraftItemStack").getMethod("asBukkitCopy", getNMSClass("ItemStack")));
            methodCache.put("getEntityHandle", getNMSClass("CraftEntity").getMethod("getHandle"));
            if (LOCAL_VERSION.greaterThanOrEqualTo(NBTEditor.MinecraftVersion.v1_16)) {
                methodCache.put("getEntityTag", getNMSClass("Entity").getMethod("save", getNMSClass("NBTTagCompound")));
                methodCache.put("setEntityTag", getNMSClass("Entity").getMethod("load", getNMSClass("NBTTagCompound")));
            } else {
                methodCache.put("getEntityTag", getNMSClass("Entity").getMethod("c", getNMSClass("NBTTagCompound")));
                methodCache.put("setEntityTag", getNMSClass("Entity").getMethod("f", getNMSClass("NBTTagCompound")));
            }

            methodCache.put("save", getNMSClass("ItemStack").getMethod("save", getNMSClass("NBTTagCompound")));
            if (LOCAL_VERSION.lessThanOrEqualTo(NBTEditor.MinecraftVersion.v1_10)) {
                methodCache.put("createStack", getNMSClass("ItemStack").getMethod("createStack", getNMSClass("NBTTagCompound")));
            } else if (LOCAL_VERSION.greaterThanOrEqualTo(NBTEditor.MinecraftVersion.v1_13)) {
                methodCache.put("createStack", getNMSClass("ItemStack").getMethod("a", getNMSClass("NBTTagCompound")));
            }

            if (LOCAL_VERSION.greaterThanOrEqualTo(NBTEditor.MinecraftVersion.v1_16)) {
                methodCache.put("setTileTag", getNMSClass("TileEntity").getMethod("load", getNMSClass("IBlockData"), getNMSClass("NBTTagCompound")));
                methodCache.put("getType", getNMSClass("World").getMethod("getType", getNMSClass("BlockPosition")));
            } else if (LOCAL_VERSION.greaterThanOrEqualTo(NBTEditor.MinecraftVersion.v1_12)) {
                methodCache.put("setTileTag", getNMSClass("TileEntity").getMethod("load", getNMSClass("NBTTagCompound")));
            } else {
                methodCache.put("setTileTag", getNMSClass("TileEntity").getMethod("a", getNMSClass("NBTTagCompound")));
            }

            methodCache.put("getTileEntity", getNMSClass("World").getMethod("getTileEntity", getNMSClass("BlockPosition")));
            methodCache.put("getWorldHandle", getNMSClass("CraftWorld").getMethod("getHandle"));
            methodCache.put("setGameProfile", getNMSClass("TileEntitySkull").getMethod("setGameProfile", getNMSClass("GameProfile")));
            methodCache.put("getProperties", getNMSClass("GameProfile").getMethod("getProperties"));
            methodCache.put("getName", getNMSClass("Property").getMethod("getName"));
            methodCache.put("getValue", getNMSClass("Property").getMethod("getValue"));
            methodCache.put("values", getNMSClass("PropertyMap").getMethod("values"));
            methodCache.put("put", getNMSClass("PropertyMap").getMethod("put", Object.class, Object.class));
            methodCache.put("loadNBTTagCompound", getNMSClass("MojangsonParser").getMethod("parse", String.class));
        } catch (Exception var8) {
            var8.printStackTrace();
        }

        try {
            methodCache.put("getTileTag", getNMSClass("TileEntity").getMethod("save", getNMSClass("NBTTagCompound")));
        } catch (NoSuchMethodException var6) {
            try {
                methodCache.put("getTileTag", getNMSClass("TileEntity").getMethod("b", getNMSClass("NBTTagCompound")));
            } catch (Exception var5) {
                var5.printStackTrace();
            }
        } catch (Exception var7) {
            var7.printStackTrace();
        }

        try {
            methodCache.put("setProfile", getNMSClass("CraftMetaSkull").getDeclaredMethod("setProfile", getNMSClass("GameProfile")));
            ((Method)methodCache.get("setProfile")).setAccessible(true);
        } catch (NoSuchMethodException var4) {
        }

        constructorCache = new HashMap();

        Iterator var0;
        try {
            constructorCache.put(getNBTTag(Byte.class), getNBTTag(Byte.class).getDeclaredConstructor(Byte.TYPE));
            constructorCache.put(getNBTTag(Boolean.class), getNBTTag(Boolean.class).getDeclaredConstructor(Byte.TYPE));
            constructorCache.put(getNBTTag(String.class), getNBTTag(String.class).getDeclaredConstructor(String.class));
            constructorCache.put(getNBTTag(Double.class), getNBTTag(Double.class).getDeclaredConstructor(Double.TYPE));
            constructorCache.put(getNBTTag(Integer.class), getNBTTag(Integer.class).getDeclaredConstructor(Integer.TYPE));
            constructorCache.put(getNBTTag(Long.class), getNBTTag(Long.class).getDeclaredConstructor(Long.TYPE));
            constructorCache.put(getNBTTag(Float.class), getNBTTag(Float.class).getDeclaredConstructor(Float.TYPE));
            constructorCache.put(getNBTTag(Short.class), getNBTTag(Short.class).getDeclaredConstructor(Short.TYPE));
            constructorCache.put(getNBTTag(Class.forName("[B")), getNBTTag(Class.forName("[B")).getDeclaredConstructor(Class.forName("[B")));
            constructorCache.put(getNBTTag(Class.forName("[I")), getNBTTag(Class.forName("[I")).getDeclaredConstructor(Class.forName("[I")));
            var0 = constructorCache.values().iterator();

            while(var0.hasNext()) {
                Constructor<?> cons = (Constructor)var0.next();
                cons.setAccessible(true);
            }

            constructorCache.put(getNMSClass("BlockPosition"), getNMSClass("BlockPosition").getConstructor(Integer.TYPE, Integer.TYPE, Integer.TYPE));
            constructorCache.put(getNMSClass("GameProfile"), getNMSClass("GameProfile").getConstructor(UUID.class, String.class));
            constructorCache.put(getNMSClass("Property"), getNMSClass("Property").getConstructor(String.class, String.class));
            if (LOCAL_VERSION == NBTEditor.MinecraftVersion.v1_11 || LOCAL_VERSION == NBTEditor.MinecraftVersion.v1_12) {
                constructorCache.put(getNMSClass("ItemStack"), getNMSClass("ItemStack").getConstructor(getNMSClass("NBTTagCompound")));
            }
        } catch (Exception var12) {
            var12.printStackTrace();
        }

        NBTTagFieldCache = new HashMap();

        try {
            var0 = NBTClasses.values().iterator();

            while(var0.hasNext()) {
                Class<?> clazz = (Class)var0.next();
                Field data = clazz.getDeclaredField("data");
                data.setAccessible(true);
                NBTTagFieldCache.put(clazz, data);
            }
        } catch (Exception var11) {
            var11.printStackTrace();
        }

        try {
            NBTListData = getNMSClass("NBTTagList").getDeclaredField("list");
            NBTListData.setAccessible(true);
            NBTCompoundMap = getNMSClass("NBTTagCompound").getDeclaredField("map");
            NBTCompoundMap.setAccessible(true);
        } catch (Exception var3) {
            var3.printStackTrace();
        }

    }

    public static final class NBTCompound {
        private final Object tag;

        private NBTCompound(Object tag) {
            this.tag = tag;
        }

        public static NBTCompound fromJson(String json) {
            try {
                return new NBTCompound(NBTEditor.getMethod("loadNBTTagCompound").invoke((Object)null, json));
            } catch (IllegalArgumentException | InvocationTargetException | IllegalAccessException var2) {
                var2.printStackTrace();
                return null;
            }
        }

        public void set(Object value, Object... keys) {
            try {
                NBTEditor.setTag(this.tag, value, keys);
            } catch (Exception var4) {
                var4.printStackTrace();
            }

        }

        public String toJson() {
            return this.tag.toString();
        }

        public String toString() {
            return this.tag.toString();
        }

        public int hashCode() {
            return this.tag.hashCode();
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            } else if (obj == null) {
                return false;
            } else if (this.getClass() != obj.getClass()) {
                return false;
            } else {
                NBTCompound other = (NBTCompound)obj;
                if (this.tag == null) {
                    return other.tag == null;
                } else {
                    return this.tag.equals(other.tag);
                }
            }
        }
    }

    public static enum MinecraftVersion {
        v1_8("1_8", 0),
        v1_9("1_9", 1),
        v1_10("1_10", 2),
        v1_11("1_11", 3),
        v1_12("1_12", 4),
        v1_13("1_13", 5),
        v1_14("1_14", 6),
        v1_15("1_15", 7),
        v1_16("1_16", 8),
        v1_17("1_17", 9),
        v1_18("1_18", 10),
        v1_19("1_19", 11);

        private final int order;
        private final String key;

        private MinecraftVersion(String key, int v) {
            this.key = key;
            this.order = v;
        }

        public static MinecraftVersion get(String v) {
            MinecraftVersion[] var1 = values();
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                MinecraftVersion k = var1[var3];
                if (v.contains(k.key)) {
                    return k;
                }
            }

            return null;
        }

        public boolean greaterThanOrEqualTo(MinecraftVersion other) {
            return this.order >= other.order;
        }

        public boolean lessThanOrEqualTo(MinecraftVersion other) {
            return this.order <= other.order;
        }
    }
}
