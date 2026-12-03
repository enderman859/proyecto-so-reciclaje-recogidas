# Imagen base: Linux + Java 27 (solo para ejecutar), la misma versión del proyecto
FROM eclipse-temurin:27-jre

# Carpeta de trabajo dentro del contenedor
WORKDIR /app

# Copiar el JAR y llamarlo app.jar
COPY target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
