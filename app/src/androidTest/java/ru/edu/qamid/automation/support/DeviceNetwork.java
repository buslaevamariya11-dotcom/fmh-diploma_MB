package ru.edu.qamid.automation.support;

import static org.junit.Assert.*;

import android.content.Context;
import android.net.*;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.*;
import io.qameta.allure.kotlin.Allure;
import java.io.IOException;

public final class DeviceNetwork {
  private final UiDevice device =
      UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
  private final boolean wifi, mobile;

  public DeviceNetwork() throws IOException {
    wifi = !device.executeShellCommand("settings get global wifi_on").trim().equals("0");
    mobile = !device.executeShellCommand("settings get global mobile_data").trim().equals("0");
  }

  private boolean connected() {
    ConnectivityManager manager =
        (ConnectivityManager)
            InstrumentationRegistry.getInstrumentation()
                .getTargetContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
    Network network = manager.getActiveNetwork();
    NetworkCapabilities capabilities = manager.getNetworkCapabilities(network);
    return capabilities != null
        && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
  }

  public void offline() throws IOException {
    Allure.step("Disable emulator Wi-Fi and mobile data");
    device.executeShellCommand("svc wifi disable");
    device.executeShellCommand("svc data disable");
    assertTrue(
        "Network did not disconnect",
        Boolean.TRUE.equals(
            device.wait(
                new Condition<UiDevice, Boolean>() {
                  public Boolean apply(UiDevice ignored) {
                    return !connected();
                  }
                },
                15000)));
  }

  public void restore() throws IOException {
    Allure.step("Restore original emulator connectivity");
    device.executeShellCommand("svc wifi " + (wifi ? "enable" : "disable"));
    device.executeShellCommand("svc data " + (mobile ? "enable" : "disable"));
    if (wifi || mobile)
      assertTrue(
          "Network did not recover",
          Boolean.TRUE.equals(
              device.wait(
                  new Condition<UiDevice, Boolean>() {
                    public Boolean apply(UiDevice ignored) {
                      return connected();
                    }
                  },
                  30000)));
  }
}
