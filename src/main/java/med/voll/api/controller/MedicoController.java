package med.voll.api.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import med.voll.api.domain.medico.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/medicos")
@SecurityRequirement(name = "bearer-key")
public class MedicoController {
    @Autowired
    private MedicoRepository repository;

    /*
   Ak momento de ejecutar el método registrar, es necesario devolver tres elementos como respuesta a nuestra página,
   los cuales serían el código 201, el body con los datos nuevos registrados y el headerLocation que es la url en donde
   se encontrará este nuevo elemento creado.
     */
    @PostMapping
    @Transactional
    public ResponseEntity registrar(@RequestBody @Valid DatosRegistroMedico datos, UriComponentsBuilder uriComponentsBuilder) {
        var medico = new Medico(datos);
        repository.save(medico);
        var uri = uriComponentsBuilder.path("/medicos/{id}").buildAndExpand(medico.getId()).toUri();
        return ResponseEntity.created(uri).body(new DatosDetalleMedico(medico));
    }

    /*
    Para mejorar el manejo de respuestas de nuestra página, también cambiaremos el método listar para que devuelva un
    ResponseEntity que en principio manejará el tipo de dato Page mediante generics.
     */
    @GetMapping
    public ResponseEntity<Page<DatosListaMedico>>  listar(@PageableDefault(size=10, sort={"nombre"}) Pageable paginacion) {
//  En lugar de trabajar con una List, ahora trabajaremos con paginaciones y insertando un argumento en nuestro
//  método del tipo Pageable y usandolo en nuestra request. 
//        return repository.findAll().stream()
//                .map(DatosListaMedico::new)
//                .toList();
        var page = repository.findAllByActivoTrue(paginacion).map(DatosListaMedico::new);
        return ResponseEntity.ok(page);
    }
    /*
        Al utilizar la anotación Transactional no es necesario realizar un comando para envíar los nuevos datos a
        nuestra base de datos debido a que Spring ya detecta automáticamente la modificación y realiza el proceso
        necesario para realizar la actualización en nuestra base de datos
         */
    /*
    El uso de ResponseEntity, además de confirmar que la acción se ha realizado, sirve para devolver los datos
    registrados con éxito.
     */
    @Transactional
    @PutMapping
    public ResponseEntity actualizar(@RequestBody @Valid DatosActualizacionMedico datos) {
        var medico = repository.getReferenceById(datos.id());
        medico.actualizarInformaciones(datos);
        return ResponseEntity.ok(new DatosDetalleMedico(medico));
    }
    /*
    Anteriormente este metodo era de una clase tipo void y entregaba una request 200, pero la hemos modificado para
    seguir mejores practicas y devolver una del tipo 204
     */
    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity eliminar(@PathVariable Long id) {
        var medico = repository.getReferenceById(id);
        medico.eliminar();
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}")
//    @Secured("ROLE_ADMIN")    Línea especial para indicar que este mapeo esta autorizado solo para ciertos roles
    public ResponseEntity detallar(@PathVariable Long id) {
        var medico = repository.getReferenceById(id);
        return ResponseEntity.ok(new DatosDetalleMedico(medico));
    }
}
