/*
 * Copyright (C) 2021 - 2025 Elytrium
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package net.elytrium.limboapi.protocol.packets.s2c;

import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.proxy.connection.MinecraftSessionHandler;
import com.velocitypowered.proxy.protocol.MinecraftPacket;
import com.velocitypowered.proxy.protocol.ProtocolUtils;
import io.netty.buffer.ByteBuf;

/** Sends one deterministic, colored DUST particle. */
public final class DustParticlePacket implements MinecraftPacket {

  private final double xCoordinate;
  private final double yCoordinate;
  private final double zCoordinate;
  private final int color;
  private final float red;
  private final float green;
  private final float blue;
  private final float scale;

  public DustParticlePacket(double x, double y, double z,
                            int red, int green, int blue, float scale) {
    if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
      throw new IllegalArgumentException("Particle coordinates must be finite.");
    }
    if (red < 0 || red > 255 || green < 0 || green > 255 || blue < 0 || blue > 255) {
      throw new IllegalArgumentException("DUST color channels must be between 0 and 255.");
    }
    if (!Float.isFinite(scale) || scale < 0.01F || scale > 4.0F) {
      throw new IllegalArgumentException("DUST particle scale must be between 0.01 and 4.0.");
    }

    this.xCoordinate = x;
    this.yCoordinate = y;
    this.zCoordinate = z;
    this.color = (red << 16) | (green << 8) | blue;
    this.red = red / 255.0F;
    this.green = green / 255.0F;
    this.blue = blue / 255.0F;
    this.scale = scale;
  }

  public DustParticlePacket() {
    throw new IllegalStateException("DustParticlePacket is encode-only.");
  }

  @Override
  public void decode(ByteBuf buf, ProtocolUtils.Direction direction, ProtocolVersion protocolVersion) {
    throw new IllegalStateException("DustParticlePacket is encode-only.");
  }

  @Override
  public void encode(ByteBuf buf, ProtocolUtils.Direction direction, ProtocolVersion protocolVersion) {
    if (protocolVersion.noLessThan(ProtocolVersion.MINECRAFT_26_3)) {
      this.encodeModern(buf, protocolVersion);
      return;
    }

    // 1.21.x and 26.1-26.2 use the legacy Level Particles layout.
    buf.writeBoolean(false); // long distance
    buf.writeBoolean(true);  // always visible
    this.writePosition(buf);
    writeLegacySpread(buf);
    buf.writeInt(1); // particle count
    this.writeDustOptions(buf, protocolVersion);
  }

  private void encodeModern(ByteBuf buf, ProtocolVersion protocolVersion) {
    // 26.3+ serializes particle options before the packet's visibility and position fields.
    this.writeDustOptions(buf, protocolVersion);
    buf.writeBoolean(true); // override particle limiter
    buf.writeBoolean(true); // always visible
    this.writePosition(buf);
    writeModernSpread(buf);
    ProtocolUtils.writeVarInt(buf, 1); // particle count
    ProtocolUtils.writeVarInt(buf, 0); // Default randomization
  }

  private void writePosition(ByteBuf buf) {
    buf.writeDouble(this.xCoordinate);
    buf.writeDouble(this.yCoordinate);
    buf.writeDouble(this.zCoordinate);
  }

  private static void writeLegacySpread(ByteBuf buf) {
    buf.writeFloat(0.0F); // X offset
    buf.writeFloat(0.0F); // Y offset
    buf.writeFloat(0.0F); // Z offset
    buf.writeFloat(0.0F); // Max speed
  }

  private static void writeModernSpread(ByteBuf buf) {
    buf.writeFloat(0.0F); // X distance
    buf.writeFloat(0.0F); // Y distance
    buf.writeFloat(0.0F); // Z distance
    buf.writeFloat(0.0F); // X max speed
    buf.writeFloat(0.0F); // Y max speed
    buf.writeFloat(0.0F); // Z max speed
  }

  private void writeDustOptions(ByteBuf buf, ProtocolVersion protocolVersion) {
    int particleId;
    if (protocolVersion.noLessThan(ProtocolVersion.MINECRAFT_26_3)) {
      particleId = 21;
    } else if (protocolVersion.noLessThan(ProtocolVersion.MINECRAFT_1_21_9)) {
      particleId = 14;
    } else {
      particleId = 13;
    }

    ProtocolUtils.writeVarInt(buf, particleId);
    if (protocolVersion.noLessThan(ProtocolVersion.MINECRAFT_1_21_2)) {
      buf.writeInt(this.color);
    } else {
      // 1.21.0-1.21.1 encoded the DUST color as a Vector3f.
      buf.writeFloat(this.red);
      buf.writeFloat(this.green);
      buf.writeFloat(this.blue);
    }
    buf.writeFloat(this.scale);
  }

  @Override
  public boolean handle(MinecraftSessionHandler handler) {
    return true;
  }

  @Override
  public String toString() {
    return "DustParticlePacket{"
        + "x=" + this.xCoordinate
        + ", y=" + this.yCoordinate
        + ", z=" + this.zCoordinate
        + ", color=" + this.color
        + ", scale=" + this.scale
        + '}';
  }
}
