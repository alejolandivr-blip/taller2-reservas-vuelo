import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class SistemaReservasVuelo {

    // Configuración general del vuelo y ventana de reservas
    private static final int TOTAL_ASIENTOS = 20;
    private static final LocalTime HORA_APERTURA_RESERVAS = LocalTime.of(6, 0);
    private static final LocalTime HORA_CIERRE_RESERVAS = LocalTime.of(22, 0);

    // Límites de equipaje según tipo de boleto
    private static final int MAX_MALETAS_ECONOMICO = 1;
    private static final double MAX_KG_ECONOMICO = 15.0;

    private static final int MAX_MALETAS_EJECUTIVO = 2;
    private static final double MAX_KG_EJECUTIVO = 25.0;

    private static final int MAX_MALETAS_VIP = 3;
    private static final double MAX_KG_VIP = 32.0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int asientosDisponibles = TOTAL_ASIENTOS;
        int contadorReservas = 100;

        System.out.println("=========================================================");
        System.out.println("      SISTEMA DE RESERVA DE VUELOS - AEROLÍNEA ALEJOOO     ");
        System.out.println("=========================================================");

        while (true) {
            LocalTime horaActual = LocalTime.now();
            DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm");

            System.out.println("\nHora actual del sistema : " + horaActual.format(formatoHora));
            System.out.println("Horario de reservas     : " + HORA_APERTURA_RESERVAS.format(formatoHora)
                    + " a " + HORA_CIERRE_RESERVAS.format(formatoHora));
            System.out.println("Asientos disponibles    : " + asientosDisponibles + " / " + TOTAL_ASIENTOS);
            System.out.println("\n1. Realizar una reserva de vuelo");
            System.out.println("2. Consultar estado del vuelo");
            System.out.println("3. Salir");
            System.out.print("Seleccione una opción: ");

            int opcion = leerOpcionMenu(scanner);

            if (opcion == 1) {
                if (!estaDentroDelHorario(horaActual)) {
                    System.out.println("\nERROR: ESTÁ FUERA DEL HORARIO PERMITIDO PARA RESERVAR ("
                            + HORA_APERTURA_RESERVAS.format(formatoHora) + " A "
                            + HORA_CIERRE_RESERVAS.format(formatoHora)
                            + "). POR FAVOR REVISE Y VUELVA A INTENTARLO.");
                    continue;
                }

                if (asientosDisponibles <= 0) {
                    System.out.println("\nERROR: NO QUEDAN ASIENTOS DISPONIBLES EN ESTE VUELO. "
                            + "POR FAVOR REVISE OTRO VUELO O VUELVA A INTENTARLO.");
                    continue;
                }

                asientosDisponibles = procesarReserva(scanner, asientosDisponibles, ++contadorReservas);

            } else if (opcion == 2) {
                mostrarEstadoVuelo(asientosDisponibles, horaActual, formatoHora);

            } else if (opcion == 3) {
                System.out.println("\nGracias por utilizar el Sistema de Reserva de Vuelos. ¡Buen viaje!");
                break;

            } else {
                System.out.println("\nERROR: LA OPCIÓN INGRESADA NO EXISTE EN EL MENÚ. "
                        + "POR FAVOR REVISE Y VUELVA A INTENTARLO.");
            }
        }

        scanner.close();
    }

    private static boolean estaDentroDelHorario(LocalTime horaActual) {
        return !horaActual.isBefore(HORA_APERTURA_RESERVAS) && !horaActual.isAfter(HORA_CIERRE_RESERVAS);
    }

    private static int procesarReserva(Scanner scanner, int asientosDisponibles, int codigoReserva) {
        System.out.println("\n--- DATOS DEL PASAJERO ---");
        String nombre = leerTextoNoVacio(scanner, "Nombre completo: ",
                "ERROR: EL NOMBRE DEL PASAJERO NO PUEDE ESTAR VACÍO. POR FAVOR REVISE Y VUELVA A INTENTARLO.");
        String identificacion = leerTextoNoVacio(scanner, "Cédula o pasaporte: ",
                "ERROR: LA IDENTIFICACIÓN NO PUEDE ESTAR VACÍA. POR FAVOR REVISE Y VUELVA A INTENTARLO.");
        int edad = leerEdad(scanner, "Edad: ");

        System.out.println("\n--- SELECCIÓN DE BOLETO Y RUTA ---");
        System.out.println("1. Boleto Económico  | Ruta: Guayaquil (GYE) -> Quito (UIO)        | Máx: "
                + MAX_MALETAS_ECONOMICO + " maleta, " + MAX_KG_ECONOMICO + " kg");
        System.out.println("2. Boleto Ejecutivo  | Ruta: Guayaquil (GYE) -> Lima (LIM)         | Máx: "
                + MAX_MALETAS_EJECUTIVO + " maletas, " + MAX_KG_EJECUTIVO + " kg");
        System.out.println("3. Boleto VIP        | Ruta: Guayaquil (GYE) -> Ciudad de México (MEX) | Máx: "
                + MAX_MALETAS_VIP + " maletas, " + MAX_KG_VIP + " kg");

        int tipoBoleto = leerTipoBoleto(scanner, "Seleccione tipo de boleto (1-3): ");

        String nombreBoleto;
        String ruta;
        int maxMaletas;
        double maxPesoKg;

        switch (tipoBoleto) {
            case 1:
                nombreBoleto = "Económico";
                ruta = "Guayaquil (GYE) -> Quito (UIO)";
                maxMaletas = MAX_MALETAS_ECONOMICO;
                maxPesoKg = MAX_KG_ECONOMICO;
                break;
            case 2:
                nombreBoleto = "Ejecutivo";
                ruta = "Guayaquil (GYE) -> Lima (LIM)";
                maxMaletas = MAX_MALETAS_EJECUTIVO;
                maxPesoKg = MAX_KG_EJECUTIVO;
                break;
            default:
                nombreBoleto = "VIP";
                ruta = "Guayaquil (GYE) -> Ciudad de México (MEX)";
                maxMaletas = MAX_MALETAS_VIP;
                maxPesoKg = MAX_KG_VIP;
                break;
        }

        System.out.println("\n--- REGISTRO DE EQUIPAJE ---");
        int cantidadMaletas = leerCantidadMaletas(
                scanner,
                "Cantidad de maletas (0 a " + maxMaletas + "): ",
                maxMaletas
        );

        double pesoTotalKg = 0.0;
        if (cantidadMaletas > 0) {
            pesoTotalKg = leerPesoEquipaje(
                    scanner,
                    "Peso total del equipaje en kg (máx. " + maxPesoKg + " kg): ",
                    maxPesoKg
            );
        }

        int numeroAsiento = (TOTAL_ASIENTOS - asientosDisponibles) + 1;
        int asientosRestantes = asientosDisponibles - 1;

        System.out.println("\n=========================================================");
        System.out.println("               RESERVA CONFIRMADA #" + codigoReserva);
        System.out.println("=========================================================");
        System.out.println("Pasajero        : " + nombre + " (Edad: " + edad + ")");
        System.out.println("Identificación  : " + identificacion);
        System.out.println("Tipo de boleto  : " + nombreBoleto);
        System.out.println("Ruta asignada   : " + ruta);
        System.out.println("Asiento asignado: #" + numeroAsiento);
        System.out.println("Equipaje        : " + cantidadMaletas + " maleta(s) / " + pesoTotalKg + " kg");
        System.out.println("Asientos libres : " + asientosRestantes + " de " + TOTAL_ASIENTOS);
        System.out.println("=========================================================");

        return asientosRestantes;
    }

    private static void mostrarEstadoVuelo(int asientosDisponibles, LocalTime horaActual, DateTimeFormatter formatoHora) {
        System.out.println("\n--- ESTADO ACTUAL DEL VUELO ---");
        System.out.println("Asientos ocupados    : " + (TOTAL_ASIENTOS - asientosDisponibles));
        System.out.println("Asientos disponibles : " + asientosDisponibles);
        System.out.println("Hora actual          : " + horaActual.format(formatoHora));
        System.out.println("Reservas habilitadas : " + (estaDentroDelHorario(horaActual) ? "SÍ" : "NO"));
    }

    private static String leerTextoNoVacio(Scanner scanner, String mensaje, String mensajeError) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            if (!entrada.isEmpty()) {
                return entrada;
            }
            System.out.println(mensajeError);
        }
    }

    private static int leerOpcionMenu(Scanner scanner) {
        while (true) {
            if (!scanner.hasNextInt()) {
                System.out.print("ERROR: DEBE INGRESAR UN NÚMERO ENTERO PARA ELEGIR UNA OPCIÓN. "
                        + "POR FAVOR REVISE Y VUELVA A INTENTARLO: ");
                scanner.next();
                continue;
            }
            int valor = scanner.nextInt();
            scanner.nextLine();
            return valor;
        }
    }

    private static int leerEdad(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextInt()) {
                System.out.println("ERROR: LA EDAD DEBE SER UN NÚMERO ENTERO VÁLIDO. "
                        + "POR FAVOR REVISE Y VUELVA A INTENTARLO.");
                scanner.next();
                continue;
            }
            int edad = scanner.nextInt();
            scanner.nextLine();
            if (edad < 1) {
                System.out.println("ERROR: LA EDAD NO PUEDE SER MENOR A 1 AÑO. "
                        + "POR FAVOR REVISE Y VUELVA A INTENTARLO.");
            } else if (edad > 120) {
                System.out.println("ERROR: LA EDAD INGRESADA SUPERA EL LÍMITE PERMITIDO (120 AÑOS). "
                        + "POR FAVOR REVISE Y VUELVA A INTENTARLO.");
            } else {
                return edad;
            }
        }
    }

    private static int leerTipoBoleto(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextInt()) {
                System.out.println("ERROR: DEBE INGRESAR UN NÚMERO DEL 1 AL 3 PARA SELECCIONAR EL BOLETO. "
                        + "POR FAVOR REVISE Y VUELVA A INTENTARLO.");
                scanner.next();
                continue;
            }
            int tipo = scanner.nextInt();
            scanner.nextLine();
            if (tipo >= 1 && tipo <= 3) {
                return tipo;
            }
            System.out.println("ERROR: TIPO DE BOLETO NO VÁLIDO (SOLO SE ACEPTAN OPCIONES 1, 2 O 3). "
                    + "POR FAVOR REVISE Y VUELVA A INTENTARLO.");
        }
    }

    private static int leerCantidadMaletas(Scanner scanner, String mensaje, int maxMaletas) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextInt()) {
                System.out.println("ERROR: LA CANTIDAD DE MALETAS DEBE SER UN NÚMERO ENTERO. "
                        + "POR FAVOR REVISE Y VUELVA A INTENTARLO.");
                scanner.next();
                continue;
            }
            int maletas = scanner.nextInt();
            scanner.nextLine();
            if (maletas < 0) {
                System.out.println("ERROR: LA CANTIDAD DE MALETAS NO PUEDE SER NEGATIVA. "
                        + "POR FAVOR REVISE Y VUELVA A INTENTARLO.");
            } else if (maletas > maxMaletas) {
                System.out.println("ERROR: SE EXCEDE DE LA CANTIDAD DE MALETAS PERMITIDA PARA ESTE BOLETO (MÁX. "
                        + maxMaletas + "). POR FAVOR REVISE Y VUELVA A INTENTARLO.");
            } else {
                return maletas;
            }
        }
    }

    private static double leerPesoEquipaje(Scanner scanner, String mensaje, double maxPesoKg) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextDouble()) {
                System.out.println("ERROR: EL PESO DEBE SER UN VALOR NUMÉRICO VÁLIDO. "
                        + "POR FAVOR REVISE Y VUELVA A INTENTARLO.");
                scanner.next();
                continue;
            }
            double peso = scanner.nextDouble();
            scanner.nextLine();
            if (peso <= 0) {
                System.out.println("ERROR: EL PESO DEL EQUIPAJE DEBE SER MAYOR A 0 KG. "
                        + "POR FAVOR REVISE Y VUELVA A INTENTARLO.");
            } else if (peso > maxPesoKg) {
                System.out.println("ERROR: SE EXCEDE DEL PESO PERMITIDO PARA ESTE BOLETO (MÁX. "
                        + maxPesoKg + " KG). POR FAVOR REVISE Y VUELVA A INTENTARLO.");
            } else {
                return peso;
            }
        }
    }
}