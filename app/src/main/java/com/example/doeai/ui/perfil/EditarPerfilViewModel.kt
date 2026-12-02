package com.example.doeai.ui.perfil

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.doeai.data.AppDatabase
import com.example.doeai.data.PerfilRepository
import com.example.doeai.data.Usuario
import kotlinx.coroutines.flow.first
import com.example.doeai.ui.mascaras.soEmail
import com.example.doeai.ui.mascaras.soNome
import com.example.doeai.ui.mascaras.soNumeros
import kotlinx.coroutines.launch

/**
 * ViewModel da tela "Editar perfil".
 * Guarda o que está escrito nos campos e as regras de validação.
 */
class EditarPerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = PerfilRepository(AppDatabase.getDatabase(application))

    // Usuário como está no banco (usado para manter o id e o "membro desde")
    private var usuarioSalvo: Usuario? = null

    // Evita salvar duas vezes se a pessoa tocar duas vezes rápido no botão
    private var salvando = false

    val formasDeContato = listOf("WhatsApp", "Ligação", "SMS")

    // O que está escrito em cada campo. Quando muda, o Compose redesenha a tela.
    // "private set": só o ViewModel altera; a tela pede pelas funções alterar...()
    var nome by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var formaContato by mutableStateOf("WhatsApp")
        private set
    var telefone by mutableStateOf("")
        private set

    // Mensagem de erro de cada campo (null = campo sem erro)
    var erroNome by mutableStateOf<String?>(null)
        private set
    var erroEmail by mutableStateOf<String?>(null)
        private set
    var erroTelefone by mutableStateOf<String?>(null)
        private set

    init {
        // Ao abrir a tela, preenche os campos com o que está salvo no banco
        viewModelScope.launch {
            val usuario = repositorio.usuario.first()
            if (usuario != null) {
                usuarioSalvo = usuario
                nome = usuario.nome
                email = usuario.email
                formaContato = usuario.formaContato
                telefone = usuario.telefone.filter { it.isDigit() }   // a máscara da tela formata
            }
        }
    }

    // A tela chama estas funções a cada letra digitada. Elas também apagam o erro do campo.
    fun alterarNome(valor: String) {
        nome = soNome(valor)
        erroNome = null
    }

    fun alterarEmail(valor: String) {
        email = soEmail(valor)
        erroEmail = null
    }

    fun alterarTelefone(valor: String) {
        telefone = soNumeros(valor, 11)
        erroTelefone = null
    }

    fun alterarFormaContato(valor: String) {
        formaContato = valor
    }

    /** Confere os campos. Se estiver tudo certo, salva no banco e depois chama aoSalvar. */
    fun salvar(aoSalvar: () -> Unit) {
        if (salvando) return

        val digitos = telefone.filter { it.isDigit() }   // "(11) 98765-4321" -> "11987654321"

        erroNome = if (nome.isBlank()) "Informe seu nome" else null
        erroEmail = if (Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) null
                    else "E-mail inválido (ex.: nome@email.com)"
        erroTelefone = if (digitos.length in 10..11) null
                       else "Telefone inválido: use DDD + número"

        // Algum campo com erro? Para aqui: as mensagens já aparecem embaixo dos campos
        if (erroNome != null || erroEmail != null || erroTelefone != null) return

        val usuario = usuarioSalvo ?: return   // dados ainda não carregaram

        salvando = true
        viewModelScope.launch {
            repositorio.atualizarUsuario(
                usuario.copy(
                    nome = nome.trim(),
                    email = email.trim(),
                    formaContato = formaContato,
                    telefone = formatarTelefone(digitos)
                )
            )
            aoSalvar()
        }
    }

    /** "11987654321" -> "(11) 98765-4321"   e   "1134567890" -> "(11) 3456-7890" */
    private fun formatarTelefone(digitos: String): String {
        val ddd = digitos.take(2)
        val numero = digitos.drop(2)
        return "($ddd) ${numero.dropLast(4)}-${numero.takeLast(4)}"
    }
}
