# MediPlus – Pruebas Automatizadas de APIs REST (Funcionalidad y Rendimiento)

Este proyecto demuestra **pruebas funcionales** con **REST Assured + JUnit 5** y **pruebas de rendimiento** con **Apache JMeter**.  
Para evitar límites de terceros, usamos **ReqRes + HttpBin** para funcionales y un **mock local** con `json-server` para rendimiento.

---

## 0) Requisitos

- **Java 17** y **Maven 3.9+**
- **Node.js 16+** (para mock local)
- **Apache JMeter 5.6.3**
- Conexión a Internet (descarga de dependencias y pruebas funcionales)

---

## 1) Estructura

```
.
├─ pom.xml
├─ README.md
├─ db.json                     # mock local
├─ routes.json                 # mapea /api/* -> /*
├─ jmeter/
│  ├─ reqres_load_test_fixed.jmx    # plan GET/POST (+ TG de /bearer)
│  ├─ local_only_load_test.jmx      # plan solo HOST1 (mock)
│  └─ results/                       # .jtl y dashboards HTML
└─ src/
   └─ test/java/com/mediplus/api/
      ├─ BaseApiTest.java
      ├─ ReqresGetUsersTest.java
      ├─ ReqresCrudTests.java
      ├─ ReqresNegativeTests.java
      └─ AuthBearerTests.java
```

---

## 2) Endpoints y ambientes

**Funcionales (Internet)**  
- **ReqRes** `https://reqres.in` (requiere header `x-api-key: reqres-free-v1`)  
- **HttpBin** `https://httpbin.org` → `/bearer` (simula auth Bearer)

**Rendimiento (Local)**  
- **Mock local** `http://localhost:3000` con `json-server`
  - `GET /api/users`
  - `POST /api/users` (201)
  - `GET/PUT/DELETE /api/users/{id}`

---

## 3) Levantar el mock local (para rendimiento)

### 3.1 Archivos requeridos (en la **raíz** del repo)

**db.json**
```json
{
  "users": [
    { "id": 1, "name": "Alice", "email": "alice@test.com" },
    { "id": 2, "name": "Bob", "email": "bob@test.com" }
  ]
}
```

**routes.json**
```json
{
  "/api/*": "/$1"
}
```

### 3.2 Ejecutar json-server
En una terminal y desde la raíz del proyecto:
```bash
npx json-server@0.17.4 --watch db.json --routes routes.json --port 3000
```
Deja esta terminal abierta (aparecerá `Watching...`).  
Verifica en el navegador: `http://localhost:3000/api/users`.

---

## 4) Pruebas funcionales (REST Assured)

### 4.1 Variables de ejecución
- **API key de ReqRes**: `REQRES_API_KEY` (por defecto `reqres-free-v1` en `BaseApiTest`)
- **Token bearer**: `TOKEN` (por defecto `demo-token`)

### 4.2 Ejecutar todas las pruebas
**PowerShell / CMD (Windows)**
```powershell
mvn -f pom.xml -DREQRES_API_KEY="reqres-free-v1" -DTOKEN="demo-token" test
```

**Bash / Mac / Linux**
```bash
mvn -f pom.xml -DREQRES_API_KEY="reqres-free-v1" -DTOKEN="demo-token" test
```

### 4.3 Ejecutar una clase o método específico
```bash
mvn -f pom.xml -Dtest=ReqresCrudTests test
mvn -f pom.xml -Dtest=ReqresCrudTests#crearUsuario_201 test
```

### 4.4 Evidencias funcionales
- Reportes JUnit: `target/surefire-reports/`
- Logging de request/response ante fallos (configurado en `BaseApiTest`)

> **Tips**
> - Si obtienes **401** en ReqRes, revisa que se esté enviando `x-api-key`.
> - En PowerShell, si ves `>>`, presiona **Ctrl+C** y vuelve a ejecutar el comando en una sola línea.

---

## 5) Pruebas de rendimiento (JMeter)

El portafolio pide **≥3 escenarios** y **≥3 niveles de carga** por **≥1 minuto**.  
Se proveen dos planes:

- `jmeter/local_only_load_test.jmx` → solo mock local (HOST1)
- `jmeter/reqres_load_test_fixed.jmx` → GET/POST (HOST1) + `/bearer` (HOST2)

> **Importante (mock local):** en la GUI de JMeter abre el `.jmx` y en **HTTP Request Defaults** establece **Port = 3000** para HOST1. Si olvidas el puerto, verás 100% de errores.

### 5.1 Ejecutar en **modo no-GUI**

**Windows (ruta completa al jmeter.bat)**
```powershell
$JMETER="C:\apache-jmeter-5.6.3\bin\jmeter.bat"   # ajusta tu ruta
New-Item -ItemType Directory -Force .\jmeter\results | Out-Null

# 10 usuarios, 60 s
& $JMETER -n -t "jmeter\local_only_load_test.jmx" -l "jmeter\results\run_local_10u.jtl"

# 50 usuarios, 60 s
& $JMETER -n -t "jmeter\local_only_load_test.jmx" -l "jmeter\results\run_local_50u.jtl"

# 100 usuarios, 60 s
& $JMETER -n -t "jmeter\local_only_load_test.jmx" -l "jmeter\results\run_local_100u.jtl"
```

**Parámetros opcionales (plan combinado)**  
Para usar `reqres_load_test_fixed.jmx` contra tu mock:
```powershell
& $JMETER -n -t "jmeter\reqres_load_test_fixed.jmx" -l "jmeter\results\run_local_combo_50u.jtl" -JHOST1=localhost -JPROTOCOL=http
# (recuerda establecer Port=3000 a HOST1 en la GUI antes de ejecutar)
```

### 5.2 Generar Dashboard HTML
```powershell
& $JMETER -g jmeter\results\run_local_10u.jtl  -o jmeter\results\dash_local_10u
& $JMETER -g jmeter\results\run_local_50u.jtl  -o jmeter\results\dash_local_50u
& $JMETER -g jmeter\results\run_local_100u.jtl -o jmeter\results\dash_local_100u
```
Abre `index.html` dentro de cada carpeta `dash_*` para ver **gráficas** (TPM, p90/p95, errores, etc.).

---

## 6) Casos de prueba (resumen)

| Área | Caso | Endpoint | Esperado |
|---|---|---|---|
| GET | Obtener usuario (existente) | `GET /api/users/2` (ReqRes) | 200 + campos no vacíos |
| GET | Lista con paginación | `GET /api/users?page=2` (ReqRes) | 200 + `data` lista |
| POST | Crear usuario | `POST /api/users` (ReqRes/Mock) | 201 + `id` |
| PUT | Actualizar usuario | `PUT /api/users/{id}` (Mock) | 200/204 |
| DELETE | Eliminar usuario | `DELETE /api/users/{id}` (Mock) | 200/204 |
| Negativa | Recurso inexistente | `GET /api/users/9999` | 404 |
| Seguridad + | Bearer válido | `GET /bearer` (HttpBin) | 200 + `authenticated=true` |
| Seguridad – | Sin Bearer | `GET /bearer` | 401 |
| API Key + | `x-api-key` válida | ReqRes | 200/201 |
| API Key – | `x-api-key` inválida | ReqRes | 401 |

---

## 7) Checklist de entregables

- [x] **Proyecto Java** con `pom.xml` y pruebas automatizadas (`src/test/...`)
- [x] **Script(s) JMeter** `.jmx` organizados por TGs
- [x] **Documentación** en este **README**
  - Tabla de endpoints y casos
  - Instrucciones de ejecución
- [x] **Evidencias**
  - `target/surefire-reports/` (funcionales)
  - `jmeter/results/*.jtl` y `jmeter/results/dash_*` (rendimiento)

---

## 8) Troubleshooting

- **100% errores en JMeter (localhost)** → falta **Port=3000** en HTTP Request Defaults.
- **401 en ReqRes** → confirma que se envía `x-api-key` (`REQRES_API_KEY`) y que no superaste límites diarios.
- **PowerShell muestra `>>`** → terminal en modo continuación. Presiona **Ctrl+C** y reintenta en una sola línea.
- **Warnings de encoding en Maven** → añade al `pom.xml`:
  ```xml
  <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
  ```

---

## 9) Comandos rápidos (TL;DR)

```bash
# Mock local
npx json-server@0.17.4 --watch db.json --routes routes.json --port 3000

# Funcionales (ReqRes + HttpBin)
mvn -f pom.xml -DREQRES_API_KEY="reqres-free-v1" -DTOKEN="demo-token" test

# Rendimiento (Local) – 10/50/100 usuarios
JMETER_BIN="C:\apache-jmeter-5.6.3\bin\jmeter.bat"   # ajusta la ruta en Windows
"%JMETER_BIN%" -n -t "jmeter\local_only_load_test.jmx" -l "jmeter\results\run_local_10u.jtl"
"%JMETER_BIN%" -n -t "jmeter\local_only_load_test.jmx" -l "jmeter\results\run_local_50u.jtl"
"%JMETER_BIN%" -n -t "jmeter\local_only_load_test.jmx" -l "jmeter\results\run_local_100u.jtl"

# Dashboards
"%JMETER_BIN%" -g jmeter\results\run_local_10u.jtl  -o jmeter\results\dash_local_10u
"%JMETER_BIN%" -g jmeter\results\run_local_50u.jtl  -o jmeter\results\dash_local_50u
"%JMETER_BIN%" -g jmeter\results\run_local_100u.jtl -o jmeter\results\dash_local_100u
```
