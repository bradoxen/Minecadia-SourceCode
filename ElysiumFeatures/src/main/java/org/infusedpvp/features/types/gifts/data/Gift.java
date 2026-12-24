package org.infusedpvp.features.types.gifts.data;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.bins.struct.CollectionItem;
import org.infusedpvp.bins.struct.CollectionType;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.utils.SerializedItemStack;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.gifts.GiftFeature;

public class Gift {
    public void setSender(Player sender) {
        this.sender = sender;
    }

    public void setReceiver(Player receiver) {
        this.receiver = receiver;
    }

    public void setGift(ItemStack gift) {
        this.gift = gift;
    }

    public void setTimeSent(long timeSent) {
        this.timeSent = timeSent;
    }

    public void setFormat(SimpleDateFormat format) {
        this.format = format;
    }

    public void setDateString(String dateString) {
        this.dateString = dateString;
    }

    private static final GiftFeature feature = FeatureManager.getInstance().getByClass(GiftFeature.class);

    private Player sender;

    private Player receiver;

    private ItemStack gift;

    private long timeSent;

    public Player getSender() {
        return this.sender;
    }

    public Player getReceiver() {
        return this.receiver;
    }

    public ItemStack getGift() {
        return this.gift;
    }

    public long getTimeSent() {
        return this.timeSent;
    }

    private SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy, hh:mm aa");

    private String dateString;

    public SimpleDateFormat getFormat() {
        return this.format;
    }

    public String getDateString() {
        return this.dateString;
    }

    public Gift(Player sender, Player receiver, ItemStack giftItem) {
        this.sender = sender;
        this.receiver = receiver;
        this.gift = giftItem;
        this.timeSent = System.currentTimeMillis();
        this.format.setTimeZone(TimeZone.getTimeZone("EST"));
        this.dateString = this.format.format(new Date(this.timeSent));
    }

    public void send() {
        this.sender.sendMessage(feature.prefix("You have sent " + this.receiver.getName() + " a gift! - " + ItemNames.lookup(this.sender.getItemInHand())));
        this.receiver.sendMessage(feature.prefix("You have received a gift from " + this.sender.getName() + "! - " + ItemNames.lookup(this.sender.getItemInHand())));
        this.sender.setItemInHand(null);
        this.sender.updateInventory();
        CollectionItem item = new CollectionItem(CollectionType.GIFT, this.timeSent, new SerializedItemStack(this.gift).get());
        item.setOrigin("Gifted by " + this.sender.getDisplayName());
        BinPlugin.getInstance().getBinManager().addItem(getReceiver().getPlayer(), new CollectionItem(CollectionType.GIFT, this.timeSent, new SerializedItemStack(this.gift).get()));
    }
}


 