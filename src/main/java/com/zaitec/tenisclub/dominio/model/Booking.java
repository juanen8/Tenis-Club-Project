package com.zaitec.tenisclub.dominio.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    private String id;
    private String courtName;
    private String userEmail;
    private LocalDate date;
    private LocalTime start_time;
    private LocalTime end_time;
    private String status;
}