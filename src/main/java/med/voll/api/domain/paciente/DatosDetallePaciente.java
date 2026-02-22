package med.voll.api.domain.paciente;

import med.voll.api.domain.direccion.Direccion;

public record DatosDetallePaciente(
        Long id,
        String nombre,
        String correo,
        String documentoIdentidad,
        String telefono,
        Direccion direccion
) {
    public DatosDetallePaciente(Paciente datos) {
        this(
                datos.getId(),
                datos.getNombre(),
                datos.getEmail(),
                datos.getDocumentoIdentidad(),
                datos.getTelefono(),
                datos.getDireccion()
        );
    }
}
