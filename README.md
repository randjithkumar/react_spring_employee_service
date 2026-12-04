# Employee Service
### Microservice to interact with the employee-crud reactjs app.
### Runs with Spring Boot 4.2.0 using JDK 21.
=======

## Covered in Lesson 10, 11



## Running Docker before running Spring Boot
```
    docker compose up -d
    docker compose -f docker-compose.keycloak.yml up -d
    docker ps   
```

## Keycloak Authentication and Authorisation Management

```
    docker start employee-keycloak
    mvn clean spring-boot:run
```


## Docker-Database Connectivity and Changes
```DB Table Data Seed:
 docker exec -it employee-postgres psql -U employee_user -d employee_db;
 \dt
 INSERT INTO employees (
    id,
    name,
    email,
    department
)
SELECT
    gen_random_uuid(),
    'Performance Employee ' || n,
    'perf-test-' || n || '@example.com',
    (ARRAY[
         'IT',
     'Finance',
     'HR',
     'Engineering',
     'Operations'
         ])[1 + (n % 5)]
FROM generate_series(1, 1000) AS n
WHERE (SELECT COUNT(*) FROM employees) < 10
ON CONFLICT (email) DO NOTHING;
```

## Docker Troubleshooting Commands

```
    docker compose ps
    
    docker compose logs --tail=100
    
    docker compose logs -f keycloak
    
    docker compose logs -f employee-service
    
    docker compose logs -f employee-web
    
    docker stats
    
    docker image ls
    
    docker volume ls
    
    docker network ls
    
    docker system df

```
