package com.kyra.catalogsrv.core.domain.common;


import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.UUID;

public class IdGeneratorUtils {

  private static final Base64.Encoder BASE_64_ENCODER = Base64.getUrlEncoder().withoutPadding();

  private IdGeneratorUtils() {
  }

  public static String randomUUIDString() {

    UUID uuid = UUID.randomUUID();

    ByteBuffer buffer = ByteBuffer.allocate(16);
    buffer.putLong(uuid.getMostSignificantBits());
    buffer.putLong(uuid.getLeastSignificantBits());

    return BASE_64_ENCODER.encodeToString(buffer.array());
  }

}
