package com.jeremykenedy.firetv.ui;
import android.os.Handler;
import android.content.pm.PackageManager;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
public final class HomeRedirectTest {
    static void event(HomeRedirectService service,String pkg,String cls) {
        service.onAccessibilityEvent(new AccessibilityEvent(pkg,cls));
    }
    static void home(HomeRedirectService service) {
        event(service,"com.amazon.tv.launcher","com.amazon.tv.launcher.ui.HomeActivity_vNext");
    }
    private static HomeRedirectService reconnect(String pkg, boolean navigation, boolean featured) {
        HomeRedirectService service = new HomeRedirectService();
        service.root = new android.view.accessibility.AccessibilityNodeInfo(pkg);
        service.root.navigation = navigation;
        service.root.featured = featured;
        service.onServiceConnected();
        return service;
    }

    private static void reconnectOnAmazonHome() {
        String amazon = "com.amazon.tv.launcher";
        HomeRedirectService service = reconnect(amazon, true, true);
        if (service.info.flags != 80) throw new AssertionError("Existing Fire TV window unavailable");
        Handler.pending.run();
        if (service.info.flags != 16) throw new AssertionError("Kept temporary window access");
        if (service.launches != 1 || !service.root.recycled) throw new AssertionError("Missed existing Home");
        home(service);
        if (service.launches != 1) throw new AssertionError("Duplicate Home after reconnect");
        service.onDestroy();

        for (String screen : new String[]{"app", "settings", "no nav", "sleep", "disabled", "missing"}) {
            HomeControl.enabled = true;
            service = reconnect(screen.equals("app") ? "tv.own.owntv" : amazon,
                    !screen.equals("no nav"), !screen.equals("settings"));
            service.power.interactive = !screen.equals("sleep");
            HomeControl.enabled = !screen.equals("disabled");
            if (screen.equals("missing")) service.root = null;
            Runnable check = Handler.pending;
            Handler.pending = null;
            check.run();
            if (service.launches != 0 || Handler.pending != null || service.info.flags != 16) throw new AssertionError(screen);
            service.onDestroy();
        }
        HomeControl.enabled = true;
        service = reconnect(amazon, true, true);
        event(service, amazon, "com.amazon.tv.launcher.ui.MainSettingsActivity");
        if (Handler.pending != null || service.info.flags != 16) throw new AssertionError("Interrupted Settings after reconnect");
        service.onDestroy();
        DeviceSettings.fire = false;
        service = reconnect(amazon, true, true);
        if (Handler.pending != null) throw new AssertionError("Checked Amazon UI on Android TV");
        service.onDestroy();
    }

    public static void main(String[] args) {
        reconnectOnAmazonHome();
        HomeRedirectService service=new HomeRedirectService();
        event(service,"com.jeremykenedy.firetv.ui","com.jeremykenedy.firetv.ui.ScreensaverActivity");
        home(service);
        if(service.launches!=1||Handler.pending==null||Handler.delay!=6000)throw new AssertionError("Home from own settings was deferred and can be swallowed by a transient window");
        if(service.lastLaunch.flags!=7||!"home".equals(service.lastLaunch.category))throw new AssertionError("Home intent flags or category changed");
        event(service,"tv.own.owntv","tv.own.owntv.MainActivity");home(service);
        if(service.launches!=2)throw new AssertionError("App-switch Home did not return");
        event(service,"com.amazon.tv.settings.v2","com.amazon.tv.settings.MainActivity");home(service);
        if(Handler.pending==null||service.launches!=2)throw new AssertionError("Native settings handoff lost its grace period");
        event(service,"com.amazon.tv.launcher","com.amazon.tv.launcher.ui.MainSettingsActivity");
        if(Handler.pending!=null)throw new AssertionError("Native settings was interrupted by pending redirect");
        event(service,"tv.own.owntv","tv.own.owntv.MainActivity");
        service.failLaunch=true;
        try { home(service); }
        catch(RuntimeException failure) { throw new AssertionError("Launch failure escaped the accessibility callback",failure); }
        if(service.launches!=2||service.attempts!=3)throw new AssertionError("Failed launch changed successful routing");
        if(!Log.entries.contains("Window Home launch failed")||Log.entries.toString().contains("synthetic private detail"))throw new AssertionError("Missing or sensitive failure diagnostics");
        service.failLaunch=false;
        home(service);
        if(service.launches!=3||service.attempts!=4)throw new AssertionError("A transient failure broke the next Home");

        android.os.SystemClock.now+=120;
        home(service);
        if(service.attempts!=4||Handler.pending==null)throw new AssertionError("Repeated window event launched Home twice or canceled recovery");
        android.os.SystemClock.now+=500;
        PackageManager.missing=true;
        home(service);
        if(service.attempts!=4||!Log.entries.contains("Window Home unavailable"))throw new AssertionError("Missing launcher did not retain system Home");
        PackageManager.missing=false;
        PackageManager.failResolution=true;
        try { home(service); }
        catch(RuntimeException failure) { throw new AssertionError("Resolver failure escaped the accessibility callback",failure); }
        if(service.attempts!=4||Log.entries.toString().contains("synthetic resolver detail"))throw new AssertionError("Resolver failure launched or exposed details");
        PackageManager.failResolution=false;

        event(service,"com.amazon.tv.settings.v2","com.amazon.tv.settings.MainActivity");
        home(service);
        if(Handler.pending==null)throw new AssertionError("Failure handling removed the settings grace period");
        service.failLaunch=true;
        Runnable pending=Handler.pending;Handler.pending=null;
        try { pending.run(); }
        catch(RuntimeException failure) { throw new AssertionError("Deferred launch failure escaped its callback",failure); }
        service.failLaunch=false;
        event(service,"tv.own.owntv","tv.own.owntv.MainActivity");home(service);
        if(service.launches!=4||service.attempts!=6)throw new AssertionError("Deferred failure broke later Home routing");
        service.onDestroy();
        HomeRedirectService recovery=new HomeRedirectService();
        recovery.root=new android.view.accessibility.AccessibilityNodeInfo("com.amazon.tv.launcher");
        home(recovery);
        int before=recovery.attempts;
        // The second Home clears the OS launch queue without a new window event.
        Runnable retry=Handler.pending;Handler.pending=null;
        retry.run();
        if(recovery.attempts!=before+1||Handler.pending==null||!recovery.root.recycled)
            throw new AssertionError("A canceled OS launch was never retried");
        event(recovery,"com.jeremykenedy.firetv.ui","com.jeremykenedy.firetv.ui.MainActivity");
        if(Handler.pending!=null)throw new AssertionError("Successful Home kept retrying");
        home(recovery);
        recovery.root=new android.view.accessibility.AccessibilityNodeInfo("tv.own.owntv");
        before=recovery.attempts;
        retry=Handler.pending;Handler.pending=null;retry.run();
        if(recovery.attempts!=before||Handler.pending!=null)throw new AssertionError("Retry interrupted another app without a window event");
        home(recovery);
        event(recovery,"com.amazon.tv.launcher","com.amazon.tv.launcher.ui.MainSettingsActivity");
        if(Handler.pending!=null)throw new AssertionError("Retry interrupted Amazon settings");
        home(recovery);
        FactoryHome.active=true;
        home(recovery);
        if(Handler.pending!=null)throw new AssertionError("Retry interrupted explicit Factory UI");
        FactoryHome.active=false;
        home(recovery);
        recovery.root=null;
        before=recovery.attempts;
        retry=Handler.pending;Handler.pending=null;retry.run();
        if(recovery.attempts!=before||Handler.pending==null)throw new AssertionError("Missing window was treated as confirmed Home");
        recovery.power.interactive=false;
        retry=Handler.pending;Handler.pending=null;retry.run();
        if(recovery.attempts!=before||Handler.pending!=null)throw new AssertionError("Retry continued while asleep");
        recovery.power.interactive=true;
        home(recovery);recovery.onInterrupt();
        if(Handler.pending!=null)throw new AssertionError("Interrupted service kept retrying");
        home(recovery);recovery.onDestroy();
        if(Handler.pending!=null)throw new AssertionError("Destroyed service kept retrying");
        System.out.println("Home routing and transient launch failure recovery passed");
    }
}
