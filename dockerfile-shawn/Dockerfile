# Stage 1: Build with Maven
# FROM maven:3.9-amazoncorretto-25-alpine AS builder   # Imágen no oficial (ligero)
# FROM maven:eclipse-temurin AS builder                # Imágen oficial (pesado)
FROM williamsmanrique/maven:3.9-amazoncorretto-25-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run with Java
# FROM eclipse-temurin:25-jre-alpine  # Imágen no oficial (ligero)
# FROM openjdk:12-ea-25-jdk-oracle    # Imágen oficial (pesado)
FROM williamsmanrique/eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]


# CONSTRUIR UNA IMÁGEN MEDIANTE UN Dockerfile EN UNA CARPETA
# docker build -t williamsmanrique/springboot-sqlserver:1.0 -f dockerfile-shawn/Dockerfile .

# EJECUTAR Y SUBIR TU IMÁGEN GENERADA A DOCKERHUB
# docker run -d --name springboot-sqlserver -p 8085:8085 williamsmanrique/springboot-sqlserver:1.0
# docker push williamsmanrique/springboot-sqlserver:1.0


# Haz esto: # docker stop sql-server
# ERROR 1 — Puerto 1433 ocupado Eliminarlo
# docker rm sqlserver


# DESCARGAR Y SUBIR MAVEN A TU USUARIO DOCKERHUB
# docker pull maven:3.9-amazoncorretto-25-alpine

# docker tag 201b9f6658d3 williamsmanrique/maven:3.9-amazoncorretto-25-alpine
# docker push williamsmanrique/maven:3.9-amazoncorretto-25-alpine


# DESCARGAR Y SUBIR JDK25 A TU USUARIO DOCKERHUB
# docker pull eclipse-temurin:25-jre-alpine
# docker tag c707c0d18cb9 williamsmanrique/eclipse-temurin:25-jre-alpine
# docker push williamsmanrique/eclipse-temurin:25-jre-alpine


# EJECUTAR UN CONTENEDOR SQL SERVER MEDIANTE COMANDO
#  docker run -e "ACCEPT_EULA=Y" -e "SA_PASSWORD=Arona@123!" -p 1433:1433 --name sqlserver -d williamsmanrique/sql-server:2022
