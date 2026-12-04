# Лаб 12 — Загварт суурилсан тест ба мини model checker

- **Нэр:** Энхсаруул
- **Оюутны код:** B232270145

### `java -version`
```
openjdk version "21.0.12.1" 2026-08-18
OpenJDK Runtime Environment (build 21.0.12.1+1-1-24.04.4-Ubuntu)
OpenJDK 64-Bit Server VM (build 21.0.12.1+1-1-24.04.4-Ubuntu, mixed mode, sharing)
```

### `mvn -version`
```
Apache Maven 3.8.7
Maven home: /usr/share/maven
Java version: 21.0.12.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.6.87.2-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

## Ашигласан хэрэгслүүд

| Хэрэгсэл | Хувилбар | Лиценз | Юунд ашигласан |
|---|---|---|---|
| Ubuntu (WSL2) | 24.04 | GPL / үнэгүй | Ажлын орчин (Windows 11 дээр) |
| VS Code + Remote - WSL | — | MIT (код) | Код бичих, WSL дээрх `lab12` хавтсыг нээх |
| OpenJDK | 21.0.12.1 | GPLv2+CE | Java компайл, ажиллуулах (`release=17`) |
| Apache Maven | 3.8.7 | Apache 2.0 | Build, `mvn test` |
| maven-compiler-plugin | 3.13.0 | Apache 2.0 | `release=17`-г зөв ойлгуулах |
| maven-surefire-plugin | 3.2.5 | Apache 2.0 | JUnit 5 тест ажиллуулах |
| JUnit 5 (Jupiter) | 5.10.2 | EPL 2.0 | Шилжилтийн тестүүд, checker-ийг JUnit тест болгох |
| Mermaid | GitHub-д суурилсан | MIT | FSM диаграм (README дотор) |
| git + GitHub | — | GPL / үнэгүй | Хувилбар хянах, тайлан байршуулах |
| `tee` (GNU coreutils) | — | GPL | Ажиллуулалт бүрийн гаралтыг `results/`-д хадгалах |
| Claude AI (Anthropic) | — | Арилжааны үйлчилгээ | Ажлыг шалгах, алдааг илрүүлэх |

> **pom.xml-ийн нэг өөрчлөлт:** Maven 3.8.7-ийн анхдагч `maven-compiler-plugin` 3.1 нь
> `maven.compiler.release=17`-г ойлгодоггүй (`Source option 5 is no longer supported`).
> Иймд `maven-compiler-plugin` 3.13.0-г pom.xml-д тогтоосон (тусдаа "Build:" commit). `src/main` өөрчлөгдөөгүй.

## Төслийн бүтэц ба ажиллуулах

```
lab12/
├── .gitignore                 # target/, IDE хавтсууд
├── pom.xml                    # JUnit 5, compiler 3.13.0, surefire 3.2.5
├── README.md
├── results/                   # ажиллуулалт бүрийн бүтэн гаралт (5 файл)
└── src/
    ├── main/java/mn/edu/must/sqat/GumballMachine.java      # FSM (D2-т засагдсан)
    └── test/java/mn/edu/must/sqat/
        ├── GumballMachineTest.java   # Хэсэг B: 16 шилжилтийн тест + D1 регресс тест
        └── ExplorerTest.java         # Хэсэг C: bounded model checker
```

```bash
git clone https://github.com/skabayaraa/F.CSA313_lab12.git
cd F.CSA313_lab12
mvn clean test                    # 18 тест, бүгд ногоон
mvn test -Dtest=ExplorerTest      # зөвхөн checker: 4095 дараалал, 0 зөрчил
```

| Нотолгооны файл | Хэзээ үүссэн | Гол тоо |
|---|---|---|
| `results/mvn-test-B.txt` | Хэсэг B, засварын өмнө | Tests run: 16, Failures: 0 |
| `results/checker-bug.txt` | Хэсэг C, засварын өмнө | 4095 дараалал, 196 зөрчил — BUILD FAILURE |
| `results/mvn-test-regression-red.txt` | D1, засварын өмнө | Tests run: 17, Failures: 1 |
| `results/checker-clean.txt` | D2, засварын дараа | 4095 дараалал, 0 зөрчил |
| `results/mvn-test-final.txt` | Эцсийн шалгалт | Tests run: 18, Failures: 0 |

---

## Хэсэг A: FSM (Mermaid)

Спецификацийг `GumballMachine.java`-гийн толгойн тайлбараас уншиж зурсан.
Шошго нь `event [guard] / activity (буцаах утга)` хэлбэртэй. Үл тоомсорлогдох
шилжилтүүдийг өөр рүүгээ буцах сумаар тэмдэглэсэн.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

Шилжилтийн тоо: IDLE 4 + READY 5 + SOLD_OUT 4 = **13**, эхлэлийн 2.
`refill(n)` `[n <= 0]` нь аль ч төлөвт `false` буцааж юу ч өөрчлөхгүй (диаграмд
оруулаагүй, хүснэгтэд нэг мөрөөр тэмдэглэнэ).

---

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Тест файл: `src/test/java/mn/edu/must/sqat/GumballMachineTest.java` — шилжилт бүрд нэг тест.
Тест бүр: тухайн төлөвт хүргэх бэлтгэл → event → assert (очих төлөв, буцаах утга, үлдэгдэл/dispensed).

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 0a | `[*]` | `new GumballMachine(n)` | `n > 0` | IDLE | `init_positive_goesIdle` |
| 0b | `[*]` | `new GumballMachine(n)` | `n == 0` | SOLD_OUT | `init_zero_goesSoldOut` |
| 1 | IDLE | `insertCoin` | — | READY | `idle_insertCoin_goesReady` |
| 2 | IDLE | `ejectCoin` | — | IDLE (false) | `idle_ejectCoin_ignored` |
| 3 | IDLE | `turnCrank` | — | IDLE (false) | `idle_turnCrank_ignored` |
| 4 | IDLE | `refill(n)` | `n > 0` | IDLE | `idle_refill_staysIdle` |
| 5 | READY | `insertCoin` | — | READY (false) | `ready_insertCoin_ignored` |
| 6 | READY | `ejectCoin` | — | IDLE | `ready_ejectCoin_goesIdle` |
| 7 | READY | `turnCrank` | `gumballs > 1` | IDLE | `ready_turnCrank_manyLeft_goesIdle` |
| 8 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `ready_turnCrank_lastOne_goesSoldOut` |
| 9 | READY | `refill(n)` | `n > 0` | READY | `ready_refill_staysReady` |
| 10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT (false) | `soldOut_insertCoin_returned` |
| 11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT (false) | `soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT (false) | `soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `soldOut_refill_goesIdle` |
| — | дурын | `refill(n)` | `n <= 0` | өөрчлөлтгүй (false) | `any_refillNonPositive_ignored` |

```bash
mvn -B clean test 2>&1 | tee results/mvn-test-B.txt
```

Үр дүн (`results/mvn-test-B.txt`): **Tests run: 16, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS**
(13 шилжилт + эхлэлийн 2 + `refill(n <= 0)` 1).

**Юу баталж байна / юу баталж чадахгүй:** Бүх тест ногоон байгаа нь диаграмын 13 шилжилт бүрийг
дор хаяж нэг удаа, нэг тодорхой бэлтгэлээс ажиллуулахад очих төлөв, буцаах утга, үлдэгдэл
спецификацитай таарч байгааг л батална. Харин шилжилт бүрийн ДАРАА бүх талбар (жишээ нь `hasCoin`)
зөв үлдсэн эсэхийг, мөн шилжилтүүдийг өөр өөр дарааллаар хослуулахад инвариантууд хадгалагдах эсэхийг
батлахгүй — тест зөвхөн бидний assert хийсэн зүйлийг л шалгана.

---

## Хэсэг C: Мини bounded model checker

Файл: `src/test/java/mn/edu/must/sqat/ExplorerTest.java` (JUnit тест). Event-ууд:
`insertCoin, ejectCoin, turnCrank, refill(2)`; эхний бохь `{0, 1, 3}`; гүнийг 0, 1, …, 5 гэж
ӨСГӨЖ хайна (iterative deepening), тиймээс эхний олдсон зөрчил нь хамгийн богино. Зөрчил олдсон ч
хайлт зогсохгүй, эцэст нь `assertEquals(0, violations)`.

Дараалал бүрийн дараа шалгах инвариантууд:
- I1: `m.getGumballs() >= 0`
- I2: `(m.getState() == SOLD_OUT) == (m.getGumballs() == 0)`
- I3: `m.hasCoin() == (m.getState() == READY)`

```bash
mvn -B test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt
```

Гаралт (`results/checker-bug.txt`) — **BUILD FAILURE**:
```
=== Bounded model checker (depth 0..5, initial gumballs {0,1,3}) ===
Checked sequences      : 4095 (without empty sequence: 4092)
Violating sequences    : 196
Shortest counterexample: gumballs=1, sequence=[insertCoin, turnCrank] (length 2) -> I3: hasCoin == true <=> state == READY [state=SOLD_OUT, hasCoin=true, gumballs=0]
```

- Нийт шалгасан дараалал: **4095** (4^0+…+4^5 = 1365 × 3 эхлэл; хоосон дарааллыг тоолохгүй бол 4092)
- Зөрчилтэй дараалал: **196**
- **Хамгийн богино сөрөг жишээ:** эхний бохь = 1, дараалал = `[insertCoin, turnCrank]` (2 алхам) →
  машин `SOLD_OUT` төлөвт орсон ч `hasCoin == true` хэвээр → **I3 зөрчигдсөн**.

**Хэсэг B яагаад алдсан бэ?** Яг энэ дарааллыг B-гийн `ready_turnCrank_lastOne_goesSoldOut` тест
ажиллуулдаг (бохь 1, `insertCoin`, `turnCrank`) — өөрөөр хэлбэл шилжилт №8 "хамрагдсан". Гэвч тэр тест
зөвхөн очих төлөв (`SOLD_OUT`), буцаах утга, үлдэгдэл (0), dispensed (1)-ийг assert хийсэн бөгөөд
`hasCoin`-ийг шалгаагүй. Шилжилтийн хамралт "шилжилтийг ажиллуулсан" гэдгийг хэмждэг болохоос
"шилжилтийн дараа бүх төлөв зөв" гэдгийг хэмждэггүй; харин checker нь шилжилт бүрийн дараа БҮХ
инвариантыг шалгадаг тул тест бичихдээ санаагүй орхисон талбарыг ч барьсан.

---

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

**Алдаа:** `turnCrank()`-д бохь дуусах салаанд (`gumballs == 0` → `SOLD_OUT`) `hasCoin = false`
мартагдсан — `hasCoin` талбар `SOLD_OUT` төлөвт «мартагдсан». Зоос зарцуулагдсан ч машин түүнийг
байгаа гэж үзэж I3 зөрчигдөнө.

**D1 — регресс тест (засварын өмнө):** сөрөг жишээг `GumballMachineTest.regression_lastGumball_coinIsConsumed`
энгийн JUnit тест болгон нэмсэн.

```bash
mvn -B test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt
```
`results/mvn-test-regression-red.txt`: **Tests run: 17, Failures: 1** — `regression_lastGumball_coinIsConsumed`
`expected: <false> but was: <true>` → **BUILD FAILURE** (улаан).

**D2 — засвар** (`src/main` зөвхөн энэ commit-д өөрчлөгдсөн):
```diff
         gumballs--;
         dispensed++;
+        hasCoin = false;   // зоос аль ч салаанд зарцуулагдана (SOLD_OUT-д ч)
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

```bash
mvn -B test -Dtest=ExplorerTest 2>&1 | tee results/checker-clean.txt
mvn -B clean test 2>&1 | tee results/mvn-test-final.txt
```
- `results/checker-clean.txt`: **Checked sequences: 4095** (хоосонгүй 4092), **Violating sequences: 0** — гүн 5 хүртэл зөрчилгүй, BUILD SUCCESS.
- `results/mvn-test-final.txt`: **Tests run: 18, Failures: 0** (GumballMachineTest 17 — регресс орно, ExplorerTest 1) — BUILD SUCCESS.
  Регресс тест улаан → ногоон болсон.

**«Гүн 5-д зөрчилгүй» = баталгаа мөн үү?** Үгүй. Энэ нь зөвхөн бидний сонгосон хязгаарлагдмал орон зай
(гүн ≤ 5, эхний бохь {0, 1, 3}, `refill` зөвхөн 2-оор) дотор инвариант зөрчигдөхгүйг батална; 6+ алхамтай
дараалал, өөр эхний утга, `refill(n)`-ийн өөр `n` (жишээ нь маш том тоо — int overflow) зэргийг огт
шалгаагүй. Мөн бидний бичсэн I1–I3-аас өөр (бичигдээгүй) шаардлага, жишээ нь `dispensed`-ийн зөв байдлыг
шалгахгүй тул "энэ хүрээнд сөрөг жишээ олдсонгүй" гэсэн л утгатай.

---

## Дүгнэлт

**Загвараас тест гаргах vs инвариант шалгах.** Mermaid загвараас шилжилтийн хүснэгт гаргаснаар 13 шилжилт
бүрд нэг тест бичиж, ямар ч шилжилтийг алгасаагүйгээ системтэйгээр баталж чадсан — энэ нь спецификацийг
ойлгох, тестийг зохион байгуулахад их тус болсон. Гэвч 16 тест бүгд ногоон байхад ч алдаа үлдсэн, учир нь
тест бүр зөвхөн бидний санасан талбаруудыг assert хийдэг бөгөөд №8 шилжилтэд `hasCoin`-ийг шалгахаа
мартсан. Харин инвариант шалгалт нь "юуг шалгах вэ"-г тест бүрт биш, нэг удаа (I1–I3) тодорхойлж,
гүн 5 хүртэлх бүх 4095 дарааллын дараа автоматаар шалгасан тул яг 2 алхамтай хамгийн богино сөрөг
жишээг шууд олсон. Өөрөөр хэлбэл тест нь "сонгосон хэдэн тохиолдолд зөв" гэдгийг, bounded checker нь
"хязгаарын доторх бүх тохиолдолд шинж чанар хадгалагдана" гэдгийг харуулдаг; хамгийн сайн нь хоёуланг
хослуулж, checker-ийн сөрөг жишээг регресс тест болгох (D1) явдал юм.

**TLA+ шиг багаж аль хэсгийг "том" болгодог вэ?** Бидний 30 орчим мөр Java checker (Хэсэг C) бол TLA+/TLC-ийн
жижиг хувилбар: TLA+ дээр төлөв, шилжилт, инвариантыг албан ёсоор тодорхойлоход TLC бүх хүрч болох
төлвийг (дарааллыг биш) давхардалгүй, их хэмжээгээр хайж, гүний хязгаарыг бидний 5-аас хамаагүй
томруулдаг бөгөөд сөрөг жишээний trace-ийг өөрөө гаргана. Мөн зэрэгцээ процесс, liveness ("эцэстээ бохь
гарна") зэрэг бидний checker огт шалгаж чадахгүй шинж чанаруудыг шалгах боломжтой болгодог.

---

## Ажлын явц (git log)

| Шат | Commit |
|---|---|
| Starter | `Starter` — өөрчлөлтгүй starter код |
| Build | `pom.xml`-д `maven-compiler-plugin` 3.13.0 |
| B | IDLE тестүүд (6) → READY тестүүд (11) → SOLD_OUT ба `refill(n<=0)` (16) → `results/mvn-test-B.txt` |
| C | checker-ийн араг (I1–I3) → гүн 5 хүртэлх бүрэн хайлт + `results/checker-bug.txt` |
| D1 | регресс тест + `results/mvn-test-regression-red.txt` (улаан) |
| D2 | `turnCrank` засвар + `results/checker-clean.txt` (`src/main` зөвхөн энд) |
| D | `results/mvn-test-final.txt` (18 ногоон) |
| Тайлан | README (A, B, C, D, дүгнэлт), эцсийн дахин шалгалт |

`git diff Starter HEAD -- src/main` нь зөвхөн D2-ийн 1 мөрийн засварыг харуулна.
