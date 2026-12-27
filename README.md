# 전국 CCTV (Android APK)

전국 고속도로·국도와 **전국 시·도 시내 도로**의 실시간 CCTV 영상을 지도에서 골라 바로 볼 수 있는 안드로이드 앱입니다.
국가교통정보센터(ITS)·경기도교통정보센터(GITS)·서울 TOPIS·대구광역시와 **전국 17개 지자체 교통정보센터(인천·세종·광주·창원·여수·군산·거제·아산·부산·울산·청주·경주·구미·고양·당진·제천)·KBS 재난포털**에서 지금 보고 있는 지역의 카메라를 불러오고, 휴대폰이 카메라 영상 서버(HLS·MP4)에 직접 연결해 재생합니다. 모든 시내 소스는 키 없이 공개된 목록을 씁니다.

<img src="docs/icon-512.png" width="120" alt="전국 CCTV 앱 아이콘" />

## 바로 내려받기

- 최신 APK: <https://github.com/pillyeon/korea-cctv-apk/releases/latest/download/korea-cctv-v1.1.1.apk>
- v1.1.1 릴리스 페이지: <https://github.com/pillyeon/korea-cctv-apk/releases/tag/v1.1.1>
- v1.1.0 릴리스 페이지: <https://github.com/pillyeon/korea-cctv-apk/releases/tag/v1.1.0>
- v1.0.3 릴리스 페이지: <https://github.com/pillyeon/korea-cctv-apk/releases/tag/v1.0.3>
- v1.0.2 릴리스 페이지: <https://github.com/pillyeon/korea-cctv-apk/releases/tag/v1.0.2>
- v1.0.1 릴리스 페이지: <https://github.com/pillyeon/korea-cctv-apk/releases/tag/v1.0.1>
- v1.0.0 릴리스 페이지: <https://github.com/pillyeon/korea-cctv-apk/releases/tag/v1.0.0>

## 휴대폰에 설치하기

1. 휴대폰(안드로이드 7.0 이상)에서 위 APK 링크를 눌러 `korea-cctv-v1.1.1.apk` 파일을 내려받습니다.
2. 내려받은 파일을 열면 "출처를 알 수 없는 앱 설치" 안내가 나옵니다.
   - **설정 → 보안 → 출처를 알 수 없는 앱 설치**(또는 앱별 설치 권한)에서 Chrome(또는 파일 앱)의 설치 허용을 켜 주세요.
3. **설치**를 누르면 끝입니다. 홈 화면이나 앱 목록에 **전국 CCTV** 아이콘이 생깁니다.
4. "Play 프로텍트" 경고가 뜨면 **무시하고 설치**를 선택하면 됩니다(서명이 디버그 키로 되어 있어서 나오는 안내입니다).

## 주요 기능

- **하단 시트 올리기·내리기(v1.1.1)**: 목록 시트 맨 위의 **손잡이 막대**를 위아래로 끌면 지도와 목록 높이가 손가락을 따라 바뀌고, 손을 떼면 **접힘(손잡이+필터 줄만, 지도가 화면 대부분) · 기본 · 펼침(화면 약 72%, 목록을 길게 스크롤)** 3단계 중 가장 가까운 곳에 부드럽게 안착합니다. 손잡이를 가볍게 **탭**하면 기본↔접힘(펼침→기본)으로 전환됩니다.
- **현위치 버튼(v1.1.1)**: 지도 오른쪽 아래에 GPS 아이콘 + **"현위치"** 글자가 보이는 흰색 알약 버튼. 하단 시트 높이가 바뀌어도 항상 **시트 바로 위 오른쪽**에 따라다닙니다. 누르면 내 위치로 지도를 옮기고 주변 카메라를 가까운 순으로 불러옵니다. 위치 권한이 꺼져 있으면 `설정 → 앱 → 전국 CCTV → 권한 → 위치` 안내가 뜹니다.
- **필터 줄 잘림 수정(v1.1.1)**: 필터 칩을 살짝 줄이고 지역 버튼 문구를 기본 상태에선 **`지역 ▾`**로 짧게 바꿔, 360px·390px 화면에서도 **전체 · ●고속도로 · ●국도 · ●시내** 4칩과 `지역 ▾`·새로고침이 한 줄에 잘림 없이 들어갑니다(320px은 넘치면 가로 스크롤).
- **ITS 키 안내·진단 개선(v1.1.1)**: 고속도로·국도 목록이 키 거부/한도 초과로 실패하면 배너가 **`API 키가 거부됐어요`** / **`요청 한도가 초과됐어요`**를 구분해 보여 주고, **`키 설정`** 버튼으로 바로 설정 창을 엽니다. 기본 키(`test`)를 쓰는 중이면 무료 개인 키를 넣으라는 안내를 함께 보여 주며, **마지막 서버 응답 요약**(예: `HTTP 401 · 코드 4005 · 인증 오류 …` / `HTTP 200 · 코드 429 · 요청 한도 초과`)을 배너와 설정 창에 작게 표시합니다(키 값은 `***`로 가려 절대 표시하지 않음). 설정 창 상단 설명도 저장된 개인 키를 쓰는 중이면 **"지금은 저장된 개인 API 키를 쓰고 있어요."**로 바뀝니다.
- **지도에서 고르기**: Leaflet + OpenStreetMap 지도 위에 카메라 위치를 점으로 표시합니다.
  - <span>🟢</span> 고속도로(에메랄드) · <span>🟠</span> 국도(주황) · <span>🔵</span> 시내(파랑 — 경기도·서울·대구를 포함한 모든 지자체·재난 소스)
  - 지도를 옮기거나 확대·축소하면 현재 화면 기준으로 목록을 자동으로 다시 불러옵니다(0.4초 디바운스, 요청 범위는 최대 1.5°).
  - 소스마다 대략적 지역 범위가 있어 **화면 범위와 겹치는 소스만** 요청합니다(서울 목록 50페이지는 서울이 화면에 들어올 때만).
- **터치 지도 확대·축소(v1.0.3, v1.1.0에서 개선)**: 두 손가락으로 벌리거나 오므려 확대·축소(핀치), 지도를 **두 번 탭**하면 한 단계 확대, **두 번 탭한 뒤 손을 떼지 않고 아래로 끌면 확대·위로 밀면 축소**(탭-앤-드래그 줌)됩니다. 한 손가락 드래그로 지도 이동, 기존 +/− 버튼(누르기 쉽게 46px로 키움)·마우스 휠도 그대로 됩니다.
  - **v1.1.0 수정 — 확대·축소할 때 지도가 사라지던 문제**: 이제 손가락이 움직이는 동안에는 이미 받아 둔 지도 타일을 확대·축소해 보여 주고, 손을 뗄 때 한 번만 새 타일을 불러옵니다. (기존에는 움직일 때마다 타일을 모두 지우고 새로 받아 모바일에서 지도가 비어 보였습니다.)
- **필터 4그룹(v1.1.0)**: **전체 · 고속도로 · 국도 · 시내** — 시내 그룹은 모든 지자체 소스(경기도·서울·대구·인천·세종·광주·창원·여수·군산·거제·아산·부산·울산·청주·경주·구미·고양·당진·제천·KBS 재난)를 한꺼번에 보여 줍니다. 목록 항목에는 지역 라벨(예: `인천 · 320m`, 배지 `인천`)이 표시됩니다.
- **지역 선택(v1.1.0)**: 필터 칩 오른쪽 **지역 ▾**(기본 '전체 지역')을 누르면 권역별 지역 버튼이 나옵니다 — 수도권(경기도·서울·인천·고양·아산·세종) · 영남(부산·대구·울산·창원·거제·경주·구미) · 호남(광주·여수·군산) · 충청(청주·당진·제천) · 재난(KBS 재난). 하나 고르면 필터가 **시내**로 바뀌고 지도가 그 지역으로 이동하며 그 지역 카메라만 보여 줍니다. **전체 지역**으로 되돌릴 수 있습니다.
- **지역 버튼**: 🏙 시내도로(UTIC) ↗ · 📍 내 주변 · 일산 · 강화 · 서울 · 인천 · 세종 · 안산 · 속초 · 부산 · 울산 · 창원 · 대구 · 광주 · 제주 · ★ 즐겨찾기
- **전국 시·도 시내 CCTV 17곳 추가(v1.1.0)** — 모두 키 없이 공개된 지자체 교통정보 CCTV입니다.
  - **인천**(FITIC, 약 241대): `HTTPADDR`의 내부 주소(`http://61.40.94.13:1935`)를 `https://cctv.fitic.go.kr`로 바꿔 HLS 재생.
  - **세종**(스마트시티, 48대): 카메라를 열 때 안내 페이지에서 방송 번호(lbSeq)를 읽어 `/weblive/live/{lbSeq}/index.m3u8`로 재생.
  - **광주**(GJTIC, 124대): 도로별 묶음 목록을 합쳐 표시, `videoLink`의 `http`를 `https`로 바꿔 HLS 재생.
  - **창원**(UTIS, 143대): HTML 표(`<tr data-x data-y data-u title>`)에서 좌표·영상 주소를 읽어 HLS 재생.
  - **여수**(114대)·**당진**(6대)·**제천**(7대): 시 교통정보 목록(운용 중 `STTS=Y`만) → HLS 재생.
  - **군산**(69대): 한글 경로가 들어 있는 영상 주소를 자동 인코딩해 HLS 재생.
  - **거제**(64대): `cctvUrl` 그대로 HLS 재생(죽은 `gklink` 링크 제외).
  - **아산**(125대): 이름 끝 기관 괄호를 떼어 표시, `hlsAddr` HLS 재생.
  - **부산**(355대)·**울산**(237대): 목록의 `hlsAddr`/`addr` HLS 재생(비표준 포트 :8443·:7083 — 국내 통신망에서만 열림).
  - **청주**(81대)·**경주**(94대)·**구미**(87대): 시 교통정보 목록의 HTTP HLS 주소로 재생(청주 응답에 들어 있는 내부 RTSP 주소는 읽지도 저장하지도 않음).
  - **고양**(189대): `httpAddr`의 MP4 주소(`live{1,2}/video{n}.mp4?profile=low`)를 `<video>`로 직접 재생(실패하면 hls.js로 한 번 더 시도). 내부 IP 주소는 제외.
  - **KBS 재난**(44대, 전국): 목록의 `url`에서 서명된 m3u8 주소를 매번 새로 받아 hls.js로 재생(토큰 만료 대응).
  - 경기도·서울·대구(v1.0.3)는 그대로입니다: 경기도 GITS는 안내 창의 MP4 주소, 서울 TOPIS는 50페이지 목록(서울 중심일 때만, 10분 캐시)과 HLS, 대구는 교통정보 카메라 HLS.
  - 경기도·서울·세종·KBS 는 카메라를 열 때마다 영상 주소를 새로 받고, ↻ 다시 연결도 새 주소로 다시 받습니다.
- **시내 도로(UTIC) 지도(v1.0.2)**: 여전히 다른 지역 도심 교차로·작은 도로 영상은 지역 버튼 줄 맨 앞의 **🏙 시내도로(UTIC) ↗** 를 누르면 외부 브라우저로 도시교통정보센터(UTIC) CCTV 지도(<https://www.utic.go.kr/map/map.do?menu=cctv>)가 열립니다.
- **검색·새로고침**: 🔍 검색(불러온 카메라를 이름으로 찾기), ↻ 새로고침(모든 소스 캐시를 비우고 다시 불러오기)
- **실시간 재생**: 카메라를 누르면 hls.js(없으면 브라우저 기본 HLS 재생)로 영상이 바로 재생됩니다. 경기도·고양의 MP4 주소는 `<video>`로 직접 재생합니다.
  - 버튼: **☆ 즐겨찾기** · **↻ 다시 연결** · **지도 위치** · **외부 앱에서 열기**
  - 영상 주소가 만료되어 401/403/404가 오면 그 카메라의 주소를 새로 받아 한 번 자동 재연결합니다.
  - 목록이 아주 많으면 가까운 300대만 표시하고 "지도를 확대하면 더 많이 볼 수 있어요" 안내를 보여 줍니다. 지도 마커는 모두 표시합니다.
- **API 키 설정(⚙️)**: ITS 전용입니다. 기본은 공개 기본 키(`test`). 기본 키가 붙잡히거나 인증 오류가 나면 ITS에서 무료로 발급받은 개인 키를 붙여넣어 저장할 수 있습니다(이 기기의 `localStorage`에만 보관). 시내 소스(경기도·서울·대구·전국 시·도·KBS)는 키 없이 공개 소스입니다.
- **응답 형식 대응(v1.0.1)**: ITS가 JSON뿐 아니라 XML(`<response><data>…`)·UTF-8 BOM·JSONP·HTML을 돌려주어도 읽어 냅니다. 그래도 해석할 수 없으면 `예상과 다른 응답 (HTTP 200): …`처럼 서버 응답 앞부분을 오류 카드에 보여 주고, 본문에 `인증키`·`4005`·`한도`·`limit` 같은 문구가 있으면 ⚙️ API 키 안내로 바로 연결합니다.
- **장애 대비**: 지도(Leaflet CDN)를 불러오지 못하면 **목록 전용 화면**으로 바뀌고, 목록·영상 오류는 한국어 안내와 다시 시도 버튼을 보여 줍니다. 한 소스가 실패해도 나머지 소스 목록은 그대로 보이며, 여러 소스가 동시에 실패하면 "일부 지역 목록을 불러오지 못했어요 (인천 외 2곳)"처럼 토스트를 한 번만 띄웁니다.
- **뒤로 가기**: 재생 창 → 지역 선택 창 → 설정 창 → 검색창 순으로 먼저 닫고, 다 닫혀 있을 때만 앱을 종료합니다.

## 데이터와 동작

- 카메라 목록: 국가교통정보센터(ITS) 오픈API `https://openapi.its.go.kr:9443/cctvInfo`
  - `apiKey={키}&type={ex|its}&cctvType=1&minX=..&maxX=..&minY=..&maxY=..&getType=json`
  - `ex` 고속도로 / `its` 국도. **전체**를 고르면 모든 소스를 동시에 요청해 합칩니다.
  - 개인 키 무료 발급: <https://www.its.go.kr/opendata/opendataList?service=cctv>
- 경기도(GITS): 목록 `https://gits.gg.go.kr/web/map/webLoadCCTVData.do`(`id/이름/경도/위도/…` 레코드를 `@`로 구분) · 영상 안내 창 `https://gits.gg.go.kr/web/popup/webCctvPopup.do?cctvId={id}`의 `<video src="https://gitsview.gg.go.kr/…">`(MP4)
- 서울(TOPIS): 목록 `POST https://topis.seoul.go.kr/map/cctv/selectCctvList.do`(`pageIndex=1..50&pageSize=5`) — 지도 중심이 서울(위도 37.42~37.72, 경도 126.78~127.20) 안이거나 많이 축소해(zoom≤9) 서울과 겹칠 때만 요청, 10분 메모리 캐시 · 영상 `GET https://topis.seoul.go.kr/map/selectCctvInfo.do?camId={id}`의 `hlsUrl`(HLS)
- 대구: 목록 `GET https://car.daegu.go.kr/map/ajax/getCCTVList/?fac_typ_cd=04`(교통 카메라 `facTypCd=04`·`useYn=Y`만, 10분 메모리 캐시) · 영상 `https://carcctv.daegu.go.kr/live{1..4}/_definst_/ch{채널}.stream/playlist.m3u8`(HLS)
- 전국 시·도 (v1.1.0, 모두 키 없음 · 10분 메모리 캐시, KBS 목록은 1분):
  | 지역 | 목록 요청 | 영상 |
  | --- | --- | --- |
  | 인천 | `POST https://www.fitic.go.kr/gis/selectListData.do` (`type=cctv&keyword=`, 응답 JSON 문자열을 한 번 더 파싱) | `HTTPADDR`의 `http://61.40.94.13:1935` → `https://cctv.fitic.go.kr` |
  | 세종 | `POST https://smart.sejong.go.kr/sjn/map/com/cctv` (헤더 `sjn-request-verb: find`, `{"poiCode":"CT0001"}`) | 재생 시 `cctvPctrUrl` 페이지의 `lbSeq` → `https://smart.sejong.go.kr/weblive/live/{lbSeq}/index.m3u8` |
  | 광주 | `GET https://www.gjtic.go.kr/cctvList` (`sectGroups` 평탄화) | `videoLink`에서 `http:`→`https:` |
  | 창원 | `GET https://utis.changwon.go.kr/video/cctv` (HTML `<tr data-x data-y data-u title>`) | `data-u` 그대로 |
  | 여수 | `POST https://its.yeosu.go.kr/traffic/getCctvList` (`keyword=`) | `HTTPADDR` 그대로 |
  | 군산 | `POST https://its.gunsan.go.kr/gunsan-hp-api/v1/traffic-info/cctv` (`{}`) | `streamingAddress`(한글 경로 인코딩) |
  | 거제 | `GET https://its.geoje.go.kr/trafficinfo/cctvList.do` | `cctvUrl` 그대로(`gklink` 제외) |
  | 아산 | `GET https://its.asan.go.kr/api/cctv/list.do` | `hlsAddr` 그대로 |
  | 부산 | `GET https://its.busan.go.kr/api-n/v1/bsits/user/cctvs` | `hlsAddr` 그대로(:8443) |
  | 울산 | `POST https://its.ulsan.kr/mpng/getList.json` (JSON-RPC 형태) | `addr` 그대로(:7083) |
  | 청주 | `POST http://www.cjits.go.kr/traf/selectMainCCTVList.do` (`cctv_name=`) | `STRM_HTTP_ADDR`(:1935) — 내부 RTSP 주소는 읽지 않음 |
  | 경주 | `POST https://its.gyeongju.go.kr/selectTbCctvCtlr.do` (`lang=ko`, `STTS=Y`만) | `HTTPADDR`(:1935) |
  | 구미 | `POST https://its.gumi.go.kr/common/getCctvCtlr.do` | `strm_http_addr`(:9443) |
  | 고양 | `GET https://its.goyang.go.kr/api/traffic/cctvs` | `httpAddr` = `live{1,2}/video{n}.mp4?profile=low`(MP4 직접 재생 → 실패 시 hls.js) |
  | 당진 | `POST https://its.dangjin.go.kr/traffic/getCctvList` (`keyword=`) | `HTTPADDR`(:4443) |
  | 제천 | `POST https://its.jecheon.go.kr/traffic/getCctvList.do` (`keyword=`) | `HTTPADDR`(:8080) |
  | KBS 재난 | `POST https://d.kbs.co.kr/special/cctv/list` (`area=&disaster=8`, `available!=N`) | 재생 시 목록을 다시 받아 행의 `url` GET → 본문의 서명된 m3u8 주소 |
- 영상은 국가교통정보센터·지자체가 제공하는 실시간 스트림입니다. ITS 영상은 보통 `http://cctvsec.ktict.co.kr/...`(HTTP), 청주는 `http://211.236.64.77:1935/...`(HTTP) 주소로 제공되어 앱이 HTTP 통신(`usesCleartextTraffic`)과 혼합 콘텐츠를 허용합니다.
- 목록 요청은 WebView의 CORS 제약을 피하도록 앱 안의 네이티브 브리지로 보냅니다. v1.1.0에서 **`httpRequestAsync(requestId, method, url, body, contentType, referer, extraHeadersJson)`** 하나로 일반화해 GET/POST·Content-Type·Referer·임의 헤더(예: 세종 `sjn-request-verb: find`, 광주 `Accept: application/json`)를 보낼 수 있고, 예전 `httpGetAsync`/`httpPostAsync`도 그대로 둡니다. 브리지가 허용하는 주소는 다음과 **같은 호스트 안의 리다이렉트만** 따라가며, 브리지가 없거나 실패하면 페이지 `fetch`로 다시 시도합니다.
  - 허용: `openapi.its.go.kr:9443` · `gits.gg.go.kr` · `topis.seoul.go.kr` · `car.daegu.go.kr` · `www.fitic.go.kr` · `cctv.fitic.go.kr` · `smart.sejong.go.kr` · `www.gjtic.go.kr` · `utis.changwon.go.kr` · `its.yeosu.go.kr` · `its.gunsan.go.kr` · `its.geoje.go.kr` · `its.asan.go.kr` · `its.busan.go.kr` · `its.ulsan.kr` · `http://www.cjits.go.kr` · `its.gyeongju.go.kr` · `its.gumi.go.kr` · `its.goyang.go.kr` · `its.dangjin.go.kr` · `its.jecheon.go.kr` · `d.kbs.co.kr` · `kbsapi.loomex.net`
- 영상은 수 초~수십 초 지연될 수 있습니다. **운전 중에는 시청하지 마세요.**

## 권한

| 권한 | 쓰는 곳 |
| --- | --- |
| `INTERNET` | ITS·지자체·KBS 목록, 지도 타일, 실시간 영상 |
| `ACCESS_FINE_LOCATION` · `ACCESS_COARSE_LOCATION` | 📍 내 주변 버튼이나 지도 오른쪽의 **현위치** 버튼을 눌렀을 때만 요청합니다. 거부해도 다른 기능은 그대로 쓸 수 있습니다. |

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
| 버전 | 1.1.1 (versionCode 6) |
| 최소 Android | 7.0 (API 24) |
| 대상 Android | 15 (API 35) |
| 빌드 도구 | AGP 8.7.3 · Gradle 8.9 · JDK 17 · compileSdk 35 |

## 프로젝트 구조

```
app/src/main/
  AndroidManifest.xml
  java/com/pillyeon/koreacctv/MainActivity.java   # WebView 한 장 + 위치 권한·외부 링크·뒤로 가기·목록 API HTTP 브리지(일반화)
  assets/index.html                              # 지도·목록·재생 화면 (Leaflet·hls.js는 CDN에서 불러옴)
  res/mipmap-*/ic_launcher.png (+ ic_launcher_foreground.png)  # 파란 그라데이션 + 흰 카메라 + 빨간 LIVE 점 아이콘
  res/drawable/ic_launcher_background.xml        # 어댑티브 아이콘 배경 그라데이션
  res/mipmap-anydpi-v26/ic_launcher.xml          # 어댑티브 아이콘
tools/make_icons.py                              # 런처 아이콘 생성 스크립트 (Pillow)
docs/icon-512.png                                # 앱 아이콘 미리보기
```
