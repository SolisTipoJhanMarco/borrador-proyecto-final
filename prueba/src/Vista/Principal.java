/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import Controlador.ControladorOrdenes;
import Controlador.ControladorOrdenes.ExcepcionProcesamientoDatos;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 *
 * @author USER
 */
public class Principal {
    
    
    private static final String NOMBRE_ARCHIVO_DATOS = "Data/Datos.txt";
    private static final String NOMBRE_ARCHIVO_USUARIO = "Data/Usuario.txt";

    public static void main(String[] args) {
        
        // --- FECHA Y HORA ACTUAL ---
        LocalDateTime ahora = LocalDateTime.now();
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("\ndd/MM/yyyy HH:mm:ss");
        String fechaHoraActual = ahora.format(formato);
        // ---------------------------

        ControladorOrdenes controlador = new ControladorOrdenes();
        // Se declara Scanner fuera del try-with-resources para poder pasarlo al menú
        Scanner scanner = new Scanner(System.in); 

        System.out.println("--- 🚀 Ejecución Reportes ---");
        System.out.println("📅 Fecha y Hora Actual: " + fechaHoraActual); 
        
        // --- LÓGICA DE SOLICITUD DE CREDENCIALES ---
        String usuarioIngresado = "";
        String contrasenaIngresada = "";

        try {
            System.out.print("\nIngrese su nombre de usuario: ");
            usuarioIngresado = scanner.nextLine();
    
            System.out.print("Ingrese su contraseña: ");
            contrasenaIngresada = scanner.nextLine();
        
            System.out.println("\nIntentando autenticar con Usuario: " + usuarioIngresado);

            // 1. Validar Login
            boolean autenticado = controlador.validarCredenciales(usuarioIngresado, contrasenaIngresada, NOMBRE_ARCHIVO_USUARIO);

            if (autenticado) {
                System.out.println("\n✅ Login exitoso. Acceso concedido.");
                mostrarMenuReportes(controlador, scanner); // Llamada al menú principal
                
            } else {
                System.err.println("\n❌ ERROR DE AUTENTICACIÓN: Usuario o contraseña incorrectos.");
            }

        } catch (ExcepcionProcesamientoDatos e) {
            // Manejo de errores críticos de I/O o formato
            System.err.println("\n\n❌ ERROR CRÍTICO DEL SISTEMA:");
            System.err.println("Mensaje: " + e.getMessage());
            if (e.esCritico()) {
                System.err.println("Tipo: ERROR FATAL. La ejecución ha sido detenida.");
            }
        } catch (Exception e) {
            System.err.println("\nError inesperado durante el login: " + e.getMessage());
        } finally {
            // Cerrar el scanner al finalizar el programa
            scanner.close(); 
            System.out.println("\n--- Proceso finalizado. ---");
        }
    }


    /**
     * Muestra el menú y gestiona la selección del reporte en un bucle.
     */
    private static void mostrarMenuReportes(ControladorOrdenes controlador, Scanner scanner) {
        int opcion = -1;
        
        // Bucle para mantener el menú hasta que el usuario elija salir
        while (opcion != 0) {
            
            System.out.println("\n------------------------------------------------");
            System.out.println("         MENÚ DE REPORTES ");
            System.out.println("------------------------------------------------");
            System.out.println("1. Reporte Anual (Monto Total y Productos)");
            System.out.println("2. Reporte Productos Comprados por Categoría");
            System.out.println("3. Reporte Monto Total por Método de Pago");
            System.out.println("4. Reporte Conteo de Órdenes por Estado");
            System.out.println("5. Reporte Monto Total por Ciudad de Entrega");
            System.out.println("6. Reporte Conteo de Órdenes por Proveedor");
            System.out.println("0. Salir del Sistema");
            System.out.println("------------------------------------------------");
            System.out.print("Seleccione una opción: ");
            
            // Lógica para leer la opción sin InputMismatchException
            String entrada = scanner.nextLine();
            
            try {
                // Intenta convertir la entrada a número
                opcion = Integer.parseInt(entrada);

                // El switch llama al método correspondiente
                switch (opcion) {
                    case 1:
                        controlador.generarReporteAnual(NOMBRE_ARCHIVO_DATOS);
                        break;
                    case 2:
                        controlador.generarReportePorCategoria(NOMBRE_ARCHIVO_DATOS);
                        break;
                    case 3:
                        controlador.generarReportePorMetodoPago(NOMBRE_ARCHIVO_DATOS);
                        break;
                    case 4:
                        controlador.generarReportePorEstado(NOMBRE_ARCHIVO_DATOS);
                        break;
                    case 5:
                        controlador.generarReportePorCiudad(NOMBRE_ARCHIVO_DATOS);
                        break;
                    case 6:
                        controlador.generarReportePorProveedor(NOMBRE_ARCHIVO_DATOS);
                        break;
                    case 0:
                        System.out.println("\nCerrando sesión y saliendo del sistema...");
                        break;
                    default:
                        System.out.println("Opción inválida. Por favor, ingrese un número del 0 al 6.");
                        break;
                }
            
            // Captura errores de I/O o formato de datos críticos lanzados por el Controlador
            } catch (ExcepcionProcesamientoDatos e) {
                 System.out.println("\n\n❌ ERROR CRÍTICO DURANTE EL REPORTE:");
                 System.out.println("Mensaje: " + e.getMessage());
                 if (e.esCritico()) {
                     System.out.println("Tipo: ERROR FATAL. La ejecución del programa se detiene.");
                     opcion = 0; // Forzar la salida del bucle principal
                 }
            // Captura NumberFormatException (si el usuario ingresa texto)
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Debe ingresar un número.");
                opcion = -1; // Vuelve a intentar
            }
        }
    }
}

