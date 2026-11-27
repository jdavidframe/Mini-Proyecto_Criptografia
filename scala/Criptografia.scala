import scala.util.{Try, Success, Failure}

object Criptografia {

  // Funcion de orden superior: recibe la estrategia de cifrado.
  def procesarMensaje(mensaje: String, clave: Int,
                      cifrado: (Char, Int) => Char): Try[String] = {
    Try {
      if (mensaje == null || mensaje.isEmpty)
        throw new IllegalArgumentException("El mensaje no puede ser nulo o vacio.")

      mensaje.map(c => cifrado(c, clave))
    }
  }

  // Lambda de Cesar: admite letras inglesas y claves de -25 a 25.
  val cesar: (Char, Int) => Char = (c, k) => {
    if (k < -25 || k > 25)
      throw new IllegalArgumentException("Clave Cesar invalida: debe estar entre -25 y 25.")

    val base = if (c >= 'A' && c <= 'Z') 'A'
               else if (c >= 'a' && c <= 'z') 'a'
               else throw new IllegalArgumentException("Cesar solo admite letras de A a Z.")

    // Se suma 26 para evitar residuos negativos al descifrar.
    (base + (c - base + k + 26) % 26).toChar
  }

  // Lambda XOR: la misma operacion cifra y descifra.
  val xor: (Char, Int) => Char = (c, k) => {
    if (k < 0 || k > 127)
      throw new IllegalArgumentException("Clave XOR invalida: debe estar entre 0 y 127.")
    if (c.toInt > 127)
      throw new IllegalArgumentException("XOR solo admite caracteres ASCII de 0 a 127.")

    (c.toInt ^ k).toChar
  }

  // Muestra el resultado sin detener el programa cuando ocurre un error.
  def mostrarResultado(titulo: String, resultado: Try[String]): Unit = {
    resultado match {
      case Success(texto) => println(s"$titulo: $texto")
      case Failure(error) => println(s"$titulo: Error: ${error.getMessage}")
    }
  }

  def main(args: Array[String]): Unit = {
    println("=== CIFRADO CESAR ===")
    val cifradoCesar = procesarMensaje("FUNCIONAL", 3, cesar)
    val descifradoCesar = cifradoCesar.flatMap(m => procesarMensaje(m, -3, cesar))
    mostrarResultado("Cifrado (3)", cifradoCesar)
    mostrarResultado("Descifrado (-3)", descifradoCesar)

    println("\n=== CIFRADO XOR ===")
    val cifradoXor = procesarMensaje("scala", 5, xor)
    val descifradoXor = cifradoXor.flatMap(m => procesarMensaje(m, 5, xor))
    mostrarResultado("Cifrado (5)", cifradoXor)
    mostrarResultado("Descifrado (5)", descifradoXor)

    println("\n=== PRUEBAS DE ERRORES ===")
    val vacio = procesarMensaje("", 3, cesar)
    val nulo = procesarMensaje(null, 3, cesar)
    val claveCesar = procesarMensaje("ABC", 100, cesar)
    val claveXor = procesarMensaje("scala", 200, xor)
    val caracterCesar = procesarMensaje("HOLA!", 3, cesar)
    val caracterXor = procesarMensaje("niño", 5, xor)

    mostrarResultado("Mensaje vacio", vacio)
    mostrarResultado("Mensaje nulo", nulo)
    mostrarResultado("Clave Cesar 100", claveCesar)
    mostrarResultado("Clave XOR 200", claveXor)
    mostrarResultado("Caracter especial Cesar", caracterCesar)
    mostrarResultado("Caracter no ASCII XOR", caracterXor)

    // Comprobaciones de los resultados y de los fallos esperados.
    assert(cifradoCesar == Success("IXQFLRQDO"))
    assert(descifradoCesar == Success("FUNCIONAL"))
    assert(cifradoXor == Success("vfdid"))
    assert(descifradoXor == Success("scala"))
    assert(List(vacio, nulo, claveCesar, claveXor, caracterCesar, caracterXor)
      .forall(r => r.isFailure))
    println("\nTodas las comprobaciones fueron correctas.")
  }
}
