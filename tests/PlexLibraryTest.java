package com.jeremykenedy.firetv.ui;

import org.json.JSONObject;

import java.util.List;

public final class PlexLibraryTest {
    public static void main(String[] args) throws Exception {
        check(
                PlexValues.serverBase("http://192.168.1.2:32400/web/index.html#!/")
                        .equals("http://192.168.1.2:32400"),
                "Browser addresses must normalize to the server base.");
        for (String bad :
                new String[] {
                    "file:///tmp/server",
                    "http://user:secret@server:32400",
                    "https://server/?X-Plex-Token=example",
                    "https://server/not-a-server"
                }) {
            try {
                PlexValues.serverBase(bad);
                throw new AssertionError("Unsafe server address accepted.");
            } catch (IllegalArgumentException expected) {
            }
        }
        check(
                !PlexValues.libraryPath("https://outside.example/poster"),
                "Artwork must stay on the authorized server.");
        check(!PlexValues.libraryPath("/library/../account"), "Artwork must stay in the library.");
        check(
                !PlexValues.libraryPath("/library/image?token=example"),
                "Credentials must not be accepted in artwork URLs.");
        String image = "/" + new String(new char[64]).replace('\0', 'a') + ".jpg";
        check(PlexValues.artworkName(image) != null, "Own cached artwork must resolve.");
        for (String path :
                new String[] {
                    "/../connection.enc",
                    "/%2e%2e/connection.enc",
                    image + "/extra",
                    image + "?token=example"
                }) {
            check(
                    PlexValues.artworkName(path) == null,
                    "Private artwork must reject paths outside its exact file namespace.");
        }
        String serverA = new String(new char[64]).replace('\0', 'a');
        String serverB = new String(new char[64]).replace('\0', 'b');
        String identity = PlexValues.providerItemId(serverA, "42");
        check(identity.equals(PlexValues.providerItemId(serverA, "42")),
                "An item must keep one provider identity across both personal feeds and reconnects.");
        check(!identity.equals(PlexValues.providerItemId(serverB, "42")),
                "The same rating key on a different server must not inherit a hidden-item choice.");
        String metadata =
                "{\"MediaContainer\":{\"Metadata\":[{\"ratingKey\":\"42\",\"type\":\"episode\",\"title\":\"Episode\",\"grandparentTitle\":\"Series\",\"grandparentRatingKey\":\"100\",\"art\":\"/library/metadata/42/art/1\",\"viewOffset\":123,\"duration\":500},{\"ratingKey\":\"42\",\"type\":\"episode\",\"title\":\"Episode\"},{\"ratingKey\":\"bad/id\",\"type\":\"movie\",\"title\":\"Invalid\"}]}}";
        List<PlexLibrary.Item> items = PlexLibrary.items(new JSONObject(metadata));
        check(
                items.size() == 1 && items.get(0).id.equals("42"),
                "Invalid IDs must be rejected and duplicate media deduplicated.");
        check(items.get(0).title.contains("Series"), "Episodes need a useful series title.");
        check(items.get(0).seriesId.equals("100") && items.get(0).seriesTitle.equals("Series"),
                "Series identity must come from the explicit grandparent rating key.");
        List<PlexLibrary.Item> missingSeries = PlexLibrary.items(new JSONObject(
                "{\"MediaContainer\":{\"Metadata\":[{\"ratingKey\":\"43\",\"type\":\"episode\",\"title\":\"Episode\",\"grandparentTitle\":\"Series\"},{\"ratingKey\":\"44\",\"type\":\"show\",\"title\":\"Series\"}]}}"));
        check(missingSeries.get(0).seriesId.isEmpty() && missingSeries.get(1).seriesId.equals("44"),
                "Titles cannot infer a missing series ID; show metadata uses its own verified ID.");
        List<PlexLibrary.Item> hubs =
                PlexLibrary.items(
                        new JSONObject(
                                "{\"MediaContainer\":{\"Hub\":[{\"Metadata\":[{\"ratingKey\":\"7\",\"type\":\"movie\",\"title\":\"Movie\",\"thumb\":\"https://outside.example/art\"}]}]}}"));
        check(
                hubs.size() == 1 && hubs.get(0).art == null,
                "External art must not receive the server credential.");
        check(
                PlexLibrary.items(new JSONObject("{\"MediaContainer\":{\"Metadata\":[]}}"))
                        .isEmpty(),
                "A successful empty library stays empty.");
        check(PlexLibrary.items(new JSONObject("{\"MediaContainer\":{\"size\":0}}")).isEmpty(),
                "Plex can omit Metadata for an empty library.");
        for (String invalid : new String[] {
                "{}", "{\"MediaContainer\":{\"size\":1}}",
                "{\"MediaContainer\":{\"Metadata\":{}}}",
                "{\"MediaContainer\":{\"Hub\":[{\"size\":1}]}}"
        }) {
            try {
                PlexLibrary.items(new JSONObject(invalid));
                throw new AssertionError("An incomplete response must not clear saved cards.");
            } catch (IllegalArgumentException expected) {
            }
        }
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
