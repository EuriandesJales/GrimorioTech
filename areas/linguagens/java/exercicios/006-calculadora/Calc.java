import java.util.Scanner;

public class Calc {
    public static void main(String[] args) {
        /* Calculadora
        Autor: Euriandes Jales
        version 0.1
         */

        // Vars
        Scanner input = new Scanner(System.in);
        double resultado = 0;

        System.out.println("Bem vindo a Super Calculadora");
        System.out.println("insira o Primeiro numero: --> ");
        double n1 = input.nextDouble();
        System.out.println("Insira o segundo numero: -->");
        double n2 = input.nextDouble();
        System.out.println("Qual operacao deseja fazer? (+ - * /)");
        String opc = input.nextLine();

        switch (opc){
            case "+":
                resultado = n1 + n2;
                break;
            case "-":
                resultado = n1 - n2;
                break;
            case "*":
                resultado = n1 * n2;
                break;
            case "/":
                resultado = n1 / n2;
                break;
        }
        System.out.println(n1  + opc  + n2 + " = " + resultado);
    }
}
