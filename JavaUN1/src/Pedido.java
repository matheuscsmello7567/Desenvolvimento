import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Pedido {

	/** Quantidade máxima de produtos de um pedido */
	private static final int MAX_PRODUTOS = 10;

	/** Porcentagem de desconto para pagamentos à vista */
	private static final double DESCONTO_PG_A_VISTA = 0.15;

	/** Vetor para armazenar os produtos do pedido */
	private Produto[] produtos;

	/** Data de criação do pedido */
	private LocalDate dataPedido;

	/** Indica a quantidade total de produtos no pedido até o momento */
	private int quantProdutos = 0;

	/**
	 * Indica a forma de pagamento do pedido sendo: 1, pagamento à vista; 2,
	 * pagamento parcelado
	 */
	private int formaDePagamento;

	/**
	 * Construtor do pedido.
	 * Deve criar o vetor de produtos do pedido,
	 * armazenar a data e a forma de pagamento informadas para o pedido.
	 */
	public Pedido(LocalDate dataPedido, int formaDePagamento) {
		this.produtos = new Produto[MAX_PRODUTOS];
		this.dataPedido = dataPedido;
		this.formaDePagamento = formaDePagamento;
	}

	/**
	 * Inclui um produto neste pedido e aumenta a quantidade de produtos armazenados
	 * no pedido até o momento.
	 * 
	 * @param novo O produto a ser incluído no pedido
	 * @return true/false indicando se a inclusão do produto no pedido foi realizada
	 *         com sucesso.
	 */
	public boolean incluirProduto(Produto novo) {
		if (quantProdutos < MAX_PRODUTOS && novo != null) {
			produtos[quantProdutos] = novo;
			quantProdutos++;
			return true;
		}
		return false;
	}

	/**
	 * Calcula e retorna o valor final do pedido (soma do valor de venda de todos os
	 * produtos do pedido).
	 * Caso a forma de pagamento do pedido seja à vista, aplica o desconto
	 * correspondente.
	 * 
	 * @return Valor final do pedido (double)
	 */
	public double valorFinal() {
		double total = 0.0;
		for (int i = 0; i < quantProdutos; i++) {
			total += produtos[i].getValorVenda();
		}
		if (formaDePagamento == 1) { // à vista
			total -= total * DESCONTO_PG_A_VISTA;
		}
		return total;
	}

	/**
	 * Representação, em String, do pedido.
	 * Contém um cabeçalho com sua data e o número de produtos no pedido.
	 * Depois, em cada linha, a descrição de cada produto do pedido.
	 * Ao final, mostra a forma de pagamento, o percentual de desconto (se for o
	 * caso) e o valor a ser pago pelo pedido.
	 * Exemplo:
	 * Data do pedido: 25/08/2025
	 * Pedido com 2 produtos.
	 * Produtos no pedido:
	 * NOME: Iogurte: R$ 8.00
	 * Válido até: 29/08/2025
	 * NOME: Guardanapos: R$ 2.75
	 * Pedido pago à vista. Percentual de desconto: 15,00%
	 * Valor total do pedido: R$ 10.75
	 * 
	 * @return Uma string contendo dados do pedido conforme especificado (cabeçalho,
	 *         detalhes, forma de pagamento,
	 *         percentual de desconto - se for o caso - e valor a pagar)
	 */
	@Override
	public String toString() {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		StringBuilder sb = new StringBuilder();
		sb.append("Data do pedido: ").append(dataPedido.format(formatter)).append("\n");
		sb.append("Pedido com ").append(quantProdutos).append(" produto").append(quantProdutos == 1 ? "" : "s")
				.append(".\n");
		sb.append("Produtos no pedido:\n");
		for (int i = 0; i < quantProdutos; i++) {
			sb.append("NOME: ").append(produtos[i].getNome()).append(": R$ ")
					.append(String.format("%.2f", produtos[i].getValorVenda())).append("\n");
			sb.append("Válido até: ").append(produtos[i].getValidade().format(formatter)).append("\n");
		}
		if (formaDePagamento == 1) {
			sb.append("Pedido pago à vista. Percentual de desconto: 15,00%\n");
		} else {
			sb.append("Pedido pago parcelado.\n");
		}
		sb.append("Valor total do pedido: R$ ").append(String.format("%.2f", valorFinal())).append(" ");
		return sb.toString();
	}

	/**
	 * Igualdade de pedidos: caso possuam a mesma data.
	 * 
	 * @param obj Outro pedido a ser comparado
	 * @return booleano true/false conforme o parâmetro possua a data igual ou não a
	 *         este pedido.
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		Pedido other = (Pedido) obj;
		return dataPedido.equals(other.dataPedido);
	}
}