package com.exelyn.shell.app;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.net.wifi.WifiManager;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.exelyn.shell.R;
import com.exelyn.shell.app.event.SystemEventReceiver;
import com.exelyn.shell.app.terminal.ExelynTerminalSessionActivityClient;
import com.exelyn.shell.app.terminal.ExelynTerminalSessionServiceClient;
import com.exelyn.shell.shared.exelyn.plugins.ExelynPluginUtils;
import com.exelyn.shell.shared.data.IntentUtils;
import com.exelyn.shell.shared.net.uri.UriUtils;
import com.exelyn.shell.shared.errors.Errno;
import com.exelyn.shell.shared.shell.ShellUtils;
import com.exelyn.shell.shared.shell.command.runner.app.AppShell;
import com.exelyn.shell.shared.exelyn.settings.properties.ExelynAppSharedProperties;
import com.exelyn.shell.shared.exelyn.shell.command.environment.ExelynShellEnvironment;
import com.exelyn.shell.shared.exelyn.shell.ExelynShellUtils;
import com.exelyn.shell.shared.exelyn.ExelynConstants;
import com.exelyn.shell.shared.exelyn.ExelynConstants.EXELYN_APP.EXELYN_ACTIVITY;
import com.exelyn.shell.shared.exelyn.ExelynConstants.EXELYN_APP.EXELYN_SERVICE;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynAppSharedPreferences;
import com.exelyn.shell.shared.exelyn.shell.ExelynShellManager;
import com.exelyn.shell.shared.exelyn.shell.command.runner.terminal.ExelynSession;
import com.exelyn.shell.shared.exelyn.terminal.ExelynTerminalSessionClientBase;
import com.exelyn.shell.shared.logger.Logger;
import com.exelyn.shell.shared.notification.NotificationUtils;
import com.exelyn.shell.shared.android.PermissionUtils;
import com.exelyn.shell.shared.data.DataUtils;
import com.exelyn.shell.shared.shell.command.ExecutionCommand;
import com.exelyn.shell.shared.shell.command.ExecutionCommand.Runner;
import com.exelyn.shell.shared.shell.command.ExecutionCommand.ShellCreateMode;
import com.exelyn.shell.terminal.TerminalEmulator;
import com.exelyn.shell.terminal.TerminalSession;
import com.exelyn.shell.terminal.TerminalSessionClient;

import java.util.ArrayList;
import java.util.List;

/**
 * A service holding a list of {@link ExelynSession} in {@link ExelynShellManager#mExelynSessions} and background {@link AppShell}
 * in {@link ExelynShellManager#mExelynTasks}, showing a foreground notification while running so that it is not terminated.
 * The user interacts with the session through {@link ExelynActivity}, but this service may outlive
 * the activity when the user or the system disposes of the activity. In that case the user may
 * restart {@link ExelynActivity} later to yet again access the sessions.
 * <p/>
 * In order to keep both terminal sessions and spawned processes (who may outlive the terminal sessions) alive as long
 * as wanted by the user this service is a foreground service, {@link Service#startForeground(int, Notification)}.
 * <p/>
 * Optionally may hold a wake and a wifi lock, in which case that is shown in the notification - see
 * {@link #buildNotification()}.
 */
public final class ExelynService extends Service implements AppShell.AppShellClient, ExelynSession.ExelynSessionClient {

    /** This service is only bound from inside the same process and never uses IPC. */
    class LocalBinder extends Binder {
        public final ExelynService service = ExelynService.this;
    }

    private final IBinder mBinder = new LocalBinder();

    private final Handler mHandler = new Handler();


    /** The full implementation of the {@link TerminalSessionClient} interface to be used by {@link TerminalSession}
     * that holds activity references for activity related functions.
     * Note that the service may often outlive the activity, so need to clear this reference.
     */
    private ExelynTerminalSessionActivityClient mExelynTerminalSessionActivityClient;

    /** The basic implementation of the {@link TerminalSessionClient} interface to be used by {@link TerminalSession}
     * that does not hold activity references and only a service reference.
     */
    private final ExelynTerminalSessionServiceClient mExelynTerminalSessionServiceClient = new ExelynTerminalSessionServiceClient(this);

    /**
     * Exelyn app shared properties manager, loaded from exelyn.properties
     */
    private ExelynAppSharedProperties mProperties;

    /**
     * Exelyn app shell manager
     */
    private ExelynShellManager mShellManager;

    /** The wake lock and wifi lock are always acquired and released together. */
    private PowerManager.WakeLock mWakeLock;
    private WifiManager.WifiLock mWifiLock;

    /** If the user has executed the {@link EXELYN_SERVICE#ACTION_STOP_SERVICE} intent. */
    boolean mWantsToStop = false;

    private static final String LOG_TAG = "ExelynService";

    @Override
    public void onCreate() {
        Logger.logVerbose(LOG_TAG, "onCreate");

        // Get Exelyn app SharedProperties without loading from disk since ExelynApplication handles
        // load and ExelynActivity handles reloads
        mProperties = ExelynAppSharedProperties.getProperties();

        mShellManager = ExelynShellManager.getShellManager();

        runStartForeground();

        SystemEventReceiver.registerPackageUpdateEvents(this);
    }

    @SuppressLint("Wakelock")
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Logger.logDebug(LOG_TAG, "onStartCommand");

        // Run again in case service is already started and onCreate() is not called
        runStartForeground();

        String action = null;
        if (intent != null) {
            Logger.logVerboseExtended(LOG_TAG, "Intent Received:\n" + IntentUtils.getIntentString(intent));
            action = intent.getAction();
        }

        if (action != null) {
            switch (action) {
                case EXELYN_SERVICE.ACTION_STOP_SERVICE:
                    Logger.logDebug(LOG_TAG, "ACTION_STOP_SERVICE intent received");
                    actionStopService();
                    break;
                case EXELYN_SERVICE.ACTION_WAKE_LOCK:
                    Logger.logDebug(LOG_TAG, "ACTION_WAKE_LOCK intent received");
                    actionAcquireWakeLock();
                    break;
                case EXELYN_SERVICE.ACTION_WAKE_UNLOCK:
                    Logger.logDebug(LOG_TAG, "ACTION_WAKE_UNLOCK intent received");
                    actionReleaseWakeLock(true);
                    break;
                case EXELYN_SERVICE.ACTION_SERVICE_EXECUTE:
                    Logger.logDebug(LOG_TAG, "ACTION_SERVICE_EXECUTE intent received");
                    actionServiceExecute(intent);
                    break;
                default:
                    Logger.logError(LOG_TAG, "Invalid action: \"" + action + "\"");
                    break;
            }
        }

        // If this service really do get killed, there is no point restarting it automatically - let the user do on next
        // start of {@link Term):
        return Service.START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        Logger.logVerbose(LOG_TAG, "onDestroy");

        ExelynShellUtils.clearExelynTMPDIR(true);

        actionReleaseWakeLock(false);
        if (!mWantsToStop)
            killAllExelynExecutionCommands();

        ExelynShellManager.onAppExit(this);

        SystemEventReceiver.unregisterPackageUpdateEvents(this);

        runStopForeground();
    }

    @Override
    public IBinder onBind(Intent intent) {
        Logger.logVerbose(LOG_TAG, "onBind");
        return mBinder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        Logger.logVerbose(LOG_TAG, "onUnbind");

        // Since we cannot rely on {@link ExelynActivity.onDestroy()} to always complete,
        // we unset clients here as well if it failed, so that we do not leave service and session
        // clients with references to the activity.
        if (mExelynTerminalSessionActivityClient != null)
            unsetExelynTerminalSessionClient();
        return false;
    }

    /** Make service run in foreground mode. */
    private void runStartForeground() {
        setupNotificationChannel();
        startForeground(ExelynConstants.EXELYN_APP_NOTIFICATION_ID, buildNotification());
    }

    /** Make service leave foreground mode. */
    private void runStopForeground() {
        stopForeground(true);
    }

    /** Request to stop service. */
    private void requestStopService() {
        Logger.logDebug(LOG_TAG, "Requesting to stop service");
        runStopForeground();
        stopSelf();
    }

    /** Process action to stop service. */
    private void actionStopService() {
        mWantsToStop = true;
        killAllExelynExecutionCommands();
        requestStopService();
    }

    /** Kill all ExelynSessions and ExelynTasks by sending SIGKILL to their processes.
     *
     * For ExelynSessions, all sessions will be killed, whether user manually exited Exelyn or if
     * onDestroy() was directly called because of unintended shutdown. The processing of results
     * will only be done if user manually exited exelyn or if the session was started by a plugin
     * which **expects** the result back via a pending intent.
     *
     * For ExelynTasks, only tasks that were started by a plugin which **expects** the result
     * back via a pending intent will be killed, whether user manually exited Exelyn or if
     * onDestroy() was directly called because of unintended shutdown. The processing of results
     * will always be done for the tasks that are killed. The remaining processes will keep on
     * running until the exelyn app process is killed by android, like by OOM, so we let them run
     * as long as they can.
     *
     * Some plugin execution commands may not have been processed and added to mExelynSessions and
     * mExelynTasks lists before the service is killed, so we maintain a separate
     * mPendingPluginExecutionCommands list for those, so that we can notify the pending intent
     * creators that execution was cancelled.
     *
     * Note that if user didn't manually exit Exelyn and if onDestroy() was directly called because
     * of unintended shutdown, like android deciding to kill the service, then there will be no
     * guarantee that onDestroy() will be allowed to finish and exelyn app process may be killed before
     * it has finished. This means that in those cases some results may not be sent back to their
     * creators for plugin commands but we still try to process whatever results can be processed
     * despite the unreliable behaviour of onDestroy().
     *
     * Note that if don't kill the processes started by plugins which **expect** the result back
     * and notify their creators that they have been killed, then they may get stuck waiting for
     * the results forever like in case of commands started by Exelyn:Tasker or RUN_COMMAND intent,
     * since once ExelynService has been killed, no result will be sent back. They may still get
     * stuck if exelyn app process gets killed, so for this case reasonable timeout values should
     * be used, like in Tasker for the Exelyn:Tasker actions.
     *
     * We make copies of each list since items are removed inside the loop.
     */
    private synchronized void killAllExelynExecutionCommands() {
        boolean processResult;

        Logger.logDebug(LOG_TAG, "Killing ExelynSessions=" + mShellManager.mExelynSessions.size() +
            ", ExelynTasks=" + mShellManager.mExelynTasks.size() +
            ", PendingPluginExecutionCommands=" + mShellManager.mPendingPluginExecutionCommands.size());

        List<ExelynSession> exelynSessions = new ArrayList<>(mShellManager.mExelynSessions);
        List<AppShell> exelynTasks = new ArrayList<>(mShellManager.mExelynTasks);
        List<ExecutionCommand> pendingPluginExecutionCommands = new ArrayList<>(mShellManager.mPendingPluginExecutionCommands);

        for (int i = 0; i < exelynSessions.size(); i++) {
            ExecutionCommand executionCommand = exelynSessions.get(i).getExecutionCommand();
            processResult = mWantsToStop || executionCommand.isPluginExecutionCommandWithPendingResult();
            exelynSessions.get(i).killIfExecuting(this, processResult);
            if (!processResult)
                mShellManager.mExelynSessions.remove(exelynSessions.get(i));
        }


        for (int i = 0; i < exelynTasks.size(); i++) {
            ExecutionCommand executionCommand = exelynTasks.get(i).getExecutionCommand();
            if (executionCommand.isPluginExecutionCommandWithPendingResult())
                exelynTasks.get(i).killIfExecuting(this, true);
            else
                mShellManager.mExelynTasks.remove(exelynTasks.get(i));
        }

        for (int i = 0; i < pendingPluginExecutionCommands.size(); i++) {
            ExecutionCommand executionCommand = pendingPluginExecutionCommands.get(i);
            if (!executionCommand.shouldNotProcessResults() && executionCommand.isPluginExecutionCommandWithPendingResult()) {
                if (executionCommand.setStateFailed(Errno.ERRNO_CANCELLED.getCode(), this.getString(com.exelyn.shell.shared.R.string.error_execution_cancelled))) {
                    ExelynPluginUtils.processPluginExecutionCommandResult(this, LOG_TAG, executionCommand);
                }
            }
        }
    }



    /** Process action to acquire Power and Wi-Fi WakeLocks. */
    @SuppressLint({"WakelockTimeout", "BatteryLife"})
    private void actionAcquireWakeLock() {
        if (mWakeLock != null) {
            Logger.logDebug(LOG_TAG, "Ignoring acquiring WakeLocks since they are already held");
            return;
        }

        Logger.logDebug(LOG_TAG, "Acquiring WakeLocks");

        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        mWakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, ExelynConstants.EXELYN_APP_NAME.toLowerCase() + ":service-wakelock");
        mWakeLock.acquire();

        // http://tools.android.com/tech-docs/lint-in-studio-2-3#TOC-WifiManager-Leak
        WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        mWifiLock = wm.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, ExelynConstants.EXELYN_APP_NAME.toLowerCase());
        mWifiLock.acquire();

        if (!PermissionUtils.checkIfBatteryOptimizationsDisabled(this)) {
            PermissionUtils.requestDisableBatteryOptimizations(this);
        }

        updateNotification();

        Logger.logDebug(LOG_TAG, "WakeLocks acquired successfully");

    }

    /** Process action to release Power and Wi-Fi WakeLocks. */
    private void actionReleaseWakeLock(boolean updateNotification) {
        if (mWakeLock == null && mWifiLock == null) {
            Logger.logDebug(LOG_TAG, "Ignoring releasing WakeLocks since none are already held");
            return;
        }

        Logger.logDebug(LOG_TAG, "Releasing WakeLocks");

        if (mWakeLock != null) {
            mWakeLock.release();
            mWakeLock = null;
        }

        if (mWifiLock != null) {
            mWifiLock.release();
            mWifiLock = null;
        }

        if (updateNotification)
            updateNotification();

        Logger.logDebug(LOG_TAG, "WakeLocks released successfully");
    }

    /** Process {@link EXELYN_SERVICE#ACTION_SERVICE_EXECUTE} intent to execute a shell command in
     * a foreground ExelynSession or in a background ExelynTask. */
    private void actionServiceExecute(Intent intent) {
        if (intent == null) {
            Logger.logError(LOG_TAG, "Ignoring null intent to actionServiceExecute");
            return;
        }

        ExecutionCommand executionCommand = new ExecutionCommand(ExelynShellManager.getNextShellId());

        executionCommand.executableUri = intent.getData();
        executionCommand.isPluginExecutionCommand = true;

        // If EXTRA_RUNNER is passed, use that, otherwise check EXTRA_BACKGROUND and default to Runner.TERMINAL_SESSION
        executionCommand.runner = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_RUNNER,
            (intent.getBooleanExtra(EXELYN_SERVICE.EXTRA_BACKGROUND, false) ? Runner.APP_SHELL.getName() : Runner.TERMINAL_SESSION.getName()));
        if (Runner.runnerOf(executionCommand.runner) == null) {
            String errmsg = this.getString(R.string.error_exelyn_service_invalid_execution_command_runner, executionCommand.runner);
            executionCommand.setStateFailed(Errno.ERRNO_FAILED.getCode(), errmsg);
            ExelynPluginUtils.processPluginExecutionCommandError(this, LOG_TAG, executionCommand, false);
            return;
        }

        if (executionCommand.executableUri != null) {
            Logger.logVerbose(LOG_TAG, "uri: \"" + executionCommand.executableUri + "\", path: \"" + executionCommand.executableUri.getPath() + "\", fragment: \"" + executionCommand.executableUri.getFragment() + "\"");

            // Get full path including fragment (anything after last "#")
            executionCommand.executable = UriUtils.getUriFilePathWithFragment(executionCommand.executableUri);
            executionCommand.arguments = IntentUtils.getStringArrayExtraIfSet(intent, EXELYN_SERVICE.EXTRA_ARGUMENTS, null);
            if (Runner.APP_SHELL.equalsRunner(executionCommand.runner))
                executionCommand.stdin = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_STDIN, null);
            executionCommand.backgroundCustomLogLevel = IntentUtils.getIntegerExtraIfSet(intent, EXELYN_SERVICE.EXTRA_BACKGROUND_CUSTOM_LOG_LEVEL, null);
        }

        executionCommand.workingDirectory = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_WORKDIR, null);
        executionCommand.isFailsafe = intent.getBooleanExtra(EXELYN_ACTIVITY.EXTRA_FAILSAFE_SESSION, false);
        executionCommand.sessionAction = intent.getStringExtra(EXELYN_SERVICE.EXTRA_SESSION_ACTION);
        executionCommand.shellName = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_SHELL_NAME, null);
        executionCommand.shellCreateMode = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_SHELL_CREATE_MODE, null);
        executionCommand.commandLabel = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_COMMAND_LABEL, "Execution Intent Command");
        executionCommand.commandDescription = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_COMMAND_DESCRIPTION, null);
        executionCommand.commandHelp = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_COMMAND_HELP, null);
        executionCommand.pluginAPIHelp = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_PLUGIN_API_HELP, null);
        executionCommand.resultConfig.resultPendingIntent = intent.getParcelableExtra(EXELYN_SERVICE.EXTRA_PENDING_INTENT);
        executionCommand.resultConfig.resultDirectoryPath = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_RESULT_DIRECTORY, null);
        if (executionCommand.resultConfig.resultDirectoryPath != null) {
            executionCommand.resultConfig.resultSingleFile = intent.getBooleanExtra(EXELYN_SERVICE.EXTRA_RESULT_SINGLE_FILE, false);
            executionCommand.resultConfig.resultFileBasename = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_RESULT_FILE_BASENAME, null);
            executionCommand.resultConfig.resultFileOutputFormat = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_RESULT_FILE_OUTPUT_FORMAT, null);
            executionCommand.resultConfig.resultFileErrorFormat = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_RESULT_FILE_ERROR_FORMAT, null);
            executionCommand.resultConfig.resultFilesSuffix = IntentUtils.getStringExtraIfSet(intent, EXELYN_SERVICE.EXTRA_RESULT_FILES_SUFFIX, null);
        }

        if (executionCommand.shellCreateMode == null)
            executionCommand.shellCreateMode = ShellCreateMode.ALWAYS.getMode();

        // Add the execution command to pending plugin execution commands list
        mShellManager.mPendingPluginExecutionCommands.add(executionCommand);

        if (Runner.APP_SHELL.equalsRunner(executionCommand.runner))
            executeExelynTaskCommand(executionCommand);
        else if (Runner.TERMINAL_SESSION.equalsRunner(executionCommand.runner))
            executeExelynSessionCommand(executionCommand);
        else {
            String errmsg = getString(R.string.error_exelyn_service_unsupported_execution_command_runner, executionCommand.runner);
            executionCommand.setStateFailed(Errno.ERRNO_FAILED.getCode(), errmsg);
            ExelynPluginUtils.processPluginExecutionCommandError(this, LOG_TAG, executionCommand, false);
        }
    }





    /** Execute a shell command in background ExelynTask. */
    private void executeExelynTaskCommand(ExecutionCommand executionCommand) {
        if (executionCommand == null) return;

        Logger.logDebug(LOG_TAG, "Executing background \"" + executionCommand.getCommandIdAndLabelLogString() + "\" ExelynTask command");

        // Transform executable path to shell/session name, e.g. "/bin/do-something.sh" => "do-something.sh".
        if (executionCommand.shellName == null && executionCommand.executable != null)
            executionCommand.shellName = ShellUtils.getExecutableBasename(executionCommand.executable);

        AppShell newExelynTask = null;
        ShellCreateMode shellCreateMode = processShellCreateMode(executionCommand);
        if (shellCreateMode == null) return;
        if (ShellCreateMode.NO_SHELL_WITH_NAME.equals(shellCreateMode)) {
            newExelynTask = getExelynTaskForShellName(executionCommand.shellName);
            if (newExelynTask != null)
                Logger.logVerbose(LOG_TAG, "Existing ExelynTask with \"" + executionCommand.shellName + "\" shell name found for shell create mode \"" + shellCreateMode.getMode() + "\"");
            else
                Logger.logVerbose(LOG_TAG, "No existing ExelynTask with \"" + executionCommand.shellName + "\" shell name found for shell create mode \"" + shellCreateMode.getMode() + "\"");
        }

        if (newExelynTask == null)
            newExelynTask = createExelynTask(executionCommand);
    }

    /** Create a ExelynTask. */
    @Nullable
    public AppShell createExelynTask(String executablePath, String[] arguments, String stdin, String workingDirectory) {
        return createExelynTask(new ExecutionCommand(ExelynShellManager.getNextShellId(), executablePath,
            arguments, stdin, workingDirectory, Runner.APP_SHELL.getName(), false));
    }

    /** Create a ExelynTask. */
    @Nullable
    public synchronized AppShell createExelynTask(ExecutionCommand executionCommand) {
        if (executionCommand == null) return null;

        Logger.logDebug(LOG_TAG, "Creating \"" + executionCommand.getCommandIdAndLabelLogString() + "\" ExelynTask");

        if (!Runner.APP_SHELL.equalsRunner(executionCommand.runner)) {
            Logger.logDebug(LOG_TAG, "Ignoring wrong runner \"" + executionCommand.runner + "\" command passed to createExelynTask()");
            return null;
        }

        executionCommand.setShellCommandShellEnvironment = true;

        if (Logger.getLogLevel() >= Logger.LOG_LEVEL_VERBOSE)
            Logger.logVerboseExtended(LOG_TAG, executionCommand.toString());

        AppShell newExelynTask = AppShell.execute(this, executionCommand, this,
            new ExelynShellEnvironment(), null,false);
        if (newExelynTask == null) {
            Logger.logError(LOG_TAG, "Failed to execute new ExelynTask command for:\n" + executionCommand.getCommandIdAndLabelLogString());
            // If the execution command was started for a plugin, then process the error
            if (executionCommand.isPluginExecutionCommand)
                ExelynPluginUtils.processPluginExecutionCommandError(this, LOG_TAG, executionCommand, false);
            else {
                Logger.logError(LOG_TAG, "Set log level to debug or higher to see error in logs");
                Logger.logErrorPrivateExtended(LOG_TAG, executionCommand.toString());
            }
            return null;
        }

        mShellManager.mExelynTasks.add(newExelynTask);

        // Remove the execution command from the pending plugin execution commands list since it has
        // now been processed
        if (executionCommand.isPluginExecutionCommand)
            mShellManager.mPendingPluginExecutionCommands.remove(executionCommand);

        updateNotification();

        return newExelynTask;
    }

    /** Callback received when a ExelynTask finishes. */
    @Override
    public void onAppShellExited(final AppShell exelynTask) {
        mHandler.post(() -> {
            if (exelynTask != null) {
                ExecutionCommand executionCommand = exelynTask.getExecutionCommand();

                Logger.logVerbose(LOG_TAG, "The onExelynTaskExited() callback called for \"" + executionCommand.getCommandIdAndLabelLogString() + "\" ExelynTask command");

                // If the execution command was started for a plugin, then process the results
                if (executionCommand != null && executionCommand.isPluginExecutionCommand)
                    ExelynPluginUtils.processPluginExecutionCommandResult(this, LOG_TAG, executionCommand);

                mShellManager.mExelynTasks.remove(exelynTask);
            }

            updateNotification();
        });
    }





    /** Execute a shell command in a foreground {@link ExelynSession}. */
    private void executeExelynSessionCommand(ExecutionCommand executionCommand) {
        if (executionCommand == null) return;

        Logger.logDebug(LOG_TAG, "Executing foreground \"" + executionCommand.getCommandIdAndLabelLogString() + "\" ExelynSession command");

        // Transform executable path to shell/session name, e.g. "/bin/do-something.sh" => "do-something.sh".
        if (executionCommand.shellName == null && executionCommand.executable != null)
            executionCommand.shellName = ShellUtils.getExecutableBasename(executionCommand.executable);

        ExelynSession newExelynSession = null;
        ShellCreateMode shellCreateMode = processShellCreateMode(executionCommand);
        if (shellCreateMode == null) return;
        if (ShellCreateMode.NO_SHELL_WITH_NAME.equals(shellCreateMode)) {
            newExelynSession = getExelynSessionForShellName(executionCommand.shellName);
            if (newExelynSession != null)
                Logger.logVerbose(LOG_TAG, "Existing ExelynSession with \"" + executionCommand.shellName + "\" shell name found for shell create mode \"" + shellCreateMode.getMode() + "\"");
            else
                Logger.logVerbose(LOG_TAG, "No existing ExelynSession with \"" + executionCommand.shellName + "\" shell name found for shell create mode \"" + shellCreateMode.getMode() + "\"");
        }

        if (newExelynSession == null)
            newExelynSession = createExelynSession(executionCommand);
        if (newExelynSession == null) return;

        handleSessionAction(DataUtils.getIntFromString(executionCommand.sessionAction,
            EXELYN_SERVICE.VALUE_EXTRA_SESSION_ACTION_SWITCH_TO_NEW_SESSION_AND_OPEN_ACTIVITY),
            newExelynSession.getTerminalSession());
    }

    /**
     * Create a {@link ExelynSession}.
     * Currently called by {@link ExelynTerminalSessionActivityClient#addNewSession(boolean, String)} to add a new {@link ExelynSession}.
     */
    @Nullable
    public ExelynSession createExelynSession(String executablePath, String[] arguments, String stdin,
                                             String workingDirectory, boolean isFailSafe, String sessionName) {
        ExecutionCommand executionCommand = new ExecutionCommand(ExelynShellManager.getNextShellId(),
            executablePath, arguments, stdin, workingDirectory, Runner.TERMINAL_SESSION.getName(), isFailSafe);
        executionCommand.shellName = sessionName;
        return createExelynSession(executionCommand);
    }

    /** Create a {@link ExelynSession}. */
    @Nullable
    public synchronized ExelynSession createExelynSession(ExecutionCommand executionCommand) {
        if (executionCommand == null) return null;

        Logger.logDebug(LOG_TAG, "Creating \"" + executionCommand.getCommandIdAndLabelLogString() + "\" ExelynSession");

        if (!Runner.TERMINAL_SESSION.equalsRunner(executionCommand.runner)) {
            Logger.logDebug(LOG_TAG, "Ignoring wrong runner \"" + executionCommand.runner + "\" command passed to createExelynSession()");
            return null;
        }

        executionCommand.setShellCommandShellEnvironment = true;
        executionCommand.terminalTranscriptRows = mProperties.getTerminalTranscriptRows();

        if (Logger.getLogLevel() >= Logger.LOG_LEVEL_VERBOSE)
            Logger.logVerboseExtended(LOG_TAG, executionCommand.toString());

        // If the execution command was started for a plugin, only then will the stdout be set
        // Otherwise if command was manually started by the user like by adding a new terminal session,
        // then no need to set stdout
        ExelynSession newExelynSession = ExelynSession.execute(this, executionCommand, getExelynTerminalSessionClient(),
            this, new ExelynShellEnvironment(), null, executionCommand.isPluginExecutionCommand);
        if (newExelynSession == null) {
            Logger.logError(LOG_TAG, "Failed to execute new ExelynSession command for:\n" + executionCommand.getCommandIdAndLabelLogString());
            // If the execution command was started for a plugin, then process the error
            if (executionCommand.isPluginExecutionCommand)
                ExelynPluginUtils.processPluginExecutionCommandError(this, LOG_TAG, executionCommand, false);
            else {
                Logger.logError(LOG_TAG, "Set log level to debug or higher to see error in logs");
                Logger.logErrorPrivateExtended(LOG_TAG, executionCommand.toString());
            }
            return null;
        }

        mShellManager.mExelynSessions.add(newExelynSession);

        // Remove the execution command from the pending plugin execution commands list since it has
        // now been processed
        if (executionCommand.isPluginExecutionCommand)
            mShellManager.mPendingPluginExecutionCommands.remove(executionCommand);

        // Notify {@link ExelynSessionsListViewController} that sessions list has been updated if
        // activity in is foreground
        if (mExelynTerminalSessionActivityClient != null)
            mExelynTerminalSessionActivityClient.exelynSessionListNotifyUpdated();

        updateNotification();

        // No need to recreate the activity since it likely just started and theme should already have applied
        ExelynActivity.updateExelynActivityStyling(this, false);

        return newExelynSession;
    }

    /** Remove a ExelynSession. */
    public synchronized int removeExelynSession(TerminalSession sessionToRemove) {
        int index = getIndexOfSession(sessionToRemove);

        if (index >= 0)
            mShellManager.mExelynSessions.get(index).finish();

        return index;
    }

    /** Callback received when a {@link ExelynSession} finishes. */
    @Override
    public void onExelynSessionExited(final ExelynSession exelynSession) {
        if (exelynSession != null) {
            ExecutionCommand executionCommand = exelynSession.getExecutionCommand();

            Logger.logVerbose(LOG_TAG, "The onExelynSessionExited() callback called for \"" + executionCommand.getCommandIdAndLabelLogString() + "\" ExelynSession command");

            // If the execution command was started for a plugin, then process the results
            if (executionCommand != null && executionCommand.isPluginExecutionCommand)
                ExelynPluginUtils.processPluginExecutionCommandResult(this, LOG_TAG, executionCommand);

            mShellManager.mExelynSessions.remove(exelynSession);

            // Notify {@link ExelynSessionsListViewController} that sessions list has been updated if
            // activity in is foreground
            if (mExelynTerminalSessionActivityClient != null)
                mExelynTerminalSessionActivityClient.exelynSessionListNotifyUpdated();
        }

        updateNotification();
    }





    private ShellCreateMode processShellCreateMode(@NonNull ExecutionCommand executionCommand) {
        if (ShellCreateMode.ALWAYS.equalsMode(executionCommand.shellCreateMode))
            return ShellCreateMode.ALWAYS; // Default
        else if (ShellCreateMode.NO_SHELL_WITH_NAME.equalsMode(executionCommand.shellCreateMode))
            if (DataUtils.isNullOrEmpty(executionCommand.shellName)) {
                ExelynPluginUtils.setAndProcessPluginExecutionCommandError(this, LOG_TAG, executionCommand, false,
                    getString(R.string.error_exelyn_service_execution_command_shell_name_unset, executionCommand.shellCreateMode));
                return null;
            } else {
               return ShellCreateMode.NO_SHELL_WITH_NAME;
            }
        else {
            ExelynPluginUtils.setAndProcessPluginExecutionCommandError(this, LOG_TAG, executionCommand, false,
                getString(R.string.error_exelyn_service_unsupported_execution_command_shell_create_mode, executionCommand.shellCreateMode));
            return null;
        }
    }

    /** Process session action for new session. */
    private void handleSessionAction(int sessionAction, TerminalSession newTerminalSession) {
        Logger.logDebug(LOG_TAG, "Processing sessionAction \"" + sessionAction + "\" for session \"" + newTerminalSession.mSessionName + "\"");

        switch (sessionAction) {
            case EXELYN_SERVICE.VALUE_EXTRA_SESSION_ACTION_SWITCH_TO_NEW_SESSION_AND_OPEN_ACTIVITY:
                setCurrentStoredTerminalSession(newTerminalSession);
                if (mExelynTerminalSessionActivityClient != null)
                    mExelynTerminalSessionActivityClient.setCurrentSession(newTerminalSession);
                startExelynActivity();
                break;
            case EXELYN_SERVICE.VALUE_EXTRA_SESSION_ACTION_KEEP_CURRENT_SESSION_AND_OPEN_ACTIVITY:
                if (getExelynSessionsSize() == 1)
                    setCurrentStoredTerminalSession(newTerminalSession);
                startExelynActivity();
                break;
            case EXELYN_SERVICE.VALUE_EXTRA_SESSION_ACTION_SWITCH_TO_NEW_SESSION_AND_DONT_OPEN_ACTIVITY:
                setCurrentStoredTerminalSession(newTerminalSession);
                if (mExelynTerminalSessionActivityClient != null)
                    mExelynTerminalSessionActivityClient.setCurrentSession(newTerminalSession);
                break;
            case EXELYN_SERVICE.VALUE_EXTRA_SESSION_ACTION_KEEP_CURRENT_SESSION_AND_DONT_OPEN_ACTIVITY:
                if (getExelynSessionsSize() == 1)
                    setCurrentStoredTerminalSession(newTerminalSession);
                break;
            default:
                Logger.logError(LOG_TAG, "Invalid sessionAction: \"" + sessionAction + "\". Force using default sessionAction.");
                handleSessionAction(EXELYN_SERVICE.VALUE_EXTRA_SESSION_ACTION_SWITCH_TO_NEW_SESSION_AND_OPEN_ACTIVITY, newTerminalSession);
                break;
        }
    }

    /** Launch the {@link }ExelynActivity} to bring it to foreground. */
    private void startExelynActivity() {
        // For android >= 10, apps require Display over other apps permission to start foreground activities
        // from background (services). If it is not granted, then ExelynSessions that are started will
        // show in Exelyn notification but will not run until user manually clicks the notification.
        if (PermissionUtils.validateDisplayOverOtherAppsPermissionForPostAndroid10(this, true)) {
            ExelynActivity.startExelynActivity(this);
        } else {
            ExelynAppSharedPreferences preferences = ExelynAppSharedPreferences.build(this);
            if (preferences == null) return;
            if (preferences.arePluginErrorNotificationsEnabled(false))
                Logger.showToast(this, this.getString(R.string.error_display_over_other_apps_permission_not_granted_to_start_terminal), true);
        }
    }





    /** If {@link ExelynActivity} has not bound to the {@link ExelynService} yet or is destroyed, then
     * interface functions requiring the activity should not be available to the terminal sessions,
     * so we just return the {@link #mExelynTerminalSessionServiceClient}. Once {@link ExelynActivity} bind
     * callback is received, it should call {@link #setExelynTerminalSessionClient} to set the
     * {@link ExelynService#mExelynTerminalSessionActivityClient} so that further terminal sessions are directly
     * passed the {@link ExelynTerminalSessionActivityClient} object which fully implements the
     * {@link TerminalSessionClient} interface.
     *
     * @return Returns the {@link ExelynTerminalSessionActivityClient} if {@link ExelynActivity} has bound with
     * {@link ExelynService}, otherwise {@link ExelynTerminalSessionServiceClient}.
     */
    public synchronized ExelynTerminalSessionClientBase getExelynTerminalSessionClient() {
        if (mExelynTerminalSessionActivityClient != null)
            return mExelynTerminalSessionActivityClient;
        else
            return mExelynTerminalSessionServiceClient;
    }

    /** This should be called when {@link ExelynActivity#onServiceConnected} is called to set the
     * {@link ExelynService#mExelynTerminalSessionActivityClient} variable and update the {@link TerminalSession}
     * and {@link TerminalEmulator} clients in case they were passed {@link ExelynTerminalSessionServiceClient}
     * earlier.
     *
     * @param exelynTerminalSessionActivityClient The {@link ExelynTerminalSessionActivityClient} object that fully
     * implements the {@link TerminalSessionClient} interface.
     */
    public synchronized void setExelynTerminalSessionClient(ExelynTerminalSessionActivityClient exelynTerminalSessionActivityClient) {
        mExelynTerminalSessionActivityClient = exelynTerminalSessionActivityClient;

        for (int i = 0; i < mShellManager.mExelynSessions.size(); i++)
            mShellManager.mExelynSessions.get(i).getTerminalSession().updateTerminalSessionClient(mExelynTerminalSessionActivityClient);
    }

    /** This should be called when {@link ExelynActivity} has been destroyed and in {@link #onUnbind(Intent)}
     * so that the {@link ExelynService} and {@link TerminalSession} and {@link TerminalEmulator}
     * clients do not hold an activity references.
     */
    public synchronized void unsetExelynTerminalSessionClient() {
        for (int i = 0; i < mShellManager.mExelynSessions.size(); i++)
            mShellManager.mExelynSessions.get(i).getTerminalSession().updateTerminalSessionClient(mExelynTerminalSessionServiceClient);

        mExelynTerminalSessionActivityClient = null;
    }





    private Notification buildNotification() {
        Resources res = getResources();

        // Set pending intent to be launched when notification is clicked
        Intent notificationIntent = ExelynActivity.newInstance(this);
        PendingIntent contentIntent = PendingIntent.getActivity(this, 0, notificationIntent, 0);


        // Set notification text
        int sessionCount = getExelynSessionsSize();
        int taskCount = mShellManager.mExelynTasks.size();
        String notificationText = sessionCount + " session" + (sessionCount == 1 ? "" : "s");
        if (taskCount > 0) {
            notificationText += ", " + taskCount + " task" + (taskCount == 1 ? "" : "s");
        }

        final boolean wakeLockHeld = mWakeLock != null;
        if (wakeLockHeld) notificationText += " (wake lock held)";


        // Set notification priority
        // If holding a wake or wifi lock consider the notification of high priority since it's using power,
        // otherwise use a low priority
        int priority = (wakeLockHeld) ? Notification.PRIORITY_HIGH : Notification.PRIORITY_LOW;


        // Build the notification
        Notification.Builder builder =  NotificationUtils.geNotificationBuilder(this,
            ExelynConstants.EXELYN_APP_NOTIFICATION_CHANNEL_ID, priority,
            ExelynConstants.EXELYN_APP_NAME, notificationText, null,
            contentIntent, null, NotificationUtils.NOTIFICATION_MODE_SILENT);
        if (builder == null)  return null;

        // No need to show a timestamp:
        builder.setShowWhen(false);

        // Set notification icon
        builder.setSmallIcon(R.drawable.ic_service_notification);

        // Set background color for small notification icon
        builder.setColor(0xFF607D8B);

        // ExelynSessions are always ongoing
        builder.setOngoing(true);


        // Set Exit button action
        Intent exitIntent = new Intent(this, ExelynService.class).setAction(EXELYN_SERVICE.ACTION_STOP_SERVICE);
        builder.addAction(android.R.drawable.ic_delete, res.getString(R.string.notification_action_exit), PendingIntent.getService(this, 0, exitIntent, 0));


        // Set Wakelock button actions
        String newWakeAction = wakeLockHeld ? EXELYN_SERVICE.ACTION_WAKE_UNLOCK : EXELYN_SERVICE.ACTION_WAKE_LOCK;
        Intent toggleWakeLockIntent = new Intent(this, ExelynService.class).setAction(newWakeAction);
        String actionTitle = res.getString(wakeLockHeld ? R.string.notification_action_wake_unlock : R.string.notification_action_wake_lock);
        int actionIcon = wakeLockHeld ? android.R.drawable.ic_lock_idle_lock : android.R.drawable.ic_lock_lock;
        builder.addAction(actionIcon, actionTitle, PendingIntent.getService(this, 0, toggleWakeLockIntent, 0));


        return builder.build();
    }

    private void setupNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;

        NotificationUtils.setupNotificationChannel(this, ExelynConstants.EXELYN_APP_NOTIFICATION_CHANNEL_ID,
            ExelynConstants.EXELYN_APP_NOTIFICATION_CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW);
    }

    /** Update the shown foreground service notification after making any changes that affect it. */
    private synchronized void updateNotification() {
        if (mWakeLock == null && mShellManager.mExelynSessions.isEmpty() && mShellManager.mExelynTasks.isEmpty()) {
            // Exit if we are updating after the user disabled all locks with no sessions or tasks running.
            requestStopService();
        } else {
            ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).notify(ExelynConstants.EXELYN_APP_NOTIFICATION_ID, buildNotification());
        }
    }





    private void setCurrentStoredTerminalSession(TerminalSession terminalSession) {
        if (terminalSession == null) return;
        // Make the newly created session the current one to be displayed
        ExelynAppSharedPreferences preferences = ExelynAppSharedPreferences.build(this);
        if (preferences == null) return;
        preferences.setCurrentSession(terminalSession.mHandle);
    }

    public synchronized boolean isExelynSessionsEmpty() {
        return mShellManager.mExelynSessions.isEmpty();
    }

    public synchronized int getExelynSessionsSize() {
        return mShellManager.mExelynSessions.size();
    }

    public synchronized List<ExelynSession> getExelynSessions() {
        return mShellManager.mExelynSessions;
    }

    @Nullable
    public synchronized ExelynSession getExelynSession(int index) {
        if (index >= 0 && index < mShellManager.mExelynSessions.size())
            return mShellManager.mExelynSessions.get(index);
        else
            return null;
    }

    @Nullable
    public synchronized ExelynSession getExelynSessionForTerminalSession(TerminalSession terminalSession) {
        if (terminalSession == null) return null;

        for (int i = 0; i < mShellManager.mExelynSessions.size(); i++) {
            if (mShellManager.mExelynSessions.get(i).getTerminalSession().equals(terminalSession))
                return mShellManager.mExelynSessions.get(i);
        }

        return null;
    }

    public synchronized ExelynSession getLastExelynSession() {
        return mShellManager.mExelynSessions.isEmpty() ? null : mShellManager.mExelynSessions.get(mShellManager.mExelynSessions.size() - 1);
    }

    public synchronized int getIndexOfSession(TerminalSession terminalSession) {
        if (terminalSession == null) return -1;

        for (int i = 0; i < mShellManager.mExelynSessions.size(); i++) {
            if (mShellManager.mExelynSessions.get(i).getTerminalSession().equals(terminalSession))
                return i;
        }
        return -1;
    }

    public synchronized TerminalSession getTerminalSessionForHandle(String sessionHandle) {
        TerminalSession terminalSession;
        for (int i = 0, len = mShellManager.mExelynSessions.size(); i < len; i++) {
            terminalSession = mShellManager.mExelynSessions.get(i).getTerminalSession();
            if (terminalSession.mHandle.equals(sessionHandle))
                return terminalSession;
        }
        return null;
    }

    public synchronized AppShell getExelynTaskForShellName(String name) {
        if (DataUtils.isNullOrEmpty(name)) return null;
        AppShell appShell;
        for (int i = 0, len = mShellManager.mExelynTasks.size(); i < len; i++) {
            appShell = mShellManager.mExelynTasks.get(i);
            String shellName = appShell.getExecutionCommand().shellName;
            if (shellName != null && shellName.equals(name))
                return appShell;
        }
        return null;
    }

    public synchronized ExelynSession getExelynSessionForShellName(String name) {
        if (DataUtils.isNullOrEmpty(name)) return null;
        ExelynSession exelynSession;
        for (int i = 0, len = mShellManager.mExelynSessions.size(); i < len; i++) {
            exelynSession = mShellManager.mExelynSessions.get(i);
            String shellName = exelynSession.getExecutionCommand().shellName;
            if (shellName != null && shellName.equals(name))
                return exelynSession;
        }
        return null;
    }



    public boolean wantsToStop() {
        return mWantsToStop;
    }

}
