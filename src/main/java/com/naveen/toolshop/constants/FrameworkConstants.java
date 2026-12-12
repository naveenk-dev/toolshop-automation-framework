package com.naveen.toolshop.constants;

import java.nio.file.Paths;

public class FrameworkConstants
{
    private FrameworkConstants() {}
    public static final String PROJECT_ROOT =
            System.getProperty("user.dir");

    private static final String TEST_OUTPUT_DIRECTORY = "test-output";
    public static final String TEST_OUTPUT_FOLDER =
            Paths.get(PROJECT_ROOT, TEST_OUTPUT_DIRECTORY).toString();
    private static final String DOWNLOADS_DIRECTORY = "downloads";

    public static final String DOWNLOAD_FOLDER =
            Paths.get(TEST_OUTPUT_FOLDER, DOWNLOADS_DIRECTORY).toString();
}
