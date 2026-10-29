package interpreter.view;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.repository.Repository;

import java.util.Scanner;

public class TextMenu {

    public void show() {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            printMenu();
            System.out.print("Choose an option: ");
            String option = scanner.nextLine().trim();

            switch (option) {
                case "1" -> runProgram(Examples.EX1);
                case "2" -> runProgram(Examples.EX2);
                case "3" -> runProgram(Examples.EX3);
                case "0" -> {
                    System.out.println("Finish");
                    return;
                }
                default -> System.out.println("Invalid.\n");
            }
        }
    }

    private void printMenu() {
        System.out.println("\nMeniu");
        System.out.println("1 : Run Ex1 (int v; v=2; print(v))");
        System.out.println("2 : Run Ex2 (int a; int b; a=2+3*5; b=a+1; print(b))");
        System.out.println("3 : Run Ex3 (bool a; int v; a=true; if a then v=2 else v=3; print(v))");
        System.out.println("0 : Exit");
        System.out.println("\n");
    }

    private void runProgram(interpreter.model.stmt.IStmt program) {
        try {
            PrgState state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), program);
            Repository repo = new Repository(state);
            Controller controller = new Controller(repo, true);

            controller.allStep();
        } catch (MyException e) {
            System.out.println("Interpreter error " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Execution error " + e.getMessage());
        }
    }
}