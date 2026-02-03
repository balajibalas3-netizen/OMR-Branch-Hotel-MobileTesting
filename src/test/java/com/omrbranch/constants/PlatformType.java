package com.omrbranch.constants;

/**
 * PlatformType
 * ============
 * Supported mobile platforms.
 */
public enum PlatformType {

  ANDROID,
  IOS;

  /**
   * Converts config string to PlatformType safely.
   *
   * @param platform value from Config.properties
   * @return PlatformType enum
   */
  public static PlatformType fromConfig(String platform) {
    if (platform == null || platform.trim().isEmpty()) {
      throw new IllegalArgumentException("Mobile platform is null or empty");
    }
    return PlatformType.valueOf(platform.trim().toUpperCase());
  }
}
