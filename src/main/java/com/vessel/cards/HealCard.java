package com.vessel.cards;

import com.vessel.model.Entity;

// A card that heals whoever plays it. You can't heal above your max health.
public class HealCard implements Card {
    private final String name;
    private final int cost;
    private final int healAmount;

    public HealCard(String name, int cost, int healAmount) {
        this.name = name;
        this.cost = cost;
        this.healAmount = healAmount;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getCost() {
        return cost;
    }

    @Override
    public String getDescription() {
        return "Heal " + healAmount + " HP.";
    }

    @Override
    public String play(Entity user, Entity target) {
        int healed = user.heal(healAmount);
        return user.getName() + " plays " + name + ": heals " + healed + " HP.";
    }
}
