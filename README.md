# Tienda en linea: proyecto integrador

```
Telegram -> Bot Java (local) -> Servicio principal (Spring + MySQL, nube) -> Servicio de descuentos (Node, nube)
```

## Datos de la entrega

| Dato | Valor |
|---|---|
| Servicio principal | `https://tareaintegradora-production-ce91fe82.up.railway.app` |
| Servicio de descuentos | `https://surprising-forgiveness-production-6479bf16.up.railway.app/` |
| Bot de Telegram | `@Tienda_Memobot` |
| Usuario de prueba (Basic Auth) | `admin` |
| Contrasena de prueba | `Tienda2026-Lara47` |

## Descuentos por categoria

| id | Categoria | Descuento |
|---|---|---|
| 1 | Electronica | 12% |
| 2 | Hogar | 8% |
| 3 | Deportes | 15% |
| 4 | Ropa | 20% |

Cualquier otra categoria: 0%.

## Endpoints del servicio principal

| Metodo y ruta | Auth | Respuestas |
|---|---|---|
| GET `/api/productos` | No | 200 |
| GET `/api/productos/{id}` | No | 200, 404 |
| GET `/api/categorias` | No | 200 |
| GET `/api/categorias/{id}/productos` | No | 200, 404 |
| POST `/api/productos` | Basic | 201, 400, 401 |

Cuerpo del POST: `{"nombre": "Mouse", "precio": 250.50, "categoriaId": 1}`

Si el servicio de descuentos no responde, los productos salen sin `porcentajeDescuento` ni `precioFinal`.

## Servicio de descuentos

- GET `/` : estado del servicio
- GET `/api/descuento?precio=500&categoria=Hogar` : porcentaje y precio final

## Variables de entorno (servicio principal)

`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASS`, `API_USER`, `API_PASS`, `AUX_URL`

## Como correr el bot (en local)

1. Requisitos: Java 17 o superior y Maven (o IntelliJ IDEA).
2. En `bot-telegram/` crea `token.txt` con el token de BotFather.
3. En `bot-telegram/` crea `credenciales.txt` con `usuario:contrasena`.
4. En `ConexionBot.java` pon el username del bot (sin `@`) y en `ClienteApi.java` la URL del servicio principal.
5. Abre `bot-telegram/` en el IDE y ejecuta `Main`. Desde terminal: `mvn compile exec:java "-Dexec.mainClass=bot.Main"`

Comandos: `listar`, `buscar 1`, `categorias`, `agregar Mouse, 250.50, 1`

## Pruebas en Postman

Importa `postman/tienda.postman_collection.json` y cambia las variables `url`, `usuario` y `password`.
