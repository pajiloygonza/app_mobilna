package com.studenttaskmanager.model.remote

/**
 * Błąd HTTP z serwera, rozpoznany po kodzie. Hierarchia zamknięta — kontroler
 * obsługuje każdy rodzaj osobno (`when` bez `else`).
 *
 * Błędy sieci (brak połączenia, timeout) to nie ApiException, tylko IOException z OkHttp.
 *
 * @param fieldErrors pola odrzucone przez walidację backendu (tylko 400): nazwa pola → komunikat serwera
 */
sealed class ApiException(
    val code: Int,
    val serverMessage: String?,
    val fieldErrors: Map<String, String> = emptyMap(),
) : Exception("HTTP $code${serverMessage?.let { ": $it" }.orEmpty()}") {

    /** 400 — niepoprawne dane lub parametry. */
    class BadRequest(serverMessage: String?, fieldErrors: Map<String, String>) :
        ApiException(400, serverMessage, fieldErrors)

    /** 404 — rekord nie istnieje albo został usunięty. */
    class NotFound(serverMessage: String?) : ApiException(404, serverMessage)

    /** 409 — konflikt z ograniczeniem bazy (np. zajęty e-mail). */
    class Conflict(serverMessage: String?) : ApiException(409, serverMessage)

    /** 5xx — błąd po stronie serwera. */
    class Server(code: Int, serverMessage: String?) : ApiException(code, serverMessage)

    /** Inny kod albo odpowiedź, której nie da się odczytać. */
    class Unexpected(code: Int, serverMessage: String?) : ApiException(code, serverMessage)

    companion object {
        fun of(code: Int, message: String?, fieldErrors: Map<String, String> = emptyMap()): ApiException =
            when {
                code == 400 -> BadRequest(message, fieldErrors)
                code == 404 -> NotFound(message)
                code == 409 -> Conflict(message)
                code >= 500 -> Server(code, message)
                else -> Unexpected(code, message)
            }
    }
}
