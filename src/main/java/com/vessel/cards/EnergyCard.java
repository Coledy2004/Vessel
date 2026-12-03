package com.vessel.cards;

import com.vessel.model.Entity;

// A card that gives extra energy this turn.
// Energy belongs to the fight (CombatEncounter), not to a card, so this card only
// says how much energy it gives. CombatEncounter adds it when the card is played.
public class EnergyCard implements Card {
    private final String name;
    private final int cost;
    private final int energyGain;

    public EnergyCard(String name, int cost, int energyGain) {
        this.name = name;
        this.cost = cost;
        this.energyGain = energyGain;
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
        return "Gain " + energyGain + " energy.";
    }

    @Override
    public int getEnergyGain() {
        return energyGain;
    }

    @Override
    public String play(Entity user, Entity target) {
        return user.getName() + " plays " + name + ": gains " + energyGain + " energy.";
    }
}
