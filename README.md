# Student Task Manager

Android-приложение на Kotlin (XML-разметка, MVC, Retrofit, RecyclerView, Material 3):
студенты и их задания.

## Запуск

Открыть папку в Android Studio и запустить конфигурацию `app`, либо собрать из терминала:

```
./gradlew assembleDebug
```

minSdk 26, targetSdk/compileSdk 36, JDK 17+.

## Структура (MVC)

```
app/src/main/java/com/studenttaskmanager/
  model/                   Model
    entity/                Student, Task, TaskStatus, Identifiable
    repository/            CrudRepository<T>, StudentRepository, TaskRepository, Repositories
      memory/              InMemoryRepository<T> (абстрактный) + демо-реализации
    remote/                ApiClient (Singleton Retrofit), StudentApi, TaskApi
  view/                    View (вместе с res/layout)
    common/                UiState, StateView (loading/empty/error), BaseListAdapter
    student/, task/        адаптеры RecyclerView, отображение статуса
  controller/              Controller (активности)
    base/                  BaseActivity, BaseListActivity<T>, BaseFormActivity
    MainActivity           главный экран
    student/               список, StudentFormActivity → Create/EditStudentActivity
    task/                  список, форма (создание и правка), детали
```

## API

Модели и endpoint'ы должны соответствовать `docs/api-contract.md`. Пока этого файла нет:

- поля `Student` и `Task` временные;
- в `StudentApi` и `TaskApi` нет методов: endpoint'ы не придумываем;
- данные берутся из `InMemory*Repository`, это демо-данные в памяти.

Когда контракт появится: описать методы в `*Api`, добавить `Remote*Repository`,
реализующие `StudentRepository`/`TaskRepository`, и подставить их в `Repositories`.
Адрес сервера задаётся в `gradle.properties` (`apiBaseUrl`).
