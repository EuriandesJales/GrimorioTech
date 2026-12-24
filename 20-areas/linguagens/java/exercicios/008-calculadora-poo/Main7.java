import java.util.Scanner;

public class Main7 {
    public static void main(String[] args){

        //Objetos
        CalculadoraPOO calc = new CalculadoraPOO();
        Scanner input = new Scanner(System.in);

        System.out.println("N1 --> ");
        double n1 = input.nextDouble();

        System.out.println("N2 --> ");
        double n2 = input.nextDouble();
        input.nextLine(); //Limpa o '\n' do buffer

        //System.out.println("Qual operacao devo fazer? ");
        //String opc = input.nextLine();

        System.out.println("Qual operacao deseja fazer? (+ - * /)");
        String opc = input.nextLine().trim();

        switch (opc){
            case "+":
                System.out.println("A soma é");
                System.out.println(calc.somar(n1,n2));
                break;

            case "-":
                System.out.println("A subtrair é");
                System.out.println(calc.subtrair(n1,n2));
                break;

            case "*":
                System.out.println("A multiplicar é");
                System.out.println(calc.multiplicar(n1,n2));
                break;

            case "/":
                System.out.println("A divisao é");
                System.out.println(calc.dividir(n1,n2));
                break;
            default:
                System.out.println("Opcao invalida");
                break;
        }




        System.out.println("A dividir é");
        System.out.println(calc.dividir(n1,n2));

    }
}
