# Kontrakt API Student Task Manager

Adres lokalny `http://localhost:8080`. Android Emulator używa `http://10.0.2.2:8080/`. Dane są przesyłane jako JSON. Identyfikatory są liczbami typu Long, a daty mają format ISO 8601 UTC.

## Studenci

| Metoda | Ścieżka | Wynik |
| --- | --- | --- |
| POST | /api/students | Utworzenie, 201 |
| GET | /api/students | Lista aktywnych studentów, 200 |
| GET | /api/students/{id} | Student, 200 lub 404 |
| PUT | /api/students/{id} | Aktualizacja, 200 |
| DELETE | /api/students/{id} | Miękkie usunięcie studenta i jego aktywnych zadań, 204 |
| DELETE | /api/students/{id}/hard | Trwałe usunięcie studenta i wszystkich jego zadań, 204 |

Przykład żądania

```json
{"firstName":"Anna","lastName":"Nowak","email":"anna@example.com"}
```

Odpowiedź zawiera `id`, `firstName`, `lastName`, `email` i `deletedAt`. E-mail musi być poprawny i unikalny wśród aktywnych studentów bez rozróżniania wielkości liter. Imię i nazwisko mają limit 100 znaków.

## Zadania

| Metoda | Ścieżka | Wynik |
| --- | --- | --- |
| POST | /api/tasks | Utworzenie, 201 |
| GET | /api/tasks | Lista aktywnych zadań, 200 |
| GET | /api/tasks?studentId=1 | Zadania aktywnego studenta, 200 |
| GET | /api/tasks/{id} | Zadanie, 200 lub 404 |
| PUT | /api/tasks/{id} | Aktualizacja, 200 |
| DELETE | /api/tasks/{id} | Miękkie usunięcie, 204 |
| DELETE | /api/tasks/{id}/hard | Trwałe usunięcie, 204 |

Przykład żądania

```json
{"title":"Read chapter 1","description":"Prepare notes","status":"TODO","studentId":1}
```

Odpowiedź zawiera `id`, `title`, `description`, `status`, `studentId`, `createdAt` i `deletedAt`. Status przyjmuje wartości `TODO`, `IN_PROGRESS` lub `DONE`. Tytuł ma limit 200 znaków, a opcjonalny opis 4000 znaków. Student musi istnieć i być aktywny.

## Błędy

Niepoprawne dane zwracają 400, brak zasobu 404, a konflikt ograniczeń bazy 409. Odpowiedź błędu zawiera `timestamp`, `status`, `message` i `fieldErrors`. Operacje PUT wymagają tych samych pól co POST. Listy są uporządkowane według identyfikatora.

Trwałe usunięcie jest nieodwracalne. API jest przeznaczone do lokalnego projektu edukacyjnego i nie ma uwierzytelniania.
