# Bank Services

## Requisitos

- Docker Desktop corriendo
- Java 17
- Git Bash (Windows) o Terminal (Mac)

---

## Arrancar

```bash
bash start.sh
```

Levanta Postgres, compila y arranca los dos servicios:

- customer-service → http://localhost:8081/swagger-ui.html
- account-service → http://localhost:8083/swagger-ui.html

Los logs quedan en `logs/`. Para parar solo los servicios Java, **CTRL+C**.

---

## Parar todo

```bash
bash stop.sh
```
