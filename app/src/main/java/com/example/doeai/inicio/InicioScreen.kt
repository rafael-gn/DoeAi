package com.example.doeai.inicio

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import com.example.doeai.ui.animacao.efeitoBotao
import com.example.doeai.ui.mascaras.MascaraCep

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doeai.ui.theme.Paleta

// =========================
// CORES
// =========================

// As cores vêm da paleta única do app (ui/theme/Design.kt)
private val Background = Paleta.Fundo
private val Green = Paleta.VerdeForte
private val LightGreen = Paleta.Menta
private val TextGreen = Paleta.VerdeTitulo
private val Yellow = Paleta.Amarelo
private val Orange = Paleta.Laranja
private val Gray = Paleta.Cinza
private val White = Paleta.Branco

// =========================
// MODELO DE DOAÇÃO
// =========================

data class Donation(
    val id: String,                 // id do documento no Firestore
    val name: String,
    val category: String,
    val description: String,
    val donor: String = "Você",
    val distance: String = "0 km"
)


// =========================
// HOME
// =========================

@Composable
fun HomeScreen(
    padding: PaddingValues,
    donations: List<Donation>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onOpenDonation: () -> Unit,
    location: String,
    cep: String,
    onCepChange: (String) -> Unit,
    onBuscarCep: () -> Unit,
    buscandoCep: Boolean,
    erroCep: String?,
    loggedIn: Boolean,
    userName: String,
    favoritos: Set<String>,
    onFavoritoClick: (Donation) -> Unit,
    onAvatarClick: () -> Unit,
    mostrarSino: Boolean = false,      // só conta de instituto (com CNPJ) vê o sino
    pendentes: Int = 0,                // doações esperando confirmação
    onSinoClick: () -> Unit = {}
) {

    // Estado da rolagem: usado pelo "Ver todas" de "Perto de você"
    val estadoLista = rememberLazyListState()
    val escopo = rememberCoroutineScope()

    val filteredDonations =
        if (selectedCategory == "Todos") {
            donations
        } else {
            donations.filter { it.category == selectedCategory }
        }

    LazyColumn(
        state = estadoLista,
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(padding),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = 100.dp
        ),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {

        item {

            // CABEÇALHO

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(Green, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "DoeAí",
                            tint = White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "DoeAí",
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextGreen
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // SINO: só aparece para instituto. O número mostra quantas doações esperam confirmação.
                if (mostrarSino) {
                    IconButton(
                        modifier = Modifier.efeitoBotao(),
                        onClick = onSinoClick
                    ) {
                        BadgedBox(
                            badge = {
                                if (pendentes > 0) {
                                    Badge(containerColor = Orange) { Text(pendentes.toString()) }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Notificações",
                                tint = TextGreen,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))
                }

                Box(
                    modifier = Modifier.efeitoBotao()
                        .size(52.dp)
                        .background(Yellow, CircleShape)
                        .clickable {
                            onAvatarClick()
                        },
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = if (loggedIn && userName.isNotBlank()) {
                            userName
                                .split(" ")
                                .take(2)
                                .map { it.firstOrNull()?.uppercase() ?: "" }
                                .joinToString("")
                        } else {
                            "?"
                        },
                        fontWeight = FontWeight.Bold,
                        color = TextGreen,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // LOCALIZAÇÃO: endereço atual + campo para digitar o CEP.
            // Todas as distâncias do app são calculadas a partir daqui.

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = "Localização",
                    tint = Green,
                    modifier = Modifier.size(30.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {

                    Text(
                        "Sua localização",
                        color = Gray,
                        fontSize = 14.sp
                    )

                    Text(
                        location,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextGreen,
                        maxLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = cep,
                onValueChange = onCepChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Digite seu CEP") },
                placeholder = { Text("00000-000") },
                singleLine = true,
                visualTransformation = MascaraCep,   // 04016001 aparece como 04016-001
                isError = erroCep != null,
                supportingText = erroCep?.let { mensagem -> { Text(mensagem) } },
                shape = RoundedCornerShape(16.dp),
                // Teclado só de números; o botão "lupa" do teclado também busca
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(onSearch = { onBuscarCep() }),
                trailingIcon = {
                    if (buscandoCep) {
                        CircularProgressIndicator(
                            color = Green,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        IconButton(
                            modifier = Modifier.efeitoBotao(),
                            onClick = onBuscarCep
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Buscar CEP", tint = Green)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Green,
                    focusedLabelColor = Green,
                    cursorColor = Green
                )
            )

            Spacer(modifier = Modifier.height(28.dp))

            // SAUDAÇÃO

            Text(
                text = if (loggedIn && userName.isNotBlank()) {
                    "Olá, ${userName.split(" ").first()}!"
                } else {
                    "Olá, seja bem-vindo!"
                },
                color = Green,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "O que vamos compartilhar hoje?",
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // BANNER

            DonationBanner(
                onDonateClick = onOpenDonation
            )

            Spacer(modifier = Modifier.height(24.dp))

            // CATEGORIAS

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Categorias",
                    fontSize = 20.sp,
                    color = TextGreen,
                    fontWeight = FontWeight.Medium
                )

            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                CategoryItem(
                    name = "Todos",
                    icon = Icons.Default.Circle,
                    color = LightGreen,
                    selected = selectedCategory == "Todos",
                    onClick = {
                        onCategorySelected("Todos")
                    }
                )

                CategoryItem(
                    name = "Roupas",
                    icon = Icons.Default.Checkroom,
                    color = Color(0xFFE9DDF8),
                    selected = selectedCategory == "Roupas",
                    onClick = {
                        onCategorySelected("Roupas")
                    }
                )

                CategoryItem(
                    name = "Alimentos",
                    icon = Icons.Default.Diamond,
                    color = Color(0xFFFFE9AD),
                    selected = selectedCategory == "Alimentos",
                    onClick = {
                        onCategorySelected("Alimentos")
                    }
                )

                CategoryItem(
                    name = "Móveis",
                    icon = Icons.Default.TableRestaurant,
                    color = Color(0xFFF9DDD4),
                    selected = selectedCategory == "Móveis",
                    onClick = {
                        onCategorySelected("Móveis")
                    }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // DOAÇÕES

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        "Perto de você",
                        fontSize = 21.sp,
                        color = TextGreen,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        "Até ${RAIO_PERTO_KM.toInt()} km de ${location.substringBefore(",")}",
                        fontSize = 13.sp,
                        color = Gray
                    )
                }

                // Mostra todas as doações (tira o filtro) e rola a tela até a lista
                Text(
                    "Ver todas",
                    color = Green,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.efeitoBotao().clickable {
                        onCategorySelected("Todos")
                        escopo.launch { estadoLista.animateScrollToItem(1) }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        items(filteredDonations, key = { it.id }) { donation ->

            DonationCard(
                donation = donation,
                favorite = donation.id in favoritos,
                onFavoriteClick = { onFavoritoClick(donation) }
            )

            Spacer(modifier = Modifier.height(14.dp))
        }

        item {

            if (filteredDonations.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        "Nenhuma doação perto daqui ainda.\nTroque a localização ou toque em \"Quero doar\".",
                        color = Gray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

// =========================
// BANNER
// =========================

@Composable
fun DonationBanner(
    onDonateClick: () -> Unit
) {

    // Row: o texto fica à esquerda (weight = ocupa o espaço que sobra)
    // e o desenho fica à direita, num espaço só dele. Assim um nunca fica por cima do outro.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                LightGreen,
                RoundedCornerShape(30.dp)
            )
            .padding(22.dp),
        verticalAlignment = Alignment.Bottom
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Green,
                    modifier = Modifier.size(15.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    "SUA GENEROSIDADE IMPORTA",
                    color = Green,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                "Doe o que não usa.",
                fontSize = 19.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium,
                color = TextGreen
            )

            Text(
                "Transforme uma vida.",
                fontSize = 19.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium,
                color = TextGreen
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(modifier = Modifier.efeitoBotao(),
                onClick = onDonateClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Green
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(
                    horizontal = 18.dp,
                    vertical = 14.dp
                )
            ) {

                Icon(
                    Icons.Default.Add,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    "Quero doar",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // ILUSTRAÇÃO (caixa de doação com um coração), no canto direito
        Box(
            modifier = Modifier
                .width(84.dp)
                .height(70.dp)
                .background(
                    Orange,
                    RoundedCornerShape(
                        topStart = 8.dp,
                        topEnd = 8.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                ),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                Icons.Default.FavoriteBorder,
                contentDescription = null,
                tint = Color(0xFF92563E),
                modifier = Modifier.size(38.dp)
            )
        }
    }
}

// =========================
// CATEGORIAS
// =========================

@Composable
fun CategoryItem(
    name: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.efeitoBotao().clickable {
            onClick()
        }
    ) {

        Box(
            modifier = Modifier
                .size(60.dp)
                .background(
                    color,
                    RoundedCornerShape(20.dp)
                )
                .then(
                    if (selected) {
                        Modifier.background(
                            color,
                            RoundedCornerShape(20.dp)
                        )
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                icon,
                contentDescription = name,
                tint = if (selected) Green else TextGreen,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            name,
            fontSize = 12.sp,
            color = TextGreen
        )
    }
}

// =========================
// CARD DE DOAÇÃO
// =========================

@Composable
fun DonationCard(
    donation: Donation,
    favorite: Boolean,              // vem do banco (tabela favoritos)
    onFavoriteClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(105.dp)
                    .background(
                        when (donation.category) {
                            "Roupas" -> Color(0xFFE4F2E7)
                            "Alimentos" -> Color(0xFFFFF0C7)
                            "Móveis" -> Color(0xFFF9DDD4)
                            else -> LightGreen
                        },
                        RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    when (donation.category) {
                        "Roupas" -> Icons.Default.Checkroom
                        "Alimentos" -> Icons.Default.Restaurant
                        "Móveis" -> Icons.Default.TableRestaurant
                        else -> Icons.Default.Favorite
                    },
                    contentDescription = null,
                    tint = Green,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    donation.category,
                    color = Green,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    donation.name,
                    color = TextGreen,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    donation.description,
                    color = Gray,
                    fontSize = 12.sp,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    donation.donor,
                    color = TextGreen,
                    fontSize = 12.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Gray,
                        modifier = Modifier.size(15.dp)
                    )

                    Text(
                        donation.distance,
                        color = Gray,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier.efeitoBotao().size(35.dp)
                ) {

                    Icon(
                        if (favorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        contentDescription = "Favoritar",
                        tint = if (favorite) Orange else Green
                    )
                }
            }
        }
    }
}

// =========================
// TELA INÍCIO (ligada ao NavHost do app)
// =========================
// Guarda o estado da tela e chama a HomeScreen.
// Os favoritos e o nome do usuário vêm do banco, pelo InicioViewModel.

@Composable
fun InicioScreen(
    onQueroDoar: () -> Unit,
    onAbrirPerfil: () -> Unit,
    onAbrirNotificacoes: () -> Unit,
    viewModel: InicioViewModel = viewModel()
) {

    val usuario by viewModel.usuario.collectAsState(initial = null)
    val idsFavoritos by viewModel.favoritosIds.collectAsState(initial = emptyList())
    val pertoDeVoce by viewModel.pertoDeVoce.collectAsState(initial = emptyList())
    val localizacao by viewModel.localizacao.collectAsState(initial = null)
    val favoritosSet = idsFavoritos.toSet()
    val pendentes by viewModel.notificacoesPendentes.collectAsState(initial = 0)

    var selectedCategory by remember { mutableStateOf("Todos") }

    HomeScreen(
        padding = PaddingValues(),   // o espaço da barra de baixo já é tratado pelo app
        donations = pertoDeVoce,
        selectedCategory = selectedCategory,
        onCategorySelected = {
            selectedCategory = it
        },
        onOpenDonation = onQueroDoar,
        location = localizacao?.nome ?: "Carregando…",
        cep = viewModel.cep,
        onCepChange = viewModel::alterarCep,
        onBuscarCep = viewModel::buscarCep,
        buscandoCep = viewModel.buscandoCep,
        erroCep = viewModel.erroCep,
        loggedIn = usuario != null,
        userName = usuario?.nome ?: "",
        favoritos = favoritosSet,
        onFavoritoClick = { doacao ->
            viewModel.alternarFavorito(doacao, jaEraFavorito = doacao.id in favoritosSet)
        },
        onAvatarClick = onAbrirPerfil,
        mostrarSino = usuario?.ehInstituto == true,
        pendentes = pendentes,
        onSinoClick = onAbrirNotificacoes
    )
}
