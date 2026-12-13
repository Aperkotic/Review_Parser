# Review Parser — Многопоточный сервис сбора отзывов

Данный проект представляет собой Spring Boot приложение (MVC), демонстрирующее современные практики конкурентного программирования: кастомные пулы потоков, планировщики задач, демон-потоки для логирования и параллельную обработку данных.

## Требования для запуска
- Установленная Java 21 (проверить можно командой `java -version`).
- Установленный Git (для клонирования).
- Maven не требуется, так как в проект встроен Maven Wrapper (`mvnw`).

## Как запустить без IntelliJ IDEA (через терминал/командную строку)

1. Откройте терминал (или командную строку на Windows) и склонируйте репозиторий:
   git clone https://github.com/Aperkotic/Review_Parser
   cd review-parser

2. Запустите приложение. В зависимости от вашей ОС используйте одну из команд:

   Для Linux / macOS:
   chmod +x mvnw
   ./mvnw spring-boot:run

   Для Windows (CMD или PowerShell):
   .\mvnw.cmd spring-boot:run

3. Дождитесь появления в консоли строки `Started ReviewParserApplication in ... seconds`. Приложение готово к работе на порту 8080.

## Как проверить работоспособность (для проверяющего)

При старте приложение автоматически заполняет базу H2 пятью тестовыми отзывами (благодаря SeedConfig).

### 1. Получение отзывов с фильтрацией и сортировкой (GET)
Откройте в браузере или используйте curl:
http://localhost:8080/api/answer

Параметры фильтрации:
http://localhost:8080/api/answer?minRating=4&sortBy=rating&page=0&size=5
- minRating — минимальный рейтинг (например, 4).
- author — фильтр по имени автора.
- sortBy — сортировка (date, rating, author).
- page / size — пагинация.

### 2. Запуск многопоточного парсинга (POST)
Отправьте POST-запрос (например, через Postman, Insomnia или curl):

curl -X POST http://localhost:8080/api/parse -H "Content-Type: application/json" -d '{"url": "https://example.com/product/123"}'

Ожидаемый ответ: 202 Accepted с JSON {"status":"accepted","saved":10,"url":"..."}.
Примечание: Парсер использует WebClient. Если внешний API недоступен, сработает fallback-генератор мок-данных, и сервис не упадет.

### 3. Проверка H2 Console
В браузере перейдите: http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:reviewdb
- User Name: sa
- Password: (оставьте пустым)

### 4. Проверка логов демон-потока
В корне проекта после запуска создается файл parser-daemon.log. Откройте его — там будут записи о работе парсера и планировщика.

## Архитектура и многопоточность (по критериям)
- ExecutorService: Кастомный ThreadPoolExecutor (config/ExecutorConfig.java).
- @Scheduled: Планировщик задач каждую минуту (config/SchedulerConfig.java).
- parallelStream: Параллельная фильтрация и сортировка (service/AnswerService.java).
- Демон-потоки + BlockingQueue: Асинхронное логирование (util/DaemonLogger.java).
- Межсервисное взаимодействие: WebClient (service/ParserService.java).
- Хранилище: Встроенная БД H2 + Spring Data JPA.

## Запуск тестов
Для проверки unit-тестов выполните:
./mvnw test
(Для Windows: mvnw.cmd test)
