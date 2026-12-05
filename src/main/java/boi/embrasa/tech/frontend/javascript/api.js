const enderecoAPI = "http://localhost:8081";

async function carregarPainelInicial() {
    try {
        const produtos = await buscarProdutos();
        const vendas = await buscarVendas();
        const movimentacoes = await buscarMovimentacoes();
        document.getElementById("total-produtos").textContent =
            produtos.length;
        document.getElementById("total-vendas").textContent =
            vendas.length;
        document.getElementById("total-movimentacoes").textContent =
            movimentacoes.length;
    } catch (erro) {
        console.error("Erro ao carregar painel inicial:", erro);
        document.getElementById("total-produtos").textContent = "Erro";
        document.getElementById("total-vendas").textContent = "Erro";
        document.getElementById("total-movimentacoes").textContent = "Erro";
    }
}
carregarPainelInicial();

export async function buscarProdutos() {

    const resposta = await fetch(`${enderecoAPI}/produtos`);

    if (!resposta.ok) {
        throw new Error("Não foi possível buscar os produtos.");
    }

    return await resposta.json();
}

export async function cadastrarProduto(produto) {

    const resposta = await fetch(`${enderecoAPI}/produtos`, {
        method: "POST",

        headers: {
            "Content-Type": "application/json"
        },

        body: JSON.stringify(produto)
    });

    if (!resposta.ok) {
        throw new Error("Não foi possível cadastrar o produto.");
    }

    return await resposta.json();
}

export async function atualizarProduto(id, produto) {

    const resposta = await fetch(`${enderecoAPI}/produtos/${id}`, {

        method: "PUT",

        headers: {
            "Content-Type": "application/json"
        },

        body: JSON.stringify(produto)

    });

    if (!resposta.ok) {
        throw new Error("Não foi possível atualizar o produto.");
    }

    return await resposta.json();
}
export async function excluirProduto(id) {
    const resposta = await fetch(`${enderecoAPI}/produtos/${id}`, {
        method: "DELETE"
    });

    if (!resposta.ok) {
        throw new Error("Não foi possível excluir o produto.");
    }
}
export async function registrarMovimentacao(movimentacao) {

    const resposta = await fetch(`${enderecoAPI}/movimentacoes`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(movimentacao)
    });

    if (!resposta.ok) {
        throw new Error("Não foi possível registrar a movimentação.");
    }

    return await resposta.json();
}
export async function buscarMovimentacoes() {

    const resposta = await fetch(`${enderecoAPI}/movimentacoes`);

    if (!resposta.ok) {
        throw new Error("Não foi possível buscar as movimentações.");
    }

    return await resposta.json();
}
export async function registrarVenda(venda) {

    const resposta = await fetch(`${enderecoAPI}/vendas`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(venda)
    });

    if (!resposta.ok) {
        throw new Error("Não foi possível registrar a venda.");
    }

    return await resposta.json();
}
export async function buscarVendas() {

    const resposta = await fetch(`${enderecoAPI}/vendas`);

    if (!resposta.ok) {
        throw new Error("Não foi possível buscar as vendas.");
    }

    return await resposta.json();
}
export function exportarProdutos() {
    window.location.href = `${enderecoAPI}/produtos/exportar`;
}

export function exportarVendas() {
    window.location.href = `${enderecoAPI}/vendas/exportar`;
}