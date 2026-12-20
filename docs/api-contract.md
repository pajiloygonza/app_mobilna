# Kontrakt API Student Task Manager

Lokalny adres bazowy `http://localhost:8080`. API przyjmuje i zwraca JSON. Identyfikatory są dodatnimi liczbami typu Long. Daty mają format ISO 8601 UTC.

## Studenci

| Metoda | Ścieżka | Wynik |
| --- | --- | --- |
| POST | /api/v1/students | Utworzenie, 201 z nagłówkiem Location |
| GET | /api/v1/students | Lista aktywnych studentów, 200 |
| GET | /api/v1/students/{id} | Student, 200 lub 404 |
| PUT | /api/v1/students/{id} | Aktualizacja, 200 |
| DELETE | /api/v1/students/{id} | Miękkie usunięcie studenta i aktywnych zadań, 204 |
| DELETE | /api/v1/students/{id}/permanent | Trwałe usunięcie studenta i wszystkich zadań, 204 |

Przykład żądania

```json
{"firstName":"Anna","lastName":"Nowak","email":"anna@example.com"}
```

Odpowiedź zawiera `id`, `firstName`, `lastName`, `email` i `deletedAt`. Imię i nazwisko są wymagane i mają limit 100 znaków. E-mail musi być poprawny i unikalny bez rozróżniania wielkości liter, również wśród miękko usuniętych studentów. Trwałe usunięcie zwalnia adres.

## Zadania

| Metoda | Ścieżka | Wynik |
| --- | --- | --- |
| POST | /api/v1/tasks | Utworzenie, 201 z nagłówkiem Location |
| GET | /api/v1/tasks | Lista aktywnych zadań, 200 |
| GET | /api/v1/tasks?studentId=1&status=DONE | Lista według studenta i statusu, 200 |
| GET | /api/v1/tasks/{id} | Zadanie, 200 lub 404 |
| PUT | /api/v1/tasks/{id} | Aktualizacja, 200 |
| DELETE | /api/v1/tasks/{id} | Miękkie usunięcie, 204 |
| DELETE | /api/v1/tasks/{id}/permanent | Trwałe usunięcie, 204 |

Parametry `studentId` i `status` są opcjonalne i można je łączyć. Nieistniejący lub usunięty student zwraca 404 przy filtrowaniu. Status przyjmuje wartości `TODO`, `IN_PROGRESS` lub `DONE`.

Przykład żądania

```json
{"title":"Read chapter 1","description":"Prepare notes","status":"TODO","studentId":1}
```

Odpowiedź zawiera `id`, `title`, `description`, `status`, `studentId`, `createdAt` i `deletedAt`. Tytuł jest wymagany i ma limit 200 znaków. Opcjonalny opis ma limit 4000 znaków. Tworzenie i przypisywanie zadań wymaga aktywnego studenta.

## Usuwanie i błędy

Miękkie usunięcie ustawia `deletedAt` i ukrywa rekord w zwykłych odpowiedziach GET. Usunięcie studenta oznacza też jego aktywne zadania w tej samej transakcji. Trwałe usunięcie studenta usuwa wszystkie jego zadania przez klucz obcy, także wcześniej miękko usunięte. Operacja trwałego usunięcia przyjmuje aktywne i miękko usunięte rekordy.

Niepoprawne dane lub parametry zwracają 400, brak zasobu 404, a konflikt ograniczeń bazy 409. Błąd zawiera `timestamp`, `status`, `message` i `fieldErrors`. PUT wymaga tych samych pól co POST. Listy są uporządkowane według identyfikatora. API służy do lokalnego projektu edukacyjnego i nie ma uwierzytelniania.
