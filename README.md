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

- `model/` – encje, DTO, repozytoria (REST i demo), `RetrofitClient` (Singleton), błędy HTTP
- `view/` – adaptery, stany ekranu (ładowanie / pusto / błąd / offline), dialogi usuwania
- `controller/` – ekrany: zakładki (fragmenty) z dolną nawigacją, szczegóły, formularze

## API

Endpointy i DTO według `docs/api-contract.md` (backend: `/api/v1/students`, `/api/v1/tasks`).

- Debug: `http://10.0.2.2:8080/` — localhost komputera z emulatora, port z `docker-compose` (`SERVER_PORT`). HTTP tylko w debug.
- Release: tylko HTTPS, adres `apiBaseUrlRelease` w `gradle.properties`.
- Bez serwera: `useDemoData=true` w `gradle.properties` — dane demo w pamięci.

Testy:

```
./gradlew testDebugUnitTest                                       # MockWebServer
./gradlew testDebugUnitTest -PliveApiUrl=http://localhost:8080/   # żywy backend
```
