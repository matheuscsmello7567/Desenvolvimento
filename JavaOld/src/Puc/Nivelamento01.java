public class Nivelamento01 {

    public static void main(String[] args) {
        printRecursivo(); // Chamada inicial sem parâmetro
    }

    static void printRecursivo() {
        printRecursivo(2); // Define o valor inicial da recursão
    }

    static void printRecursivo(int i) {
        System.out.println(i); // Executa na ida (topo da pilha)

        if (i > 0) {
            printRecursivo(i - 1); // Chamada recursiva
        }

        System.out.println(i); // Executa na volta (desempilhando)
    }
}
