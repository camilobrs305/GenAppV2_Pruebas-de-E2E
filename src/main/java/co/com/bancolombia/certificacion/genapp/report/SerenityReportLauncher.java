package co.com.bancolombia.certificacion.genapp.report;

import net.thucydides.core.reports.html.HtmlAggregateStoryReporter;

import java.io.File;

public class SerenityReportLauncher {

    public static void main(String[] args) throws Exception {
        File dir = new File(args.length > 0 ? args[0] : "build/site/serenity");
        HtmlAggregateStoryReporter reporter = new HtmlAggregateStoryReporter("GenApp E2E Automation");
        reporter.setSourceDirectory(dir);
        reporter.setOutputDirectory(dir);
        reporter.generateReportsForTestResultsFrom(dir);
        System.out.println("Reporte generado en: " + dir.getAbsolutePath() + "/index.html");
    }
}
