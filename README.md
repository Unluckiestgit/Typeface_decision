
# Projekt Sztuczna inteligencja - laboratoria [2026/27]

## Maciej Piątkowski 164154
## Makary Prządak 164083


# System regułowy — dobór kroju pisma 

Regułowy system doradczy zrealizowany w języku Java (Swing) oraz silniku wnioskowania Drools, wspomagający wybór odpowiedniego kroju pisma w zależności od przeznaczenia projektu oraz preferencji estetycznych użytkownika.

## Środowisko i wymagania

* **Java:** JDK 11
* **Silnik reguł:** Drools Runtime 7.46.0.Final
* **Środowisko programistyczne (IDE):** Eclipse IDE `2021-09 (4.21.0)`
* **Kodowanie plików:** UTF-8

## Architektura projektu

* `src/main/java/com/sample/DroolsTest.java` — warstwa prezentacji (Java Swing) oraz sterowanie sesją `KieSession`. Komunikacja z bazą wiedzy odbywa się wyłącznie dynamicznie poprzez interfejs `FactType` (`Question`, `Answer`, `Recommendation`).
* `src/main/resources/com/sample/rules/*.drl` — baza wiedzy zawierająca deklaracje faktów przedmiotowych (`TypographyProfile`), typów wyliczeniowych (`declare enum`), reguły dialogowe budujące kontekst oraz reguły wyznaczające końcową rekomendację.


## Flowchart

![alt text](<Typeface Decision Flowchart.jpg>)


