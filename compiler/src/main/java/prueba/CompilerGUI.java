import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.io.StringReader;
import java.io.IOException;
import java_cup.runtime.Symbol;

public class CompilerGUI extends JFrame {
    private JTextArea inputArea;
    private JTextArea lexicalOutput;
    private JTextArea syntacticOutput;
    private JButton analyzeLexicalBtn;
    private JButton analyzeSyntacticBtn;
    private JButton clearBtn;
    
    // Componentes para personalización
    private JSpinner fontSizeSpinner;
    private JComboBox<String> colorCombo;
    private int currentFontSize = 12;
    private Color currentBgColor = new Color(240, 240, 240);

    public CompilerGUI() {
        setTitle("Z80 Compiler - Análisis Léxico y Sintáctico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 850);
        setLocationRelativeTo(null);
        
        setupUI();
    }

    private void setupUI() {
        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel de control (opciones de personalización)
        JPanel controlPanel = createControlPanel();
        mainPanel.add(controlPanel, BorderLayout.NORTH);

        // Panel central: izquierda (entrada) y derecha (resultados)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(520);
        splitPane.setResizeWeight(0.4);
        
        // Panel izquierdo: entrada + botones
        JPanel leftPanel = createLeftPanel();
        splitPane.setLeftComponent(leftPanel);
        
        // Panel derecho: resultados
        JPanel rightPanel = createRightPanel();
        splitPane.setRightComponent(rightPanel);
        
        mainPanel.add(splitPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Opciones de Visualización"));
        panel.setBackground(new Color(245, 245, 245));
        
        // Tamaño de fuente
        panel.add(new JLabel("Tamaño de fuente:"));
        fontSizeSpinner = new JSpinner(new SpinnerNumberModel(12, 8, 24, 1));
        fontSizeSpinner.addChangeListener(e -> updateFontSize());
        fontSizeSpinner.setPreferredSize(new Dimension(70, 25));
        panel.add(fontSizeSpinner);
        
        panel.add(new JLabel("  │  "));
        
        // Color de fondo
        panel.add(new JLabel("Color de fondo:"));
        colorCombo = new JComboBox<>(new String[]{
            "Blanco", "Gris Claro", "Azul Claro", 
            "Verde Claro", "Amarillo Claro", "Rosa Claro"
        });
        colorCombo.setSelectedIndex(1);
        colorCombo.addActionListener(e -> updateBackgroundColor());
        panel.add(colorCombo);
        
        return panel;
    }

    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Código Fuente Z80"));
        
        // Área de entrada
        inputArea = new JTextArea();
        inputArea.setFont(new Font("Courier New", Font.PLAIN, currentFontSize));
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setBackground(new Color(255, 255, 255));
        inputArea.setForeground(new Color(0, 0, 0));
        inputArea.setMargin(new Insets(5, 5, 5, 5));
        
        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        inputScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        panel.add(inputScroll, BorderLayout.CENTER);
        
        // Panel de botones debajo
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 8, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        analyzeLexicalBtn = new JButton("🔍 Análisis Léxico");
        analyzeLexicalBtn.setFont(new Font("Arial", Font.BOLD, 12));
        analyzeLexicalBtn.setBackground(new Color(70, 130, 180));
        analyzeLexicalBtn.setForeground(Color.WHITE);
        analyzeLexicalBtn.setFocusPainted(false);
        analyzeLexicalBtn.setBorderPainted(false);
        analyzeLexicalBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        analyzeLexicalBtn.addActionListener(e -> performLexicalAnalysis());
        
        analyzeSyntacticBtn = new JButton("✓ Análisis Sintáctico");
        analyzeSyntacticBtn.setFont(new Font("Arial", Font.BOLD, 12));
        analyzeSyntacticBtn.setBackground(new Color(34, 139, 34));
        analyzeSyntacticBtn.setForeground(Color.WHITE);
        analyzeSyntacticBtn.setFocusPainted(false);
        analyzeSyntacticBtn.setBorderPainted(false);
        analyzeSyntacticBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        analyzeSyntacticBtn.addActionListener(e -> performSyntacticAnalysis());
        
        clearBtn = new JButton("🗑️ Limpiar");
        clearBtn.setFont(new Font("Arial", Font.BOLD, 12));
        clearBtn.setBackground(new Color(220, 20, 60));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFocusPainted(false);
        clearBtn.setBorderPainted(false);
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> clearAll());
        
        buttonPanel.add(analyzeLexicalBtn);
        buttonPanel.add(analyzeSyntacticBtn);
        buttonPanel.add(clearBtn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        
        // Resultados léxicos
        JPanel lexicalPanel = new JPanel(new BorderLayout(5, 5));
        lexicalPanel.setBorder(BorderFactory.createTitledBorder("📊 Análisis Léxico (Tokens)"));
        lexicalOutput = new JTextArea();
        lexicalOutput.setFont(new Font("Courier New", Font.PLAIN, currentFontSize));
        lexicalOutput.setEditable(false);
        lexicalOutput.setBackground(currentBgColor);
        lexicalOutput.setForeground(new Color(0, 0, 0));
        lexicalOutput.setLineWrap(true);
        lexicalOutput.setWrapStyleWord(true);
        lexicalOutput.setMargin(new Insets(5, 5, 5, 5));
        JScrollPane lexicalScroll = new JScrollPane(lexicalOutput);
        lexicalScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        lexicalScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        lexicalPanel.add(lexicalScroll, BorderLayout.CENTER);
        
        // Resultados sintácticos
        JPanel syntacticPanel = new JPanel(new BorderLayout(5, 5));
        syntacticPanel.setBorder(BorderFactory.createTitledBorder("📋 Análisis Sintáctico"));
        syntacticOutput = new JTextArea();
        syntacticOutput.setFont(new Font("Courier New", Font.PLAIN, currentFontSize));
        syntacticOutput.setEditable(false);
        syntacticOutput.setBackground(currentBgColor);
        syntacticOutput.setForeground(new Color(0, 0, 0));
        syntacticOutput.setLineWrap(true);
        syntacticOutput.setWrapStyleWord(true);
        syntacticOutput.setMargin(new Insets(5, 5, 5, 5));
        JScrollPane syntacticScroll = new JScrollPane(syntacticOutput);
        syntacticScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        syntacticScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        syntacticPanel.add(syntacticScroll, BorderLayout.CENTER);
        
        panel.add(lexicalPanel);
        panel.add(syntacticPanel);
        return panel;
    }

    private void updateFontSize() {
        currentFontSize = (int) fontSizeSpinner.getValue();
        inputArea.setFont(new Font("Courier New", Font.PLAIN, currentFontSize));
        lexicalOutput.setFont(new Font("Courier New", Font.PLAIN, currentFontSize));
        syntacticOutput.setFont(new Font("Courier New", Font.PLAIN, currentFontSize));
    }

    private void updateBackgroundColor() {
        switch (colorCombo.getSelectedIndex()) {
            case 0: // Blanco
                currentBgColor = new Color(255, 255, 255);
                break;
            case 1: // Gris Claro
                currentBgColor = new Color(240, 240, 240);
                break;
            case 2: // Azul Claro
                currentBgColor = new Color(230, 245, 255);
                break;
            case 3: // Verde Claro
                currentBgColor = new Color(240, 255, 240);
                break;
            case 4: // Amarillo Claro
                currentBgColor = new Color(255, 255, 240);
                break;
            case 5: // Rosa Claro
                currentBgColor = new Color(255, 240, 245);
                break;
        }
        lexicalOutput.setBackground(currentBgColor);
        syntacticOutput.setBackground(currentBgColor);
    }

    private void performLexicalAnalysis() {
        String code = inputArea.getText();
        if (code.isEmpty()) {
            lexicalOutput.setText("Por favor ingresa código fuente.");
            return;
        }

        lexicalOutput.setText("");
        try {
            StringReader reader = new StringReader(code);
            LexerZ80 lexer = new LexerZ80(reader);
            StringBuilder result = new StringBuilder();
            result.append("TOKENS ENCONTRADOS:\n");
            result.append("===================\n\n");

            Symbol symbol;
            int tokenCount = 0;
            while ((symbol = lexer.next_token()).sym != sym.EOF) {
                String tokenName = getTokenName(symbol.sym);
                String tokenValue = symbol.value != null ? symbol.value.toString() : "";
                
                result.append(String.format("Token %d: %s", tokenCount + 1, tokenName));
                if (!tokenValue.isEmpty() && !tokenValue.equals(tokenName)) {
                    result.append(String.format(" = \"%s\"", tokenValue));
                }
                result.append(String.format(" (Línea: %d, Columna: %d)\n", symbol.left + 1, symbol.right + 1));
                tokenCount++;
            }

            result.append("\n===================\n");
            result.append(String.format("Total de tokens: %d\n", tokenCount));
            
            lexicalOutput.setText(result.toString());
        } catch (Exception e) {
            lexicalOutput.setText("ERROR en análisis léxico:\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void performSyntacticAnalysis() {
        String code = inputArea.getText();
        if (code.isEmpty()) {
            syntacticOutput.setText("Por favor ingresa código fuente.");
            return;
        }

        syntacticOutput.setText("");
        try {
            StringReader reader = new StringReader(code);
            LexerZ80 lexer = new LexerZ80(reader);
            ParserZ80 parser = new ParserZ80(lexer);

            Object result = parser.parse();
            
            if (result != null) {
                syntacticOutput.setText("✓ ANÁLISIS SINTÁCTICO EXITOSO\n\n");
                syntacticOutput.append("El código fuente es válido según la gramática Z80.\n");
                syntacticOutput.append("\nResultado del análisis: " + result.toString());
            } else {
                syntacticOutput.setText("✓ ANÁLISIS SINTÁCTICO COMPLETADO\n\n");
                syntacticOutput.append("El código fue procesado correctamente.");
            }
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            if (errorMsg == null) {
                errorMsg = e.getClass().getSimpleName();
            }
            
            syntacticOutput.setText("✗ ERROR DE SINTAXIS DETECTADO\n\n");
            syntacticOutput.append(errorMsg);
            
            if (e.getClass().getSimpleName().contains("SyntaxError")) {
                syntacticOutput.append("\n\nEl código contiene errores que impiden el análisis sintáctico.");
            }
        }
    }

    private void clearAll() {
        inputArea.setText("");
        lexicalOutput.setText("");
        syntacticOutput.setText("");
    }

    private String getTokenName(int symId) {
        try {
            java.lang.reflect.Field[] fields = sym.class.getDeclaredFields();
            for (java.lang.reflect.Field field : fields) {
                field.setAccessible(true);
                if (field.getInt(null) == symId) {
                    return field.getName();
                }
            }
        } catch (Exception e) {
            // Ignorar excepciones
        }
        return "TOKEN_" + symId;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CompilerGUI frame = new CompilerGUI();
            frame.setVisible(true);
        });
    }
}
