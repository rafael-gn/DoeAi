package com.example.doeai.explorar.dados

// Organizações que o app grava no banco na primeira vez que abre.
// São as mesmas do protótipo do Figma.
// ÂNCORA: no futuro, esta lista pode vir de uma API (WebService) com Ktor.
val organizacoesIniciais = listOf(
    Organizacao(
        id = 1,
        nome = "Casa do Bem",
        causa = "Apoio a famílias",
        latitude = -23.5869,
        longitude = -46.6386,
        endereco = "Rua França Pinto, 218 • Vila Mariana",
        horario = "Hoje, até 18h",
        telefone = "(11) 3030-4820",
        descricao = "Rede comunitária que acolhe famílias e redistribui roupas, alimentos e itens essenciais em toda a região.",
        aceita = "Roupas,Alimentos,Higiene",
        imagem = "https://images.unsplash.com/photo-1599059813005-11265ba4b4ce?fit=crop&w=300&h=340"
    ),
    Organizacao(
        id = 2,
        nome = "Instituto Recomeço",
        causa = "Inclusão e autonomia",
        latitude = -23.5735,
        longitude = -46.6410,
        endereco = "Rua Vergueiro, 1645 • Paraíso",
        horario = "Hoje, até 17h",
        telefone = "(11) 3456-1288",
        descricao = "O instituto apoia pessoas em recomeço profissional com oficinas, acolhimento e distribuição de doações.",
        aceita = "Roupas,Móveis,Eletrônicos",
        imagem = "https://images.unsplash.com/photo-1593113646773-028c64a8f1b8?fit=crop&w=300&h=340"
    ),
    Organizacao(
        id = 3,
        nome = "Mesa Solidária",
        causa = "Combate à fome",
        latitude = -23.5700,
        longitude = -46.6230,
        endereco = "Av. Lins de Vasconcelos, 980 • Cambuci",
        horario = "Amanhã, a partir das 8h",
        telefone = "(11) 2678-9034",
        descricao = "Cozinha solidária e ponto de coleta que transforma alimentos em refeições para pessoas em vulnerabilidade.",
        aceita = "Alimentos,Utensílios,Higiene",
        imagem = "https://images.unsplash.com/photo-1593113616828-6f22bca04804?fit=crop&w=300&h=340"
    )
)
