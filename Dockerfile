FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/api*.jar app.jar

EXPOSE 8080

# HEALTHCHECK para validar el estado de la app
HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# Crear usuario no root
RUN addgroup --system appgroup && adduser --system --ingroup appgroup appuser
USER appuser

ENTRYPOINT ["java", "-jar", "app.jar"]