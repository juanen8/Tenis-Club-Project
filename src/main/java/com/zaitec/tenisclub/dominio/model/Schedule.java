package com.zaitec.tenisclub.dominio.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/*  Con esto vamos a crear una lista de días de la semana, con horarios distintos en cada uno, la idea es que sea lo más similar al funcionamiento real de una página web de tenis
    Gracias a Java y a DayOfWeek, el programa es capaz de saber qué día de la semana es, y aplicar un horario distinto dependiendo de cuál sea.
    La página que he usado de referencia tenía los sábados con horario reducido y los domingos cerrados.

    De inicio lo dejo comentado y dejo a todos los días de la semana con horarios iguales, porque no quiero que nadie haga una prueba y le de un resultado extraño sin esperarlo
    Esto debe aplicarse tanto a las reservas como a la disponibilidad, No puedes hacer una reserva en un horario que no está disponible, y si pedimos la disponibilidad, tampoco debe aparecer.
 */

public class Schedule {

    // Funciona como un switch case, si es x día, tiene x horario de inicio, de final y te dice si está disponible, añado esto último para los días que cierra poner isAvailable:false
    public static final Map<DayOfWeek, AvailabilityCalendar> WEEK_SCHEDULE = Map.of(

            DayOfWeek.MONDAY,
            new AvailabilityCalendar(
                    LocalTime.of(8, 0),
                    LocalTime.of(22, 0),
                    true
            ),

            DayOfWeek.TUESDAY,
            new AvailabilityCalendar(
                    LocalTime.of(8, 0),
                    LocalTime.of(22, 0),
                    true
            ),

            DayOfWeek.WEDNESDAY,
            new AvailabilityCalendar(
                    LocalTime.of(8, 0),
                    LocalTime.of(22, 0),
                    true
            ),

            DayOfWeek.THURSDAY,
            new AvailabilityCalendar(
                    LocalTime.of(8, 0),
                    LocalTime.of(22, 0),
                    true
            ),

            DayOfWeek.FRIDAY,
            new AvailabilityCalendar(
                    LocalTime.of(8, 0),
                    LocalTime.of(22, 0),
                    true
            ),

            DayOfWeek.SATURDAY,
            new AvailabilityCalendar(
                    /*LocalTime.of(9, 0),
                    LocalTime.of(20, 0),
                    true  */               //En caso de querer probar, quitar los comentarios y comentar lo que viene abajo. Al descomentarlos, se atribuyen a los valores
                                             //de inicio de horario, final de horario y disponibilidad

                    LocalTime.of(8, 0),
                    LocalTime.of(22, 0),
                    true
            ),

            DayOfWeek.SUNDAY,
            new AvailabilityCalendar(
                    /*null,
                    null,
                    false*/                //En caso de querer probar, quitar los comentarios y comentar lo que viene abajo. Al descomentarlos, se atribuyen a los valores
                                            //de inicio de horario, final de horario y disponibilidad

                    LocalTime.of(8, 0),
                    LocalTime.of(22, 0),
                    true

            )
    );
    /*  Vamos a crear también la posibilidad de que hayan días festivos, he fijado un par de fechas random, se podrían añadir todas las necesarias. No añado los domingos a esta categoría porque no aplica siempre:
        Puede pasar que los domingos tengan horario reducido y los festivos cierre completo, o ciertos festivos, lo que sea, y el programa no detecta estos días automáticamente, si no que hay que introducirlos.
     */

    public static final List<LocalDate> HOLIDAYS = List.of(
            LocalDate.of(2026, 12, 25), //Navidad
            LocalDate.of(2027, 1, 1)    //Año nuevo
    );
    /*  La disponibilidad en estos días festivos será negativa, por lo que no se podrá reservar esos días.

     */
    public static final AvailabilityCalendar HOLIDAY_SCHEDULE =
            new AvailabilityCalendar(
                    null,
                    null,
                    false
            );
}