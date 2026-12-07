

# Docker CLI Commands

1. Build the Docker Image using the provided `Dockerfile`

```
docker build -t <image-name> .
```

2. Run the container using the created image

```
docker run -d -p 8080:8080 \
-e QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://host.docker.internal:5432/<db-name> \
-e QUARKUS_DATASOURCE_USERNAME=<db_user_name> \
-e QUARKUS_DATASOURCE_PASSWORD=db_password> \
--name <container_name> <image_tag>
  ```