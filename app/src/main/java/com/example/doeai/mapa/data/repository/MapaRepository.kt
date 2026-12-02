package com.example.doeai.mapa.data.repository

import com.example.doeai.nuvem.Colecoes
import com.example.doeai.nuvem.Conta
import com.example.doeai.nuvem.gerarIdNumerico
import com.example.doeai.nuvem.paraFirestore
import com.google.firebase.firestore.FirebaseFirestore

import android.content.Context
import com.example.doeai.mapa.data.local.DoacaoDao
import com.example.doeai.mapa.data.local.DoacaoEntity
import com.example.doeai.mapa.data.local.DoeAiDatabase
import com.example.doeai.mapa.data.local.LocalizacaoBuscadaEntity
import com.example.doeai.mapa.data.local.LocalizacaoDao
import com.example.doeai.mapa.data.local.PontoColetaDao
import com.example.doeai.mapa.data.local.PontoColetaEntity
import com.example.doeai.mapa.data.remote.ClienteHttp
import com.example.doeai.mapa.data.remote.GeocodingApi
import com.example.doeai.mapa.data.remote.LugarDto
import com.example.doeai.mapa.domain.Cnpj
import com.example.doeai.mapa.domain.Coordenada
import com.example.doeai.mapa.domain.Doacao
import com.example.doeai.mapa.domain.HorarioFuncionamento
import com.example.doeai.mapa.domain.Limites
import com.example.doeai.mapa.domain.Localizacao
import com.example.doeai.mapa.domain.PontoColeta
import com.example.doeai.mapa.domain.ResultadoBusca
import io.ktor.client.plugins.ResponseException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.time.DayOfWeek
import kotlin.coroutines.cancellation.CancellationException

/**
 * Repositório: única porta de entrada de dados para os ViewModels.
 * Decide de onde vem cada informação (Room ou API) e converte
 * entidades/DTOs em modelos de domínio.
 */
class MapaRepository(
    private val pontoDao: PontoColetaDao,
    private val localizacaoDao: LocalizacaoDao,
    private val doacaoDao: DoacaoDao,
    private val api: GeocodingApi,
) {

    // Banco na nuvem (Firestore): o que é gravado aqui aparece para todos os usuários
    private val nuvem get() = FirebaseFirestore.getInstance()

    // ---------- Pontos de coleta ----------

    fun observarPontos(): Flow<List<PontoColeta>> =
        pontoDao.observarTodos().map { lista -> lista.map { it.paraDominio() } }

    /**
     * Na primeira execução o banco local está vazio: inserimos os pontos iniciais
     * (os mesmos que ficam na nuvem, com os mesmos ids), para o mapa já abrir com pontos.
     */
    suspend fun popularPontosIniciais() {
        if (pontoDao.contar() == 0) pontoDao.salvarTodos(pontosIniciais)
    }

    suspend fun buscarPonto(id: Long): PontoColeta? = pontoDao.buscar(id)?.paraDominio()

    /**
     * Cria (id = 0) ou atualiza um ponto. A coordenada já deve vir da API
     * (ver [localizarEndereco]), por isso é gravada como confirmada.
     * @return id do ponto salvo
     */
    suspend fun salvarPonto(ponto: PontoColeta): Long {
        val novo = ponto.id == 0L
        val id = if (novo) gerarIdNumerico() else ponto.id
        // Quem cadastrou continua sendo o dono, mesmo quando o ponto é editado
        val dono = if (novo) Conta.uidAtual.orEmpty() else pontoDao.buscar(id)?.criadoPorUid.orEmpty()
        val entidade = ponto.paraEntidade().copy(id = id, criadoPorUid = dono)

        pontoDao.salvarTodos(listOf(entidade))                  // 1) local: a tela atualiza na hora
        nuvem.collection(Colecoes.PONTOS).document(id.toString()) // 2) nuvem: todos os usuários veem
            .set(entidade.paraFirestore())
        return id
    }

    /** Apaga o ponto e as doações registradas nele, no celular e na nuvem. */
    suspend fun excluirPonto(id: Long) {
        pontoDao.excluir(id)
        doacaoDao.excluirDoPonto(id)
        nuvem.collection(Colecoes.PONTOS).document(id.toString()).delete()
        nuvem.collection(Colecoes.DOACOES_PONTOS).whereEqualTo("pontoId", id).get()
            .addOnSuccessListener { resultado -> resultado.documents.forEach { it.reference.delete() } }
    }

    /**
     * Troca a coordenada aproximada de cada ponto pela posição real da rua, consultando a API.
     * Como os pontos são observados por Flow, o mapa se redesenha sozinho a cada ponto corrigido.
     * Sem internet, não faz nada: tenta de novo na próxima vez que o app abrir.
     */
    suspend fun confirmarCoordenadas() {
        for (ponto in pontoDao.comCoordenadaAproximada()) {
            val (rua, bairro) = separarEndereco(ponto.endereco)
            val resultado = localizarEndereco(rua, bairro)
            if (resultado is ResultadoBusca.Sucesso) {
                val c = resultado.localizacao.coordenada
                pontoDao.confirmarCoordenada(ponto.id, c.latitude, c.longitude)
                // Também corrige na nuvem, para os outros celulares não precisarem consultar de novo
                nuvem.collection(Colecoes.PONTOS).document(ponto.id.toString()).update(
                    mapOf("latitude" to c.latitude, "longitude" to c.longitude, "coordenadaConfirmada" to true)
                )
            } else if (resultado is ResultadoBusca.Falha) {
                return // provavelmente sem internet: para e tenta depois
            }
        }
    }

    // ---------- Doações ----------

    fun observarQuantidadeDeDoacoes(pontoId: Long): Flow<Int> = doacaoDao.observarQuantidade(pontoId)

    suspend fun registrarDoacao(doacao: Doacao) {
        val registro = DoacaoEntity(
            id = gerarIdNumerico(),
            pontoId = doacao.pontoId,
            itens = doacao.itens.joinToString(SEPARADOR_ITENS),
            observacao = doacao.observacao.trim(),
        )
        doacaoDao.inserir(registro)
        nuvem.collection(Colecoes.DOACOES_PONTOS).document(registro.id.toString()).set(registro.paraFirestore())
    }

    // ---------- Localização ----------

    suspend fun ultimaLocalizacao(): Localizacao? = localizacaoDao.ultima()?.paraDominio()

    /**
     * LOCALIZAÇÃO DO USUÁRIO, usada pelo app inteiro para calcular distâncias.
     * É a última busca salva no Room (CEP digitado no Início ou busca do Mapa).
     * Enquanto o usuário não informar nada, usamos a localização padrão.
     */
    fun observarLocalizacaoDoUsuario(): Flow<Localizacao> =
        localizacaoDao.observarUltima().map { it?.paraDominio() ?: Localizacao.PADRAO }

    /** Busca da tela de mapa: o resultado vira a localização do usuário e vai para o cache. */
    suspend fun buscarLocalizacao(texto: String): ResultadoBusca {
        val consulta = texto.trim().lowercase()
        val resultado = geocodificarBusca(texto).comLimitesDaCidade()
        return when {
            resultado is ResultadoBusca.Sucesso -> {
                localizacaoDao.salvar(resultado.localizacao.paraEntidade(consulta))
                resultado
            }
            // Sem internet: tenta o cache local antes de desistir.
            // Salva de novo com a hora atual, para essa voltar a ser a localização do usuário.
            resultado is ResultadoBusca.Falha && resultado.semConexao ->
                localizacaoDao.buscarPorConsulta(consulta)
                    ?.also { localizacaoDao.salvar(it.copy(salvoEm = System.currentTimeMillis())) }
                    ?.let { ResultadoBusca.Sucesso(it.paraDominio(), vindoDoCache = true) }
                    ?: resultado
            else -> resultado
        }
    }

    /**
     * Acha a posição real de um endereço de ponto de coleta (não mexe na localização do usuário).
     * Tenta do mais preciso ao menos preciso: rua + número + bairro, depois rua + bairro,
     * depois só a rua na cidade. Para na primeira que a API encontrar.
     */
    suspend fun localizarEndereco(rua: String, bairro: String): ResultadoBusca {
        val ruaSemNumero = rua.substringBefore(",").trim()
        val tentativas = listOf(
            listOf(rua, bairro, CIDADE),
            listOf(ruaSemNumero, bairro, CIDADE),
            listOf(ruaSemNumero, CIDADE),
        ).map { partes -> partes.filter { it.isNotBlank() }.joinToString(", ") }.distinct()

        var resultado: ResultadoBusca = ResultadoBusca.NaoEncontrado
        for (consulta in tentativas) {
            resultado = geocodificar(consulta)
            if (resultado !is ResultadoBusca.NaoEncontrado) return resultado // achou, ou deu erro de rede
        }
        return resultado
    }

    /**
     * Entende as formas mais comuns de digitar um local no Brasil:
     * - CEP: "01310-100", "01310100" ou "01.310-100";
     * - só a cidade: "Campinas", "Santos - SP", "Osasco/SP";
     * - só o bairro: "Vila Mariana", "Pinheiros";
     * - bairro ou rua + cidade: "Moema, São Paulo", "Rua Augusta, 500";
     * - nome de lugar: "Parque Ibirapuera", "Estação da Luz".
     */
    private suspend fun geocodificarBusca(texto: String): ResultadoBusca {
        val limpo = texto.trim().replace(Regex("\\s+"), " ")

        // 1) CEP: a ViaCEP diz rua, bairro e cidade; depois achamos a posição no mapa
        if (REGEX_CEP.matches(limpo)) return geocodificarCep(limpo.filter { it.isDigit() })

        // 2) "Cidade - SP" e "Cidade/SP" viram "Cidade, SP", que o serviço entende melhor
        val normalizado = limpo.replace(Regex("\\s*[-/]\\s*(?=[A-Za-z]{2}$)"), ", ")

        // 3) Texto livre. Se não achar e não tiver vírgula (só um bairro ou rua),
        //    tenta de novo dentro da cidade de São Paulo, onde ficam os pontos.
        val tentativas = buildList {
            add(normalizado)
            if (!normalizado.contains(",")) add("$normalizado, $CIDADE")
        }
        var resultado: ResultadoBusca = ResultadoBusca.NaoEncontrado
        for (consulta in tentativas) {
            resultado = geocodificar(consulta)
            if (resultado !is ResultadoBusca.NaoEncontrado) return resultado // achou, ou deu erro de rede
        }
        return resultado
    }

    /** CEP -> endereço (ViaCEP) -> posição no mapa (Nominatim), do mais preciso ao menos preciso. */
    private suspend fun geocodificarCep(cep: String): ResultadoBusca = tratarErros {
        val endereco = api.buscarCep(cep) ?: return@tratarErros ResultadoBusca.NaoEncontrado

        // Nome curto que aparece na tela: "Bela Vista, São Paulo"
        val nome = listOf(endereco.bairro, endereco.localidade).filter { it.isNotBlank() }.joinToString(", ")
        val tentativas: List<suspend () -> List<LugarDto>> = listOf(
            { api.buscarEstruturado(endereco.logradouro, endereco.localidade, endereco.uf) },
            {
                api.buscarEndereco(
                    listOf(endereco.bairro, endereco.localidade, endereco.uf).filter { it.isNotBlank() }.joinToString(", ")
                )
            },
            { api.buscarEstruturado("", endereco.localidade, endereco.uf) },
        )
        for (tentativa in tentativas) {
            val lugar = tentativa().firstOrNull() ?: continue
            val achado = lugar.paraDominio()
            ultimaCidade = endereco.localidade to endereco.uf
            return@tratarErros ResultadoBusca.Sucesso(achado.copy(nome = nome.ifBlank { achado.nome }))
        }
        ResultadoBusca.NaoEncontrado
    }

    /**
     * Descobre os limites da CIDADE da busca (ex.: buscou "Moema" -> limites de São Paulo inteira).
     * Assim o mapa mostra os pontos de coleta da cidade toda, não só os mais perto.
     * Se não conseguir (sem internet), devolve a busca como estava: o mapa usa um raio em km.
     */
    private suspend fun ResultadoBusca.comLimitesDaCidade(): ResultadoBusca {
        if (this !is ResultadoBusca.Sucesso) return this
        val cidade = ultimaCidade ?: return this
        val limites = try {
            api.buscarCidade(cidade.first, cidade.second).firstOrNull()?.limites()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        return if (limites == null) this else copy(localizacao = localizacao.copy(cidade = limites))
    }

    // Cidade e estado do último lugar encontrado pela API (ex.: "São Paulo" to "São Paulo")
    private var ultimaCidade: Pair<String, String>? = null

    private fun LugarDto.paraDominioGuardandoCidade(): Localizacao {
        val cidade = address?.city ?: address?.town ?: address?.village ?: address?.municipality
        ultimaCidade = cidade?.let { it to address?.state.orEmpty() }
        return paraDominio()
    }

    /** Uma busca de texto livre na API. */
    private suspend fun geocodificar(texto: String): ResultadoBusca = tratarErros {
        val lugar = api.buscarEndereco(texto).firstOrNull()
        if (lugar == null) ResultadoBusca.NaoEncontrado else ResultadoBusca.Sucesso(lugar.paraDominioGuardandoCidade())
    }

    /** Todo tratamento de erro de rede fica aqui, num lugar só. */
    private suspend fun tratarErros(chamada: suspend () -> ResultadoBusca): ResultadoBusca =
        try {
            chamada()
        } catch (e: CancellationException) {
            throw e // nunca engolir cancelamento de corrotina
        } catch (e: IOException) {
            ResultadoBusca.Falha("Sem conexão com a internet. Verifique sua rede e tente de novo.", semConexao = true)
        } catch (e: ResponseException) {
            ResultadoBusca.Falha("O serviço de mapas está indisponível (erro ${e.response.status.value}).")
        } catch (e: SerializationException) {
            ResultadoBusca.Falha("Resposta inesperada do serviço de mapas.")
        } catch (e: NumberFormatException) {
            ResultadoBusca.Falha("Resposta inesperada do serviço de mapas.")
        }

    companion object {
        private const val SEPARADOR_ITENS = ";"
        private const val CIDADE = "São Paulo"

        // 8 números, com ou sem ponto e hífen: 01310100, 01310-100, 01.310-100
        private val REGEX_CEP = Regex("^\\d{2}\\.?\\d{3}-?\\d{3}$")

        /** "Rua França Pinto, 218 · Vila Mariana" -> ("Rua França Pinto, 218", "Vila Mariana") */
        fun separarEndereco(endereco: String): Pair<String, String> =
            endereco.substringBefore(SEPARADOR_BAIRRO).trim() to
                endereco.substringAfter(SEPARADOR_BAIRRO, "").trim()

        fun juntarEndereco(rua: String, bairro: String): String =
            if (bairro.isBlank()) rua.trim() else "${rua.trim()}$SEPARADOR_BAIRRO${bairro.trim()}"

        private const val SEPARADOR_BAIRRO = " · "

        @Volatile
        private var instancia: MapaRepository? = null

        /**
         * Monta o repositório com as dependências reais (injeção de dependência manual).
         * Singleton: as telas de mapa e de detalhe compartilham o mesmo banco e cliente HTTP.
         */
        fun criar(context: Context): MapaRepository =
            instancia ?: synchronized(this) {
                instancia ?: DoeAiDatabase.obter(context).let { db ->
                    MapaRepository(
                        pontoDao = db.pontoColetaDao(),
                        localizacaoDao = db.localizacaoDao(),
                        doacaoDao = db.doacaoDao(),
                        api = GeocodingApi(ClienteHttp.criar()),
                    )
                }.also { instancia = it }
            }

        // Pontos de exemplo (nomes e telefones fictícios) na região da Vila Mariana / Paraíso.
        /** Pontos iniciais com ids fixos (1, 2, 3...): iguais no celular e na nuvem. */
        val pontosIniciais: List<PontoColetaEntity>
            get() = PONTOS_INICIAIS.mapIndexed { i, ponto -> ponto.copy(id = i + 1L, coordenadaConfirmada = false) }

        private val PONTOS_INICIAIS = listOf(
            PontoColetaEntity(
                nome = "Casa do Bem", categoria = "Apoio a famílias",
                endereco = "Rua França Pinto, 218 · Vila Mariana",
                latitude = -23.5852, longitude = -46.6382,
                descricao = "Rede comunitária que acolhe famílias e redistribui roupas, alimentos e itens essenciais em toda a região.",
                telefone = "(11) 2030-4530",
                diasFuncionamento = "1,2,3,4,5,6", abreMinutos = 8 * 60, fechaMinutos = 18 * 60,
                itensAceitos = "Roupas;Alimentos;Higiene", verificado = true,
            ),
            PontoColetaEntity(
                nome = "Instituto Mãos Unidas", categoria = "Segurança alimentar",
                endereco = "Rua Sena Madureira, 420 · Vila Clementino",
                latitude = -23.5866, longitude = -46.6271,
                descricao = "Monta cestas básicas semanais para famílias cadastradas e cozinhas comunitárias.",
                telefone = "(11) 2031-7788",
                diasFuncionamento = "1,2,3,4,5", abreMinutos = 9 * 60, fechaMinutos = 17 * 60,
                itensAceitos = "Alimentos não perecíveis;Leite;Fraldas", verificado = true,
            ),
            PontoColetaEntity(
                nome = "Banco de Alimentos Paraíso", categoria = "Segurança alimentar",
                endereco = "Rua Tutóia, 300 · Paraíso",
                latitude = -23.5762, longitude = -46.6455,
                descricao = "Recebe doações de alimentos e distribui para mais de 40 entidades parceiras.",
                telefone = "(11) 2032-1100",
                diasFuncionamento = "1,2,3,4,5,6", abreMinutos = 7 * 60 + 30, fechaMinutos = 16 * 60 + 30,
                itensAceitos = "Alimentos;Hortifrúti;Água", verificado = false,
            ),
            PontoColetaEntity(
                nome = "Bazar Solidário Ana Rosa", categoria = "Bazar beneficente",
                endereco = "Rua Vergueiro, 2200 · Vila Mariana",
                latitude = -23.5810, longitude = -46.6370,
                descricao = "Bazar cuja renda financia projetos sociais do bairro. Aceita roupas e objetos em bom estado.",
                telefone = "(11) 2033-4455",
                diasFuncionamento = "2,3,4,5,6,7", abreMinutos = 10 * 60, fechaMinutos = 19 * 60,
                itensAceitos = "Roupas;Calçados;Móveis;Utensílios", verificado = true,
            ),
            PontoColetaEntity(
                nome = "Biblioteca Comunitária Aclimação", categoria = "Educação",
                endereco = "Rua Muniz de Souza, 150 · Aclimação",
                latitude = -23.5735, longitude = -46.6290,
                descricao = "Espaço de leitura gratuito que recebe livros e material escolar para crianças e jovens.",
                telefone = "(11) 2034-9090",
                diasFuncionamento = "1,2,3,4,5", abreMinutos = 13 * 60, fechaMinutos = 20 * 60,
                itensAceitos = "Livros;Material escolar;Brinquedos", verificado = false,
            ),
            PontoColetaEntity(
                nome = "Abrigo Vila Clementino", categoria = "Acolhimento",
                endereco = "Rua Botucatu, 800 · Vila Clementino",
                latitude = -23.5965, longitude = -46.6440,
                descricao = "Abrigo noturno para pessoas em situação de rua. Precisa principalmente de agasalhos e cobertores.",
                telefone = "(11) 2035-6677",
                diasFuncionamento = "1,2,3,4,5,6,7", abreMinutos = 0, fechaMinutos = 24 * 60,
                itensAceitos = "Cobertores;Agasalhos;Higiene", verificado = true,
            ),
        )
    }
}

// ---------- Conversões (mappers) entre camadas ----------

private fun PontoColetaEntity.paraDominio() = PontoColeta(
    id = id,
    nome = nome,
    endereco = endereco,
    categoria = categoria,
    coordenada = Coordenada(latitude, longitude),
    descricao = descricao,
    telefone = telefone,
    horario = HorarioFuncionamento(
        dias = diasFuncionamento.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
            .map { DayOfWeek.of(it) }
            .toSet(),
        abreMinutos = abreMinutos,
        fechaMinutos = fechaMinutos,
    ),
    itensAceitos = itensAceitos.split(";").map { it.trim() }.filter { it.isNotEmpty() },
    verificado = verificado,
    cnpj = cnpj,
    criadoPeloUsuario = criadoPeloUsuario,
)

private fun PontoColeta.paraEntidade() = PontoColetaEntity(
    id = id,
    nome = nome.trim(),
    endereco = endereco,
    categoria = categoria.trim(),
    latitude = coordenada.latitude,
    longitude = coordenada.longitude,
    descricao = descricao.trim(),
    telefone = telefone.trim(),
    diasFuncionamento = horario.dias.map { it.value }.sorted().joinToString(","),
    abreMinutos = horario.abreMinutos,
    fechaMinutos = horario.fechaMinutos,
    itensAceitos = itensAceitos.joinToString(";"),
    verificado = verificado,
    cnpj = Cnpj.formatar(cnpj),
    criadoPeloUsuario = criadoPeloUsuario,
    coordenadaConfirmada = true,
)

private fun LocalizacaoBuscadaEntity.paraDominio() = Localizacao(
    nome = nome,
    coordenada = Coordenada(latitude, longitude),
    cidade = if (cidadeSul == 0.0 && cidadeNorte == 0.0) null
             else Limites(cidadeSul, cidadeNorte, cidadeOeste, cidadeLeste),
)

private fun Localizacao.paraEntidade(consulta: String) = LocalizacaoBuscadaEntity(
    consulta = consulta,
    nome = nome,
    latitude = coordenada.latitude,
    longitude = coordenada.longitude,
    cidadeSul = cidade?.sul ?: 0.0,
    cidadeNorte = cidade?.norte ?: 0.0,
    cidadeOeste = cidade?.oeste ?: 0.0,
    cidadeLeste = cidade?.leste ?: 0.0,
)

/** "boundingbox" da API (texto) -> Limites. Null se a API não mandou. */
private fun LugarDto.limites(): Limites? {
    val n = boundingbox.mapNotNull { it.toDoubleOrNull() }
    return if (n.size == 4) Limites(sul = n[0], norte = n[1], oeste = n[2], leste = n[3]) else null
}

/** Monta um nome curto, como "Vila Mariana, São Paulo" ou "Campinas, São Paulo", em vez do endereço completo. */
private fun LugarDto.paraDominio(): Localizacao {
    val bairro = address?.suburb ?: address?.neighbourhood ?: address?.quarter ?: address?.distrito
    val cidade = address?.city ?: address?.town ?: address?.village ?: address?.municipality
    val primeiraParte = bairro ?: address?.road
    val curto = when {
        primeiraParte != null -> listOfNotNull(primeiraParte, cidade).joinToString(", ")
        cidade != null -> listOfNotNull(cidade, address?.state).joinToString(", ") // buscou só a cidade
        else -> ""
    }
    val nome = curto.ifBlank { nomeCompleto.split(",").take(2).joinToString(",").trim() }
    return Localizacao(nome, Coordenada(lat.toDouble(), lon.toDouble()))
}
