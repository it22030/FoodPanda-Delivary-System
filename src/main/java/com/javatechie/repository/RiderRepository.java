package com.javatechie.repository;

import com.javatechie.model.Rider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RiderRepository extends JpaRepository<Rider, String> {
    List<Rider> findByStatus(String status);
}
