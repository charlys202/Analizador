package codigo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class generadorBAT {

    private String nombreArchivoASM;
    private String nombreBase;

    public generadorBAT(String nombreArchivoASM) {
        this.nombreArchivoASM = nombreArchivoASM;
        this.nombreBase = nombreArchivoASM.replace(".asm", "");
    }

    public void generar(String rutaSalida) throws IOException {
        String contenidoBAT = generarContenido();
        Files.write(Paths.get(rutaSalida), contenidoBAT.getBytes(StandardCharsets.ISO_8859_1),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private String generarContenido() {
        StringBuilder bat = new StringBuilder();

        bat.append("@echo off\r\n");
        bat.append("cls\r\n");
        bat.append("echo ======================================================\r\n");
        bat.append("echo        COMPILADOR Y EJECUTOR MASM32\r\n");
        bat.append("echo ======================================================\r\n\r\n");

        bat.append("echo Compilando: ").append(nombreArchivoASM).append("\r\n\r\n");

        // Verificar MASM32
        bat.append("if not exist \"C:\\masm32\\bin\\ml.exe\" (\r\n");
        bat.append("   echo ERROR: MASM32 no se encuentra instalado en C:\\masm32\\\r\n");
        bat.append("   echo Descárgalo desde: http://www.masm32.com/\r\n");
        bat.append("   pause\r\n");
        bat.append("   exit /b\r\n");
        bat.append(")\r\n\r\n");

        // Ensamblar ASM
        bat.append("echo [1/3] Ensamblando...\r\n");
        bat.append("\"C:\\masm32\\bin\\ml.exe\" /c /coff /Cp \"").append(nombreArchivoASM).append("\" \r\n");
        bat.append("if errorlevel 1 (\r\n");
        bat.append("   echo ERROR al ensamblar el archivo ASM.\r\n");
        bat.append("   pause\r\n");
        bat.append("   exit /b\r\n");
        bat.append(")\r\n");
        bat.append("echo   ✓ Ensamblado correctamente\r\n\r\n");

        // Enlazar OBJ → EXE
        bat.append("echo [2/3] Enlazando...\r\n");
        bat.append("\"C:\\masm32\\bin\\link.exe\" /SUBSYSTEM:CONSOLE \"")
                .append(nombreBase).append(".obj\" "
                + "/LIBPATH:\"C:\\masm32\\lib\" kernel32.lib user32.lib masm32.lib msvcrt.lib \r\n");
        bat.append("if errorlevel 1 (\r\n");
        bat.append("   echo ERROR al enlazar el archivo OBJ.\r\n");
        bat.append("   pause\r\n");
        bat.append("   exit /b\r\n");
        bat.append(")\r\n");
        bat.append("echo   ✓ Enlazado correctamente\r\n\r\n");

        // Ejecutar programa
        bat.append("echo [3/3] Ejecutando programa...\r\n");
        bat.append("if exist \"").append(nombreBase).append(".exe\" (\r\n");
        bat.append("   \"").append(nombreBase).append(".exe\"\r\n");
        bat.append(") else (\r\n");
        bat.append("   echo ERROR: No se encontro el ejecutable.\r\n");
        bat.append(")\r\n\r\n");

        // Limpiar temporales
        bat.append("if exist \"").append(nombreBase).append(".obj\" del \"")
                .append(nombreBase).append(".obj\"\r\n");

        bat.append("echo.\r\n");
        bat.append("echo ======================================================\r\n");
        bat.append("echo        PROCESO COMPLETADO\r\n");
        bat.append("echo ======================================================\r\n");
        bat.append("pause\r\n");

        return bat.toString();
    }
}
