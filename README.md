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

`refill(n)`-д `n <= 0` өгвөл бүх төлөвт `false` буцааж, төлөв болон бохины үлдэгдлийг хэвээр үлдээнэ.
