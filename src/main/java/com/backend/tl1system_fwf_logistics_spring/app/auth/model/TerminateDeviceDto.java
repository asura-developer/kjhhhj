package com.backend.tl1system_fwf_logistics_spring.app.auth.model;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record TerminateDeviceDto(@NotNull List<UUID> userAuthDeviceIds) {
}
