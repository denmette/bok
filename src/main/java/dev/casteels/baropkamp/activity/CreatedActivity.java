package dev.casteels.baropkamp.activity;

import java.util.UUID;

/**
 * An Activity just created in status Preparation.
 */
public record CreatedActivity(UUID publicId, String name) {
}
