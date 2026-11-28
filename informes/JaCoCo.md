# Medición de cobertura con JaCoCo

## Qué hace JaCoCo

JaCoCo instrumenta el código durante las pruebas y registra qué instrucciones,
líneas, ramas y métodos se ejecutaron. Su informe ayuda a identificar partes
del código que las pruebas no alcanzan.

La cobertura no demuestra que el comportamiento sea correcto: una línea puede
ejecutarse sin que la prueba compruebe el resultado esperado. Por eso se debe
interpretar junto con los resultados de las pruebas, no como una medida
aislada de calidad.

## Uso en este proyecto

El [pom.xml](../pom.xml) del proyecto no declara JaCoCo porque lo **hereda del POM
padre** (`org.mybatis:mybatis-parent:53`, versión 0.8.15). El padre ya engancha
el objetivo `prepare-agent` a los tests, así que en cada `test` se genera
`target/jacoco.exec` sin configurar nada más. El informe se pide con
`jacoco:report`.

Como el perfil `jqwik` solo ejecuta las clases `*PropertiesTest`, para medir la
cobertura de **todas** las pruebas juntas hay que lanzar las dos ejecuciones
seguidas. JaCoCo acumula los datos en el mismo `target/jacoco.exec` y el
informe final incluye ambas. Ejecutarlo desde la raíz del proyecto:

```sh
./mvnw clean test
./mvnw -P jqwik -Dmaven.test.failure.ignore=true test jacoco:report
```

En Windows (PowerShell):

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd -P jqwik "-Dmaven.test.failure.ignore=true" test jacoco:report
```

La opción `-Dmaven.test.failure.ignore=true` hace que Maven continúe después
de los fallos de pruebas y ejecute `jacoco:report`. Hace falta porque tres
propiedades de jqwik fallan a propósito (issues #10, #11 y #12). No hace que
esas pruebas pasen: hay que revisar por separado la salida de jqwik.

Para medir solo una parte de las pruebas, se borra antes `target/jacoco.exec`
y se lanza únicamente la ejecución que interese (`./mvnw test jacoco:report`
para las pruebas JUnit o el segundo comando para las de jqwik).

## Consultar el informe

JaCoCo genera el informe HTML en:

```text
target/site/jacoco/index.html
```

Abrir ese archivo en un navegador para consultar el resumen y navegar por
paquetes y clases. Las métricas `Missed Instructions`, `Missed Branches`,
`Missed Lines` y `Missed Methods`, junto con sus columnas de cobertura,
permiten distinguir el código cubierto del no cubierto.

Los datos binarios de la ejecución se guardan por defecto en
`target/jacoco.exec`; el informe CSV, si se genera, está en
`target/site/jacoco/jacoco.csv`. Estos archivos están bajo `target/` y se
regeneran al volver a ejecutar Maven.

Al analizar los resultados, consultar también la cobertura por clase; el
porcentaje global puede incluir partes de la aplicación que las propiedades
no están diseñadas para ejercitar.

## Qué tipo de cobertura mide

JaCoCo trabaja sobre el *bytecode* y da cuatro métricas distintas:

| Métrica | Qué cuenta |
| --- | --- |
| Instrucciones | Instrucciones de *bytecode* ejecutadas. Es la medida más fina. |
| Ramas | Salidas de cada `if`, `switch` o condición (`&&`, `\|\|`). Un `if` tiene dos ramas: la del caso verdadero y la del falso. |
| Líneas | Líneas de código fuente con al menos una instrucción ejecutada. |
| Métodos | Métodos con al menos una instrucción ejecutada. |

La cobertura de **ramas** es la más exigente: una línea como
`if (a == null || a.isEmpty())` cuenta como cubierta en cuanto se ejecuta una
vez, pero sus ramas solo están cubiertas si se prueban todos los casos
(`a` nulo, `a` vacío y `a` con contenido).

## Resultados

Medición del 28/11/2026 sobre las 19 clases de `src/main/java`:

| Pruebas ejecutadas | Instrucciones | Ramas | Líneas | Métodos |
| --- | ---: | ---: | ---: | ---: |
| Solo JUnit (unitarias, integración y ArchUnit: 147 tests) | 95,3 % | 74,5 % (73/98) | 95,4 % (579/607) | 97,6 % |
| Solo jqwik (58 propiedades) | 99,2 % | 100 % (98/98) | 99,0 % (601/607) | 98,8 % |
| **Todas juntas** | **100 %** | **100 %** | **100 %** | **100 %** |

**Qué falta con cada grupo de pruebas por separado:**

- **Solo JUnit.** Faltan 25 ramas y 28 líneas, casi todas en
  `OrderController` (19 ramas y 18 líneas). Son los `if (... != null)` de
  `newOrder`, que copian los campos del formulario al pedido de la sesión: los
  tests originales solo prueban un formulario. También faltan algunos *getters*
  de `Item` y `Category`, y ramas de validación de `CartController`,
  `CatalogController` y `AccountSession`.
- **Solo jqwik.** Falta únicamente `StaxFactoryInitializationListener`
  (6 líneas), una clase de configuración del servidor que las propiedades no
  están pensadas para probar. Ya la cubre su test JUnit.

Juntas, cada grupo cubre lo que le falta al otro y se alcanza el **100 % en las
cuatro métricas**, así que no queda código sin ejecutar que haya que justificar.

## Qué significa este 100 %

Una cobertura del 100 % indica que **todo el código se ejecuta** durante las
pruebas, pero **no que se compruebe todo lo que hace**. Una prueba puede pasar
por una línea sin verificar su resultado.

Lo confirma PITest (ver [piTest.md](piTest.md)): con este mismo 100 % de
cobertura de líneas, siguen sobreviviendo mutantes. Por ejemplo, en
`OrderController.newOrder` se pueden eliminar llamadas que copian datos al
pedido sin que falle ninguna prueba (issue #20). Por eso la cobertura se usa
aquí para encontrar código **sin probar**, y la mutación para valorar la
**calidad** de las pruebas que sí lo ejecutan.
