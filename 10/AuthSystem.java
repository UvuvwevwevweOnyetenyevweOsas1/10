import java.util.Scanner;
import java.util.InputMismatchException;

class UserLimitException extends Throwable {
    public UserLimitException(String message) {
        super(message);
    }
}

class UserNotFoundException extends Throwable {
    public UserNotFoundException(String message) {
        super(message);
    }
}

class InvalidUsernameException extends Throwable {
    public InvalidUsernameException(String message) {
        super(message);
    }
}

class InvalidPasswordException extends Throwable {
    public InvalidPasswordException(String message) {
        super(message);
    }
}

public class AuthSystem {

    static String[] usernames = new String[15];
    static String[] passwords = new String[15];

    static String[] forbiddenWords = {"admin","pass","password","qwerty","ytrewq"};
    static int forbiddenCount = 5;

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        boolean run = true;

        while(run){

            System.out.println("\n1 - Додати користувача");
            System.out.println("2 - Видалити користувача");
            System.out.println("3 - Виконати дію");
            System.out.println("4 - Додати заборонене слово");
            System.out.println("5 - Вихід");

            try{

                int choice = sc.nextInt();
                sc.nextLine();

                switch(choice){
                    case 1 -> registerUser();
                    case 2 -> deleteUser();
                    case 3 -> authenticate();
                    case 4 -> addForbiddenWord();
                    case 5 -> run = false;
                    default -> System.out.println("Невірний пункт меню");
                }

            }catch(InputMismatchException e){
                System.out.println("Помилка вводу");
                sc.nextLine();
            }
        }
    }

    static void registerUser() {

        try{

            int index = findFreeIndex();

            System.out.print("Введіть ім'я: ");
            String username = sc.nextLine();

            validateUsername(username);

            System.out.print("Введіть пароль: ");
            String password = sc.nextLine();

            validatePassword(password);

            usernames[index] = username;
            passwords[index] = password;

            System.out.println("Користувача додано");

        }catch(UserLimitException | InvalidUsernameException | InvalidPasswordException e){
            System.out.println(e.getMessage());
        }
    }

    static void deleteUser() {

        try{

            System.out.print("Введіть ім'я користувача: ");
            String name = sc.nextLine();

            int index = findUser(name);

            usernames[index] = null;
            passwords[index] = null;

            System.out.println("Користувача видалено");

        }catch(UserNotFoundException e){
            System.out.println(e.getMessage());
        }
    }

    static void authenticate(){

        try{

            System.out.print("Ім'я: ");
            String name = sc.nextLine();

            System.out.print("Пароль: ");
            String pass = sc.nextLine();

            int index = findUser(name);

            if(!passwords[index].equals(pass)){
                throw new InvalidPasswordException("Невірний пароль");
            }

            System.out.println("Користувача аутентифіковано");

        }catch(UserNotFoundException | InvalidPasswordException e){
            System.out.println(e.getMessage());
        }
    }

    static void addForbiddenWord(){

        if(forbiddenCount == forbiddenWords.length){

            String[] newArray = new String[forbiddenWords.length + 5];

            for(int i=0;i<forbiddenWords.length;i++){
                newArray[i] = forbiddenWords[i];
            }

            forbiddenWords = newArray;
        }

        System.out.print("Введіть заборонене слово: ");
        forbiddenWords[forbiddenCount] = sc.nextLine();
        forbiddenCount++;

        System.out.println("Додано");
    }

    static int findFreeIndex() throws UserLimitException {

        for(int i=0;i<usernames.length;i++){
            if(usernames[i] == null){
                return i;
            }
        }

        throw new UserLimitException("Досягнуто максимум користувачів");
    }

    static int findUser(String name) throws UserNotFoundException {

        for(int i=0;i<usernames.length;i++){
            if(usernames[i] != null && usernames[i].equals(name)){
                return i;
            }
        }

        throw new UserNotFoundException("Користувача не знайдено");
    }

    static void validateUsername(String name) throws InvalidUsernameException {

        if(name.length() < 5){
            throw new InvalidUsernameException("Ім'я має бути мінімум 5 символів");
        }

        for(int i=0;i<name.length();i++){
            if(name.charAt(i) == ' '){
                throw new InvalidUsernameException("Ім'я не може містити пробіли");
            }
        }
    }

    static void validatePassword(String pass) throws InvalidPasswordException {

        if(pass.length() < 10){
            throw new InvalidPasswordException("Пароль має бути мінімум 10 символів");
        }

        int digitCount = 0;
        boolean special = false;

        for(int i=0;i<pass.length();i++){

            char c = pass.charAt(i);

            if(c == ' '){
                throw new InvalidPasswordException("Пароль не може містити пробіли");
            }

            if(Character.isDigit(c)){
                digitCount++;
            }

            if(!Character.isLetterOrDigit(c)){
                special = true;
            }
        }

        if(digitCount < 3){
            throw new InvalidPasswordException("Пароль має містити мінімум 3 цифри");
        }

        if(!special){
            throw new InvalidPasswordException("Пароль має містити спецсимвол");
        }

        for(int i=0;i<forbiddenCount;i++){
            if(pass.contains(forbiddenWords[i])){
                throw new InvalidPasswordException("Пароль містить заборонене слово");
            }
        }
    }
}