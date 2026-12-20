# Student Task Manager

Projekt edukacyjny do zarządzania studentami i zadaniami. Backend został napisany w Java 21 z wykorzystaniem Spring Boot, Maven, Spring Data JPA, PostgreSQL i Flyway. Kontrakt API dla Androida znajduje się w [docs/api-contract.md](docs/api-contract.md). Folder `android/` jest przeznaczony do prac nad aplikacją mobilną.

## Uruchomienie przez Docker

Zainstaluj i uruchom Docker Desktop. W PowerShell, w katalogu głównym projektu, wykonaj

```powershell
Copy-Item .env.example .env
```

Ustaw własne lokalne hasło w pliku `.env`, a następnie wykonaj

```powershell
docker compose up --build -d
docker compose ps
Invoke-RestMethod http://localhost:8080/api/v1/students
```

Domyślnie API jest dostępne na porcie 8080. Jeśli zmienisz SERVER_PORT, użyj odpowiedniego portu. Aby zatrzymać usługi, wykonaj `docker compose down`. Dane pozostają w wolumenie Docker. Flaga `-v` usuwa dane bazy.

W standardowym Android Emulator użyj adresu bazowego `http://10.0.2.2:8080/`. Przy lokalnym debugowaniu przez HTTP może być konieczne zezwolenie na cleartext traffic w konfiguracji kompilacji Android debug.

## Lokalne uruchomienie backendu

Wymagane są JDK 21, Maven 3.6.3+ i PostgreSQL. Po skonfigurowaniu `.env` można uruchomić samą bazę poleceniem `docker compose up -d db`.

```powershell
$env:DB_PASSWORD = "twoje-lokalne-haslo"
$env:DB_USERNAME = "student_tasks"
$env:DB_URL = "jdbc:postgresql://localhost:5432/student_tasks"
Set-Location backend
mvn spring-boot:run
```

Jeśli zmienisz DB_PORT, uwzględnij go w DB_URL. Aplikacja wykonuje migracje Flyway przy uruchomieniu. Hibernate sprawdza schemat. Hasło jest przechowywane w zmiennej środowiskowej lub lokalnym pliku `.env` dla Compose. Plik `.env` jest wykluczony z Git.

## Testy

W katalogu `backend` wykonaj

```powershell
mvn test
mvn verify -Pintegration
mvn org.pitest:pitest-maven:mutationCoverage
```

Pierwsze polecenie uruchamia testy jednostkowe JUnit i Mockito. Profil integration uruchamia również testy integracyjne HTTP i PostgreSQL z użyciem Testcontainers. Wymagają one działającego Dockera. Ostatnie polecenie uruchamia testy mutacyjne usług. Raport znajduje się w `backend/target/pit-reports/`.

## Architektura

- `controller` przyjmuje żądania HTTP i przekazuje je do usług.
- `service` zawiera logikę biznesową i obsługę transakcji. Obie usługi implementują interfejs CrudService.
- `repository` zapewnia dostęp do PostgreSQL przez Spring Data JPA.
- `entity` zawiera encje i wspólną klasę abstrakcyjną SoftDeletableEntity.
- `dto` i `mapper` oddzielają model HTTP od encji.
- `exception` tworzy odpowiedzi błędów.
- `src/main/resources` zawiera konfigurację i migracje Flyway.

Spring domyślnie tworzy usługi jako singletony. Wspólny interfejs ilustruje polimorfizm. Java umożliwia dziedziczenie po jednej klasie i implementację wielu interfejsów. Powiązanie studenta z zadaniami jest realizowane przez klucz obcy.

Miękkie usunięcie oznacza rekord znacznikiem czasu i ukrywa go w API. Usunięcie studenta oznacza również jego aktywne zadania. Fizyczne usunięcie studenta usuwa wszystkie jego zadania przez klucz obcy. Brak autoryzacji oznacza, że serwer jest przeznaczony do lokalnego użytku edukacyjnego.

## Przykład żądania

```powershell
$body = @{ firstName = "Anna"; lastName = "Nowak"; email = "anna@example.com" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/v1/students -ContentType "application/json" -Body $body
```
