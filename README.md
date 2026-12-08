# Cadence Workflow Examples

A Java 21 / Spring Boot project containing a basic Cadence Hello World workflow and worker.

## Prerequisites

- Java 21
- Docker Desktop or Docker Engine with Compose
- Maven is optional; use the included `./mvnw` wrapper

## Run the example locally

### 1. Start Cadence and Cassandra

```shell
docker compose up -d
```

Wait for the containers to become healthy. Check status with:

```shell
docker compose ps
```

Cadence's local gRPC endpoint is available at `127.0.0.1:7833`. The Web UI is available at [http://localhost:8088](http://localhost:8088).

### 2. Create the test domain

Cadence examples use the `test-domain` domain. Register it if it does not already exist:

```shell
IP=$(docker compose exec -T cadence hostname -i | tr -d ' \r')
docker compose exec cadence cadence --address "$IP:7833" --transport grpc --do test-domain domain register
```

If the domain already exists, the command can be ignored. Verify it with:

```shell
docker compose exec cadence cadence --address "$IP:7833" --transport grpc --do test-domain domain describe
```

### 3. Start the Hello World worker

In one terminal, run:

```shell
./mvnw spring-boot:run \
  -Dspring-boot.run.main-class=com.pallavi.cadence_workflow_examples.GettingStarted
```

You should see the worker start on task list `HelloWorldTaskList`. Stop it with `Ctrl+C`.

The worker accepts these environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `CADENCE_HOST` | `127.0.0.1` | Cadence frontend host |
| `CADENCE_PORT` | `7833` | Cadence frontend gRPC port |
| `CADENCE_DOMAIN` | `test-domain` | Cadence domain |

### 4. Start a workflow execution

Use a second terminal to run the workflow through the Cadence CLI:

```shell
docker compose exec cadence cadence --address "$IP:7833" --transport grpc --do test-domain workflow start \
  --tasklist HelloWorldTaskList \
  --workflow_type HelloWorld::sayHello \
  --execution_timeout 3600 \
  --input '"World"'
```

The worker terminal should log:

```text
Hello World!
```

Start another execution:

```shell
docker compose exec cadence cadence --address "$IP:7833" --transport grpc --do test-domain workflow start \
  --tasklist HelloWorldTaskList \
  --workflow_type HelloWorld::sayHello \
  --execution_timeout 3600 \
  --input '"Cadence"'
```

### 5. Inspect workflow activity

List workflow executions:

```shell
docker compose exec cadence cadence --address "$IP:7833" --transport grpc --do test-domain workflow list
```

You can also open [http://localhost:8088](http://localhost:8088) and select the `test-domain` domain to inspect executions and history.

## Run tests

```shell
./mvnw test
```

## Stop local services

```shell
docker compose down
```

To remove the local Cassandra data as well:

```shell
docker compose down -v
```

## Troubleshooting

- `Connection refused: 127.0.0.1:7833`: Cadence is not running or is still starting. Run `docker compose ps` and `docker compose logs cadence`.
- `Could not find domain test-domain`: Register the domain using the command in step 2.
- `Spring Boot` starts instead of the worker: Include the `-Dspring-boot.run.main-class=...GettingStarted` argument.
