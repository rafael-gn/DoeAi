package com.example.doeai.nuvem

import com.example.doeai.data.Doacao
import com.example.doeai.data.Usuario
import com.example.doeai.explorar.dados.Organizacao
import com.example.doeai.explorar.dados.organizacoesIniciais
import com.example.doeai.mapa.data.local.DoacaoEntity
import com.example.doeai.mapa.data.local.PontoColetaEntity
import com.google.firebase.firestore.DocumentSnapshot

/**
 * CONVERSORES entre as tabelas do Room e os documentos do Firestore.
 * - paraFirestore(): transforma uma linha do Room num "mapa" de campos para gravar na nuvem;
 * - documento.paraX(): lê um documento da nuvem e monta a linha do Room.
 * Ficam escritos à mão (campo por campo) para ficar claro o que vai para a nuvem.
 */

// ---------- Usuário ----------

fun DocumentSnapshot.paraUsuario() = Usuario(
    uid = id,
    nome = getString("nome").orEmpty(),
    email = getString("email").orEmpty(),
    formaContato = getString("formaContato") ?: "WhatsApp",
    telefone = getString("telefone").orEmpty(),
    membroDesde = getString("membroDesde").orEmpty()
)

fun Usuario.paraFirestore() = mapOf(
    "nome" to nome,
    "email" to email,
    "formaContato" to formaContato,
    "telefone" to telefone,
    "membroDesde" to membroDesde
)

// ---------- Doação (Nova doação / Início / Perfil) ----------

fun DocumentSnapshot.paraDoacao() = Doacao(
    id = id,
    titulo = getString("titulo").orEmpty(),
    descricao = getString("descricao").orEmpty(),
    categoria = getString("categoria") ?: "Outros",
    instituicao = getString("instituicao").orEmpty(),
    data = getString("data").orEmpty(),
    status = getString("status") ?: "Aguardando",
    pessoasImpactadas = getLong("pessoasImpactadas")?.toInt() ?: 0,
    doadorUid = getString("doadorUid").orEmpty(),
    doadorNome = getString("doadorNome").orEmpty(),
    localNome = getString("localNome").orEmpty(),
    latitude = getDouble("latitude") ?: 0.0,
    longitude = getDouble("longitude") ?: 0.0,
    criadoEm = getLong("criadoEm") ?: 0L
)

fun Doacao.paraFirestore() = mapOf(
    "titulo" to titulo,
    "descricao" to descricao,
    "categoria" to categoria,
    "instituicao" to instituicao,
    "data" to data,
    "status" to status,
    "pessoasImpactadas" to pessoasImpactadas,
    "doadorUid" to doadorUid,
    "doadorNome" to doadorNome,
    "localNome" to localNome,
    "latitude" to latitude,
    "longitude" to longitude,
    "criadoEm" to criadoEm
)

// ---------- Organização (Explorar) ----------

fun DocumentSnapshot.paraOrganizacao(): Organizacao {
    val numero = id.toIntOrNull() ?: 0
    // Organizações enviadas por versões antigas do app não têm latitude/longitude na nuvem:
    // nesse caso usamos a posição da lista inicial (mesmo id)
    val inicial = organizacoesIniciais.firstOrNull { it.id == numero }
    return Organizacao(
    id = numero,
    nome = getString("nome").orEmpty(),
    causa = getString("causa").orEmpty(),
    latitude = getDouble("latitude") ?: inicial?.latitude ?: 0.0,
    longitude = getDouble("longitude") ?: inicial?.longitude ?: 0.0,
    endereco = getString("endereco").orEmpty(),
    horario = getString("horario").orEmpty(),
    telefone = getString("telefone").orEmpty(),
    descricao = getString("descricao").orEmpty(),
    aceita = getString("aceita").orEmpty(),
    imagem = getString("imagem").orEmpty()
    )
}

fun Organizacao.paraFirestore() = mapOf(
    "nome" to nome,
    "causa" to causa,
    "latitude" to latitude,
    "longitude" to longitude,
    "endereco" to endereco,
    "horario" to horario,
    "telefone" to telefone,
    "descricao" to descricao,
    "aceita" to aceita,
    "imagem" to imagem
)

// ---------- Ponto de coleta (Mapa) ----------

/** uidAtual: para saber se foi o usuário logado que cadastrou (só ele pode editar/excluir). */
fun DocumentSnapshot.paraPonto(uidAtual: String?): PontoColetaEntity {
    val criadoPor = getString("criadoPorUid").orEmpty()
    return PontoColetaEntity(
        id = id.toLongOrNull() ?: 0L,
        nome = getString("nome").orEmpty(),
        endereco = getString("endereco").orEmpty(),
        categoria = getString("categoria").orEmpty(),
        latitude = getDouble("latitude") ?: 0.0,
        longitude = getDouble("longitude") ?: 0.0,
        descricao = getString("descricao").orEmpty(),
        telefone = getString("telefone").orEmpty(),
        diasFuncionamento = getString("diasFuncionamento").orEmpty(),
        abreMinutos = getLong("abreMinutos")?.toInt() ?: 0,
        fechaMinutos = getLong("fechaMinutos")?.toInt() ?: 0,
        itensAceitos = getString("itensAceitos").orEmpty(),
        verificado = getBoolean("verificado") ?: false,
        cnpj = getString("cnpj").orEmpty(),
        criadoPeloUsuario = criadoPor.isNotEmpty() && criadoPor == uidAtual,
        criadoPorUid = criadoPor,
        coordenadaConfirmada = getBoolean("coordenadaConfirmada") ?: false
    )
}

fun PontoColetaEntity.paraFirestore() = mapOf(
    "nome" to nome,
    "endereco" to endereco,
    "categoria" to categoria,
    "latitude" to latitude,
    "longitude" to longitude,
    "descricao" to descricao,
    "telefone" to telefone,
    "diasFuncionamento" to diasFuncionamento,
    "abreMinutos" to abreMinutos,
    "fechaMinutos" to fechaMinutos,
    "itensAceitos" to itensAceitos,
    "verificado" to verificado,
    "cnpj" to cnpj,
    "criadoPorUid" to criadoPorUid,
    "coordenadaConfirmada" to coordenadaConfirmada
)

// ---------- Doação registrada num ponto (Mapa) ----------

fun DocumentSnapshot.paraRegistroDoPonto() = DoacaoEntity(
    id = id.toLongOrNull() ?: 0L,
    pontoId = getLong("pontoId") ?: 0L,
    itens = getString("itens").orEmpty(),
    observacao = getString("observacao").orEmpty(),
    criadoEm = getLong("criadoEm") ?: 0L
)

fun DoacaoEntity.paraFirestore() = mapOf(
    "pontoId" to pontoId,
    "itens" to itens,
    "observacao" to observacao,
    "criadoEm" to criadoEm
)
