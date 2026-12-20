# Student Task Manager

Aplikacja na Androida do zarządzania studentami i ich zadaniami.
Kotlin, XML, MVC, Retrofit, RecyclerView, Material 3.

## Uruchomienie

Otwórz projekt w Android Studio i uruchom `app` albo:

```
./gradlew assembleDebug
```

## Struktura

- `model/` – encje, repozytoria, klient Retrofit (Singleton)
- `view/` – adaptery, stany ekranu (ładowanie / pusto / błąd)
- `controller/` – aktywności ekranów

## API

Modele i endpointy mają być zgodne z `docs/api-contract.md` (jeszcze go nie ma).
Na razie aplikacja działa na danych demo w pamięci.
Adres serwera: `apiBaseUrl` w `gradle.properties`.
