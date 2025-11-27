package es.cifpcarlos3;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;

public class Main {

    private static final String RUTA_DAM2 = "lista_alumnado_DAM2.txt";
    private static final String RUTA_DAW1 = "lista_alumnado_DAW1.csv";
    private static final String CARPETA_SALIDA = "salida";

    public static void main(String[] args) {
        try {
            List<Curso> cursos = new ArrayList<>();
            cursos.add(leerCursoDAM2());
            cursos.add(leerCursoDAW1());
            cursos.removeIf(c -> c.getAlumnos().isEmpty());

            Cursos data = new Cursos(cursos);

            Path carpeta = Path.of(CARPETA_SALIDA);
            Files.createDirectories(carpeta);

            guardarBinario(data, carpeta.resolve("cursos.dat"));
            guardarJson(data, carpeta.resolve("cursos.json"));
            guardarXml(data, carpeta.resolve("cursos.xml"));

            System.out.println("=== LECTURA BINARIO ===");
            mostrar(leerBinario(carpeta.resolve("cursos.dat")));

            System.out.println("\n=== LECTURA JSON ===");
            mostrar(leerJson(carpeta.resolve("cursos.json")));

            System.out.println("\n=== LECTURA XML ===");
            mostrar(leerXml(carpeta.resolve("cursos.xml")));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Curso leerCursoDAM2() throws IOException {
        List<Alumno> alumnos = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(Path.of(RUTA_DAM2), StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = r.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) continue;
                String[] p = linea.split(",");
                if (p.length < 5) continue;
                if (p[3].trim().equalsIgnoreCase("Cartagena")) {
                    Alumno a = new Alumno(p[2].trim(), p[1].trim(), Integer.parseInt(p[4].trim()), LocalDateTime.now());
                    alumnos.add(a);
                }
            }
        }
        return new Curso("2DAM", alumnos);
    }

    private static Curso leerCursoDAW1() throws IOException {
        List<Alumno> alumnos = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(Path.of(RUTA_DAW1), StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = r.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) continue;
                String[] p = linea.split(";");
                if (p.length < 5) continue;
                if (p[3].trim().equalsIgnoreCase("Cartagena")) {
                    Alumno a = new Alumno(p[2].trim(), p[1].trim(), Integer.parseInt(p[4].trim()), LocalDateTime.now());
                    alumnos.add(a);
                }
            }
        }
        return new Curso("1DAW", alumnos);
    }

    private static void guardarBinario(Cursos data, Path ruta) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(ruta))) {
            oos.writeObject(data);
        }
    }

    private static Cursos leerBinario(Path ruta) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(ruta))) {
            return (Cursos) ois.readObject();
        }
    }

    private static void guardarJson(Cursos data, Path ruta) throws IOException {
        JsonMapper m = JsonMapper.builder().addModule(new JavaTimeModule()).build();
        m.enable(SerializationFeature.INDENT_OUTPUT);
        Files.writeString(ruta, m.writeValueAsString(data), StandardCharsets.UTF_8);
    }

    private static Cursos leerJson(Path ruta) throws IOException {
        JsonMapper m = JsonMapper.builder().addModule(new JavaTimeModule()).build();
        return m.readValue(Files.readString(ruta), Cursos.class);
    }

    private static void guardarXml(Cursos data, Path ruta) throws IOException {
        XmlMapper m = XmlMapper.builder().addModule(new JavaTimeModule()).build();
        m.enable(SerializationFeature.INDENT_OUTPUT);
        Files.writeString(ruta, m.writeValueAsString(data), StandardCharsets.UTF_8);
    }

    private static Cursos leerXml(Path ruta) throws IOException {
        XmlMapper m = XmlMapper.builder().addModule(new JavaTimeModule()).build();
        return m.readValue(Files.readString(ruta), Cursos.class);
    }

    private static void mostrar(Cursos data) {
        for (Curso c : data.getCursos()) {
            System.out.println(c.getNombre());
            for (Alumno a : c.getAlumnos()) {
                System.out.println("  " + a.getNombre() + " " + a.getApellidos() + " (" + a.getEdad() + ") - " + a.getFechaRegistro());
            }
        }
    }
}
