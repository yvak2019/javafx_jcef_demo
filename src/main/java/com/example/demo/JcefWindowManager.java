package com.example.demo;

import me.friwi.jcefmaven.CefAppBuilder;
import me.friwi.jcefmaven.CefInitializationException;
import me.friwi.jcefmaven.UnsupportedPlatformException;
import org.cef.CefApp;
import org.cef.CefClient;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.callback.CefContextMenuParams;
import org.cef.callback.CefPrintDialogCallback;
import org.cef.handler.CefContextMenuHandlerAdapter;
import org.cef.handler.CefKeyboardHandler;
import org.cef.handler.CefKeyboardHandlerAdapter;
import org.cef.handler.CefLoadHandlerAdapter;
import org.cef.handler.CefPrintHandlerAdapter;
import org.cef.misc.BoolRef;
import org.cef.misc.EventFlags;
import org.cef.callback.CefMenuModel;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

final class JcefWindowManager {
    private static final String WINDOW_TITLE = "Secure Browser";
    private static final String LOCKDOWN_SCRIPT = """
            (() => {
              const block = (event) => {
                event.preventDefault();
                event.stopPropagation();
                event.stopImmediatePropagation();
                return false;
              };
              const styleId = 'codex-lockdown-style';
              if (!document.getElementById(styleId)) {
                const style = document.createElement('style');
                style.id = styleId;
                style.textContent = '*{-webkit-user-select:none!important;user-select:none!important;-webkit-touch-callout:none!important;}';
                document.documentElement.appendChild(style);
              }
              ['contextmenu','copy','cut','paste','selectstart','dragstart'].forEach(type => {
                window.addEventListener(type, block, true);
                document.addEventListener(type, block, true);
              });
              window.addEventListener('keydown', (event) => {
                const key = event.key.toLowerCase();
                if ((event.ctrlKey || event.metaKey) && ['c','x','v','a','p','s','u'].includes(key)) {
                  block(event);
                }
                if (key === 'f12') {
                  block(event);
                }
              }, true);
              window.print = () => undefined;
            })();
            """;

    private CefApp cefApp;
    private CefClient client;
    private CefBrowser browser;
    private JFrame frame;

    synchronized void open(String url) {
        ensureInitialized(url);
        SwingUtilities.invokeLater(() -> {
            ensureFrame();
            browser.loadURL(url);
            frame.setTitle(WINDOW_TITLE);
            frame.setVisible(true);
            frame.toFront();
            frame.requestFocus();
        });
    }

    synchronized void showHtml(String html) {
        ensureInitialized("about:blank");
        SwingUtilities.invokeLater(() -> {
            ensureFrame();
            browser.loadURL("data:text/html;charset=utf-8," + URLEncoder.encode(html, StandardCharsets.UTF_8));
            frame.setTitle(WINDOW_TITLE);
            frame.setVisible(true);
            frame.toFront();
            frame.requestFocus();
        });
    }

    synchronized void shutdown() {
        SwingUtilities.invokeLater(() -> {
            if (frame != null) {
                frame.dispose();
                frame = null;
            }
        });
        if (browser != null) {
            browser.setCloseAllowed();
            browser.close(true);
            browser = null;
        }
        if (client != null) {
            client.dispose();
            client = null;
        }
        if (cefApp != null) {
            cefApp.dispose();
            cefApp = null;
        }
    }

    private void ensureInitialized(String initialUrl) {
        if (browser != null) {
            return;
        }

        try {
            CefAppBuilder builder = new CefAppBuilder();
            builder.setInstallDir(new File("jcef-bundle"));
            builder.getCefSettings().windowless_rendering_enabled = false;
            builder.addJcefArgs("--disable-gpu");
            builder.addJcefArgs("--disable-gpu-compositing");
            builder.addJcefArgs("--disable-gpu-vsync");
            builder.addJcefArgs("--disable-webgl");
            builder.addJcefArgs("--disable-webgl2");
            builder.addJcefArgs("--disable-background-networking");
            builder.addJcefArgs("--disable-component-update");
            builder.addJcefArgs("--disable-domain-reliability");
            builder.addJcefArgs("--disable-features=AutofillServerCommunication,CertificateTransparencyComponentUpdater,OptimizationHints,MediaRouter");
            builder.addJcefArgs("--metrics-recording-only");
            builder.addJcefArgs("--no-pings");

            cefApp = builder.build();
            client = cefApp.createClient();
            installRestrictions();
            browser = client.createBrowser(initialUrl, false, false);
            browser.createImmediately();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("JCEF initialization was interrupted", e);
        } catch (IOException | UnsupportedPlatformException | CefInitializationException e) {
            throw new IllegalStateException("JCEF initialization failed", e);
        }
    }

    private void ensureFrame() {
        if (frame != null && frame.isDisplayable()) {
            return;
        }

        frame = new JFrame(WINDOW_TITLE);
        frame.setLayout(new BorderLayout());
        frame.setSize(1200, 800);
        frame.setLocationByPlatform(true);
        frame.add(browser.getUIComponent(), BorderLayout.CENTER);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (browser != null) {
                    browser.setCloseAllowed();
                    browser.close(true);
                }
            }

            @Override
            public void windowClosed(WindowEvent e) {
                frame = null;
                browser = null;
            }
        });
    }

    private void installRestrictions() {
        client.addContextMenuHandler(new CefContextMenuHandlerAdapter() {
            @Override
            public void onBeforeContextMenu(CefBrowser browser, CefFrame frame, CefContextMenuParams params, CefMenuModel model) {
                model.clear();
            }
        });

        client.addKeyboardHandler(new CefKeyboardHandlerAdapter() {
            @Override
            public boolean onPreKeyEvent(CefBrowser browser, CefKeyboardHandler.CefKeyEvent event, BoolRef isKeyboardShortcut) {
                boolean controlDown = (event.modifiers & EventFlags.EVENTFLAG_CONTROL_DOWN) != 0
                        || (event.modifiers & EventFlags.EVENTFLAG_COMMAND_DOWN) != 0;
                int keyCode = event.windows_key_code;
                if (controlDown && (keyCode == KeyEvent.VK_C
                        || keyCode == KeyEvent.VK_X
                        || keyCode == KeyEvent.VK_V
                        || keyCode == KeyEvent.VK_A
                        || keyCode == KeyEvent.VK_P
                        || keyCode == KeyEvent.VK_S
                        || keyCode == KeyEvent.VK_U)) {
                    isKeyboardShortcut.set(true);
                    return true;
                }
                return keyCode == KeyEvent.VK_F12;
            }
        });

        client.addPrintHandler(new CefPrintHandlerAdapter() {
            @Override
            public boolean onPrintDialog(CefBrowser browser, boolean hasSelection, CefPrintDialogCallback callback) {
                callback.cancel();
                return true;
            }
        });

        client.addLoadHandler(new CefLoadHandlerAdapter() {
            @Override
            public void onLoadEnd(CefBrowser browser, CefFrame frame, int httpStatusCode) {
                if (frame.isMain()) {
                    frame.executeJavaScript(LOCKDOWN_SCRIPT, frame.getURL(), 0);
                }
            }
        });
    }
}
