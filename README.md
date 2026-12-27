# 전국 CCTV (Android APK)

전국 고속도로·국도와 경기도·서울·대구의 **실시간 CCTV 영상**을 지도에서 골라 바로 볼 수 있는 안드로이드 앱입니다.
국가교통정보센터(ITS)·경기도교통정보센터(GITS)·서울 TOPIS·대구광역시에서 지금 보고 있는 지역의 카메라를 불러오고, 휴대폰이 카메라 영상 서버(HLS·MP4)에 직접 연결해 재생합니다.

<img src="docs/icon-512.png" width="120" alt="전국 CCTV 앱 아이콘" />

## 바로 내려받기

- 최신 APK: <https://github.com/pillyeon/korea-cctv-apk/releases/latest/download/korea-cctv-v1.0.3.apk>
- v1.0.3 릴리스 페이지: <https://github.com/pillyeon/korea-cctv-apk/releases/tag/v1.0.3>
- v1.0.2 릴리스 페이지: <https://github.com/pillyeon/korea-cctv-apk/releases/tag/v1.0.2>
- v1.0.1 릴리스 페이지: <https://github.com/pillyeon/korea-cctv-apk/releases/tag/v1.0.1>
- v1.0.0 릴리스 페이지: <https://github.com/pillyeon/korea-cctv-apk/releases/tag/v1.0.0>

## 휴대폰에 설치하기

1. 휴대폰(안드로이드 7.0 이상)에서 위 APK 링크를 눌러 `korea-cctv-v1.0.3.apk` 파일을 내려받습니다.
2. 내려받은 파일을 열면 "출처를 알 수 없는 앱 설치" 안내가 나옵니다.
   - **설정 → 보안 → 출처를 알 수 없는 앱 설치**(또는 앱별 설치 권한)에서 Chrome(또는 파일 앱)의 설치 허용을 켜 주세요.
3. **설치**를 누르면 끝입니다. 홈 화면이나 앱 목록에 **전국 CCTV** 아이콘이 생깁니다.
4. "Play 프로텍트" 경고가 뜨면 **무시하고 설치**를 선택하면 됩니다(서명이 디버그 키로 되어 있어서 나오는 안내입니다).

## 주요 기능

- **지도에서 고르기**: Leaflet + OpenStreetMap 지도 위에 카메라 위치를 점으로 표시합니다.
  - <span>🟢</span> 고속도로(에메랄드) · <span>🟠</span> 국도(주황) · <span>🔵</span> 경기도(파랑) · <span>🟣</span> 서울(보라) · <span>🔴</span> 대구(분홍)
  - 지도를 옮기거나 확대·축소하면 현재 화면 기준으로 목록을 자동으로 다시 불러옵니다(0.4초 디바운스, 요청 범위는 최대 1.5°).
- **터치 지도 확대·축소(v1.0.3)**: 두 손가락으로 벌리거나 오므려 확대·축소(핀치), 지도를 **두 번 탭**하면 한 단계 확대, **두 번 탭한 뒤 손을 떼지 않고 아래로 끌면 확대·위로 밀면 축소**(탭-앤-드래그 줌)됩니다. 한 손가락 드래그로 지도 이동, 기존 +/− 버튼(누르기 쉽게 46px로 키움)·마우스 휠도 그대로 됩니다.
- **지역 버튼**: 🏙 시내도로(UTIC) ↗ · 📍 내 주변 · 일산 · 강화 · 서울 · 안산 · 속초 · 부산 · 대구 · 제주 · ★ 즐겨찾기
- **경기도·서울·대구 시내 CCTV(v1.0.3)**: 키 없이 공개된 지자체 교통정보 CCTV를 앱에 통합했습니다.
  - 🟦 **경기도**(경기도교통정보센터 GITS): 지도에 보이는 경기도 전역 카메라. 영상은 안내 창에서 읽은 MP4 주소를 `<video>`로 바로 재생(실패하면 hls.js로 한 번 더 시도).
  - 🟪 **서울**(서울 TOPIS): 지도 중심이 서울 안에 있을 때만 서울 시내 카메라 목록(50페이지)을 불러와 10분 동안 캐시합니다. 영상은 HLS(hls.js).
  - 🟥 **대구**(대구광역시): 교통정보 카메라(사용 중인 04 교통 카메라만). 영상은 HLS(hls.js).
  - 경기도·서울은 카메라를 열 때마다 영상 주소를 새로 받아 만료된 토큰을 피하고, ↻ 다시 연결도 새 주소로 다시 받습니다.
- **시내 도로(UTIC) 지도(v1.0.2)**: 고속도로·국도·경기도·서울·대구에는 없는 다른 지역 도심 교차로·작은 도로 영상은 지역 버튼 줄 맨 앞의 **🏙 시내도로(UTIC) ↗** 를 누르면 외부 브라우저로 도시교통정보센터(UTIC) CCTV 지도(<https://www.utic.go.kr/map/map.do?menu=cctv>)가 열립니다. (앱 목록과는 별도로 UTIC 지도 안에서 확인)
- **필터·검색**: 전체 / 고속도로 / 국도 / 경기도 / 서울 / 대구(가로로 밀어 고르는 세그먼트), 🔍 검색(불러온 카메라를 이름으로 찾기), ↻ 새로고침
- **실시간 재생**: 카메라를 누르면 hls.js(없으면 브라우저 기본 HLS 재생)로 영상이 바로 재생됩니다. 경기도 GITS의 MP4 주소는 `<video>`로 직접 재생합니다.
  - 버튼: **☆ 즐겨찾기** · **↻ 다시 연결** · **지도 위치** · **외부 앱에서 열기**
  - 영상 주소가 만료되어 401/403/404가 오면 그 카메라의 주소를 새로 받아 한 번 자동 재연결합니다.
- **API 키 설정(⚙️)**: ITS 전용입니다. 기본은 공개 기본 키(`test`). 기본 키가 붙잡히거나 인증 오류가 나면 ITS에서 무료로 발급받은 개인 키를 붙여넣어 저장할 수 있습니다(이 기기의 `localStorage`에만 보관). 경기도·서울·대구는 키 없이 공개 소스입니다.
- **응답 형식 대응(v1.0.1)**: ITS가 JSON뿐 아니라 XML(`<response><data>…`)·UTF-8 BOM·JSONP·HTML을 돌려주어도 읽어 냅니다. 그래도 해석할 수 없으면 `예상과 다른 응답 (HTTP 200): …`처럼 서버 응답 앞부분을 오류 카드에 보여 주고, 본문에 `인증키`·`4005`·`한도`·`limit` 같은 문구가 있으면 ⚙️ API 키 안내로 바로 연결합니다.
- **장애 대비**: 지도(Leaflet CDN)를 불러오지 못하면 **목록 전용 화면**으로 바뀌고, 목록·영상 오류는 한국어 안내와 다시 시도 버튼을 보여 줍니다. 한 소스가 실패해도 나머지 소스 목록은 그대로 보입니다.
- **뒤로 가기**: 재생 창 → 설정 창 → 검색창 순으로 먼저 닫고, 다 닫혀 있을 때만 앱을 종료합니다.

## 데이터와 동작

- 카메라 목록: 국가교통정보센터(ITS) 오픈API `https://openapi.its.go.kr:9443/cctvInfo`
  - `apiKey={키}&type={ex|its}&cctvType=1&minX=..&maxX=..&minY=..&maxY=..&getType=json`
  - `ex` 고속도로 / `its` 국도. **전체**를 고르면 모든 소스를 동시에 요청해 합칩니다.
  - 개인 키 무료 발급: <https://www.its.go.kr/opendata/opendataList?service=cctv>
- 경기도(GITS): 목록 `https://gits.gg.go.kr/web/map/webLoadCCTVData.do`(`id/이름/경도/위도/…` 레코드를 `@`로 구분, 3,600여 대) · 영상 안내 창 `https://gits.gg.go.kr/web/popup/webCctvPopup.do?cctvId={id}`의 `<video src="https://gitsview.gg.go.kr/…">`(MP4)
- 서울(TOPIS): 목록 `POST https://topis.seoul.go.kr/map/cctv/selectCctvList.do`(`pageIndex=1..50&pageSize=5`) — 지도 중심이 서울(위도 37.42~37.72, 경도 126.78~127.20) 안일 때만 요청, 10분 메모리 캐시 · 영상 `GET https://topis.seoul.go.kr/map/selectCctvInfo.do?camId={id}`의 `hlsUrl`(HLS)
- 대구: 목록 `GET https://car.daegu.go.kr/map/ajax/getCCTVList/?fac_typ_cd=04`(교통 카메라 `facTypCd=04`·`useYn=Y`만, 10분 메모리 캐시) · 영상 `https://carcctv.daegu.go.kr/live{1..4}/_definst_/ch{채널}.stream/playlist.m3u8`(HLS)
- 영상은 국가교통정보센터·지자체가 제공하는 실시간 스트림입니다. ITS 영상은 보통 `http://cctvsec.ktict.co.kr/...`(HTTP) 주소로 제공되어 앱이 HTTP 통신(`usesCleartextTraffic`)과 혼합 콘텐츠를 허용합니다.
- 목록 요청은 WebView의 CORS 제약을 피하도록 앱 안의 네이티브 브리지로 보내고(허용 주소: `openapi.its.go.kr:9443`, `gits.gg.go.kr`, `topis.seoul.go.kr`, `car.daegu.go.kr`만 — GET `httpGetAsync` · POST `httpPostAsync`), 브리지가 없거나 실패하면 페이지 `fetch`로 다시 시도합니다.
- 영상은 수 초~수십 초 지연될 수 있습니다. **운전 중에는 시청하지 마세요.**

## 권한

| 권한 | 쓰는 곳 |
| --- | --- |
| `INTERNET` | ITS·경기도·서울·대구 목록·지도 타일·실시간 영상 |
| `ACCESS_FINE_LOCATION` · `ACCESS_COARSE_LOCATION` | 📍 내 주변을 눌렀을 때만 요청합니다. 거부해도 다른 기능은 그대로 쓸 수 있습니다. |

## 직접 빌드하기

외부 라이브러리 없이 안드로이드 기본 `Activity` + `WebView`만 씁니다. (화면의 지도·재생 스크립트는 Leaflet 1.9.4, hls.js 1.5.17 CDN)

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk   # platforms;android-35, build-tools;35.0.0 필요
gradle :app:assembleDebug --offline --no-daemon
# 결과: app/build/outputs/apk/debug/app-debug.apk (디버그 키 v2 서명)
```

| 항목 | 값 |
| --- | --- |
| 애플리케이션 ID | `com.pillyeon.koreacctv` |
| 버전 | 1.0.3 (versionCode 4) |
| 최소 Android | 7.0 (API 24) |
| 대상 Android | 15 (API 35) |
| 빌드 도구 | AGP 8.7.3 · Gradle 8.9 · JDK 17 · compileSdk 35 |

## 프로젝트 구조

```
app/src/main/
  AndroidManifest.xml
  java/com/pillyeon/koreacctv/MainActivity.java   # WebView 한 장 + 위치 권한·외부 링크·뒤로 가기·목록 API GET/POST 브리지
  assets/index.html                              # 지도·목록·재생 화면 (Leaflet·hls.js는 CDN에서 불러옴)
  res/mipmap-*/ic_launcher.png (+ ic_launcher_foreground.png)  # 파란 그라데이션 + 흰 카메라 + 빨간 LIVE 점 아이콘
  res/drawable/ic_launcher_background.xml        # 어댑티브 아이콘 배경 그라데이션
  res/mipmap-anydpi-v26/ic_launcher.xml          # 어댑티브 아이콘
tools/make_icons.py                              # 런처 아이콘 생성 스크립트 (Pillow)
docs/icon-512.png                                # 앱 아이콘 미리보기
```
