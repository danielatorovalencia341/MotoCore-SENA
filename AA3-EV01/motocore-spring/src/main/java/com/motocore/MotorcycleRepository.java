package com.motocore;
import org.springframework.data.jpa.repository.JpaRepository;
// Spring Data administra las operaciones de persistencia.
public interface MotorcycleRepository extends JpaRepository<Motorcycle,Long> {
 boolean existsByPlate(String plate);
 boolean existsByPlateAndIdNot(String plate,Long id);
}
