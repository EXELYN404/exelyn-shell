package com.exelyn.shell.shared.exelyn.shell.command.environment;

import android.content.Context;

import androidx.annotation.NonNull;

import com.exelyn.shell.shared.shell.command.ExecutionCommand;
import com.exelyn.shell.shared.shell.command.environment.ShellCommandShellEnvironment;
import com.exelyn.shell.shared.shell.command.environment.ShellEnvironmentUtils;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynAppSharedPreferences;
import com.exelyn.shell.shared.exelyn.shell.ExelynShellManager;

import java.util.HashMap;

/**
 * Environment for Exelyn {@link ExecutionCommand}.
 */
public class ExelynShellCommandShellEnvironment extends ShellCommandShellEnvironment {

    /** Get shell environment containing info for Exelyn {@link ExecutionCommand}. */
    @NonNull
    @Override
    public HashMap<String, String> getEnvironment(@NonNull Context currentPackageContext,
                                                  @NonNull ExecutionCommand executionCommand) {
        HashMap<String, String> environment = super.getEnvironment(currentPackageContext, executionCommand);

        ExelynAppSharedPreferences preferences = ExelynAppSharedPreferences.build(currentPackageContext);
        if (preferences == null) return environment;

        if (ExecutionCommand.Runner.APP_SHELL.equalsRunner(executionCommand.runner)) {
            ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_SHELL_CMD__APP_SHELL_NUMBER_SINCE_BOOT,
                String.valueOf(preferences.getAndIncrementAppShellNumberSinceBoot()));
            ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_SHELL_CMD__APP_SHELL_NUMBER_SINCE_APP_START,
                String.valueOf(ExelynShellManager.getAndIncrementAppShellNumberSinceAppStart()));

        } else if (ExecutionCommand.Runner.TERMINAL_SESSION.equalsRunner(executionCommand.runner)) {
            ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_SHELL_CMD__TERMINAL_SESSION_NUMBER_SINCE_BOOT,
                String.valueOf(preferences.getAndIncrementTerminalSessionNumberSinceBoot()));
            ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_SHELL_CMD__TERMINAL_SESSION_NUMBER_SINCE_APP_START,
                String.valueOf(ExelynShellManager.getAndIncrementTerminalSessionNumberSinceAppStart()));
        } else {
            return environment;
        }

        return environment;
    }

}
