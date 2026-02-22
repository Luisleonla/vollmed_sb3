package med.voll.api.domain.direccion;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Direccion {
   private String calle;
   private String numero;
   private String complemento;
   private String barrio;
   private String ciudad;
   private String codigo_postal;
   private String estado;

    public Direccion(DatosDireccion datosDireccion) {
        this.calle = datosDireccion.calle();
        this.numero = datosDireccion.numero();
        this.complemento = datosDireccion.complemento();
        this.barrio = datosDireccion.barrio();
        this.ciudad = datosDireccion.ciudad();
        this.codigo_postal = datosDireccion.codigo_postal();
        this.estado = datosDireccion.estado();
    }

    public void actualizarDrieccion(Direccion datos) {
        if(datos.getCalle() != null) {
            this.calle = datos.getCalle();
        }
        if(datos.getNumero() != null) {
            this.numero = datos.getNumero();
        }
        if(datos.getComplemento() != null) {
            this.complemento = datos.getComplemento();
        }
        if(datos.getBarrio() != null) {
            this.barrio = datos.getBarrio();
        }
        if(datos.getCiudad() != null) {
            this.ciudad = datos.getCiudad();
        }
        if(datos.getCodigo_postal() != null) {
            this.codigo_postal = datos.getCodigo_postal();
        }
        if(datos.getEstado() != null) {
            this.estado = datos.getEstado();
        }
    }
}
