# Generador de Contratos con IA - Enterprise Edition

Aplicación web enterprise para generar automáticamente contratos de alquiler profesionales. Los usuarios completan un formulario completo con información del inquilino, arrendador, propiedad y términos de alquiler, y el sistema genera un documento Word (.docx) personalizado y formateado.

## Características

- **Formulario interactivo**: Interfaz web intuitiva para ingresar datos del contrato
- **Generación automática**: Crea contratos basados en plantillas o usando Claude AI
- **Descarga en Word**: Genera archivos .docx listos para descargar e imprimir
- **API REST**: Backend robusto con Spring Boot
- **Desarrollo ágil**: Frontend con Vite React para hot reload

## Requisitos

- **Node.js**: v18+ (para frontend)
- **Java**: JDK 17+ (para backend)
- **Maven**: v3.9+ (para compilar backend)
- **Navegador**: Chrome, Firefox, Edge o Safari reciente

## Instalación

### 1. Clonar el repositorio

```bash
git clone <repository-url>
cd contrato
```

### 2. Instalar dependencias

**Frontend:**
```bash
cd frontend
npm install
cd ..
```

**Backend:**
```bash
cd backend
mvn clean install
cd ..
```

## Ejecución

### Opción 1: Desarrollo local (con hot reload)

**Terminal 1 - Backend:**
```bash
cd backend
mvn spring-boot:run
```

**Terminal 2 - Frontend:**
```bash
cd frontend
npm run dev
```

Luego abre http://localhost:5173 en tu navegador.

### Opción 2: Ejecutar archivos compilados

**Terminal 1 - Backend:**
```bash
java -jar backend/target/contrato-backend-0.0.1-SNAPSHOT.jar
```

**Terminal 2 - Frontend:**
```bash
cd frontend
npm run preview
```

## Configuración de Claude API (Opcional)

Para usar generación de contratos con IA en lugar de plantillas predeterminadas:

1. Obtén tu API key en https://console.anthropic.com
2. Establece la variable de entorno:

```bash
# Windows PowerShell
$env:ANTHROPIC_API_KEY="sk-ant-xxxxx"

# Windows CMD
set ANTHROPIC_API_KEY=sk-ant-xxxxx

# Linux/macOS
export ANTHROPIC_API_KEY="sk-ant-xxxxx"
```

3. Reinicia el servidor backend

## API REST

### Endpoint: POST /api/generate-contract

**Solicitud:**
```json
{
  "tenantName": "Juan Pérez",
  "propertyAddress": "Calle Principal 123, Apartamento 4B",
  "rentAmount": "1500",
  "startDate": "2024-06-01",
  "endDate": "2025-05-31"
}
```

**Respuesta:**
- Content-Type: `application/octet-stream`
- Archivo: `contrato.docx` (documento Word descargable)

## Estructura del Proyecto

```
contrato/
├── frontend/                 # Aplicación React con Vite
│   ├── src/
│   │   ├── main.tsx         # Punto de entrada React
│   │   ├── App.tsx          # Componente principal (formulario)
│   │   └── index.css        # Estilos
│   ├── package.json         # Dependencias y scripts npm
│   └── vite.config.ts       # Configuración Vite
│
├── backend/                  # Servidor Spring Boot
│   ├── src/main/java/com/example/contrato/
│   │   ├── ContratoApplication.java      # Aplicación principal
│   │   ├── ContractController.java       # Endpoints REST
│   │   └── ContractRequest.java          # Modelo de datos
│   ├── src/main/resources/
│   │   └── application.properties        # Configuración Spring Boot
│   └── pom.xml              # Dependencias Maven
│
├── .github/
│   ├── workflows/ci.yml     # Pipeline de GitHub Actions
│   └── copilot-instructions.md
│
└── README.md
```

## Dependencias principales

### Frontend
- React 18.2.0
- TypeScript 5.5
- Vite 5.4.21

### Backend
- Spring Boot 3.2.0
- Apache POI 5.2.4 (generación de .docx)
- OkHTTP3 4.12.0 (cliente HTTP para Claude API)
- Jackson 2.15.3 (serialización JSON)

## Build y Deployment

### Build Frontend
```bash
cd frontend
npm run build
```
Genera archivos optimizados en `frontend/dist/`

### Build Backend
```bash
cd backend
mvn clean package
```
Genera JAR en `backend/target/contrato-backend-0.0.1-SNAPSHOT.jar`

## GitHub Actions CI/CD

El proyecto incluye un workflow automático que:
- Prueba y compila el frontend en cada push
- Compila y empaqueta el backend
- Ejecuta tests unitarios (si están disponibles)

Visualiza el estado en la pestaña "Actions" del repositorio.

## Troubleshooting

### Error: "java: not found" o "port 8080 in use"
```bash
# Verifica que Java está instalado
java -version

# Mata cualquier proceso Java previo
# Windows: taskkill /F /IM java.exe
# Linux/macOS: pkill -f java
```

### Error: "CORS policy: blocked"
Verifica que `application.properties` tiene la configuración correcta:
```properties
server.port=8080
```

Y que ContractController incluye:
```java
@CrossOrigin(origins = "http://localhost:5173")
```

### Frontend no se conecta al backend
- Verifica que ambos servidores están corriendo
- Backend en http://localhost:8080
- Abre las DevTools (F12) y revisa la consola de navegador para errores

## Desarrollo

### Agregar nuevos campos al formulario

1. **Frontend** (App.tsx):
   - Agrega input field en el formulario
   - Agrega campo a `formData` state

2. **Backend** (ContractRequest.java):
   - Agrega campo privado con getter/setter

3. **Backend** (ContractController.java):
   - Usa el nuevo campo en `generateContractText()`

### Integración con otros proveedores de IA

Reemplaza la lógica en `ContractController.generateContractText()`:
- OpenAI API
- Gemini API
- Local LLM

## Licencia

MIT - Libre para uso comercial y personal

## Soporte

Para reportar bugs o sugerencias, abre un issue en GitHub o contacta al equipo de desarrollo.

---

**Última actualización**: Abril 2026  
**Versión**: 1.0.0
