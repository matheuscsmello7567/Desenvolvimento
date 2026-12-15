/*
* Faça um programa para uma loja de tintas. O programa deverá pedir o
* tamanho em metros quadrados da área a ser pintada. Considere que a
* cobertura da tinta é de 1 litro para cada 3 metros quadrados e que a
* tinta é vendida em latas de 18 litros, que custam R$ 80,00. Informe ao
* usuário a quantidades de latas de tinta a serem compradas e o preço
* total.
*
* -Variáveis:
* Tamanho
* Qtd tinta
* Volume lata = 18L
* Valor lata = R$80
* número de latas
*
* -Observações:
* 1L de tinta cobre 3m
*
* -Responsabilities:
* .Calcula área
* .Calcula valor
* .Informa resultado
* */

import java.util.Scanner;

public class Atividade16 {
    double area, volumeTinta, valorTotal;
    double volumeLata = 18;
    double valorLata = 80;
    int numLatas;

    public double calculaTinta(double x){
        volumeTinta = x / 3;
        volumeTinta = Math.round(volumeTinta * 10.0) / 10.0;
        return volumeTinta;
    }

    public double calculaValor(double area){
        this.area = area;
        calculaTinta(area);
        numLatas = (int) Math.ceil(volumeTinta / 18);
        valorTotal = numLatas * valorLata;
        return valorTotal;
    }

    public static void main(String[] args) {
        Atividade16 at = new Atividade16();
        System.out.printf("Digite o tamanho da área a ser pintada: ");
        Scanner scan = new Scanner(System.in);
        double area = scan.nextDouble();
        at.calculaValor(area);
        System.out.println("Orçamento:");
        System.out.println("\tQuantidade de tinta: " + at.calculaTinta(area) + "L");
        System.out.println("\tQuantidade de lata(s): " + at.numLatas);
        System.out.println("\tÁrea: " + at.area);
        System.out.println("Valor total: " + at.valorTotal);

    }
}
