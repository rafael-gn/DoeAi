package com.example.doeai.mapa.ui.formulario

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.doeai.data.AppDatabase
import com.example.doeai.data.PerfilRepository
import com.example.doeai.data.Usuario
import com.example.doeai.mapa.data.repository.MapaRepository
import com.example.doeai.nuvem.Conta
import com.example.doeai.ui.mascaras.formatarTelefone
import com.example.doeai.ui.mascaras.limitar
import com.example.doeai.ui.mascaras.soCnpj
import com.example.doeai.ui.mascaras.soNome
import com.example.doeai.ui.mascaras.soNumeros
import kotlinx.coroutines.flow.Flow
import com.example.doeai.mapa.domain.Cnpj
import com.example.doeai.mapa.domain.HorarioFuncionamento
import com.example.doeai.mapa.domain.PontoColeta
import com.example.doeai.mapa.domain.ResultadoBusca
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import kotlin.coroutines.cancellation.CancellationException

/** Campos que podem ter erro de validação (cada um mostra sua mensagem embaixo). */
enum class Campo { NOME, CNPJ, CATEGORIA, RUA, BAIRRO, TELEFONE, ABRE, FECHA, DIAS, ITENS }

data class FormularioUiState(
    val editando: Boolean = false,
    val carregando: Boolean = false,
    val salvando: Boolean = false,
    val nome: String = "",
    val cnpj: String = "",
    val categoria: String = "",
    val rua: String = "",
    val bairro: String = "",
    val descricao: String = "",
    val telefone: String = "",
    val abre: String = "0800",              // só os números: a máscara da tela mostra "08:00"
    val fecha: String = "1800",
    val dias: Set<DayOfWeek> = HorarioFuncionamento.COMERCIAL.dias,
    val itens: String = "",
    // ---- Instituto (conta com CNPJ) ----
    val meuCnpj: String = "",               // CNPJ da conta logada ("" = pessoa: não vê a caixa de seleção)
    val validarDoacoes: Boolean = false,    // caixa "Validar as doações deste ponto"
    val vinculadoAOutro: Boolean = false,   // o ponto já é validado por OUTRO instituto (CNPJ travado)
    val erros: Map<Campo, String> = emptyMap(),
    val mensagem: String? = null,
    val salvo: Boolean = false,            // a tela observa e fecha o formulário
)

class FormularioPontoViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorio: MapaRepository,
    usuario: Flow<Usuario?>,                 // conta logada: para saber se tem CNPJ vinculado
) : ViewModel() {

    /** -1 = cadastro novo; qualquer outro valor = edição do ponto com esse id. */
    private val pontoId: Long = savedStateHandle["pontoId"] ?: SEM_ID

    /** Guardado na edição para não perder a coordenada se o endereço não mudar. */
    private var original: PontoColeta? = null

    private val _uiState = MutableStateFlow(FormularioUiState(editando = pontoId != SEM_ID))
    val uiState: StateFlow<FormularioUiState> = _uiState.asStateFlow()

    init {
        if (pontoId != SEM_ID) carregar()
        // Guarda o CNPJ da conta: se existir, a tela mostra a caixa "Validar as doações deste ponto"
        viewModelScope.launch {
            usuario.collect { conta -> _uiState.update { it.copy(meuCnpj = conta?.cnpj.orEmpty()) } }
        }
    }

    /**
     * Caixa "Validar as doações deste ponto" (só para instituto).
     * Marcada: o CNPJ do ponto passa a ser o da conta e o instituto recebe as notificações das doações.
     */
    fun alternarValidacao(marcado: Boolean) {
        _uiState.update {
            it.copy(
                validarDoacoes = marcado,
                cnpj = if (marcado) Cnpj.limpar(it.meuCnpj) else it.cnpj,
                erros = it.erros - Campo.CNPJ,
            )
        }
    }

    private fun carregar() {
        viewModelScope.launch {
            _uiState.update { it.copy(carregando = true) }
            val ponto = repositorio.buscarPonto(pontoId)
            if (ponto == null) {
                _uiState.update { it.copy(carregando = false, mensagem = "Ponto de coleta não encontrado.") }
                return@launch
            }
            original = ponto
            val (rua, bairro) = MapaRepository.separarEndereco(ponto.endereco)
            val meuUid = Conta.uidAtual.orEmpty()
            _uiState.update {
                it.copy(
                    carregando = false,
                    nome = ponto.nome,
                    cnpj = Cnpj.limpar(ponto.cnpj),
                    validarDoacoes = ponto.institutoUid.isNotBlank() && ponto.institutoUid == meuUid,
                    vinculadoAOutro = ponto.institutoUid.isNotBlank() && ponto.institutoUid != meuUid,
                    categoria = ponto.categoria,
                    rua = rua,
                    bairro = bairro,
                    descricao = ponto.descricao,
                    telefone = ponto.telefone.filter { it.isDigit() },
                    abre = minutosParaTexto(ponto.horario.abreMinutos).filter { it.isDigit() },
                    fecha = minutosParaTexto(ponto.horario.fechaMinutos).filter { it.isDigit() },
                    dias = ponto.horario.dias,
                    itens = ponto.itensAceitos.joinToString(", "),
                )
            }
        }
    }

    /** Atualiza um campo de texto e apaga o erro dele (o usuário está corrigindo). */
    fun aoMudar(campo: Campo, valor: String) {
        _uiState.update {
            val novo = when (campo) {
                // Cada campo tem seu filtro (ui/mascaras): o que não serve nem entra no campo
                Campo.NOME -> it.copy(nome = limitar(valor, 60))
                Campo.CNPJ -> it.copy(cnpj = soCnpj(valor))
                Campo.CATEGORIA -> it.copy(categoria = limitar(valor, 40))
                Campo.RUA -> it.copy(rua = limitar(valor, 80))
                Campo.BAIRRO -> it.copy(bairro = soNome(valor, 50))
                Campo.TELEFONE -> it.copy(telefone = soNumeros(valor, 11))
                Campo.ABRE -> it.copy(abre = soNumeros(valor, 4))
                Campo.FECHA -> it.copy(fecha = soNumeros(valor, 4))
                Campo.ITENS -> it.copy(itens = limitar(valor, 150))
                Campo.DIAS -> it
            }
            novo.copy(erros = novo.erros - campo)
        }
    }

    fun aoMudarDescricao(valor: String) {
        _uiState.update { it.copy(descricao = limitar(valor, 300)) }
    }

    fun alternarDia(dia: DayOfWeek) {
        _uiState.update {
            val dias = if (dia in it.dias) it.dias - dia else it.dias + dia
            it.copy(dias = dias, erros = it.erros - Campo.DIAS)
        }
    }

    fun salvar() {
        val estado = _uiState.value
        if (estado.salvando) return

        val erros = validar(estado)
        if (erros.isNotEmpty()) {
            _uiState.update { it.copy(erros = erros, mensagem = "Corrija os campos destacados.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(salvando = true) }
            try {
                val endereco = MapaRepository.juntarEndereco(estado.rua, estado.bairro)
                val anterior = original

                // Só consulta a API se for um ponto novo ou se o endereço mudou.
                val coordenada = if (anterior != null && anterior.endereco == endereco) {
                    anterior.coordenada
                } else {
                    when (val r = repositorio.localizarEndereco(estado.rua, estado.bairro)) {
                        is ResultadoBusca.Sucesso -> r.localizacao.coordenada
                        ResultadoBusca.NaoEncontrado -> {
                            _uiState.update {
                                it.copy(
                                    erros = it.erros + (Campo.RUA to "Endereço não encontrado no mapa"),
                                    mensagem = "Não encontramos esse endereço. Confira a rua e o bairro.",
                                )
                            }
                            return@launch
                        }
                        is ResultadoBusca.Falha -> {
                            _uiState.update { it.copy(mensagem = r.mensagem) }
                            return@launch
                        }
                    }
                }

                val ponto = PontoColeta(
                    id = anterior?.id ?: 0L,
                    nome = estado.nome,
                    endereco = endereco,
                    categoria = estado.categoria,
                    coordenada = coordenada,
                    descricao = estado.descricao,
                    telefone = formatarTelefone(estado.telefone),   // grava "(11) 2030-4530"
                    horario = HorarioFuncionamento(
                        dias = estado.dias,
                        abreMinutos = textoParaMinutos(estado.abre)!!,   // já validado
                        fechaMinutos = textoParaMinutos(estado.fecha)!!,
                    ),
                    itensAceitos = separarItens(estado.itens),
                    verificado = false, // só a equipe do DoeAí verifica organizações
                    cnpj = Cnpj.formatar(estado.cnpj),
                    // Quem valida as doações: eu (caixa marcada), o instituto que já validava, ou ninguém
                    institutoUid = when {
                        estado.validarDoacoes -> Conta.uidAtual.orEmpty()
                        estado.vinculadoAOutro -> anterior?.institutoUid.orEmpty()
                        else -> ""
                    },
                )
                repositorio.salvarPonto(ponto)
                _uiState.update { it.copy(salvo = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(mensagem = "Não foi possível salvar. Tente de novo.") }
            } finally {
                _uiState.update { it.copy(salvando = false) }
            }
        }
    }

    fun mensagemExibida() {
        _uiState.update { it.copy(mensagem = null) }
    }

    companion object {
        const val SEM_ID = -1L

        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                FormularioPontoViewModel(
                    createSavedStateHandle(),
                    MapaRepository.criar(app),
                    PerfilRepository(AppDatabase.getDatabase(app)).usuario,
                )
            }
        }

        // ---------- Regras de validação (funções puras: fáceis de testar e de explicar) ----------

        fun validar(e: FormularioUiState): Map<Campo, String> {
            val erros = mutableMapOf<Campo, String>()
            if (e.nome.trim().length < 3) erros[Campo.NOME] = "Informe um nome com pelo menos 3 letras"
            when {
                e.cnpj.isBlank() -> erros[Campo.CNPJ] = "Informe o CNPJ da organização"
                !Cnpj.valido(e.cnpj) -> erros[Campo.CNPJ] = "CNPJ inválido. Confira os números."
                // Evita doação falsa: só o instituto dono do CNPJ pode validar as doações do ponto
                e.validarDoacoes && Cnpj.limpar(e.cnpj) != Cnpj.limpar(e.meuCnpj) ->
                    erros[Campo.CNPJ] = "Para validar as doações, o CNPJ do ponto tem que ser o da sua conta"
            }
            if (e.categoria.isBlank()) erros[Campo.CATEGORIA] = "Informe a categoria"
            if (e.rua.isBlank()) erros[Campo.RUA] = "Informe a rua e o número"
            if (e.bairro.isBlank()) erros[Campo.BAIRRO] = "Informe o bairro"

            val digitos = e.telefone.count { it.isDigit() }
            if (e.telefone.isNotBlank() && digitos !in 10..11) {
                erros[Campo.TELEFONE] = "Use DDD + número, ex.: (11) 2030-4530"
            }

            val abre = textoParaMinutos(e.abre)
            val fecha = textoParaMinutos(e.fecha)
            if (abre == null) erros[Campo.ABRE] = "Use o formato HH:MM"
            if (fecha == null) erros[Campo.FECHA] = "Use o formato HH:MM"
            if (abre != null && fecha != null && fecha <= abre) {
                erros[Campo.FECHA] = "Deve ser depois da abertura"
            }

            if (e.dias.isEmpty()) erros[Campo.DIAS] = "Escolha pelo menos um dia"
            if (separarItens(e.itens).isEmpty()) erros[Campo.ITENS] = "Informe pelo menos um item"
            return erros
        }

        /** "0830" ou "08:30" -> 510; incompleto ou hora inválida (ex.: "2575") -> null */
        fun textoParaMinutos(texto: String): Int? {
            val numeros = texto.filter { it.isDigit() }
            if (numeros.length != 4) return null
            val horas = numeros.take(2).toInt()
            val minutos = numeros.takeLast(2).toInt()
            if (horas > 23 || minutos > 59) return null
            return horas * 60 + minutos
        }

        fun minutosParaTexto(minutos: Int): String {
            val m = minutos.coerceAtMost(23 * 60 + 59) // 24:00 vira 23:59
            return "%02d:%02d".format(m / 60, m % 60)
        }

        /** "Roupas, alimentos ,, Higiene" -> ["Roupas", "Alimentos", "Higiene"] */
        fun separarItens(texto: String): List<String> =
            texto.split(",", ";")
                .map { it.trim().replaceFirstChar { c -> c.uppercase() } }
                .filter { it.isNotEmpty() }
                .distinct()
    }
}
