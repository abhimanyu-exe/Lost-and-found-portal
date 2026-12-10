import java.util.Scanner;
import model.User;
import model.UserValidationException;;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        User user = new User(username, password, email);

        System.out.println();
        System.out.println("----- Validation Results -----");

        try {
    boolean valid = user.ValidateUser();

    System.out.println("User is valid!");

} catch (UserValidationException e) {

    System.out.println( e.getMessage());

}

        scanner.close();
    }
}