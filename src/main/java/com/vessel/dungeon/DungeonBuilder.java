package com.vessel.dungeon;

import com.vessel.factory.CavernEnemyFactory;
import com.vessel.factory.CryptEnemyFactory;
import com.vessel.factory.EnemyFactory;

/**
 * Builds the full dungeon map. This is where the Composite and the
 * Abstract Factory patterns work together: each region gets its enemies
 * from its own factory.
 */
public class DungeonBuilder {

    // The whole dungeon is one big region that holds the smaller regions.
    public static Region buildDungeon() {
        Region dungeon = new Region("The Dungeon");
        dungeon.add(buildRegion(new CryptEnemyFactory()));
        dungeon.add(buildRegion(new CavernEnemyFactory()));
        return dungeon;
    }

    // One region = three rooms: a grunt, an elite and a boss from the same factory.
    private static Region buildRegion(EnemyFactory factory) {
        Region region = new Region(factory.getRegionName());
        region.add(new Room(factory.getRegionName() + " - Entrance", factory.createGrunt()));
        region.add(new Room(factory.getRegionName() + " - Hall", factory.createElite()));
        region.add(new Room(factory.getRegionName() + " - Lair", factory.createBoss()));
        return region;
    }
}
