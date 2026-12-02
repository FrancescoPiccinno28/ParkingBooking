package it.unisalento.pas2425.bookingservice.restcontrollers;

import it.unisalento.pas2425.bookingservice.domain.Reservation;
import it.unisalento.pas2425.bookingservice.dto.reportDto.GridReport;
import it.unisalento.pas2425.bookingservice.dto.reportDto.HourlyBookingReport;
import it.unisalento.pas2425.bookingservice.repositories.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
public class AdminReportRestController {

    @Autowired
    private  ReservationRepository reservationRepository;



    @GetMapping("/hourlyBookings")
    public ResponseEntity<?> getHourlyReport() {
        List<Reservation> reservations = reservationRepository.findAll();

        Map<Integer, List<Reservation>> grouped = reservations.stream()
                .filter(r -> r.getCreatedAt() != null)
                .collect(Collectors.groupingBy(r -> r.getCreatedAt().toInstant()
                        .atZone(ZoneId.systemDefault())
                        .getHour()));

        List<HourlyBookingReport> result = new ArrayList<>();

        for (int hour = 0; hour < 24; hour++) {
            List<Reservation> list = grouped.getOrDefault(hour, Collections.emptyList());
            long count = list.size();
            double total = list.stream()
                    .mapToDouble(r -> r.getTokenUsed() != null ? r.getTokenUsed() : 0.0)
                    .sum();

            result.add(new HourlyBookingReport(hour, count, total));
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/gridReport")
    public ResponseEntity<?> getGridReport() {
        //double gridSize = 0.01; // circa 1 km
        double gridSize = 0.0005 ;//circa 50 m

        List<Reservation> reservations = reservationRepository.findAll().stream()
                .filter(r ->  r.getLatitude() != null && r.getLongitude() != null)
                .collect(Collectors.toList());

        // Raggruppamento per cella
        Map<String, List<Reservation>> grouped = reservations.stream()
                .collect(Collectors.groupingBy(r -> {
                    int latKey = (int) (r.getLatitude() / gridSize);
                    int lonKey = (int) (r.getLongitude() / gridSize);
                    return latKey + "_" + lonKey;
                }));

        List<GridReport> result = new ArrayList<>();

        for (List<Reservation> group : grouped.values()) {
            //calcola il centroide della griglia in base alle coordinate dei membri
            double avgLat = group.stream()
                    .mapToDouble(Reservation::getLatitude)
                    .average()
                    .orElse(0.0);

            double avgLon = group.stream()
                    .mapToDouble(Reservation::getLongitude)
                    .average()
                    .orElse(0.0);

            // quante prenotazioni sono nella griglia
            long count = group.size();

            //quanti token vengono utilizzati in essa
            double totalTokens = group.stream()
                    .mapToDouble(r -> r.getTokenUsed() != null ? r.getTokenUsed() : 0.0)
                    .sum();

            GridReport gridReport = new GridReport();
            gridReport.setLatitude(avgLat);
            gridReport.setLongitude(avgLon);
            gridReport.setReservationCount(count);
            gridReport.setTotalTokens(totalTokens);
            result.add(gridReport);
        }

        return ResponseEntity.ok(result);
    }
}