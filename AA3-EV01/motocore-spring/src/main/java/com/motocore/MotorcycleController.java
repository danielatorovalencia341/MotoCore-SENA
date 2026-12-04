package com.motocore;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class MotorcycleController {
 private final MotorcycleRepository repository;
 public MotorcycleController(MotorcycleRepository repository){this.repository=repository;}
 // Presenta el listado y el formulario de registro.
 @GetMapping({"/","/motorcycles"})
 public String list(Model model){return page(model,new Motorcycle());}
 @GetMapping("/motorcycles/{id}/edit")
 public String edit(@PathVariable Long id,Model model){return page(model,find(id));}
 private Motorcycle find(Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 private String page(Model model,Motorcycle motorcycle){
  model.addAttribute("motorcycles",repository.findAll());
  if(!model.containsAttribute("motorcycle"))model.addAttribute("motorcycle",motorcycle);
  return "motorcycles";
 }
 // Valida los campos antes de guardar y evita placas repetidas.
 @PostMapping("/motorcycles")
 public String save(@Valid @ModelAttribute Motorcycle motorcycle,BindingResult errors,Model model){
  if(motorcycle.getId()!=null)find(motorcycle.getId());
  if(!errors.hasErrors()){
   motorcycle.setPlate(motorcycle.getPlate().toUpperCase(Locale.ROOT));
   boolean duplicate=motorcycle.getId()==null?repository.existsByPlate(motorcycle.getPlate()):repository.existsByPlateAndIdNot(motorcycle.getPlate(),motorcycle.getId());
   if(duplicate)errors.rejectValue("plate","duplicate","La placa ya está registrada");
  }
  if(errors.hasErrors())return page(model,motorcycle);
  repository.save(motorcycle);
  return "redirect:/motorcycles";
 }
 @PostMapping("/motorcycles/{id}/delete")
 public String delete(@PathVariable Long id){repository.delete(find(id));return "redirect:/motorcycles";}
}
