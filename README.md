# 베이비왓 (BabyWhat)

처음 부모가 된 사람들을 위한 안드로이드 앱입니다. 아기 울음소리를 듣고 **왜 우는지** 함께 찾아 주고,
수유·수면·기저귀 기록과 월령에 맞는 육아 정보를 제공합니다.

## 주요 기능

| 탭 | 기능 |
|---|---|
| 홈 | 아기 월령·100일/첫돌 D-day, 지금 상황(마지막 수유·깨어 있는 시간·기저귀), 빠른 기록, 이 시기 팁, 다가오는 예방접종 |
| 울음 분석 | 10초 녹음 → 원인 7가지(배고픔·졸림·불편함·가스·트림·안아주세요·통증)의 가능성 순위, 판단 근거, 대처법, 통증 의심 시 경고 |
| 기록 | 수유(모유 좌/우/양쪽·분유·유축·이유식), 수면(시작/종료, 지난 잠), 기저귀(소변/대변, 대변 색 경고) |
| 육아 정보 | 8개 주제 글, 검색, 월령 맞춤 추천, 국가예방접종 일정, 발달 체크리스트, 응급 상황 |
| AI 상담 | RAG 챗봇: 질문과 관련된 앱 내장 육아 자료(글·예방접종·발달·지원 기관)를 기기 안에서 검색(글자 2개 단위 BM25)하고, Google Gemini(`gemini-3.5-flash`, 붐비거나 한도가 없으면 3.8·3.7 flash로 자동 전환하고, 12초 안에 첫 글자가 없으면 3.5 flash-lite에도 함께 물어 먼저 온 답을 씀, REST `streamGenerateContent` 스트리밍)가 그 자료를 먼저 근거로 답변. 앱 자료에 없는 내용은 Google 검색 그라운딩(`google_search` 도구)으로 보완해 '📎 앱 자료 밖 정보'로 구분하고 웹 출처·Google 검색 추천을 함께 표시(설정에서 끌 수 있음, 위기 질문에는 검색 안 함. 키에 검색 무료 한도가 없으면 검색 없이 자동으로 다시 물음). 참고 글 링크, 위기·응급 표현은 앱이 먼저 109·119 안내. API 키는 Google AI Studio에서 무료 발급, `local.properties`의 `GEMINI_API_KEY` 또는 설정 화면에서 입력 |
| 마음 돌보기 | 산후우울 자가검진(EPDS 10문항, 결과는 저장하지 않음), 1분 숨 고르기, 한국의 도움받을 곳(109·1577-0199·임산부심리상담센터·보건소·심리상담 바우처 등, 바로 전화), 위기 시 109·119 안내 |

## 울음 분석은 어떻게 동작하나요?

공개 울음 데이터로 검증해 보니 **울음소리만으로는 우는 이유를 가릴 수 없었어요**
([검증 보고서](docs/cry-validation.md): 이유 추정은 무작위 수준이었고, 울음 자체는 91~98% 감지했어요).
그래서 소리는 울음 감지와 위험 신호 확인에 쓰고, 이유는 주로 육아 기록과 우리 아기 패턴으로 추정해요.

1. **소리** (`analysis/CryFeatureExtractor.kt`)
   - 16kHz로 녹음한 뒤 40ms 프레임마다 세기(dBFS), 음높이(YIN 알고리즘), 스펙트럼(FFT)을 계산해요.
   - 숨을 내쉬며 한 번 우는 구간(울음 단위)을 찾아 길이·쉼·리듬·세기 변화·고음(과발성) 비율·거친 정도를 요약해요.
   - F0가 250Hz 미만인 소리(어른 목소리 등)는 울음으로 치지 않아요.
   - **쓰임:** 울음 감지, 통증 위험 신호(매우 높은 음, 갈라지는 고음), 우리 아기 패턴 학습. 이유별 소리 규칙은 검증에서 효과가 없어서 약하게만 반영해요(`DEFAULT_SOUND_WEIGHT` = 0.25).
   - **YAMNet** (`audio/YamnetCryDetector.kt`): Google의 사전 학습 소리 분류 모델을 기기 안(LiteRT)에서 돌려 울음인지 한 번 더 확인해요.
     - 고양이 소리 오탐 85% → 32%, 웃음 55% → 10%로 줄였고, 광대역 울음 감지율은 98% 그대로예요.
     - 녹음 하나당 약 50ms 걸려요.
2. **기록** (`analysis/CareContext.kt`, `analysis/AgeNorms.kt`)
   - 마지막 수유·잠·기저귀 이후 지난 시간을 월령별 평균 수유 간격, 깨어 있는 시간과 비교해요.
3. **우리 아기 패턴** (`analysis/PersonalModel.kt`)
   - 부모가 "실제로 무엇이었나요?"에 답한 울음을 기억해 두었다가, 비슷한 울음(k-최근접 이웃)이 오면 그때의 이유에 가중치를 줘요.
   - 확인된 울음이 3개부터 반영되고, 15개가 되면 최대로 반영돼요.

각 단서는 이유별 점수에 더해지고 소프트맥스로 확률이 돼요(`analysis/CryReasonEngine.kt`).
- **확신도:** 육아 기록이나 우리 아기 패턴이 뒷받침할 때만 "가능성이 있어요" 이상으로 올라가요. 소리만 있으면 "단서가 부족해요"와 함께 흔한 이유부터 확인할 순서를 보여 줘요.
- **판단 근거:** 모든 근거는 문장으로 남아서 결과 화면의 "왜 ○○일까요?"에 그대로 보여요.

**개인정보**: 녹음은 메모리에서만 분석하고 저장하지 않아요. 기기 안 데이터베이스에는 숫자 12개로 된 특징 벡터와 결과만 남고, 서버로 보내지 않아요.

**한계**:
- 통증 경고는 통증이 확인된 울음 데이터가 없어서 재현율을 측정하지 못했어요.
- 고양이 소리는 아직 일부(약 3분의 1) 울음으로 감지될 수 있어요.
- 결과 화면에는 확률 대신 "높음/보통/낮음"을 보여 주고, 의학적 진단이 아니라는 안내와 응급 증상 정보를 함께 표시해요.

## 프로젝트 구조

```
app/src/main/java/com/babywhat/app/
├─ analysis/        울음 분석 엔진 (Android 의존성 없음, JVM 단위 테스트 가능)
│  ├─ dsp/          FFT, YIN 음높이 검출
│  ├─ CryFeatureExtractor.kt, CryReasonEngine.kt, PersonalModel.kt
│  └─ CareContext.kt, AgeNorms.kt, CryReason.kt
├─ audio/           마이크 녹음 (AudioRecord, VOICE_RECOGNITION 소스)
├─ data/            Room DB, DataStore(아기 정보), 저장소
├─ model/           CareEvent(육아 기록), CryRecord(분석 기록), BabyProfile
├─ content/         육아 정보 글·예방접종·발달·월령 팁 (Kotlin 데이터)
└─ ui/              Jetpack Compose 화면 (home, cry, log, guide, profile)
```

기술 구성: Kotlin, Jetpack Compose(Material 3), Navigation(type-safe), Room, DataStore, 수동 DI(`AppContainer`).
minSdk 26 / targetSdk 36 / compileSdk 37, AGP 9.1, Gradle 9.3.1.

## 빌드와 실행

Android Studio에서 이 폴더를 열고 실행하면 됩니다. 터미널에서는:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
.\gradlew.bat testDebugUnitTest      # 분석 엔진·콘텐츠·기록 요약 단위 테스트
```

## 다음 단계 제안

- **실제 울음 데이터로 검증·학습**: 공개 데이터셋(예: donateacry-corpus)이나 사용자 동의를 받은 확인 기록으로
  정확도를 측정하고, 규칙 엔진 대신 TensorFlow Lite(LiteRT) 분류 모델을 `CryReasonEngine`의 소리 단서 자리에 끼워 넣을 수 있습니다.
- 예방접종 완료 체크와 알림, 수유 간격 알림
- 기록 수정(현재는 삭제 후 다시 입력), 통계 그래프
- 여러 아기·보호자 공유(클라우드 동기화)
- 문자열 리소스 분리(다국어)
