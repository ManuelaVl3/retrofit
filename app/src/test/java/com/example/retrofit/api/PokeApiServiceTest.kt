package com.example.retrofit.api

import com.example.retrofit.data.api.PokeApiService
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import strikt.api.expectThat
import strikt.assertions.isEqualTo
import strikt.assertions.isNotNull

class PokeApiServiceTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: PokeApiService

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/")) // URL del servidor simulado
            .addConverterFactory(GsonConverterFactory.create()) // Converter JSON
            .build()
            .create(PokeApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `ejemplo basico - obtener lista de pokemon`() = runTest {
        val jsonResponse = """
            {
                "count": 1302,
                "next": null,
                "previous": null,
                "results": [
                    {
                        "name": "pikachu",
                        "url": "https://pokeapi.co/api/v2/pokemon/25/"
                    }
                ]
            }
        """.trimIndent()

        // Encolar la respuesta en MockWebServer
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(jsonResponse)
        )

        val resultado = apiService.getPokemonList(limit = 20)

        expectThat(resultado) {
            get { count }.isEqualTo(1302)
            get { results.size }.isEqualTo(1)
            get { results[0].name }.isEqualTo("pikachu")
        }
    }

    @Test
    fun `verificar que los parametros se envian correctamente`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"count":0,"next":null,"previous":null,"results":[]}""")
        )

        apiService.getPokemonList(limit = 100, offset = 50)

        val peticion = mockWebServer.takeRequest()
        
        expectThat(peticion.path)
            .isNotNull()
            .isEqualTo("/pokemon?limit=100&offset=50")
    }

    @Test
    fun `obtener detalles de un pokemon especifico`() = runTest {
        val jsonResponse = """
            {
                "id": 25,
                "name": "pikachu",
                "height": 4,
                "weight": 60,
                "sprites": {
                    "front_default": "https://example.com/pikachu.png",
                    "other": null
                },
                "types": [
                    {
                        "slot": 1,
                        "type": {
                            "name": "electric"
                        }
                    }
                ],
                "abilities": [],
                "stats": []
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(jsonResponse)
        )

        val pikachu = apiService.getPokemonDetail("pikachu")

        expectThat(pikachu) {
            get { id }.isEqualTo(25)
            get { name }.isEqualTo("pikachu")
            get { height }.isEqualTo(4)
            get { weight }.isEqualTo(60)
            get { types[0].type.name }.isEqualTo("electric")
        }
    }

    @Test
    fun `manejar respuesta con lista vacia`() = runTest {
        val jsonResponse = """
            {
                "count": 0,
                "next": null,
                "previous": null,
                "results": []
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(jsonResponse)
        )

        val resultado = apiService.getPokemonList()

        expectThat(resultado) {
            get { count }.isEqualTo(0)
            get { results.size }.isEqualTo(0)
        }
    }

    @Test
    fun `verificar que se usa el metodo GET`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"count":0,"next":null,"previous":null,"results":[]}""")
        )

        apiService.getPokemonList()

        val peticion = mockWebServer.takeRequest()
        expectThat(peticion.method).isEqualTo("GET")
    }

    @Test
    fun `verificar deserializacion de multiples pokemon`() = runTest {
        val jsonResponse = """
            {
                "count": 3,
                "next": null,
                "previous": null,
                "results": [
                    {"name": "bulbasaur", "url": "https://pokeapi.co/api/v2/pokemon/1/"},
                    {"name": "ivysaur", "url": "https://pokeapi.co/api/v2/pokemon/2/"},
                    {"name": "venusaur", "url": "https://pokeapi.co/api/v2/pokemon/3/"}
                ]
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(jsonResponse))

        val resultado = apiService.getPokemonList()

        expectThat(resultado.results[0].name).isEqualTo("bulbasaur")
        expectThat(resultado.results[1].name).isEqualTo("ivysaur")
        expectThat(resultado.results[2].name).isEqualTo("venusaur")
        
        expectThat(resultado.results[0].id).isEqualTo(1)
        expectThat(resultado.results[1].id).isEqualTo(2)
        expectThat(resultado.results[2].id).isEqualTo(3)
    }
}

