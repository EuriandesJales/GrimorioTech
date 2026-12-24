import java.util.Scanner;

public class Exercicios {
    public static void main(String[] args) {
        /* Autor: Euriandes Jales
        Versão: 0.1
        ATT loop for mostrar repetições de exercicios */


        // Vars/Objetos global
        Scanner input = new Scanner(System.in); // objeto de input
        // vars
        int series; 
        int repeticoes;


        // Main code
        System.out.println("Qual exercicio Vocẽ vai fazer? ");
        String exercicio = input.nextLine();
        System.out.println("Quantas series você vai fazer do exercicio " + exercicio + "?");
        series = input.nextInt();
        System.out.println("Quantas repetições você vai fazer do exercicio " + exercicio + "?");
        repeticoes = input.nextInt();
        System.out.println("Vamos começar a fazer o exercicio" + exercicio);

        // Loop de repetição
        for (int s = 1; s <= series; s++) {
            System.out.println("Série " + s);
            for (int r = 1; r <= repeticoes; r++) {
                System.out.println(" Repetição " + r);
            }
        }
    }
}