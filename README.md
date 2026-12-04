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

Орчин: Windows 11 + WSL2 (Ubuntu 24.04), VS Code (Remote - WSL).

> **pom.xml-ийн нэг өөрчлөлт:** Maven 3.8.7-ийн анхдагч `maven-compiler-plugin` 3.1 нь
> `maven.compiler.release=17`-г ойлгодоггүй (`Source option 5 is no longer supported`).
> Иймд `maven-compiler-plugin` 3.13.0-г pom.xml-д тогтоосон (тусдаа "Build:" commit). `src/main` өөрчлөгдөөгүй.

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
инвариантыг шалгадаг тул тестийн хүн санахгүй орхисон талбарыг ч барьсан.

