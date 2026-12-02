package com.example.doeai.ui.conta

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.doeai.nuvem.Conta
import com.example.doeai.nuvem.Sincronizador
import kotlinx.coroutines.launch

/**
 * ViewModel da tela de login.
 * A mesma tela serve para ENTRAR (conta que já existe) e para CRIAR CONTA.
 */
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    // true = modo "Criar conta" (mostra o campo Nome); false = modo "Entrar"
    var criandoConta by mutableStateOf(false)
        private set

    var nome by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var senha by mutableStateOf("")
        private set

    // Mensagem que aparece em vermelho acima do botão (null = sem erro)
    var erro by mutableStateOf<String?>(null)
        private set

    // Enquanto espera o Firebase responder, o botão mostra um carregando
    var carregando by mutableStateOf(false)
        private set

    fun alterarNome(valor: String) { nome = valor; erro = null }
    fun alterarEmail(valor: String) { email = valor; erro = null }
    fun alterarSenha(valor: String) { senha = valor; erro = null }

    fun trocarModo() {
        criandoConta = !criandoConta
        erro = null
    }

    /** Confere os campos, fala com o Firebase e, se der certo, chama aoEntrar. */
    fun confirmar(aoEntrar: () -> Unit) {
        if (carregando) return

        // Validação antes de gastar internet
        erro = when {
            criandoConta && nome.isBlank() -> "Informe seu nome"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "E-mail inválido (ex.: nome@email.com)"
            senha.length < 6 -> "A senha precisa ter pelo menos 6 caracteres"
            else -> null
        }
        if (erro != null) return

        carregando = true
        viewModelScope.launch {
            val mensagemDeErro =
                if (criandoConta) Conta.cadastrar(nome, email, senha)
                else Conta.entrar(email, senha)

            carregando = false
            val uid = Conta.uidAtual
            if (mensagemDeErro == null && uid != null) {
                // Logou: começa a copiar os dados da nuvem para o celular
                Sincronizador.iniciar(getApplication(), uid)
                aoEntrar()
            } else {
                erro = mensagemDeErro ?: "Não foi possível entrar. Tente de novo."
            }
        }
    }
}
