/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;
import Modelo.DetalleFinanciero;
import Modelo.EntidadesRelacionadas;
import Modelo.InformacionLogistica;
import Modelo.OrdenBase;
import Modelo.ProductoVendido;
import Modelo.RegistroMaestro;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 *
 * @author USER
 */
public class ControladorOrdenes {


    private static final int MAX_GRUPOS = 50; 

    // EXCEPCIÓN ANIDADA
    public static class ExcepcionProcesamientoDatos extends Exception {
        private final boolean esCritico;
        public ExcepcionProcesamientoDatos(String mensaje, boolean esCritico) {
            super(mensaje); this.esCritico = esCritico;
        }
        public boolean esCritico() { return esCritico; }
    }

    public boolean validarCredenciales(String usuario, String contrasena, String nombreArchivoUsuario) throws ExcepcionProcesamientoDatos {
        try (BufferedReader br = new BufferedReader(new FileReader(nombreArchivoUsuario))) {
            String linea = br.readLine();
            if (linea == null || linea.trim().isEmpty()) {
                throw new ExcepcionProcesamientoDatos("El archivo de usuarios está vacío o es inaccesible.", true);
            }
            String[] campos = linea.split(",");
            if (campos.length < 2) {
                 throw new ExcepcionProcesamientoDatos("Formato inválido en el archivo de usuarios. Se espera 'usuario,contraseña'.", true);
            }
            String usuarioArchivo = campos[0].trim();
            String contrasenaArchivo = campos[1].trim();
            return usuario.equals(usuarioArchivo) && contrasena.equals(contrasenaArchivo);
        } catch (IOException e) {
            throw new ExcepcionProcesamientoDatos("Error crítico de I/O al leer el archivo de usuarios: " + e.getMessage(), true);
        }
    }

    private int contarLineas(String nombreArchivo) throws ExcepcionProcesamientoDatos {
        int conteo = 0;
        try (BufferedReader lector = new BufferedReader(new FileReader(nombreArchivo))) {
            lector.readLine();
            while (lector.readLine() != null) {
                conteo++;
            }
        } catch (IOException e) {
            throw new ExcepcionProcesamientoDatos("Error crítico de I/O al contar líneas: El archivo no se encuentra o no se puede leer.", true);
        }
        return conteo;
    }

    private RegistroMaestro[] cargarDatos(String nombreArchivo) throws ExcepcionProcesamientoDatos {
        int numRegistros = contarLineas(nombreArchivo);
        if (numRegistros == 0) {
            throw new ExcepcionProcesamientoDatos("El archivo no contiene registros válidos para procesar.", true);
        }
        
        RegistroMaestro[] registros = new RegistroMaestro[numRegistros];
        int indiceRegistro = 0;
        int numeroLinea = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(nombreArchivo))) {
            
            br.readLine(); 
            numeroLinea++; 

            String linea;
            while ((linea = br.readLine()) != null) {
                numeroLinea++;
                String[] campos = linea.split(",");
                
                if (campos.length < 15) {
                    System.err.println("Advertencia de datos en línea " + numeroLinea + ": Faltan campos. (No Crítico)");
                    continue; 
                }
                
                try {
                    OrdenBase base = new OrdenBase(Integer.parseInt(campos[0].trim()), campos[1].trim(), campos[3].trim());
                    DetalleFinanciero financiero = new DetalleFinanciero(Double.parseDouble(campos[4].trim()), Double.parseDouble(campos[5].trim()), campos[12].trim());
                    ProductoVendido producto = new ProductoVendido(campos[8].trim(), Integer.parseInt(campos[9].trim()), campos[10].trim());
                    InformacionLogistica logistica = new InformacionLogistica(campos[13].trim(), Integer.parseInt(campos[14].trim()), campos[11].trim());
                    EntidadesRelacionadas entidades = new EntidadesRelacionadas(campos[6].trim(), campos[7].trim(), Integer.parseInt(campos[2].trim()));
                    
                    registros[indiceRegistro++] = new RegistroMaestro(base, financiero, producto, logistica, entidades);

                } catch (NumberFormatException e) {
                    throw new ExcepcionProcesamientoDatos("Error crítico de formato numérico en la línea " + numeroLinea + ". Detalle: " + e.getMessage(), true);
                }
            } 
        } catch (IOException e) {
            throw new ExcepcionProcesamientoDatos("Error crítico de I/O al leer el archivo. Detalle: " + e.getMessage(), true);
        }
        
        return registros;
    }
    
    // -----------------------------------------------------
    // MÉTODOS DE REPORTE
    // -----------------------------------------------------
    
    /** 1. Reporte Anual: Muestra ID, Monto y Cantidad por orden, y suma total. */
    public void generarReporteAnual(String nombreArchivo) throws ExcepcionProcesamientoDatos {
        RegistroMaestro[] registros = cargarDatos(nombreArchivo); 
        System.out.println("\n## 1. Reporte Anual (Monto Total y Productos Comprados)");
        System.out.println("-----------------------------------------------------------------------------------");
        System.out.printf("| %-10s | %-15s | %-15s | %-25s |%n", "ID ORDEN", "IMPORTE ORDEN", "CANTIDAD PROD.", "PRODUCTO");
        System.out.println("-----------------------------------------------------------------------------------");
        
        double totalImporte = 0.0;
        int totalProductos = 0;
        
        for (RegistroMaestro r : registros) {
            double importe = r.getFinanciero().getImporteOrden();
            int cantidad = r.getProducto().getCantidad();
            
            System.out.printf("| %-10d | $%-14.2f | %-15d | %-25s |%n", 
                r.getBase().getIdOrden(), 
                importe, 
                cantidad,
                r.getProducto().getNombreProducto()
            );
            
            totalImporte += importe;
            totalProductos += cantidad;
        }

        System.out.println("-----------------------------------------------------------------------------------");
        System.out.printf("  -> Total Global de Importe: $%.2f%n", totalImporte);
        System.out.printf("  -> Total Global de Productos: %d unidades%n", totalProductos);
    }
    
    /** 2. Reporte: Total de Productos Comprados por Categoría (Muestra detalle de cada categoría) */
    public void generarReportePorCategoria(String nombreArchivo) throws ExcepcionProcesamientoDatos {
        RegistroMaestro[] registros = cargarDatos(nombreArchivo); 
        System.out.println("\n## 2. Reporte Total de Productos Comprados por Categoría");

        String[] categoriasUnicas = new String[MAX_GRUPOS];
        int[] productosPorCategoria = new int[MAX_GRUPOS];
        int indiceUnico = 0;
        int totalGlobalProductos = 0;

        for (RegistroMaestro r : registros) {
            String categoria = r.getProducto().getCategoria();
            int cantidad = r.getProducto().getCantidad();
            totalGlobalProductos += cantidad;
            
            boolean encontrado = false;
            for (int i = 0; i < indiceUnico; i++) {
                if (categoriasUnicas[i] != null && categoriasUnicas[i].equals(categoria)) {
                    productosPorCategoria[i] += cantidad;
                    encontrado = true;
                    break;
                }
            }
            
            if (!encontrado && indiceUnico < MAX_GRUPOS) {
                categoriasUnicas[indiceUnico] = categoria;
                productosPorCategoria[indiceUnico] = cantidad;
                indiceUnico++;
            }
        }
        
        // --- INICIO DE CORRECCIÓN DE FORMATO PORCENTAJE ---
        System.out.println("-------------------------------------------------------------");
        // Cabecera: se ajusta el ancho a 14 para que coincida con el detalle
        System.out.printf("| %-20s | %-15s | %-14s |%n", "CATEGORÍA", "TOTAL PRODUCTOS", "PORCENTAJE"); 
        System.out.println("-------------------------------------------------------------");
        
        double sumaPorcentajes = 0.0;
        for (int i = 0; i < indiceUnico; i++) {
            if (categoriasUnicas[i] != null) {
               double porcentaje = (double) productosPorCategoria[i] / totalGlobalProductos * 100;
               sumaPorcentajes += porcentaje;
               
               // Detalle: %13.2f%% justifica a la derecha el número en 13 espacios
               // y luego agrega el % pegado, usando un total de 14 caracteres.
               System.out.printf("| %-20s | %-15d | %13.2f%% |%n", categoriasUnicas[i], productosPorCategoria[i], porcentaje);
            }
        }
        System.out.println("-------------------------------------------------------------");
        // Total: Se aplica el mismo formato de justificación a la derecha.
        System.out.printf("| %-20s | %-15d | %13.2f%% |%n", "TOTAL", totalGlobalProductos, sumaPorcentajes);
        // --- FIN DE CORRECCIÓN DE FORMATO PORCENTAJE ---
        
        System.out.println("-------------------------------------------------------------");
        System.out.printf("  -> Total Global de Productos Vendidos: %d unidades%n", totalGlobalProductos);
    }
    
    /** 3. Reporte: Monto Total por Método de Pago (Muestra montos por método y suma total) */
    public void generarReportePorMetodoPago(String nombreArchivo) throws ExcepcionProcesamientoDatos {
        RegistroMaestro[] registros = cargarDatos(nombreArchivo);
        System.out.println("\n## 3. Reporte Monto Total por Método de Pago");
        
        String[] metodosUnicos = new String[MAX_GRUPOS];
        double[] montosPorMetodo = new double[MAX_GRUPOS];
        int indiceUnico = 0;
        double totalGlobalImporte = 0.0;

        for (RegistroMaestro r : registros) {
            String metodo = r.getFinanciero().getMetodoPago();
            double importe = r.getFinanciero().getImporteOrden();
            totalGlobalImporte += importe;

            boolean encontrado = false;
            for (int i = 0; i < indiceUnico; i++) {
                if (metodosUnicos[i] != null && metodosUnicos[i].equals(metodo)) {
                    montosPorMetodo[i] += importe;
                    encontrado = true;
                    break;
                }
            }
            
            if (!encontrado && indiceUnico < MAX_GRUPOS) {
                metodosUnicos[indiceUnico] = metodo;
                montosPorMetodo[indiceUnico] = importe;
                indiceUnico++;
            }
        }

        // --- INICIO DE CORRECCIÓN DE FORMATO PORCENTAJE ---
        System.out.println("-------------------------------------------------------------");
        // Cabecera: se ajusta el ancho a 14
        System.out.printf("| %-20s | %-12s | %-14s |%n", "MÉTODO DE PAGO", "MONTO TOTAL", "PORCENTAJE"); 
        System.out.println("-------------------------------------------------------------");
        
        double sumaPorcentajes = 0.0;
        for (int i = 0; i < indiceUnico; i++) {
            if (metodosUnicos[i] != null) {
               double porcentaje = (montosPorMetodo[i] / totalGlobalImporte) * 100;
               sumaPorcentajes += porcentaje;
               
               // Detalle: %13.2f%% justifica a la derecha el número y agrega el % pegado.
               System.out.printf("| %-20s | $%-11.2f | %13.2f%% |%n", metodosUnicos[i], montosPorMetodo[i], porcentaje);
            }
        }
        System.out.println("-------------------------------------------------------------");
        // Total: Se aplica el mismo formato de justificación a la derecha.
        System.out.printf("| %-20s | $%-11.2f | %13.2f%% |%n", "TOTAL", totalGlobalImporte, sumaPorcentajes);
        // --- FIN DE CORRECCIÓN DE FORMATO PORCENTAJE ---
        
        System.out.println("-------------------------------------------------------------");
        System.out.printf("  -> Total Global de Importe Pagado: $%.2f%n", totalGlobalImporte);
    }
    
    /** 4. Reporte: Conteo de Órdenes por Estado (Muestra conteo por estado y suma total) */
    public void generarReportePorEstado(String nombreArchivo) throws ExcepcionProcesamientoDatos {
        RegistroMaestro[] registros = cargarDatos(nombreArchivo);
        System.out.println("\n## 4. Reporte Conteo de Órdenes por Estado");

        String[] estadosUnicos = new String[MAX_GRUPOS];
        int[] conteoPorEstado = new int[MAX_GRUPOS];
        int indiceUnico = 0;
        int totalGlobalOrdenes = 0;

        for (RegistroMaestro r : registros) {
            String estado = r.getLogistica().getEstadoOrden();
            totalGlobalOrdenes++;

            boolean encontrado = false;
            for (int i = 0; i < indiceUnico; i++) {
                if (estadosUnicos[i] != null && estadosUnicos[i].equals(estado)) {
                    conteoPorEstado[i]++;
                    encontrado = true;
                    break;
                }
            }
            
            if (!encontrado && indiceUnico < MAX_GRUPOS) {
                estadosUnicos[indiceUnico] = estado;
                conteoPorEstado[indiceUnico] = 1;
                indiceUnico++;
            }
        }

        // --- INICIO DE CORRECCIÓN DE FORMATO PORCENTAJE ---
        System.out.println("-------------------------------------------------------------");
        // Cabecera: se ajusta el ancho a 14
        System.out.printf("| %-20s | %-12s | %-14s |%n", "ESTADO DE ORDEN", "CONTEO", "PORCENTAJE"); 
        System.out.println("-------------------------------------------------------------");
        
        double sumaPorcentajes = 0.0;
        for (int i = 0; i < indiceUnico; i++) {
             if (estadosUnicos[i] != null) {
                double porcentaje = (double) conteoPorEstado[i] / totalGlobalOrdenes * 100;
                sumaPorcentajes += porcentaje;
                
                // Detalle: %13.2f%% justifica a la derecha el número y agrega el % pegado.
                System.out.printf("| %-20s | %-12d | %13.2f%% |%n", estadosUnicos[i], conteoPorEstado[i], porcentaje);
             }
        }
        System.out.println("-------------------------------------------------------------");
        // Total: Se aplica el mismo formato de justificación a la derecha.
        System.out.printf("| %-20s | %-12d | %13.2f%% |%n", "TOTAL", totalGlobalOrdenes, sumaPorcentajes);
        // --- FIN DE CORRECCIÓN DE FORMATO PORCENTAJE ---
        
        System.out.println("-------------------------------------------------------------");
        System.out.printf("  -> Total Global de Órdenes Procesadas: %d%n", totalGlobalOrdenes);
    }

    /** 5. Reporte: Monto Total por Ciudad de Entrega (Muestra montos por ciudad y suma total) */
    public void generarReportePorCiudad(String nombreArchivo) throws ExcepcionProcesamientoDatos {
        RegistroMaestro[] registros = cargarDatos(nombreArchivo);
        System.out.println("\n## 5. Reporte Monto Total por Ciudad de Entrega");
        
        String[] ciudadesUnicas = new String[MAX_GRUPOS];
        double[] montosPorCiudad = new double[MAX_GRUPOS];
        int indiceUnico = 0;
        double totalGlobalImporte = 0.0;

        for (RegistroMaestro r : registros) {
            String ciudad = r.getLogistica().getCiudadEntrega();
            double importe = r.getFinanciero().getImporteOrden();
            totalGlobalImporte += importe;

            boolean encontrado = false;
            for (int i = 0; i < indiceUnico; i++) {
                if (ciudadesUnicas[i] != null && ciudadesUnicas[i].equals(ciudad)) {
                    montosPorCiudad[i] += importe;
                    encontrado = true;
                    break;
                }
            }
            
            if (!encontrado && indiceUnico < MAX_GRUPOS) {
                ciudadesUnicas[indiceUnico] = ciudad;
                montosPorCiudad[indiceUnico] = importe;
                indiceUnico++;
            }
        }

        // --- INICIO DE CORRECCIÓN DE FORMATO PORCENTAJE ---
        System.out.println("-------------------------------------------------------------");
        // Cabecera: se ajusta el ancho a 14
        System.out.printf("| %-20s | %-12s | %-14s |%n", "CIUDAD DE ENTREGA", "MONTO TOTAL", "PORCENTAJE"); 
        System.out.println("-------------------------------------------------------------");
        
        double sumaPorcentajes = 0.0;
        for (int i = 0; i < indiceUnico; i++) {
             if (ciudadesUnicas[i] != null) {
                double porcentaje = (montosPorCiudad[i] / totalGlobalImporte) * 100;
                sumaPorcentajes += porcentaje;
                
                // Detalle: %13.2f%% justifica a la derecha el número y agrega el % pegado.
                System.out.printf("| %-20s | $%-11.2f | %13.2f%% |%n", ciudadesUnicas[i], montosPorCiudad[i], porcentaje);
             }
        }
        System.out.println("-------------------------------------------------------------");
        // Total: Se aplica el mismo formato de justificación a la derecha.
        System.out.printf("| %-20s | $%-11.2f | %13.2f%% |%n", "TOTAL", totalGlobalImporte, sumaPorcentajes);
        // --- FIN DE CORRECCIÓN DE FORMATO PORCENTAJE ---
        
        System.out.println("-------------------------------------------------------------");
        System.out.printf("  -> Total Global de Importe a Entregar: $%.2f%n", totalGlobalImporte);
    }

    /** 6. Reporte: Conteo de Órdenes por Proveedor (Muestra conteo por proveedor y suma total) */
    public void generarReportePorProveedor(String nombreArchivo) throws ExcepcionProcesamientoDatos {
        RegistroMaestro[] registros = cargarDatos(nombreArchivo);
        System.out.println("\n## 6. Reporte Conteo de Órdenes por Proveedor");

        String[] proveedoresUnicos = new String[MAX_GRUPOS];
        int[] conteoPorProveedor = new int[MAX_GRUPOS];
        int indiceUnico = 0;
        int totalGlobalOrdenes = 0;

        for (RegistroMaestro r : registros) {
            String proveedor = r.getEntidades().getNombreProveedor();
            totalGlobalOrdenes++;

            boolean encontrado = false;
            for (int i = 0; i < indiceUnico; i++) {
                if (proveedoresUnicos[i] != null && proveedoresUnicos[i].equals(proveedor)) {
                    conteoPorProveedor[i]++;
                    encontrado = true;
                    break;
                }
            }
            
            if (!encontrado && indiceUnico < MAX_GRUPOS) {
                proveedoresUnicos[indiceUnico] = proveedor;
                conteoPorProveedor[indiceUnico] = 1;
                indiceUnico++;
            }
        }

        // --- INICIO DE CORRECCIÓN DE FORMATO PORCENTAJE ---
        System.out.println("-------------------------------------------------------------");
        // Cabecera: se ajusta el ancho a 14
        System.out.printf("| %-20s | %-12s | %-14s |%n", "PROVEEDOR", "CONTEO", "PORCENTAJE"); 
        System.out.println("-------------------------------------------------------------");
        
        double sumaPorcentajes = 0.0;
        for (int i = 0; i < indiceUnico; i++) {
             if (proveedoresUnicos[i] != null) {
                double porcentaje = (double) conteoPorProveedor[i] / totalGlobalOrdenes * 100;
                sumaPorcentajes += porcentaje;
                
                // Detalle: %13.2f%% justifica a la derecha el número y agrega el % pegado.
                System.out.printf("| %-20s | %-12d | %13.2f%% |%n", proveedoresUnicos[i], conteoPorProveedor[i], porcentaje);
             }
        }
        System.out.println("-------------------------------------------------------------");
        // Total: Se aplica el mismo formato de justificación a la derecha.
        System.out.printf("| %-20s | %-12d | %13.2f%% |%n", "TOTAL", totalGlobalOrdenes, sumaPorcentajes);
        // --- FIN DE CORRECCIÓN DE FORMATO PORCENTAJE ---
        
        System.out.println("-------------------------------------------------------------");
        System.out.printf("  -> Total Global de Órdenes con Proveedor Registrado: %d%n", totalGlobalOrdenes);
    }
}