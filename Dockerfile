# Runs the test suite inside a container (used by docker-compose.yml)
FROM maven:3.9-eclipse-temurin-21

WORKDIR /tests

# 1. download every library first, so this layer is cached between builds
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# 2. then copy the code
COPY src ./src
COPY suites ./suites

# the browsers run on Selenium Grid, so the tests use the "docker" environment
ENV ENV=docker
CMD ["mvn", "-B", "test", "-Dsuite=suites/cross-browser.xml"]
