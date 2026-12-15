/*
 * SPDX-License-Identifier: AGPL-3.0-only
 * Copyright © 2026 Cubicake.
 * This file is part of RaycastedAntiESP. RaycastedAntiESP is free software: you can redistribute it and/or
 * modify it under the terms of the GNU Affero General Public License v3.0 only, which can be accessed at
 * https://www.gnu.org/licenses/agpl-3.0.html. See README.md for warranty disclaimer and further information.
 */

package games.cubi.raycastedantiesp.core.config.raycast;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

/**
 * The blocks that hidden tile entities are replaced with, per dimension type.
 * Each value must be a namespaced full, opaque block with no block entity. Invalid values fall back to the defaults.
 */
@ConfigSerializable
public record HiddenBlocksConfig(
        @Comment("Replacement block in the overworld at Y >= 0.")
        String overworld,
        @Comment("Replacement block in the overworld below Y 0.")
        String overworldDeep,
        @Comment("Replacement block in the nether.")
        String nether,
        @Comment("Replacement block in the end.")
        String end,
        @Comment("Replacement block in any other (custom) dimension type.")
        String other,
        @Comment("When true, hidden tile entities in newly sent chunks are replaced with the most common solid block of their 16x16x16 section\n"
                + "instead of the block above, so they blend in even in biomes such as basalt deltas.\n"
                + "Blocks hidden or re-hidden after the chunk was sent still use the dimension blocks above.")
        boolean camouflage
) {
    public static final String DEFAULT_OVERWORLD = "minecraft:stone";
    public static final String DEFAULT_OVERWORLD_DEEP = "minecraft:deepslate";
    public static final String DEFAULT_NETHER = "minecraft:netherrack";
    public static final String DEFAULT_END = "minecraft:end_stone";
    public static final String DEFAULT_OTHER = "minecraft:stone";

    public static final HiddenBlocksConfig DEFAULT = new HiddenBlocksConfig(
            DEFAULT_OVERWORLD, DEFAULT_OVERWORLD_DEEP, DEFAULT_NETHER, DEFAULT_END, DEFAULT_OTHER, false
    );
}
