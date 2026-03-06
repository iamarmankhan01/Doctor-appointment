package com.doctor_service.controller;

import com.doctor_service.entity.Doctor;
import com.doctor_service.entity.DoctorAppointmentSchedule;
import com.doctor_service.entity.TimeSlots;
import com.doctor_service.repository.DoctorRepository;
import com.doctor_service.service.S3Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private S3Service s3Service;

    @PostMapping("/create-profile")
    public ResponseEntity<Doctor> createDoctor(@RequestBody Doctor doctor){
        if(doctor.getAppointmentSchedules() != null){
            for(DoctorAppointmentSchedule schedule : doctor.getAppointmentSchedules()){
                schedule.setDoctor(doctor);

                if(schedule.getTimeSlots() != null){
                    for (TimeSlots timeSlots: schedule.getTimeSlots()){
                        timeSlots.setDoctorAppointmentSchedule(schedule);
                    }
                }
            }
        }
        Doctor saveDoctor = doctorRepository.save(doctor);
        return new ResponseEntity<>(saveDoctor,HttpStatus.CREATED);
    }

        @PostMapping("/upload")
        public ResponseEntity<String> uploadImage(
                @RequestParam("file") MultipartFile file,
                @RequestParam long doctorId

        ) throws IOException {

            String imageUrl = s3Service.uploadFile(file);
            Doctor doctor = doctorRepository.findById(doctorId).get();
            doctor.setUrl(imageUrl);
            doctorRepository.save(doctor);
            return ResponseEntity.ok(imageUrl);

    }
}




