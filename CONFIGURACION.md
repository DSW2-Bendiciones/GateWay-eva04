# Configuración API Gateway PROSALUD - Documentación Completa

## 📋 Descripción General

Este es un **API Gateway** para el sistema clínico **PROSALUD** construido con **Spring Cloud Gateway**. Actúa como punto de entrada único para todas las solicitudes, enrutándolas a los microservicios correspondientes según la ruta solicitada.

---

## 🔧 1. Dependencias Maven (pom.xml)

### Versiones Utilizadas
```xml
Spring Boot: 3.2.5
Spring Cloud: 2023.0.1
Java: 21
```

### ¿Por qué estas versiones?

- **Spring Boot 3.2.5**: Es una versión estable de Spring Boot 3.x (como solicitaste). Spring Boot 3.x es la versión actual recomendada que incluye soporte para Java 17+.
- **Spring Cloud 2023.0.1**: Es compatible con Spring Boot 3.2.x y es una versión estable que proporciona las herramientas necesarias para microservicios.
- **Java 21**: Es la última versión LTS (Long Term Support) de Java y es totalmente compatible con Spring Boot 3.x.

### Dependencia Principal: spring-cloud-starter-gateway

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-gateway</artifactId>
</dependency>
```

**¿Por qué esta dependencia?**
- Proporciona todas las herramientas necesarias para crear un API Gateway reactivo (no bloqueante)
- Incluye soporte para enrutamiento basado en predicados (rutas condicionales)
- Permite filtros personalizados y manipulación de solicitudes/respuestas
- Es la **mínima dependencia requerida** para un Gateway funcional sin Eureka

**¿Qué NO incluimos y por qué?**
- ❌ `spring-cloud-starter-netflix-eureka-client`: No la incluimos porque dijiste que **NO conectaremos con Eureka** inicialmente. El enrutamiento es directo a puertos específicos.
- ❌ `spring-cloud-starter-netflix-eureka-server`: No necesaria para este Gateway simple.

---

## 🚀 2. Clase Principal (GatewayEntradaApplication.java)

```java
@SpringBootApplication
public class GatewayEntradaApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayEntradaApplication.class, args);
    }
}
```

### ¿Por qué esta estructura?

- **@SpringBootApplication**: Anotación que marca esta clase como aplicación Spring Boot. Contiene automáticamente:
  - `@Configuration`: Para definir beans y configuraciones
  - `@ComponentScan`: Para escanear componentes
  - `@EnableAutoConfiguration`: Para activar la configuración automática

- **SpringApplication.run()**: Inicia el contexto de Spring y arranca la aplicación.

**Nota:** No necesita `@EnableEurekaClient` ni configuraciones adicionales porque el Gateway lee todo desde `application.properties`.

---

## ⚙️ 3. Configuración de Propiedades (application.properties)

### 3.1 Nombre de la Aplicación
```properties
spring.application.name=Gateway-entrada
```

**¿Por qué?**
- Identifica la aplicación en logs y monitoreo
- Es el nombre que aparecerá en servicios de descubrimiento (cuando lo conectemos con Eureka)

---

### 3.2 Puerto del Servidor
```properties
server.port=8085
```

**¿Por qué 8085?**
- El Gateway debe escuchar en un puerto diferente a los microservicios
- Por convención:
  - **8085**: API Gateway (punto de entrada)
  - **8081**: Auth Service
  - **8082**: Appointment Service (Citas)
  - Otros microservicios en puertos siguientes

---

### 3.3 Rutas del Gateway

#### **Ruta 1: Authentication Service (Auth)**

```properties
spring.cloud.gateway.routes[0].id=auth-service
spring.cloud.gateway.routes[0].uri=http://localhost:8081
spring.cloud.gateway.routes[0].predicates[0]=Path=/api/auth/**
```

**Explicación línea por línea:**

| Propiedad | Valor | Explicación |
|-----------|-------|-------------|
| `[0].id` | `auth-service` | Identificador único de esta ruta. Se usa para referencias y logs. Puede ser cualquier nombre descriptivo. |
| `[0].uri` | `http://localhost:8081` | URL destino a donde se redirigen las solicitudes que coinciden con el predicado. Aquí vive el servicio de autenticación. |
| `[0].predicates[0]` | `Path=/api/auth/**` | **Predicado** = Condición que debe cumplirse. En este caso, cualquier ruta que comience con `/api/auth/` activará esta regla. El `**` significa "cualquier subruta". |

**Ejemplo de flujo:**
```
Cliente envía: GET http://localhost:8085/api/auth/login
                              ↓
Gateway evalúa los predicados
                              ↓
¿Coincide con /api/auth/**? SÍ ✓
                              ↓
Gateway redirige a: GET http://localhost:8081/api/auth/login
                              ↓
Auth Service procesa y responde
                              ↓
Gateway devuelve respuesta al cliente
```

---

#### **Ruta 2: Appointment Service (Citas)**

```properties
spring.cloud.gateway.routes[1].id=appointment-service
spring.cloud.gateway.routes[1].uri=http://localhost:8082
spring.cloud.gateway.routes[1].predicates[0]=Path=/api/citas/**
```

**Mismo concepto que la ruta anterior, pero:**
- **ID**: `appointment-service` (nombre del microservicio)
- **URI Destino**: `http://localhost:8082` (puerto del servicio de citas)
- **Predicado**: `/api/citas/**` (cualquier ruta que empiece con `/api/citas/`)

**Ejemplo de flujo:**
```
Cliente envía: POST http://localhost:8085/api/citas/agendar
                              ↓
Gateway evalúa predicados
                              ↓
¿Coincide con /api/citas/**? SÍ ✓
                              ↓
Gateway redirige a: POST http://localhost:8082/api/citas/agendar
```

---

### 3.4 ¿Cómo funciona la sintaxis de propiedades de rutas?

**Estructura general:**
```
spring.cloud.gateway.routes[INDEX].PROPIEDAD=VALOR
```

| Elemento | Descripción |
|----------|-------------|
| `spring.cloud.gateway` | Prefijo de configuración del Gateway |
| `.routes` | Array de rutas que el Gateway manejará |
| `[0]`, `[1]` | Índice de la ruta (0 = primera ruta, 1 = segunda ruta, etc.) |
| `.id` | Nombre único para identificar la ruta |
| `.uri` | URL destino donde se enviará la solicitud |
| `.predicates[0]` | Condición que debe cumplirse (puede haber múltiples) |

**Orden de evaluación:**
- El Gateway evalúa las rutas **en orden** (primero [0], luego [1], etc.)
- **Se detiene en la primera coincidencia** (por eso el orden importa)
- Si no hay coincidencia, retorna un error 404

---

## 🏥 4. Health Controller (Verificación de Estado)

```java
@RestController
public class HealthController {
    
    @GetMapping("/health")
    public String health() {
        return "Gateway PROSALUD está corriendo satisfactoriamente ✓";
    }

    @GetMapping("/status")
    public StatusResponse status() {
        return new StatusResponse("Gateway PROSALUD", "RUNNING", "v1.0");
    }
}
```

### ¿Por qué estos endpoints?

| Endpoint | Respuesta | Caso de Uso |
|----------|-----------|------------|
| `GET /health` | Texto plano | Verificación rápida si el Gateway está activo (monitoreo básico) |
| `GET /status` | JSON estructurado | Información detallada del estado (nombre, estado, versión) |

**Estos endpoints NO pasan por el Gateway**, se ejecutan directamente en él. Son útiles para:
- ✅ Verificar que el Gateway está funcionando
- ✅ Monitoreo y alertas
- ✅ Healthchecks de Docker/Kubernetes

---

## 📊 Flujo Completo de una Solicitud

```
┌─────────────────────────────────────────────────────────────────┐
│                          CLIENTE                                │
│              http://localhost:8085/api/auth/login               │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │  API GATEWAY     │
                    │   (Puerto 8085)  │
                    └────────┬─────────┘
                             │
          ┌──────────────────┼──────────────────┐
          │                  │                  │
    ¿/api/auth/**?   ¿/api/citas/**?    ¿/health?
          │                  │                  │
          ▼                  ▼                  ▼
   ┌────────────┐    ┌──────────────┐    [Directo del Gateway]
   │Auth Service│    │Appointment   │     "Status: OK"
   │8081        │    │Service (8082)│
   └────────────┘    └──────────────┘
```

---

## 🚦 Cómo Usar Este Gateway

### 1. **Iniciar el Gateway**
```bash
mvn spring-boot:run
# O ejecuta GatewayEntradaApplication desde el IDE
```

### 2. **Verificar que está corriendo**
```bash
curl http://localhost:8085/health
# Respuesta: "Gateway PROSALUD está corriendo satisfactoriamente ✓"

curl http://localhost:8085/status
# Respuesta: {"nombre":"Gateway PROSALUD","estado":"RUNNING","version":"v1.0"}
```

### 3. **Probar enrutamiento a Auth Service** (debe estar en puerto 8081)
```bash
curl http://localhost:8085/api/auth/login
# Se redirige automáticamente a http://localhost:8081/api/auth/login
```

### 4. **Probar enrutamiento a Appointment Service** (debe estar en puerto 8082)
```bash
curl http://localhost:8085/api/citas/listar
# Se redirige automáticamente a http://localhost:8082/api/citas/listar
```

---

## 🔄 Estructura de Archivos del Proyecto

```
Gateway-entrada/
├── pom.xml                          # Dependencias Maven
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/Gateway_entrada/
│   │   │       ├── GatewayEntradaApplication.java    # Clase principal
│   │   │       └── HealthController.java             # Controlador de salud
│   │   └── resources/
│   │       └── application.properties    # Configuración del Gateway
│   └── test/
│       └── java/
│           └── .../GatewayEntradaApplicationTests.java
└── README.md                        # Este archivo
```

---

## 🛠️ Próximos Pasos (Futuro)

Cuando necesites escalar, puedes agregar:

### 1. **Integración con Eureka**
```properties
spring.cloud.discovery.enabled=true
spring.cloud.gateway.discovery.locator.enabled=true
```

### 2. **Filtros personalizados**
```java
@Component
public class LoggingFilter implements GlobalFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Lógica de filtrado
    }
}
```

### 3. **Rate Limiting**
```properties
spring.cloud.gateway.routes[0].filters[0]=RequestRateLimiter
```

### 4. **CORS (Cross-Origin)**
```properties
spring.cloud.gateway.globalcors.cors-configurations.[/**].allowed-origins=*
```

---

## 📝 Resumen de Decisiones de Diseño

| Decisión | Razón |
|----------|-------|
| Spring Cloud Gateway | Es reactivo, escalable y ligero para este caso de uso |
| Sin Eureka | Simplifica la configuración inicial; se agregará después |
| Enrutamiento por Path | Es lo más intuitivo y cubre casos de uso simples |
| Puerto 8085 | Estándar para gateways en esta arquitectura |
| Properties sobre YAML | Configuración plana y fácil de entender |
| HealthController | Permite monitoreo y verificación del estado |

---

**Versión**: 1.0  
**Fecha**: 2024  
**Sistema**: PROSALUD - API Gateway

