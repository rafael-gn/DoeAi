package com.example.doeai

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.doeai.explorar.detalhe.OrganizacaoDetalheScreen
import com.example.doeai.explorar.explorar.ExplorarScreen
import com.example.doeai.inicio.FavoritosScreen
import com.example.doeai.inicio.InicioScreen
import com.example.doeai.mapa.ui.detalhe.DetalheScreen
import com.example.doeai.mapa.ui.formulario.FormularioPontoScreen
import com.example.doeai.mapa.ui.formulario.FormularioPontoViewModel
import com.example.doeai.mapa.ui.mapa.MapaScreen
import com.example.doeai.nuvem.Conta
import com.example.doeai.nuvem.Sincronizador
import com.example.doeai.ui.animacao.efeitoBotao
import com.example.doeai.ui.conta.LoginScreen
import com.example.doeai.ui.novadoacao.NovaDoacaoScreen
import com.example.doeai.ui.perfil.DoacoesScreen
import com.example.doeai.ui.perfil.EditarPerfilScreen
import com.example.doeai.ui.perfil.PerfilScreen
import com.example.doeai.ui.theme.Paleta

/** Uma aba da barra de baixo: a rota, o texto e o ícone. */
private data class Aba(val rota: String, val titulo: String, val icone: ImageVector)

private val abas = listOf(
    Aba("inicio", "Início", Icons.Outlined.Home),
    Aba("explorar", "Explorar", Icons.Outlined.Search),
    Aba("favoritos", "Favoritos", Icons.Outlined.FavoriteBorder),
    Aba("mapa", "Mapa", Icons.Outlined.Place),
    Aba("perfil", "Perfil", Icons.Outlined.Person)
)

/** Estrutura principal: barra de baixo, botão "+" e o NavHost com todas as telas. */
@Composable
fun DoeAiApp() {
    val navController = rememberNavController()
    val contexto = LocalContext.current

    // Já entrou antes? O Firebase lembra a conta, então abre direto no Início
    val telaInicial = remember { if (Conta.uidAtual != null) "inicio" else "login" }
    val rotaAtual = navController.currentBackStackEntryAsState().value?.destination?.route

    // A barra de baixo só aparece nas 5 abas (some nas telas internas: Nova doação, Detalhes...)
    val telaPrincipal = abas.any { it.rota == rotaAtual }

    Scaffold(
        containerColor = Paleta.Fundo,
        bottomBar = {
            if (telaPrincipal) {
                NavigationBar(containerColor = Paleta.Branco) {
                    abas.forEach { aba ->
                        NavigationBarItem(
                            modifier = Modifier.efeitoBotao(),
                            selected = rotaAtual == aba.rota,
                            onClick = { navController.irParaAba(aba.rota) },
                            icon = { Icon(aba.icone, contentDescription = aba.titulo) },
                            label = { Text(aba.titulo) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Paleta.VerdeForte,
                                selectedTextColor = Paleta.VerdeForte,
                                indicatorColor = Paleta.Menta,
                                unselectedIconColor = Paleta.Cinza,
                                unselectedTextColor = Paleta.Cinza
                            )
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            // O "+" (Nova doação) aparece só na página inicial
            if (rotaAtual == "inicio") {
                FloatingActionButton(
                    modifier = Modifier.efeitoBotao(),
                    onClick = { navController.navigate("nova_doacao") },
                    shape = CircleShape,
                    containerColor = Paleta.Laranja,
                    contentColor = Paleta.Branco
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Nova doação")
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = telaInicial,
            modifier = Modifier.padding(innerPadding)
        ) {
            // ---------- LOGIN ----------
            composable("login") {
                LoginScreen(
                    onEntrou = {
                        navController.navigate("inicio") {
                            popUpTo("login") { inclusive = true }  // o "voltar" não volta para o login
                        }
                    }
                )
            }

            // ---------- INÍCIO ----------
            composable("inicio") {
                InicioScreen(
                    onQueroDoar = { navController.navigate("nova_doacao") },
                    onAbrirPerfil = { navController.irParaAba("perfil") }
                )
            }

            // ---------- EXPLORAR ----------
            composable("explorar") {
                ExplorarScreen(
                    onAbrirOrganizacao = { org -> navController.navigate("organizacao/${org.id}") },
                    onVerMapa = { navController.irParaAba("mapa") }
                )
            }
            composable(
                route = "organizacao/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) {
                OrganizacaoDetalheScreen(
                    onVoltar = { navController.popBackStack() },
                    onDoarAqui = { navController.navigate("nova_doacao") }
                )
            }

            // ---------- FAVORITOS ----------
            composable("favoritos") {
                FavoritosScreen()
            }

            // ---------- MAPA ----------
            composable("mapa") {
                MapaScreen(
                    onAbrirDetalhe = { id -> navController.navigate("detalhe/$id") },
                    onNovoPonto = { navController.navigate("formulario") }
                )
            }
            composable(
                route = "detalhe/{pontoId}",
                arguments = listOf(navArgument("pontoId") { type = NavType.LongType })
            ) {
                DetalheScreen(
                    onVoltar = { navController.popBackStack() },
                    // Tocar em outro pino do mini mapa troca o detalhe sem empilhar telas
                    onAbrirOutroPonto = { id ->
                        navController.navigate("detalhe/$id") {
                            popUpTo("detalhe/{pontoId}") { inclusive = true }
                        }
                    },
                    onEditar = { id -> navController.navigate("formulario?pontoId=$id") }
                )
            }
            // Sem pontoId = cadastro novo; com pontoId = edição
            composable(
                route = "formulario?pontoId={pontoId}",
                arguments = listOf(
                    navArgument("pontoId") {
                        type = NavType.LongType
                        defaultValue = FormularioPontoViewModel.SEM_ID
                    }
                )
            ) {
                FormularioPontoScreen(onFechar = { navController.popBackStack() })
            }

            // ---------- PERFIL ----------
            composable("perfil") {
                PerfilScreen(
                    onEditarClick = { navController.navigate("editar_perfil") },
                    onVerTodasClick = { navController.navigate("doacoes") },
                    onSairClick = {
                        Sincronizador.parar()
                        Sincronizador.limparDadosDaConta(contexto)
                        Conta.sair()
                        // Limpa a pilha inteira e abre o login
                        navController.navigate("login") {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }
            composable("editar_perfil") {
                EditarPerfilScreen(onVoltar = { navController.popBackStack() })
            }
            composable("doacoes") {
                DoacoesScreen(onVoltar = { navController.popBackStack() })
            }

            // ---------- NOVA DOAÇÃO ----------
            composable("nova_doacao") {
                NovaDoacaoScreen(
                    onVoltar = { navController.popBackStack() },
                    // Depois de salvar, abre o Perfil (onde a doação aparece na lista)
                    onConcluir = {
                        navController.navigate("perfil") {
                            popUpTo("inicio")   // tira a Nova doação da pilha
                        }
                    }
                )
            }
        }
    }
}

/** Troca de aba sem empilhar telas: volta até o Início e não abre a mesma aba duas vezes. */
private fun NavController.irParaAba(rota: String) {
    navigate(rota) {
        popUpTo("inicio")
        launchSingleTop = true
    }
}
