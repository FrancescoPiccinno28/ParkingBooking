# ParkingBooking — microservice platform for parking reservations

Course project for *Service Architecture Design* (Progettazione di Architetture di Servizi, A.Y. 2024/25), University of Salento.

A parking booking platform built as a set of independent **Spring Boot microservices** (Java 21). Each service owns its **MongoDB** database, exposes a REST API secured with **JWT**, and coordinates with the others through **RabbitMQ** messaging, using a **saga pattern** (topic exchange, commands and events) for operations that span several services, such as booking a parking spot and paying for it. Users interact through a **React** web app and a **React Native (Expo)** mobile app that call the backend through **AWS API Gateway**.

## Components

| Folder | Description |
| --- | --- |
| `UserService/` | Registration, login and JWT issuing; user management |
| `ParkingService/` | Parking areas and spots, availability |
| `BookingService/` | Reservations; drives the booking saga |
| `PaymentService/` | Payments for reservations |
| `WalletService/` | User wallet and token balance |
| `ReviewService/` | Reviews of parking areas |
| `WebApp/` | React web client |
| `MobileApp/` | React Native (Expo) mobile client |

## Technologies

- **Backend:** Java 21, Spring Boot 3.4 (Web, WebFlux, Security, Data MongoDB, AMQP), JJWT, Gradle
- **Messaging:** RabbitMQ (topic exchanges, saga orchestration with commands and events)
- **Data:** one MongoDB instance per service
- **Deployment:** Docker Compose on a shared container network; GitLab CI/CD pipelines (test, build, deploy to AWS)
- **Testing:** JUnit, Spring Security Test, JaCoCo coverage reports
- **Frontend:** React (web), React Native with Expo (mobile)

## Running a service locally

Each backend service has its own `docker-compose.yml` (service + MongoDB):

```bash
cd BookingService
./gradlew build
docker network create shared-net   # only the first time
docker compose up
```

## Notes

The code was originally developed on GitLab, one repository per service, and is collected here in a single repository. Build outputs and IDE files are not included.
