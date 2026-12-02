package com.github.sellersj.artifactchecker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.Model;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.junit.jupiter.api.Test;

public class CheckMavenWrapperInSyncWithDependencyTest {

    @Test
    void checkValuesMatch() throws Exception {
        // read the file from the maven wrapper
        String wrapperContents = FileUtils.readFileToString(new File(".mvn/wrapper/maven-wrapper.properties"),
            StandardCharsets.ISO_8859_1);
        String partialLine = StringUtils.substringBetween(wrapperContents, "distributionUrl=", "-bin.zip");
        String versionInWrapper = StringUtils.substringBetween(partialLine, "org/apache/maven/apache-maven/",
            "/apache-maven-");

        // read the value from the pom
        String pomModelVersion = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(new File("pom.xml"), StandardCharsets.UTF_8))) {
            MavenXpp3Reader mavenReader = new MavenXpp3Reader();
            Model model = mavenReader.read(reader);

            // find the model
            for (Dependency dep : model.getDependencies()) {
                if ("org.apache.maven".equals(dep.getGroupId()) //
                    && "maven-model".equals(dep.getArtifactId())) {

                    pomModelVersion = dep.getVersion();
                }
            }
        }

        assertEquals(versionInWrapper, pomModelVersion,
            "The maven version in the wrapper should match what's in the pom");
    }

}
