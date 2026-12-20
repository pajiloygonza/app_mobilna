# Student Task Manager

Aplikacja na Androida do zarządzania studentami i ich zadaniami.
Kotlin, XML, MVC, Retrofit, RecyclerView, Material 3.

## Uruchomienie

Otwórz projekt w Android Studio i uruchom `app` albo:

```
./gradlew assembleDebug
```

Projekt UI: Material 3, jasny i ciemny motyw, interfejs po polsku.
Zrzuty ekranów (Paparazzi, bez emulatora):

```
./gradlew :app:recordPaparazziDebug   # zapis wzorców
./gradlew :app:verifyPaparazziDebug   # porównanie
```

## Struktura

- `model/` – encje, repozytoria, klient Retrofit (Singleton)
- `view/` – adaptery, stany ekranu (ładowanie / pusto / błąd / offline), dialogi usuwania
- `controller/` – ekrany: zakładki (fragmenty) z dolną nawigacją, szczegóły, formularze

## API

Modele i endpointy mają być zgodne z `docs/api-contract.md` (jeszcze go nie ma).
Na razie aplikacja działa na danych demo w pamięci.
Adres serwera: `apiBaseUrl` w `gradle.properties`.
