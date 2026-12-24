package org.infusedpvp.features.types.adminitems.data;

import java.beans.ConstructorProperties;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import lombok.Getter;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.features.types.adminitems.util.ItemSerializer;

@Getter
public class AdminItem implements ConfigurationSerializable {
    private String id;

    private ItemStack itemStack;

    private AdminItemCategory category;

    public void setId(String id) {
        this.id = id;
    }

    public void setItemStack(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    public void setCategory(AdminItemCategory category) {
        this.category = category;
    }

    @ConstructorProperties({"id", "itemStack", "category"})
    public AdminItem(String id, ItemStack itemStack, AdminItemCategory category) {
        this.id = id;
        this.itemStack = itemStack;
        this.category = category;
    }

    public static AdminItem deserialize(Map<String, Object> args) {
        String id = String.valueOf(args.get("id"));

        ItemStack itemStack = ItemSerializer.read(String.valueOf(args.get("itemStack")))[0];
        itemStack.setAmount(1);
        AdminItemCategory category = AdminItemCategory.valueOf(String.valueOf(args.get("category")));

        return new AdminItem(id, itemStack, category);
    }

    public Map<String, Object> serialize() {
        Map<String, Object> map = new HashMap<>();

        map.put("id", this.id);
        map.put("itemStack", ItemSerializer.write(this.itemStack));
        map.put("category", this.category.name());

        return map;
    }

    public boolean equals(Object object) {
        if (this == object)
            return true;

        if (object == null || getClass() != object.getClass())
            return false;

        AdminItem adminItem = (AdminItem) object;
        return (Objects.equals(this.id, adminItem.id) && Objects.equals(this.itemStack, adminItem.itemStack));
    }

    public int hashCode() {
        return Objects.hash(this.id, this.itemStack);
    }
}


 