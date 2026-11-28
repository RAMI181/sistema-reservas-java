# Backend - Sistema de Reservas y Citas Multi-Negocio

API en Java (Servlets + JDBC) que corre en Tomcat 10.1 y usa PostgreSQL en Supabase.

## Requisitos

- Java 21
- Maven
- Tomcat 10.1 o superior (con Tomcat 9 no funciona por el cambio de `javax` a `jakarta`)
- Un proyecto en Supabase

## Cómo correrlo

1. En Supabase, abrir **SQL Editor** y ejecutar `sql/crear_tablas.sql`.
2. Copiar la cadena de conexión **Session pooler** (Project Settings > Database) y definir estas variables de entorno **antes de arrancar Tomcat**:

   | Variable | Ejemplo |
   |---|---|
   | `DB_URL` | `jdbc:postgresql://aws-0-xxxx.pooler.supabase.com:5432/postgres?sslmode=require` |
   | `DB_USER` | `postgres.tuproyectoid` |
   | `DB_PASSWORD` | la contraseña de la base de datos |

3. Compilar: `mvn clean package`
4. Desplegar `target/reservas.war` en Tomcat.
5. Probar la conexión: `http://localhost:8080/reservas/api/prueba`

Nunca se sube la contraseña a GitHub: por eso va en variables de entorno.

## Estructura

```
com.reservas
├── modelo/   Usuario, Negocio, Servicio, Reserva (los datos)
├── dao/      consultas SQL con JDBC (hablan con la base de datos)
├── servlet/  endpoints de la API (reciben y responden JSON)
├── filtro/   CorsFiltro (permite que el frontend llame a la API)
└── util/     ConexionBD y RespuestaJson
```

## Endpoints

Todas las URLs empiezan por `http://localhost:8080/reservas`.

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/api/prueba` | Comprueba la conexión a la BD |
| POST | `/api/usuarios` | Registra un usuario (`rol`: CLIENTE o NEGOCIO) |
| POST | `/api/login` | Inicia sesión con email y password |
| GET | `/api/negocios` | Lista todos los negocios (o `?usuarioId=3` para los de un dueño) |
| POST | `/api/negocios` | Crea un negocio (el usuario debe tener rol NEGOCIO) |
| GET | `/api/servicios?negocioId=2` | Lista los servicios de un negocio |
| POST | `/api/servicios` | Crea un servicio |
| GET | `/api/reservas?clienteId=5` | Reservas de un cliente (o `?negocioId=2` para las de un negocio) |
| POST | `/api/reservas` | Crea una reserva (responde 409 si el horario está ocupado) |
| PUT | `/api/reservas?id=7&estado=CANCELADA` | Cambia el estado (CONFIRMADA o CANCELADA) |

### Ejemplos de JSON

Registro:
```json
{"nombre": "Ana", "email": "ana@mail.com", "password": "1234", "rol": "CLIENTE"}
```

Negocio:
```json
{"usuarioId": 2, "nombre": "Barbería Central", "categoria": "Barbería", "direccion": "Calle 10 #5-20", "descripcion": "Cortes y barba"}
```

Servicio:
```json
{"negocioId": 1, "nombre": "Corte de cabello", "duracionMin": 30, "precio": 25000}
```

Reserva (la hora de fin la calcula el servidor sumando la duración del servicio):
```json
{"clienteId": 1, "servicioId": 1, "fecha": "2026-12-01", "horaInicio": "10:00"}
```

## Regla de negocio

Una reserva no puede cruzarse con otra del **mismo servicio** en el mismo día.
Las reservas canceladas no cuentan. Si hay cruce, la API responde `409`.

## Limitaciones conocidas (para mejorar)

- Las contraseñas se guardan en texto plano. Lo correcto es guardar un hash.
- El login devuelve el usuario y el frontend lo recuerda, pero el backend no valida una sesión en cada petición.
- El CORS está abierto (`*`) para desarrollo. Al desplegar, poner la URL real del frontend en `CorsFiltro`.
- El `synchronized` de `ReservaDAO` evita choques solo si hay una instancia de Tomcat.
