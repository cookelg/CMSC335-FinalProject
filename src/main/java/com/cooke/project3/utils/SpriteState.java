/*
 * File: SpriteState.java
 * Date: December 8, 2026
 * Author: Lawrence Cooke
 * Purpose: Sprite State enum class
 */
package com.cooke.project3.utils;

/**
 * Enum class for entity states, applies to all entities.
 */
public enum SpriteState {
    STOPPED_FOR_LIGHT, STOPPED_FOR_CAR, MOVING, AT_BOUNDARY, REDLIGHT, GREENLIGHT, YELLOWLIGHT, OFF, FLASHING,
    DEFAULT, FILENOTFOUND, USER_DESPAWN,
    V_TRAFFIC_GREEN, H_TRAFFIC_GREEN, V_TRAFFIC_YELLOW, H_TRAFFIC_YELLOW, V_TRAFFIC_OFF, H_TRAFFIC_OFF, ALL_RED
}
