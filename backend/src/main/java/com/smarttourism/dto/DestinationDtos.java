package com.smarttourism.dto;

import com.smarttourism.enums.DestinationCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public final class DestinationDtos {
    private DestinationDtos() {}

    public record DestinationRequest(
            @NotBlank(message = "Destination name is required")
            @Size(max = 120)
            String name,

            @NotBlank(message = "District is required")
            @Size(max = 100)
            String district,

            @Size(max = 100)
            String state,

            @Size(max = 100)
            String country,

            @NotNull(message = "Destination category is required")
            DestinationCategory category,

            @NotBlank(message = "Description is required")
            String description,

            @NotBlank(message = "Location is required")
            @Size(max = 255)
            String location,

            @Size(max = 120)
            String bestTimeToVisit,

            String attractions,

            @Size(max = 500)
            String imageUrl,

            boolean featured
    ) {}

    public record DestinationResponse(
            Long id,
            String name,
            String district,
            String state,
            String country,
            DestinationCategory category,
            String description,
            String location,
            String bestTimeToVisit,
            String attractions,
            String imageUrl,
            boolean featured,
            long businessCount,
            LocalDateTime createdAt
    ) {}
}
