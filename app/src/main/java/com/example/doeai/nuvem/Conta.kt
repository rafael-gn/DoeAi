package com.example.doeai.nuvem

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * CONTAS DE USUÁRIO (Firebase Authentication, com e-mail e senha).
 * Cada conta ganha um uid: um id único que liga a pessoa aos dados dela no Firestore.
 */
object Conta {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    /** uid de quem está logado, ou null se ninguém entrou ainda. */
    val uidAtual: String? get() = auth.currentUser?.uid

    /**
     * Entra numa conta que já existe.
     * @return null se deu certo, ou a mensagem de erro para mostrar na tela.
     */
    suspend fun entrar(email: String, senha: String): String? = tentar {
        auth.signInWithEmailAndPassword(email.trim(), senha).await()
    }

    /**
     * Cria a conta e o perfil dela na coleção "usuarios" do Firestore.
     * @param cnpj "" para pessoa; preenchido (já validado) para conta de INSTITUTO
     * @return null se deu certo, ou a mensagem de erro para mostrar na tela.
     */
    suspend fun cadastrar(nome: String, email: String, senha: String, cnpj: String = ""): String? = tentar {
        val resultado = auth.createUserWithEmailAndPassword(email.trim(), senha).await()
        val uid = resultado.user?.uid ?: error("Conta sem uid")
        val hoje = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        FirebaseFirestore.getInstance()
            .collection(Colecoes.USUARIOS).document(uid)
            .set(
                mapOf(
                    "nome" to nome.trim(),
                    "email" to email.trim(),
                    "formaContato" to "WhatsApp",
                    "telefone" to "",
                    "membroDesde" to hoje,
                    "cnpj" to cnpj
                )
            ).await()
    }

    fun sair() = auth.signOut()

    // Roda a ação e transforma qualquer erro do Firebase numa mensagem clara em português.
    private suspend fun tentar(acao: suspend () -> Unit): String? =
        try {
            acao()
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseNetworkException) {
            "Sem conexão com a internet. Verifique sua rede e tente de novo."
        } catch (e: FirebaseAuthWeakPasswordException) {
            "Senha fraca: use pelo menos 6 caracteres."
        } catch (e: FirebaseAuthUserCollisionException) {
            "Já existe uma conta com esse e-mail."
        } catch (e: FirebaseAuthInvalidUserException) {
            "Não encontramos uma conta com esse e-mail."
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            "E-mail ou senha incorretos."
        } catch (e: Exception) {
            "Não foi possível concluir agora. Tente de novo em instantes."
        }
}
