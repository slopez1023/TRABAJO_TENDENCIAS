# 🚀 Order Router MVP - Enrutador de Órdenes Multiárea

Sistema de gestión de órdenes con enrutamiento automático, temporizador SLA y estados multicapa.

## 📋 Requisitos Previos

- **Java**: 17 o superior ([descarga](https://adoptium.net/))
- **Maven**: 3.8+ (incluido en IntelliJ IDEA Ultimate)
- **PostgreSQL**: 14+ (o usar Docker Compose incluido)
- **IntelliJ IDEA Ultimate**: 2023.x o superior

## ⚙️ Configuración en ≤5 Pasos

### 1️⃣ Clonar el repositorio
```bash
git clone https://github.com/tu-usuario/order-router-mvp.git
cd order-router-mvp
```

### 2️⃣ Configurar variables de entorno
```bash
# Copiar archivo de ejemplo
cp .env.example .env

# Editar .env con tus credenciales de PostgreSQL
# Mínimo requerido: DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD
```

### 3️⃣ Iniciar base de datos (opción A: Docker)
```bash
docker-compose up -d
# Esperar 10 segundos para que PostgreSQL inicie
```

**Opción B: PostgreSQL local**
```sql
-- Ejecutar en psql o pgAdmin
CREATE DATABASE order_router_db;
```

### 4️⃣ Compilar y ejecutar desde IntelliJ IDEA
1. Abrir el proyecto en IntelliJ (`File → Open → seleccionar carpeta`)
2. Esperar a que Maven descargue dependencias (ver barra inferior)
3. Configurar variables `.env` en Run Configuration:
    - `Run → Edit Configurations → Environment Variables → cargar desde .env`
4. Ejecutar `OrderRouterApplication` (botón ▶️ verde)

**O desde terminal:**
```bash
mvn spring-boot:run
```

### 5️⃣ Verificar funcionamiento
```bash
# Abrir navegador en:
http://localhost:8080

# O probar endpoint de salud:
curl http://localhost:8080/api/health
# Respuesta esperada: {"status":"UP"}
```

## 🔧 Variables de Entorno (.env)

Ver archivo `.env.example` para lista completa. **Mínimas requeridas:**

| Variable | Descripción | Ejemplo |
|----------|-------------|---------|
| `DB_HOST` | Host de PostgreSQL | `localhost` |
| `DB_PORT` | Puerto de PostgreSQL | `5432` |
| `DB_NAME` | Nombre de base de datos | `order_router_db` |
| `DB_USER` | Usuario de DB | `postgres` |
| `DB_PASSWORD` | Contraseña de DB | `admin123` |
| `N_SEG` | Segundos antes de timeout | `300` |
| `SLA_SEG` | Segundos de SLA por área | `600` |

## 🧪 Ejecutar Pruebas
```bash
# Todas las pruebas
mvn test

# Solo pruebas unitarias
mvn test -Dtest=*UnitTest

# Solo pruebas de integración
mvn test -Dtest=*IntegrationTest
```

## 📚 Documentación Adicional

- [Diagrama Entidad-Relación](docs/ER_DIAGRAM.md)
- [Endpoints API REST](docs/API_ENDPOINTS.md)
- [Guía de Evidencia de Pruebas](docs/EVIDENCIA_PRUEBAS.md)

## 🛠️ Stack Tecnológico

- **Backend**: Spring Boot 3.2.x, Java 17
- **Seguridad**: Spring Security (autenticación básica para MVP)  # ← NUEVO
- **Base de Datos**: PostgreSQL 14+
- **ORM**: Spring Data JPA / Hibernate
- **Frontend**: Thymeleaf + Bootstrap 5
- **Build**: Maven 3.8+
- **Testing**: JUnit 5, Mockito, Testcontainers
```


## 📝 Licencia

MIT License - Ver archivo [LICENSE](LICENSE)

## 🤝 Contribuir

1. Fork del proyecto
2. Crear rama feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit cambios (`git commit -m 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abrir Pull Request

## 📧 Soporte

Para problemas o preguntas, abrir un issue en GitHub.