# Dog adoption helper (Part 2)

A small distributed app that helps a future owner pick a dog breed and contact a breeder. Browse breeds with real photos from the public Dog CEO API, take a quiz that suggests the 3 best breeds, and send an inquiry that is confirmed by email.

| Service | Port | Job |
| --- | --- | --- |
| breed-service | 8081 | Web page and breed REST API; calls the Dog CEO API |
| match-inquiry-service | 8082 | Quiz matching and inquiries; publishes each inquiry to RabbitMQ |
| notification-worker | (none) | Listens to RabbitMQ; sends the email or writes a log line, and writes an audit line |
| RabbitMQ | 5672, 15672 | Message broker |
| Mailpit | 8025 | Test inbox that catches the emails |

## Requirements

- Docker Desktop, running
- Internet access (for the Dog CEO API and the first image downloads)

To run the tests: IntelliJ IDEA and JDK 17 or newer.

## Run the app

In this `dog_adoption` folder:

```
docker compose up --build
```

The first build takes a few minutes, because Maven downloads the libraries inside Docker. Then open:

- Web page: http://localhost:8081
- Test inbox (emails): http://localhost:8025
- RabbitMQ dashboard: http://localhost:15672 (user `guest`, password `guest`)

Stop everything with `docker compose down`.

To see that the queue keeps messages when the worker is down: run `docker compose stop notification-worker`, send an inquiry on the page (it still says sent), check that no email has arrived, then run `docker compose start notification-worker` and watch the email appear.

## Run the tests

In IntelliJ, open each service folder as a Maven project, then open its `src/test/java/.../CompleteTestSuite.java` and click the green run arrow next to the class. It runs every unit and acceptance test of that service.

- breed-service and match-inquiry-service: no network or Docker needed; Dog CEO, breed-service and RabbitMQ are faked.
- notification-worker: needs Docker running, because its acceptance tests start a throwaway RabbitMQ (Testcontainers).

## Docs

- [docs/design.md](docs/design.md): context, requirements, use cases, architecture, design patterns, UML
- [docs/refactoring.md](docs/refactoring.md): refactoring summary and how the code works from request to response
- [uml/](uml/): PlantUML sources and rendered diagrams
- [../docs/prompts.md](../docs/prompts.md): prompts used with Claude Code
