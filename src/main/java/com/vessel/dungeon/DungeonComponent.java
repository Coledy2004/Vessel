package com.vessel.dungeon;

import java.util.List;

/**
 * Composite pattern: the shared interface for every piece of the dungeon map.
 * A Room (leaf) and a Region (a group of pieces) both implement this,
 * so the game can treat a single room and a whole region the same way.
 */
public interface DungeonComponent {
    String getName();

    // Returns every room inside this piece, in the order the hero visits them.
    List<Room> getRooms();
}
