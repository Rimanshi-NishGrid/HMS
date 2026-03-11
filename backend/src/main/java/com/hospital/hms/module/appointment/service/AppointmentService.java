package com.hospital.hms.module.appointment.service;

import com.hospital.hms.module.appointment.dto.AppointmentRequest;
import com.hospital.hms.module.appointment.dto.AppointmentResponse;
import com.hospital.hms.module.appointment.dto.TimeSlotDto;
import com.hospital.hms.module.appointment.entity.Appointment;
import com.hospital.hms.module.appointment.repository.AppointmentRepository;
import com.hospital.hms.module.doctor.entity.Doctor;
import com.hospital.hms.module.doctor.entity.DoctorSchedule;
import com.hospital.hms.module.doctor.repository.DoctorRepository;
import com.hospital.hms.module.doctor.repository.DoctorScheduleRepository;
import com.hospital.hms.module.patient.entity.Patient;
import com.hospital.hms.module.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final DoctorScheduleRepository scheduleRepository;

    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest request) {
        log.info("Booking appointment for patient: {} with doctor: {}",
                request.getPatientId(), request.getDoctorId());

        // Validate patient
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        // Validate doctor
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        if (!Boolean.TRUE.equals(doctor.getIsAvailable())) {
            throw new RuntimeException("Doctor is not available");
        }

        // Check if slot is available
        if (!isSlotAvailable(doctor.getId(), request.getAppointmentDate(), request.getAppointmentTime())) {
            throw new RuntimeException("Time slot is not available");
        }

        // Check max appointments per day
        Long appointmentCount = appointmentRepository.countAppointmentsByDoctorAndDate(
                doctor.getId(), request.getAppointmentDate());

        if (appointmentCount >= doctor.getMaxAppointmentsPerDay()) {
            throw new RuntimeException("Doctor has reached maximum appointments for this day");
        }

        // Generate consultation number
        String consultationNumber = generateConsultationNumber(patient.getHospital());
        
        // Generate bill number
        String billNumber = generateBillNumber(patient.getHospital());

        // Create appointment
        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(request.getAppointmentDate())
                .appointmentTime(request.getAppointmentTime())
                .consultationNumber(consultationNumber)
                .billNumber(billNumber)
                .status("SCHEDULED")
                .appointmentType(request.getAppointmentType())
                .consultationFee(doctor.getConsultationFee())
                .paymentStatus("PENDING")
                .paymentMethod(request.getPaymentMethod())
                .discountAmount(request.getDiscountAmount() != null ? 
                    BigDecimal.valueOf(request.getDiscountAmount()) : BigDecimal.ZERO)
                .notes(request.getNotes())
                .referredBy(request.getReferredBy())
                .patientCategory(request.getPatientCategory())
                .transactionId(request.getTransactionId())
                .bankName(request.getBankName())
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        log.info("Appointment booked successfully: {}", saved.getId());

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointmentsByHospital(Long hospitalId) {
        List<Appointment> appointments = appointmentRepository.findByPatient_Hospital_IdOrderByAppointmentDateDesc(hospitalId);
        return appointments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    public AppointmentResponse getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        return mapToResponse(appointment);
    }

    public List<AppointmentResponse> getAppointmentsByDoctor(Long doctorId, LocalDate date) {
        List<Appointment> appointments;
        if (date == null) {
            // If no date provided, get all appointments for the doctor
            appointments = appointmentRepository.findByDoctor_Id(doctorId);
        } else {
            // If date provided, filter by date
            appointments = appointmentRepository.findByDoctor_IdAndAppointmentDate(doctorId, date);
        }
        return appointments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getAppointmentsByPatient(Long patientId) {
        List<Appointment> appointments = appointmentRepository.findByPatient_Id(patientId);
        return appointments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TimeSlotDto> getAvailableSlots(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // Get day of week
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        String dayName = dayOfWeek.name();

        // Get doctor's schedule for this day
        List<DoctorSchedule> schedules = scheduleRepository.findByDoctor_IdAndDayOfWeek(
                doctorId, dayName);

        if (schedules.isEmpty()) {
            return new ArrayList<>();
        }

        // Get booked appointments (include SCHEDULED and CONFIRMED for availability check)
        List<Appointment> bookedAppointments = appointmentRepository
                .findByDoctor_IdAndAppointmentDate(doctorId, date);
        List<LocalTime> bookedTimes = bookedAppointments.stream()
                .filter(a -> !"CANCELLED".equals(a.getStatus()) && !"NO_SHOW".equals(a.getStatus()))
                .map(Appointment::getAppointmentTime)
                .collect(Collectors.toList());

        // Generate time slots
        List<TimeSlotDto> timeSlots = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        for (DoctorSchedule schedule : schedules) {
            if (!Boolean.TRUE.equals(schedule.getIsActive())) {
                continue;
            }

            LocalTime currentTime = schedule.getStartTime();
            LocalTime endTime = schedule.getEndTime();
            Integer slotDuration = schedule.getSlotDurationMinutes() != null ?
                    schedule.getSlotDurationMinutes() : 15;

            while (currentTime.isBefore(endTime)) {
                LocalTime slotEnd = currentTime.plusMinutes(slotDuration);

                if (slotEnd.isAfter(endTime)) {
                    break;
                }

                boolean isAvailable = !bookedTimes.contains(currentTime);

                TimeSlotDto slot = TimeSlotDto.builder()
                        .startTime(currentTime)
                        .endTime(slotEnd)
                        .isAvailable(isAvailable)
                        .displayTime(currentTime.format(timeFormatter) + " - " +
                                slotEnd.format(timeFormatter))
                        .build();

                timeSlots.add(slot);
                currentTime = slotEnd;
            }
        }

        return timeSlots;
    }

    @Transactional
    public AppointmentResponse updateAppointmentStatus(Long id, String status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setStatus(status);
        Appointment updated = appointmentRepository.save(appointment);
        log.info("Appointment status updated to: {}", status);

        return mapToResponse(updated);
    }

    @Transactional
    public void cancelAppointment(Long id, String reason) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setStatus("CANCELLED");
        appointment.setCancelledReason(reason);
        appointmentRepository.save(appointment);
        log.info("Appointment cancelled: {}", id);
    }

    private boolean isSlotAvailable(Long doctorId, LocalDate date, LocalTime time) {
        return appointmentRepository.findActiveAppointmentAtSlot(doctorId, date, time).isEmpty();
    }

    private AppointmentResponse mapToResponse(Appointment appointment) {
        Patient patient = appointment.getPatient();
        Doctor doctor = appointment.getDoctor();
        com.hospital.hms.module.hospital.entity.Hospital hospital = patient.getHospital();

        Integer age = null;
        if (patient.getDateOfBirth() != null) {
            age = Period.between(patient.getDateOfBirth(), LocalDate.now()).getYears();
        }

        return AppointmentResponse.builder()
                .id(appointment.getId())
                .patientId(patient.getId())
                .patientUhid(patient.getUhid())
                .patientName(patient.getFirstName() + " " + patient.getLastName())
                .patientPhone(patient.getPhone())
                .patientAddress(patient.getAddress())
                .patientGender(patient.getGender() != null ? patient.getGender().name() : null)
                .patientAge(age)
                .doctorId(doctor.getId())
                .doctorName(doctor.getUser().getFirstName() + " " +
                        doctor.getUser().getLastName())
                .specialization(doctor.getSpecialization())
                .appointmentDate(appointment.getAppointmentDate())
                .appointmentTime(appointment.getAppointmentTime())
                .status(appointment.getStatus())
                .appointmentType(appointment.getAppointmentType())
                .consultationFee(appointment.getConsultationFee())
                .paymentStatus(appointment.getPaymentStatus())
                .paymentMethod(appointment.getPaymentMethod())
                .discountAmount(appointment.getDiscountAmount())
                .notes(appointment.getNotes())
                .cancelledReason(appointment.getCancelledReason())
                .consultationNumber(appointment.getConsultationNumber())
                .billNumber(appointment.getBillNumber())
                .referredBy(appointment.getReferredBy())
                .patientCategory(appointment.getPatientCategory())
                .transactionId(appointment.getTransactionId())
                .bankName(appointment.getBankName())
                .hospitalName(hospital.getHospitalName())
                .hospitalAddress(hospital.getAddress())
                .hospitalCity(hospital.getCity())
                .hospitalState(hospital.getState())
                .hospitalPincode(hospital.getPincode())
                .hospitalContactNumber(hospital.getContactNumber())
                .build();
    }

    private synchronized String generateConsultationNumber(com.hospital.hms.module.hospital.entity.Hospital hospital) {
        // Get first 3 letters of hospital name in uppercase
        String hospitalName = hospital.getHospitalName();
        String prefix = hospitalName.length() >= 3 ? 
            hospitalName.substring(0, 3).toUpperCase() : 
            hospitalName.toUpperCase();
        
        // Get current year
        int currentYear = LocalDate.now().getYear();
        
        // Create prefix pattern for current year: YAS-2026-
        String yearPrefix = String.format("%s-%d-", prefix, currentYear);
        
        // Find the maximum consultation number with this prefix
        String maxConsultationNumber = appointmentRepository.findMaxConsultationNumberByPrefix(yearPrefix);
        
        long nextNumber = 1;
        if (maxConsultationNumber != null && !maxConsultationNumber.isEmpty()) {
            // Extract the number part from the consultation number (e.g., "YAS-2026-00013" -> 13)
            try {
                String numberPart = maxConsultationNumber.substring(maxConsultationNumber.lastIndexOf('-') + 1);
                nextNumber = Long.parseLong(numberPart) + 1;
            } catch (Exception e) {
                // If parsing fails, fallback to counting + 1
                Long count = appointmentRepository.countAppointmentsByYear(currentYear);
                nextNumber = (count != null ? count : 0L) + 1;
            }
        }
        
        // Format: YAS-2026-00001
        return String.format("%s-%d-%05d", prefix, currentYear, nextNumber);
    }

    private synchronized String generateBillNumber(com.hospital.hms.module.hospital.entity.Hospital hospital) {
        // Get first 3 letters of hospital name in uppercase
        String hospitalName = hospital.getHospitalName();
        String prefix = hospitalName.length() >= 3 ? 
            hospitalName.substring(0, 3).toUpperCase() : 
            hospitalName.toUpperCase();
        
        // Get current year
        int currentYear = LocalDate.now().getYear();
        
        // Create prefix pattern for current year: YAS-B-2026-
        String yearPrefix = String.format("%s-B-%d-", prefix, currentYear);
        
        // Find the maximum bill number with this prefix
        String maxBillNumber = appointmentRepository.findMaxBillNumberByPrefix(yearPrefix);
        
        long nextNumber = 1;
        if (maxBillNumber != null && !maxBillNumber.isEmpty()) {
            // Extract the number part from the bill number (e.g., "YAS-B-2026-00013" -> 13)
            try {
                String numberPart = maxBillNumber.substring(maxBillNumber.lastIndexOf('-') + 1);
                nextNumber = Long.parseLong(numberPart) + 1;
            } catch (Exception e) {
                // If parsing fails, start from 1
                nextNumber = 1;
            }
        }
        
        // Format: YAS-B-2026-00001
        return String.format("%s-B-%d-%05d", prefix, currentYear, nextNumber);
    }


    @Transactional(readOnly = true)
    public com.hospital.hms.module.appointment.dto.AppointmentStatsResponse getAppointmentStats(Long hospitalId) {
        Long total = appointmentRepository.countByPatient_Hospital_Id(hospitalId);
        Long scheduled = appointmentRepository.countByHospitalAndStatus(hospitalId, "SCHEDULED");
        Long inProgress = appointmentRepository.countByHospitalAndStatus(hospitalId, "IN_PROGRESS");
        Long completed = appointmentRepository.countByHospitalAndStatus(hospitalId, "COMPLETED");
        Long cancelled = appointmentRepository.countByHospitalAndStatus(hospitalId, "CANCELLED");

        Long cash = appointmentRepository.countByHospitalAndPaymentMethod(hospitalId, "CASH");
        Long online = appointmentRepository.countByHospitalAndPaymentMethod(hospitalId, "UPI");
        Long card = appointmentRepository.countByHospitalAndPaymentMethod(hospitalId, "CARD");
        Long insurance = appointmentRepository.countByHospitalAndPaymentMethod(hospitalId, "INSURANCE");

        return com.hospital.hms.module.appointment.dto.AppointmentStatsResponse.builder()
                .totalAppointments(total != null ? total : 0L)
                .scheduledAppointments(scheduled != null ? scheduled : 0L)
                .inProgressAppointments(inProgress != null ? inProgress : 0L)
                .completedAppointments(completed != null ? completed : 0L)
                .cancelledAppointments(cancelled != null ? cancelled : 0L)
                .cashPayments(cash != null ? cash : 0L)
                .onlinePayments(online != null ? online : 0L)
                .cardPayments(card != null ? card : 0L)
                .insurancePayments(insurance != null ? insurance : 0L)
                .build();
    }

    // Get all unique patients for a doctor
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getPatientsByDoctor(Long doctorId) {
        List<Appointment> appointments = appointmentRepository.findByDoctor_Id(doctorId);
        
        // Get unique patients and return their latest appointment
        return appointments.stream()
                .collect(Collectors.groupingBy(
                    a -> a.getPatient().getId(),
                    Collectors.maxBy((a1, a2) -> a1.getAppointmentDate().compareTo(a2.getAppointmentDate()))
                ))
                .values()
                .stream()
                .filter(opt -> opt.isPresent())
                .map(opt -> mapToResponse(opt.get()))
                .collect(Collectors.toList());
    }

}
