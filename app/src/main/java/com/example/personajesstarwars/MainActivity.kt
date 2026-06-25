package com.example.personajesstarwars

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class User(val id: Int, val name: String)

data class StarWarsCharacter(
    val id: Int,
    val name: String,
    val imageUrl: String
)

interface ApiService {
    @GET("users")
    suspend fun getUsers(): List<User>
}

object RetrofitInstance {
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

sealed interface UiState {
    object Loading : UiState
    data class Success(val characters: List<StarWarsCharacter>) : UiState
    object Error : UiState
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StarWarsScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StarWarsScreen() {
    var uiState by remember { mutableStateOf<UiState>(UiState.Loading) }
    val scope = rememberCoroutineScope()

    val starWarsCharacters = listOf(
        StarWarsCharacter(1, "Ahsoka Tano", "https://cdn11.bigcommerce.com/s-5ylnei6or5/images/stencil/1280x1280/products/2144/5967/3077_AhsokaTano_CloneWars_23__70122.1582560608.jpg?c=2"),
        StarWarsCharacter(2, "Captain Rex", "https://cdn11.bigcommerce.com/s-5ylnei6or5/images/stencil/1280x1280/products/2143/5961/3076_CloneCaptainRex_CloneWars_34__29186.1582560382.jpg?c=2"),
        StarWarsCharacter(3, "Commander Cody", "https://i5.walmartimages.com/asr/11b9e44a-57bf-479d-b3a3-0821c30026d0.28fa2c2be9e5b9a173fac5eea78d1f36.jpeg?odnHeight=612&odnWidth=612&odnBg=FFFFFF"),
        StarWarsCharacter(4, "Yoda", "https://static.wikia.nocookie.net/disney/images/9/95/Master_Yoda.png/revision/latest?cb=20151211145348&path-prefix=es"),
        StarWarsCharacter(5, "Anakin Skywalker", "https://static.wikia.nocookie.net/swtheclonewars/images/7/78/Anakin-skywalker-standup.jpg/revision/latest?cb=20091016213339&path-prefix=es"),
        StarWarsCharacter(6, "Obi-Wan Kenobi", "https://static.wikia.nocookie.net/theclonewiki/images/5/5b/ObiWanKenobi_TCWS7.png/revision/latest?cb=20260225003355"),
        StarWarsCharacter(7, "Ezra Bridger", "https://static.wikia.nocookie.net/characters-of-fiction/images/e/ed/Ezra_s1_with_Lightsaber.png/revision/latest/scale-to-width/360?cb=20191007225944"),
        StarWarsCharacter(8, "Sabine Wren", "https://upload.wikimedia.org/wikipedia/en/e/e5/Sabine_Wren_Rendr_series_4.png"),
        StarWarsCharacter(9, "Hera Syndulla", "https://upload.wikimedia.org/wikipedia/en/c/c3/Hera_Syndulla.png"),
        StarWarsCharacter(10, "Stormtrooper", "https://www.denuonovo.com/cdn/shop/files/dn38322__1_1080x.jpg?v=1689940015"),
        StarWarsCharacter(11, "R2-D2", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQz0kvc1zZErjmQ9L6R1I4qm_ul0UcQUQDj103lpn7vBinC_QDeK1OB-4jY&s=10"),
        StarWarsCharacter(12, "Bo-Katan Kryze", "https://cdn11.bigcommerce.com/s-ydriczk/images/stencil/1500x1500/products/89623/95782/Bo-Katan-Star-Wars-The-Mandalorian-Cardboard-Cutout-buy-now-at-starstills__20367.1644938302.jpg?c=2")
    )

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                uiState = UiState.Success(starWarsCharacters)
                RetrofitInstance.api.getUsers()
            } catch (e: Exception) {
                if (uiState !is UiState.Success) {
                    uiState = UiState.Error
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Clone Wars & Rebels") })
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is UiState.Loading -> CircularProgressIndicator()
                is UiState.Success -> CharacterList(state.characters)
                is UiState.Error -> {
                    Text(
                        text = "Error al recibir la transmisión de la República.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun CharacterList(characters: List<StarWarsCharacter>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(characters) { character ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    GlideImage(
                        model = character.imageUrl,
                        contentDescription = character.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(70.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = character.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}