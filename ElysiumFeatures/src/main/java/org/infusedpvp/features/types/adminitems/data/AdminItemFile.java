package org.infusedpvp.features.types.adminitems.data;

import java.util.ArrayList;
import java.util.List;

import org.infusedpvp.commons.configuration.Configuration;

public class AdminItemFile extends Configuration {
    public AdminItemFile() {
        super("adminitems");
    }

    public void addItem(AdminItem adminItem) {
        List list = this.config.getList("items", new ArrayList());
        list.add(adminItem);
        this.config.set("items", list);
        this.save();
    }

    public void removeItem(AdminItem adminItem) {
        List list = this.config.getList("items", new ArrayList());
        list.removeIf(adminItem2 -> adminItem2.equals(adminItem));
        this.config.set("items", list);
        this.save();
    }
}
