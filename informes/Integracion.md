# Pruebas de integración

## Qué es una prueba de integración

Una prueba unitaria comprueba una pieza aislada: si un controlador depende de
un servicio, el servicio se sustituye por un *mock*. Una prueba de integración
hace lo contrario: ejecuta varias piezas reales juntas y comprueba que
cooperan bien.

En JPetStore, una petición pasa por tres capas antes de llegar a los datos:

```text
Controlador  →  Servicio  →  Mapper (MyBatis)  →  Base de datos
```

Las pruebas de integración recorren esa cadena completa. Son pruebas
**dinámicas**, **funcionales** y de **caja negra**: llaman a los controladores
igual que lo haría el navegador y comprueban el resultado (la vista devuelta,
lo que queda en la sesión o en la base de datos), sin mirar cómo está hecho
por dentro.

## Aplicación en este proyecto

Las pruebas están en
[src/test/java/org/mybatis/jpetstore/integration/](../src/test/java/org/mybatis/jpetstore/integration):

```text
integration/
├── IntegrationTestContext.java   # configuración común de Spring
├── AccountIntegrationTest.java   # cuentas e inicio de sesión
├── CartIntegrationTest.java      # carrito
├── CatalogIntegrationTest.java   # catálogo y búsqueda
└── OrderIntegrationTest.java     # pedidos
```

Todas usan el mismo contexto de Spring, `IntegrationTestContext`, que crea los
controladores, los servicios y los mappers **reales**. No hay ningún *mock*.
La base de datos es la HSQLDB en memoria del proyecto, cargada con sus datos
de ejemplo.

Cada clase lleva `@Transactional`: Spring deshace los cambios en la base de
datos al terminar cada test. Así, un test que crea un pedido o una cuenta no
afecta a los demás, y el orden de ejecución da igual.

La sesión HTTP y el modelo de la vista se simulan con `MockHttpSession`,
`MockHttpServletRequest` y `ExtendedModelMap` de Spring. No hace falta
arrancar un servidor.

Cada test comprueba **un solo aspecto** y tiene un único `assertThat`. El
nombre del test describe ese aspecto, por ejemplo
`confirmedOrderDecreasesTheInventory`.

## Escenarios probados

**`AccountIntegrationTest`** (7): `AccountController` → `AccountService` →
`AccountMapper` y `ProductMapper`.

| Test | Qué comprueba |
| --- | --- |
| `signonWithValidCredentialsAuthenticatesTheUser` | Con usuario y contraseña correctos, la sesión queda autenticada |
| `signonWithWrongPasswordReturnsToTheSignonForm` | Con una contraseña incorrecta, vuelve al formulario |
| `signonDoesNotKeepThePasswordInTheSession` | La contraseña no se guarda en la sesión |
| `signonLoadsTheProductsOfTheFavouriteCategory` | Se cargan los productos de la categoría favorita del usuario |
| `newAccountCanSignOnWithItsPassword` | Una cuenta nueva se guarda y puede iniciar sesión |
| `editAccountStoresTheChangesInTheDatabase` | Los cambios de la cuenta llegan a la base de datos |
| `editAccountRefreshesTheFavouriteListInTheSession` | Al cambiar la categoría favorita, se actualiza la lista de la sesión |

**`CartIntegrationTest`** (7): `CartController` → `CatalogService` →
`ItemMapper`.

| Test | Qué comprueba |
| --- | --- |
| `addItemToCartUsesTheListPriceFromTheDatabase` | El precio del carrito es el de la base de datos |
| `addItemToCartChecksTheStockInTheDatabase` | El stock se consulta en la base de datos |
| `addingTheSameItemTwiceIncrementsItsQuantity` | Añadir dos veces el mismo artículo sube su cantidad |
| `addingTwoDifferentItemsAddsTwoLines` | Dos artículos distintos son dos líneas |
| `removeItemFromCartLeavesTheCartEmpty` | Quitar el único artículo deja el carrito vacío |
| `removeItemThatIsNotInTheCartShowsTheErrorView` | Quitar un artículo que no está muestra la página de error |
| `updateCartQuantitiesRecalculatesTheSubtotal` | Cambiar la cantidad recalcula el subtotal |

**`CatalogIntegrationTest`** (7): `CatalogController` → `CatalogService` →
`CategoryMapper`, `ProductMapper` e `ItemMapper`.

| Test | Qué comprueba |
| --- | --- |
| `viewCategoryLoadsAllProductsOfTheCategory` | Una categoría muestra todos sus productos |
| `viewCategoryLoadsTheCategoryName` | Se carga el nombre de la categoría |
| `viewProductLoadsTheItemsOfTheProduct` | Un producto muestra todos sus artículos |
| `viewItemLoadsTheProductOfTheItem` | Un artículo muestra el producto al que pertenece |
| `searchProductsIgnoresUpperCase` | La búsqueda no distingue mayúsculas |
| `searchProductsWithSeveralWordsReturnsTheProductsOfEachWord` | Con varias palabras, se devuelven los productos de cada una |
| `searchProductsWithoutMatchesReturnsAnEmptyList` | Una búsqueda sin resultados devuelve una lista vacía |

**`OrderIntegrationTest`** (9): el flujo completo de una compra, con
`AccountController`, `CartController` y `OrderController` → `OrderService` →
`OrderMapper`, `LineItemMapper`, `ItemMapper` y `SequenceMapper`.

La mayoría de tests parten del mismo escenario: el usuario `j2ee` inicia
sesión, añade dos unidades de `EST-1` al carrito y confirma el pedido.

| Test | Qué comprueba |
| --- | --- |
| `confirmedOrderIsStoredForTheUser` | El pedido aparece entre los pedidos del usuario |
| `confirmedOrderStoresItsLineItems` | Se guardan las líneas del pedido |
| `confirmedOrderStoresTheQuantityOfEachLine` | Se guarda la cantidad de cada línea |
| `confirmedOrderDecreasesTheInventory` | El stock baja en las unidades compradas |
| `confirmedOrderTakesItsIdFromTheOrderSequence` | El número de pedido sale de la secuencia de la base de datos |
| `confirmedOrderEmptiesTheCart` | El carrito se vacía al confirmar |
| `userCanViewTheirOwnOrder` | El usuario puede ver su propio pedido |
| `userCannotViewAnotherUsersOrder` | Otro usuario no puede ver ese pedido |
| `newOrderFormWithoutSignonRedirectsToTheSignonPage` | Sin iniciar sesión, se redirige al inicio de sesión |

## Selección de los datos

Los datos de entrada se eligieron por **clases de equivalencia**: para cada
operación se prueba al menos un caso válido y uno inválido o límite.

| Operación | Caso válido | Caso inválido o límite |
| --- | --- | --- |
| Iniciar sesión | Usuario y contraseña correctos | Contraseña incorrecta |
| Añadir al carrito | Un artículo | El mismo artículo dos veces; dos artículos distintos |
| Quitar del carrito | Un artículo que está en el carrito | Un artículo que no está |
| Buscar productos | Una palabra; varias palabras | En mayúsculas; sin resultados |
| Ver un pedido | El pedido propio | El pedido de otro usuario |
| Crear un pedido | Con la sesión iniciada | Sin iniciar sesión |

Los valores esperados (precios, productos de cada categoría, stock) son los
de los datos de ejemplo de la base de datos. Cuando el valor depende del
estado previo (el stock, el número de pedido o los pedidos del usuario), el
test lo lee antes de actuar y compara con él, en vez de usar un número fijo.

## Cómo ejecutar las pruebas

Se ejecutan con el resto de pruebas JUnit, desde la raíz del proyecto:

```sh
./mvnw test
```

Ejecutar solo las de integración:

```sh
./mvnw test -Dtest="*IntegrationTest"
```

## Resultados

Los 30 tests pasan. No han encontrado errores nuevos: los flujos principales
(iniciar sesión, comprar, buscar) funcionan bien cuando las capas trabajan
juntas.

Lo que sí han aportado es **calidad a las pruebas**. Según PITest (ver
[piTest.md](piTest.md)), los mutantes supervivientes bajaron de 31 a 28:

- `AccountSession.getMyList`: ningún test comprobaba la lista de favoritos que
  se guarda al iniciar sesión. Lo comprueba
  `signonLoadsTheProductsOfTheFavouriteCategory` (issue #22, cerrada).
- `OrderController.newOrder`: ningún test comprobaba que el carrito se vacía
  al confirmar el pedido. Lo comprueba `confirmedOrderEmptiesTheCart`.

En cobertura, el código que recorren ya lo cubrían las pruebas unitarias y
las propiedades de jqwik (ver [JaCoCo.md](JaCoCo.md)). Su valor no está en
ejecutar líneas nuevas, sino en comprobar que las piezas funcionan **juntas**,
con la base de datos real y sin *mocks*.

## Limitaciones

- No pasan por HTTP ni por las páginas JSP: llaman directamente a los
  controladores. Esa parte la cubre `ScreenTransitionIT`, la prueba con
  navegador que ya traía el proyecto original.
- La base de datos es HSQLDB en memoria, no la de producción.
- No prueban varios usuarios a la vez (concurrencia).
