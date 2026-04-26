package com.example.appointmentservice.controller;

import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final RestTemplate restTemplate;

    @PostMapping
    public ResponseEntity<?> createAppointment(@RequestBody Appointment appointment) {
        try {
            // Kiểm tra Bệnh nhân từ patient-service
            String patientUrl = "http://patient-service/api/v1/patients/" + appointment.getPatientId();
            restTemplate.getForEntity(patientUrl, Object.class);

            // Kiểm tra Bác sĩ từ doctor-service
            String doctorUrl = "http://doctor-service/api/v1/doctors/" + appointment.getDoctorId();
            restTemplate.getForEntity(doctorUrl, Object.class);

            // Nếu cả hai đều hợp lệ (không throw Exception), tiến hành lưu lịch khám
            Appointment savedAppointment = appointmentRepository.save(appointment);
            return new ResponseEntity<>(savedAppointment, HttpStatus.CREATED);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Bệnh nhân hoặc Bác sĩ không tồn tại hoặc Service không khả dụng.");
        }
    }
}
