package org.infusedpvp.features.types.adminitems;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import lombok.Getter;
import org.infusedpvp.features.types.adminitems.data.AdminItem;

@Getter
public class AdminItemManager {
    private final AdminItemFeature feature;
    private final Map<String, AdminItem> items;

    public AdminItemManager(AdminItemFeature feature) {
        this.feature = feature;
        this.items = new HashMap<>();
    }

    public void load() {
        for (Object object : this.feature.getAdminItemFile().getConfig().getList("items", new ArrayList<>())) {
            AdminItem adminItem = (AdminItem) object;
            this.items.put(adminItem.getId(), adminItem);
        }
    }

    public AdminItem getByName(String name) {
        return this.items.get(name.toLowerCase());
    }

    public void addItem(AdminItem adminItem) {
        this.feature.getAdminItemFile().addItem(adminItem);
        this.items.put(adminItem.getId(), adminItem);
    }

    public void removeItem(AdminItem adminItem) {
        this.feature.getAdminItemFile().removeItem(adminItem);
        this.items.remove(adminItem.getId());
    }
}


