package com.vessel.cards;

import com.vessel.model.Enemy;
import com.vessel.model.Hero;
import com.vessel.strategy.AggressiveBehavior;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CardDecoratorTest {
    private Hero hero;
    private Enemy dummy;

    @BeforeEach
    void setUp() {
        hero = new Hero("Hero", 50, new Deck(new Random(1)));
        dummy = new Enemy("Dummy", 30, new AggressiveBehavior(0), new AttackCard("Poke", 0, 1));
    }

    @Test
    void mutatedAttackDealsExtraDamage() {
        Card card = new ExtraDamageMutation(new AttackCard("Strike", 1, 6), 3);
        card.play(hero, dummy);
        assertEquals(21, dummy.getHealth()); // 6 normal + 3 extra
    }

    @Test
    void mutatedBlockStillBlocksAndAlsoDealsDamage() {
        Card card = new ExtraDamageMutation(new BlockCard("Guard", 1, 5), 3);
        card.play(hero, dummy);
        assertEquals(5, hero.getBlock());
        assertEquals(27, dummy.getHealth());
    }

    @Test
    void mutationChangesNameAndDescriptionButKeepsCost() {
        Card card = new ExtraDamageMutation(new AttackCard("Strike", 1, 6), 3);
        assertEquals("Mutated Strike", card.getName());
        assertEquals("Deal 6 damage. Deal 3 extra damage.", card.getDescription());
        assertEquals(1, card.getCost());
    }

    @Test
    void cheaperMutationLowersCostButNotBelowZero() {
        Card strike = new CheaperMutation(new AttackCard("Strike", 2, 6));
        assertEquals(1, strike.getCost());
        assertEquals("Light Strike", strike.getName());

        Card free = new CheaperMutation(new EnergyCard("Surge", 0, 2));
        assertEquals(0, free.getCost());
    }

    @Test
    void mutationsCanBeStacked() {
        Card card = new ExtraDamageMutation(new ExtraDamageMutation(new AttackCard("Strike", 1, 6), 3), 3);
        card.play(hero, dummy);
        assertEquals(18, dummy.getHealth()); // 6 + 3 + 3
    }
}
