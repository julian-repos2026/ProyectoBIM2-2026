import java.io.File;
import java.util.Formatter;
import java.util.Random;
import java.util.Locale;

public class SistemaCRUD_random_v2 {
    static Random ale = new Random();    
    public static void main(String[] args) {
        int numUser = 10; 
        String nombres[][] = new String[numUser][2]; 
        double datosIngreso[][] = new double[numUser][9]; 
        generarNombres(nombres);
        generarEntrada(datosIngreso);
        persistirResultados("entradaDatos.csv", nombres, datosIngreso);
    }
    static void generarNombres(String nombres[][]) {
        String nombresBase[] = {"Ana", "Luis", "Maria", "Carlos", "Sofia", "Pedro", "Lucia", "Juan", "Andrea", "Miguel"};
        String apellidosBase[] = {"Torres", "Lopez", "Perez", "Ruiz", "Vega", "Mendoza", "Castro", "Ramos", "Ortiz", "Silva"};
        for (int i = 0; i < nombres.length; i++) {
            nombres[i][0] = String.valueOf(i + 1);
            nombres[i][1] = nombresBase[i % nombresBase.length] + " " + apellidosBase[i % apellidosBase.length];
        }
    }
    static void generarEntrada(double gbUsados[][]) {
        for (int i = 0; i < gbUsados.length; i++) {
            gbUsados[i][0] = 1 + ale.nextInt(30); 
            gbUsados[i][1] = (100 + ale.nextInt(5000)) / 1024.0; 
            gbUsados[i][2] = (100 + ale.nextInt(5000)) / 1024.0; 
            gbUsados[i][3] = (200 + ale.nextInt(8000)) / 1024.0; 
            gbUsados[i][4] = (300 + ale.nextInt(10000)) / 1024.0; 
            gbUsados[i][5] = (50 + ale.nextInt(3000)) / 1024.0;  
            int planGB = generarPlanDatos(ale.nextInt(3));
            gbUsados[i][6] = planGB;
            // PRECIO INICIAL (Double)
            double precioInicial = (planGB == 30) ? 15.0 : (planGB == 60) ? 25.0 : 35.0;
            gbUsados[i][7] = precioInicial;

            // MESES (Manejado como int antes de entrar a la matriz)
            int mesesContratados = 1 + ale.nextInt(24); 
            gbUsados[i][8] = (double) mesesContratados; // Lo guardamos, pero sabemos que es entero
        }
    }
    static int generarPlanDatos(int planUsado) {
        int plandatos[] = {30, 60, 80};
        return plandatos[planUsado];
    }
    public static void persistirResultados(String archivoSalida, String ingresoNomb[][], double datosIngreso[][]) {
        try {
            Formatter fout = new Formatter(new File(archivoSalida), "UTF-8", Locale.US);
            
            fout.format("Nro;NOMBRE;DIAS;CLASES;REDES;VIDEOS;JUEGOS;TAREAS;PLAN_GB;PRECIO_INICIAL;MESES_CONTRATO%n");
            
            for (int i = 0; i < datosIngreso.length; i++) {
                fout.format("%s;%s;", ingresoNomb[i][0], ingresoNomb[i][1]);
                
                // Columnas de la 0 a la 7 se imprimen con decimales (%.2f)
                for (int j = 0; j < 8; j++) {
                    fout.format("%.2f;", datosIngreso[i][j]);
                }
                
                // Columna 8 (Meses) se imprime como ENTERO (%d) usando un casteo
                fout.format("%d;%n", (int) datosIngreso[i][8]);
            }
            fout.close();
            System.out.println("Archivo generado. Columna 'Meses' formateada como entero.");
        } catch (Exception e) {
            System.out.println("Error al generar el archivo.");
            e.printStackTrace();
        }
    }
}