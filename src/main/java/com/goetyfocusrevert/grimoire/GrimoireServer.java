package com.goetyfocusrevert.grimoire;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.deco.HauntedArmorStand;
import com.Polarice3.Goety.utils.EntityFinder;
import com.Polarice3.Goety.utils.SEHelper;
import com.goetyfocusrevert.network.ModNetwork;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Server-side grimoire snapshot builder and validated action handler.
 */
public final class GrimoireServer {

    public static final int ADD_TYPE = 0;
    public static final int REMOVE_TYPE = 1;
    public static final int ADD_ENTITY = 2;
    public static final int REMOVE_ENTITY = 3;
    public static final int REFRESH = 4;
    public static final double NEARBY_RANGE = 8.0D;

    private GrimoireServer() {
    }

    private static List<EntityType<?>> recordedTypes(ServerPlayer player, GrimoireKind kind) {
        if (kind == GrimoireKind.GOODWILL) {
            return SEHelper.getAllyEntityTypes(player);
        }
        if (kind == GrimoireKind.GRUDGE) {
            return SEHelper.getGrudgeEntityTypes(player);
        }
        return SEHelper.getGroundedEntityTypes(player);
    }

    private static List<LivingEntity> recordedEntities(ServerPlayer player, GrimoireKind kind) {
        if (kind == GrimoireKind.GOODWILL) {
            return SEHelper.getAllyEntities(player);
        }
        if (kind == GrimoireKind.GRUDGE) {
            return SEHelper.getGrudgeEntities(player);
        }
        return SEHelper.getGroundedEntities(player);
    }

    public static GrimoireSnapshot buildSnapshot(ServerPlayer player, GrimoireKind kind, boolean sneaking) {
        List<GrimoireEntry> typeEntries = new ArrayList<>();
        for (EntityType<?> type : recordedTypes(player, kind)) {
            ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(type);
            String id = key == null ? "" : key.toString();
            String name = key == null ? type.m_20676_().getString() : GrimoireNames.typeName(type, key);
            typeEntries.add(new GrimoireEntry(id, name, id));
        }

        List<LivingEntity> recorded = recordedEntities(player, kind);
        List<GrimoireEntry> entityEntries = new ArrayList<>();
        Set<UUID> recordedIds = new HashSet<>();
        for (LivingEntity entity : recorded) {
            UUID uuid = entity.m_20148_();
            recordedIds.add(uuid);
            ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.m_6095_());
            entityEntries.add(new GrimoireEntry(uuid.toString(), GrimoireNames.entityName(entity, key),
                    key == null ? "" : key.toString()));
        }

        List<GrimoireEntry> nearby = new ArrayList<>();
        List<LivingEntity> found = new ArrayList<>(
                player.m_9236_().m_45976_(LivingEntity.class, player.m_20191_().m_82400_(NEARBY_RANGE)));
        found.removeIf(entity -> entity == player
                || !entity.m_6084_()
                || recordedIds.contains(entity.m_20148_()));
        if (kind == GrimoireKind.GRUDGE) {
            found.removeIf(entity -> entity instanceof ArmorStand || entity instanceof HauntedArmorStand);
        }
        if (kind == GrimoireKind.GROUNDING) {
            found.removeIf(entity -> !(entity instanceof IOwned owned) || owned.getTrueOwner() != player);
        }
        found.sort(Comparator.comparingDouble(entity -> entity.m_20270_(player)));
        for (LivingEntity entity : found) {
            ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.m_6095_());
            nearby.add(new GrimoireEntry(entity.m_20148_().toString(), GrimoireNames.entityName(entity, key),
                    String.format(Locale.ROOT, "%.1f", entity.m_20270_(player))));
        }

        return new GrimoireSnapshot(kind.id(), sneaking, typeEntries, entityEntries, nearby);
    }

    public static void handleAction(ServerPlayer player, int kindId, int action, String value) {
        GrimoireKind kind = GrimoireKind.byId(kindId);
        if (kind == null || !holdsBook(player, kind)) {
            return;
        }
        String raw = value == null ? "" : value;
        if (action == ADD_TYPE) {
            addType(player, kind, raw);
        } else if (action == REMOVE_TYPE) {
            removeType(player, kind, raw);
        } else if (action == ADD_ENTITY) {
            addEntity(player, kind, raw);
        } else if (action == REMOVE_ENTITY) {
            removeEntity(player, kind, raw);
        }
        ModNetwork.sendGrimoireData(player, buildSnapshot(player, kind, player.m_6144_()));
    }

    /** Opens the screen for whichever grimoire the player is holding (main hand first, then off hand). */
    public static void openForHeldBook(ServerPlayer player) {
        GrimoireKind kind = GrimoireKind.fromStack(player.m_21205_());
        if (kind == null) {
            kind = GrimoireKind.fromStack(player.m_21206_());
        }
        if (kind == null) {
            return;
        }
        ModNetwork.sendGrimoireData(player, buildSnapshot(player, kind, player.m_6144_()));
    }

    private static boolean holdsBook(ServerPlayer player, GrimoireKind kind) {
        return GrimoireKind.fromStack(player.m_21205_()) == kind
                || GrimoireKind.fromStack(player.m_21206_()) == kind;
    }

    private static EntityType<?> resolveType(String value) {
        ResourceLocation key = ResourceLocation.m_135820_(value);
        return key == null ? null : ForgeRegistries.ENTITY_TYPES.getValue(key);
    }

    private static UUID resolveUuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static void addType(ServerPlayer player, GrimoireKind kind, String value) {
        EntityType<?> type = resolveType(value);
        if (type == null) {
            return;
        }
        if (kind == GrimoireKind.GRUDGE) {
            if (GrimoireKind.isGrudgeExcludedType(type)) {
                return;
            }
            if (SEHelper.getAllyEntityTypes(player).contains(type)) {
                SEHelper.removeAllyEntityType(player, type);
            }
            SEHelper.addGrudgeEntityType(player, type);
        } else if (kind == GrimoireKind.GOODWILL) {
            if (SEHelper.getGrudgeEntityTypes(player).contains(type)) {
                SEHelper.removeGrudgeEntityType(player, type);
            }
            SEHelper.addAllyEntityType(player, type);
        } else {
            SEHelper.addGroundedEntityType(player, type);
        }
    }

    private static void removeType(ServerPlayer player, GrimoireKind kind, String value) {
        EntityType<?> type = resolveType(value);
        if (type == null) {
            return;
        }
        if (kind == GrimoireKind.GOODWILL) {
            SEHelper.removeAllyEntityType(player, type);
        } else if (kind == GrimoireKind.GRUDGE) {
            SEHelper.removeGrudgeEntityType(player, type);
        } else {
            SEHelper.removeGroundedEntityType(player, type);
        }
    }

    private static void addEntity(ServerPlayer player, GrimoireKind kind, String value) {
        UUID uuid = resolveUuid(value);
        if (uuid == null) {
            return;
        }
        LivingEntity entity = EntityFinder.getLivingEntityByUuiD(uuid);
        if (entity == null || entity == player || !entity.m_6084_()
                || entity.m_9236_() != player.m_9236_()) {
            return;
        }
        if (entity.m_20270_(player) > NEARBY_RANGE) {
            return;
        }
        if (kind == GrimoireKind.GRUDGE) {
            if (entity instanceof ArmorStand || entity instanceof HauntedArmorStand) {
                return;
            }
            if (SEHelper.getAllyEntities(player).stream().anyMatch(e -> e.m_20148_().equals(uuid))) {
                SEHelper.removeAllyEntity(player, entity);
            }
            SEHelper.addGrudgeEntity(player, entity);
        } else if (kind == GrimoireKind.GOODWILL) {
            if (SEHelper.getGrudgeEntities(player).stream().anyMatch(e -> e.m_20148_().equals(uuid))) {
                SEHelper.removeGrudgeEntity(player, entity);
            }
            SEHelper.addAllyEntity(player, entity);
        } else {
            if (!(entity instanceof IOwned owned) || owned.getTrueOwner() != player) {
                return;
            }
            SEHelper.addGroundedEntity(player, entity);
        }
    }

    private static void removeEntity(ServerPlayer player, GrimoireKind kind, String value) {
        UUID uuid = resolveUuid(value);
        if (uuid == null) {
            return;
        }
        LivingEntity entity = EntityFinder.getLivingEntityByUuiD(uuid);
        if (entity == null) {
            return;
        }
        if (kind == GrimoireKind.GOODWILL) {
            SEHelper.removeAllyEntity(player, entity);
        } else if (kind == GrimoireKind.GRUDGE) {
            SEHelper.removeGrudgeEntity(player, entity);
        } else {
            SEHelper.removeGroundedEntity(player, entity);
        }
    }
}
