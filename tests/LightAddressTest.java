package com.jeremykenedy.firetv.ui;

public final class LightAddressTest {
    public static void main(String[] args) {
        String server = "https://home.example:8123";
        if (!(server + "/").equals(LightAddress.server(server).toString())
                || !LightAddress.server(server).equals(LightAddress.server(server + "/")))
            throw new AssertionError("Keep the HTTPS server and port");
        for (String invalid : new String[]{"http://192.168.1.1", "https://name@home.example", server + "/api",
                server + "?token=x", server + "#fragment", server + "//elsewhere", "https://host:90000"})
            if (LightAddress.server(invalid) != null) throw new AssertionError(invalid);
        if (!LightAddress.valid("light.tv_room_2")) throw new AssertionError("Light ID");
        for (String invalid : new String[]{"light.", "lock.door", "switch.fan", "light.a,light.b",
                "light.x/y", "light.x?y", "light.x\n", "light.*", "all"})
            if (LightAddress.valid(invalid)) throw new AssertionError(invalid);
    }
}
