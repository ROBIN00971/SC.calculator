import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Main class for the Scientific Calculator GUI
 * Handles the user interface and button interactions
 */
public class ScientificCalculator extends JFrame implements ActionListener {
    private JTextField display;
    private CalculatorEngine engine;
    private StringBuilder currentInput;
    private boolean isResultShown;
    
    // Button arrays for organized layout
    private String[] scientificButtons = {
        "sin", "cos", "tan", "log", "ln",
        "√", "x²", "x^", "1/x", "π",
        "e", "!", "mod", "(", ")"
    };
    
    private String[] basicButtons = {
        "C", "CE", "⌫", "±",
        "7", "8", "9", "/",
        "4", "5", "6", "*",
        "1", "2", "3", "-",
        "0", ".", "=", "+",
        "M+", "M-", "MR", "MC"
    };
    
    public ScientificCalculator() {
        engine = new CalculatorEngine();
        currentInput = new StringBuilder();
        isResultShown = false;
        
        initializeGUI();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Scientific Calculator");
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }
    
    private void initializeGUI() {
        setLayout(new BorderLayout());
        
        // Create display panel
        createDisplay();
        
        // Create button panels
        createButtonPanels();
        
        // Apply modern styling
        applyModernStyling();
    }
    
    private void createDisplay() {
        display = new JTextField("0");
        display.setFont(new Font("Arial", Font.BOLD, 24));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        display.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLoweredBevelBorder(),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        display.setPreferredSize(new Dimension(400, 60));
        
        add(display, BorderLayout.NORTH);
    }
    
    private void createButtonPanels() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Scientific functions panel
        JPanel scientificPanel = new JPanel(new GridLayout(3, 5, 5, 5));
        scientificPanel.setBorder(BorderFactory.createTitledBorder("Scientific Functions"));
        
        for (String text : scientificButtons) {
            JButton button = createStyledButton(text);
            button.setBackground(new Color(230, 240, 250));
            scientificPanel.add(button);
        }
        
        // Basic operations panel
        JPanel basicPanel = new JPanel(new GridLayout(6, 4, 5, 5));
        basicPanel.setBorder(BorderFactory.createTitledBorder("Basic Operations"));
        
        for (String text : basicButtons) {
            JButton button = createStyledButton(text);
            if (text.matches("[0-9.]")) {
                button.setBackground(new Color(250, 250, 250));
            } else if (text.equals("=")) {
                button.setBackground(new Color(100, 150, 255));
                button.setForeground(Color.WHITE);
                button.setFont(button.getFont().deriveFont(Font.BOLD, 16f));
            } else if (text.startsWith("M")) {
                button.setBackground(new Color(200, 220, 240));
            } else {
                button.setBackground(new Color(240, 240, 240));
            }
            basicPanel.add(button);
        }
        
        mainPanel.add(scientificPanel, BorderLayout.NORTH);
        mainPanel.add(basicPanel, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setPreferredSize(new Dimension(70, 40));
        button.addActionListener(this);
        
        // Add hover effects
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBorder(BorderFactory.createLoweredBevelBorder());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBorder(BorderFactory.createRaisedBevelBorder());
            }
        });
        
        return button;
    }
    
    private void applyModernStyling() {
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        getContentPane().setBackground(new Color(245, 245, 245));
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        
        try {
            handleButtonClick(command);
        } catch (Exception ex) {
            display.setText("Error");
            currentInput.setLength(0);
        }
    }
    
    private void handleButtonClick(String command) {
        if (isResultShown && !isOperator(command) && !command.equals("=") && 
            !command.equals("C") && !command.equals("CE") && !command.startsWith("M")) {
            currentInput.setLength(0);
            isResultShown = false;
        }
        
        switch (command) {
            case "C":
                currentInput.setLength(0);
                display.setText("0");
                engine.clear();
                isResultShown = false;
                break;
                
            case "CE":
                display.setText("0");
                break;
                
            case "⌫":
                if (currentInput.length() > 0) {
                    currentInput.deleteCharAt(currentInput.length() - 1);
                    display.setText(currentInput.length() == 0 ? "0" : currentInput.toString());
                }
                break;
                
            case "=":
                if (currentInput.length() > 0) {
                    double result = engine.evaluate(currentInput.toString());
                    display.setText(formatResult(result));
                    currentInput.setLength(0);
                    currentInput.append(result);
                    isResultShown = true;
                }
                break;
                
            case "±":
                if (currentInput.length() > 0) {
                    double value = Double.parseDouble(display.getText());
                    value = -value;
                    display.setText(formatResult(value));
                    currentInput.setLength(0);
                    currentInput.append(value);
                }
                break;
                
            case "π":
                appendValue(String.valueOf(Math.PI));
                break;
                
            case "e":
                appendValue(String.valueOf(Math.E));
                break;
            
            // Handle memory functions
            case "M+":
                if (currentInput.length() > 0) {
                    double value = Double.parseDouble(currentInput.toString());
                    engine.memoryAdd(value);
                    display.setText("M+");
                    isResultShown = true;
                }
                break;
                
            case "M-":
                if (currentInput.length() > 0) {
                    double value = Double.parseDouble(currentInput.toString());
                    engine.memorySubtract(value);
                    display.setText("M-");
                    isResultShown = true;
                }
                break;
                
            case "MR":
                double memoryValue = engine.getMemory();
                display.setText(formatResult(memoryValue));
                currentInput.setLength(0);
                currentInput.append(memoryValue);
                isResultShown = true;
                break;
                
            case "MC":
                engine.memoryClear();
                display.setText("0");
                break;
                
            default:
                if (isScientificFunction(command)) {
                    handleScientificFunction(command);
                } else {
                    appendValue(command);
                }
                break;
        }
    }
    
    private void handleScientificFunction(String function) {
        if (currentInput.length() > 0 || !display.getText().equals("0")) {
            double value = currentInput.length() > 0 ? 
                Double.parseDouble(currentInput.toString()) : 
                Double.parseDouble(display.getText());
            
            double result = engine.applyFunction(function, value);
            display.setText(formatResult(result));
            currentInput.setLength(0);
            currentInput.append(result);
            isResultShown = true;
        }
    }
    
    private void appendValue(String value) {
        if (display.getText().equals("0") && !value.equals(".")) {
            currentInput.setLength(0);
        }
        
        currentInput.append(value);
        display.setText(currentInput.toString());
        isResultShown = false;
    }
    
    private boolean isOperator(String command) {
        return command.matches("[+\\-*/()]") || command.equals("mod") || command.equals("x^");
    }
    
    private boolean isScientificFunction(String command) {
        return command.matches("sin|cos|tan|log|ln|√|x²|1/x|!");
    }
    
    private String formatResult(double result) {
        if (result == (long) result) {
            return String.valueOf((long) result);
        } else {
            return String.format("%.10g", result);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ScientificCalculator().setVisible(true);
        });
    }
}