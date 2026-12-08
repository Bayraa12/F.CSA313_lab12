Оюутан С. Энхбаяр /B232270153/

# Лаборатори 12 — Загварт суурилсан тест

## Ажилласан орчин

Ubuntu WSL2 дээр ажиллуулсан.

```text
$ java -version
openjdk version "21.0.12.1" 2026-08-18
OpenJDK Runtime Environment (build 21.0.12.1+1-1-24.04.4-Ubuntu)
OpenJDK 64-Bit Server VM (build 21.0.12.1+1-1-24.04.4-Ubuntu, mixed mode, sharing)

$ mvn -version
Apache Maven 3.8.7
Maven home: /usr/share/maven
Java version: 21.0.12.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.6.87.2-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

## Хэсэг A — Бохь зарагч машины FSM

Зоос ороогүй үед машин `IDLE`, зоос орсон үед `READY`, бохь дууссан үед `SOLD_OUT` төлөвт байна. Сум дээр үйлдэл, нөхцөл, үр дүнг тэмдэглэв.

Draw.io дээр зурсан хувилбар

![Бохь зарагч машины FSM](docs/fsm.png)

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / зоос авна (true)
    IDLE --> IDLE : ejectCoin / өөрчлөлтгүй (false)
    IDLE --> IDLE : turnCrank / өөрчлөлтгүй (false)
    IDLE --> IDLE : refill(n) [n > 0] / нөөц нэмнэ (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь олгоно (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлийн бохь олгоно (true)
    READY --> READY : refill(n) [n > 0] / нөөц нэмнэ (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / өөрчлөлтгүй (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / өөрчлөлтгүй (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / нөөц нэмнэ (true)
```

`refill(n)`-д `n <= 0` өгвөл бүх төлөвт `false` буцааж, төлөв болон бохины үлдэгдлийг хэвээр үлдээнэ.

## Хэсэг B — Шилжилтийн 100% хамралттай тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
| --- | --- | --- | --- | --- | --- |
| 1 | — | `new GumballMachine(n)` | `n > 0` | `IDLE` | `startsIdleWithStock` |
| 2 | — | `new GumballMachine(n)` | `n == 0` | `SOLD_OUT` | `startsSoldOutWithoutStock` |
| 3 | `IDLE` | `insertCoin` | — | `READY` | `insertCoinMovesIdleToReady` |
| 4 | `IDLE` | `ejectCoin` | — | `IDLE` | `ejectCoinKeepsMachineIdle` |
| 5 | `IDLE` | `turnCrank` | — | `IDLE` | `turnCrankKeepsMachineIdle` |
| 6 | `IDLE` | `refill(2)` | `n > 0` | `IDLE` | `refillKeepsMachineIdle` |
| 7 | `READY` | `insertCoin` | — | `READY` | `secondCoinKeepsMachineReady` |
| 8 | `READY` | `ejectCoin` | — | `IDLE` | `ejectCoinMovesReadyToIdle` |
| 9 | `READY` | `turnCrank` | `gumballs > 1` | `IDLE` | `turnCrankMovesReadyToIdleWithStock` |
| 10 | `READY` | `turnCrank` | `gumballs == 1` | `SOLD_OUT` | `turnCrankMovesReadyToSoldOutAfterLastGumball` |
| 11 | `READY` | `refill(2)` | `n > 0` | `READY` | `refillKeepsMachineReady` |
| 12 | `SOLD_OUT` | `insertCoin` | — | `SOLD_OUT` | `insertCoinKeepsMachineSoldOut` |
| 13 | `SOLD_OUT` | `ejectCoin` | — | `SOLD_OUT` | `ejectCoinKeepsMachineSoldOut` |
| 14 | `SOLD_OUT` | `turnCrank` | — | `SOLD_OUT` | `turnCrankKeepsMachineSoldOut` |
| 15 | `SOLD_OUT` | `refill(2)` | `n > 0` | `IDLE` | `refillMovesSoldOutToIdle` |

[`mvn clean test`-ийн гаралт](results/mvn-test-B.txt) дээр `Tests run: 15, Failures: 0, Errors: 0, Skipped: 0` гэж гарсан.

Тест бүр дээр хүснэгтийн нэг шилжилтийг ажиллуулж, очих төлөв, буцаах утга, бохины үлдэгдэл болон олгосон тоог шалгасан. Ингэснээр хүснэгтийн 13 шилжилт, 2 эхлэл бүгд хамрагдсан. Олон үйлдлийг өөр өөр дарааллаар хийхэд `hasCoin` зэрэг талбарын инвариант үргэлж биелэх эсэхийг энэ багцаар дүгнэх боломжгүй.

## Хэсэг C — Мини bounded model checker

`ExplorerTest` нь 0, 1, 3 бохьтой эхлэл бүрээс `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` үйлдлүүдийн 0–5 урттай бүх дарааллыг шинэ машин дээр ажиллуулсан. Дараалал бүрийн төгсгөлд нөөц сөрөг биш эсэх (I1), `SOLD_OUT` төлөв нөөц тэгтэй таарч байгаа эсэх (I2), `hasCoin` утга `READY` төлөвтэй таарч байгаа эсэхийг (I3) шалгасан.

[Checker-ийн гаралт](results/checker-bug.txt)-д **4095** дарааллаас **196** нь инвариант зөрчсөн тул `BUILD FAILURE` гарсан. Хамгийн богино сөрөг жишээ нь 1 бохьтой эхлээд `insertCoin → turnCrank` хийх. Сүүлийн бохийг олгосны дараа машин `SOLD_OUT` болсон ч `hasCoin` нь `true` хэвээр үлдэж, **I3** зөрчигдсөн.

B хэсгийн `turnCrankMovesReadyToSoldOutAfterLastGumball` тест яг энэ дарааллыг ажиллуулсан. Төлөв, буцаах утга, үлдэгдэл, олгосон тоо бүгд зөв гарсан учраас тест ногоон болсон. Тэр тест `hasCoin`-ийг шалгаагүй тул I3-ын зөрчил илрээгүй.

## Хэсэг D — Засвар ба дахин шалгалт

Бохь олгосон бүрт зоос ашиглагддаг. Тиймээс `turnCrank()` дотор `hasCoin = false` мөрийг үлдэгдлээр төлөв сонгох нөхцөлийн өмнө шилжүүлсэн.

```diff
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

| Ажиллуулалт | Үр дүн |
| --- | --- |
| [Засварын өмнөх регресс](results/mvn-test-regression-red.txt) | 16 тестээс 1 нь унасан. `lastGumballClearsCoinWhenMachineBecomesSoldOut` тест дээр `hasCoin` нь `false` байх ёстой ч `true` байсан. |
| [Засварын дараах checker](results/checker-clean.txt) | 4095 дараалал шалгаснаас 0 зөрчил гарсан. |
| [Эцсийн Maven тест](results/mvn-test-final.txt) | 17 тест ажиллаж, унасан, алдаатай, алгассан тест тус бүр 0. Регресс тест амжилттай болсон. |

Гүн 5 хүртэл зөрчилгүй гарсан нь сонгосон дөрвөн үйлдэл, гурван анхны нөөцийн хүрээнд I1–I3 биелснийг харуулсан. Үүнээс урт дараалал, өөр анхны нөөц болон `refill(2)`-оос өөр утгууд шалгалтад хамрагдаагүй. Тиймээс энэ үр дүнгээр машиныг бүх оролтод алдаагүй гэж батлах боломжгүй.

## Дүгнэлт

FSM-ээс тест гаргахад аль төлөвт ямар үйлдэл хийх, ямар үр дүн хүлээх нь тодорхой болсон. B хэсэгт 13 шилжилт, 2 эхлэлийг шалгасан 15 тест бүгд амжилттай болсон. Харин checker 4095 дарааллыг шалгаад 196 зөрчил илрүүлсэн. Хамгийн богино жишээнд нэг бохьтой машинд зоос хийгээд бариулыг эргүүлэхэд машин `SOLD_OUT` төлөвт шилжсэн ч `hasCoin` нь `true` хэвээр үлдсэн. B хэсгийн тест энэ үйлдлийг хийсэн боловч `hasCoin`-ийг шалгаагүй учраас зөрчлийг илрүүлээгүй. Энэ дарааллыг регресс тест болгож нэмэхэд засварын өмнө унаж, засварын дараа амжилттай болсон. Засварын дараа checker ижил 4095 дарааллаас зөрчил илрүүлээгүй ч энэ үр дүн зөвхөн сонгосон эхлэл, үйлдлүүд болон гүн 5 хүртэлх дараалалд хамаарна. TLA+ дээр төлөв, шилжилт, инвариантуудаа загварчлаад TLC-ээр хүрч болох төлөвүүдийг шалгавал C хэсгийн аргыг илүү олон төлөв, үйлдэлтэй системд ашиглаж болно.

[TLA+ ба TLC хэрэгслүүд](https://lamport.azurewebsites.net/tla/tools.html)
