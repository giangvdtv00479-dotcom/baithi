package com.demo.selenium.utils;

import com.demo.AppServer;
import org.apache.catalina.startup.Tomcat;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public final class ServerManager {

    private static final int DEFAULT_PORT = Integer.parseInt(
            System.getProperty("port", System.getenv().getOrDefault("PORT", "8080"))
    );

    private static Tomcat embeddedTomcat;
    private static boolean startedByTests = false;

    private ServerManager() {
    }

    public static String getBaseUrl() {
        return System.getProperty("app.baseUrl", "http://localhost:" + DEFAULT_PORT);
    }

    public static synchronized void ensureStarted() {
        if (isPortOpen("127.0.0.1", DEFAULT_PORT)) {
            return;
        }
        try {
            embeddedTomcat = AppServer.createAndStart(DEFAULT_PORT);
            startedByTests = true;
            Runtime.getRuntime().addShutdownHook(new Thread(ServerManager::stopIfStartedByTests));
            waitForPortReady("127.0.0.1", DEFAULT_PORT, 15_000);
        } catch (Exception e) {
            throw new IllegalStateException("Không thể tự khởi động AppServer tại cổng " + DEFAULT_PORT, e);
        }
    }

    public static synchronized void stopIfStartedByTests() {
        if (startedByTests && embeddedTomcat != null) {
            try {
                embeddedTomcat.stop();
                embeddedTomcat.destroy();
            } catch (Exception ignored) {
            } finally {
                embeddedTomcat = null;
                startedByTests = false;
            }
        }
    }

    private static boolean isPortOpen(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 1000);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static void waitForPortReady(String host, int port, long timeoutMs) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (isPortOpen(host, port)) {
                return;
            }
            Thread.sleep(200);
        }
        throw new IllegalStateException("AppServer không mở cổng " + port + " trong " + timeoutMs + "ms");
    }
}
