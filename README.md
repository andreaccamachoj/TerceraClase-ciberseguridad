# 🔐 SecureApp — Login y Registro Seguro

Aplicación web monolítica construida con **Spring Boot 4 + Thymeleaf + H2** que implementa autenticación segura siguiendo el [OWASP Authentication Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html).

---

## ✅ Medidas de seguridad implementadas

| # | Medida | Implementación |
|---|--------|---------------|
| 1 | Hashing seguro de contraseñas | BCrypt con factor de costo 12 |
| 2 | Mensajes de error genéricos | Mismo mensaje para usuario inexistente y contraseña incorrecta |
| 3 | Protección contra bots | Cloudflare Turnstile (CAPTCHA) |
| + | Protección CSRF | Spring Security (automático con Thymeleaf) |
| + | Sesiones seguras | Cookie `JSESSIONID` invalidada en logout |

---

## 🛠️ Stack tecnológico

- **Java 21**
- **Spring Boot 4.0.6**
    - Spring Security
    - Spring Data JPA
    - Thymeleaf + thymeleaf-extras-springsecurity6
    - Bean Validation
- **H2** — base de datos en memoria
- **Bootstrap 5** + Bootstrap Icons (vía CDN)
- **Cloudflare Turnstile** (CAPTCHA)

---

## 📋 Requisitos previos

- Java 21 o superior instalado
- Maven 3.8 o superior instalado
- Git instalado

Verificar versiones:

```bash
java -version
mvn -version
git --version
```

---

## 🚀 Cómo desplegar el proyecto localmente

### 1. Clonar el repositorio

```bash
git clone https://github.com/andreaccamachoj/TerceraClase-ciberseguridad
```

### 2. Configurar las propiedades

Abre el archivo `src/main/resources/application.properties`.

**Para desarrollo (sin CAPTCHA real):**

```properties
server.port=8081

# Base de datos H2 en memoria
spring.datasource.url=jdbc:h2:mem:authdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
spring.sql.init.mode=always

spring.thymeleaf.cache=false

# CAPTCHA deshabilitado en desarrollo
captcha.disabled=true
turnstile.site-key=1x00000000000000000000AA
turnstile.secret-key=1x0000000000000000000000000000000AA
```

**Para producción (con CAPTCHA real de Cloudflare):**

```properties
captcha.disabled=false
turnstile.site-key=TU_SITE_KEY_REAL
turnstile.secret-key=TU_SECRET_KEY_REAL
```

> Para obtener las claves de Cloudflare Turnstile, registra tu sitio en:
> https://dash.cloudflare.com → Turnstile → Add site

### 3. Compilar el proyecto

```bash
mvn clean package -DskipTests
```

### 4. Ejecutar la aplicación

**Opción A — con Maven:**

```bash
mvn spring-boot:run
```

**Opción B — con el JAR compilado:**

```bash
java -jar target/ciberseguirdad-0.0.1-SNAPSHOT.jar
```

### 5. Abrir en el navegador

| URL | Descripción |
|-----|-------------|
| http://localhost:8081/register | Crear una cuenta nueva |
| http://localhost:8081/login | Iniciar sesión |
| http://localhost:8081/dashboard | Panel principal (requiere sesión) |
| http://localhost:8081/h2-console | Consola de base de datos H2 (solo desarrollo) |

---

## 🗄️ Consola H2 (desarrollo)

Para inspeccionar la base de datos durante el desarrollo:

1. Ir a http://localhost:8081/h2-console
2. Usar los siguientes datos de conexión:

```
JDBC URL:  jdbc:h2:mem:authdb
Username:  sa
Password:  (dejar vacío)
```

3. Verificar que las contraseñas se almacenan como hash BCrypt:

```sql
SELECT username, email, password, created_at FROM users;
```

El campo `password` debe mostrar valores con el formato `$2a$12$...`, nunca texto plano.

---

## 📁 Estructura del proyecto

```
src/
├── main/
│   ├── java/com/example/ciberseguirdad/
│   │   ├── config/
│   │   │   ├── SecurityConfig.java        # Configuración Spring Security
│   │   │   └── CaptchaFilter.java         # Filtro CAPTCHA (antes del login)
│   │   ├── controller/
│   │   │   ├── AuthController.java        # GET/POST /login y /register
│   │   │   └── DashboardController.java   # GET /dashboard
│   │   ├── dto/
│   │   │   ├── LoginForm.java             # DTO formulario login
│   │   │   └── RegisterForm.java          # DTO formulario registro
│   │   ├── exception/
│   │   │   ├── EmailAlreadyExistsException.java
│   │   │   ├── PasswordMismatchException.java
│   │   │   └── UsernameAlreadyExistsException.java
│   │   ├── model/
│   │   │   └── User.java                  # Entidad JPA
│   │   ├── repository/
│   │   │   └── UserRepository.java
│   │   └── service/
│   │       ├── CaptchaService.java        # Validación token Cloudflare
│   │       ├── CustomUserDetailsService.java
│   │       └── UserService.java           # Registro con BCrypt
│   └── resources/
│       ├── application.properties
│       ├── schema.sql                     # Crea tabla users al iniciar
│       └── templates/
│           ├── layout.html                # Plantilla base Thymeleaf
│           ├── auth/
│           │   ├── login.html
│           │   └── register.html
│           └── dashboard/
│               └── index.html
```
---

## 🧪 Pruebas manuales recomendadas

Después de desplegar, verificar que las medidas OWASP funcionan:

**BCrypt (OWASP #3):**
- Registrar un usuario y verificar en H2 Console que la columna `password` muestra `$2a$12$...`
- Registrar dos usuarios con la misma contraseña y confirmar que los hashes son distintos

**Mensajes genéricos (OWASP #2):**
- Intentar login con un usuario que no existe → debe mostrar `"Usuario o contraseña incorrectos."`
- Intentar login con usuario correcto y contraseña incorrecta → debe mostrar **exactamente el mismo mensaje**

**CAPTCHA (OWASP #1):** *(cuando `captcha.disabled=false`)*
- Enviar el formulario de login sin completar el CAPTCHA → debe redirigir a `/login?error=captcha`
- Intentar hacer `POST /login` directamente con curl sin token CAPTCHA → debe retornar error
