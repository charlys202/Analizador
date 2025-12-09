package codigo;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.text.Element;

public class FrmPrincipal extends JFrame {

    // componentes (se mantienen nombres para no tocar la interfaz)
    private JTextArea txtResultado, txtAnalizarLex, txtAnalizarSin;
    private JButton btnAnalizarLex, btnAnalizarSin, btnArchivo, btnLimpiarLex, btnLimpiarSin;
    // mantenemos la referencia (se pidió quitar el botón), pero NO se crea ni se añade
    private JButton btnGenerarMASM;
    private JScrollPane jScrollPane1, jScrollPane2, jScrollPane3;
    private JPanel jPanel1, jPanel2;
    private JMenuBar menuBar;
    private JMenu menuArchivo, menuOpciones;
    private JMenuItem menuItemAbrir, menuItemGuardar, menuItemEjecutar, menuItemGenerarMASM, menuItemSalir;
    private JCheckBoxMenuItem menuItemAutoGenerarASM;
    private File archivoActual = null;
    private boolean autoGenerarASM = true;

    public FrmPrincipal() {
        initComponents();
        this.setLocationRelativeTo(null);
        Font consolas = new Font("Consolas", Font.PLAIN, 14);
        txtResultado.setFont(consolas);
        txtAnalizarLex.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtAnalizarSin.setFont(new Font("Consolas", Font.PLAIN, 12));
        addLineNumbers();
    }

    // ---------- NUMERACIÓN DE LÍNEAS ----------
    private void addLineNumbers() {
        final JTextArea lines = new JTextArea();
        lines.setBackground(new Color(230, 230, 230));
        lines.setEditable(false);
        lines.setFont(new Font("Consolas", Font.PLAIN, 14));
        lines.setBorder(null);

        final Runnable actualizarNumeros = new Runnable() {
            @Override
            public void run() {
                javax.swing.text.Document doc = txtResultado.getDocument();
                Element root = doc.getDefaultRootElement();
                int lineCount = root.getElementCount();
                StringBuilder sb = new StringBuilder();
                for (int i = 1; i <= lineCount; i++) {
                    sb.append(i).append("\n");
                }
                lines.setText(sb.toString());
            }
        };

        actualizarNumeros.run();

        txtResultado.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarNumeros.run(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarNumeros.run(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarNumeros.run(); }
        });

        jScrollPane1.setRowHeaderView(lines);
    }

    // ---------- ANALISIS LÉXICO ----------
    private void analizarLexico() {
        String codigo = txtResultado.getText();
        StringBuilder resultado = new StringBuilder();

        Map<String, String> patrones = new LinkedHashMap<String, String>();
        patrones.put("//.*", "Comentario linea");
        patrones.put("/\\*[\\s\\S]*?\\*/", "Comentario bloque");
        patrones.put("\"([^\"\\\\]|\\\\.)*\"", "Cadena");
        patrones.put("'.'", "Carácter");
        patrones.put("\\b(int|float|double|char|boolean|String|void)\\b", "Tipo de dato");
        patrones.put("\\b(if|else|while|for|do|return|break|continue)\\b", "Palabra reservada");
        patrones.put("\\bmain\\b", "Reservada main");
        patrones.put("\\b(public|private|protected|static|class|new)\\b", "Modificador");
        patrones.put("\\b(true|false)\\b", "Booleano");
        patrones.put("\\d+\\.\\d+[fF]?","Número decimal");
        patrones.put("\\d+","Número entero");
        patrones.put("==|!=|<=|>=|<|>","Operador relacional");
        patrones.put("&&|\\|\\|","Operador lógico");
        patrones.put("\\+\\+|--","Operador incremento");
        patrones.put("\\+=|-=|\\*=|/=|%=","Operador asignación compuesto");
        patrones.put("\\+|-|\\*|/|%","Operador aritmético");
        patrones.put("=","Asignación");
        patrones.put("\\(|\\)|\\{|\\}|;|,","Delimitador");
        patrones.put("\\b[a-zA-Z_][a-zA-Z0-9_]*\\b","Identificador");

        String[] lineas = codigo.split("\\n", -1);
        resultado.append("═══════════════════════════════════════════════\n");
        resultado.append("           ANÁLISIS LÉXICO\n");
        resultado.append("═══════════════════════════════════════════════\n\n");

        for (int numLinea = 0; numLinea < lineas.length; numLinea++) {
            String lineaOriginal = lineas[numLinea];
            String linea = lineaOriginal;
            if (linea.trim().isEmpty()) continue;

            resultado.append("LÍNEA ").append(numLinea + 1).append(":\n");

            while (!linea.isEmpty()) {
                boolean encontrado = false;

                Matcher espacio = Pattern.compile("^\\s+").matcher(linea);
                if (espacio.find()) {
                    linea = linea.substring(espacio.end());
                    if (linea.isEmpty()) break;
                }

                for (Map.Entry<String, String> entry : patrones.entrySet()) {
                    Pattern p = Pattern.compile("^(" + entry.getKey() + ")");
                    Matcher m = p.matcher(linea);
                    if (m.find()) {
                        String token = m.group(1);
                        resultado.append("  → <").append(entry.getValue()).append(">\t").append(token).append("\n");
                        linea = linea.substring(m.end());
                        encontrado = true;
                        break;
                    }
                }

                if (!encontrado) {
                    char c = linea.charAt(0);
                    if (Character.isWhitespace(c)) {
                        linea = linea.substring(1);
                        continue;
                    }
                    resultado.append("  → <Símbolo no definido>\t").append(c).append("\n");
                    linea = linea.substring(1);
                }
            }
            resultado.append("\n");
        }

        txtAnalizarLex.setText(resultado.toString());
    }

    // ---------- ABRIR ARCHIVO ----------
    private void menuItemAbrirActionPerformed(java.awt.event.ActionEvent evt) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos Java (*.java)", "java"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            archivoActual = chooser.getSelectedFile();
            try {
                byte[] bytes = Files.readAllBytes(archivoActual.toPath());
                txtResultado.setText(new String(bytes, StandardCharsets.UTF_8));
                setTitle("Analizador Léxico y Sintáctico - " + archivoActual.getName());
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error al abrir: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ---------- GUARDAR: ahora genera .java + .asm + .bat automáticamente ----------
    private void menuItemGuardarActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            if (archivoActual == null) {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos Java (*.java)", "java"));

                if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    archivoActual = chooser.getSelectedFile();
                    if (!archivoActual.getName().toLowerCase().endsWith(".java")) {
                        archivoActual = new File(archivoActual.getAbsolutePath() + ".java");
                    }
                } else {
                    return;
                }
            }

            // Guardar archivo .java usando UTF-8
            Files.write(archivoActual.toPath(), txtResultado.getText().getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            // Generar automáticamente .asm y .bat si está habilitado
            String codigo = txtResultado.getText().trim();
            if (autoGenerarASM && !codigo.isEmpty()) {
                try {
                    String nombreBase = obtenerNombreBase(archivoActual.getAbsolutePath());
                    String nombreASM = nombreBase + ".asm";
                    String nombreBAT = nombreBase + ".bat";

                    // Generar .asm con tu GeneradorMASM
                    GeneradorMASM generador = new GeneradorMASM(codigo);
                    generador.guardarArchivo(nombreASM); // escribe nombreASM en ruta absoluta (nombreBase.asm)

                    // Generar .bat con tu generadorBAT (usa nombre del archivo asm, la clase espera nombre.asm)
                    // el generadorBAT.genera generador.guardarArchivor() recibe la ruta de salida del .bat
                    try {
                        generadorBAT batGen = new generadorBAT(new File(nombreASM).getName());
                        batGen.generar(nombreBAT); // escribe el .bat en la ruta solicitada
                    } catch (IOException | RuntimeException bex) {
                        // fallback: si la clase generadorBAT no existe o falla, escribir un .bat básico
                        crearFallbackBat(nombreASM, nombreBAT);
                    }

                    JOptionPane.showMessageDialog(this,
                            "✓ Archivo Java guardado: " + archivoActual.getName() + "\n" +
                                    "✓ Archivo MASM generado: " + new File(nombreASM).getName() + "\n" +
                                    "✓ Script BAT generado: " + new File(nombreBAT).getName(),
                            "Archivos guardados", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this,
                            "✓ Archivo Java guardado\n⚠ Error al generar archivos: " + ex.getMessage(),
                            "Guardado parcial", JOptionPane.WARNING_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Archivo guardado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }

            setTitle("Analizador Léxico y Sintáctico - " + archivoActual.getName());
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- NOMBRE BASE ----------
    private String obtenerNombreBase(String rutaConExt) {
        if (rutaConExt == null) return "programa";
        if (rutaConExt.toLowerCase().endsWith(".java")) {
            return rutaConExt.substring(0, rutaConExt.length() - 5);
        }
        int dot = rutaConExt.lastIndexOf('.');
        return dot > 0 ? rutaConExt.substring(0, dot) : rutaConExt;
    }

    // ---------- FALLBACK .BAT (por si falla generadorBAT) ----------
    private void crearFallbackBat(String nombreASM, String rutaSalidaBat) throws IOException {
        String nombreBase = new File(nombreASM).getName().replace(".asm", "");
        StringBuilder bat = new StringBuilder();
        bat.append("@echo off\r\n");
        bat.append("echo Compilando ").append(nombreASM).append("\r\n");
        bat.append("if not exist \"C:\\masm32\\bin\\ml.exe\" (\r\n");
        bat.append("  echo ERROR: MASM32 no instalado en C:\\masm32\\\r\n");
        bat.append("  pause\r\n");
        bat.append("  exit /b\r\n");
        bat.append(")\r\n");
        bat.append("\"C:\\masm32\\bin\\ml.exe\" /c /coff /Cp \"").append(new File(nombreASM).getName()).append("\"\r\n");
        bat.append("\"C:\\masm32\\bin\\link.exe\" /SUBSYSTEM:CONSOLE \"").append(nombreBase).append(".obj\" /LIBPATH:\"C:\\masm32\\lib\" kernel32.lib masm32.lib msvcrt.lib\r\n");
        bat.append("if exist \"").append(nombreBase).append(".obj\" del \"").append(nombreBase).append(".obj\"\r\n");
        bat.append("echo Compilación finalizada.\r\n");
        bat.append("pause\r\n");
        Files.write(Paths.get(rutaSalidaBat), bat.toString().getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    // ---------- EJECUTAR ANALISIS (MENÚ) ----------
    private void menuItemEjecutarActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            analizarLexico();
            btnAnalizarSinActionPerformed(evt);
            JOptionPane.showMessageDialog(this, "Análisis completado", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void menuItemSalirActionPerformed(java.awt.event.ActionEvent evt) {
        if (JOptionPane.showConfirmDialog(this, "¿Desea salir?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // ---------- ANALISIS SINTÁCTICO ----------
    private void btnAnalizarSinActionPerformed(java.awt.event.ActionEvent evt) {
        String ST = txtResultado.getText().trim();
        if (ST.isEmpty()) {
            txtAnalizarSin.setForeground(Color.RED);
            txtAnalizarSin.setText("⚠ No se ingresó código para analizar.");
            return;
        }

        Map<String, String> tipos = new HashMap<String, String>();
        Map<String, Integer> lineasDeclaracion = new HashMap<String, Integer>();
        Set<String> usadas = new HashSet<String>();
        java.util.List<String> errores = new java.util.ArrayList<String>();

        Pattern pDeclaracion = Pattern.compile("\\b(int|float|double|char|boolean|String)\\s+([a-zA-Z_][a-zA-Z0-9_]*)\\s*(=\\s*([^;]+))?;?");
        Pattern pAsignacion = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\s*=\\s*([^;]+);?");
        Pattern pUso = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\b");

        String[] lineas = ST.split("\\R");
        Set<String> palabrasReservadas = new HashSet<String>(Arrays.asList(
                "int", "float", "double", "char", "boolean", "String", "if", "else", "for", "while",
                "do", "main", "print", "System", "out", "println", "return", "void", "public",
                "private", "protected", "static", "class", "new"
        ));

        int numLinea = 1;

        for (String linea : lineas) {
            String lineaTrim = linea.trim();
            if (lineaTrim.isEmpty() || lineaTrim.startsWith("//") || lineaTrim.startsWith("/*") || lineaTrim.startsWith("*")) {
                numLinea++;
                continue;
            }

            Matcher mDeclaracion = pDeclaracion.matcher(linea);
            if (mDeclaracion.find()) {
                String tipo = mDeclaracion.group(1);
                String var = mDeclaracion.group(2);
                String valor = mDeclaracion.group(4);

                if (tipos.containsKey(var)) {
                    errores.add("❌ ERROR línea " + numLinea + ": Variable `" + var + "` ya declarada en línea " + lineasDeclaracion.get(var));
                } else {
                    tipos.put(var, tipo);
                    lineasDeclaracion.put(var, numLinea);
                }

                if (valor != null) {
                    valor = valor.trim();
                    if (valor.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                        if (!tipos.containsKey(valor) && !palabrasReservadas.contains(valor)) {
                            errores.add("❌ ERROR línea " + numLinea + ": Variable `" + valor + "` no declarada");
                        } else if (tipos.containsKey(valor)) {
                            if (!esTipoCompatible(tipo, tipos.get(valor))) {
                                errores.add("❌ ERROR DE TIPO línea " + numLinea + ": No se puede asignar `" + tipos.get(valor) + "` a `" + tipo + "`");
                            }
                            usadas.add(valor);
                        }
                    } else {
                        String tipoValor = deducirTipoValor(valor);
                        if (!esTipoCompatible(tipo, tipoValor)) {
                            errores.add("❌ ERROR DE TIPO línea " + numLinea + ": No se puede asignar `" + tipoValor + "` a `" + tipo + "`");
                        }
                    }
                }

                if (!lineaTrim.endsWith(";")) {
                    errores.add("❌ ERROR SINTAXIS línea " + numLinea + ": Falta punto y coma");
                }
            } else if (pAsignacion.matcher(lineaTrim).matches()) {
                Matcher mAsig = pAsignacion.matcher(lineaTrim);
                if (mAsig.find()) {
                    String var = mAsig.group(1);
                    String valor = mAsig.group(2).trim();

                    if (palabrasReservadas.contains(var)) {
                        errores.add("❌ ERROR línea " + numLinea + ": `" + var + "` es palabra reservada");
                        numLinea++;
                        continue;
                    }

                    if (!tipos.containsKey(var)) {
                        errores.add("❌ ERROR línea " + numLinea + ": Variable `" + var + "` no declarada");
                    } else {
                        usadas.add(var);
                        String tipoVar = tipos.get(var);

                        if (valor.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                            if (!tipos.containsKey(valor) && !palabrasReservadas.contains(valor)) {
                                errores.add("❌ ERROR línea " + numLinea + ": Variable `" + valor + "` no declarada");
                            } else if (tipos.containsKey(valor)) {
                                if (!esTipoCompatible(tipoVar, tipos.get(valor))) {
                                    errores.add("❌ ERROR DE TIPO línea " + numLinea + ": Incompatible `" + tipos.get(valor) + "` con `" + tipoVar + "`");
                                }
                                usadas.add(valor);
                            }
                        } else {
                            String tipoValor = deducirTipoValor(valor);
                            if (!esTipoCompatible(tipoVar, tipoValor)) {
                                errores.add("❌ ERROR DE TIPO línea " + numLinea + ": Incompatible `" + tipoValor + "` con `" + tipoVar + "`");
                            }
                        }
                    }

                    if (!lineaTrim.endsWith(";")) {
                        errores.add("❌ ERROR SINTAXIS línea " + numLinea + ": Falta punto y coma");
                    }
                }
            }
            numLinea++;
        }

        // detectar variables usadas
        numLinea = 1;
        for (String linea : lineas) {
            if (linea.trim().isEmpty() || linea.trim().startsWith("//")) {
                numLinea++;
                continue;
            }
            Matcher mUso = pUso.matcher(linea);
            while (mUso.find()) {
                String var = mUso.group(1);
                if (!palabrasReservadas.contains(var) && tipos.containsKey(var)) {
                    usadas.add(var);
                }
            }
            numLinea++;
        }

        Set<String> noUsadas = new HashSet<String>(tipos.keySet());
        noUsadas.removeAll(usadas);

        StringBuilder mensaje = new StringBuilder("📘 ANÁLISIS SINTÁCTICO\n\n");

        if (!errores.isEmpty()) {
            mensaje.append("═══════════════════════════════════════════════\n");
            mensaje.append("🔴 ERRORES DETECTADOS:\n");
            mensaje.append("═══════════════════════════════════════════════\n\n");
            for (String error : errores) {
                mensaje.append(error).append("\n\n");
            }
        }

        if (!noUsadas.isEmpty()) {
            mensaje.append("═══════════════════════════════════════════════\n");
            mensaje.append("⚠ VARIABLES NO USADAS:\n");
            mensaje.append("═══════════════════════════════════════════════\n");
            for (String var : noUsadas) {
                mensaje.append(" → `").append(var).append("` (").append(tipos.get(var)).append(") línea ").append(lineasDeclaracion.get(var)).append("\n");
            }
        }

        if (errores.isEmpty() && noUsadas.isEmpty()) {
            mensaje.append("═══════════════════════════════════════════════\n");
            mensaje.append("✅ SIN ERRORES\n");
            mensaje.append("═══════════════════════════════════════════════\n");
            mensaje.append("\n✓ Código correcto\n");
        }

        txtAnalizarSin.setForeground(errores.isEmpty() ? Color.BLUE : Color.RED);
        txtAnalizarSin.setText(mensaje.toString());
    }

    private String deducirTipoValor(String valor) {
        valor = valor.trim();
        if (valor.matches("\"([^\"\\\\]|\\\\.)*\"")) return "String";
        if (valor.matches("'.'")) return "char";
        if (valor.equalsIgnoreCase("true") || valor.equalsIgnoreCase("false")) return "boolean";
        if (valor.matches("-?\\d+\\.\\d+[fF]?")) return valor.endsWith("f") || valor.endsWith("F") ? "float" : "double";
        if (valor.matches("-?\\d+")) return "int";
        if (valor.matches(".*[+\\-*/].*")) return valor.contains(".") ? "double" : "int";
        if (valor.matches("[a-zA-Z_][a-zA-Z0-9_]*")) return "identificador";
        return "String";
    }

    private boolean esTipoCompatible(String tipoVar, String tipoValor) {
        if (tipoVar.equals(tipoValor)) return true;
        if (tipoVar.equals("double") && (tipoValor.equals("int") || tipoValor.equals("float"))) return true;
        if (tipoVar.equals("float") && tipoValor.equals("int")) return true;
        return false;
    }

    // ---------- GENERACIÓN MANUAL DE MASM (método reutilizable por menú) ----------
    // (lo dejamos: si el usuario usa el menú Generar MASM lo ejecuta)
    private void btnGenerarMASMActionPerformed(java.awt.event.ActionEvent evt) {
        String codigo = txtResultado.getText().trim();

        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay código para convertir", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnAnalizarSinActionPerformed(evt);

        if (txtAnalizarSin.getText().contains("❌ ERROR")) {
            if (JOptionPane.showConfirmDialog(this, "Hay errores. ¿Generar MASM de todas formas?",
                    "Errores detectados", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            GeneradorMASM generador = new GeneradorMASM(codigo);
            String codigoMASM = generador.generar();

            JFileChooser chooser = new JFileChooser();
            String nombreBase = archivoActual != null ? archivoActual.getName().replace(".java", "") : "programa";
            chooser.setSelectedFile(new File(nombreBase + ".asm"));
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos MASM (*.asm)", "asm"));

            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File archivoASM = chooser.getSelectedFile();
                if (!archivoASM.getName().toLowerCase().endsWith(".asm")) {
                    archivoASM = new File(archivoASM.getAbsolutePath() + ".asm");
                }
 
                generador.guardarArchivo(archivoASM.getAbsolutePath());
                mostrarVistaPrevia(codigoMASM, archivoASM);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al generar MASM:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void menuItemGenerarMASMActionPerformed(java.awt.event.ActionEvent evt) {
        // reusa la misma lógica que el método anterior (si alguien usa el item de menú)
        btnGenerarMASMActionPerformed(evt);
    }

    // ---------- VISTA PREVIA ----------
    private void mostrarVistaPrevia(String codigoMASM, File archivo) {
        JDialog dialogo = new JDialog(this, "Vista Previa - " + archivo.getName(), true);
        dialogo.setSize(800, 600);
        dialogo.setLocationRelativeTo(this);

        JTextArea txtVista = new JTextArea(codigoMASM);
        txtVista.setEditable(false);
        txtVista.setFont(new Font("Consolas", Font.PLAIN, 12));

        JPanel panelBotones = new JPanel();
        JButton btnCerrar = new JButton("Cerrar");
        JButton btnAbrir = new JButton("Abrir carpeta");
        JButton btnCompilar = new JButton("Instrucciones");

        btnCerrar.addActionListener(e -> dialogo.dispose());
        btnAbrir.addActionListener(e -> {
            try {
                Desktop.getDesktop().open(archivo.getParentFile());
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialogo, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnCompilar.addActionListener(e -> mostrarInstruccionesCompilacion());

        panelBotones.add(btnAbrir);
        panelBotones.add(btnCompilar);
        panelBotones.add(btnCerrar);

        JLabel lblMensaje = new JLabel("✓ Archivo generado: " + archivo.getAbsolutePath());
        lblMensaje.setForeground(new Color(0, 128, 0));
        lblMensaje.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        dialogo.setLayout(new BorderLayout());
        dialogo.add(lblMensaje, BorderLayout.NORTH);
        dialogo.add(new JScrollPane(txtVista), BorderLayout.CENTER);
        dialogo.add(panelBotones, BorderLayout.SOUTH);
        dialogo.setVisible(true);
    }

    private void mostrarInstruccionesCompilacion() {
        String instrucciones =
                "═══════════════════════════════════════════════\n" +
                        "COMPILAR ARCHIVO MASM\n" +
                        "═══════════════════════════════════════════════\n\n" +
                        "1. INSTALAR MASM32:\n" +
                        "   http://www.masm32.com/ → C:\\masm32\\\n\n" +
                        "2. COMPILAR (CMD):\n" +
                        "   C:\\masm32\\bin\\ml /c /coff archivo.asm\n" +
                        "   C:\\masm32\\bin\\link /SUBSYSTEM:CONSOLE archivo.obj\n\n" +
                        "3. EJECUTAR:\n" +
                        "   archivo.exe\n\n";

        JTextArea txt = new JTextArea(instrucciones);
        txt.setEditable(false);
        txt.setFont(new Font("Consolas", Font.PLAIN, 11));

        JScrollPane scroll = new JScrollPane(txt);
        scroll.setPreferredSize(new Dimension(600, 300));

        JOptionPane.showMessageDialog(this, scroll, "Instrucciones", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------- INIT COMPONENTS (NO MODIFICAR DISEÑO) ----------
    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Analizador Léxico y Sintáctico - Java");
        setSize(1200, 700);

        // Menú
        menuBar = new JMenuBar();
        menuArchivo = new JMenu("Archivo");
        menuOpciones = new JMenu("Opciones");

        menuItemAbrir = new JMenuItem("Abrir");
        menuItemGuardar = new JMenuItem("Guardar");
        menuItemEjecutar = new JMenuItem("Ejecutar");
        menuItemGenerarMASM = new JMenuItem("Generar MASM");
        menuItemSalir = new JMenuItem("Salir");
        menuItemAutoGenerarASM = new JCheckBoxMenuItem("Auto-generar MASM al guardar", true);

        menuItemAbrir.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_O, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        menuItemGuardar.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_S, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        menuItemEjecutar.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F5, 0));
        menuItemGenerarMASM.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F6, 0));

        menuItemAbrir.addActionListener(this::menuItemAbrirActionPerformed);
        menuItemGuardar.addActionListener(this::menuItemGuardarActionPerformed);
        menuItemEjecutar.addActionListener(this::menuItemEjecutarActionPerformed);
        menuItemGenerarMASM.addActionListener(this::menuItemGenerarMASMActionPerformed);
        menuItemSalir.addActionListener(this::menuItemSalirActionPerformed);
        menuItemAutoGenerarASM.addActionListener(e -> autoGenerarASM = menuItemAutoGenerarASM.isSelected());

        menuArchivo.add(menuItemAbrir);
        menuArchivo.add(menuItemGuardar);
        menuArchivo.addSeparator();
        menuArchivo.add(menuItemEjecutar);
        menuArchivo.add(menuItemGenerarMASM);
        menuArchivo.addSeparator();
        menuArchivo.add(menuItemSalir);

        menuOpciones.add(menuItemAutoGenerarASM);

        menuBar.add(menuArchivo);
        menuBar.add(menuOpciones);
        setJMenuBar(menuBar);

        // Componentes
        jPanel1 = new JPanel(new BorderLayout());
        jPanel2 = new JPanel(new GridLayout(1, 6, 5, 5));

        txtResultado = new JTextArea();
        txtAnalizarLex = new JTextArea();
        txtAnalizarSin = new JTextArea();

        txtAnalizarLex.setEditable(false);
        txtAnalizarSin.setEditable(false);

        jScrollPane1 = new JScrollPane(txtResultado);
        jScrollPane2 = new JScrollPane(txtAnalizarLex);
        jScrollPane3 = new JScrollPane(txtAnalizarSin);

        // Botones: (se quitó btnGenerarMASM del panel - petición del usuario)
        btnArchivo = new JButton("Abrir archivo");
        btnAnalizarLex = new JButton("Analizar Léxico");
        btnAnalizarSin = new JButton("Analizar Sintáctico");
        btnLimpiarLex = new JButton("Limpiar Léxico");
        btnLimpiarSin = new JButton("Limpiar Sintáctico");
        // btnGenerarMASM no se instancia ni añade al panel (botón eliminado)

        btnArchivo.addActionListener(this::menuItemAbrirActionPerformed);
        btnAnalizarLex.addActionListener(e -> {
            try {
                analizarLexico();
            } catch (Exception ex) {
                ex.printStackTrace();
                txtAnalizarLex.setText("Error: " + ex.getMessage());
            }
        });
        btnAnalizarSin.addActionListener(this::btnAnalizarSinActionPerformed);
        btnLimpiarLex.addActionListener(e -> txtAnalizarLex.setText(""));
        btnLimpiarSin.addActionListener(e -> txtAnalizarSin.setText(""));

        jPanel2.add(btnArchivo);
        jPanel2.add(btnAnalizarLex);
        jPanel2.add(btnLimpiarLex);
        jPanel2.add(btnAnalizarSin);
        jPanel2.add(btnLimpiarSin);
        // aquí NO se añade btnGenerarMASM (queda el espacio natural de menos)

        JPanel panelCentro = new JPanel(new GridLayout(1, 3, 10, 10));
        panelCentro.add(jScrollPane1);
        panelCentro.add(jScrollPane2);
        panelCentro.add(jScrollPane3);

        jPanel1.add(jPanel2, BorderLayout.NORTH);
        jPanel1.add(panelCentro, BorderLayout.CENTER);

        add(jPanel1);
    }

    // ---------- MAIN ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmPrincipal().setVisible(true));
    }
}
