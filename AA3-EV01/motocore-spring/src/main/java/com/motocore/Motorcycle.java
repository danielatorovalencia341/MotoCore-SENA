package com.motocore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
// Entidad persistente del módulo Mis motos.
@Entity
public class Motorcycle {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank @Size(max=80) private String brand;
 @NotBlank @Size(max=80) private String model;
 @NotBlank @Pattern(regexp="[A-Za-z0-9-]{3,12}") @Column(unique=true,nullable=false) private String plate;
 @NotNull @PositiveOrZero private Long mileage;
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getBrand(){return brand;} public void setBrand(String brand){this.brand=brand;}
 public String getModel(){return model;} public void setModel(String model){this.model=model;}
 public String getPlate(){return plate;} public void setPlate(String plate){this.plate=plate;}
 public Long getMileage(){return mileage;} public void setMileage(Long mileage){this.mileage=mileage;}
}
