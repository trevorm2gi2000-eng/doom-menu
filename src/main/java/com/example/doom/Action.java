package com.example.doom;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum Action {
    ORBITAL("Mini Orbital Strike", "10 primed TNT above your target", Items.TNT),
    METEOR("Meteor", "Giant fireballs from the sky", Items.FIRE_CHARGE),
    CRATER("Crater", "TNT rain over a wide area", Items.TNT_MINECART),
    STORM("Storm", "A ring of lightning", Items.TRIDENT),
    SMITE("Smite", "One lightning bolt on your target", Items.LIGHTNING_ROD),
    ARROWS("Arrow Rain", "A volley of falling arrows", Items.ARROW),
    ANVILS("Anvil Drop", "Anvils fall on your target", Items.ANVIL),
    CLEAR("Cleanup", "Removes TNT, fireballs and arrows within 100 blocks", Items.WATER_BUCKET);

    public final String label, tip;
    public final Item icon;

    Action(String label, String tip, Item icon) {
        this.label = label;
        this.tip = tip;
        this.icon = icon;
    }
}
