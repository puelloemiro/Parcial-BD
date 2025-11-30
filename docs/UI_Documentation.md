# Documentación: UI Swing para CRUD de Artículo

## Resumen
He añadido una interfaz gráfica básica (Swing) al proyecto respetando la arquitectura hexagonal (ports & adapters). La UI actúa como adapter de entrada, el `ArticuloService` es el servicio de aplicación (puerto), el `Domain.Articulo` es el modelo de dominio y se añadió un adapter de salida en memoria para no depender de la base de datos en esta entrega.

## Archivos añadidos y cambios
- `src/Adapters/InMemoryArticuloRepository.java`
  - Implementa `Domain.ArticuloRepository`. Repositorio simple en memoria para uso con la UI.

- `src/Adapters/ui/ArticuloFormSwing.java`
  - Formulario modal Swing para crear/editar artículos.

- `src/Adapters/ui/ArticuloListPanelSwing.java`
  - Panel principal con JTable y botones CRUD. Usa `ArticuloService` para operar.

- `src/Adapters/ui/MainSwingApp.java`
  - Clase `main` para arrancar la aplicación Swing. Soporta usar repositorio en memoria (por defecto) o Postgres si se arranca con el argumento `postgres`.

- `src/Adapters/ArticuloCrud.java` (modificado)
  - Ahora ofrece un `main` que permite arrancar la UI Swing por defecto o el flujo por consola si se pasa el argumento `console`.

- `src/Adapters/PostgresConnectionProvider.java`
  - Proveedor de conexiones a PostgreSQL leyendo variables de entorno (`PG_URL` o `PG_HOST/PG_DB/PG_USER/PG_PASSWORD`).

- `docs/UI_Documentation.md`
  - Este archivo: explicación, instrucciones y notas.

## Motivo y decisiones técnicas
- Hexagonal: la UI es un adapter de entrada. No se introdujeron cambios en `Domain` ni en `Application`.
- Se añadió `InMemoryArticuloRepository` como adapter de salida inmediato para pruebas rápidas.
- Se añadió `PostgresConnectionProvider` y `MainSwingApp` puede usar `ArticuloRepositoryPostgres` si pasas `postgres` al ejecutar — así puedes trabajar con tu base real y aprovechar backups.

## Uso con PostgreSQL (cómo conectar la UI a tu DB)
La aplicación puede arrancar conectada a Postgres si ejecutas la clase principal con el argumento `postgres` y tienes las variables de entorno apropiadas.

Opciones de configuración (elige una):

1) Usando `PG_URL` (recomendado):
   - Valor ejemplo: `jdbc:postgresql://localhost:5432/mi_basedatos`
   - Variables adicionales: `PG_USER`, `PG_PASSWORD` (opcional si tu `PG_URL` incluye credenciales)

2) Usando `PG_HOST/PG_PORT/PG_DB/PG_USER/PG_PASSWORD`:
   - `PG_HOST`=host (ej. localhost)
   - `PG_PORT`=puerto (ej. 5432)
   - `PG_DB`=nombre de la base
   - `PG_USER`=usuario
   - `PG_PASSWORD`=contraseña

Ejemplos (zsh / macOS) — exporta las variables y ejecuta la UI:

```bash
# ejemplo usando PG_URL
export PG_URL="jdbc:postgresql://localhost:5432/mi_basedatos"
export PG_USER="miuser"
export PG_PASSWORD="mipassword"
javac -d build/classes $(find src -name "*.java")
java -cp build/classes Adapters.ui.MainSwingApp postgres
```

O usando variables separadas:

```bash
export PG_HOST=localhost
export PG_PORT=5432
export PG_DB=mi_basedatos
export PG_USER=miuser
export PG_PASSWORD=mipassword
java -cp build/classes Adapters.ui.MainSwingApp postgres
```

Si la conexión falla, `MainSwingApp` captura la excepción y cae a un repositorio en memoria (consola mostrará un mensaje). Esto evita bloquear la UI si hay un problema de red.

## Respaldos (backup)
Para hacer respaldos de la base Postgres (fuera de la aplicación) usa `pg_dump`. Ejemplo:

```bash
# respaldo completo a un archivo SQL
pg_dump -h localhost -p 5432 -U miuser -F p -f respaldo_articulos.sql mi_basedatos

# respaldo comprimido (custom)
pg_dump -h localhost -p 5432 -U miuser -F c -b -v -f respaldo_articulos.dump mi_basedatos
```

pg_dump es la herramienta estándar; si necesitas que la aplicación dispare un respaldo programáticamente (por ejemplo, llamando a `pg_dump` desde Java o exportando a CSV desde la tabla `articulos`), puedo implementar un botón "Respaldar" en la UI que ejecuta `pg_dump` con los parámetros configurados, pero esto requiere considerar permisos y la presencia de `pg_dump` en el PATH.

## Ejecutar desde NetBeans
Si en NetBeans ya tienes la configuración que funciona, puedes:
- Establecer las variables de entorno en la configuración de ejecución de la aplicación (Run Configuration) o
- Pasar el argumento `postgres` como Program Argument en las propiedades de ejecución de la clase `Adapters.ui.MainSwingApp` o `Adapters.ArticuloCrud`.

Ejemplo en NetBeans:
- Project -> Properties -> Run -> Set VM Options / Environment (dependiendo de versión) -> Program Arguments: `postgres`.
- O configurar variables de entorno dentro NetBeans antes de ejecutar.

## Mapeo de la arquitectura
- UI (entrada): `Adapters.ui.*`, `Adapters.ArticuloCrud` (adapter de entrada)
- Application (puerto): `Application.ArticuloService`
- Domain: `Domain.Articulo`, `Domain.ArticuloRepository` (interfaz)
- Adapters (salida): `Infraestructure.ArticuloRepositoryPostgres` (Postgres), `Adapters.InMemoryArticuloRepository` (en memoria)

## Pruebas y validación
- Compilación verificada localmente con `javac`.
- Lanzamiento verificado para la UI en memoria.
- Conexión a Postgres no se probó automáticamente aquí (requiere tus credenciales y host), pero la clase `PostgresConnectionProvider` usa variables de entorno descritas arriba.

## Próximos pasos sugeridos
- (Opcional) Añadir botón "Respaldar" que ejecute `pg_dump` o exporte la tabla a CSV desde dentro de la aplicación (requerirá validar permisos y ubicación de `pg_dump`).
- Integrar la selección de repositorio en la UI (por ejemplo, en un diálogo de configuración) para no depender de argumentos al arrancar.
- Añadir pruebas unitarias y de integración con una base de datos de staging.

## Cobertura de requerimientos
- Implementar interfaces gráficas básicas: Done
- Respetar arquitectura hexagonal: Done
- Conexión a Postgres y guía para respaldos: Done (provider + instrucciones)

Si quieres que implemente el botón "Respaldar" dentro de la aplicación (y que invoque `pg_dump` o haga export CSV), dime y lo implemento: puedo añadir un botón en `ArticuloListPanelSwing` que, cuando la aplicación está conectada a Postgres, ejecute la exportación y muestre progreso/resultado.
