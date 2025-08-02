# GitHub Repository Information

## Description

A simple REST API application written in Java 21 and Spring Boot 3.5.4 that allows fetching a GitHub user's public repositories (excluding forks) along with their branches and the latest commit SHAs.

The API uses the public GitHub REST API v3 (https://docs.github.com/en/rest).

---

## How to run an application?

Assuming you already have JDK 21 and Maven installed:

```bash
./mvnw spring-boot:run
```

Afterwards, an application will be available at `http://localhost:8080`

---

## Endpoint API

````
GET /repositories/{username}
````

Returns a list of the user's public repositories (excluding forks) along with their branches and the SHA of the latest commits.

Example:
````
[
  {
    "repositoryName": "AI-and-Knowledge-Engineering",
    "ownerLogin": "TheRealDarZen",
    "branches": [
      {
        "branchName": "main",
        "lastCommitSha": "32a5286dba013667fd438421860cbbb0b2d695e8"
      }
    ]
  },
  ...
]
````

---

## Error handling

In case user does not exist:

````
GET http://localhost:8080/repositories/nonexistentuser123
````

Response:

````
{
  "status": 404,
  "message": "User not found"
}
````

---

## Technology

- Java 21
- Spring Boot 3.5.4
- RestTemplate
- Maven
- GitHub REST API v3

---

## Integration Test

This project includes a single integration test located in `com.example.atipera_task.test.GitHubTest`.  
The test verifies the **happy path** for the `/repositories/{username}` endpoint.

### What it tests:
- HTTP 200 OK status for a valid GitHub user (`TheRealDarZen`)
- The response body is not null and contains at least one repository
- Each repository contains:
    - a valid `repositoryName`
    - an `ownerLogin` equal to the input username
    - a list of branches
- Each branch contains:
    - a non-null `branchName`
    - a non-null `lastCommitSha`

### How to run the test:

```bash
./mvnw test
```