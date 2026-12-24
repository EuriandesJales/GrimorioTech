import java.util.Scanner; // Metodo de input

public class App3 {
    public static void main(String[] args) throws Exception{

        System.out.println("Bem vindo ao Restaurante do Zé");
        System.out.println("Escolha uma opção de 1 a 3");
        Scanner entrada = new Scanner(System.in);
        int opc = entrada.nextInt();

        switch (opc){

            case 1:
                System.out.println("Suco");
                // demostração de que variaveis morrem dentro de seus contextos

                switch (opc){
                    case 1:
                        System.out.println("opc = 1");
                        break;

                    default:
                        System.out.println("Switch 2 não recebeu valor esperado");
                        break;
                }
                break;

            case 2:
                System.out.println("Refri");
                break;

            case 3:
                System.out.println("Sanduiche");
                break;

            default:
                System.out.println("opcao nao esta prevista");
                break;
        }




    }
}
