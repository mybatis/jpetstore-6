# Pruebas basadas en propiedades con jqwik

## Qué hace jqwik

jqwik es una biblioteca de pruebas basadas en propiedades para Java. En vez
de comprobar un único ejemplo fijo, permite expresar una regla que debe
cumplirse y genera distintos datos de entrada para buscar casos que la
incumplan.

Las propiedades se marcan con `@Property`; los parámetros generados se
declaran con `@ForAll` y se pueden limitar con anotaciones como `@IntRange`.
Cuando encuentra un fallo, jqwik informa de un contraejemplo y de una semilla
que permite reproducir la ejecución. También intenta reducir el contraejemplo
a un caso más sencillo.

jqwik comprueba el comportamiento de las propiedades para los datos
generados. No mide tiempos de ejecución ni sustituye pruebas de rendimiento.

## Aplicación en este proyecto

Las pruebas existentes permanecen en `src/test/java`. Las propiedades jqwik se
mantienen aparte en `src/jqwik-test/java`:

```text
src/
├── test/java/       # pruebas JUnit existentes
└── jqwik-test/java/ # propiedades jqwik
```

El perfil Maven `jqwik`, definido en [pom.xml](../pom.xml), añade la carpeta de
pruebas jqwik, incorpora la dependencia `net.jqwik:jqwik` y configura Surefire
para ejecutar clases cuyo nombre termina en `PropertiesTest`.

Las propiedades cubren varias partes de la aplicación:

- [CartPropertiesTest.java](../src/jqwik-test/java/org/mybatis/jpetstore/domain/CartPropertiesTest.java):
  cantidades, artículos, totales de línea y subtotales del carrito.
- [DomainPropertiesTest.java](../src/jqwik-test/java/org/mybatis/jpetstore/domain/DomainPropertiesTest.java):
  reglas de las clases del dominio, incluidos productos, artículos y líneas
  de pedido.
- [ServicePropertiesTest.java](../src/jqwik-test/java/org/mybatis/jpetstore/service/ServicePropertiesTest.java):
  comportamiento de servicios con sus dependencias simuladas.
- [ControllerPropertiesTest.java](../src/jqwik-test/java/org/mybatis/jpetstore/web/controllers/ControllerPropertiesTest.java):
  rutas y resultados de controladores, incluidos los cambios del carrito.

Por ejemplo, `subtotalIsTheSumOfAllLineTotals` genera cantidades y precios para
dos artículos y comprueba que el subtotal sea la suma de los totales de línea.
`cartRemainsConsistentForLargeGeneratedQuantities` explora cantidades de hasta
1.000 unidades; comprueba la consistencia funcional del carrito, no su
rendimiento.

Las propiedades también han servido para encontrar contraejemplos relacionados
con:

- actualizar a cero la cantidad de un artículo: se retira de la lista, pero
  permanece en el mapa del carrito;
- establecer una cantidad negativa directamente en el carrito; y
- cambiar el precio de un artículo sin recalcular el total de su línea.

Estos casos están documentados por las propiedades
`cartUpdateZeroQuantityRemovesItemFromCartList` (issue #12),
`settingQuantityNeverLeavesANegativeCartQuantity` (#11) y
`changingAnItemPriceKeepsLineTotalAndSubtotalConsistent` (#10), respectivamente.

## Cómo ejecutar las pruebas

Desde la raíz del proyecto, ejecutar todas las propiedades jqwik:

```sh
./mvnw -P jqwik test
```

Ejecutar solo una clase:

```sh
./mvnw -P jqwik -Dtest=CartPropertiesTest test
```

Reproducir una ejecución usando la semilla que jqwik muestra en la salida:

```sh
./mvnw -P jqwik -Dtest=CartPropertiesTest -Djqwik.seed=SEED test
```

Sustituir `SEED` por la semilla concreta informada por jqwik.

Sin activar el perfil, se ejecutan las pruebas normales del proyecto:

```sh
./mvnw test
```

En la salida de jqwik conviene conservar el nombre de la propiedad que falló,
el contraejemplo, el número de intentos y la semilla. Una propiedad fallida es
un resultado de prueba que debe investigarse, no una ejecución satisfactoria.
