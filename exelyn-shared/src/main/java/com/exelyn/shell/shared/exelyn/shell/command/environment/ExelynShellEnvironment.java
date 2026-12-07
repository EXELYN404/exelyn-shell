package com.exelyn.shell.shared.exelyn.shell.command.environment;

import android.content.Context;

import androidx.annotation.NonNull;

import com.exelyn.shell.shared.errors.Error;
import com.exelyn.shell.shared.file.FileUtils;
import com.exelyn.shell.shared.logger.Logger;
import com.exelyn.shell.shared.shell.command.ExecutionCommand;
import com.exelyn.shell.shared.shell.command.environment.AndroidShellEnvironment;
import com.exelyn.shell.shared.shell.command.environment.ShellEnvironmentUtils;
import com.exelyn.shell.shared.shell.command.environment.ShellCommandShellEnvironment;
import com.exelyn.shell.shared.exelyn.ExelynBootstrap;
import com.exelyn.shell.shared.exelyn.ExelynConstants;
import com.exelyn.shell.shared.exelyn.shell.ExelynShellUtils;

import java.nio.charset.Charset;
import java.util.HashMap;

/**
 * Environment for Exelyn.
 */
public class ExelynShellEnvironment extends AndroidShellEnvironment {

    private static final String LOG_TAG = "ExelynShellEnvironment";

    /** Environment variable for the exelyn {@link ExelynConstants#EXELYN_PREFIX_DIR_PATH}. */
    public static final String ENV_PREFIX = "PREFIX";

    public ExelynShellEnvironment() {
        super();
        shellCommandShellEnvironment = new ExelynShellCommandShellEnvironment();
    }


    /** Init {@link ExelynShellEnvironment} constants and caches. */
    public synchronized static void init(@NonNull Context currentPackageContext) {
        ExelynAppShellEnvironment.setExelynAppEnvironment(currentPackageContext);
    }

    /** Init {@link ExelynShellEnvironment} constants and caches. */
    public synchronized static void writeEnvironmentToFile(@NonNull Context currentPackageContext) {
        HashMap<String, String> environmentMap = new ExelynShellEnvironment().getEnvironment(currentPackageContext, false);
        String environmentString = ShellEnvironmentUtils.convertEnvironmentToDotEnvFile(environmentMap);

        // Write environment string to temp file and then move to final location since otherwise
        // writing may happen while file is being sourced/read
        Error error = FileUtils.writeTextToFile("exelyn.env.tmp", ExelynConstants.EXELYN_ENV_TEMP_FILE_PATH,
            Charset.defaultCharset(), environmentString, false);
        if (error != null) {
            Logger.logErrorExtended(LOG_TAG, error.toString());
            return;
        }

        error = FileUtils.moveRegularFile("exelyn.env.tmp", ExelynConstants.EXELYN_ENV_TEMP_FILE_PATH, ExelynConstants.EXELYN_ENV_FILE_PATH, true);
        if (error != null) {
            Logger.logErrorExtended(LOG_TAG, error.toString());
        }
    }

    /** Get shell environment for Exelyn. */
    @NonNull
    @Override
    public HashMap<String, String> getEnvironment(@NonNull Context currentPackageContext, boolean isFailSafe) {

        // Exelyn environment builds upon the Android environment
        HashMap<String, String> environment = super.getEnvironment(currentPackageContext, isFailSafe);

        HashMap<String, String> exelynAppEnvironment = ExelynAppShellEnvironment.getEnvironment(currentPackageContext);
        if (exelynAppEnvironment != null)
            environment.putAll(exelynAppEnvironment);

        HashMap<String, String> exelynApiAppEnvironment = ExelynAPIShellEnvironment.getEnvironment(currentPackageContext);
        if (exelynApiAppEnvironment != null)
            environment.putAll(exelynApiAppEnvironment);

        environment.put(ENV_HOME, ExelynConstants.EXELYN_HOME_DIR_PATH);
        environment.put(ENV_PREFIX, ExelynConstants.EXELYN_PREFIX_DIR_PATH);

        // If failsafe is not enabled, then we keep default PATH and TMPDIR so that system binaries can be used
        if (!isFailSafe) {
            environment.put(ENV_TMPDIR, ExelynConstants.EXELYN_TMP_PREFIX_DIR_PATH);
            if (ExelynBootstrap.isAppPackageVariantAPTAndroid5()) {
                // Exelyn in android 5/6 era shipped busybox binaries in applets directory
                environment.put(ENV_PATH, ExelynConstants.EXELYN_BIN_PREFIX_DIR_PATH + ":" + ExelynConstants.EXELYN_BIN_PREFIX_DIR_PATH + "/applets");
                environment.put(ENV_LD_LIBRARY_PATH, ExelynConstants.EXELYN_LIB_PREFIX_DIR_PATH);
            } else {
                // Exelyn binaries on Android 7+ rely on DT_RUNPATH, so LD_LIBRARY_PATH should be unset by default
                environment.put(ENV_PATH, ExelynConstants.EXELYN_BIN_PREFIX_DIR_PATH);
                environment.remove(ENV_LD_LIBRARY_PATH);
            }
        }

        return environment;
    }


    @NonNull
    @Override
    public String getDefaultWorkingDirectoryPath() {
        return ExelynConstants.EXELYN_HOME_DIR_PATH;
    }

    @NonNull
    @Override
    public String getDefaultBinPath() {
        return ExelynConstants.EXELYN_BIN_PREFIX_DIR_PATH;
    }

    @NonNull
    @Override
    public String[] setupShellCommandArguments(@NonNull String executable, String[] arguments) {
        return ExelynShellUtils.setupShellCommandArguments(executable, arguments);
    }

}
