# Mini proyecto: Higher Order Functions en criptografía

**Estudiante:** Jesús Maldonado  
**Materia:** Programación Funcional y Reactiva  
**Actividad:** Mini proyecto — Higher Order Functions en criptografía  
**Fecha de entrega:** 27 de noviembre de 2026  
**Lenguaje:** Scala

## 1. Introducción y objetivos

El mini proyecto consiste en desarrollar un motor de cifrado que permita cambiar la forma de transformar un mensaje sin modificar la función que lo procesa. Para ello se implementan los métodos César y XOR mediante funciones anónimas. Se utiliza `map` para recorrer los caracteres sin modificar la cadena original y `Try` para controlar errores.

Los objetivos son aplicar funciones de orden superior, pasar estrategias de cifrado como parámetros, transformar datos inmutables y validar los mensajes y las claves.

## 2. Estructura del repositorio

```text
.
├── README.md
├── scala/
│   └── Criptografia.scala
└── img/
    └── ejecucion.png
```

El código completo se encuentra en [Criptografia.scala](scala/Criptografia.scala). La carpeta `img` contiene la evidencia de ejecución que se incorpora al finalizar las pruebas.

## 3. Desarrollo

### 3.1. Función de orden superior

```scala
def procesarMensaje(mensaje: String, clave: Int,
                    cifrado: (Char, Int) => Char): Try[String] = {
  Try {
    if (mensaje == null || mensaje.isEmpty)
      throw new IllegalArgumentException("El mensaje no puede ser nulo o vacio.")

    mensaje.map(c => cifrado(c, clave))
  }
}
```

`procesarMensaje` recibe un mensaje, una clave y una función que toma un carácter y un entero y devuelve otro carácter. Es una función de orden superior porque recibe otra función como argumento. Con `map`, la estrategia se aplica a cada carácter y se obtiene un nuevo `String`. `Try` devuelve `Success` si todo sale bien o `Failure` si se produce una excepción no fatal.

### 3.2. Cifrado César

Este método desplaza las letras del alfabeto inglés según la clave. Se utiliza una base diferente para mayúsculas y minúsculas, de modo que se conserve el tipo de letra.

```scala
val cesar: (Char, Int) => Char = (c, k) => {
  if (k < -25 || k > 25)
    throw new IllegalArgumentException("Clave Cesar invalida: debe estar entre -25 y 25.")

  val base = if (c >= 'A' && c <= 'Z') 'A'
             else if (c >= 'a' && c <= 'z') 'a'
             else throw new IllegalArgumentException("Cesar solo admite letras de A a Z.")

  (base + (c - base + k + 26) % 26).toChar
}
```

Se resta `base` para obtener la posición de la letra, se suma la clave y se aplica el módulo 26. Se añade 26 antes del módulo para evitar residuos negativos con las claves admitidas. Finalmente, se suma la base y se convierte el resultado a `Char`.

**Ejemplo:** con `AD` y clave `1`, A pasa a B y D pasa a E. El resultado es `BE`. Si se aplica la clave `-1`, se recupera `AD`.

### 3.3. Cifrado XOR

XOR compara los bits del código ASCII de cada carácter con los de la clave utilizando el operador `^`.

```scala
val xor: (Char, Int) => Char = (c, k) => {
  if (k < 0 || k > 127)
    throw new IllegalArgumentException("Clave XOR invalida: debe estar entre 0 y 127.")
  if (c.toInt > 127)
    throw new IllegalArgumentException("XOR solo admite caracteres ASCII de 0 a 127.")

  (c.toInt ^ k).toChar
}
```

`toInt` obtiene el código numérico, `^` aplica XOR y `toChar` vuelve a convertir el valor en un carácter. Si se repite el proceso con la misma clave se recupera el mensaje original.

Para el mensaje `scala` con clave `5`, la primera letra `s` tiene el código 115. Al realizar `115 ^ 5` se obtiene 118, que corresponde a `v`.

| Carácter | ASCII original | ASCII después de XOR | Resultado |
|---|---:|---:|---|
| s | 115 | 118 | v |
| c | 99 | 102 | f |
| a | 97 | 100 | d |
| l | 108 | 105 | i |
| a | 97 | 100 | d |

### 3.4. Manejo de errores

Para mostrar el resultado de `Try` se utiliza `match` con `Success` y `Failure`:

```scala
def mostrarResultado(titulo: String, resultado: Try[String]): Unit = {
  resultado match {
    case Success(texto) => println(s"$titulo: $texto")
    case Failure(error) => println(s"$titulo: Error: ${error.getMessage}")
  }
}
```

Las validaciones establecidas para este proyecto son:

| Dato | Condición válida |
|---|---|
| Mensaje | No debe ser `null` ni una cadena vacía. |
| Clave César | Entero entre -25 y 25, inclusive. |
| Caracteres César | Letras A–Z y a–z, sin espacios, números ni signos. |
| Clave XOR | Entero entre 0 y 127, inclusive. |
| Caracteres XOR | Cualquier carácter ASCII entre 0 y 127. |

Los límites son decisiones de implementación: la guía no especifica rangos exactos. César utiliza un alfabeto de 26 letras y XOR conserva todo el intervalo ASCII de 7 bits, incluidos caracteres de control, para permitir que cualquier salida válida pueda descifrarse. Algunos resultados XOR pueden no ser visibles en la terminal; los casos solicitados generan texto visible. La clave cero está permitida porque deja el mensaje sin cambios.

Si un dato no cumple su condición se lanza `IllegalArgumentException`. La excepción queda dentro de `Failure`, se muestra un mensaje descriptivo y el programa continúa con la siguiente prueba.

## 4. Pruebas de cifrado y descifrado

### 4.1. César

```scala
val cifradoCesar = procesarMensaje("FUNCIONAL", 3, cesar)
val descifradoCesar = cifradoCesar.flatMap(m => procesarMensaje(m, -3, cesar))
```

### 4.2. XOR

```scala
val cifradoXor = procesarMensaje("scala", 5, xor)
val descifradoXor = cifradoXor.flatMap(m => procesarMensaje(m, 5, xor))
```

En ambos casos, `flatMap` permite aplicar el descifrado únicamente si el cifrado fue exitoso, sin tener que extraer manualmente el valor de `Try`.

| Método | Mensaje | Clave de cifrado | Cifrado esperado | Clave de descifrado | Mensaje recuperado esperado |
|---|---|---:|---|---:|---|
| César | FUNCIONAL | 3 | IXQFLRQDO | -3 | FUNCIONAL |
| XOR | scala | 5 | vfdid | 5 | scala |

### 4.3. Pruebas de errores

| Prueba | Entrada | Resultado esperado |
|---|---|---|
| Mensaje vacío | `""`, César, 3 | Failure: mensaje vacío o nulo |
| Mensaje nulo | `null`, César, 3 | Failure: mensaje vacío o nulo |
| Clave César inválida | `ABC`, 100 | Failure: clave fuera del rango |
| Clave XOR inválida | `scala`, 200 | Failure: clave fuera del rango |
| Carácter especial | `HOLA!`, César, 3 | Failure: carácter no admitido |
| Carácter no ASCII | `niño`, XOR, 5 | Failure: carácter no ASCII |

El método `main` incluye las diez comprobaciones mediante `assert`: cuatro resultados correctos y seis casos que deben producir `Failure` (estos últimos se agrupan con `forall`). Si alguna comprobación no se cumple, el programa indica un fallo de aserción.

## 5. Ejecución y resultados

No se requieren bibliotecas externas. Con Scala CLI instalado, desde la raíz del repositorio:

```bash
scala run scala/Criptografia.scala
```

Si se dispone de Scala CLI como comando `scala-cli`, también se puede usar:

```bash
scala-cli run scala/Criptografia.scala
```

Otra opción con el compilador y ejecutor tradicionales de Scala es:

```bash
scalac -d . scala/Criptografia.scala
scala Criptografia
```

### Salida esperada

La siguiente salida sirve como referencia para comprobar los resultados de las pruebas. La evidencia de ejecución se presenta en la captura de la sección siguiente.

```text
=== CIFRADO CESAR ===
Cifrado (3): IXQFLRQDO
Descifrado (-3): FUNCIONAL

=== CIFRADO XOR ===
Cifrado (5): vfdid
Descifrado (5): scala

=== PRUEBAS DE ERRORES ===
Mensaje vacio: Error: El mensaje no puede ser nulo o vacio.
Mensaje nulo: Error: El mensaje no puede ser nulo o vacio.
Clave Cesar 100: Error: Clave Cesar invalida: debe estar entre -25 y 25.
Clave XOR 200: Error: Clave XOR invalida: debe estar entre 0 y 127.
Caracter especial Cesar: Error: Cesar solo admite letras de A a Z.
Caracter no ASCII XOR: Error: XOR solo admite caracteres ASCII de 0 a 127.

Todas las comprobaciones fueron correctas.
```

### Evidencia de ejecución

![Ejecución de las pruebas de cifrado, descifrado y manejo de errores](img/ejecucion.png)

La captura debe mostrar los resultados de César y XOR, las seis validaciones de errores y el mensaje final de comprobación.

## 6. Preguntas para reflexionar

### ¿Por qué XOR es su propia función inversa mientras que César necesita invertir la clave?

XOR tiene la propiedad de que `(x ^ k) ^ k` devuelve `x`: cada bit que se cambió con la clave vuelve a su valor original al aplicar esa misma clave. Por ejemplo, `115 ^ 5 = 118` y `118 ^ 5 = 115`. En César, por el contrario, sumar 3 desplaza la letra hacia adelante; para volver a su posición original se debe restar 3 (módulo 26).

### ¿Qué ventajas tiene map sobre un bucle for tradicional?

`map` expresa directamente que se quiere transformar cada carácter del mensaje. No es necesario manejar índices ni construir manualmente una cadena con una variable que cambie en cada iteración. Además, el mensaje original permanece intacto. Un `for` con `yield` también puede expresar transformaciones, pero `map` resulta sencillo para este caso.

### ¿Cómo ayuda el tipado estático al pasar funciones como argumentos?

El tipo `(Char, Int) => Char` obliga a que la función recibida tenga dos parámetros compatibles con `Char` e `Int` y devuelva `Char`. Por ejemplo, una función que recibe un solo `String` no se puede pasar como estrategia. El compilador detecta esa incompatibilidad antes de ejecutar el programa. Esto no sustituye las validaciones de datos, como comprobar el rango de la clave.

## 7. Conclusión

El diseño permite usar un mismo motor para dos estrategias distintas. Las funciones anónimas definen la transformación, `map` aplica esa transformación y `Try` permite manejar los errores sin interrumpir las pruebas. Con ello se practican los conceptos de orden superior, inmutabilidad y manejo de excepciones. César y XOR se utilizan aquí con fines didácticos; no ofrecen seguridad suficiente para proteger información real.
