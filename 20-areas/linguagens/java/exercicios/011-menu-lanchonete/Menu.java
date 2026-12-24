import java.util.Scanner;

public class Menu {
    public static void main(String[] args) {

        //vars and objects
        Scanner input = new Scanner(System.in);
        int opc;
        int nPedidos = 0;

        do {
            /* sla não funciona
            System.out.print("\033[H\033[2J"); // limpa o terminal.
            System.out.flush();
            */
            System.out.println("===== LANCHONETE =====");
            System.out.println("1 - Hamburguer");
            System.out.println("2 - Pizza");
            System.out.println("3 - Refrigerante");
            System.out.println("0 - Sair");
            System.out.println("Escolha uma Opcao:  ");
            opc = input.nextInt();

            switch (opc) {
                case 1:
                    System.out.println("Você escolheu Hamburguer");
                    nPedidos++;
                    pausar(input);
                    break;

                case 2:
                    System.out.println("Você escolheu Pizza");
                    nPedidos++;
                    pausar(input);
                    break;

                case 3:
                    System.out.println("Você escolheu Refrigerante");
                    nPedidos++;
                    pausar(input);
                    break;

                case 0:
                    System.out.println("O sistema será finalizado");
                    pausar(input);
                    break;

                default:
                    // tratamento de "exeções"
                    System.out.println("opcao invalida Digite um numero valido");
                    pausar(input);
                    break;

            }

        } while (opc != 0);
     System.out.println("O numero de pedidos foi " + nPedidos);
    }

    private static void pausar(Scanner input) {
    }
}
