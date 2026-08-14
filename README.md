# AWS Microservices Order Processing System

A cloud-native microservices-based order processing system built using
Spring Boot, Docker, Amazon ECS, Amazon RDS, Amazon ElastiCache (Valkey),
AWS Cloud Map, Amazon SNS, Amazon SQS, AWS Lambda, and Amazon SES.

The project demonstrates service discovery, containerized microservices,
database persistence, caching, asynchronous event processing, and
serverless email notification.

---

## Architecture

```text
                         ┌─────────────────┐
                         │     Postman     │
                         └────────┬────────┘
                                  │
                                  ▼
                         ┌─────────────────┐
                         │    Order API    │
                         │  Spring Boot    │
                         │   ECS Service   │
                         └───────┬─────────┘
                                 │
                    ┌────────────┴────────────┐
                    │                         │
                    ▼                         ▼
             ┌─────────────┐          ┌──────────────┐
             │ RDS MySQL   │          │ Valkey       │
             │ Persistence │          │ ElastiCache  │
             └─────────────┘          └──────────────┘
                                  
                                 │
                         AWS Cloud Map
                                 │
                                 ▼
                         ┌─────────────────┐
                         │  Order Worker   │
                         │  Spring Boot    │
                         │   ECS Service   │
                         └────────┬────────┘
                                  │
                            Generate OTP
                                  │
                                  ▼
                         ┌─────────────────┐
                         │   Amazon SNS    │
                         │  Order Topic    │
                         └────────┬────────┘
                                  │
                               Fan-out
                                  │
                                  ▼
                         ┌─────────────────┐
                         │   Amazon SQS    │
                         │   Order Queue   │
                         └────────┬────────┘
                                  │
                             Event Source
                                  │
                                  ▼
                         ┌─────────────────┐
                         │  AWS Lambda    │
                         │ Email Function │
                         └────────┬────────┘
                                  │
                                  ▼
                         ┌─────────────────┐
                         │   Amazon SES    │
                         │   OTP Email     │
                         └────────┬────────┘
                                  │
                                  ▼
                              Customer
