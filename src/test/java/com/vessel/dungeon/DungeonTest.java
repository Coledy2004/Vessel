package com.vessel.dungeon;

import com.vessel.factory.CryptEnemyFactory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DungeonTest {

    @Test
    void regionCollectsRoomsFromNestedRegions() {
        CryptEnemyFactory factory = new CryptEnemyFactory();
        Region inner = new Region("Inner");
        inner.add(new Room("B", factory.createElite()));

        Region outer = new Region("Outer");
        outer.add(new Room("A", factory.createGrunt()));
        outer.add(inner);
        outer.add(new Room("C", factory.createBoss()));

        List<Room> rooms = outer.getRooms();
        assertEquals(3, rooms.size());
        assertEquals("A", rooms.get(0).getName());
        assertEquals("B", rooms.get(1).getName());
        assertEquals("C", rooms.get(2).getName());
    }

    @Test
    void builtDungeonHasCryptThenCaverns() {
        Region dungeon = DungeonBuilder.buildDungeon();
        List<Room> rooms = dungeon.getRooms();
        assertEquals(6, rooms.size());
        assertEquals("Skeleton", rooms.get(0).getEnemy().getName());
        assertEquals("Wyrm", rooms.get(5).getEnemy().getName());
    }
}
