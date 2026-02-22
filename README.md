# 🐾 Sistema POS - Tienda de Mascotas

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql)
![Swing](https://img.shields.io/badge/GUI-Java_Swing-green?style=for-the-badge)

Sistema de **punto de venta (POS)** para tiendas de mascotas, desarrollado en **Java** con **Swing** y **MySQL**.

---

## ✨ Características

- 📦 **Gestión de Productos** - CRUD completo con categorías
- 👥 **Gestión de Clientes** - Registro y búsqueda por DNI
- 🛒 **Transacción de Ventas** - Actualización automática de stock
- 📊 **Reportes Excel/PDF** - Exportación de ventas e inventario
- 💳 **Métodos de Pago** - Efectivo, tarjeta, transferencia
- 🔐 **Control de Usuarios** - Roles: Admin y Cajero

---

## 📋 Requisitos

- ☕ [Java JDK 17+](https://www.oracle.com/java/technologies/downloads/)
- 🗄️ [MySQL 8.0+](https://dev.mysql.com/downloads/mysql/)
- 🎨 IDE (IntelliJ IDEA, Eclipse, NetBeans)

---

## 🚀 Instalación

### 1️⃣ Clonar el Repositorio
```bash
git clone https://github.com/tu-usuario/sistemaPetShop.git
cd sistemaPetShop
```

### 2️⃣ Configurar la Base de Datos

#### Opción A: MySQL Workbench
1. Abre MySQL Workbench
2. Ejecuta: `File → Run SQL Script`
3. Selecciona `data/sistemapetshop.sql`

#### Opción B: Terminal
```bash
mysql -u root -p < data/sistemapetshop.sql
```

### 3️⃣ Credenciales por Defecto

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| `admin` | `admin123` | Administrador |
| `cajero` | `cajero123` | Cajero |

### 4️⃣ Configurar Conexión

Edita `src/config/Conexion.java`:
```java
private static final String URL = "jdbc:mysql://localhost:3306/sistemapetshop";
private static final String USER = "root";        // tu usuario
private static final String PASSWORD = "";        // tu contraseña
```

### 5️⃣ Ejecutar el Proyecto

#### Desde IntelliJ IDEA
1. Abre el proyecto
2. Agrega las librerías de `/lib` al classpath
3. Ejecuta `Main.java` ▶️

#### Desde Terminal
```bash
javac -d out -cp "lib/*" src/**/*.java
java -cp "out:lib/*" Main
```

---

## 📁 Estructura del Proyecto
```
sistemaPetShop/
├── src/
│   ├── config/          # Conexión BD
│   ├── dao/             # Acceso a datos (Patrón DAO)
│   ├── models/          # Entidades
│   ├── utils/           # Utilidades
│   └── views/           # Interfaces gráficas
├── data/
│   └── sistemapetshop.sql   # Script BD
├── lib/
│   ├── mysql-connector-j-8.3.0.jar
│   ├── itext5-itextpdf-5.5.12.jar
│   └── JTattoo-1.6.13.jar
└── README.md
```

---

## 🛠️ Tecnologías

| Tecnología | Versión | Uso |
|------------|---------|-----|
| ☕ **Java SE** | 17 | Lenguaje principal |
| 🎨 **Swing** | - | Interfaz gráfica |
| 🗄️ **MySQL** | 8.0 | Base de datos |
| 🔌 **JDBC** | - | Conexión BD |
| 📄 **iText** | 5.5.12 | Reportes PDF |
| 🎭 **JTattoo** | 1.6.13 | Look & Feel |

---

## 📚 Uso del Sistema

### Módulo de Productos
1. Ve a `Administración de Productos`
2. Click en `Agregar Producto`
3. Completa: código, nombre, categoría, precio, stock
4. Guardar

### Módulo de Clientes
1. Ve a `Administración de Clientes`
2. Click en `Agregar Cliente`
3. Ingresa DNI, nombre, teléfono, correo, dirección
4. Guardar

### Módulo de Ventas
1. Ve a `Transacción de Venta`
2. Selecciona cliente (opcional)
3. Busca y agrega productos
4. El sistema calcula el total automáticamente
5. Selecciona método de pago
6. Click en `Registrar Venta`
7. **El stock se actualiza automáticamente**

### Módulo de Reportes
1. Ve a `Exportar Reportes`
2. Selecciona tipo de reporte
3. Elige formato (PDF o Excel)
4. Click en `Exportar`

---

## ⚠️ Notas Importantes

- 🔒 Patrón **DAO** para separar lógica de negocio
- 📦 **Stock se actualiza automáticamente** al vender
- 📊 Reportes generados en **tiempo real**
- 🔐 **Admin** tiene acceso completo, **Cajero** solo ventas

---

## 🎓 Proyecto Académico

**Desarrollado por:**
- Salgedo Macedo, Amore
- Flores Quispe, Yoselin Fabiola

**Curso:** Programación Orientada a Objetos  
**Institución:** TECSUP - 2025

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT.

---

<div align="center">

**⭐ Si te gustó el proyecto, dale una estrella ⭐**

Desarrollado con ❤️ por estudiantes de TECSUP

</div>
