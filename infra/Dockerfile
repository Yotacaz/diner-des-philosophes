# syntax=docker/dockerfile:1
# the context of build should be the root ! wont work otherwise
FROM maven:3.10-eclipse-temurin-25-alpine AS build
ARG MODULE
ARG JAR_PATTERN=*.jar
WORKDIR /build
COPY . .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -pl ${MODULE} -am clean package -DskipTests
# pl = only {module}, -am = also make construct intern depencies 
FROM eclipse-temurin:25-jre
ARG MODULE
ARG JAR_PATTERN=*.jar
WORKDIR /app
RUN useradd -m app && mkdir -p /app/data && chown -R app:app /app
COPY --from=build /build/${MODULE}/target/${JAR_PATTERN} ./app.jar
USER app
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]