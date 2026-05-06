# GIAI DOAN 1: Build code (Su dung image co san Maven va JDK)
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
# Copy file cau hinh Maven truoc de cache dependencies (tang toc build lan sau)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy toan bo code va build
COPY src ./src
RUN mvn clean package -DskipTests

# GIAI DOAN 2: Tao image chay ung dung (Chi dung JRE cho nhe)
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN addgroup --system javauser && adduser --system --ingroup javauser javauser

# Lay file JAR tu Giai doan 1 sang
COPY --from=build /app/target/product-service-0.0.1-SNAPSHOT.jar app.jar

RUN chown javauser:javauser app.jar
USER javauser

EXPOSE 8082

ENTRYPOINT ["java", \
			"-XX:+UseContainerSupport", \
			"-XX:MaxRAMPercentage=75.0", \
			"-jar", \
			"app.jar", \
			"--spring.config.location=file:/app/config/application.properties"]