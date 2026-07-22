# 🥣 Stock Bowls

Sistema de gestión de stock y ventas por consola, desarrollado en Java con persistencia en MySQL. Pensado para un local de venta de bowls/yogures: permite registrar ventas, controlar stock, generar comprobantes en PDF y llevar reportes de caja.

## Funcionalidades

- **Registro de ventas múltiples** — carga varios productos en un mismo comprobante (carrito)
- **Control de stock** — ingreso de mercadería y descuento automático al vender
- **Alertas de stock bajo** — aviso cuando un producto llega a un límite mínimo
- **Comprobantes en PDF** — generación automática con detalle, IVA y descuentos aplicados
- **Reimpresión de comprobantes** — reabre el PDF de una venta ya emitida
- **Cálculo de IVA (21%) y descuentos** — aplicados sobre el total de cada venta
- **Ranking de productos más vendidos**
- **Ventas detalladas por día**
- **Cierre de caja diario** — recaudación bruta, IVA acumulado y total neto
- **Exportación de ventas a CSV**

## Tecnologías

- **Java** (JDK 17+, uso de `switch` con flechas y bloques `sealed`-style de texto)
- **JDBC** para la conexión con la base de datos
- **MySQL** como motor de base de datos
- **OpenPDF** (`com.lowagie.text`) para la generación de comprobantes en PDF

## Estructura del proyecto

```
stock-bowls/
├── src/
│   ├── app/        → punto de entrada y menú por consola
│   ├── dao/        → acceso a datos (productos, ventas, conexión)
│   ├── model/      → clases de dominio (Producto, Venta)
│   ├── service/     → lógica de negocio
│   └── util/        → generación de comprobantes PDF
├── config.properties.example  → plantilla de configuración de base de datos
└── .gitignore
```

## Configuración y ejecución

### 1. Base de datos

Crear una base de datos MySQL llamada `stock_bowls` con las tablas `producto` y `venta` (columnas usadas: `id`, `nombre`, `categoria`, `stock`, `precio` para producto; `producto_id`, `cantidad`, `fecha`, `comprobante`, `total` para venta).

### 2. Configuración de conexión

Copiar `config.properties.example` como `config.properties` en la raíz del proyecto y completar con tus datos:

```properties
db.url=jdbc:mysql://localhost:3306/stock_bowls
db.user=tu_usuario
db.password=tu_password
```

> `config.properties` no se sube al repositorio (está en `.gitignore`), cada quien usa sus propias credenciales locales.

### 3. Dependencias

El proyecto requiere el conector JDBC de MySQL (`mysql-connector-j`) y la librería OpenPDF en el classpath.

### 4. Ejecución

Compilar y ejecutar `app.Main` desde tu IDE (Eclipse) o por línea de comandos. El sistema se maneja completamente por consola, mediante un menú numérico.

## Próximas mejoras

- Migrar a interfaz gráfica (Swing/JavaFX) o interfaz web
- Tests automatizados
- Manejo de usuarios/roles

---

Proyecto desarrollado como práctica de Java + JDBC + persistencia en base de datos relacional.
