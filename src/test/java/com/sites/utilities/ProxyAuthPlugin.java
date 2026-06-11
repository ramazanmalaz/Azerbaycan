package com.sites.utilities;

import java.io.*;
import java.util.Base64;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;



import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ProxyAuthPlugin {
    public static File createProxyAuthExtension(String host, int port, String username, String password) throws Exception {
        String manifest = "{\n" +
                "  \"version\": \"1.0.0\",\n" +
                "  \"manifest_version\": 2,\n" +
                "  \"name\": \"Chrome Proxy\",\n" +
                "  \"permissions\": [\"proxy\", \"tabs\", \"unlimitedStorage\", \"storage\", \"<all_urls>\", \"webRequest\", \"webRequestBlocking\"],\n" +
                "  \"background\": {\n" +
                "    \"scripts\": [\"background.js\"]\n" +
                "  },\n" +
                "  \"minimum_chrome_version\":\"22.0.0\"\n" +
                "}";

        String background = "var config = {\n" +
                "  mode: \"fixed_servers\",\n" +
                "  rules: {\n" +
                "    singleProxy: {\n" +
                "      scheme: \"socks5\",\n" +
                "      host: \"" + host + "\",\n" +
                "      port: " + port + "\n" +
                "    },\n" +
                "    bypassList: [\"localhost\"]\n" +
                "  }\n" +
                "};\n" +
                "chrome.proxy.settings.set({value: config, scope: \"regular\"}, function() {});\n" +
                "function callbackFn(details) {\n" +
                "  return {\n" +
                "    authCredentials: {\n" +
                "      username: \"" + username + "\",\n" +
                "      password: \"" + password + "\"\n" +
                "    }\n" +
                "  };\n" +
                "}\n" +
                "chrome.webRequest.onAuthRequired.addListener(\n" +
                "  callbackFn,\n" +
                "  {urls: [\"<all_urls>\"]},\n" +
                "  ['blocking']\n" +
                ");";

        File extensionFile = File.createTempFile("proxy_auth_plugin", ".zip");
        ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(extensionFile));

        zip.putNextEntry(new ZipEntry("manifest.json"));
        zip.write(manifest.getBytes());
        zip.closeEntry();

        zip.putNextEntry(new ZipEntry("background.js"));
        zip.write(background.getBytes());
        zip.closeEntry();

        zip.close();
        return extensionFile;
    }
}






