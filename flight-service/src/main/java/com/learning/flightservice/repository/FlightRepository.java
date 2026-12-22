package com.learning.flightservice.repository;

import com.learning.flightservice.entity.Flight;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {

  List<Flight> findByOriginAndDestination(String origin, String destination);

  @Query("""
              select f from Flight f
              left join fetch f.crewAssignments a
      """)
  List<Flight> findAllWithCrew();

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select f from Flight f where f.id = :id")
  Optional<Flight> findByIdForUpdate(@Param("id") Long id);

  @Query("select f.id from Flight f where f.crewScheduleSynced = false")
  List<Long> findUnsyncedFlightIds();

}
