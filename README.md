# Student Task Manager

Aplikacja na Androida do zarządzania studentami i ich zadaniami oraz backend REST w Spring Boot.

## Android

Otwórz projekt w Android Studio i uruchom moduł `app` lub wykonaj `./gradlew assembleDebug`. Kod aplikacji jest podzielony na `model/`, `view/` i `controller/`. Klient Retrofit jest przygotowany do integracji. Obecnie aplikacja korzysta z danych demonstracyjnych w pamięci.

## Backend

Wymagany jest Docker Desktop z Docker Compose. W katalogu głównym skopiuj plik przykładowy i ustaw własne hasło PostgreSQL.

```powershell
Copy-Item .env.example .env
notepad .env
docker compose up --build -d
docker compose ps
```

Jeżeli port 5432 jest zajęty lub zarezerwowany, ustaw `DB_PORT=5433` w `.env`. API działa domyślnie pod adresem `http://localhost:8080/api/students`. W emulatorze Android użyj `http://10.0.2.2:8080/` jako adresu bazowego. Dla lokalnego HTTP może być potrzebna konfiguracja debugowania zezwalająca na cleartext traffic.

Backend wymaga Java 21 i Maven do uruchomienia poza Dockerem. Migracje Flyway wykonują się przy starcie. Dane PostgreSQL są przechowywane w wolumenie. Polecenie `docker compose down` zatrzymuje usługi, zachowując dane.

## Testy backendu

W katalogu `backend` uruchom `mvn test`. Testy integracyjne wymagają działającego Dockera i polecenia `mvn verify -Pintegration`. Testy mutacyjne uruchom przez `mvn org.pitest:pitest-maven:mutationCoverage`.

## API

Endpointy, formaty JSON i zasady usuwania opisano w [kontrakcie API](docs/api-contract.md). Hard delete jest nieodwracalny. Backend służy do lokalnego projektu edukacyjnego i nie ma uwierzytelniania.
