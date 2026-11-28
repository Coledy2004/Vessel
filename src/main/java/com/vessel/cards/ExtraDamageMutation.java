package com.vessel.cards;

import com.vessel.model.Entity;

/**
 * A concrete decorator: a mutation that makes any card also deal some extra damage.
 * The original card still does its normal effect first, then the mutation adds its bit.
 * For example, a mutated Guard still gives block AND now deals damage too.
 */
public class ExtraDamageMutation extends DecoratedCard {
    private final int extraDamage;

    public ExtraDamageMutation(Card card, int extraDamage) {
        super(card);
        this.extraDamage = extraDamage;
    }

    // Add "Mutated" to the front of the wrapped card's name.
    @Override
    public String getName() {
        return "Mutated " + inner.getName();
    }

    // Keep the wrapped card's description and add the new effect at the end.
    @Override
    public String getDescription() {
        return inner.getDescription() + " Deal " + extraDamage + " extra damage.";
    }

    // Play the wrapped card like normal, then deal the extra damage.
    @Override
    public String play(Entity user, Entity target) {
        String log = inner.play(user, target);
        int taken = target.takeDamage(extraDamage);
        return log + " The mutation lashes out for " + taken + " more.";
    }
}
