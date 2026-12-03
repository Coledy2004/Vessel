package com.vessel.combat;

import com.vessel.cards.Card;
import com.vessel.cards.CheaperMutation;
import com.vessel.cards.DecoratedCard;
import com.vessel.cards.ExtraDamageMutation;
import com.vessel.model.Enemy;
import com.vessel.model.Hero;


public class CombatEncounter {
    public static final int HAND_SIZE = 5;
    // How much extra damage each mutation adds.
    public static final int MUTATION_DAMAGE = 3;

    public enum Outcome { IN_PROGRESS, VICTORY, DEFEAT }

    private final Hero hero;
    private final Enemy enemy;
    private int energy;
    private boolean possessed;

    public CombatEncounter(Hero hero, Enemy enemy) {
        this.hero = hero;
        this.enemy = enemy;
    }

    public void start() {
        hero.getDeck().startCombat();
        startHeroTurn();
    }

    private void startHeroTurn() {
        hero.clearBlock();
        energy = Hero.ENERGY_PER_TURN;
        hero.getDeck().draw(HAND_SIZE);
    }

    public boolean canPlay(Card card) {
        return getOutcome() == Outcome.IN_PROGRESS
                && hero.getDeck().getHand().contains(card)
                && card.getCost() <= energy;
    }

    public String playCard(Card card) {
        if (!canPlay(card)) {
            throw new IllegalStateException("Cannot play " + card.getName() + " right now");
        }
        energy -= card.getCost();
        energy += card.getEnergyGain(); // only energy cards give any
        String log = card.play(hero, enemy);
        hero.getDeck().discard(card);
        return log;
    }

    public String endTurn() {
        if (getOutcome() != Outcome.IN_PROGRESS) {
            throw new IllegalStateException("Combat is already over");
        }
        hero.getDeck().discardHand();
        enemy.clearBlock();
        String log = enemy.takeTurn(hero);
        if (getOutcome() == Outcome.IN_PROGRESS) {
            startHeroTurn();
        }
        return log;
    }

    // After winning, the hero possesses the corpse, gains its card and mutates one card (Decorator pattern).
    public String possess() {
        if (getOutcome() != Outcome.VICTORY || possessed) {
            throw new IllegalStateException("There is nothing to possess");
        }
        possessed = true;
        hero.getDeck().add(enemy.getPossessionCard());
        String log = hero.getName() + " possesses the " + enemy.getName() + " and gains "
                + enemy.getPossessionCard().getName() + ".";
        return log + mutateOneCard();
    }

    // Wraps the first card that is not mutated yet in a mutation decorator.
    // The two mutations take turns: extra damage first, then cheaper, then extra damage again...
    // The deck gets the wrapped card back in the same spot, so nothing else needs to change.
    private String mutateOneCard() {
        // Count the cards that are already mutated to decide whose turn it is.
        int mutatedCount = 0;
        for (Card card : hero.getDeck().getCards()) {
            if (card instanceof DecoratedCard) {
                mutatedCount++;
            }
        }

        for (Card card : hero.getDeck().getCards()) {
            if (!(card instanceof DecoratedCard)) {
                Card mutated;
                if (mutatedCount % 2 == 0) {
                    mutated = new ExtraDamageMutation(card, MUTATION_DAMAGE);
                } else {
                    mutated = new CheaperMutation(card);
                }
                hero.getDeck().replace(card, mutated);
                return " Your " + card.getName() + " twists into " + mutated.getName() + "!";
            }
        }
        return ""; // every card is already mutated
    }

    public Outcome getOutcome() {
        if (!hero.isAlive()) {
            return Outcome.DEFEAT;
        }
        if (!enemy.isAlive()) {
            return Outcome.VICTORY;
        }
        return Outcome.IN_PROGRESS;
    }

    public int getEnergy() {
        return energy;
    }

    public Hero getHero() {
        return hero;
    }

    public Enemy getEnemy() {
        return enemy;
    }
}
