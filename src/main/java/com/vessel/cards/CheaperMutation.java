package com.vessel.cards;

/**
 * A concrete decorator: a mutation that makes any card cost 1 less energy.
 * The card still does exactly the same thing when played, it is just cheaper.
 * The cost never goes below 0.
 */
public class CheaperMutation extends DecoratedCard {

    public CheaperMutation(Card card) {
        super(card);
    }

    // Add "Light" to the front of the wrapped card's name.
    @Override
    public String getName() {
        return "Light " + inner.getName();
    }

    // One less than the wrapped card's cost, but not below 0.
    @Override
    public int getCost() {
        return Math.max(0, inner.getCost() - 1);
    }

    // Keep the wrapped card's description and say why it is cheaper.
    @Override
    public String getDescription() {
        return inner.getDescription() + " Costs 1 less.";
    }
}
