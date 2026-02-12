import java.io.File;
import java.util.Formatter;
import java.util.Scanner;
import java.util.Locale;

public class SistemaCRUDM_salida {
    // n = 11 (Vienen del archivo: ID, Nombre, Dias, 5 consumos, Plan, Precio Inicial, Meses)
    static int m = 10; 
    static int n = 11; 

    public static void main(String[] args) {
        String datosIn[][] = leerArchivo_Matriz("entradaDatos.csv", m, n);
        // Aumentamos a 10 columnas de procesamiento para llegar a las 13 finales (3 originales + 10 calculadas)
        String datosOut[][] = procesarConsumo_Matriz(datosIn, 10);
        persistirResultados("reporte_consumo.csv", datosIn, datosOut);
    }

    public static String[][] leerArchivo_Matriz(String archivo, int m, int n) {
        String datos[][] = new String[m][n];
        try {
            Scanner fin = new Scanner(new File(archivo)).useLocale(Locale.US);
            if (fin.hasNextLine()) fin.nextLine();           
            int i = 0;
            while (fin.hasNextLine() && i < m) {
                String linea[] = fin.nextLine().split(";");
                for (int j = 0; j < n; j++) {
                    if (j < linea.length) datos[i][j] = linea[j];
                }
                i++;
            }
            fin.close();
        } catch (Exception e) {
            System.out.println("Error al leer el archivo de entrada.");
        }
        return datos;
    }    
    public static String[][] procesarConsumo_Matriz(String datos[][], int colSalida) {
        String salida[][] = new String[datos.length][colSalida];
        for (int i = 0; i < datos.length; i++) {
            if (datos[i][0] == null) continue;
            // 1. Recuperar datos de entrada
            int dias = (int) Double.parseDouble(datos[i][2]);
            double total = Double.parseDouble(datos[i][3]) + Double.parseDouble(datos[i][4]) + 
                           Double.parseDouble(datos[i][5]) + Double.parseDouble(datos[i][6]) + 
                           Double.parseDouble(datos[i][7]);
            double prom = total / dias;
            double proy = prom * 30;
            int plan = (int) Double.parseDouble(datos[i][8]);
            double precioBase = Double.parseDouble(datos[i][9]);
            int meses = (int) Double.parseDouble(datos[i][10]);

            // 2. LÓGICA DE NEGOCIO (DESCUENTOS)
            double porcDescuento = (meses > 12) ? 0.20 : (meses > 6) ? 0.10 : 0.0;
            double ahorroMonto = precioBase * porcDescuento; // NUEVA COLUMNA 1
            double precioFinal = precioBase - ahorroMonto;
            double valorAnual = precioFinal * 12;            // NUEVA COLUMNA 2

            String actualizar = (proy > plan) ? "SI (subir)" : ((proy + 20) <= plan ? "SI (bajar)" : "NO");
            String sugerencia = (Double.parseDouble(datos[i][6]) > 5) ? "Limitar juegos" : "Uso normal";

            // 3. LLENAR MATRIZ DE SALIDA (10 columnas)
            salida[i][0] = String.format(Locale.US, "%.2f", total);
            salida[i][1] = String.format(Locale.US, "%.2f", prom);
            salida[i][2] = String.format(Locale.US, "%.2f", proy);
            salida[i][3] = String.valueOf(plan);
            salida[i][4] = actualizar;
            salida[i][5] = sugerencia;
            salida[i][6] = String.format(Locale.US, "%.0f%%", porcDescuento * 100);
            salida[i][7] = String.format(Locale.US, "%.2f", ahorroMonto);   // Extra 1
            salida[i][8] = String.format(Locale.US, "%.2f", precioFinal);
            salida[i][9] = String.format(Locale.US, "%.2f", valorAnual);    // Extra 2
        }
        return salida;
    }

    public static void persistirResultados(String nombreArchivo, String datosIn[][], String datosOut[][]) {
        try {
            Formatter fout = new Formatter(new File(nombreArchivo), "UTF-8", Locale.US);
            // Cabecera actualizada a 13 columnas totales
            fout.format("ID;NOMBRE;DIAS;TOTAL_GB;PROM_D;PROY_M;PLAN;ACTUALIZAR;SUG;PORC_DESC;MONTO_AHORRO;PRECIO_FINAL;PROY_ANUAL%n");

            for (int i = 0; i < datosOut.length; i++) {
                if (datosOut[i][0] == null) continue;
                fout.format("%s;%s;%s;", datosIn[i][0], datosIn[i][1], datosIn[i][2]);               
                // Siguientes 10 columnas (las calculadas)
                for (int j = 0; j < datosOut[i].length; j++) {
                    fout.format("%s;", datosOut[i][j]);
                }
                fout.format("%n");
            }
            fout.close();
            System.out.println("Archivo '" + nombreArchivo + "' generado exitosamente con 13 columnas.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}