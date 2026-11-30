package gasolinera.app;

import gasolinera.migracion.Migrarcsvtojson;
import gasolinera.negocio.Gestorgasolinera;
import gasolinera.persistencia.Repojson;
import gasolinera.persistencia.Repositoriocsv;
import gasolinera.persistencia.Repositoriogasolinera;
import gasolinera.ui.Menu;

public class Main {
    public static void main(String[] args) {
        Repojson repoJson = new Repojson();
        Repositoriocsv repoCsv = new Repositoriocsv();

        // Migración al principio, usando las clases unificadas
        Migrarcsvtojson migrador = new Migrarcsvtojson(repoCsv, repoJson);
        migrador.migracion();

        // Para trabajar con CSV en lugar de JSON bastaría con:
        // Repositoriogasolinera almacen = repoCsv;
        Repositoriogasolinera almacen = repoJson;
        Gestorgasolinera gestor = new Gestorgasolinera(almacen);
        Menu menu = new Menu(gestor);

        // Arrancar la aplicación
        menu.iniciar();
    }
}
