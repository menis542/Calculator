package program5;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;

public class Calculator extends JFrame{

    // Data Fields and Methods
    private JTextField textField;
    public JTextField getJTextField(){ return this.textField; };
    String[] bLabels = {
            "0", "1", "2", "+", "C",
            "3", "4", "5", "-", "(",
            "6", "7", "8", "*", ")",
            "9", "+/-", ".", "/", "="
    };
    JButton[] buttons = new JButton[20];
    private String previousButton = "";
    Stack<Double> stack = new Stack<Double>();
    Queue<String> opQueue = new ArrayDeque<String>();
    String mode = "basic";


    public double doMath(String op, double lastNum, double currentNum){ // Method resolves the operations entered
        if (op.equals("+"))
            return lastNum + currentNum;
        else if (op.equals("-"))
            return lastNum - currentNum;
        else if (op.equals("*"))
            return lastNum * currentNum;
        else if (op.equals("/"))
            return lastNum / currentNum;
        return 0.0;
    }

    public boolean isOperator(String s){
        return s.equals("+") || s.equals("-")
                || s.equals("*") || s.equals("/");
    }

    public double parseExpression(String expr) {
        return parse(expr, new int[]{0});
    }

    // Parses "advanced" mode expressions recursively
    // Assumes Parentheses are balanced - no error checking
    private double parse(String expr, int[] index) {

        Stack<Double> stack = new Stack<>();
        double num = 0;
        char op = '+';

        while (index[0] < expr.length()) {

            char c = expr.charAt(index[0]);

            // Make StringBuilder to parse double (working backwards)
            if (Character.isDigit(c) || c == '.') {

                StringBuilder sb = new StringBuilder();

                while (index[0] < expr.length() &&
                        (Character.isDigit(expr.charAt(index[0])) || expr.charAt(index[0]) == '.')) {

                    sb.append(expr.charAt(index[0]));
                    index[0]++;
                }

                num = Double.parseDouble(sb.toString());
                index[0]--;
            }

            // Call function again if open parentheses
            if (c == '(') {
                index[0]++;
                num = parse(expr, index);
            }

            // If operator or end of expression
            if ((!Character.isDigit(c) && c != '.') || index[0] == expr.length() - 1) {

                if (index[0] == expr.length() - 1 && Character.isDigit(c)) {
                    // include last digit
                }

                switch (op) {
                    case '+':
                        stack.push(num);
                        break;
                    case '-':
                        stack.push(-num);
                        break;
                    case '*':
                        stack.push(stack.pop() * num);
                        break;
                    case '/':
                        stack.push(stack.pop() / num);
                        break;
                }

                num = 0;
                op = c;
            }

            // End of parentheses
            if (c == ')') {
                break;
            }

            index[0]++;
        }

        double sum = 0;

        for (double n : stack) {
            sum += n;
        }

        return sum;
    }




    // Constructor
    public Calculator(){

        super("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Create Grid for Buttons
        JPanel gridWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JPanel bGrid = new JPanel(new GridLayout(4, 5, 2, 2));
        ActionHandler ah = new ActionHandler();

        int i = 0;
        for (String s : bLabels){
            buttons[i] = new JButton();
            buttons[i].setText(s);
            buttons[i].setPreferredSize(new Dimension(90, 80));
            bGrid.add(buttons[i]);
            buttons[i].addActionListener(ah);
            i++;
        }
        gridWrapper.add(bGrid);
        this.add(gridWrapper, BorderLayout.CENTER);

        // Make Top TextField
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        textField = new JTextField("0", 20);
        wrapper.add(getJTextField());
        this.add(wrapper, BorderLayout.NORTH);

        // Make This Last
        setSize(640, 480);
        setVisible(true);

    }

    private class ActionHandler implements ActionListener{

        @Override
        public void actionPerformed(ActionEvent e) {

            JButton source = (JButton) e.getSource();

            if (source.getText().equals("C")) {// Check if Button is Clear

                textField.setText("");
                while (!stack.isEmpty())
                    stack.pop();
                while (!opQueue.isEmpty())
                    opQueue.remove();
                mode = "basic";

            }

            else if (source.getText().equals("(")){

                if (mode.equals("basic"))
                    textField.setText("");
                mode = "advanced";
                textField.setText(textField.getText() + source.getText());
            }

            else if (source.getText().equals("=")){ // Check if Button is Equals

                if (mode.equals("basic")) {
                    double num = Double.parseDouble(textField.getText());
                    stack.push(num);
                }

                if (mode.equals("advanced")){
                    double result = parseExpression(textField.getText());
                    textField.setText(String.valueOf(result));
                    mode = "basic";
                    return;
                }

                if (stack.size() >= 2 && !opQueue.isEmpty()) {

                    double lastNum = stack.pop();
                    double firstNum = stack.pop();

                    String op = opQueue.remove();

                    double result = doMath(op, firstNum, lastNum);

                    textField.setText(String.valueOf(result));

                    stack.clear();
                    stack.push(result);
                }
            }

            else if (source.getText().equals("+/-")){
                double num = Double.parseDouble(textField.getText());
                num = num * -1;
                String str = String.valueOf(num);
                textField.setText(str);
            }

            else if (!isOperator(source.getText())) { // Check if button is a digit

                if (textField.getText().equals("0"))
                    textField.setText("");

                if (isOperator(previousButton) && mode.equals("basic"))
                    textField.setText("");

                textField.setText(textField.getText() + source.getText());
            }


            else if (isOperator(source.getText())) {

                if (mode.equals("basic")) {
                    double num = Double.parseDouble(textField.getText());
                    stack.push(num);
                }
                else {
                    textField.setText(textField.getText() + source.getText());
                }

                if (mode.equals("basic") && stack.size() >= 2 && !opQueue.isEmpty() && !isOperator(previousButton)) {

                    double lastNum = stack.pop();
                    double firstNum = stack.pop();

                    String op = opQueue.remove();

                    double result = doMath(op, firstNum, lastNum);

                    stack.push(result);
                    textField.setText(String.valueOf(result));
                }

                if (mode.equals("basic"))
                    opQueue.add(source.getText());

            }

                previousButton = source.getText();

            }

        }

        public static void main(String[] args){

        Calculator calc = new Calculator();

    }
    }




