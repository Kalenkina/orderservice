# OrderService

## Жоба туралы

OrderService — тапсырыстарды басқаруға арналған Spring Boot REST API жобасы. Жүйе тапсырыстарды құру, қарау, жою, статусын өзгерту және сыртқы Payment Service арқылы төлем жасау функцияларын орындайды.

## Қолданылған технологиялар

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring Web MVC
- Spring Validation
- SpringDoc OpenAPI
- Resilience4j
- JUnit

## Жобаны іске қосу

### Талаптар

- JDK 21
- IntelliJ IDEA
- Maven Wrapper

### Іске қосу командалары

Windows:

```bash
mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
./mvnw spring-boot:run
```

Қосымша 8080 портында іске қосылады.

## API құжаттамасы

Swagger UI:

http://localhost:8080/swagger-ui/index.html

API екі нұсқаны қолдайды:

- `/api/v1/orders` — API бірінші нұсқасы.
- `/api/v2/orders` — API екінші нұсқасы.

Сонымен қатар `/orders` арқылы тапсырыстарды басқаруға болады.

## Жоба құрылымы

```text
src/main/java/com/example/orderservice/
├── client/       # Сыртқы Payment Service-пен байланыс
├── config/       # Жүйе конфигурациялары
├── controller/   # REST API контроллерлері
├── dto/          # Деректер алмасу объектілері
├── exception/    # Қателерді өңдеу
├── mapper/       # DTO түрлендіру
├── model/        # Деректер модельдері
└── service/      # Бизнес-логика
```

## Төлем сервисі

PaymentClient сыртқы Payment Service-пен REST арқылы байланысады.

- Retry — сұранысты қайта орындау.
- Circuit Breaker — сервис істемей қалған кезде сұраныстарды уақытша тоқтату.
- Timeout — жауапты күту уақытын шектеу.

Payment Service мекенжайы: `http://localhost:8081`.

## Деректерді сақтау

Қазіргі нұсқада тапсырыстар `ConcurrentHashMap` коллекциясында сақталады. Деректер бағдарлама қайта іске қосылғанда сақталмайды.

## Тесттерді іске қосу

Windows:

```bash
mvnw.cmd test
```

Linux / macOS:

```bash
./mvnw test
```

## Архитектуралық шешімдер

ADR құжаты: [`docs/ADR-003.md`](docs/ADR-003.md).

Бұл құжат REST API, API нұсқаларын қолдау, кері үйлесімділік және Payment Service тұрақтылығы туралы шешімдерді сипаттайды.

## Құжаттама картасы

| Құжат | Орналасуы | Мақсаты |
|---|---|---|
| README | `README.md` | Жобаны сипаттау және іске қосу |
| Javadoc | Java кластарында | Класс пен әдістерді түсіндіру |
| Swagger/OpenAPI | `/swagger-ui/index.html` | REST API эндпоинттерін құжаттау |
| ADR-003 | `docs/ADR-003.md` | Архитектуралық шешімдерді сипаттау |
| Конфигурация | `src/main/resources/application.properties` | Retry және Circuit Breaker параметрлері |
| API тесттері | `src/test/java/` | API жұмысы мен келісімшарттарын тексеру |
| OpenAPI JSON | `docs/openapi-v1.json` | API сипаттамасының JSON нұсқасы |

### ADR тексеру нәтижесі

ADR-003 құжаты кодпен салыстырылды. REST API, API нұсқалары, кері үйлесімділік және Payment Service тұрақтылығы бойынша шешімдер жобада жүзеге асырылған. Құжаттың статусы өзгеріссіз қалдырылды: Принято.