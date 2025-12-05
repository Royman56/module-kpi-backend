# 📊 Módulo Backend KPI - Recolección y Exportación de Métricas

Este módulo es responsable de recolectar métricas desde la API de [Plausible](https://plausible.io/), procesarlas, exportarlas usando [OpenTelemetry Collector](https://opentelemetry.io/docs/collector/), almacenarlas temporalmente con [Prometheus](https://prometheus.io/) y visualizarlas en dashboards con [Grafana](https://grafana.com/).

Además, se programó un proceso automático que genera archivos `.csv` con los KPIs habilitados, separados por categoría, y los envía a un servidor FTP configurado. Todo esto ocurre diariamente en horarios de baja carga.

- **Swagger UI**: Una vez que la aplicación esté en ejecución, puedes acceder a la documentación de la API en:
    - [Swagger UI - Local](http://localhost:8080/api/v1/swagger-ui/index.html)
---

## 🚀 Funcionalidades Principales

### 1. Recolección de Métricas

- Las métricas se obtienen de la API oficial de **Plausible** usando configuraciones guardadas en la base de datos (`plausible_metric_config` y `plausible_dimensions`).
- Las métricas disponibles son:
    - Número de accesos por hora(Number of accesses per hour)
    - Accesos exitosos y fallidos por hora(Number of accesses successful per hour / Number of accesses failed per hour)
    - Visitas por usuario(Visits per user)
    - Accesos simultáneos(Simultaneous accesses)
    - Duración por vista y en el portal(Duration of stay on the portal / Duration of stay per view)
    - Tasa de conversión(Conversion rate)
    - Tasa de rebote(Bounce rate)
    - Tipo de dispositivo(Device type)

### 2. Exportación con OpenTelemetry

- Se utiliza **OpenTelemetry Collector** para enviar las métricas recolectadas hacia **Prometheus**.
- Las métricas son configurables y personalizables por categoría/KPI.

### 3. Visualización en Grafana

- **Grafana** consulta a **Prometheus** como fuente de datos para presentar los KPIs recolectados en dashboards personalizados.

### 4. Generación Automática de Archivos CSV

- Un **scheduler diario** exporta los KPIs habilitados en archivos CSV organizados por **categoría**.
- Los archivos generados tienen el siguiente formato:

  | Time                | KPI_1                   | KPI_2                   | ... |
    |---------------------|--------------------------|--------------------------|-----|
  | 2025-04-01 17:13:00 | valor correspondiente    | valor correspondiente    | ... |

- El nombre del archivo incluye la categoría y una marca de tiempo, por ejemplo:  
  `Duration_of_stay_20250408_100600.csv`

### 5. Envío al Servidor FTP

- Los archivos `.csv` se envían automáticamente a un **servidor FTP** cuya configuración se almacena en la base de datos (`ftpserver`).
- El proceso se realiza en segundo plano y cuenta con manejo de errores y reintentos usando **Resilience4j**.

---

## ⚙️ Arquitectura del Módulo

Este módulo sigue principios de **arquitectura hexagonal**, desacoplando los servicios internos de las integraciones externas:

```
┌─────────────────────────────┐
│         Scheduler           │◄── Configurable vía cron
└────────────┬────────────────┘
             ▼
   ┌──────────────────────┐
   │   KPI Application    │
   └────────────┬─────────┘
                ▼
     ┌────────────────────┐
     │ External API Port  │◄─┐
     └─────┬──────────────┘  │
           ▼                 │
   ┌─────────────┐     ┌────────────┐
   │ Plausible   │     │ Grafana API│
   └─────────────┘     └────────────┘
```

### Diagrama de arquitectura

![architecture.png](src/main/resources/images/architecture.png)

### Flujo de la API

![kpi-sequence-diagram.png](src/main/resources/images/kpi-sequence-diagram.png)

## Configuración de Base de Datos

La base de datos define la configuración de fuentes de datos, servidores FTP, KPIs, métricas disponibles y su organización en categorías.

### Diagrama de base de datos

![diagram.png](src/main/resources/images/diagram.png)

## Estructura de tablas

- `data_source`: Define la fuente de datos (token, URL).
- `data_output`: Define el formato de salida (ej. `.csv`).
- `ftpserver`: Configura el servidor FTP.
- `category`: Categorías de KPIs (ej. Accesos, Dispositivos).
- `kpi`: KPIs configurados con su categoría y estado (habilitado o no).
- `plausible_metric_config`: Configuración para llamadas a la API de Plausible (site, rango de fechas).
- `plausible_dimensions`: Filtros o dimensiones adicionales configuradas.
- `plausible_metrics`: Métricas disponibles por configuración.
- `kpi_metrics`: Asociación de métricas con un KPI.

---

## 📌 Tecnologías Usadas

- **Java 21**
- **Spring Boot 3.3.4**
- **ThreadPoolTaskScheduler**
- **OpenTelemetry Collector**
- **Prometheus**
- **Grafana**
- **Resilience4j**
- **Apache Commons CSV**
- **FTPClient**

---

## 📋 Consideraciones Finales

- Toda la configuración del sistema (frecuencia, FTP, formato de salida, sitios de Plausible) es gestionada a través de base de datos.
- Solo se generan archivos para KPIs que estén marcados como habilitados (`status = true`).
- La estructura permite fácil escalabilidad en caso de agregar más fuentes de datos o tipos de exportación.

### Endpoints

Ejemplos de llamadas a la API utilizando `curl`:

- Obtener todos los KPIs:
  ```bash
  curl --location 'http://localhost:8080/api/v1/kpis?page=0&size=20'
  ```

  ```bash
  curl --location 'http://localhost:8080/api/v1/categories?page=0&size=20'
  ```

  ```bash
  curl --location 'http://localhost:8080/api/v1/summary/1'
  ```

## Prerrequisitos

- Docker y Docker Compose instalados en el sistema.
- Java 17 o superior.
- Configuración de variables de entorno para la conexión a la base de datos PostgreSQL.

## Configuración Inicial

1. Configurar Variables de Entorno
   Después de iniciar la base de datos, configura las siguientes variables de entorno para que la aplicación pueda conectarse a PostgreSQL:

    POSTGRES_URL: URL de conexión JDBC a PostgreSQL. Ejemplo: jdbc:postgresql://localhost:5432/tu_base_de_datos
    POSTGRES_USERNAME: Nombre de usuario de la base de datos PostgreSQL.
    POSTGRES_PASSWORD: Contraseña del usuario de la base de datos PostgreSQL.

2. Ejecutar la Aplicación

3. Cambiar el Modo de Inicialización de SQL
   Después de la primera ejecución exitosa de la aplicación, modifica el archivo application.yml
   para evitar que los datos iniciales se recarguen cada vez que se reinicie la aplicación.
   Cambia la configuración sql.init.mode a never para evitar errores de duplicación de datos al reiniciar.

## Variables de entorno
```CRYPTO_IV=43oA3YbeF6/UDUkCMXhF7A==;CRYPTO_KEY=R0kQgfwsAs64xEoINIUhy8s0tda0tFXjhKAlQwOlEZ0=;EXTERNAL_API_TOKEN=wvFSYbHPC3dQeBHbT3oWnrdoDcpZV3HftgOUAGjyJpLdBY0Vg5AImtCOjp7pzmIf;EXTERNAL_API_URL=http://localhost:8000/api/v2/query;EXTERNAL_SITE_ID=gs3-demo.com;POSTGRES_PASSWORD=contraseña;POSTGRES_URL=jdbc:postgresql://localhost:5435/monitoreo;POSTGRES_USERNAME=usuario```

---

## 🧪 Pruebas Locales

Para pruebas locales:

1. Cambiar el cron en `application.yml` a un valor más frecuente:
   ```yaml
   scheduler:
     ftpCron: "0 */5 * * * *" # cada 5 minutos
   ```

2. Ajustar `ftpService.uploadFile()` para guardar en local temporalmente.

---

