package com.example.doeai.mapa.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/**
 * DTOs: o formato exato do JSON da API Nominatim (OpenStreetMap).
 * ignoreUnknownKeys = true permite declarar só os campos que usamos.
 * A API devolve lat/lon como texto, por isso String.
 */
@Serializable
data class LugarDto(
    val lat: String,
    val lon: String,
    @SerialName("display_name") val nomeCompleto: String,
    val address: EnderecoDto? = null,
    // Retângulo do lugar: [sul, norte, oeste, leste], como texto
    val boundingbox: List<String> = emptyList(),
)

@Serializable
data class EnderecoDto(
    val road: String? = null,
    val suburb: String? = null,
    val neighbourhood: String? = null,
    val quarter: String? = null,
    @SerialName("city_district") val distrito: String? = null,
    val city: String? = null,
    val town: String? = null,
    val village: String? = null,
    val municipality: String? = null,
    val state: String? = null,
)

/**
 * Resposta da API ViaCEP (https://viacep.com.br), usada quando o usuário digita um CEP.
 * Quando o CEP não existe, a API devolve só {"erro": "true"} (às vezes sem aspas),
 * por isso "erro" é um JsonElement: aceita texto ou verdadeiro/falso.
 */
@Serializable
data class CepDto(
    val logradouro: String = "",
    val bairro: String = "",
    val localidade: String = "",
    val uf: String = "",
    val erro: JsonElement? = null,
)

object ClienteHttp {
    fun criar(): HttpClient = HttpClient(Android) {
        // Lança ResponseException quando o status HTTP não é 2xx.
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 10_000
            requestTimeoutMillis = 15_000
        }
        defaultRequest {
            // A política de uso do Nominatim exige um User-Agent que identifique o app.
            header(HttpHeaders.UserAgent, "DoeAi/1.0 (trabalho academico UNASP-SP)")
        }
    }
}

/** Serviço de rede: converte um endereço digitado em coordenadas (geocodificação). */
class GeocodingApi(private val client: HttpClient) {

    // A política do Nominatim permite no máximo 1 requisição por segundo.
    // O Mutex enfileira as chamadas e o delay garante o intervalo mínimo entre elas.
    private val fila = Mutex()
    private var ultimaChamadaMs = 0L

    /**
     * Busca livre: "Vila Mariana", "Campinas", "Av. Paulista, 1000"...
     * viewbox: dá preferência (sem obrigar) a resultados na Grande São Paulo,
     * onde ficam os pontos de coleta. Assim "Vila Mariana" acha a de SP, e não outra.
     * Devolve até 5 lugares; o repositório escolhe o melhor.
     */
    suspend fun buscarEndereco(texto: String): List<LugarDto> = chamarNominatim {
        parameter("q", texto)
    }

    /** Busca por partes (rua, cidade, estado): mais precisa quando já sabemos cada parte (ex.: vindo do CEP). */
    suspend fun buscarEstruturado(rua: String, cidade: String, estado: String): List<LugarDto> = chamarNominatim {
        if (rua.isNotBlank()) parameter("street", rua)
        parameter("city", cidade)
        parameter("state", estado)
        parameter("country", "Brasil")
    }

    /** Busca só a cidade (ex.: "Campinas", "SP"): usada para pegar os limites da cidade inteira. */
    suspend fun buscarCidade(cidade: String, estado: String): List<LugarDto> = chamarNominatim {
        parameter("city", cidade)
        if (estado.isNotBlank()) parameter("state", estado)
        parameter("country", "Brasil")
    }

    /** CEP (só os 8 números) -> rua, bairro, cidade e UF, pela API ViaCEP. Null = CEP não existe. */
    suspend fun buscarCep(cep: String): CepDto? {
        val resposta: CepDto = client.get("https://viacep.com.br/ws/$cep/json/").body()
        return if (resposta.erro != null) null else resposta
    }

    // Parte comum das chamadas ao Nominatim: fila de 1 por segundo + parâmetros fixos.
    private suspend fun chamarNominatim(
        parametros: io.ktor.client.request.HttpRequestBuilder.() -> Unit,
    ): List<LugarDto> = fila.withLock {
        val espera = INTERVALO_MINIMO_MS - (System.currentTimeMillis() - ultimaChamadaMs)
        if (espera > 0) delay(espera)
        try {
            client.get("https://nominatim.openstreetmap.org/search") {
                parametros()
                parameter("format", "jsonv2")
                parameter("addressdetails", 1)
                parameter("limit", 5)
                parameter("countrycodes", "br")
                parameter("accept-language", "pt-BR")
                parameter("viewbox", VIEWBOX_GRANDE_SP)
                parameter("bounded", 0)
            }.body()
        } finally {
            ultimaChamadaMs = System.currentTimeMillis()
        }
    }

    private companion object {
        const val INTERVALO_MINIMO_MS = 1_100L

        // Retângulo da Grande São Paulo: oeste, norte, leste, sul (longitude/latitude)
        const val VIEWBOX_GRANDE_SP = "-47.20,-23.20,-46.20,-24.00"
    }
}
