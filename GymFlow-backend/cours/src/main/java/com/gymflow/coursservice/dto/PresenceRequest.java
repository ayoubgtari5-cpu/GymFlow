package com.gymflow.coursservice.dto;

import jakarta.validation.constraints.NotNull;

public record PresenceRequest(@NotNull Boolean presence) {
}
