package codigo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Element;

public class LineNumberComponent extends JPanel implements DocumentListener {

    private final JTextArea textArea;
    private final int borderGap = 5;
    private final int minimumWidth = 4; // Mínimo de dígitos para el ancho

    public LineNumberComponent(JTextArea textArea) {
        this.textArea = textArea;
        this.textArea.getDocument().addDocumentListener(this);
        // Configuración básica del componente
        this.setFont(textArea.getFont());
        this.setBackground(new Color(235, 235, 235)); // Fondo gris claro
        this.setForeground(new Color(100, 100, 100)); // Números en gris oscuro
        // Opcional: escuchar eventos de desplazamiento si no se usa setRowHeaderView
        // textArea.getParent().getParent().addMouseWheelListener(e -> repaint());
    }

    // Método para calcular el ancho preferido basado en el número de líneas
    private int getRequiredWidth() {
        int lines = textArea.getLineCount();
        int digits = Math.max(String.valueOf(lines).length(), minimumWidth);
        FontMetrics fm = getFontMetrics(getFont());
        int width = fm.stringWidth("0") * digits; // Ancho basado en el ancho de un dígito
        return width + borderGap * 2;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(getRequiredWidth(), textArea.getHeight());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Asegurarse de que se usa la misma fuente que el JTextArea
        g.setFont(textArea.getFont());
        FontMetrics fm = g.getFontMetrics();
        int fontHeight = fm.getHeight();
        int fontDescent = fm.getDescent();

        Rectangle clip = g.getClipBounds(); // Área visible a dibujar

        // Determinar qué líneas son visibles
        int startLine = (int) (clip.y / fontHeight);
        int endLine = (int) ((clip.y + clip.height) / fontHeight) + 1;

        // Limpiar el fondo
        g.setColor(getBackground());
        g.fillRect(clip.x, clip.y, clip.width, clip.height);

        // Dibujar los números de línea
        g.setColor(getForeground());
        
        // El bucle empieza en la primera línea visible
        for (int i = startLine; i < endLine; i++) {
            int lineNumber = i + 1;
            
            // Calcular la posición Y para dibujar el número
            // El texto se dibuja desde su línea base.
            // La posición Y se calcula como (índice * altura_de_fuente) + altura_de_fuente - descenso
            int y = (i * fontHeight) + fontHeight - fontDescent;
            
            // Dibujar el número en la esquina superior derecha del panel (con margen)
            String text = String.valueOf(lineNumber);
            int x = getWidth() - fm.stringWidth(text) - borderGap;
            
            g.drawString(text, x, y);
        }
    }
    
    // Método de DocumentListener para repintar y recalcular el ancho cuando el texto cambia
    private void documentUpdate() {
        SwingUtilities.invokeLater(() -> {
            int newWidth = getRequiredWidth();
            // Solo si el ancho ha cambiado (e.g. de línea 9 a 10), repintar y revalidar
            if (newWidth != getPreferredSize().width) {
                revalidate();
            }
            repaint();
        });
    }

    // Métodos de la interfaz DocumentListener
    @Override
    public void insertUpdate(DocumentEvent e) {
        documentUpdate();
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        documentUpdate();
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
        // Plain text components do not fire these events
    }
}