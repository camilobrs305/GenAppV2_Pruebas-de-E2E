# GenApp E2E Automation

Framework de automatización E2E construido con:

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Build | Gradle 8.8 + Wrapper |
| BDD | Serenity BDD 4.x |
| Patrón | Screenplay Pattern |
| Test Runner | JUnit 5 (JUnit Platform Suite) |
| BDD Engine | Cucumber 7.x |
| Browser | Selenium WebDriver 4.x |
| CI/CD | Azure DevOps |

---

## Estructura del proyecto

```
src/
├── main/java/co/com/bancolombia/genapp/
│   ├── interactions/       # Interacciones de bajo nivel (Enter, Click, etc.)
│   ├── questions/          # Questions: estado observable de la UI
│   ├── tasks/              # Tasks: acciones de negocio compuestas
│   ├── userinterfaces/     # UI Maps: Targets (localizadores CSS/XPath)
│   ├── utils/              # ChromeDriverProvider, EnvironmentReader
│   ├── models/             # DTOs / Records de datos de prueba
│   └── exceptions/         # Excepciones de dominio de automatización
└── test/
    ├── java/co/com/bancolombia/genapp/
    │   ├── runners/         # JUnit Platform Suite Runners
    │   ├── stepdefinitions/ # Step Definitions de Cucumber
    │   └── hooks/           # @Before / @After de Cucumber
    └── resources/
        ├── features/        # Archivos .feature por módulo
        ├── data/            # Datos de prueba en JSON
        ├── serenity.conf    # Configuración central (URL, driver, timeouts, ambientes)
        ├── junit-platform.properties
        └── logback-test.xml
```

---

## Prerrequisitos

- **Java 21** instalado y `JAVA_HOME` configurado
- **Google Chrome** (Selenium Manager descarga el driver automáticamente)
- Variables de entorno de credenciales (ver sección Variables)

### Primer uso — generar el Gradle Wrapper JAR

El archivo `gradle/wrapper/gradle-wrapper.jar` no se incluye en el repo por defecto.
Si no existe, generarlo con una instalación local de Gradle:

```bash
gradle wrapper --gradle-version 8.8
```

O descargarlo desde la release oficial de Gradle si no tienes Gradle instalado localmente.

---

## Variables de entorno requeridas

| Variable | Descripción | Requerida |
|---|---|---|
| `AUTOMATION_USERNAME` | Usuario para login en la aplicación | Sí |
| `AUTOMATION_PASSWORD` | Contraseña de automatización | Sí |
| `QA_BASE_URL` | URL base del ambiente QA | Para `-Denvironment=qa` |
| `DEV_BASE_URL` | URL base del ambiente DEV | Para `-Denvironment=dev` |
| `PROD_BASE_URL` | URL base del ambiente PROD | Para `-Denvironment=prod` |

Ejemplo en Linux/Mac:
```bash
export AUTOMATION_USERNAME="usuario_automacion"
export AUTOMATION_PASSWORD="clave_secreta"
export QA_BASE_URL="https://qa.genapp.bancolombia.com"
```

Ejemplo en Windows (PowerShell):
```powershell
$env:AUTOMATION_USERNAME = "usuario_automacion"
$env:AUTOMATION_PASSWORD = "clave_secreta"
$env:QA_BASE_URL         = "https://qa.genapp.bancolombia.com"
```

---

## Comandos de ejecución

### Suite completa en QA
```bash
./gradlew clean test aggregate -Denvironment=qa
```

### Ejecutar por tag
```bash
./gradlew clean test aggregate -Ptag="@RC01" -Denvironment=qa
```

### Varios tags (OR)
```bash
./gradlew clean test aggregate -Ptag="@RC01 or @RC02" -Denvironment=qa
```

### Excluir tags
```bash
./gradlew clean test aggregate -Ptag="not @manual" -Denvironment=qa
```

### Modo headed (local — ventana de Chrome visible)
```bash
./gradlew clean test aggregate -Denvironment=local -Dheadless=false
```

### Modo headless (CI o local sin pantalla)
```bash
./gradlew clean test aggregate -Denvironment=qa -Dheadless=true
```

### Solo smoke tests en modo headless
```bash
./gradlew clean test aggregate -Ptag="@smoke" -Denvironment=qa -Dheadless=true
```

---

## Reporte Serenity

El reporte HTML se genera en `build/site/serenity/index.html` tras ejecutar `aggregate`.

```bash
# Abrir reporte (Linux/Mac)
open build/site/serenity/index.html

# Abrir reporte (Windows)
start build/site/serenity/index.html
```

---

## Agregar nuevos tests

### 1. Crear el feature file
```
src/test/resources/features/<modulo>/RC0X_NombreFuncionalidad.feature
```

### 2. Crear el UI Map
```java
// src/main/java/.../userinterfaces/NuevaPagina.java
public final class NuevaPagina {
    public static final Target ALGUN_CAMPO =
        Target.the("descripción").locatedBy("#selector");
}
```

### 3. Crear Tasks, Interactions y Questions
Seguir el patrón de `IniciarSesion`, `IngresarCredenciales` y `ElInicioDeSesion`.

### 4. Crear Step Definitions
```java
// src/test/java/.../stepdefinitions/NuevoModuloStepDefinitions.java
```

### 5. Agregar Runner (opcional — si se quiere un runner específico)
```java
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/<modulo>")
public class NuevoModuloRunner {}
```

---

## Arquitectura Screenplay

```
Feature (Gherkin)
     │
     ▼
StepDefinitions              ← Mapeo Gherkin → Screenplay
     │
     ▼
Tasks (IniciarSesion)        ← Lógica de negocio (qué hace el usuario)
     │
     ▼
Interactions (Ingresarcred.) ← Interacción atómica con UI
     │
     ▼
UserInterfaces (LoginPage)   ← Localizadores CSS/XPath (Targets)
     │
     ▼
Selenium WebDriver           ← Gestionado por Serenity + Selenium Manager
```

---

## Pipeline Azure DevOps

Archivo: `azure-pipelines.yml`

- **Trigger**: push a `main`, `develop`, `release/*`
- **Parámetro `cucumberTag`**: tag opcional para filtrar (vacío = suite completa)
- **Parámetro `environment`**: ambiente destino (default: `qa`)
- **Credenciales**: variables secretas en el pipeline (nunca en YAML)
- **Artefactos**: reporte Serenity HTML + logs publicados aunque fallen los tests
