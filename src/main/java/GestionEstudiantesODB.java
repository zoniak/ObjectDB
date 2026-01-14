
import Entity.*;
import jakarta.persistence.*;
import java.util.List;
import java.util.Date;

public class GestionEstudiantesODB {

    private static final String DB_FILE = "estudiantes.odb";

    public static void main(String[] args) {
        System.out.println("=== DEMOSTRACIÓN DE OBJECTDB ===\n");

        // Limpiar base de datos anterior para la demo
        //SI ES LA PRIMERA VEZ QUE EJECUTAS ESTO COMENTA LA LINEA 18
        limpiarBaseDatos();

        // 1. Crear y persistir objetos
        System.out.println("1. CREANDO ESTUDIANTES Y DATOS...");
        crearDatosIniciales();

        // 2. Consultas básicas
        System.out.println("\n2. CONSULTAS BÁSICAS:");
        consultasBasicas();

        // 3. Consultas con relaciones
        System.out.println("\n3. CONSULTAS CON RELACIONES:");
        consultasConRelaciones();

        // 4. Actualización de objetos
        System.out.println("\n4. ACTUALIZACIÓN DE DATOS:");
        actualizarDatos();

        // 5. Consultas avanzadas con JPQL
        System.out.println("\n5. CONSULTAS AVANZADAS (JPQL):");
        consultasAvanzadas();

        // 6. Eliminación
        System.out.println("\n6. ELIMINACIÓN DE DATOS:");
        eliminarDatos();

        System.out.println("\n=== FIN DE LA DEMOSTRACIÓN ===");
    }

    // Método auxiliar para obtener EntityManager
    private static EntityManager getEntityManager() {
        EntityManagerFactory emf =
                Persistence.createEntityManagerFactory(DB_FILE);
        return emf.createEntityManager();
    }

    // 1. Crear datos iniciales
    private static void crearDatosIniciales() {
        EntityManager em = getEntityManager();
        em.getTransaction().begin();

        // Crear cursos
        Curso java = new Curso("Programación Java", "PROG-101", 6);
        Curso bd = new Curso("Bases de Datos", "BD-201", 6);
        Curso web = new Curso("Desarrollo Web", "WEB-301", 4);

        em.persist(java);
        em.persist(bd);
        em.persist(web);

        // Crear estudiantes
        Estudiante ana = new Estudiante("Ana", "García López",
                "ana@ejemplo.com", new Date(2000, 5, 15));
        Estudiante carlos = new Estudiante("Carlos", "Martínez Ruiz",
                "carlos@ejemplo.com", new Date(2001, 8, 22));
        Estudiante lucia = new Estudiante("Lucía", "Fernández Torres",
                "lucia@ejemplo.com", new Date(2000, 11, 3));

        // Inscribir en cursos (relación Many-to-Many)
        ana.inscribirEnCurso(java);
        ana.inscribirEnCurso(bd);
        carlos.inscribirEnCurso(java);
        carlos.inscribirEnCurso(web);
        lucia.inscribirEnCurso(bd);
        lucia.inscribirEnCurso(web);

        // Agregar calificaciones (relación One-to-Many)
        ana.agregarCalificacion(new Calificacion("Java", 8.5, new Date()));
        ana.agregarCalificacion(new Calificacion("Bases de Datos", 9.0, new Date()));
        carlos.agregarCalificacion(new Calificacion("Java", 7.5, new Date()));
        carlos.agregarCalificacion(new Calificacion("Web", 8.0, new Date()));
        lucia.agregarCalificacion(new Calificacion("Bases de Datos", 9.5, new Date()));
        lucia.agregarCalificacion(new Calificacion("Web", 8.8, new Date()));

        em.persist(ana);
        em.persist(carlos);
        em.persist(lucia);

        em.getTransaction().commit();
        em.close();

        System.out.println("✓ Creados 3 estudiantes, 3 cursos y 6 calificaciones");
    }

    // 2. Consultas básicas
    private static void consultasBasicas() {
        EntityManager em = getEntityManager();

        // Obtener todos los estudiantes
        TypedQuery<Estudiante> query =
                em.createQuery("SELECT e FROM Estudiante e", Estudiante.class);
        List<Estudiante> estudiantes = query.getResultList();

        System.out.println("Todos los estudiantes:");
        estudiantes.forEach(e -> System.out.println("  - " + e));

        em.close();
    }

    // 3. Consultas con relaciones
    private static void consultasConRelaciones() {
        EntityManager em = getEntityManager();

        // Buscar estudiante por ID y navegar sus relaciones
        Estudiante est = em.find(Estudiante.class, 1L);

        if (est != null) {
            System.out.println("Estudiante: " + est.getNombre() + " " + est.getApellidos());
            System.out.println("Calificaciones:");
            est.getCalificaciones().forEach(c -> System.out.println("  - " + c));
            System.out.println("Cursos inscritos:");
            est.getCursos().forEach(c -> System.out.println("  - " + c));
        }

        em.close();
    }

    // 4. Actualizar datos
    private static void actualizarDatos() {
        EntityManager em = getEntityManager();
        em.getTransaction().begin();

        // Buscar estudiante y actualizar
        Estudiante est = em.find(Estudiante.class, 1L);
        if (est != null) {
            System.out.println("Antes: " + est.getEmail());
            est.setEmail("ana.nueva@ejemplo.com");

            // ObjectDB detecta automáticamente el cambio
            em.getTransaction().commit();
            System.out.println("Después: " + est.getEmail());
        } else {
            em.getTransaction().rollback();
        }

        em.close();
    }

    // 5. Consultas avanzadas con JPQL
    private static void consultasAvanzadas() {
        EntityManager em = getEntityManager();

        // Estudiantes con promedio mayor a 8.0
        // En ObjectDB, calculamos el promedio en Java en lugar de subconsulta
        TypedQuery<Estudiante> query = em.createQuery(
                "SELECT e FROM Estudiante e", Estudiante.class);

        List<Estudiante> mejoresEstudiantes = query.getResultList().stream()
                .filter(e -> e.calcularPromedio() > 8.0)
                .toList();

        System.out.println("Estudiantes con promedio > 8.0:");
        mejoresEstudiantes.forEach(e ->
                System.out.printf("  - %s: %.2f%n", e.getNombre(), e.calcularPromedio()));

        // Cursos con más de 1 estudiante
        // ObjectDB tiene limitaciones con SIZE() en relaciones Many-to-Many
        // Filtramos en Java después de recuperar los datos
        TypedQuery<Curso> query2 = em.createQuery(
                "SELECT c FROM Curso c", Curso.class);

        List<Curso> cursosPopulares = query2.getResultList().stream()
                .filter(c -> c.getEstudiantes().size() > 1)
                .toList();

        System.out.println("\nCursos con más de 1 estudiante:");
        cursosPopulares.forEach(c -> System.out.println("  - " + c));

        // Búsqueda por nombre usando LIKE (esto SÍ funciona bien)
        TypedQuery<Estudiante> query3 = em.createQuery(
                "SELECT e FROM Estudiante e WHERE e.nombre LIKE :patron",
                Estudiante.class);
        query3.setParameter("patron", "%a%");

        List<Estudiante> conA = query3.getResultList();
        System.out.println("\nEstudiantes con 'a' en el nombre:");
        conA.forEach(e -> System.out.println("  - " + e.getNombre()));

        // Estudiantes ordenados por apellido (ORDER BY funciona perfectamente)
        TypedQuery<Estudiante> query4 = em.createQuery(
                "SELECT e FROM Estudiante e ORDER BY e.apellidos ASC",
                Estudiante.class);

        List<Estudiante> ordenados = query4.getResultList();
        System.out.println("\nEstudiantes ordenados por apellido:");
        ordenados.forEach(e -> System.out.println("  - " + e.getApellidos() + ", " + e.getNombre()));

        // Búsqueda con múltiples condiciones (AND/OR funcionan bien)
        TypedQuery<Estudiante> query5 = em.createQuery(
                "SELECT e FROM Estudiante e WHERE e.nombre LIKE :nom AND e.email LIKE :dom",
                Estudiante.class);
        query5.setParameter("nom", "%a%");
        query5.setParameter("dom", "%ejemplo.com");

        List<Estudiante> filtrados = query5.getResultList();
        System.out.println("\nEstudiantes con 'a' y email de ejemplo.com:");
        filtrados.forEach(e -> System.out.println("  - " + e.getNombre() + " - " + e.getEmail()));

        // Consulta de calificaciones con JOIN (esto funciona bien)
        TypedQuery<Calificacion> query6 = em.createQuery(
                "SELECT c FROM Calificacion c WHERE c.nota >= :notaMinima ORDER BY c.nota DESC",
                Calificacion.class);
        query6.setParameter("notaMinima", 8.5);

        List<Calificacion> mejoresNotas = query6.getResultList();
        System.out.println("\nCalificaciones >= 8.5:");
        mejoresNotas.forEach(c -> System.out.println("  - " + c));

        em.close();
    }

    // 6. Eliminar datos
    private static void eliminarDatos() {
        EntityManager em = getEntityManager();
        em.getTransaction().begin();

        // Eliminar calificaciones de un estudiante específico
        Query query = em.createQuery(
                "DELETE FROM Calificacion c WHERE c.estudiante.id = :id");
        query.setParameter("id", 3L);
        int deleted = query.executeUpdate();

        System.out.println("Calificaciones eliminadas: " + deleted);

        em.getTransaction().commit();
        em.close();
    }

    // Limpiar base de datos
    private static void limpiarBaseDatos() {
        EntityManager em = getEntityManager();
        em.getTransaction().begin();

        em.createQuery("DELETE FROM Calificacion").executeUpdate();
        em.createQuery("DELETE FROM Estudiante").executeUpdate();
        em.createQuery("DELETE FROM Curso").executeUpdate();

        em.getTransaction().commit();
        em.close();
    }
}