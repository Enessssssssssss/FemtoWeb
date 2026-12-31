package com.femtoweb.browser;

import android.os.Build;

import java.util.Arrays;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Read-only diagnostics for the TLS capabilities exposed by the Android
 * platform. This does not change WebView networking or certificate checks.
 */
public final class NetworkDiagnostics {

    private NetworkDiagnostics() {
    }

    public static String createReport() {
        StringBuilder report = new StringBuilder();

        report.append("Quanto Browser - Network Diagnostics\n");
        report.append("Android API: ").append(Build.VERSION.SDK_INT).append("\n");
        report.append("Android release: ").append(Build.VERSION.RELEASE).append("\n");

        SSLSocket socket = null;
        try {
            SSLSocketFactory factory =
                (SSLSocketFactory) SSLSocketFactory.getDefault();

            socket = (SSLSocket) factory.createSocket();

            report.append("TLS supported protocols: ")
                .append(Arrays.toString(socket.getSupportedProtocols()))
                .append("\n");

            report.append("TLS enabled by default: ")
                .append(Arrays.toString(socket.getEnabledProtocols()))
                .append("\n");

            report.append("Default cipher suite count: ")
                .append(socket.getEnabledCipherSuites().length)
                .append("\n");

        } catch (Exception exception) {
            report.append("TLS inspection failed: ")
                .append(exception.getClass().getSimpleName())
                .append(": ")
                .append(exception.getMessage())
                .append("\n");
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (Exception ignored) {
                    // The diagnostic socket is not connected.
                }
            }
        }

        if (Build.VERSION.SDK_INT >= 17) {
            report.append("SNI: Android API level includes platform SNI support; ")
                .append("actual WebView/server negotiation is not verified.\n");
        } else {
            report.append("SNI: Not assumed supported on this API level.\n");
        }

        report.append("WebView TLS negotiation: requires a real HTTPS test.\n");
        report.append("Certificate verification: unchanged; never bypassed.");

        return report.toString();
    }
}
