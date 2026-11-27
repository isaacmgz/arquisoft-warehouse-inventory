# Frontend · Warehouse Inventory (Equipo 3)

Dashboard en **React + Vite** (JavaScript) que consume la API REST de inventario desplegada en Render.

## Requisitos

- Node.js 18 o superior y npm.

## Ejecución

```bash
cd frontend
npm install
npm run dev
```

Abrir <http://localhost:5180>.

Build de producción: `npm run build` (genera `dist/`) y `npm run preview` para servirlo localmente en <http://localhost:5181>.

## Configuración

Copiar `.env.example` a `.env` si se quiere apuntar a otra API:

| Variable           | Por defecto                               | Descripción                                   |
|--------------------|-------------------------------------------|-----------------------------------------------|
| `VITE_API_URL`     | `https://inventory-api-ycnx.onrender.com` | URL base de la API (sin `/` final)            |
| `VITE_API_VERSION` | `2`                                       | Versión inicial del header `X-API-Version`    |

## Qué hace

- **Versionamiento:** todas las peticiones envían el header `X-API-Version`; el selector v1 / v2 del encabezado lo cambia y recarga los datos.
- **Sedes:** `GET /api/warehouses?size=50`, mostradas como tarjetas (código, nombre, ciudad).
- **Resumen (solo v2):** total de productos, total de unidades y valor del inventario en COP, tomados del objeto `summary`.
- **Inventario:** `GET /api/products?warehouseId={id}&page=0&size=10&sort=name,asc`, con precio en COP e insignia de stock (rojo = 0, ámbar < 10, verde en otro caso).
- **Paginación HATEOAS:** los botones siguen los links `_links.first/prev/next/last` que devuelve la API (no se construyen URLs a mano) y se muestra "Página X de Y · N productos".
- **Registro de productos:** formulario modal con validación en cliente (`POST /api/products`). Con `201` muestra un aviso y recarga el inventario; con `400`/`409` muestra el `detail` del `application/problem+json` y los errores por campo (`errors[]`).
- **Estados:** carga, vacío y error con botón de reintento. Si la petición tarda más de 3 s se muestra "Despertando el servidor…", ya que el plan gratuito de Render puede tardar ~50 s en arrancar.
- **Responsive:** se adapta a portátil y celular. Solo CSS propio, sin frameworks de UI.

## Estructura

```
frontend/
├── index.html
├── vite.config.js
├── .env.example
└── src/
    ├── main.jsx          # punto de entrada
    ├── App.jsx           # dashboard: versión, sedes, resumen, tabla, paginación
    ├── ProductForm.jsx   # modal de registro de productos
    ├── api.js            # cliente fetch (X-API-Version, HAL, problem+json)
    ├── format.js         # formato COP y color del stock
    └── styles.css
```
