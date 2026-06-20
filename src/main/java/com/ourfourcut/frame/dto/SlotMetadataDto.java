package com.ourfourcut.frame.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 어드민 프레임 제작툴에서 생성되는 슬롯 메타데이터(퍼센트 좌표 + 스케일/오프셋)
 * - percent 값은 0~1 범위 권장
 */
public record SlotMetadataDto(
        @JsonProperty("x_percent") double xPercent,
        @JsonProperty("y_percent") double yPercent,
        @JsonProperty("width_percent") double widthPercent,
        @JsonProperty("height_percent") double heightPercent,
        @JsonProperty("scale") double scale,
        @JsonProperty("offset_x") double offsetX,
        @JsonProperty("offset_y") double offsetY
) {}

