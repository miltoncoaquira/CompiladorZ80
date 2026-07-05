package prueba;
import ast.ProgramNode;
import lexer.LexerZ80;
import parser.ParserZ80;
import parser.sym;
import javax.swing.*;
import java.awt.*;
import java.io.StringReader;
import java_cup.runtime.Symbol;

public class CompilerGUI extends JFrame {
    private JTextArea inputArea;
    private JTextArea lexicalOutput;
    private JTextArea syntacticOutput;
    private JButton analyzeLexicalBtn;
    private JButton analyzeSyntacticBtn;
    private JButton clearBtn;
    private JLabel statusLabel;
    
    // Componentes para personalización
    private JSpinner fontSizeSpinner;
    private JComboBox<String> colorCombo;
    private int currentFontSize = 12;
    private Color currentBgColor = new Color(240, 240, 240);

    public CompilerGUI() {
        setTitle("Z80 - Análisis Léxico, Sintáctico y Semántico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1500, 900);
        setMinimumSize(new Dimension(1400,850));
        setLocationRelativeTo(null);
        UIManager.put(
                "ToolTip.font",
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12
                )
        );
        setupUI();
    }

    private void setupUI() {
        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(235,240,245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Panel de control (opciones de personalización)
        JPanel controlPanel = createControlPanel();
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(controlPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Panel central: izquierda (entrada) y derecha (resultados)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(520);
        splitPane.setResizeWeight(0.4);
        splitPane.setContinuousLayout(true);
        splitPane.setDividerSize(6);
        splitPane.setBorder(null);
        splitPane.setBackground(new Color(235,240,245));
        
        // Panel izquierdo: entrada + botones
        JPanel leftPanel = createLeftPanel();
        splitPane.setLeftComponent(leftPanel);
        
        // Panel derecho: resultados
        JPanel rightPanel = createRightPanel();
        splitPane.setRightComponent(rightPanel);
        
        mainPanel.add(splitPane, BorderLayout.CENTER);
        mainPanel.add(createStatusBar(), BorderLayout.SOUTH);
        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(41, 128, 185));
        panel.setBorder(BorderFactory.createEmptyBorder(18,20,18,20));
        JLabel titulo = new JLabel(
                "Z80 COMPILER IDE",
                SwingConstants.CENTER
        );
        titulo.setFont(new Font(
                "Segoe UI",
                Font.BOLD,
                28
        ));
        titulo.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel(
                "Análisis Léxico • Sintáctico • Semántico",
                SwingConstants.CENTER
        );
        subtitulo.setForeground(Color.WHITE);
        subtitulo.setFont(new Font(
                "Segoe UI",
                Font.PLAIN,
                15
        ));
        panel.add(titulo, BorderLayout.CENTER);
        panel.add(subtitulo, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createStatusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(52,73,94));
        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        6,
                        12,
                        6,
                        12
                )
        );
        statusLabel = new JLabel("🟢 Listo");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12
                )
        );
        JLabel version = new JLabel(
                "SnakeLang Compiler v1.0"
        );
        version.setForeground(Color.WHITE);
        version.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12
                )
        );
        panel.add(statusLabel, BorderLayout.WEST);
        panel.add(version, BorderLayout.EAST);
        return panel;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(190,200,215),
                    1
                ),
                BorderFactory.createTitledBorder(
                    BorderFactory.createEmptyBorder(),
                    "⚙ OPCIONES",
                    0,
                    0,
                    new Font("Segoe UI", Font.BOLD, 13),
                    new Color(52,73,94)
                )
            )
        );
        panel.setBackground(new Color(250,252,255));
        
        // Tamaño de fuente
        JLabel lblFuente = new JLabel("Tamaño de fuente:");
        lblFuente.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblFuente.setForeground(new Color(52,73,94));
        panel.add(lblFuente);
        fontSizeSpinner = new JSpinner(new SpinnerNumberModel(12, 8, 24, 1));
        fontSizeSpinner.addChangeListener(e -> updateFontSize());
        fontSizeSpinner.setPreferredSize(new Dimension(70, 25));
        panel.add(fontSizeSpinner);
        
        JLabel separador = new JLabel("│");
        separador.setFont(new Font("Segoe UI", Font.BOLD, 13));
        separador.setForeground(new Color(180,180,180));
        panel.add(separador);
        
        // Color de fondo
        JLabel lblColor = new JLabel("Color de fondo:");
        lblColor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblColor.setForeground(new Color(52,73,94));
        panel.add(lblColor);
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
        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(190,200,215),
                    1
                ),
                BorderFactory.createTitledBorder(
                    BorderFactory.createEmptyBorder(),
                    "📝 CÓDIGO FUENTE Z80",
                    0,
                    0,
                    new Font("Segoe UI", Font.BOLD, 13),
                    new Color(52,73,94)
                )
            )
        );
        
        // Área de entrada
        inputArea = new JTextArea();
        inputArea.setFont(new Font("Consolas", Font.PLAIN, currentFontSize));
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setBackground(new Color(255, 255, 255));
        inputArea.setForeground(new Color(44,62,80));
        inputArea.setCaretColor(new Color(52,73,94));
        inputArea.setSelectionColor(
        new Color(52,152,219)
        );
        inputArea.setSelectedTextColor(
                Color.WHITE
        );
        inputArea.setMargin(new Insets(10,10,10,10));
        
        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setBorder(BorderFactory.createEmptyBorder());
        inputScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        inputScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        panel.add(inputScroll, BorderLayout.CENTER);
        
        // Panel de botones debajo
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 8, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        analyzeLexicalBtn = new JButton("🔍 Lexico");
        analyzeLexicalBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        analyzeLexicalBtn.setBackground(new Color(52, 152, 219));
        analyzeLexicalBtn.setForeground(Color.WHITE);
        analyzeLexicalBtn.setFocusPainted(false);
        analyzeLexicalBtn.setOpaque(true);
        analyzeLexicalBtn.setContentAreaFilled(true);
        analyzeLexicalBtn.setBorderPainted(false);
        analyzeLexicalBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        analyzeLexicalBtn.addActionListener(e -> performLexicalAnalysis());
        
        analyzeSyntacticBtn = new JButton("🧠 Analizar");
        analyzeSyntacticBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        analyzeSyntacticBtn.setBackground(new Color(46, 204, 113));
        analyzeSyntacticBtn.setForeground(Color.WHITE);
        analyzeSyntacticBtn.setFocusPainted(false);
        analyzeLexicalBtn.setOpaque(true);
        analyzeLexicalBtn.setContentAreaFilled(true);
        analyzeSyntacticBtn.setBorderPainted(false);
        analyzeSyntacticBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        analyzeSyntacticBtn.addActionListener(e -> performSyntacticAnalysis());
        
        clearBtn = new JButton("🧹 Limpiar");
        clearBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        clearBtn.setBackground(new Color(231, 76, 60));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFocusPainted(false);
        analyzeLexicalBtn.setOpaque(true);
        analyzeLexicalBtn.setContentAreaFilled(true);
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
        lexicalPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(190,200,215),
                    1
                ),
                BorderFactory.createTitledBorder(
                    BorderFactory.createEmptyBorder(),
                    "📑 TOKENS GENERADOS",
                    0,
                    0,
                    new Font("Segoe UI", Font.BOLD, 13),
                    new Color(41,128,185)
                )
            )
        );
        lexicalOutput = new JTextArea();
        lexicalOutput.setFont(new Font("Consolas", Font.PLAIN, currentFontSize));
        lexicalOutput.setEditable(false);
        lexicalOutput.setBackground(currentBgColor);
        lexicalOutput.setForeground(new Color(44,62,80));
        lexicalOutput.setCaretColor(new Color(52,73,94));
        lexicalOutput.setLineWrap(true);
        lexicalOutput.setWrapStyleWord(true);
        lexicalOutput.setMargin(new Insets(10,10,10,10));
        JScrollPane lexicalScroll = new JScrollPane(lexicalOutput);
        lexicalScroll.setBorder(BorderFactory.createEmptyBorder());
        lexicalScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        lexicalScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        lexicalPanel.add(lexicalScroll, BorderLayout.CENTER);
        
        // Resultados sintácticos
        JPanel syntacticPanel = new JPanel(new BorderLayout(5, 5));
        syntacticPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(190,200,215),
                    1
                ),
                BorderFactory.createTitledBorder(
                    BorderFactory.createEmptyBorder(),
                    "🖥 RESULTADOS DEL COMPILADOR",
                    0,
                    0,
                    new Font("Segoe UI", Font.BOLD, 13),
                    new Color(39,174,96)
                )
            )
        );
        syntacticOutput = new JTextArea();
        syntacticOutput.setFont(new Font("Consolas", Font.PLAIN, currentFontSize));
        syntacticOutput.setEditable(false);
        syntacticOutput.setBackground(currentBgColor);
        syntacticOutput.setForeground(new Color(44,62,80));
        syntacticOutput.setCaretColor(new Color(52,73,94));
        syntacticOutput.setLineWrap(true);
        syntacticOutput.setWrapStyleWord(true);
        syntacticOutput.setMargin(new Insets(10,10,10,10));
        JScrollPane syntacticScroll = new JScrollPane(syntacticOutput);
        syntacticScroll.setBorder(BorderFactory.createEmptyBorder());
        syntacticScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        syntacticScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        syntacticPanel.add(syntacticScroll, BorderLayout.CENTER);
        
        panel.add(lexicalPanel);
        panel.add(syntacticPanel);
        return panel;
    }

    private void updateFontSize() {
        currentFontSize = (int) fontSizeSpinner.getValue();
        inputArea.setFont(new Font("Consolas", Font.PLAIN, currentFontSize));
        lexicalOutput.setFont(new Font("Consolas", Font.PLAIN, currentFontSize));
        syntacticOutput.setFont(new Font("Consolas", Font.PLAIN, currentFontSize));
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
        statusLabel.setText("🔍 Análisis Léxico completado");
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
            
            lexicalOutput.setForeground(new Color(44,62,80));
            lexicalOutput.setText(result.toString());
        } catch (Exception e) {
            mostrarError(
                    lexicalOutput,
                    "ERROR EN EL ANÁLISIS LÉXICO\n\n"
                            + e.getMessage()
            );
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

            ProgramNode result = parser.parseProgram();

            statusLabel.setText("🧠 Análisis Sintáctico completado");

            String reporte =
                parser.getSemantico()
                    .generarReporteSemantico();
            
            if (result != null) {
                mostrarExito(
                        syntacticOutput,
                        "ANÁLISIS SINTÁCTICO EXITOSO\n\n"
                );
                syntacticOutput.append("El código fuente es válido según la gramática Z80.\n");
                syntacticOutput.append("\nResultado del análisis: " + result.toString());
                syntacticOutput.append("\n\n");
                syntacticOutput.append(reporte);
            } else {
                mostrarExito(
                        syntacticOutput,
                        "ANÁLISIS COMPLETADO\n\n"
                );
                syntacticOutput.append("El código fue procesado correctamente.");
            }
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            if (errorMsg == null) {
                errorMsg = e.getClass().getSimpleName();
            }
            
            mostrarError(
                    syntacticOutput,
                    "ERROR DE SINTAXIS DETECTADO\n\n"
            );
            syntacticOutput.append(errorMsg);
            
            if (e.getClass().getSimpleName().contains("SyntaxError")) {
                syntacticOutput.append("\n\nEl código contiene errores que impiden el análisis sintáctico.");
            }
        }
    }

    private void clearAll() {
        statusLabel.setText("🧹 Editor limpiado");
        inputArea.setText("");
        lexicalOutput.setText("");
        syntacticOutput.setText("");
        lexicalOutput.setForeground(new Color(44,62,80));
        syntacticOutput.setForeground(new Color(44,62,80));
    }

    private void mostrarExito(JTextArea area, String mensaje){
        area.setForeground(new Color(39,174,96));   // Verde
        area.setText("✓ " + mensaje);

    }

    private void mostrarError(JTextArea area, String mensaje){
        area.setForeground(new Color(192,57,43));   // Rojo
        area.setText("✗ " + mensaje);
    }

    private void mostrarInformacion(JTextArea area, String mensaje){
        area.setForeground(new Color(44,62,80));    // Azul oscuro
        area.setText(mensaje);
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
            statusLabel.setText("❌ Se encontraron errores");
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
