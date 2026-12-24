import java.util.Scanner; // metodo de input

public class Loop {
    public static void  main(String[] args) throws Exception {

        /*
        // Estrutura de repetição while
        int c = 1; // nossso contador

        while (c <= 5){
            System.out.println("contador = " + c);
            c ++; //incrementa valor 1 para nosso contador
        }
    */

        System.out.print("Insira o valor para o contador -> ");
        Scanner input = new Scanner(System.in);
        int c = input.nextInt();

        /*
        do { // o que estiver dentro deste bloco será executado independente do resultado da verificação de condição
            System.out.println("contador = " + c);
        } while (c <=5); // verificação de condição
        */

        System.out.print("Digite um valor Final para o loop -> ");
        int end = input.nextInt();

        for (; c <= end; c ++) { // o ; separa os blocos, o primeiro bloco seria o valor inicial, ; fim ; incremento
            System.out.println(c);
            // c ++; // essa estrutura não é necessaria no for
        }
    }


}