# MedicRural-PE

### Sistema de gestión de inventario de medicamentos e insumos médicos

## 1. Descripción del proyecto

MedicRural-PE es un proyecto académico desarrollado en Java que busca facilitar la gestión y el control de medicamentos e insumos médicos en establecimientos de salud rurales del Perú.

El sistema permite administrar la información del inventario, registrar medicamentos, consultar las cantidades disponibles y controlar las entradas y salidas de productos. También contempla la identificación de medicamentos con stock bajo y próximos a vencer.

El proyecto aplica conceptos de programación orientada a objetos, programación estructurada y programación funcional. Además, utiliza archivos JSON mediante la biblioteca Gson para almacenar y recuperar la información del inventario.

## 2. Objetivo general

Desarrollar un sistema de gestión de inventario que facilite el control de medicamentos e insumos médicos, permitiendo organizar las existencias y detectar posibles situaciones de desabastecimiento en establecimientos de salud rurales.

## 3. Objetivos específicos

- Registrar medicamentos e insumos médicos.
- Consultar los productos disponibles.
- Actualizar las cantidades del inventario.
- Registrar entradas y salidas de productos.
- Identificar medicamentos con stock bajo.
- Detectar medicamentos próximos a vencer.
- Generar reportes generales del inventario.

## 4. Funcionalidades del sistema

El proyecto contempla las siguientes funcionalidades:

- Registro de medicamentos e insumos médicos.
- Consulta de productos registrados.
- Actualización de existencias.
- Control de entradas y salidas.
- Identificación de productos agotados o con stock bajo.
- Detección de medicamentos próximos a vencer.
- Generación de reportes del inventario.

**Nota:** Las funcionalidades deben corresponder a los módulos que se encuentren implementados y funcionando en la versión actual del programa.

## 5. Tecnologías utilizadas

| Tecnología | Utilidad |
|---|---|
| Java 17 | Lenguaje de programación principal. |
| Apache NetBeans | Entorno de desarrollo utilizado. |
| Apache Maven | Administración del proyecto y sus dependencias. |
| Gson | Lectura y escritura de información JSON. |
| JSON | Almacenamiento de los datos del inventario. |
| Git | Control de versiones del proyecto. |
| GitHub | Almacenamiento y seguimiento del desarrollo. |
| JUnit | Herramienta prevista para las pruebas automatizadas. |

## 6. Estructura del proyecto

La organización prevista del proyecto es la siguiente:

```text
MedicRural-PE/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── MedicRuralPE.java
│   │
│   └── test/
│       └── java/
│           └── MedicRuralPETest.java
│
├── documentos/
│   └── diagrama_uml.png
│
├── evidencias/
│   ├── ejecucion.png
│   └── pruebas.png
│
├── medicamentos.json
├── pom.xml
├── README.md
└── .gitignore
```

**Nota:** Esta estructura es una referencia de organización. Los archivos y carpetas deben coincidir con los que realmente existen en el repositorio. La carpeta de pruebas se incorporará cuando se configure JUnit.

## 7. Instalación y ejecución

### 7.1. Requisitos previos

Para trabajar con el proyecto se necesita:

- Java JDK 17 o superior.
- Apache NetBeans.
- Apache Maven.
- Conexión a Internet para descargar las dependencias iniciales.

### 7.2. Configuración del proyecto

El proyecto utiliza Maven para administrar sus dependencias. La biblioteca Gson se declara en el archivo `pom.xml`, que permite configurar los recursos necesarios para su funcionamiento.

### 7.3. Abrir el proyecto en NetBeans

1. Abrir Apache NetBeans.
2. Seleccionar **File → Open Project**.
3. Buscar la carpeta `MedicRural-PE`.
4. Seleccionar el proyecto Maven.
5. Esperar a que se carguen las dependencias.
6. Abrir la clase principal del sistema.
7. Ejecutar el proyecto.

El programa mostrará el menú principal en la consola, desde donde se podrán utilizar las opciones que estén implementadas.

### 7.4. Compilación desde la terminal

Para compilar el proyecto:

```bash
mvn clean compile
```

Para ejecutar las pruebas automatizadas, cuando JUnit esté configurado y existan pruebas implementadas:

```bash
mvn test
```

## 8. Conceptos de programación aplicados

### 8.1. Programación orientada a objetos

Se utilizan clases y objetos para representar los elementos del sistema, como medicamentos, movimientos y operaciones del inventario. También se consideran principios de encapsulamiento y reutilización del código.

Los patrones Singleton y Factory se documentan como parte del diseño del proyecto, siempre que estén implementados en las clases correspondientes.

### 8.2. Programación estructurada

Se utilizan métodos, estructuras condicionales y repetitivas para organizar las operaciones del sistema, validar los datos y controlar el funcionamiento del inventario.

### 8.3. Programación funcional

Se consideran herramientas de Java como Stream API, `filter()` y `map()` para procesar colecciones de medicamentos y obtener información específica, como los productos con stock bajo.

### 8.4. Manejo de excepciones

Se emplean mecanismos como `try`, `catch` y validaciones para controlar errores y evitar operaciones incorrectas, por ejemplo, registrar cantidades negativas o retirar más productos de los disponibles.

## 9. Pruebas del sistema

Se contempla la incorporación de pruebas automatizadas utilizando JUnit para verificar el comportamiento de las operaciones principales del inventario.

Entre los casos que se propone evaluar están:

- Creación y registro de medicamentos.
- Actualización del stock.
- Registro de entradas y salidas.
- Detección de productos con stock bajo.
- Validación de cantidades.
- Consulta de medicamentos próximos a vencer.

Las pruebas se organizarán en `src/test/java` una vez implementadas.

## 10. Alcance y limitaciones

MedicRural-PE es un prototipo académico que busca demostrar la aplicación de conceptos de programación en la gestión de inventarios de establecimientos de salud rurales.

El sistema utiliza archivos JSON para almacenar información y funciona mediante una interfaz de consola.

No está conectado a una plataforma médica real ni reemplaza los sistemas oficiales de gestión de establecimientos de salud.

## 11. Integrantes del equipo

- Mateo Oroche
- Leonel Morales
- Ruddy Raraz
- Valentino Pomalaya

---

**MedicRural-PE | Proyecto académico desarrollado en Java.**
