# 🐾 SOS Pet

A web app for animal protection. Shelters and protectors list animals for adoption, people apply to adopt them, and anyone can report a lost, found or mistreated animal.

| Animals available for adoption | Reporting an animal |
| --- | --- |
| ![Animal list](docs/animals.png) | ![Report form](docs/report.png) |

## Features

- **Accounts and roles:** sign-up and login with JWT. There are four roles: adopter, shelter, protector and admin.
- **Animals:** shelters and protectors register animals, and visitors browse them with filters.
- **Adoptions:** adopters send an application for an animal, and the shelter reviews and approves or rejects it.
- **Reports:** report a lost, found or abused animal, with an urgency level.
- **Security:** passwords hashed with BCrypt, protected routes and input validation on the API.

## Tech stack

| Part | Stack |
| --- | --- |
| Back end (`sos-pet-backend`) | Java 17, Spring Boot 3.2, Spring Security with JWT, Spring Data JPA, Bean Validation, Lombok |
| Database | H2 in memory for development, MySQL for production |
| Front end (`sos-pet-frontend`) | Angular 17, Bootstrap 5.3, Bootstrap Icons, RxJS |

## Running it locally

You need Java 17, Maven and Node.js.

**Back end**

```bash
cd sos-pet-backend
mvn spring-boot:run
```

The API runs at `http://localhost:8080/api`, and the H2 console is at `http://localhost:8080/api/h2-console`.

**Front end**

```bash
cd sos-pet-frontend
npm install
npm start
```

The app opens at `http://localhost:4200`. Calls to `/api` are sent to the back end through `proxy.conf.json`.

## Project structure

```
sos-pet-backend/    Spring Boot REST API
sos-pet-frontend/   Angular app (adoptions, animals, auth, dashboard, reports)
```
