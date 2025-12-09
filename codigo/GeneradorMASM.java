package codigo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class GeneradorMASM {

    private final String nombreBase;

    public GeneradorMASM(String nombreArchivoJava) {
        this.nombreBase = nombreArchivoJava.replace(".java", "");
    }

    public void generarASM(String rutaSalida) throws IOException {
        String asm = generarASMContenido();
        Files.write(Paths.get(rutaSalida),
                asm.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
    }

    public void generarBAT(String rutaSalidaASM, String rutaSalidaBAT) throws IOException {
        GeneradorBAT genBat = new GeneradorBAT(rutaSalidaASM);
        genBat.generar(rutaSalidaBAT);
    }

    /** ASM compatible Java 17 + NetBeans */
    private String generarASMContenido() {
        return """
            |; ---------------------------------------------
            |; Archivo ASM generado automáticamente por el sistema
            |; ---------------------------------------------
            |
            |.MODEL SMALL
            |.STACK 100h
            |
            |.DATA
            |mensaje DB "ASM generado correctamente$", 0
            |
            |.CODE
            |main PROC
            |    mov ax, @data
            |    mov ds, ax
            |
            |    mov dx, OFFSET mensaje
            |    mov ah, 09h
            |    int 21h
            |
            |    mov ax, 4C00h
            |    int 21h
            |main ENDP
            |
            |END main
            |""".stripIndent();
    }
}
