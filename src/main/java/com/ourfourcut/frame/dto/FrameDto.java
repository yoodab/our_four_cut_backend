package com.ourfourcut.frame.dto;

import java.util.List;

public record FrameDto(
        Long id,
        String frameName,
        String imageUrl,
        boolean isPublic,
        String ownerUsername,
        String frameMode,
        List<SlotMetadataDto> slotsMetadata
) {}
