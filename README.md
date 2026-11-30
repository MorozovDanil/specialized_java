# MediaPortal — CMS для медиапортала

Бэкенд на Spring Boot для управления статьями, видео и подкастами. Данные хранятся в PostgreSQL, схема базы управляется миграциями Flyway.

## Запуск и остановка

Для запуска нужны Docker и плагин Docker Compose (`docker compose`). Из корня проекта выполните:

```sh
docker compose up --build
```

Когда приложение запустится, будут доступны:

- API: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

Остановить приложение и базу:

```sh
docker compose down
```

При обычной остановке данные PostgreSQL сохраняются в томе. Команда `docker compose down -v` удаляет том с данными: используйте её только для намеренного сброса базы.

## REST API

Базовые пути коллекций: `/api/articles`, `/api/videos`, `/api/podcasts`. Для каждого пути доступны одинаковые операции:

| Метод и путь | Операция | Успешный ответ |
| --- | --- | --- |
| `GET <путь>` | Получить список | `200 OK`, обычный JSON-массив |
| `POST <путь>` | Создать запись | `201 Created`, заголовок `Location` и созданная запись |
| `GET <путь>/{id}` | Получить запись | `200 OK`, запись |
| `PUT <путь>/{id}` | Заменить данные записи | `200 OK`, обновлённая запись |
| `DELETE <путь>/{id}` | Удалить запись | `204 No Content`, без тела |

Для `POST` и `PUT` отправляйте JSON с `Content-Type: application/json`. Примеры тел запросов:

**Статья** (`publicationDate` в формате `ГГГГ-ММ-ДД`):

```json
{"title":"Новости портала","text":"Первый выпуск новостей.","author":"Анна Иванова","publicationDate":"2026-01-01"}
```

**Видео** (`duration` в секундах):

```json
{"title":"Обзор недели","url":"https://example.com/video.mp4","duration":180}
```

**Подкаст** (`duration` эпизода в секундах):

```json
{"title":"Разговоры о медиа","episodes":[{"number":1,"title":"Введение","audioUrl":"https://example.com/episode-1.mp3","duration":600}]}
```

`PUT` для подкаста полностью заменяет список `episodes`, а не объединяет его с прежним. Номера эпизодов (`number`) должны быть уникальны в пределах подкаста. Объект в ответе содержит те же поля и `id` верхнего уровня; это же относится к каждому элементу списка.

Если запись не найдена, API возвращает `404 Not Found`; при некорректном запросе — `400 Bad Request`. Тело ошибки содержит `status` и `message`, а при наличии ошибок по полям может также содержать объект `errors` с сообщениями по полям, например:

```json
{"status":400,"message":"Validation failed","errors":{"title":"must not be blank"}}
```

## Демонстрация через curl

После запуска выполните сценарий в оболочке с установленными `curl` и `jq`. Он создаёт статью, использует её `id` для чтения и обновления, затем удаляет статью и показывает ответ `404` при повторном чтении.

```sh
(
  set -eu
  articles=http://localhost:8080/api/articles

  created=$(curl -fsS -X POST "$articles" \
    -H 'Content-Type: application/json' \
    -d '{"title":"Демо","text":"Первая версия.","author":"Анна Иванова","publicationDate":"2026-01-01"}')
  id=$(printf '%s\n' "$created" | jq -er '.id')

  curl -fsS "$articles" | jq .
  curl -fsS "$articles/$id" | jq .
  curl -fsS -X PUT "$articles/$id" \
    -H 'Content-Type: application/json' \
    -d '{"title":"Демо (обновлено)","text":"Вторая версия.","author":"Анна Иванова","publicationDate":"2026-01-01"}' | jq .
  curl -fsS -i -X DELETE "$articles/$id"
  curl -sS -i "$articles/$id"
)
```

## Демонстрация через Postman

1. Импортируйте [MediaPortal.postman_collection.json](MediaPortal.postman_collection.json) в Postman. Переменная коллекции `baseUrl` по умолчанию равна `http://localhost:8080`; отдельное окружение не требуется.
2. В Collection Runner запустите всю коллекцию или одну папку в заданном порядке: создание → список → чтение по ID → обновление → удаление. Коллекция покрывает все 15 операций и проверяет ожидаемые коды ответа.
3. При ручном запуске сначала отправьте запрос создания в нужной папке. Он сохранит `articleId`, `videoId` или `podcastId` для следующих запросов. Удаление завершает сценарий; перед повторным чтением или обновлением создайте новую запись.

## Тесты

Для запуска тестов нужны Java 21, Maven и работающий Docker. Интеграционные тесты запускают PostgreSQL через Testcontainers; заранее запускать Docker Compose не требуется.

```sh
mvn verify
```

Без Docker можно запустить те же тесты на отдельной пустой базе PostgreSQL. Укажите её URL через `TEST_DATABASE_URL` и учётные данные через `SPRING_DATASOURCE_USERNAME` и `SPRING_DATASOURCE_PASSWORD`. Flyway создаст таблицы, а интеграционные тесты будут записывать и удалять тестовые данные.
