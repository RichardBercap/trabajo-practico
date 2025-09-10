# ARQUITECTURA DE SOFTWARE
## TRABAJO PRÁCTICO

### Nombre: Richard Berna

Suponiendo que ya se cuenta con las bases de datos warehouse, accounting  y sales

1. Contenedor mysql

```sh
docker run --name mysql-warehouse -e MYSQL_ROOT_PASSWORD=123456 -p 13306:3306 -d mysql:9
```

2. Contenedor Postgres

```sh
docker run --name postgres-db -e POSTGRES_PASSWORD=123456 -p 15432:5432 -d postgres
```

4. Levantar gateway

```sh
 cd discovery
 mvn spring-boot:run
```

5. Levantar discovery

```sh
 cd discovery
 mvn spring-boot:run
```
6. Levantar gateway

```sh
 cd discovery
 mvn spring-boot:run
```

7. Levantar discovery

```sh
 cd discovery
 mvn spring-boot:run
```

8. Levantar accounting

```sh
 cd discovery
 mvn spring-boot:run
```

8. Levantar warehouse

```sh
 cd discovery
 mvn spring-boot:run
```

9. Levantar sales

```sh
 cd discovery
 mvn spring-boot:run
```

### PRUEBAS 

```http
POST http://localhost:8088/api/sales?quantity=2
Content-Type: application/json

{
    "id": 1,
    "name": "Producto A",
    "price": 100.0,
    "stockQuantity": 50
}
```


```http
POST http://localhost:8088/api/sales?quantity=2
Content-Type: application/json

{
    "id": 1,
    "name": "Producto A",
    "price": -65.5,
    "stockQuantity": 50
}
```
