package med.voll.api.domain.medico;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import med.voll.api.domain.direccion.DatosDireccion;

public record DatosRegistroMedico(
        /*
        Contamos con las anotaciones @NotNull y @NotBlank para poder validar si un dato recibido no existe (NotNull) o
        bien, que no se envío el atributo con un valor en blanco (NotBlank). Sin embargo para poder resumirlo. Se puede
        dejar unicamente como NotBlank pues esta anotación hace ambas validaciones
         */
        @NotBlank(message = "{nombre.obligatorio}") String nombre,
        @NotBlank(message = "Email es obligatorio") @Email String email, //Configuración de mensaje del Validation
        @NotBlank String telefono,
        @NotBlank @Pattern(regexp = "\\d{7,9}") String documento,
        @NotNull Especialidad especialidad,
        @NotNull @Valid DatosDireccion direccion
) {
}
