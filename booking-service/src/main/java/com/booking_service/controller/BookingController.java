package com.booking_service.controller;


import com.booking_service.client.DoctorClient;
import com.booking_service.client.PatientClient;
import com.booking_service.dto.Doctor;
import com.booking_service.dto.DoctorAppointmentSchedule;
import com.booking_service.entity.BookingConfirmation;
import com.booking_service.repository.BookingConfirmationRepository;
import com.doctor_service.entity.TimeSlots;
import com.patient_service.entity.Patient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/booking")
public class BookingController {

    @Autowired
    private DoctorClient doctorClient;

    @Autowired
    private PatientClient patientClient;

    @Autowired
    private BookingConfirmationRepository bookingConfirmationRepository;

    // Example: http://localhost:8083/api/v1/booking/book?doctorId=1&patientId=1
    @GetMapping("/book")
    public Long bookAppointment(
            @RequestParam Long doctorId,
            @RequestParam Long patientId,
            @RequestParam LocalDate date,
            @RequestParam LocalTime time,
            @RequestParam String clinicName,
            @RequestParam float amount

    ) {
        Patient p = patientClient.getPatientById(patientId);
        Doctor d = doctorClient.getDoctorById(doctorId);

        BookingConfirmation bookingConfirmation = new BookingConfirmation();
        bookingConfirmation.setDoctorName(d.getName());
        List<DoctorAppointmentSchedule> appointmentSchedules = d.getAppointmentSchedules();
        for(DoctorAppointmentSchedule app:appointmentSchedules){
            LocalDate localDate = app.getDate();
            if(localDate.isEqual(date)) {
                List<TimeSlots> timeSlots = app.getTimeSlots();
                for (TimeSlots t : timeSlots) {
                    if(t.getTime().equals(time)){
                        bookingConfirmation.setDate(date);
                        bookingConfirmation.setTime(time);
                    }
                }
            }
        }

        bookingConfirmation.setPatientName(p.getName());
        bookingConfirmation.setAddress(d.getAddress());
        bookingConfirmation.setAmount(amount);
        bookingConfirmation.setClinic_Name(clinicName);
        //Save Booking Confirmation
        BookingConfirmation saveBookingConfirmation = bookingConfirmationRepository.save(bookingConfirmation);

        return saveBookingConfirmation.getId();
    }


    @GetMapping("/getBookingById")
    public BookingConfirmation getBookingById(
            @RequestParam long bookingId
    ){
        return bookingConfirmationRepository.findById(bookingId).get();
    }

    @PutMapping("/update-booking")
    public String updateBookingStatus(@RequestParam long bookingId){
        BookingConfirmation bookingConfirmation = bookingConfirmationRepository.findById(bookingId).get();
        bookingConfirmation.setStatus(true);
        BookingConfirmation updated = bookingConfirmationRepository.save(bookingConfirmation);
        return "Updated";

    }

}