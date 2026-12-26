package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.pm.Signature;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.cert.CertificateFactory;
import java.io.InputStream;

public final class KoiWeatherTest {
    private static void check(boolean passed) {
        if (!passed) throw new AssertionError();
    }

    private static void drain() throws Exception {
        HourlyStore.WORKER.submit(new Runnable() { @Override public void run() {} }).get();
    }

    private interface Failure { void run() throws Exception; }

    private static void rejected(Failure operation) throws Exception {
        try { operation.run(); throw new AssertionError("Unexpected provider access"); }
        catch (IllegalStateException | SecurityException expected) {}
    }

    public static void main(String[] args) throws Exception {
        try {
            Context context = new Context();
            try (InputStream input = Files.newInputStream(Paths.get(args[0]))) {
                context.pm.info.signatures = new Signature[] {new Signature(
                        CertificateFactory.getInstance("X.509").generateCertificate(input).getEncoded())};
            }
            Signature[] original = context.pm.info.signatures;
            HourlyStore first = new HourlyStore("first"), second = new HourlyStore("second");
            context.resolver.enabled = false;
            rejected(() -> KoiWeather.use(context, first));
            check(KoiWeather.source(context).isEmpty() && context.resolver.writes == 0);
            context.resolver.enabled = true;
            check(KoiWeather.use(context, first).contains("using"));
            check(KoiWeather.selected(context, "first") && !KoiWeather.selected(context, ""));
            check(context.resolver.writes == 1 && context.resolver.deletes == 1);
            check(context.resolver.reading.size() == 3);
            check(context.resolver.reading.get("observed_at") instanceof Long);
            check(context.resolver.reading.get("code").equals(63));
            check(context.resolver.reading.get("is_day").equals(1));
            KoiWeather.sync(context, second); drain();
            check(context.resolver.writes == 1);
            KoiWeather.use(context, second);
            check(!KoiWeather.selected(context, "first") && KoiWeather.selected(context, "second"));
            KoiWeather.sync(context, first); drain();
            check(context.resolver.writes == 2);
            int cleared = context.resolver.deletes;
            KoiWeather.cityChanged(context, "first"); drain();
            check(context.resolver.deletes == cleared);
            KoiWeather.cityChanged(context, "second"); drain();
            check(context.resolver.deletes == cleared + 1 && context.resolver.reading == null);
            second.stale = true;
            KoiWeather.sync(context, second); drain();
            check(context.resolver.deletes == cleared + 2);
            second.stale = false; second.reading = null;
            check(KoiWeather.use(context, second).contains("Refresh"));
            check(context.resolver.writes == 2);
            second.reading = new HourlyForecast.Current();
            context.resolver.enabled = false;
            KoiWeather.sync(context, second); drain();
            check(context.resolver.writes == 2);
            context.resolver.enabled = true;
            java.util.concurrent.CountDownLatch release = new java.util.concurrent.CountDownLatch(1);
            HourlyStore.WORKER.execute(() -> {
                try { release.await(); } catch (InterruptedException stopped) { Thread.currentThread().interrupt(); }
            });
            KoiWeather.sync(context, second);
            KoiWeather.revoke(context);
            release.countDown();
            drain();
            check(context.resolver.writes == 2);
            check(KoiWeather.source(context).isEmpty());
            KoiWeather.sync(context, second); drain();
            check(context.resolver.writes == 2);
            check(KoiWeather.stop(context).equals("Weather sharing stopped."));
            check(KoiWeather.source(context).isEmpty());
            check(context.resolver.reading == null);
            first.airQuality = true;
            rejected(() -> KoiWeather.use(context, first));
            first.airQuality = false; first.city = null;
            rejected(() -> KoiWeather.use(context, first));
            int queried = context.resolver.queries;
            context.pm.provider.packageName = "other";
            rejected(() -> KoiWeather.enabled(context));
            check(context.resolver.queries == queried);
            context.pm.provider.packageName = "com.jeremykenedy.koipond";
            context.pm.provider.enabled = false;
            rejected(() -> KoiWeather.enabled(context));
            context.pm.provider.enabled = true;
            context.pm.info.signatures = new Signature[] {new Signature(new byte[]{1, 2, 3})};
            rejected(() -> KoiWeather.enabled(context));
            context.pm.info.signatures = null;
            rejected(() -> KoiWeather.enabled(context));
            check(KoiWeather.stop(context).contains("Sharing stopped in Fire TV UI"));
            context.pm.info.signatures = original;
            context.resolver.missing = true;
            rejected(() -> KoiWeather.enabled(context));
            check(context.resolver.writes == 2);
        } finally {
            HourlyStore.WORKER.shutdownNow();
        }
        System.out.println("Explicit weather consent, source ownership, stale clearing and publisher checks passed.");
    }
}
