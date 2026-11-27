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

El [pom.xml](../pom.xml) no declara actualmente el plugin de JaCoCo ni enlaza
sus objetivos al ciclo Maven. El siguiente comando ejecuta las pruebas del
perfil jqwik y, a continuación, solicita el informe de JaCoCo:

Ejecutarlo desde la raíz del proyecto:

```sh
./mvnw -P jqwik -Dmaven.test.failure.ignore=true test jacoco:report
```

La opción `-Dmaven.test.failure.ignore=true` hace que Maven continúe después
de los fallos de pruebas y ejecute `jacoco:report`. No hace que las pruebas
fallidas pasen: hay que revisar por separado la salida de jqwik. El informe
HTML solo se genera si JaCoCo recopiló datos de ejecución durante las pruebas.

El proyecto ya define `argLine` para iniciar Byte Buddy. La recopilación de
cobertura requiere que el agente de JaCoCo también esté conectado a Surefire y
que ambos argumentos de JVM se conserven. Si el informe no aparece o no
contiene datos, hay que comprobar esa configuración y que JaCoCo haya generado
`target/jacoco.exec`.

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
