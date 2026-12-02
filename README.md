# Venta de Abarrotes

Aplicación de escritorio desarrollada en **Java 17** con **Swing**, **Maven** y **MySQL 8.0** en **Docker** para la gestión integral de una tienda de abarrotes.

## Funcionalidades
- **Categorías:** Alta, edición, listado y desactivación/eliminación de categorías.
- **Productos:** Gestión de catálogo con código, precios de compra y venta, stock actual, stock mínimo y unidad de medida.
- **Ventas (POS):** Punto de venta con carrito de compras, cálculo de total y cambio, validación de existencias, descuento automático de stock e ingreso automático en caja.
- **Compras:** Registro de abastecimiento a proveedores, incremento automático de stock y egreso automático en caja.
- **Control de Inventario:** Monitoreo de existencias, alertas de stock bajo, ajustes manuales e historial de movimientos.
- **Flujo de Caja:** Resumen financiero (ingresos, egresos y saldo), filtro por fechas y registro de movimientos manuales.

## Estructura del Proyecto
```text
proyecto/
├── src/main/java/
│   ├── Main.java
│   ├── model/       # Entidades de dominio
│   ├── dao/         # Acceso a datos con JDBC
│   ├── service/     # Lógica de negocio y validaciones
│   ├── controller/  # Controladores MVC
│   ├── view/        # Interfaces gráficas en Swing
│   └── util/        # Conexión BD, validadores y utilidades de formato
├── src/main/resources/
│   ├── config.properties
│   └── sql/schema.sql
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Requisitos Previos
- Java JDK 17
- Apache Maven 3.8+
- Docker y Docker Compose

## Cómo Ejecutar

### 1. Levantar la base de datos MySQL 8.0 en Docker
```bash
docker compose up -d
```
El contenedor inicializará automáticamente la base de datos `abarrotes_db` y creará las tablas usando `src/main/resources/sql/schema.sql`.

### 2. Compilar el proyecto
```bash
mvn clean compile
```

### 3. Ejecutar la aplicación
```bash
mvn exec:java -Dexec.mainClass="Main"
```
