package com.jeremykenedy.firetv.ui;

import java.net.URI;

final class LightAddress {
    static URI server(String address) {
        URI uri = ServerCheck.address(address);
        if (uri == null || !"https".equals(uri.getScheme())
                || !uri.getRawPath().matches("/?") || uri.getRawAuthority().contains("%")) return null;
        return uri.resolve("/");
    }

    static boolean valid(String entity) {
        return entity != null && entity.matches("light\\.[a-z0-9_]{1,128}");
    }
}
