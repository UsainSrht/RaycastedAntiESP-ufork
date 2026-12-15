/*
 * SPDX-License-Identifier: AGPL-3.0-only
 * Copyright © 2026 Cubicake.
 * This file is part of RaycastedAntiESP. RaycastedAntiESP is free software: you can redistribute it and/or
 * modify it under the terms of the GNU Affero General Public License v3.0 only, which can be accessed at
 * https://www.gnu.org/licenses/agpl-3.0.html. See README.md for warranty disclaimer and further information.
 */

package games.cubi.raycastedantiesp.packetevents.viewcontrollers.chunkparser;

import com.github.retrooper.packetevents.protocol.world.chunk.Column;
import games.cubi.raycastedantiesp.core.view.BlockView;
import games.cubi.raycastedantiesp.core.view.HiddenBlockPalette;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface ChunkParser {
    /**
     * Populates the view from the column and returns a replacement only when the outgoing packet was mutated.
     */
    default @Nullable Column parse(BlockView blockView, UUID world, Column column, int minimumSectionY) {
        return parse(blockView, world, column, minimumSectionY, (HiddenBlockPalette) null);
    }

    /**
     * @param palette replacement blocks for the viewer's dimension; null uses the parser's default.
     */
    @Nullable Column parse(BlockView blockView, UUID world, Column column, int minimumSectionY, @Nullable HiddenBlockPalette palette);
}
