# 베이비왓 (BabyWhat) · 엄빠의 아가비서

> 새벽 3시, 아기가 울 때 **지금 무엇을 확인하면 되는지** 알려 주는 초보 부모용 안드로이드 앱

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android%208.0%2B-3DDC84?logo=android&logoColor=white)
![TensorFlow Lite](https://img.shields.io/badge/LiteRT%20(YAMNet)-FF6F00?logo=tensorflow&logoColor=white)
![Gemini](https://img.shields.io/badge/Gemini%20API-8E75B2?logo=googlegemini&logoColor=white)
![License](https://img.shields.io/badge/License-Apache%202.0-blue)

울음 분석, 육아 기록, 월령별 육아 정보, 지친 양육자를 위한 마음 돌보기, 앱 자료를 근거로 답하는 AI 육아 상담을 하나로 묶었습니다.
울음 분석은 **휴대폰 안에서만** 동작하고, 녹음은 저장하지 않습니다.

| 홈 | 울음 분석 | 육아 기록 | 육아 정보 | 마음 돌보기 | AI 육아 상담 |
|:-:|:-:|:-:|:-:|:-:|:-:|
| <img src="docs/images/home.png" width="140"> | <img src="docs/images/cry.png" width="140"> | <img src="docs/images/log.png" width="140"> | <img src="docs/images/guide.png" width="140"> | <img src="docs/images/mind.png" width="140"> | <img src="docs/images/chat.png" width="140"> |

## 핵심 포인트

**1. 기기 안 AI로 울음을 분석해요**
신호처리(YIN 음높이·FFT)로 울음 특징 12개를 뽑고, Google의 소리 분류 모델 **YAMNet**을 LiteRT로 기기 안에서 돌려 정말 울음인지 확인합니다.
그다음 육아 기록(마지막 수유·잠·기저귀)과 우리 아기 패턴을 함께 보고 이유 7가지의 순위와 판단 근거, 대처법을 보여 줍니다.

**2. 데이터로 검증하고, 결과를 솔직하게 반영했어요**
공개 데이터 617개로 검증해 보니 **울음소리만으로 이유를 맞히는 능력은 무작위 수준**(균형 정확도 18%, 찍으면 20%)이었습니다.
그래서 소리는 울음 감지와 위험 신호 확인에 쓰고, 기록이 뒷받침하지 않으면 단정하지 않고 "단서가 부족해요"와 확인할 순서를 안내하도록 엔진을 고쳤습니다.
→ [검증 보고서](docs/cry-validation.md) · [Python 분석 노트북](notebooks/cry_validation.ipynb)

**3. RAG 챗봇은 앱 자료를 근거로, 안전 장치를 먼저 둬요**
질문과 관련된 앱 육아 자료를 기기 안에서 BM25로 찾아 Gemini에 함께 보내고, 답변 아래에 참고 글을 연결합니다.
위기("죽고 싶어요")·응급("경련") 표현은 AI보다 앞서 109·119 안내를 띄웁니다.

**4. 한국 양육자를 위한 마음 돌보기**
산후우울 자가검진(EPDS), 1분 숨 고르기, 109·1577-0199·중앙난임·임산부심리상담센터 등 도움받을 곳에 바로 전화할 수 있습니다. 자해 문항에 응답하면 점수와 관계없이 109 안내를 맨 위에 보여 줍니다.

<p align="center">
  <img src="docs/images/cry-demo.gif" width="260"><br>
  <sub>울음 분석 시연: 10초 듣기 → YAMNet 울음 판정 → "배고파요"와 근거(마지막 수유 3시간 전).<br>
  에뮬레이터에는 마이크로 울음을 들려줄 수 없어 공개 데이터셋(ESC-50)의 아기 울음 녹음을 입력했습니다.</sub>
</p>

## 검증 결과

| 항목 | 결과 |
|---|---|
| 실제 아기 울음 감지 | 98% (ESC-50 광대역), 85% (휴대폰 8kHz 녹음) |
| 다른 소리 오탐 (YAMNet 적용 전 → 후) | 고양이 85% → **32%**, 웃음 55% → **10%**, 기침 20% → **2%** |
| YAMNet 처리 시간 | 녹음 하나당 약 50ms (기기 안) |
| 근거 없는 단정 | 소리만으로 "어딘가 아파요" 1순위 31건 → **0건**, 기록 없이 "꽤 분명해요" 66건 → **0건** |
| AI 상담 첫 답변 | 에뮬레이터 약 5~6초, 실기기(모바일 데이터) 약 13초 |
| 단위 테스트 | 65개 (공개 데이터셋 평가 1개는 데이터가 있을 때만 실행) |

## 동작 구조

![울음 분석 흐름](docs/images/flow-cry.png)

![AI 육아 상담 흐름](docs/images/flow-rag.png)

AI 상담의 대체 경로 (`chat/ModelRace.kt`):
- 무료 키라 Google 검색 보완 한도가 없으면(429) 검색 없이 같은 모델로 다시 묻습니다.
- 모델이 붐비면(503) 다른 모델로 넘어갑니다.
- **12초 안에 첫 글자가 없으면 가장 가벼운 모델에도 함께 묻고**, 먼저 온 답만 쓰고 다른 쪽은 취소합니다. 실기기에서 2분 20초까지 늘어지던 첫 답변이 약 13초로 줄었습니다.
- API 키가 없으면 관련 글 검색 결과만 보여 줍니다.

## 개발하며 해결한 문제

| 문제 | 원인 | 해결 |
|---|---|---|
| 처음 설계한 울음 규칙이 데이터에서 반대로 작동 | 이유별 AUC가 모두 0.5 미만 | 소리 가중치를 1.0 → 0.25로 낮추고, 기록이 뒷받침할 때만 확신도를 올림 |
| 고양이·웃음 소리를 울음으로 착각 | 음높이·리듬이 아기 울음과 비슷 | YAMNet을 추가해 "가장 울음다운 구간" 점수 0.1 미만은 제외 |
| AI 상담 첫 질문이 실패하거나 2분 넘게 지연 | 무료 키의 검색 한도 없음(429), 모델 혼잡(503) | 검색 없이 재시도, 모델 자동 전환, 12초 보험 요청 |
| 위기 질문에 엉뚱한 글이 근거로 붙음 | 글자만 겹치는 검색 결과 | 위기 질문은 상담 기관·산후우울 자료를 반드시 근거로 첨부 |

## 기술 스택

| 영역 | 사용 기술 |
|---|---|
| 앱 | Kotlin, Jetpack Compose (Material 3), Navigation Compose (type-safe), 수동 DI |
| 저장 | Room (육아 기록·분석 결과), DataStore (아기 정보·설정) |
| 소리 분석 | 자체 신호처리 (YIN, FFT, 리샘플러), YAMNet on LiteRT |
| AI 상담 | Gemini REST API (`streamGenerateContent`, SSE), 기기 안 BM25 검색, kotlinx-serialization |
| 테스트 | JUnit, kotlinx-coroutines-test (가상 시간), 공개 데이터셋 평가 (JVM·계측 테스트) |
| 데이터 분석 | Python, pandas, matplotlib, Jupyter (검증 결과 분석 노트북) |
| 빌드 | AGP 9.1, Gradle 9.3.1, KSP · minSdk 26 / targetSdk 36 / compileSdk 37 |

## 프로젝트 구조

```
app/src/main/java/com/babywhat/app/
├─ analysis/   울음 분석 엔진 (Android 의존성 없음, JVM에서 테스트)
│  └─ dsp/     FFT, YIN 음높이 검출, 리샘플러
├─ audio/      마이크 녹음, YAMNet 울음 판별
├─ chat/       RAG 검색(GuideRetriever), 안전 확인, Gemini 호출, 모델 경합(ModelRace)
├─ content/    육아 정보 글 34개·예방접종·발달·마음 돌보기 자료
├─ data/       Room DB, DataStore, 저장소
├─ model/      육아 기록, 울음 분석 기록, 아기 정보
└─ ui/         Compose 화면 (home, cry, log, guide, mind, chat, profile)

notebooks/     검증 결과 분석 (Python · Jupyter), data/에 엔진이 계산한 점수 CSV
```

## 빌드와 실행

Android Studio에서 이 폴더를 열고 실행하면 됩니다. 터미널에서는:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
.\gradlew.bat testDebugUnitTest    # 단위 테스트
```

**AI 상담을 쓰려면** [Google AI Studio](https://aistudio.google.com)에서 무료 API 키를 받아 앱의 **설정 → AI 육아 상담**에 넣거나, `local.properties`에 `GEMINI_API_KEY=키`를 넣고 빌드하세요. 키는 저장소에 올라가지 않습니다.

울음 분석 검증을 다시 돌리는 방법은 [검증 보고서](docs/cry-validation.md#다시-실행하는-방법)에 있습니다.

검증 결과를 Python으로 분석한 노트북은 [`notebooks/cry_validation.ipynb`](notebooks/cry_validation.ipynb)에 있어요. GitHub에서 바로 그래프와 표를 볼 수 있고, 직접 돌리려면:

```powershell
pip install -r notebooks/requirements.txt
jupyter lab notebooks/cry_validation.ipynb
```

## 한계와 다음 단계

- 울음 원인 추정은 아직 육아 기록과 아기별 학습에 기대고 있습니다. 앱의 "실제로 무엇이었나요?" 응답을 동의받아 모으면 부모가 확인한 라벨로 다시 검증할 수 있습니다.
- 통증 경고는 통증이 확인된 울음 데이터가 없어 재현율을 측정하지 못했습니다.
- 고양이 소리는 아직 약 3분의 1이 울음으로 감지됩니다. YAMNet 임베딩 위에 작은 분류기를 학습하면 더 줄일 수 있습니다.
- Google 검색 보완은 Gemini 3 이상 모델에서 유료 등급만 지원해 무료 키로는 동작하지 않습니다.

> 베이비왓의 정보와 울음 분석은 참고용이며 의학적 진단이 아닙니다. 아기가 아파 보이면 소아청소년과 진료를 받고, 응급 상황에는 119에 연락하세요.

## 라이선스와 출처

- 코드: [Apache License 2.0](LICENSE)
- YAMNet 모델 (`app/src/main/assets/yamnet.tflite`): Google, Apache License 2.0
- 검증 데이터 (저장소에 포함하지 않음): [donateacry-corpus](https://github.com/gveres/donateacry-corpus) (ODbL), [ESC-50](https://github.com/karolpiczak/ESC-50) (CC BY-NC 3.0)
- 육아 정보 글은 질병관리청, 보건복지부, 대한소아청소년과학회, WHO, 미국소아과학회(AAP), CDC 등의 공개 자료를 바탕으로 작성했습니다.
