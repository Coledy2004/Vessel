package com.vessel.cards;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeckTest {
    @Test
    void starterDeckHasElevenCards() {
        // 5 Strikes, 4 Guards, 1 Mend and 1 Surge
        assertEquals(11, Deck.starter(new Random(1)).getCards().size());
    }

    @Test
    void drawMovesCardsIntoHand() {
        Deck deck = Deck.starter(new Random(1));
        deck.startCombat();
        deck.draw(5);
        assertEquals(5, deck.getHand().size());
        assertEquals(6, deck.getDrawPileSize());
    }
}
