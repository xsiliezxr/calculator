package com.angelsiliezar.calculator.utility;

import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.Stack;

/**
 *
 * @author Angel SIliezar
 */
public class HierarchyOperation {

    private ArrayList<String> tokenList;
    private double ans;
    private static HierarchyOperation instance;

    public static synchronized HierarchyOperation getInstance() {
        instance = instance == null ? new HierarchyOperation() : instance;
        return instance;
    }

    private HierarchyOperation() {
        this.tokenList = new ArrayList<>();
        this.ans = 0.0;
    }

    public void tokenizing(String operation) throws EmptyStackException {
        StringBuilder bufferToken = new StringBuilder();
        tokenList.clear();

        for (int i = 0; i < operation.length(); i++) {
            char character = operation.charAt(i);
            if (String.valueOf(character).equals("(")) {
                tokenList.add(String.valueOf(character));
            }
            //Evaluar si es un número o . decimal
            if (String.valueOf(character).matches("[.\\d]")) {
                bufferToken.append(character);
            } else {
                if (bufferToken.length() > 0) {
                    //Si se encuentra un caracter que no sea digito o . se agrega como token el buffer almacenado
                    tokenList.add(bufferToken.toString());
                    bufferToken.setLength(0);
                }

                //Evaluar operadores unarios y si contiene ANS como caso especial, sino simplemente lo agrega
                if (character == '-' && (i == 0 || String.valueOf(operation.charAt(i - 1)).matches("[%÷×\\-\\+^√(]"))) {
                    tokenList.add("u");
                } else if (i + 3 < operation.length() && operation.substring(i, i + 4).equals("abs(")) { //validar abs
                    tokenList.add("abs");
                    tokenList.add("(");
                    i += 3;
                    continue;
                } else if (character == '+' && (i == 0 || String.valueOf(operation.charAt(i - 1)).matches("[%÷×\\-\\+^√(]"))) {
                    continue; //ignorar el caso
                } else if (i + 2 < operation.length() && operation.substring(i, i + 3).equals("ANS")) {
                    tokenList.add(String.valueOf(ans));
                    i += 2;
                } else if (String.valueOf(character).matches("[%÷×\\-\\!+^|√]")) {
                    if (String.valueOf(character).equals("√")) {
                        tokenList.add("√");
                    } else {
                        tokenList.add(String.valueOf(character));
                    }
                }

                if (String.valueOf(character).equals("π")) {
                    tokenList.add(String.valueOf(Math.PI));
                }

                if (String.valueOf(character).equals("e")) {
                    tokenList.add(String.valueOf(Math.E));
                }
            }

            if (String.valueOf(character).equals(")")) {
                tokenList.add(String.valueOf(character));
            }
        }
        //Agregar el último numero en el buffer si hay
        if (bufferToken.length() > 0) {
            tokenList.add(bufferToken.toString());
        }
        toPostFix();
    }

    private int getHierarchy(String operator) {
        switch (operator) {
            case "u":
                return 4;
            case "^":
            case "√":
                return 3;
            case "×":
            case "÷":
            case "%":
                return 2;
            case "+":
            case "-":
                return 1;
            default:
                return 0;
        }
    }

    private boolean isLowerHierarchy(String operatorO, String operatorS) {
        if (operatorO.equals("^") || operatorO.equals("u")) {
            return getHierarchy(operatorO) < getHierarchy(operatorS);
        }
        return getHierarchy(operatorO) <= getHierarchy(operatorS);
    }

    private void toPostFix() {
        ArrayList<String> queue = new ArrayList<>();
        Stack<String> stack = new Stack<>();

        for (String token : tokenList) {
            if (token.matches("-?\\d+(\\.\\d+)?")) { // Números
                queue.add(token);
            } else if (token.equals("(")) {
                stack.push(token);
            } else if (token.equals(")")) {
                while (!stack.isEmpty() && !stack.peek().equals("(")) {
                    queue.add(stack.pop());
                    if (!stack.isEmpty() && stack.peek().equals("abs")) {
                        stack.pop();
                        queue.add("abs");
                    }
                }
                stack.pop(); // Descarta "("
            } else if (token.equals("abs")) {
                stack.push(token);
            } else if (token.equals("!")) {
                queue.add(token);
            } else { // Operador
                while (!stack.isEmpty()
                        && !stack.peek().equals("(")
                        && isLowerHierarchy(token, stack.peek())) {
                    queue.add(stack.pop());
                }
                stack.push(token);
            }
        }

        // Vaciar operadores restantes
        while (!stack.isEmpty()) {
            queue.add(stack.pop());
        }
        calculateResult(queue);
    }

    private double perfomOperation(double n1, double n2, String operator) {
        switch (operator) {
            case "^":
                return Math.pow(n1, n2);
            case "√":
                return Math.pow(n2, 1 / n1);
            case "×":
                return n1 * n2;
            case "÷":
                if (n2 == 0) {
                    throw new ArithmeticException();
                }
                return n1 / n2;
            case "%":
                return n1 % n2;
            case "+":
                return n1 + n2;
            case "-":
                return n1 - n2;
            default:
                return 0;
        }
    }

    private int calculateFactorial(int num) {
        int result = 1;

        for (int i = 1; i <= num; i++) {
            result *= i;
        }
        return result;
    }

    private void calculateResult(ArrayList<String> queue) {
        Stack<Double> stack = new Stack<>();
        double n1, n2;

        for (String index : queue) {

            //Si es numero
            if (index.matches("-?\\d+(\\.\\d+)?")) {
                stack.push(Double.parseDouble(index));
            } else if (index.equals("u")) {
                // si es unario
                stack.push(-stack.pop());

            } else if (index.equals("abs")) {
                n1 = stack.pop();
                stack.push(Math.abs(n1));
            } else if (index.equals("!")) {
                n1 = stack.pop();

                if (n1 != (int) n1) {
                    throw new ArithmeticException();
                }

                stack.push(Double.valueOf(String.valueOf(calculateFactorial((int) n1))));
            } else {
                n2 = stack.pop();
                n1 = index.equals("√") && stack.isEmpty() ? 2 : stack.pop();
                stack.push(perfomOperation(n1, n2, index));

            }
        }
        if (stack.size() != 1) {
            throw new EmptyStackException();
        }

        ans = stack.pop();
    }

    public double getAns() {
        return ans;
    }

    public void setAns(double ans) {
        this.ans = ans;
    }

    public double changeNegativeAns() {
        ans = ans != 0 ? ans * -1 : ans;
        return ans;
    }

    public double absAns() {
        return Math.abs(ans);
    }

}
