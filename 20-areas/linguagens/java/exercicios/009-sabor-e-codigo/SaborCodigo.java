import java.util.Scanner; // importando entrada de dados

/**
 * Sistema de Gerenciamento de Pedidos Att Programação com Java
 *
 * @author Euriandes Jales
 * @version 1.0
 * @since  2026-09-23
 */



public class SaborCodigo {
    private static Object ValorAPagar;

    public static void main(String[] args) throws Exception{

    // Vars e Objetos
    Scanner entrada = new Scanner(System.in); // objeto input
    double ValorAPagar = 0;

    // Menus
    System.out.println("Bem vindo a Pizzaria Sabor e Código");
    System.out.println("Menu principal");
    System.out.println("(1) Pizzas");
    System.out.println("(2) Hamburgues");
    System.out.println("(3) pratos executivos");
    System.out.println("Escolha uma das opcoes");
    int opc = entrada.nextInt();

    switch (opc){

        case 1:
            // Menu Pizza
            System.out.println("Pizzaria Sabor e Código");
            System.out.println("Menu de Pizzas");
            System.out.println("(1) Calabresa R$ 35,00");
            System.out.println("(2) Frango R$ 38,00");
            System.out.println("(3) Portuguesa R$ 42,00");
            System.out.println("Escolha uma das opcoes");
            opc = entrada.nextInt();

            switch (opc){

                case 1:
                    System.out.println("Uma Pizza de calabresa saindo");
                    ValorAPagar = 35;
                    break;

                case 2:
                    System.out.println("Uma Pizza de Frango saindo");
                    ValorAPagar = 38;
                    break;

                case 3:
                    System.out.println("Uma Pizza de Portuguesa saindo");
                    ValorAPagar = 42;
                    break;

                default:
                    System.out.println("Não temos isso no menu | ERROR VALOR INVALIDO");
                    break;
            }
            System.out.println("Qual é a dua idade?");
            int idade = entrada.nextInt();

            if (idade < 12) {
                System.out.println(" Pequenino vai receber desconto de 12%");
                ValorAPagar *= 0.88; // aplica desconto de 12%
            }
            break;

        case 2:
            // Menu Hamburguer
            System.out.println("Pizzaria Sabor e Código");
            System.out.println("Menu de Hamburgueres");
            System.out.println("(1) X-Burguer R$ 20,00");
            System.out.println("(2) X-Babcon R$25,00");
            System.out.println("(3) X-Tudo R$ 30,00");
            System.out.println("Escolha uma das opcoes");
            opc = entrada.nextInt();

            switch (opc){

                case 1:
                    System.out.println("Uma Pizza de calabresa saindo");
                    ValorAPagar = 20;
                    break;

                case 2:
                    System.out.println("Uma Pizza de Frango saindo");
                    ValorAPagar = 25;
                    break;

                case 3:
                    System.out.println("Uma Pizza de Portuguesa saindo");
                    ValorAPagar = 30;
                    break;

                default:
                    System.out.println("Não temos isso no menu | ERROR VALOR INVALIDO");
                    break;
            }

            // verifica se o cliente quer batata
            System.out.println("Deseja adicionar batata frita? (s/n)");
            char batata = entrada.nextLine().toLowerCase().charAt(0);
            if (batata == 's') {
                System.out.println("Batata adicionado ao seu pedido");
                ValorAPagar += 8;
            }
            break;

        case 3:
            // Menu Pratos Executivos
            System.out.println("Sabor e Código");
            System.out.println("Menu de Pratos Executivos");
            System.out.println("(1) Frango R$ 25");
            System.out.println("(2) Carne R$ 30,00");
            System.out.println("(3) Peixe 35,00");
            System.out.println("Escolha uma das opcoes");
            opc = entrada.nextInt();

            switch (opc){

                case 1:
                    System.out.println("Prato Executivo com Frago saindo");
                    ValorAPagar = 25;
                    break;

                case 2:
                    System.out.println("Prato Executivo com Carne bovina saindo");
                    ValorAPagar = 30;
                    break;

                case 3:
                    System.out.println("Prato Executivo com peixe saindo");
                    ValorAPagar = 35;
                    break;

                default:
                    System.out.println("Não temos isso no menu | ERROR VALOR INVALIDO");
                    break;
            }
            // verificação de idade
            System.out.println("Qual é a sua idade?");
            idade = entrada.nextInt();
            
            if (idade < 12){
                System.out.println("Você recebera 10% de desconto pequenino");
                ValorAPagar *= 0.90;
            } else if (idade >= 12 && idade <= 59) {
                System.out.println("Nenhum desconto será aplicado");
            } else if (idade >= 60){
                System.out.println("Desconto de 15% será aplicado para a senhora");
                ValorAPagar *= 0.85;
            } else {
                System.out.println("Valor" + idade + "invalido, não pode ser classificado");
            }

            break;

        default:
            System.out.println("Não temos isso no menu | ERROR VALOR INVALIDO");
            break;
    }
    
    System.out.println("Valor total a ser pago é " + ValorAPagar);
    }
}
