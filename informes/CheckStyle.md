## CheckStyle

CheckStyle es una herramienta de análisis **estático**, de **caja blanca**, centrada en aspectos **no funcionales**
(estilo y mantenibilidad): analiza el código fuente sin ejecutarlo y comprueba que cumple un conjunto de reglas de
formato, nomenclatura y buenas prácticas.

### Configuración

Se añade el plugin `maven-checkstyle-plugin` 3.6.0 al `pom.xml`, con el motor `checkstyle` 14.1.0. Las reglas se
encuentran definidas en:

```text
config/checkstyle/checkstyle.xml
```

### Ejecución

Para ejecutar la comprobación:

```bash
./mvnw checkstyle:check
```

Este comando comprueba las reglas configuradas y genera el resultado en:

```text
target/checkstyle-result.xml
```

También se puede ejecutar mediante Maven:

```bash
mvn checkstyle:check
```

Para generar el informe de CheckStyle:

```bash
./mvnw checkstyle:checkstyle
```

> El POM padre configura `failOnViolation=false`, así que las violaciones se muestran como aviso y el build no falla.

### Reglas aplicadas

* **LineLength**: longitud máxima de 100 caracteres por línea, solo en ficheros Java (`fileExtensions = java`).

* **JavadocMethod**: comprueba la documentación Javadoc de los métodos.

* **JavadocType**: comprueba la documentación Javadoc de clases e interfaces.

* **MissingJavadocType**: detecta clases e interfaces que no tienen documentación Javadoc.

* **AvoidStarImport**: evita los imports mediante `*`.

* **UnusedImports**: detecta imports que no se utilizan.

* **CustomImportOrder**: comprueba que los imports sigan el orden establecido.

* **EmptyLineSeparator**: comprueba la separación mediante líneas vacías.

* **NeedBraces**: exige llaves en estructuras de control.

* **OneStatementPerLine**: exige una única sentencia por línea.

* **WhitespaceAround**: comprueba los espacios alrededor de operadores y estructuras.

* **WhitespaceAfter**: comprueba los espacios después de determinados elementos.

* **TypeName**: comprueba la nomenclatura de las clases.

* **MethodName**: comprueba la nomenclatura de los métodos.

* **MemberName**: comprueba la nomenclatura de los atributos.

* **ParameterName**: comprueba la nomenclatura de los parámetros.

* **LocalVariableName**: comprueba la nomenclatura de las variables locales.

* **ClassTypeParameterName**: comprueba la nomenclatura de los parámetros de tipo de las clases.

* **VisibilityModifier**: comprueba que los miembros tengan un modificador de visibilidad adecuado.

* **MagicNumber**: detecta el uso de números mágicos en el código.

* **EqualsHashCode**: comprueba que las clases que sobrescriben `equals()` también sobrescriban `hashCode()`.

* **ReturnCount**: limita el número de sentencias `return` de un método.

* **FinalClass**: detecta clases que podrían declararse como `final`.

* **MethodLength**: limita la longitud de los métodos.

* **ClassFanOutComplexity**: controla el número de clases de las que depende una clase.

* **TodoComment**: detecta comentarios que contienen `TODO`.

* **Regexp**: permite comprobar patrones mediante expresiones regulares.

### Resultados

En el código Java se detectan **167 violaciones**, todas en 5 reglas:

| Regla | Violaciones | Qué indica |
|---|---:|---|
| `EmptyLineSeparator` | 111 | Atributos sin línea en blanco entre ellos y `package` pegado a la licencia |
| `LineLength` | 26 | Líneas de más de 100 caracteres |
| `CustomImportOrder` | 15 | Líneas en blanco extra entre imports del mismo grupo |
| `NeedBraces` | 11 | `if` sin llaves en `OrderController` |
| `ReturnCount` | 4 | Métodos de controlador con más de 2 `return` |

El resto de reglas (Javadoc, nomenclatura, visibilidad, `MagicNumber`, etc.) no detectan nada. Casi todas las
violaciones son de formato; las más relevantes están en `OrderController`.

**Falsos positivos corregidos.** En la primera ejecución salían 246 violaciones, y el total cambiaba de una
ejecución a otra (267 en otra). El motivo era que `LineLength` también revisaba ficheros que no son código:
`.mvn/wrapper/maven-wrapper.properties` y los ficheros de caché de `target/` (`formatter-maven-cache.properties` e
`impsort-maven-cache.properties`), que crecen con cada compilación. Se limitó la regla a ficheros Java
(`<property name="fileExtensions" value="java"/>` en `config/checkstyle/checkstyle.xml`) y ahora Maven da siempre
**167**.

Hay una issue por regla: **#24** (`EmptyLineSeparator`), **#25** (`LineLength`), **#26** (`CustomImportOrder`),
**#27** (`NeedBraces`) y **#28** (`ReturnCount`). Sustituyen a la issue #2, que las agrupaba todas.

El análisis completo está en [`CheckStyle-detallado.md`](CheckStyle-detallado.md).
