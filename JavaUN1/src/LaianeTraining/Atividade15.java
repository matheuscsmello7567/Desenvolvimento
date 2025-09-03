/*Faça um Programa que pergunte quanto você ganha por hora e o
 * número de horas trabalhadas no mês. Calcule e mostre o total do seu
 * salário no referido mês, sabendo-se que são descontados 11% para o
 * Imposto de Renda, 8% para o INSS e 5% para o sindicato, faça um
 * programa que nos dê:
 * a. salário bruto.
 * b. quanto pagou ao INSS.
 * c. quanto pagou ao sindicato.
 * d. o salário líquido.
 * e. calcule os descontos e o salário líquido, conforme a tabela abaixo:
 * Salário Bruto :
 * R$ - IR (11%)
 * R$ - INSS (8%)
 * R$ - Sindicato ( 5%)
 * R$ = Salário Liquido : R$
 * Obs.: Salário Bruto - Descontos = Salário Líquido.
 * */

import java.util.Scanner;
import java.lang.String;

public class Atividade15 {

    public double IMPOSTO_RENDA = 0.11, IMPOSTO_INSS = 0.08, IMPOSTO_SINDICATO = 0.05;
    public static double salarioFinal = 0;

    public static void main(String[] args) {
        int horasTrabalhadas;
        double valorHoras;

        Scanner scan = new Scanner(System.in);
        Atividade15 folha = new Atividade15();

        System.out.println("Digite quanto você ganha por hora");
        valorHoras = scan.nextDouble();

        System.out.println("Digite quantas horas você trabalha por mês");
        horasTrabalhadas = scan.nextInt();

        System.out.println("Abaixo está uma tabela com o valor do seu salário bruto, " +
                "salario líquido e o quanto de impostos foram cobrados");

        folha.calculaSalarioBruto(valorHoras, horasTrabalhadas);
        folha.calculaSalarioLiquido(salarioFinal);

        System.out.println();
        System.out.println(folha.toString());
        System.out.println("============ Obridago! =============");
    }

    public double calculaSalarioBruto(double valorHoras, int horasTrabalhadas) {
        double salarioBruto = 0;
        salarioBruto = valorHoras * horasTrabalhadas;
        salarioFinal = salarioBruto;
        return salarioBruto;
    }

    public double calculaSalarioLiquido(double salarioBruto) {
        double descontos = 0, salarioLiquido;
        descontos = salarioBruto * IMPOSTO_INSS + salarioBruto * IMPOSTO_RENDA + salarioBruto * IMPOSTO_SINDICATO;
        salarioLiquido = salarioBruto - descontos;
        return salarioLiquido;
    }

    @Override
    public String toString() {
        double salarioFinal = this.salarioFinal, salarioLiquido, valorIR, valorINSS, valorSindicato;
        valorIR = salarioFinal * IMPOSTO_RENDA;
        valorINSS = salarioFinal * IMPOSTO_INSS;
        valorSindicato = salarioFinal * IMPOSTO_SINDICATO;
        salarioLiquido = salarioFinal - (valorIR + valorINSS + valorSindicato);
        return String.format(
                "======== Folha de Pagamento ========%n" +
                        "Salário Bruto:           R$ %.2f%n" +
                        "(-) IR (11%%):            R$ %.2f%n" +
                        "(-) INSS (8%%):           R$ %.2f%n" +
                        "(-) Sindicato (5%%):      R$ %.2f%n" +
                        "------------------------------------%n" +
                        "Salário Líquido:         R$ %.2f%n",
                        salarioFinal, valorIR, valorINSS, valorSindicato, salarioLiquido);
    }
}
