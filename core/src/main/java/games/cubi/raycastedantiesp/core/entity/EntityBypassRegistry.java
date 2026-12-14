/*
 * SPDX-License-Identifier: AGPL-3.0-only
 * Copyright © 2026 Cubicake.
 * This file is part of RaycastedAntiESP. RaycastedAntiESP is free software: you can redistribute it and/or
 * modify it under the terms of the GNU Affero General Public License v3.0 only, which can be accessed at
 * https://www.gnu.org/licenses/agpl-3.0.html. See README.md for warranty disclaimer and further information.
 */

package games.cubi.raycastedantiesp.core.entity;

import games.cubi.utils.sets.CopyOnWriteMTIntSet;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global registry of entity IDs which RaycastedAntiESP must ignore.
 */
public final class EntityBypassRegistry {
    private static final CopyOnWriteMTIntSet BYPASSED_ENTITY_IDS = CopyOnWriteMTIntSet.get();
    // Technically, (26.2+) Minecraft only guarantees that an entity ID corresponds to one-and-only-one entity within a single world, and entities in different worlds can have the same ID.
    //              (26.1.2-) Minecraft does not guarantee that an entity ID is unique.
    // However, this requires the int id counter to overflow from Integer.MAX_VALUE all the way back to 0. This is unlikely to occur, and even if it does occur, it is unlikely that the original entities are still alive.
    private EntityBypassRegistry() {
    }

    /**
     * Despawned entities stay bypassed for this long. The despawn is observed on the main thread, but Netty threads may still be
     * processing trailing packets (velocity, movement, metadata...) for that entity. If the bypass were dropped immediately, those
     * packets would look like they arrived before a spawn packet and be queued as post-spawn tasks that can never run.
     */
    private static final long DESPAWN_GRACE_NANOS = 10_000_000_000L;
    // Insertion ordered, and every deadline uses the same grace period, so the oldest deadline is always first. Guarded by itself.
    private static final LinkedHashMap<Integer, Long> PENDING_REMOVAL_DEADLINES = new LinkedHashMap<>();

    public static void addEntity(int entityID) {
        BYPASSED_ENTITY_IDS.add(entityID);
        synchronized (PENDING_REMOVAL_DEADLINES) {
            PENDING_REMOVAL_DEADLINES.remove(entityID); // re-bypassed, so a pending removal must not undo it
        }
    }

    /**
     * For use when an entity is despawned/killed, or in other words completely gone from the server.
     * The bypass is dropped after a short grace period rather than immediately, see {@link #DESPAWN_GRACE_NANOS}.
     * @return whether the entity was bypassed.
     */
    public static boolean markEntityDespawned(int entityID) {
        long now = System.nanoTime();
        synchronized (PENDING_REMOVAL_DEADLINES) {
            purgeExpired(now);
            if (!BYPASSED_ENTITY_IDS.contains(entityID)) {
                return false;
            }
            PENDING_REMOVAL_DEADLINES.remove(entityID); // move to the newest position
            PENDING_REMOVAL_DEADLINES.put(entityID, now + DESPAWN_GRACE_NANOS);
            return true;
        }
    }

    private static void purgeExpired(long now) {
        Iterator<Map.Entry<Integer, Long>> iterator = PENDING_REMOVAL_DEADLINES.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, Long> entry = iterator.next();
            if (entry.getValue() - now > 0) {
                return;
            }
            BYPASSED_ENTITY_IDS.remove(entry.getKey());
            iterator.remove();
        }
    }

    public static boolean isBypassed(int entityID) {
        return BYPASSED_ENTITY_IDS.contains(entityID);
    }
}
