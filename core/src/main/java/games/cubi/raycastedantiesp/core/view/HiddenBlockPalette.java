/*
 * SPDX-License-Identifier: AGPL-3.0-only
 * Copyright © 2026 Cubicake.
 * This file is part of RaycastedAntiESP. RaycastedAntiESP is free software: you can redistribute it and/or
 * modify it under the terms of the GNU Affero General Public License v3.0 only, which can be accessed at
 * https://www.gnu.org/licenses/agpl-3.0.html. See README.md for warranty disclaimer and further information.
 */

package games.cubi.raycastedantiesp.core.view;

import java.util.function.IntUnaryOperator;

/**
 * Immutable mapping from a block Y coordinate to the block state ID that replaces a hidden block in one dimension.
 */
public final class HiddenBlockPalette implements IntUnaryOperator {
    private final int aboveOrAtSplitId;
    private final int belowSplitId;
    private final int splitY;
    private final boolean camouflage;

    private HiddenBlockPalette(int aboveOrAtSplitId, int belowSplitId, int splitY, boolean camouflage) {
        this.aboveOrAtSplitId = aboveOrAtSplitId;
        this.belowSplitId = belowSplitId;
        this.splitY = splitY;
        this.camouflage = camouflage;
    }

    /** One block for every Y level. */
    public static HiddenBlockPalette uniform(int blockId) {
        return new HiddenBlockPalette(blockId, blockId, 0, false);
    }

    /** {@code aboveOrAtSplitId} for {@code y >= splitY}, otherwise {@code belowSplitId}. */
    public static HiddenBlockPalette split(int splitY, int aboveOrAtSplitId, int belowSplitId) {
        return new HiddenBlockPalette(aboveOrAtSplitId, belowSplitId, splitY, false);
    }

    /** Returns a copy that asks chunk parsers to prefer the most common solid block of the section being hidden in. */
    public HiddenBlockPalette withCamouflage(boolean camouflage) {
        return new HiddenBlockPalette(aboveOrAtSplitId, belowSplitId, splitY, camouflage);
    }

    public boolean camouflage() {
        return camouflage;
    }

    public int idAt(int blockY) {
        return blockY >= splitY ? aboveOrAtSplitId : belowSplitId;
    }

    @Override
    public int applyAsInt(int blockY) {
        return idAt(blockY);
    }
}
