## PITest

PITest es una herramienta de **pruebas de mutación**, **dinámica** y de **caja blanca**, que evalúa la **calidad de las
pruebas**: introduce pequeños fallos (*mutantes*) en el código de producción, por ejemplo cambiar `!=` por `==` o eliminar
una llamada, y ejecuta los tests sobre cada uno.

- Si algún test falla, el mutante queda **eliminado** (*killed*): los tests detectan ese fallo.
- Si todos los tests pasan, el mutante **sobrevive** (*survived*): el código se ejecuta, pero ningún test comprueba su resultado.

### Configuración

Se añade el plugin `pitest-maven` 1.25.8 al `pom.xml`, con `pitest-junit5-plugin` 1.2.3 para que encuentre los tests
de JUnit 5 (también ejecuta los de jqwik y ArchUnit). Se usan los mutadores por defecto (`DEFAULTS`).

| Parámetro | Valor | Motivo |
|---|---|---|
| `targetTests` | `org.mybatis.jpetstore.*Test` | Solo los tests unitarios |
| `excludedTestClasses` | `ScreenTransitionIT`, `performance.*` | La prueba de integración con Selenide y los tests de rendimiento de JETM son lentos y no comprueban resultados |
| `skipFailingTests` | `true` | Tres propiedades de jqwik fallan por errores reales del programa (#10, #11, #12) y PITest exige que todos los tests pasen antes de mutar |

### Ejecución

```bash
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage
```

Para incluir también los tests de jqwik (están en `src/jqwik-test/java` y solo se compilan con el perfil `jqwik`):

```bash
./mvnw -P jqwik test-compile org.pitest:pitest-maven:mutationCoverage
```

En Windows (PowerShell):

```powershell
.\mvnw.cmd -P jqwik test-compile org.pitest:pitest-maven:mutationCoverage
```

El informe HTML se genera en `target/pit-reports/`.

### Resultados

Se ejecutó PITest tres veces: con los tests originales de JPetStore, después de añadir los de jqwik y ArchUnit
(15/11) y después de añadir las pruebas de integración propias (28/11). El "después" se obtiene con el comando
que incluye el perfil `-P jqwik`; sin él, los tests de jqwik no se ejecutan y el resultado es menor.

| Métrica | Originales | + jqwik y ArchUnit (15/11) | + integración (28/11) |
|---|---:|---:|---:|
| Mutantes generados | 273 | 273 | 271 |
| Eliminados | 224 | 242 | 243 |
| Supervivientes | 31 | 31 | **28** |
| Sin cobertura | 18 | 0 | 0 |
| **Mutation score** | **82 %** | **89 %** | **90 %** |
| Test strength | 88 % | 89 % | 90 % |
| Cobertura de líneas | 95 % | 100 % | 100 % |

Los tests nuevos cubren todas las líneas, pero **cobertura del 100 % no significa tests perfectos**: siguen
sobreviviendo 28 mutantes en código que se ejecuta pero cuyo resultado nadie comprueba.

**Carencias de las pruebas (mutantes que sobreviven)**

- **`OrderController.newOrder` (24)**: no se comprueban los campos que se copian del formulario al pedido guardado en sesión (issue #20).
- **`AccountController.signon` (1)**: el borrado de la contraseña no se puede comprobar con la base de datos real, porque la
  consulta de inicio de sesión ya no lee la contraseña. Solo lo detectaría una prueba unitaria con un servicio simulado (issue #21).
- **`Cart.addItem`, `CartItem.setItem`, `LineItem.setItem` (3)**: no se verifica el efecto de estas llamadas (issue #23).

Las pruebas de integración eliminaron el mutante de `AccountSession.getMyList` (#22) y el de vaciar el carrito al
confirmar un pedido. El de `CartController.updateCartQuantities` (línea 164) lo elimina ahora una propiedad de jqwik.

**Error encontrado**

Al analizar el mutante de `updateCartQuantities` se localizó la causa de la issue **#12**: al poner la cantidad de un
producto a `0`, se borra de la lista del carrito (`itemList`) pero no de su mapa (`itemMap`). Si después se vuelve a
añadir, solo se incrementa su cantidad y el producto no aparece en el carrito ni cuenta en el subtotal. Lo demuestra
la propiedad `ControllerPropertiesTest.cartUpdateZeroQuantityRemovesItemFromCartList`, que falla.

El análisis completo está en [`piTest-detallado.md`](piTest-detallado.md).
