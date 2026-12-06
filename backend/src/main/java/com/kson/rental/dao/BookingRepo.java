package com.kson.rental.dao;

import com.kson.rental.entities.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepo extends JpaRepository<Booking, Long> {

    List<Booking> findAllByUserId(Long id);

    List<Booking> findByActive(boolean active);
}
