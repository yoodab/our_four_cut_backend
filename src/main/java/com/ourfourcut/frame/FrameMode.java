package com.ourfourcut.frame;

/**
 * 하이브리드 플로우용 프레임 타입
 * - A: 일반(컬러 배경 + 메타데이터 슬롯 기반 합성)
 * - B: 콜라보(촬영 시 누끼 PNG 오버레이, 편집에서 프레임/배경 Lock)
 * - USER: 유저 업로드 프레임(기존 기능 호환용)
 */
public enum FrameMode {
    A,
    B,
    USER
}

