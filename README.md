# TP5 - Bank Service Multi Connector

Framework JEE et Architecture Microservices
EMSI Rabat - 5IIR DDSI
Meryem EL HERHARI

## Technologies
- Java 17
- Spring Boot 3.1.5
- Spring Data JPA
- H2 Database
- REST et Swagger
- GraphQL
- SOAP et Apache CXF
- gRPC et Protobuf

## Projet de base fourni dans le sujet
https://github.com/abbouformations/bank-service-graphql

## Endpoints
- REST: http://localhost:8094/api/customers
- Swagger: http://localhost:8094/swagger-ui/index.html
- GraphQL: http://localhost:8094/graphql
- SOAP: http://localhost:8094/api/soap/BankService?wsdl
- gRPC: localhost:4444
- H2: http://localhost:8094/h2

## Execution
mvnw.cmd clean package
java -jar target/bank-service-multi-connector-0.0.1-SNAPSHOT.jar
