package com.exelyn.shell.app.terminal;

import android.app.Service;

import androidx.annotation.NonNull;

import com.exelyn.shell.app.ExelynService;
import com.exelyn.shell.shared.exelyn.shell.command.runner.terminal.ExelynSession;
import com.exelyn.shell.shared.exelyn.terminal.ExelynTerminalSessionClientBase;
import com.exelyn.shell.terminal.TerminalSession;
import com.exelyn.shell.terminal.TerminalSessionClient;

/** The {@link TerminalSessionClient} implementation that may require a {@link Service} for its interface methods. */
public class ExelynTerminalSessionServiceClient extends ExelynTerminalSessionClientBase {

    private static final String LOG_TAG = "ExelynTerminalSessionServiceClient";

    private final ExelynService mService;

    public ExelynTerminalSessionServiceClient(ExelynService service) {
        this.mService = service;
    }

    @Override
    public void setTerminalShellPid(@NonNull TerminalSession terminalSession, int pid) {
        ExelynSession exelynSession = mService.getExelynSessionForTerminalSession(terminalSession);
        if (exelynSession != null)
            exelynSession.getExecutionCommand().mPid = pid;
    }

}
