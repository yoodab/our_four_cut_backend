# 키오스크형 촬영 플로우 리팩토링 기준서

## 목적

이 문서는 `우리들의 네컷` 프론트엔드를 `설정 페이지형 UI`에서 `인생네컷 기계형 단계 UI`로 리팩토링할 때 기준 문서로 사용한다.

작업 중에는 항상 이 문서를 먼저 참고하고, 실제 구현 내용이 바뀌면 이 문서를 먼저 갱신한 뒤 코드를 수정한다.

## 현재 문제

현재 구조는 라우트는 일부 단계형이지만, 실제 화면 책임이 아직 섞여 있다.

- `SelectFramePage`에 `모드 선택 + 프레임 선택 + 카메라 선택 + 촬영 옵션`이 한 번에 들어가 있음
- 촬영 전 선택이 많아 사용자가 기계형 흐름보다 설정 화면처럼 느끼게 됨
- `ShootPage`, `EditPage`에 이전 상태 구조와 새 상태 구조의 흔적이 섞여 있음
- 레이아웃, 프레임, 슬롯 개수, 편집 권한의 기준이 화면마다 일관되지 않음

## 리팩토링 원칙

### 1. 한 화면 한 목적

한 화면에서는 한 가지 결정만 하게 한다.

- 시작 화면: 시작만
- 모드 화면: 모드만
- 프레임 화면: 프레임만
- 촬영 준비 화면: 카메라/타이머 점검만
- 촬영 화면: 촬영만
- 사진 선택 화면: 사진 선택만
- 편집 화면: 필터 중심의 마무리만
- 다운로드 화면: 저장과 종료만

### 2. 앞 단계가 끝나야 다음 단계 진입

각 화면은 이전 단계의 필수 상태가 없으면 이전 화면으로 돌려보낸다.

### 3. 촬영 중 설정 변경 최소화

촬영 화면에서는 아래 항목을 변경하지 않는다.

- 모드
- 프레임
- 레이아웃
- 필터
- 카메라 설정의 핵심값

촬영 중 사용자는 포즈와 타이밍에만 집중해야 한다.

### 4. 미리보기와 결과물 비율 일치

촬영 프리뷰의 비율과 실제 저장/합성 결과물의 비율은 반드시 같아야 한다.

### 5. 콜라보 모드는 잠금 강하게

콜라보 모드에서는 아래 변경을 제한한다.

- 촬영 후 프레임 변경 금지
- 배경색 변경 금지
- 필요한 경우 좌우 반전도 정책적으로 고정 검토

## 목표 사용자 흐름

기본 흐름:

1. `StartPage`
2. `ModePage`
3. `FramePage`
4. `PreparePage`
5. `ShootPage`
6. `SelectPage`
7. `EditPage`
8. `DownloadPage`

라우트 기준:

1. `/start`
2. `/mode`
3. `/frame`
4. `/prepare`
5. `/shoot`
6. `/select-photos`
7. `/edit-filter`
8. `/download/:id`

## 페이지별 책임

### `StartPage`

- 진입용 시작 화면
- 큰 시작 버튼만 제공
- 다음 이동: `/mode`

### `ModePage`

- `일반(A)` / `콜라보(B)` 선택
- 모드 선택 후 `/frame`

### `FramePage`

- 현재 선택된 모드에 맞는 프레임 목록만 표시
- 프레임 선택 후 `/prepare`
- 여기서 카메라/타이머 설정을 보여주지 않음

### `PreparePage`

- 카메라 선택
- 카메라 새로고침
- 타이머 설정
- 좌우 반전 설정
- 필요 시 레이아웃 선택
- 실제 촬영 비율과 같은 프리뷰
- 다음 이동: `/shoot`

### `ShootPage`

- 전체 화면 촬영 전용
- 카운트다운
- 즉시 촬영
- 촬영 진행 표시
- 완료 후 `/select-photos`

### `SelectPage`

- 최종 합성에 사용할 사진 선택
- 선택 순서 표시
- 선택 개수는 `고정 4장`이 아니라 `현재 슬롯 개수` 기준

### `EditPage`

- 필터 중심의 최종 보정
- 일반 모드는 최소 범위의 스타일 조정만 허용
- 콜라보 모드는 프레임 계열 편집 금지
- 완료 후 서버 업로드 및 다운로드 페이지 이동

### `DownloadPage`

- 최종 이미지/비디오 저장
- QR 코드
- 24시간 만료 안내

## 상태 기준

`CaptureContext`는 아래 상태를 기준으로 재정리한다.

- `mode`
- `selectedTemplate`
- `selectedLayoutId`
- `settings.deviceId`
- `settings.intervalSec`
- `frameStyle.mirror`
- `photos`
- `selectedPhotoUrls`
- `selectedFilterId`
- `timelapse`

## 상태 설계 원칙

### 파생값은 최대한 계산으로 처리

아래 값은 저장보다는 계산 우선으로 본다.

- 필요 촬영 장수
- 선택해야 할 사진 개수
- 프리뷰 비율
- 합성 레이아웃 프리셋

가능하면 아래 기준으로 파생한다.

- `selectedTemplate.slotsMetadata`
- `selectedLayoutId`

### 금지 사항

아래와 같은 중복 상태를 남기지 않는다.

- `selectedTemplate`와 별도로 같은 의미의 프레임 상태
- 레이아웃을 나타내는 값이 여러 이름으로 공존하는 상태
- 슬롯 개수와 사진 선택 개수를 각각 따로 저장하는 구조

## 레이아웃 기준

`layouts.ts`를 기준 모듈로 사용한다.

필수 연결 대상:

- `PreparePage`
- `ShootPage`
- `EditPage`
- `SelectPage`

화면마다 임의 비율 계산을 따로 만들지 않는다.

## 단계별 진입 가드

### `/mode`

- 로그인 상태만 필요

### `/frame`

- `mode` 필요
- 없으면 `/mode`

### `/prepare`

- `selectedTemplate` 필요
- 없으면 `/frame`

### `/shoot`

- `selectedTemplate`
- `settings.deviceId`
- 필요 시 `selectedLayoutId`
- 없으면 `/prepare`

### `/select-photos`

- `photos.length > 0`
- 없으면 `/shoot`

### `/edit-filter`

- 선택된 사진 수가 현재 필요 개수와 같아야 함
- 아니면 `/select-photos`

## 구현 순서

1. `CaptureContext` 정리
2. `App.tsx` 라우트 재구성
3. `StartPage`, `ModePage`, `FramePage`, `PreparePage` 추가
4. 기존 `SelectFramePage` 역할 분리 또는 제거
5. `ShootPage`를 촬영 전용으로 단순화
6. `SelectPage`를 슬롯 개수 기반으로 일반화
7. `EditPage` 책임 축소
8. 이동 가드 및 레거시 redirect 정리
9. QR 다운로드 포함 마지막 흐름 점검

## 검증 체크

구현 후 아래를 반드시 확인한다.

- 시작부터 다운로드까지 마우스/터치로 막힘 없이 진행되는지
- 각 화면에 선택 요소가 과도하게 섞여 있지 않은지
- 이전 단계 미완료 상태에서 다음 단계 URL 직접 진입 시 가드가 정상 동작하는지
- 촬영 프리뷰 비율과 합성 결과 비율이 일치하는지
- 사진 선택 개수가 현재 프레임 슬롯 수와 일치하는지
- 콜라보 모드에서 잠금이 풀리지 않는지
- 업로드 후 다운로드 페이지 진입이 정상인지
- QR 및 저장 버튼 동작이 정상인지

## 작업 기록 규칙

앞으로 실제 구현 작업을 시작하면 이 문서에 아래 항목을 계속 갱신한다.

- 현재 작업 단계
- 수정 완료한 파일
- 남은 문제
- 결정이 바뀐 사항

## 주석 작성 기준

나중에 코드를 다시 보면서 공부할 수 있도록, 핵심 흐름에는 한국어 주석을 함께 남긴다.

- 상태값은 `무엇을 저장하는지`보다 `왜 분리했는지`를 설명한다.
- 라우팅 가드는 `왜 이 화면으로 되돌리는지`를 설명한다.
- 촬영/합성 로직은 `결과물 비율`, `타임랩스`, `즉시 촬영`처럼 헷갈리기 쉬운 의도를 주석으로 남긴다.
- JSX 마크업 전체를 설명하는 과한 주석은 피하고, 구조가 갈리는 지점에만 단다.
- 이후 수정 시 코드만 바꾸지 말고, 의미가 달라지면 주석도 같이 갱신한다.

## 현재 결정

- 단계형 키오스크 흐름으로 리팩토링한다.
- `SelectFramePage`는 유지하지 않고 역할을 분리하는 방향을 우선 검토한다.
- 편집 화면은 `필터 중심`으로 줄인다.
- 프레임 선택은 앞 단계에서 끝내고, 촬영 후에는 다시 프레임을 바꾸지 않는 방향을 기본 정책으로 둔다.

## 현재 작업 기록

### 현재 작업 단계

- 2차 정리 완료
- 공통 다크 키오스크 테마 클래스를 정리하고 주요 화면에 재사용 형태로 적용했다.
- 프론트 빌드가 다시 통과하는 것까지 확인했다.
- 다운로드 페이지에 QR 코드, 링크 복사, 새 창 열기 동선을 추가하고 브라우저에서 표시까지 확인했다.
- 3차 보완 진행
- `/frame` 직접 진입 시 모드 선택을 건너뛰지 못하도록 `mode` 기본값을 `null`로 바꾸고 단계 가드를 문서 기준에 맞게 보강했다.
- `처음으로` 링크가 레거시 경로(`/select-frame`)로 남아 있던 화면을 `/start`로 정리했다.
- 백엔드 패키징이 깨지던 Gradle Wrapper 버전을 Spring Boot 3.3.1 호환 범위로 조정했다.
- Windows 한글 사용자 경로에서 Gradle Worker classpath가 깨지던 문제를 피하도록 `gradlew.bat` 기본 Gradle 홈 경로를 ASCII 경로로 보정했고, `./gradlew.bat build --no-daemon` 통과까지 확인했다.

### 현재 확인된 문제

- 시작부터 편집까지 새 흐름은 반영되었지만, 실제 브라우저에서의 세부 UX 점검은 아직 필요함
- QR 표시는 복구했지만, 실제 카메라/프레임 데이터가 있는 환경에서 시작부터 다운로드까지 일괄 점검은 추가로 필요함
- 기능상 빌드 오류는 없지만, 실제 기기에서 카메라 권한/다운로드 정책 차이는 추가 확인이 필요함
- 현재 브라우저 검증 시점에는 등록된 프레임이 없어 `/prepare` 이후 실동선 검증이 제한됨
- 백엔드 빌드는 다시 통과하지만, 실제 배포 환경에서 업로드/다운로드까지 포함한 통합 확인은 추가로 필요함

### 이번 작업 범위

1. `CaptureContext` 정리
2. 단계형 라우트 추가
3. `StartPage`, `ModePage`, `FramePage`, `PreparePage` 추가
4. `ShootPage`, `SelectPage`, `EditPage`를 새 상태 구조에 맞게 수정

### 수정 완료한 파일

- `frontend/src/state/capture/CaptureContext.tsx`
- `frontend/src/lib/layouts.ts`
- `frontend/src/App.tsx`
- `frontend/src/pages/StartPage.tsx`
- `frontend/src/pages/ModePage.tsx`
- `frontend/src/pages/FramePage.tsx`
- `frontend/src/pages/PreparePage.tsx`
- `frontend/src/pages/ShootPage.tsx`
- `frontend/src/pages/SelectPage.tsx`
- `frontend/src/pages/EditPage.tsx`
- `frontend/src/pages/SelectFramePage.tsx`
- `frontend/src/pages/SettingsPage.tsx`
- `frontend/src/index.css`
- `frontend/src/pages/LoginPage.tsx`
- `frontend/src/pages/RegisterPage.tsx`
- `frontend/src/pages/StorePage.tsx`
- `frontend/src/pages/AdminPage.tsx`
- `frontend/src/pages/DownloadPage.tsx`
- `backend/build.gradle`
- `backend/gradlew.bat`
- `frontend/package.json`
- `frontend/package-lock.json`
- `backend/gradle/wrapper/gradle-wrapper.properties`

### 남은 문제

- 실제 카메라 프리뷰와 합성 결과 비율이 모든 프레임에서 기대대로 맞는지 확인 필요
- 콜라보 모드 잠금 정책을 더 강하게 할지 추가 검토 필요
- 프레임 데이터가 있는 상태에서 시작부터 다운로드까지 전체 실사용 흐름 재점검 필요
- 공통 스타일은 정리됐지만, 실제 터치 디바이스에서 버튼 밀도와 가독성 점검은 추가로 필요
