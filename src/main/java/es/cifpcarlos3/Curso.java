package es.cifpcarlos3;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Curso implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String nombre;
    private List<Alumno> alumnos;
}
