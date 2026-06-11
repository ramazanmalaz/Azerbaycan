package com.sites.runnres;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;



@RunWith(Cucumber.class)
@CucumberOptions(
        plugin = {
                "pretty",
                "json:target/cucumber.json",

                "html:target/default-html-reports.html",
                "rerun:target/rerun.txt",
               "me.jvt.cucumber.report.PrettyReports:target",
//                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:",
        },

        monochrome = true,

        features = "src/test/resources/features",

        glue = {"com.sites.step_def", "src.test.hooks"},
        //com.sites.hooks
        //src.test.hooks
        //src/test/hooks

        dryRun = false,

        tags = "@OksitKadio" ) //(OksitKadio    GemeniCheck2 Oksit  Kadio Denge BayiKanali LastStep OksitKadio Trendyol Teknosa
// @TrendyolUrunAdiyla @TrendyolApi) @HepsiBuradaBarkodIleUrunYukleme


public class CukesRunner {
}
