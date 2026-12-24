import java.util.Scanner;

public class Login {
    public static void  main(String[] args) {
        /* Autor: Euriandes
        Versão: 0.2
        Data 06/10/2026
         */
/* Old Version
        // Vars/Objetos
        String senha = "1234";
        String login = "";
        boolean autenticacao;
        Scanner input = new Scanner(System.in);

        // Main code (Loop login)
        do { //faz ao menos uma vez
            System.out.print("Digite a senha para acessar: ");
            login = input.nextLine();

            autenticacao = senha.equals(login); // equals metodo que verifica sequencia de caracter, o operador != check endereçp de alocação de memmoria portanto loop infinito.

            if (!autenticacao) {
                System.out.println("Senha errada");
            }
        } while (!autenticacao); // !var = não positivo

        System.out.println("Acesso Concedido");
*/

     // 0.2
     String senhacorreta = "1234";
     Scanner input = new Scanner(System.in);

     // main code
     System.out.println("Digite sua senha");
     String senhaInformada = input.nextLine();

     while (!senhacorreta.equals(senhaInformada)) {
         System.out.println("Senha incorreta!");

         System.out.println("Digite a senha novamente: ");
         senhaInformada = input.nextLine();

     }

     System.out.println("Acesso Concebido");
     input.close();

    }
}
