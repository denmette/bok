package dev.casteels.baropkamp.activity;

import java.util.UUID;

/**
 * An Activity as the Platform Host chooses it, with its status.
 */
public record ActivityOption(long id, UUID publicId, String name, String status) {
}
