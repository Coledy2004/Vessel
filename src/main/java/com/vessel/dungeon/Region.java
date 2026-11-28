package com.vessel.dungeon;

import java.util.ArrayList;
import java.util.List;

/**
 * The "composite" in the Composite pattern. A region holds a list of other
 * DungeonComponents, which can be rooms OR other regions. Because both share
 * the same interface, a region does not need to know which kind each child is.
 */
public class Region implements DungeonComponent {
    private final String name;
    private final List<DungeonComponent> children = new ArrayList<>();

    public Region(String name) {
        this.name = name;
    }

    // Add a room or a smaller region inside this region.
    public void add(DungeonComponent child) {
        children.add(child);
    }

    @Override
    public String getName() {
        return name;
    }

    // Ask each child for its rooms and put them all in one list.
    // If a child is another region, it does the same thing for its own children.
    @Override
    public List<Room> getRooms() {
        List<Room> rooms = new ArrayList<>();
        for (DungeonComponent child : children) {
            rooms.addAll(child.getRooms());
        }
        return rooms;
    }

    public List<DungeonComponent> getChildren() {
        return children;
    }
}
