package com.mahadi.gesturelauncher;

import androidx.annotation.Keep;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Keep
public class ShellUserService extends IShellUserService.Stub {

    @Keep
    public ShellUserService() {
        super();
    }

    @Override
    public void destroy() {
        System.exit(0);
    }

    @Override
    public String runCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return "ERR:Empty command";
        }
        Process process = null;
        try {
            ProcessBuilder pb = new ProcessBuilder("sh", "-c", command);
            pb.redirectErrorStream(true);
            process = pb.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                int lines = 0;
                while ((line = reader.readLine()) != null) {
                    if (lines < 64) {
                        if (output.length() > 0) {
                            output.append('\n');
                        }
                        output.append(line);
                        lines++;
                    }
                }
            }

            boolean finished = process.waitFor(15, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return "ERR:Command timed out";
            }
            int exitCode = process.exitValue();
            if (exitCode == 0) {
                return "OK:" + output;
            }
            return "EXIT:" + exitCode + (output.length() > 0 ? ":" + output : "");
        } catch (Throwable t) {
            return "ERR:" + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName());
        } finally {
            if (process != null) {
                try {
                    process.destroy();
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
