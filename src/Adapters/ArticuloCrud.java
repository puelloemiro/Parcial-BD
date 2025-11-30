/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Adapters;

import Adapters.ui.MainSwingApp;
import Application.ArticuloService;
import Domain.Articulo;

/**
 * Adapter de entrada que actúa como punto de arranque.
 * Ahora ofrece una opción para arrancar la UI Swing o el flujo por consola.
 */
public class ArticuloCrud {

    public static void main(String[] args) {
        // Si se envía "console" como argumento, ejecuta el flujo por consola.
        if (args.length > 0 && "console".equalsIgnoreCase(args[0])) {
            // Usamos un repositorio en memoria para ejemplo rápido
            InMemoryArticuloRepository repo = new InMemoryArticuloRepository();
            ArticuloService service = new ArticuloService(repo);
            // poblar muestra
            repo.crear(new Articulo(1, "Artículo demo", "Resumen demo", "Revista X", 2022));
            FlujoArticulo flujo = new FlujoArticulo(service);
            flujo.iniciarFlujo();
            return;
        }

        // Si no se indicó "console", lanzamos la aplicación Swing principal
        MainSwingApp.main(args);
    }
}
