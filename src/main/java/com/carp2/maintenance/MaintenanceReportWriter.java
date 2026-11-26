package com.carp2.maintenance;

import com.carp2.config.Config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Генерирует текстовый отчёт по ТО. Возвращает и текст (для отправки в VK), и путь к файлу.
 */
public class MaintenanceReportWriter {

    public record Result(String text, Path file) {}

    public Result build(String userName, String regulationTitle,
                        String departureAt, String returnAt,
                        double travelOut, double travelBack,
                        double totalTravel, double workHours, double standardHours) throws IOException {

        String text = String.format(
                "Пользователь %s произвёл ТО %s, выезд в %s, возвращение на базу в %s. " +
                        "Общее время, потраченное на дорогу: %s (время на дорогу туда: %s, время на дорогу обратно: %s). " +
                        "ТО было выполнено за %s, регламентное время: %s",
                userName, regulationTitle, departureAt, returnAt,
                TimeUtil.fmt(totalTravel), TimeUtil.fmt(travelOut), TimeUtil.fmt(travelBack),
                TimeUtil.fmt(workHours), TimeUtil.fmt(standardHours)
        );

        Path dir = Path.of(Config.reportDir());
        Files.createDirectories(dir);
        String filename = "to_report_" + System.currentTimeMillis() + ".txt";
        Path file = dir.resolve(filename);
        Files.writeString(file, text, StandardCharsets.UTF_8);

        return new Result(text, file);
    }
}