package com.motocore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:mototest","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class MotorcycleTest {
 @Autowired MockMvc mvc;
 @Autowired MotorcycleRepository repository;
 @Test void crudAndValidation() throws Exception {
  repository.deleteAll();
  mvc.perform(get("/motorcycles")).andExpect(status().isOk());
  mvc.perform(post("/motorcycles").param("brand","Yamaha").param("model","FZ").param("plate","ABC123").param("mileage","100")).andExpect(status().is3xxRedirection());
  var moto=repository.findAll().get(0);
  mvc.perform(get("/motorcycles")).andExpect(content().string(org.hamcrest.Matchers.containsString("ABC123")));
  mvc.perform(get("/motorcycles/"+moto.getId()+"/edit")).andExpect(status().isOk());
  mvc.perform(post("/motorcycles").param("id",moto.getId().toString()).param("brand","Yamaha").param("model","FZ").param("plate","ABC123").param("mileage","200")).andExpect(status().is3xxRedirection());
  assertThat(repository.findById(moto.getId()).orElseThrow().getMileage()).isEqualTo(200L);
  mvc.perform(post("/motorcycles").param("brand","Honda").param("model","CB").param("plate","ABC123").param("mileage","1")).andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("motorcycle","plate"));
  mvc.perform(post("/motorcycles").param("brand","Honda").param("model","CB").param("plate","XYZ123").param("mileage","-1")).andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("motorcycle","mileage"));
  assertThat(repository.count()).isEqualTo(1);
  mvc.perform(post("/motorcycles/"+moto.getId()+"/delete")).andExpect(status().is3xxRedirection());
  assertThat(repository.count()).isZero();
 }
}
