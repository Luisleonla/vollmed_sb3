


## Error en la migración
Para evitar errores correspondientes a la ejecución de migration. Será necesario en todo momento detener la aplicación para que Flyway no ejecute las modificaciones antes de que el archivo este completo. Sin embargo, si omitimos detener la aplicación, deberemos seguir los pasos a continuación:
 1. Validar que nos ha aparecido el siguiente error:
    >```Java
    >Exception encountered during context initialization - cancelling refresh attempt: org.springframework.beans.factory.BeanCreationException: Error creating bean with name 'flywayInitializer' defined in class path resource [org/springframework/boot/autoconfigure/flyway/FlywayAutoConfiguration$FlywayConfiguration.class]: Validate failed: Migrations have failed validation
 2. Ejecutar el siguiente comando en la consola
    >  ```Java 
    > delete from flyway_schema_history where success = 0;
 3. Verificar que no se hayan creado tablas puesto de ser este el caso, debemos eliminarlas para que no se originen conflictos al momento de que se ejecute todo el programa e intente crear nuevamente las tablas. Esto lo lograremos con el siguiente comando:
    > ```java
    > drop database vollmed_api;
    > create database vollmed_api;
    > ```
 
## Formato de lenguaje en la paginación
Considerando que al obtener los elementos de nuestra base de datos y que estos sean guardados en una colección de gel tipo `pageable`, podemos usar los metodos `page`, `size`y `order`, podemos crear una formatación para cambiar el idioma, al cambiar los parametros de las siguientes propiedades:
```java
spring.data.web.pageable.page-parameter=pagina
spring.data.web.pageable.size-parameter=tamano
spring.data.web.sort.sort-parameter=orden
```

El warning mostrado en el video anterior ocurre porque en el momento de la grabación del curso, los estándares de envíos de Pages desde el Back hacia el Front están cambiando. Existe una solución para eliminarlo, aunque necesitamos agregar código para ello. Les comparto los pasos a seguir para poder deshacerse de este warning:

En nuestro pom.xml, debemos agregar la siguiente dependencia:
```java
<dependency>
     <groupId>org.springframework.boot</groupId>
     <artifactId>spring-boot-starter-hateoas</artifactId>
 </dependency>
```

Luego debemos crear una clase nueva que sirve para convertir nuestro DTO DatosListaMedico (que es el DTO que devolvemos en formato Page) en un EntityModel. Esta clase tiene relación con el Médico, por lo tanto, inicialmente podemos colocarla dentro de la carpeta medico. Más detalles en los comentarios del código fuente:
```java
import lombok.NonNull;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component // La anotación @Component indica que esta clase es un bean de Spring y se registrará automáticamente en el contexto de la aplicación.
public class DatosListaMedicoModelAssembler implements RepresentationModelAssembler<DatosListaMedico, EntityModel<DatosListaMedico>> {

    // El metodo toModel convierte una instancia de DatosListaMedico en un EntityModel, 
    // que es una representación envolvente que proporciona una estructura estable para el JSON y puede incluir links adicionales.
     @Override
     @NonNull
     public EntityModel<DatosListaMedico> toModel(@NonNull DatosListaMedico datosListaMedico) {
         return EntityModel.of(datosListaMedico);
     }
}
```

Dentro del MedicoController tenemos que agregar unos atributos nuevos:
```java
//En la seccion de imports:
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;

//Dentro de MedicoController
@Autowired // PagedResourcesAssembler se usa para convertir una Page en un PagedModel.
private PagedResourcesAssembler<DatosListaMedico> pagedResourcesAssembler;
@Autowired // Inyectamos nuestro DatosListaMedicoModelAssembler para convertir DatosListaMedico en EntityModel.
private DatosListaMedicoModelAssembler datosListaMedicoModelAssembler;
```

Y finalmente, tenemos que hacer un cambio dentro de nuestro método listar():
```java
@GetMapping
public PagedModel<EntityModel<DatosListaMedico>> listar(@PageableDefault(size = 10, sort = {"nombre"}) Pageable paginacion) {
Page<DatosListaMedico> pagina = repository.findAll(paginacion).map(DatosListaMedico::new);
// Usamos el pagedResourcesAssembler y el datosListaMedicoModelAssembler para convertir la Page en un PagedModel.
// Esto garantiza que cada objeto DatosListaMedico sea envuelto en un EntityModel, proporcionando una estructura JSON estable y permitiendo añadir links adicionales.
return pagedResourcesAssembler.toModel(pagina, datosListaMedicoModelAssembler);
```

Realizando estos cambios en el código hace con que deje de aparecer el warning en nuestro Logcat, ya que hemos adaptado el código a los nuevos modelos utilizados de JSON para compartir Pages con el Front-End. Tengan en cuenta que, dentro de este curso, el instructor continuó con el warning para no agregar todas esas líneas de código que no tienen una relación directa con la creación de CRUDs. Caso decidan continuar con esta implementación, consideren que van a ver diferencias entre las devoluciones que hacemos en el método listar, ya que cambiamos un Page por un PagedModel.

A efectos de comparación, el JSON que recibe el Front-End sin la corrección de este Para saber más es el siguiente:
```json
{
"content": [
{
"id": 1,
"nombre": "Bruno Ellerbach",
"email": "bruno.ellerbach@voll.med",
"documento": "123456",
"especialidad": "ORTOPEDIA"
}
],
"pageable": {
"pageNumber": 0,
"pageSize": 10,
"sort": {
"empty": false,
"sorted": true,
"unsorted": false
},
"offset": 0,
"paged": true,
"unpaged": false
},
"last": true,
"totalElements": 1,
"totalPages": 1,
"first": true,
"size": 10,
"number": 0,
"sort": {
"empty": false,
"sorted": true,
"unsorted": false
},
"numberOfElements": 1,
"empty": false
}
```

Mientras que el JSON recibido luego de la corrección se ve similar a este:
```json
{
"_embedded": {
"datosListaMedicoList": [
{
"id": 1,
"nombre": "Bruno Ellerbach",
"email": "bruno.ellerbach@voll.med",
"documento": "123456",
"especialidad": "ORTOPEDIA"
}
]
},
"_links": {
"self": {
"href": "http://localhost:8080/medicos?page=0&size=10&sort=nombre,asc"
}
},
"page": {
"size": 10,
"totalElements": 1,
"totalPages": 1,
"number": 0
}
}
```
## Mensajes de error en las validaciones
Es posible configurar nuestros propios mensajes de error al momento de que nuestras validaciones fallas, para lo cual tenemos las siguientes dos opciones:
* Pasar el mensaje deseado como argumento de nuestra anotación: `@NotBlank(message="descripcion-deseada")`
* Crear un documento en donde crearemos estas configuraciones como en el archivo de este proyecto `ValidationMessages.properties` y después pasando las llaves como argumentos de las anotaciones: `@NotBlank(message="{llave.mensaje}")` 

## Enlazar o subir nuestro proyecto a un servidor dado

Después de haber creado el archivo .jar al ejecutar package encontrado en la carpeta Lifecycle de maven y que se compruebe que los test pasan por completo y que el programa no tiene ningún error. El proceso para subir nuestro proyecto por medio de la consola es el siguiente:
Nos posicionamos en la ubicación de nuestro proyecto dentro de nuestra consola y validamos que tengamos java instalado así como su version con el comando `java --version`. Posteriormente vamos a ejecutar el archivo jar con el comando `java -jar .\target\"nombre-del-proyecto"-0.0.1-SNAPSHOT.jar`.
Con esto notaremos que al ejecutarse uno de los logs indica: *No active profile set, falling back to 1 default progile: "default"*.
Esto indica que ejecutará directamente nuestro archivo `application.properties` lo cual no deseamos pues tendrán acceso a nuestros valores de desarrollo. Por lo que requerimos pasarle como parametro el perfil con el que deseamos que se ejecute, para lo cual debemos modificar el comando anterior usado en la consola por el siguiente: `java -jar .\target\"nombre-del-proyecto"-0.0.1-SNAPSHOT.jar --spring.progiles.active=prod`

Sin embargo nuestro application-pro.properties debe de manejar variables de entorno como una medida de seguridad por lo que aún no conoce cuales son los datos para loggearse. Por ende volveremos a modificar el comando añadiendo al final dichas variables de la siguiente forma: `--DATASOURCE_URL="ruta-de-la-base-de-datos" --DATASOURCE_USERNAME="ruta-de-la-db" --DATASOURCE_PASSWORD="password"`

Como nota adicional hay que mencionar que la ruta al trabajar en nuestros servidores se ve como `jdbc:mysql://localhost/**` sin embargo al momento de trabajar con una página en producción se deberá cambiar ese `localhost` por la dirección IP del proyecto.

## Uso de empaquetado .war
En este curso el empzquetado utilizado fue del tipo jar, sin embargo en caso de querer usar war, deberemos hacer los siguientes cambios en el archivo por:
```java
    <name>api</name> 
    <packaging>war</packaging>//Agregar esta etiqueta después del name
```
Y agregar la dependencia:
```java
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-tomcat</artifactId>
  <scope>provided</scope>
</dependency>
```

Así mismo en la clase `ApiApplication` indicar su erencia de la clase `SpringBootServletInitializar` y sobreescribir el método `configure`:
```java
@SpringBootApplication
public class ApiApplication extends SpringBootServletInitializer {
 
  @Override
  protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
    return application.sources(ApiApplication.class);
  }
 
  public static void main(String[] args) {
    SpringApplication.run(ApiApplication.class, args);
  }
}
```

## Creación de imágenes nativas
Para la creación de imagenes nativas es importante considerar que debemos tener instalado Visual Studio y descargar GraalVM con las respectivas consideraciones que cada tecnología requiere(revisar documentación).
Tendremos que incluir en nuestro archivo pom de nuestro proyecto el siguiente plugin:
```java
<plugin>
  <groupId>org.graalvm.buildtools</groupId>
  <artifactId>native-maven-plugin</artifactId>
</plugin>
```

Y una vez que tengamos todo listo usar el siguiente comando en la terminal: `mvnw.cmd -Pnative native:compile`
El siguiente pasa denmorará bastante tiempo pues esta realizando un archivo binario y una vez que esté listo lo podremos encontrar en la carpeta target nombrado igual al archivo .jar. 
Para ejecutarlo debemos utilizar el siguiente comando en la terminal: `.\target\api.exe`