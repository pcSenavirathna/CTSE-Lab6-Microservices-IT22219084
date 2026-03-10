# Microservices Lab - Event-Driven Architecture with Kafka (KRaft)

## Architecture Overview

This project demonstrates an event-driven microservices architecture using Apache Kafka with KRaft mode (without Zookeeper).

### Services

1. **API Gateway** (Port 8080)
   - Routes requests to microservices
   - Routes configured for: `/orders/**`, `/inventory/**`, `/billing/**`

2. **Order Service** (Port 8081)
   - REST endpoint: `POST /orders`
   - Publishes order events to Kafka topic: `order-topic`
   - Acts as Kafka producer

3. **Inventory Service** (Port 8082)
   - Consumes order events from Kafka topic: `order-topic`
   - Consumer group: `inventory-group`
   - Updates inventory stock when orders are placed

4. **Billing Service** (Port 8083)
   - Consumes order events from Kafka topic: `order-topic`
   - Consumer group: `billing-group`
   - Generates invoices when orders are placed

5. **Kafka Broker** (Port 9092)
   - Running in KRaft mode (controller + broker)
   - No Zookeeper required

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose

## Running the Application

### Step 1: Start Kafka

```powershell
docker-compose up -d
```

This will start Kafka in KRaft mode on port 9092.

### Step 2: Start Microservices

Open separate terminal windows for each service and run:

```powershell
# Terminal 1 - Order Service
cd order-service
.\mvnw.cmd spring-boot:run

# Terminal 2 - Inventory Service
cd inventory-service
.\mvnw.cmd spring-boot:run

# Terminal 3 - Billing Service
cd billing-service
.\mvnw.cmd spring-boot:run

# Terminal 4 - API Gateway
cd api-gateway
.\mvnw.cmd spring-boot:run
```

### Step 3: Test the System

Send a POST request to create an order via the API Gateway:

```powershell
curl -X POST http://localhost:8080/orders `
  -H "Content-Type: application/json" `
  -d "{'product': 'Laptop', 'quantity': 2, 'customer': 'John Doe'}"
```

Or directly to the Order Service:

```powershell
curl -X POST http://localhost:8081/orders `
  -H "Content-Type: application/json" `
  -d "{'product': 'Laptop', 'quantity': 2, 'customer': 'John Doe'}"
```

### Expected Output

You should see console logs in:

1. **Order Service**: "Order Service published event to Kafka topic: order-topic"
2. **Inventory Service**: "Inventory Service received order: {...}" and "Inventory Service updated stock."
3. **Billing Service**: "Billing Service received order: {...}" and "Billing Service generated invoice."

## Event Flow

```
Client → API Gateway (8080) → Order Service (8081)
                                     ↓
                              [Kafka: order-topic]
                                     ↓
                    ┌────────────────┴────────────────┐
                    ↓                                 ↓
          Inventory Service (8082)        Billing Service (8083)
```

## Kafka Configuration Details

### KRaft Mode (Consensus)
- **CLUSTER_ID**: MkU3OEVBNTcwNTJENDM2Qk
- **Node Role**: broker + controller combined
- **Quorum Voters**: 1@kafka:9093
- **Replication Factor**: 1 (suitable for development)

### Topic
- **Name**: order-topic
- **Auto-created** by Spring Kafka when first message is published

## Stopping the Application

1. Stop each microservice with `Ctrl+C`
2. Stop Kafka: `docker-compose down`

## Troubleshooting

### Kafka Connection Issues
- Ensure Docker is running
- Check Kafka is listening on port 9092: `docker ps`
- Verify Kafka logs: `docker logs kafka`

### Service Cannot Start
- Check if port is already in use
- Verify Kafka is running before starting services
- Check application logs for detailed error messages

## Configuration Files

- `docker-compose.yml` - Kafka KRaft configuration
- `api-gateway/src/main/resources/application.yml` - Gateway routes
- `order-service/src/main/resources/application.properties` - Kafka producer config
- `inventory-service/src/main/resources/application.yml` - Kafka consumer config
- `billing-service/src/main/resources/application.yml` - Kafka consumer config

