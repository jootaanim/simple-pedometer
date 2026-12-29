# 초간단만보기 (Simple Pedometer)

로그인·전면광고 없이 **하루 걸음 수를 큰 숫자와 원형 목표 링으로** 보여 주는 무료 안드로이드 만보기입니다.
GPS 를 쓰지 않고 기기 내장 걸음 센서(TYPE_STEP_COUNTER)만 사용해 배터리를 아끼고, 센서가 없는 기기는 가속도계 리듬 필터로 걸음을 셉니다.

- 패키지명: `com.jootaanim.pedometer`
- 버전: `1.0.0` (versionCode 1)
- 최소 지원: Android 8.0 (API 26) / targetSdk 36
- 언어: 한국어·영어·일본어·중국어 번체·스페인어·포르투갈어(브라질)·독일어·프랑스어·인도네시아어·베트남어 (10개 언어 + 영어 폴백)
- 광고: 하단 **Google AdMob 배너** (릴리스 앱 ID `ca-app-pub-4656291081553950~5422070105` · `banner_main` `ca-app-pub-4656291081553950/6160436707` / 디버그 빌드는 Google 공식 테스트 ID)
- **광고 제거 인앱 결제**: 설정 맨 위의 **광고 제거** 카드에서 1회성 비소모성 상품 `remove_ads`(기본 표시가 ₩2,900, Play 연결 시 `formattedPrice` 실시간 사용)를 Google Play Billing(`billing-ktx:8.3.0`)으로 구매합니다. **구매 복원** 버튼과 앱 시작·복귀 시 `queryPurchasesAsync(INAPP)` 자동 복원을 지원하며, 승인되지 않은 구매는 `acknowledgePurchase`로 즉시 승인합니다. 구매가 확인되면 하단 배너 슬롯을 즉시 숨기고(높이 0) 기존 `AdView`를 `destroy`하며 재로드를 막고(`SharedPreferences("billing_prefs")` 캐시로 오프라인·재시작 뒤에도 유지), **`광고 제거 완료 ✓`** 배지를 보여 줍니다. 환불·취소로 구매 내역이 사라진 것이 확인되면 광고를 다시 표시합니다. 결제 UI 는 `res/values/bools.xml` 의 `billing_enabled`(스토어용 `true`, 광고 없는 개인용 빌드는 `false`)로 분리합니다.
- 저장: 날짜별 걸음 수와 설정은 **기기 내부(SharedPreferences)에만 저장** — 계정·로그인·서버 없음
- 권한: `ACTIVITY_RECOGNITION`(Android 10+ 런타임) · `POST_NOTIFICATIONS`(Android 13+ 런타임) · `FOREGROUND_SERVICE`/`FOREGROUND_SERVICE_HEALTH` · `RECEIVE_BOOT_COMPLETED` · AdMob 용 `INTERNET`/`ACCESS_NETWORK_STATE`/`AD_ID` · `com.android.vending.BILLING`. **위치 권한·GPS 미사용**.

## 주요 기능

### 1) 오늘 탭 (`TodayScreen.kt`)
- **원형 목표 링**(`GoalRingView`): 트랙 원 위에 달성률만큼 진행 호(코랄 → 목표 달성 시 민트), 가운데 큰 걸음 수·걸음 단위·달성률 칩
- 목표 요약: “목표까지 N걸음 남았어요” / 달성 시 “오늘 목표 N걸음을 채웠어요!” + `🎉 목표 달성` 배지
- **거리(km) · 칼로리(kcal) · 걷기 시간** 자동 계산(보폭·체중 설정 반영, 참고용 추정치 고지)
- 측정 상태 칩: 측정 중(GPS 없이 배터리 절약) · 가속도계 리듬 필터 · 권한 대기 · 센서 없음
- 신체 활동 권한이 없으면 안내 카드(`권한 허용` / `설정에서 허용`)

### 2) 걸음 측정 (`StepFilter.kt`, `PedometerSensor.kt`)
- **TYPE_STEP_COUNTER 우선**: 부팅 후 누적 원시 값을 `StepCounterTracker` 로 오늘 걸음 수로 환산 — 그날 첫 값은 기준값(baseline)으로 잡아 자정에 0부터 다시 세고, 같은 날 증가분만 더하며, 재부팅으로 값이 줄면 기존 오늘 기록에 이어 더합니다. 앱이 꺼져 있던 동안 걸은 양도 다시 열면 그대로 반영됩니다.
- **가속도계 리듬 필터 폴백**(`AccelerometerStepDetector`): 저역통과 중력 성분을 뺀 동적 성분의 봉우리를 감지하고, 봉우리 간격 250ms 미만(흔들기) · 1200ms 초과(완만한 차량 흔들림) · 진폭 9 m/s² 초과(과도한 흔들기)는 리듬을 끊어 세지 않습니다. 유효한 간격이 2번 연속 이어져 리듬이 확립된 뒤부터 1봉우리 = 1걸음으로 셉니다. 민감도 3단계(낮음 2.0 / 보통 1.2 / 높음 0.8 m/s²).
- **포그라운드 서비스**(`PedometerService`): 설정에서 “포그라운드 알림으로 계속 측정”을 켜면 `health` 타입 포그라운드 서비스로 센서를 들으며, 중요도 LOW 상태 알림에 오늘 걸음 수·목표 달성률을 표시합니다. 끄면 서비스는 멈추고 센서는 그대로 동작합니다.
- 부팅 후 `BootReceiver` 가 위젯을 갱신하고, 포그라운드 측정을 켜 둔 사용자는 서비스를 다시 시작합니다.

### 3) 기록 탭 (`HistoryScreen.kt`, `HistoryChartView.kt`)
- 기간 선택 **일별(최근 7일) · 주별(최근 8주, 월요일 시작) · 월별(최근 6개월)**
- 막대 그래프: 현재 기간 강조 + 값 표시, 목표를 넘긴 기간은 진한 색, 점선은 일일 목표선
- 요약 카드: 기간 합계 · 평균 · 최고
- **일일 목표 설정**(`변경` → 3,000/5,000/8,000/10,000/12,000/15,000/20,000걸음)
- **목표 달성 배지 6종**: 첫 걸음 · 첫 목표 달성 · 3일 연속 · 7일 연속 · 7일 기록 · 누적 10만 걸음 + 총 달성 일수·연속 달성 일수

### 4) 설정 탭 (`SettingsScreen.kt`)
- **광고 제거(인앱 결제)** 카드: 제목·안내·`광고 제거 · ₩2,900` 버튼·`구매 복원` 버튼·Google Play 결제 안내·상태 문구, 구매 후 `광고 제거 완료 ✓` 배지
- 측정: 포그라운드 알림 스위치, 걸음 민감도(낮음·보통·높음)
- 목표 · 신체: 일일 목표, 보폭(55~85 cm), 체중(45~90 kg)
- 화면: 앱 언어(시스템 + 10개 언어), 테마(시스템·라이트·다크)
- 데이터: **CSV 내보내기(무료)** — Android 10+ `Downloads/Pedometer/pedometer-YYYY-MM-DD.csv` (MediaStore), 그 외 앱 전용 exports 폴더
- 정보: `문의하기 · 앱 정보`(운영자 `psdus`, `psdus0331@gmail.com` 메일 열기/복사, 문의 페이지·개인정보처리방침 링크) — 헤더 우측 ⓘ 로 어디서나 열림
- 고지: 기기 내 저장 · Google AdMob 배너

### 5) 홈 화면 위젯 (`PedometerWidgetProvider.kt`)
- 4×1 위젯(`widget_pedometer.xml`): 오늘 걸음 수(큰 숫자) · 목표 요약/달성 문구 · 목표 진행 막대, 누르면 앱 열기
- 걸음이 늘 때(Activity·서비스), 설정 변경, 날짜 리셋, 부팅 후 갱신

## 화면·레이아웃 구조 (광고 비겹침 3단)
```
root_column (세로 LinearLayout)
├─ page_host   (weight = 1, FrameLayout)   ← 헤더 + 현재 탭 화면
├─ banner_slot (wrap, 기본 GONE)            ← AdMob 적응형 배너. 로드 성공 시에만 VISIBLE, 실패 시 GONE
└─ tab_bar     (56dp, 고정)                 ← 오늘 / 기록 / 설정
```
배너가 떠 있으면 본문이 그만큼 줄어들고, 닫혀 있으면(GONE) 높이 0이라 빈 공간이 없습니다. 어떤 상태에서도 배너·탭바가 본문을 가리지 않습니다(테스트로 단언).

## 소스 구조
```
app/src/main/java/com/jootaanim/pedometer/
  MainActivity.kt          진입 Activity, 3단 레이아웃, 3탭, 권한·센서, 설정 다이얼로그, 언어·테마, AdMob
  TodayScreen.kt           오늘 탭(목표 링 카드·통계·권한 카드)
  HistoryScreen.kt         기록 탭(기간 선택·그래프·요약·목표 설정·배지) + HistoryData
  SettingsScreen.kt        설정 탭(광고 제거 카드·측정·목표·화면·CSV·정보) + 문의하기 다이얼로그
  GoalRingView.kt          원형 목표 달성 링 커스텀 뷰
  HistoryChartView.kt      일/주/월 막대 그래프 커스텀 뷰
  PedometerMath.kt         거리·칼로리·걷기 시간·달성률·연속 달성·주/월 집계·배지
  StepStore.kt             날짜별 걸음 수·설정·센서 기준값 로컬 저장
  StepFilter.kt            StepCounterTracker · AccelerometerStepDetector(리듬 필터)
  PedometerSensor.kt       센서 선택(TYPE_STEP_COUNTER → 가속도계) · SensorEventListener
  PedometerService.kt      포그라운드 걸음 측정 서비스 + 알림
  PedometerWidgetProvider.kt  홈 화면 위젯(4×1)
  BootReceiver.kt          부팅 후 위젯 갱신·측정 재시작
  CsvExporter.kt           CSV 생성·내보내기(MediaStore / 앱 전용 폴더)
  BillingManager.kt        Google Play Billing 8.3.0 — remove_ads 결제·복원·승인
  AdFreeStore.kt           광고 제거 상태 로컬 캐시
  Ui.kt                    공통 UI 헬퍼(카드·버튼·타입·플로우 레이아웃)
tools/
  gen_strings.py           문자열 리소스 10개 언어 생성기 (실제 AdMob·URL·버전 고정값 포함)
  gen_assets.py            런처 어댑티브 아이콘·스토어 512 아이콘 생성
  gen_feature.py           피처 그래픽(1024×500) 생성
  playstore_listings_10lang.py  Play 스토어 문구 10개 언어 생성기
docs/                      GitHub Pages — index · contact · privacy-policy · icon-512
```

## 빌드 · 테스트
```bash
# 로컬(서명 키 주입)
RELEASE_SIGNING_PROPERTIES=/path/to/keystore.properties ./gradlew assembleRelease bundleRelease
# 테스트 (Robolectric API 35, debug + release 변형)
./gradlew testDebugUnitTest testReleaseUnitTest
```
서명 키(`*.jks`)와 `keystore.properties` 는 저장소에 커밋하지 않습니다. CI(`.github/workflows/android.yml`)는 서명 키 없이 테스트·디버그 APK·릴리스(unsinged) 빌드를 검증합니다.

## 배포 기록 (v1.0.0 · 2026-12-29)
- 저장소: https://github.com/jootaanim/simple-pedometer · Pages: https://jootaanim.github.io/simple-pedometer/
- GitHub Pages: `index.html` · `privacy-policy.html` · `contact.html` · `icon-512.png`
- Drive apps 폴더 업로드(재다운로드 MD5·바이트 일치):
  - APK 9,811,265 B · MD5 `a60830c0e9dae934ca1cb1ddb5e98e20` — https://drive.google.com/file/d/1YYErZA1tKjdg98jKcCwTsphSWH5CMPld/view?usp=drivesdk
  - AAB 8,853,729 B · MD5 `5a7458e55b68cc594aeb25bd8032134a` — https://drive.google.com/file/d/15Ul3VcD7ljvq_bwk_QvpjCmzx8PPzAjG/view?usp=drivesdk
- 서명 인증서 SHA-256 `18:61:E0:59:16:DB:06:F1:70:39:EE:19:0B:28:69:20:9A:9F:3C:50:14:97:51:56:6A:5C:9F:B7:8C:79:E2:56` (업로드 키는 저장소 밖 `downloads/pedometer-keystore/`)
- 테스트: Robolectric API 35 debug 105건 · release 105건 전부 통과

## 개인정보 · 정책
- **활동 및 피트니스** 성격의 앱이며 의료·진단 기능은 없습니다(참고용 추정치).
- 개인정보처리방침: https://jootaanim.github.io/simple-pedometer/privacy-policy.html
- 문의하기: https://jootaanim.github.io/simple-pedometer/contact.html · 운영자 psdus · psdus0331@gmail.com
