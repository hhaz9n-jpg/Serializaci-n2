import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val address: Address,
    val birthDate: String,
    val company: Company,
    val email: String,
    val firstname: String,
    val id: Int,
    val lastname: String,
    val login: Login,
    val phone: String,
    val website: String
)
@Serializable
data class Address(
    val city: String,
    val geo: Geo,
    val street: String,
    val suite: String,
    val zipcode: String
)
@Serializable
data class Company(
    val bs: String,
    val catchPhrase: String,
    val name: String
)
@Serializable
data class Login(
    val md5: String,
    val password: String,
    val registered: String,
    val sha1: String,
    val username: String,
    val uuid: String
)
@Serializable
data class Geo(
    val lat: String,
    val lng: String
)
fun main() {

    val client = HttpClient.newHttpClient()

    val request = HttpRequest.newBuilder()
        .uri(URI.create("https://jsonplaceholder.org/users"))
        .GET()
        .build()

    val response = client.send(request, HttpResponse.BodyHandlers.ofString())

    val jsonBody = response.body()

    val users: List<User> = Json.decodeFromString(jsonBody)

    println("Hay un total de ${users.size} usuarios \n")
        menu(users)
    }
fun menu(users:List<User>){
    println("Elige una opción")
    println("1 - Usuarios ordenados por apellido")
    println("2 - Usuarios agrupados por ciudad")
    println("3 - Buscar usuarios por empresa")
    println("4 - Estadísticas de dominios de email")
    println("5 - Salir")
    when (readln()) {
        "1" -> ordenarPorApellido(users)
        "2" -> agruparPorCiudad(users)
        "3" -> buscarPorEmpresa(users)
        "4" -> estadisticasEmail(users)
        "5" -> return
        else -> println("Opción no válida")
    }

}
fun ordenarPorApellido(users: List<User>) {
    val ordenados = users.sortedBy { it.lastname }

    println("\nUsuarios ordenados por apellido")
    ordenados.forEach {
        println("${it.lastname}, ${it.firstname}")
    }
}
fun agruparPorCiudad(users: List<User>){
    val agrupados = users.groupBy {it.address.city}

    println("Numero de usuarios en cada ciudad")
    agrupados.forEach { (city, lista) ->
        println("$city -> ${lista.size} usuarios")
    }
}
fun buscarPorEmpresa(users: List<User>) {
    print("Introduce nombre de empresa ")
    val empresa = readln()

    val filtrados = users
        .filter { it.company.name.contains(empresa, ignoreCase = true) }
        .sortedBy { it.lastname }

    if (filtrados.isEmpty()) {
        println("No se encontraron usuarios para esa empresa.")
    } else {
        println("\nUsuarios encontrados")
        filtrados.forEach {
            println("${it.firstname} ${it.lastname} - ${it.company.name}")
        }
    }
}
fun estadisticasEmail(users: List<User>) {

    val dominios = users
        .map { it.email.substringAfter("@") }
        .groupingBy<String,String> { it }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }

    println("\nDominios de email más usados:")
    dominios.forEach {
        println("${it.first} -> ${it.second}")
    }
}