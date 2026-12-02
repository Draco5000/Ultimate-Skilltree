package com.dracs_stuff.ultimate_skilltree.log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.helpers.MessageFormatter;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.loading.FMLPaths;

public class UstLog {

    private static final Logger CONSOLE = LogUtils.getLogger();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final LogLevel CONSOLE_LEVEL = LogLevel.WARN;

    private static volatile LogLevel minimumLevel = LogLevel.INFO;
    private static Path file = null;

    private UstLog() {}

    public static void debug(LogCategory category, String pattern, Object... args) {log(LogLevel.DEBUG, category, pattern, args);}
    public static void info(LogCategory category, String pattern, Object... args) {log(LogLevel.INFO, category, pattern, args);}
    public static void warn(LogCategory category, String pattern, Object... args) {log(LogLevel.WARN, category, pattern, args);}
    public static void error(LogCategory category, String pattern, Object... args) {log(LogLevel.ERROR, category, pattern, args);}

    public static void setMinimumLevel(LogLevel level) { minimumLevel = level;}

    public static synchronized List<String> tail(int count) {
        try {
            Path path = file();
            if (!Files.exists(path)) {return List.of();}
            List<String> lines = Files.readAllLines(path);
            return lines.subList(Math.max(0, lines.size() - count), lines.size());
        } catch (IOException e) {
            CONSOLE.error("Could not read the Ultimate Skilltree log : {}.", e.getMessage());
            return List.of();
        }
    }

    private static void log(LogLevel level, LogCategory category, String pattern, Object[] args)
        {if (!level.isAtLeast(minimumLevel)) {return;}
    
        String message = MessageFormatter.arrayFormat(pattern, args).getMessage();
        write(level, category, message);

        if (level.isAtLeast(CONSOLE_LEVEL)) {
            if (level == LogLevel.ERROR) {CONSOLE.error("[{}] {}", category, message);}
            else {CONSOLE.warn("[{}] {}", category, message);}
        }
    }

    private static synchronized void write(LogLevel level, LogCategory category, String message) {
        String line = "[" + LocalDateTime.now().format(TIME) + "] [" + level + "] [" + category + "] " + message + System.lineSeparator();
        try {Files.writeString(file(), line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);}
        catch (IOException e) {CONSOLE.error("Could not write to the Ultimate Skilltree log : {}.", e.getMessage());} 
    }

    private static synchronized Path file() throws IOException {
        if (file == null) {
            Path directory = FMLPaths.GAMEDIR.get().resolve("logs");
            Files.createDirectories(directory);
            Path current = directory.resolve("ultimate_skilltree.log");
            if (Files.exists(current)) {Files.move(current, directory.resolve("ultimate_skilltree.previous.log"), StandardCopyOption.REPLACE_EXISTING);}
            file = current;
        }
        return file;
    }
}
