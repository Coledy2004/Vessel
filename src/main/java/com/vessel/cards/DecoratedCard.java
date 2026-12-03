package com.vessel.cards;

import com.vessel.model.Entity;

/**
 * Decorator pattern: the base class for every card mutation.
 * A decorator IS a Card (it implements Card) and also HAS a Card (the one it wraps).
 * By default it just passes every call through to the wrapped card.
 * Subclasses override only the methods they want to change.
 * Because a decorator is still a Card, it can be put in the deck, played, or even wrapped again.
 */
public abstract class DecoratedCard implements Card {
    // The card being decorated (wrapped).
    protected final Card inner;

    protected DecoratedCard(Card inner) {
        this.inner = inner;
    }

    // Lets other code (like the UI) look at the original card inside the wrapper.
    public Card getInnerCard() {
        return inner;
    }

    // Everything below just forwards to the wrapped card.
    @Override public String getName()        { return inner.getName(); }
    @Override public int getCost()           { return inner.getCost(); }
    @Override public String getDescription() { return inner.getDescription(); }
    @Override public int getEnergyGain()     { return inner.getEnergyGain(); }
    @Override public String play(Entity user, Entity target) { return inner.play(user, target); }
}
