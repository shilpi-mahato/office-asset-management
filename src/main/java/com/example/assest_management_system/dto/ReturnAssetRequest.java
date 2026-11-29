package com.example.assest_management_system.dto;
import com.example.assest_management_system.enums.AssetStatus;
import jakarta.validation.constraints.NotNull;

// Condition of the asset when it comes back: AVAILABLE (good) or DAMAGED
public record ReturnAssetRequest(
        @NotNull(message = "assetStatus is required (AVAILABLE or DAMAGED)")
        AssetStatus assetStatus) {
}
