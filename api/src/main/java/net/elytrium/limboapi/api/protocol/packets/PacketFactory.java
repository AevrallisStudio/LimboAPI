/*
 * Copyright (C) 2021 - 2025 Elytrium
 *
 * The LimboAPI (excluding the LimboAPI plugin) is licensed under the terms of the MIT License. For more details,
 * reference the LICENSE file in the api top-level directory.
 */

package net.elytrium.limboapi.api.protocol.packets;

import com.velocitypowered.api.network.ProtocolVersion;
import java.util.List;
import java.util.Map;
import net.elytrium.limboapi.api.chunk.Dimension;
import net.elytrium.limboapi.api.chunk.data.ChunkSnapshot;
import net.elytrium.limboapi.api.material.VirtualItem;
import net.elytrium.limboapi.api.material.WorldVersion;
import net.elytrium.limboapi.api.protocol.item.ItemComponentMap;
import net.elytrium.limboapi.api.protocol.packets.data.AbilityFlags;
import net.elytrium.limboapi.api.protocol.packets.data.MapData;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface PacketFactory {

  Object createChangeGameStatePacket(int reason, float value);

  Object createChunkDataPacket(ChunkSnapshot chunkSnapshot, boolean legacySkyLight, int maxSections);

  Object createChunkDataPacket(ChunkSnapshot chunkSnapshot, Dimension dimension);

  Object createChunkUnloadPacket(int posX, int posZ);

  Object createDefaultSpawnPositionPacket(int posX, int posY, int posZ, float angle);

  Object createDefaultSpawnPositionPacket(String dimension, int posX, int posY, int posZ, float yaw, float pitch);

  Object createMapDataPacket(int mapID, byte scale, MapData mapData);

  /**
   * @param flags See {@link AbilityFlags}. (e.g. {@code AbilityFlags.ALLOW_FLYING | AbilityFlags.CREATIVE_MODE})
   */
  Object createPlayerAbilitiesPacket(int flags, float flySpeed, float walkSpeed);

  /**
   * @param flags See {@link AbilityFlags}. (e.g. {@code AbilityFlags.ALLOW_FLYING | AbilityFlags.CREATIVE_MODE})
   */
  Object createPlayerAbilitiesPacket(byte flags, float flySpeed, float walkSpeed);

  Object createPositionRotationPacket(double posX, double posY, double posZ, float yaw, float pitch,
      boolean onGround, int teleportID, boolean dismountVehicle);

  Object createSetExperiencePacket(float expBar, int level, int totalExp);

  Object createSetSlotPacket(int windowID, int slot, VirtualItem item, int count, int data, @Nullable CompoundBinaryTag nbt);

  Object createSetSlotPacket(int windowID, int slot, VirtualItem item, int count, int data, @Nullable ItemComponentMap map);

  Object createTimeUpdatePacket(long worldAge, long timeOfDay);

  /**
   * Creates an always-visible DUST particle packet for the specified RGB color.
   *
   * @param x particle X coordinate
   * @param y particle Y coordinate
   * @param z particle Z coordinate
   * @param red red channel in the range 0-255
   * @param green green channel in the range 0-255
   * @param blue blue channel in the range 0-255
   * @param scale particle size in the range 0.01-4.0
   * @return a protocol-aware clientbound particle packet
   */
  default Object createDustParticlePacket(double x, double y, double z,
                                          int red, int green, int blue, float scale) {
    throw new UnsupportedOperationException("DUST particle packets are not available in this LimboAPI build.");
  }

  Object createUpdateViewPositionPacket(int posX, int posZ);

  Object createUpdateTagsPacket(WorldVersion version);

  Object createUpdateTagsPacket(ProtocolVersion version);

  Object createUpdateTagsPacket(Map<String, Map<String, List<Integer>>> tags);
}
