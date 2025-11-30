package Adapters;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Ejecuta pg_dump para crear un respaldo de la base Postgres usando variables de entorno.
 *
 * Variables soportadas:
 * - PG_URL (jdbc:postgresql://host:port/db) OR PG_HOST/PG_PORT/PG_DB
 * - PG_USER
 * - PG_PASSWORD (se pasa como PGPASSWORD al entorno del proceso)
 * - PG_DUMP_PATH (opcional): ruta absoluta a pg_dump si no está en PATH
 */
public class BackupExecutor {

    public static class BackupResult {
        public final boolean success;
        public final String output;
        public BackupResult(boolean success, String output) { this.success = success; this.output = output; }
    }

    public static BackupResult runPgDump(Path outputFile) throws IOException, InterruptedException {
        String pgUrl = System.getenv("PG_URL");
        String host = System.getenv("PG_HOST");
        String port = System.getenv("PG_PORT");
        String db = System.getenv("PG_DB");
        String user = System.getenv("PG_USER");
        String pass = System.getenv("PG_PASSWORD");
        String pgDumpPath = System.getenv("PG_DUMP_PATH");

        if (pgUrl != null && (host == null || db == null)) {
            // Intentar parsear PG_URL
            try {
                // quitar prefijo jdbc:postgresql:
                String url = pgUrl.replaceFirst("^jdbc:postgresql:", "http:");
                URI uri = new URI(url);
                host = uri.getHost();
                if (uri.getPort() != -1) port = String.valueOf(uri.getPort());
                String path = uri.getPath();
                if (path != null && path.startsWith("/")) db = path.substring(1);
            } catch (URISyntaxException ignored) {
            }
        }

        if (host == null || db == null) {
            throw new IOException("No se pudo determinar host/db para pg_dump. Configure PG_URL o PG_HOST/PG_DB.");
        }

        List<String> cmd = new ArrayList<>();
        if (pgDumpPath != null && !pgDumpPath.isBlank()) cmd.add(pgDumpPath);
        else cmd.add("pg_dump");

        cmd.add("-h"); cmd.add(host);
        if (port != null && !port.isBlank()) { cmd.add("-p"); cmd.add(port); }
        if (user != null && !user.isBlank()) { cmd.add("-U"); cmd.add(user); }
        cmd.add("-F"); cmd.add("p"); // formato plain SQL
        cmd.add("-f"); cmd.add(outputFile.toAbsolutePath().toString());
        cmd.add(db);

        ProcessBuilder pb = new ProcessBuilder(cmd);
        // pasar PGPASSWORD en el entorno para evitar prompt
        if (pass != null) pb.environment().put("PGPASSWORD", pass);

        Process p = pb.redirectErrorStream(true).start();
        // leer output
        StringBuilder out = new StringBuilder();
        try (var is = p.getInputStream(); var br = new java.io.BufferedReader(new java.io.InputStreamReader(is))) {
            String line;
            while ((line = br.readLine()) != null) {
                out.append(line).append('\n');
            }
        }

        int code = p.waitFor();
        return new BackupResult(code == 0, out.toString());
    }
}
