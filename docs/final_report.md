# 최종 완료 보고서 — 우리들의 네컷 (Our Four Cut)

## 0. 요약
본 프로젝트는 **회원제 웹 기반 포토부스**로서, 촬영(필터/리모컨), 사진 선택, 캔버스 합성(필터 bake-in), 프레임 보관함/스토어, 결과물 업로드/다운로드(24시간 만료), 관리자 모니터링 및 강제 삭제/자동 파기를 포함한 전체 플로우를 완성했습니다.

---

## 1. 백엔드(Spring Boot + JPA + MariaDB) 완료 항목

### 1) 업로드/다운로드(24시간 수명주기)
- **`Upload` 엔티티(`uploads` 테이블)** 신설
  - `photoUrl`, `videoUrl`, `createdAt`, `expiredAt(24h)`
- **`POST /api/upload`**
  - 최종 PNG + (선택) 타임랩스 비디오를 멀티파트로 받아 디스크에 저장 후 DB 기록
- **`GET /api/download/{id}`**
  - QR/공유 링크 진입용 조회 API
  - 만료/삭제된 경우 `expired=true`와 메시지를 내려 프론트에서 “안전 파기 안내 화면”을 노출 가능

### 2) 관리자(Admin) API
- **`GET /api/admin/users`**: 가입자 목록(승인 대기 + 승인 완료) 조회
- **`PATCH /api/admin/users/{id}/approve`**: 승인 처리
- **`DELETE /api/admin/users/{id}`**: 사용자 및 연관 데이터(업로드/프레임/소장관계) 정리 후 삭제
- **`GET /api/admin/uploads?user_id=...`**: 업로드 모니터링(유저별 필터) + username 조인 반환
- **`DELETE /api/admin/uploads/{id}`**: 업로드(디스크+DB) 즉시 강제 삭제

### 3) 자동 삭제 스케줄러
- `@EnableScheduling` 활성화
- `@Scheduled(fixedDelay=1h)`로 **만료 업로드를 주기적으로 디스크/DB에서 영구 삭제**

---

## 2. 프론트엔드(React + Vite + Tailwind) 완료 항목

### 1) /admin 관리자 대시보드
- 유저 목록: 승인/삭제
- 업로드 모니터링: **유저 드롭다운 필터**, 갤러리 뷰, 즉시 삭제 버튼, 타임랩스 링크

### 2) /download/:id 만료 예외 화면 + 모바일 저장 가이드
- 만료/삭제된 링크 진입 시:
  - “개인정보 보호 및 24시간 정책에 따라 영구 파기” 안내 레이아웃 노출
- 정상 상태:
  - 사진/비디오 다운로드 버튼 제공
  - 하단에 **모바일 롱탭 저장 가이드 배너** 노출

### 3) 전체화면 로딩 스피너(이탈 방지 UX)
- 촬영 후 타임랩스 병합(인코딩) 중
- 고해상도 캔버스 합성 중
- 서버 업로드 중(진행률 표시)

---

## 3. 운영/배포 시 체크 포인트
- `APP_UPLOAD_DIR`(또는 `app.upload-dir`)를 운영 서버 경로에 맞게 지정
- Nginx 사용 시 업로드 용량 제한(`client_max_body_size`) 확인
- 24시간 정책 운영을 위해 서버 시간/타임존 확인

