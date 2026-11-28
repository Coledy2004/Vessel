package com.vessel.dungeon;

import com.vessel.model.Enemy;

import java.util.ArrayList;
import java.util.List;

/**
 * The "leaf" in the Composite pattern. A room is the smallest piece of the
 * dungeon and holds one enemy to fight. It cannot contain other pieces.
 */
public class Room implements DungeonComponent {
    private final String name;
    private final Enemy enemy;

    public Room(String name, Enemy enemy) {
        this.name = name;
        this.enemy = enemy;
    }

    @Override
    public String getName() {
        return name;
    }

    // A room is just one room, so the list only contains itself.
    @Override
    public List<Room> getRooms() {
        List<Room> rooms = new ArrayList<>();
        rooms.add(this);
        return rooms;
    }

    public Enemy getEnemy() {
        return enemy;
    }
}
