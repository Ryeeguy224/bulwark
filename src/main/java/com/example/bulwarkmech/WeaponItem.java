package com.example.bulwarkmech;

import net.minecraft.world.item.Item;

public class WeaponItem extends Item {
    public final int type;

    public WeaponItem(int type) {
        super(new Item.Properties().stacksTo(1));
        this.type = type;
    }
}
