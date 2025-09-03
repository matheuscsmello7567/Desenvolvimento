package Alura;

import java.util.Scanner;

public class Atividade1 {
    
    public double a, b, media;

    public static void main(String Args[]) {

        Scanner scan = new Scanner(System.in);
        System.out.println("Digite duas notas decimais:");

        System.out.printf("\nNota: ");
        double a = scan.nextDouble();

        System.out.printf("\nNota: ");
        double b = scan.nextDouble();

        calculaMedias(a,b);
    }

    public static String calculaMedias(double a, double b){
        double media = (a + b) / 2;
        return ("A média é: " + media);
    }

}
