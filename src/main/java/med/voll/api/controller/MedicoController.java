package med.voll.api.controller;

import jakarta.validation.Valid;
import med.voll.api.medico.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/medicos")
public class MedicoController {
    @Autowired
    private MedicoRepository repository;

    @PostMapping
    @Transactional
    public void registrar(@RequestBody @Valid DatosRegistroMedico datos) {
        repository.save(new Medico(datos));
    }

    @GetMapping
    public Page<DatosListaMedico> listar(@PageableDefault(size=10, sort={"nombre"}) Pageable paginacion) {
//  En lugar de trabajar con una List, ahora trabajaremos con paginaciones y insertando un argumento en nuestro
//  método del tipo Pageable y usandolo en nuestra request. 
//        return repository.findAll().stream()
//                .map(DatosListaMedico::new)
//                .toList();
        return repository.findAllByActivoTrue(paginacion).map(DatosListaMedico::new);
    }
    @Transactional
    @PutMapping
    public void actualizar(@RequestBody @Valid DatosActualizacionMedico datos) {
        var medico = repository.getReferenceById(datos.id());
        medico.actualizarInformaciones(datos);
        /*
        Al utilizar la anotación Transactional no es necesario realizar un comando para envíar los nuevos datos a
        nuestra base de datos debido a que Spring ya detecta automáticamente la modificación y realiza el proceso
        necesario para realizar la actualización en nuestra base de datos
         */
    }
    @Transactional
    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        var medico = repository.getReferenceById(id);
        medico.eliminar();
    }
}
